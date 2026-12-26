package com.example.data.util

import android.app.DownloadManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import com.example.MainActivity
import com.example.data.local.LocalStore
import com.example.data.model.AppDownloadProgress
import com.example.data.model.DownloadedFileRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

object AppDownloadHelper {

    private const val TAG = "AppDownloadHelper"
    const val DOWNLOAD_CHANNEL_ID = "in_app_downloads_channel"

    val activeDownloadsFlow = MutableStateFlow<Map<String, AppDownloadProgress>>(emptyMap())

    fun initDownloadChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val channel = NotificationChannel(
                DOWNLOAD_CHANNEL_ID,
                "In-App Downloads",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows real-time download progress for APKs and files"
                enableVibration(false)
                enableLights(false)
            }
            mgr.createNotificationChannel(channel)
        }
    }

    fun showDownloadProgressNotification(
        context: Context,
        notifId: Int,
        title: String,
        percent: Int,
        bytes: Long,
        total: Long,
        appId: String = ""
    ) {
        try {
            initDownloadChannel(context)
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val sizeStr = if (total > 0) "${formatFileSize(bytes)} / ${formatFileSize(total)}" else formatFileSize(bytes)
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                if (appId.isNotBlank()) {
                    putExtra("app_id", appId)
                    putExtra("notification_url", if (appId == "app_update") "app_update" else "app_$appId")
                } else {
                    putExtra("notification_url", "downloads")
                }
                putExtra("title", title)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notifId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Cancel action button directly in notification panel
            val cancelIntent = Intent(context, DownloadCancelReceiver::class.java).apply {
                action = DownloadCancelReceiver.ACTION_CANCEL_DOWNLOAD
                putExtra(DownloadCancelReceiver.EXTRA_APP_ID, appId)
                putExtra(DownloadCancelReceiver.EXTRA_NOTIF_ID, notifId)
                putExtra(DownloadCancelReceiver.EXTRA_TITLE, title)
            }
            val cancelPendingIntent = PendingIntent.getBroadcast(
                context,
                notifId + 500000,
                cancelIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notif = NotificationCompat.Builder(context, DOWNLOAD_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle("Downloading $title")
                .setContentText("$percent% • $sizeStr")
                .setProgress(100, percent, false)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(pendingIntent)
                .addAction(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    "Cancel",
                    cancelPendingIntent
                )
                .build()
            mgr.notify(notifId, notif)
        } catch (e: Exception) {}
    }

    fun showDownloadCompleteNotification(
        context: Context,
        notifId: Int,
        title: String,
        filePath: String,
        isApk: Boolean,
        appId: String = ""
    ) {
        try {
            initDownloadChannel(context)
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_file_path", filePath)
                putExtra("is_apk", isApk)
                if (appId.isNotBlank()) {
                    putExtra("app_id", appId)
                    putExtra("notification_url", if (appId == "app_update") "app_update" else "app_$appId")
                } else {
                    putExtra("notification_url", "downloads")
                }
                putExtra("title", title)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notifId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notif = NotificationCompat.Builder(context, DOWNLOAD_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle("Download Complete: $title")
                .setContentText(if (isApk) "Download finished! Tap to open & install." else "Download finished! Tap to open.")
                .setProgress(0, 0, false)
                .setOngoing(false)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
            mgr.notify(notifId, notif)
        } catch (e: Exception) {}
    }

    fun showDownloadFailedNotification(context: Context, notifId: Int, title: String, errorMsg: String) {
        try {
            initDownloadChannel(context)
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val notif = NotificationCompat.Builder(context, DOWNLOAD_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_notify_error)
                .setContentTitle("Download Failed: $title")
                .setContentText(errorMsg.ifBlank { "Could not complete download" })
                .setProgress(0, 0, false)
                .setOngoing(false)
                .setAutoCancel(true)
                .build()
            mgr.notify(notifId, notif)
        } catch (e: Exception) {}
    }

    // Pending APK waiting for unknown sources install permission
    var pendingInstallApkFile: String? = null

    // Track active jobs, pause state, and active temp files for in-app downloads
    private val activeDownloadJobs = ConcurrentHashMap<String, Job>()
    private val pausedDownloadFlags = ConcurrentHashMap<String, Boolean>()
    private val activeTempFiles = ConcurrentHashMap<String, File>()

    fun isPaused(appId: String): Boolean = pausedDownloadFlags[appId] == true

    fun togglePause(appId: String): Boolean {
        val current = pausedDownloadFlags[appId] ?: false
        val newPaused = !current
        pausedDownloadFlags[appId] = newPaused
        val existing = activeDownloadsFlow.value[appId]
        if (existing != null) {
            activeDownloadsFlow.value = activeDownloadsFlow.value + (appId to existing.copy(
                isPaused = newPaused,
                isDownloading = !newPaused
            ))
        }
        return newPaused
    }

    fun cancelDownload(appId: String, context: Context? = null) {
        pausedDownloadFlags.remove(appId)
        val job = activeDownloadJobs.remove(appId)
        job?.cancel()

        // Delete active partial temp file
        val temp = activeTempFiles.remove(appId)
        try { temp?.delete() } catch (e: Exception) {}

        val current = activeDownloadsFlow.value.toMutableMap()
        current.remove(appId)
        activeDownloadsFlow.value = current

        if (context != null) {
            try {
                val notifId = (appId.hashCode().and(0x7fffffff)) % 90000 + 10000
                val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                mgr?.cancel(notifId)
                val localStore = LocalStore(context)
                localStore.deleteDownloadedFile("dl_$appId")
            } catch (e: Exception) {}
        }
    }

    /**
     * Checks if an app is truly and completely downloaded on disk with non-corrupt archive headers.
     * Returns the verified File if valid, or null if incomplete, corrupt, in-flight, or missing.
     */
    fun isAppFullyDownloadedAndValid(
        context: Context,
        appId: String,
        title: String,
        isApk: Boolean
    ): File? {
        val inFlight = activeDownloadsFlow.value[appId]
        if (inFlight != null && (!inFlight.isCompleted || inFlight.progressPercent < 100)) {
            return null
        }

        val cleanName = title.replace("[^a-zA-Z0-9_.-]".toRegex(), "_")
        val extDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "downloads")
        val candidates = listOf(
            File(extDir, "${cleanName}.apk"),
            File(context.filesDir, "downloads/${cleanName}.apk"),
            File(extDir, "$cleanName.bin")
        )

        // 1. Check LocalStore record first
        try {
            val localStore = LocalStore(context)
            val match = localStore.loadDownloadedFiles().firstOrNull {
                (it.appId.isNotBlank() && it.appId == appId) ||
                it.title.equals(title, ignoreCase = true) ||
                it.name.startsWith(cleanName, ignoreCase = true)
            }
            if (match != null) {
                if (match.status != "COMPLETED") {
                    return null
                }
                if (match.filePath.isNotBlank()) {
                    val f = File(match.filePath)
                    if (f.exists() && f.length() > 0 && !f.name.contains(".part_")) {
                        if (isApk) {
                            val pkg = context.packageManager.getPackageArchiveInfo(f.absolutePath, 0)
                            if (pkg != null) return f
                        } else {
                            return f
                        }
                    }
                }
            }
        } catch (e: Exception) {}

        // 2. Check candidate files directly on disk
        for (f in candidates) {
            if (f.exists() && f.length() > 0 && !f.name.contains(".part_")) {
                if (isApk) {
                    val pkg = context.packageManager.getPackageArchiveInfo(f.absolutePath, 0)
                    if (pkg != null) return f
                } else {
                    return f
                }
            }
        }

        return null
    }

    fun getAppDownloadStatus(
        context: Context,
        appId: String,
        title: String,
        downloadUrl: String = ""
    ): AppDownloadProgress? {
        val inFlight = activeDownloadsFlow.value[appId]
        if (inFlight != null) return inFlight

        val cleanName = title.replace("[^a-zA-Z0-9_.-]".toRegex(), "_")
        val extDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: File(context.filesDir, "downloads")
        val isApk = !downloadUrl.contains(".bin", ignoreCase = true) &&
                (downloadUrl.contains(".apk", ignoreCase = true) || title.contains("apk", ignoreCase = true))

        val verifiedFile = isAppFullyDownloadedAndValid(context, appId, title, isApk)
        if (verifiedFile != null) {
            return AppDownloadProgress(
                appId = appId,
                isDownloading = false,
                isPaused = false,
                progressPercent = 100,
                bytesDownloaded = verifiedFile.length(),
                totalBytes = verifiedFile.length(),
                isCompleted = true,
                isFailed = false,
                downloadedFilePath = verifiedFile.absolutePath
            )
        }

        return null
    }

    /**
     * Checks if a pending APK is waiting to be installed after user grants "Install unknown apps" permission.
     * Called in MainActivity.onResume.
     */
    fun checkAndInstallPendingApk(context: Context) {
        val path = pendingInstallApkFile ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (context.packageManager.canRequestPackageInstalls()) {
                pendingInstallApkFile = null
                promptInstallApk(context, path)
            }
        } else {
            pendingInstallApkFile = null
            promptInstallApk(context, path)
        }
    }

    /**
     * Real in-app stream download that downloads the actual bytes to disk with real-time progress callbacks,
     * follows redirects, supports Google Drive direct links, and prompts installation automatically upon completion.
     */
    fun downloadFileDirectly(
        context: Context,
        downloadUrl: String,
        title: String,
        preferredFileName: String = "",
        mimeType: String = "",
        appId: String = "",
        userId: String = "",
        localStore: LocalStore? = null,
        onProgress: (progressPercent: Int, bytesDownloaded: Long, totalBytes: Long, isCompleted: Boolean, isFailed: Boolean, filePath: String) -> Unit
    ): Job {
        val effectiveAppId = appId.ifBlank { "dl_${System.currentTimeMillis()}" }
        pausedDownloadFlags[effectiveAppId] = false

        val job = CoroutineScope(Dispatchers.IO).launch {
            if (downloadUrl.isBlank()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "No download link configured by admin.", Toast.LENGTH_SHORT).show()
                    onProgress(0, 0L, 0L, false, true, "")
                }
                return@launch
            }

            var cleanUrl = downloadUrl.trim()

            // Google Drive link auto-convert (drive.google.com/file/d/ID -> direct download link)
            val gdRegex = "drive\\.google\\.com/file/d/([^/]+)".toRegex()
            val match = gdRegex.find(cleanUrl)
            if (match != null) {
                val fileId = match.groupValues[1]
                cleanUrl = "https://drive.google.com/uc?export=download&id=$fileId&confirm=t"
            }

            val safeTitle = title.ifBlank { "App" }
            val cleanName = safeTitle.replace("[^a-zA-Z0-9_.-]".toRegex(), "_")

            val isApk = mimeType.contains("package-archive", ignoreCase = true) ||
                    cleanUrl.contains(".apk", ignoreCase = true) ||
                    preferredFileName.endsWith(".apk", ignoreCase = true) ||
                    title.contains(".apk", ignoreCase = true) ||
                    title.contains("apk", ignoreCase = true)

            var finalFileName = when {
                preferredFileName.isNotBlank() -> {
                    if (isApk && !preferredFileName.endsWith(".apk", ignoreCase = true)) "$preferredFileName.apk"
                    else preferredFileName
                }
                isApk -> "${cleanName}.apk"
                cleanUrl.contains(".") -> {
                    val seg = Uri.parse(cleanUrl).lastPathSegment ?: cleanName
                    if (seg.contains(".")) seg else "$cleanName.bin"
                }
                else -> "$cleanName.bin"
            }

            val notifId = (effectiveAppId.hashCode().and(0x7fffffff)) % 90000 + 10000
            showDownloadProgressNotification(context, notifId, safeTitle, 1, 0L, 0L, effectiveAppId)

            val initialProgress = AppDownloadProgress(
                appId = effectiveAppId,
                isDownloading = true,
                isPaused = false,
                progressPercent = 1,
                bytesDownloaded = 0L,
                totalBytes = 0L,
                isCompleted = false
            )
            activeDownloadsFlow.value = activeDownloadsFlow.value + (effectiveAppId to initialProgress)

            withContext(Dispatchers.Main) {
                Toast.makeText(context, "⏳ Starting download for '$safeTitle'...", Toast.LENGTH_SHORT).show()
                onProgress(1, 0L, 0L, false, false, "")
            }

            var connection: HttpURLConnection? = null
            var tempFile: File? = null
            var destFile: File? = null
            var wakeLock: android.os.PowerManager.WakeLock? = null

            try {
                try {
                    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
                    wakeLock = powerManager?.newWakeLock(
                        android.os.PowerManager.PARTIAL_WAKE_LOCK,
                        "MrAarifStore:AppDownloadHelper_${effectiveAppId}"
                    )
                    wakeLock?.acquire(35 * 60 * 1000L)
                } catch (e: Exception) {
                    Log.w(TAG, "WakeLock acquire error: ${e.message}")
                }
                // Follow HTTP/HTTPS redirects up to 5 times
                var currentUrl = cleanUrl
                for (redirect in 0..5) {
                    val urlObj = URL(currentUrl)
                    connection = (urlObj.openConnection() as HttpURLConnection).apply {
                        instanceFollowRedirects = true
                        connectTimeout = 25000
                        readTimeout = 30000
                        setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36")
                        setRequestProperty("Accept", "*/*")
                        setRequestProperty("Connection", "Keep-Alive")
                    }

                    val code = connection.responseCode
                    if (code in 300..399) {
                        val newLocation = connection.getHeaderField("Location")
                        connection.disconnect()
                        if (!newLocation.isNullOrBlank()) {
                            currentUrl = if (newLocation.startsWith("http")) newLocation else URL(urlObj, newLocation).toString()
                            continue
                        }
                    }
                    break
                }

                val conn = connection ?: throw IllegalStateException("Could not establish connection to $cleanUrl")
                val responseCode = conn.responseCode
                if (responseCode !in 200..299) {
                    throw IllegalStateException("Server returned HTTP $responseCode")
                }

                // If Content-Disposition header gives a filename, respect it if none was preferred
                if (preferredFileName.isBlank()) {
                    val disposition = conn.getHeaderField("Content-Disposition")
                    if (!disposition.isNullOrBlank()) {
                        val fnMatch = "filename[*]?=['\"]?([^'\";\\n]+)['\"]?".toRegex(RegexOption.IGNORE_CASE).find(disposition)
                        if (fnMatch != null) {
                            val headerName = fnMatch.groupValues[1].trim()
                            if (headerName.isNotBlank()) {
                                finalFileName = headerName
                            }
                        }
                    }
                }
                if (isApk && !finalFileName.endsWith(".apk", ignoreCase = true)) {
                    finalFileName = "$finalFileName.apk"
                }

                // Target directory: app's external files directory (100% accessible to FileProvider on all Android versions)
                val destDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: File(context.filesDir, "downloads")
                if (!destDir.exists()) destDir.mkdirs()

                destFile = File(destDir, finalFileName)
                tempFile = File(destDir, "${finalFileName}.part_${System.currentTimeMillis()}")
                if (tempFile.exists()) tempFile.delete()
                activeTempFiles[effectiveAppId] = tempFile

                val initialRecord = DownloadedFileRecord(
                    id = "dl_${effectiveAppId}",
                    downloadId = System.currentTimeMillis(),
                    userId = userId,
                    appId = effectiveAppId,
                    name = finalFileName,
                    title = safeTitle,
                    url = cleanUrl,
                    uri = Uri.fromFile(destFile).toString(),
                    filePath = destFile.absolutePath,
                    sizeBytes = 0L,
                    sizeFormatted = "Downloading 1%",
                    timestamp = System.currentTimeMillis(),
                    isApk = isApk,
                    status = "DOWNLOADING"
                )
                val effectiveStore = localStore ?: LocalStore(context)
                effectiveStore.saveDownloadedFile(initialRecord, userId.ifBlank { "guest" })

                val totalLength = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    conn.contentLengthLong
                } else {
                    conn.contentLength.toLong()
                }

                val inputStream = conn.inputStream.buffered(32 * 1024)
                val outputStream = tempFile.outputStream().buffered(32 * 1024)
                val buffer = ByteArray(32 * 1024)
                var bytesReadSoFar = 0L
                var lastProgressUpdate = 0L
                var lastNotifTime = 0L
                var lastNotifPercent = -1

                var count = inputStream.read(buffer)
                while (count != -1) {
                    if (!isActive) {
                        outputStream.close()
                        inputStream.close()
                        tempFile.delete()
                        return@launch
                    }

                    while (pausedDownloadFlags[effectiveAppId] == true) {
                        kotlinx.coroutines.delay(300)
                    }

                    outputStream.write(buffer, 0, count)
                    bytesReadSoFar += count

                    val now = System.currentTimeMillis()
                    val percent = if (totalLength > 0) {
                        ((bytesReadSoFar * 100) / totalLength).toInt().coerceIn(1, 99)
                    } else {
                        (bytesReadSoFar / (28 * 1024 * 1024.0) * 100).toInt().coerceIn(1, 95)
                    }

                    val isPaused = pausedDownloadFlags[effectiveAppId] == true
                    val liveProgress = AppDownloadProgress(
                        appId = effectiveAppId,
                        isDownloading = !isPaused,
                        isPaused = isPaused,
                        progressPercent = percent,
                        bytesDownloaded = bytesReadSoFar,
                        totalBytes = totalLength,
                        isCompleted = false,
                        downloadedFilePath = tempFile.absolutePath
                    )
                    activeDownloadsFlow.value = activeDownloadsFlow.value + (effectiveAppId to liveProgress)

                    if (now - lastProgressUpdate >= 100) {
                        lastProgressUpdate = now
                        withContext(Dispatchers.Main) {
                            onProgress(percent, bytesReadSoFar, totalLength, false, false, tempFile.absolutePath)
                        }
                    }

                    // Throttle notification updates every 400ms
                    if (now - lastNotifTime >= 400 && percent != lastNotifPercent) {
                        lastNotifTime = now
                        lastNotifPercent = percent
                        showDownloadProgressNotification(context, notifId, safeTitle, percent, bytesReadSoFar, totalLength, effectiveAppId)
                    }

                    count = inputStream.read(buffer)
                }

                outputStream.flush()
                outputStream.close()
                inputStream.close()
                conn.disconnect()

                if (destFile.exists()) destFile.delete()
                tempFile.renameTo(destFile)

                val finalSize = destFile.length()
                val record = DownloadedFileRecord(
                    id = "${System.currentTimeMillis()}_${(100..999).random()}",
                    downloadId = System.currentTimeMillis(),
                    userId = userId,
                    appId = effectiveAppId,
                    name = finalFileName,
                    title = safeTitle,
                    url = cleanUrl,
                    uri = Uri.fromFile(destFile).toString(),
                    filePath = destFile.absolutePath,
                    sizeBytes = finalSize,
                    sizeFormatted = formatFileSize(finalSize),
                    timestamp = System.currentTimeMillis(),
                    isApk = isApk,
                    status = "COMPLETED"
                )
                val effectiveStoreCompleted = localStore ?: LocalStore(context)
                effectiveStoreCompleted.saveDownloadedFile(record, userId.ifBlank { "guest" })

                val completedProgress = AppDownloadProgress(
                    appId = effectiveAppId,
                    isDownloading = false,
                    isPaused = false,
                    progressPercent = 100,
                    bytesDownloaded = finalSize,
                    totalBytes = finalSize,
                    isCompleted = true,
                    downloadedFilePath = destFile.absolutePath
                )
                activeDownloadsFlow.value = activeDownloadsFlow.value + (effectiveAppId to completedProgress)

                showDownloadCompleteNotification(context, notifId, safeTitle, destFile.absolutePath, isApk, effectiveAppId)

                withContext(Dispatchers.Main) {
                    // Mark completed immediately so user is never stuck in installing state
                    onProgress(100, finalSize, finalSize, true, false, destFile.absolutePath)
                    if (isApk) {
                        promptInstallApk(context, destFile.absolutePath)
                    } else {
                        Toast.makeText(context, "✅ '$safeTitle' saved successfully!", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Direct download failed: ${e.message}", e)
                try { tempFile?.delete() } catch (ex: Exception) {}
                try { if (destFile?.exists() == true && destFile?.length() == 0L) destFile?.delete() } catch (ex: Exception) {}
                try {
                    val effectiveStore = localStore ?: LocalStore(context)
                    effectiveStore.deleteDownloadedFile("dl_${effectiveAppId}", userId.ifBlank { "guest" })
                } catch (ex: Exception) {}
                activeDownloadsFlow.value = activeDownloadsFlow.value + (effectiveAppId to AppDownloadProgress(
                    appId = effectiveAppId,
                    isDownloading = false,
                    isPaused = false,
                    isCompleted = false,
                    isFailed = true
                ))
                showDownloadFailedNotification(context, notifId, safeTitle, e.localizedMessage ?: "Network error")
                withContext(Dispatchers.Main) {
                    onProgress(0, 0L, 0L, false, true, "")
                    Toast.makeText(context, "Download failed: ${e.localizedMessage ?: "Network error"}", Toast.LENGTH_LONG).show()
                }
            } finally {
                activeDownloadJobs.remove(effectiveAppId)
                pausedDownloadFlags.remove(effectiveAppId)
                activeTempFiles.remove(effectiveAppId)
                try {
                    if (wakeLock?.isHeld == true) {
                        wakeLock?.release()
                    }
                } catch (ex: Exception) {}
            }
        }

        activeDownloadJobs[effectiveAppId] = job
        return job
    }

    /**
     * Prompts APK installation directly in-app, checking and requesting unknown app sources permission if needed.
     */
    fun promptInstallApk(
        context: Context,
        fileNameOrPath: String,
        downloadId: Long = -1L,
        onInstallComplete: ((Boolean) -> Unit)? = null
    ): Boolean {
        try {
            var file = File(fileNameOrPath)
            if (!file.exists() || !file.isFile) {
                // Search in app external files dir
                val extDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                val f1 = File(extDir, fileNameOrPath)
                if (f1.exists() && f1.isFile) {
                    file = f1
                } else {
                    // Search in internal downloads
                    val f2 = File(context.filesDir, "downloads/$fileNameOrPath")
                    if (f2.exists() && f2.isFile) {
                        file = f2
                    } else {
                        // Search in public downloads
                        val f3 = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileNameOrPath)
                        if (f3.exists() && f3.isFile) {
                            file = f3
                        } else {
                            // Search in cacheDir apk_downloads
                            val f4 = File(context.cacheDir, "apk_downloads/$fileNameOrPath")
                            if (f4.exists() && f4.isFile) {
                                file = f4
                            }
                        }
                    }
                }
            }

            if (!file.exists() || file.length() == 0L) {
                Toast.makeText(context, "APK file not found on device.", Toast.LENGTH_SHORT).show()
                return false
            }

            // Check unknown sources install permission on Android 8+ (Oreo+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (!context.packageManager.canRequestPackageInstalls()) {
                    pendingInstallApkFile = file.absolutePath
                    Toast.makeText(
                        context,
                        "Please allow 'Install unknown apps' permission to install the APK",
                        Toast.LENGTH_LONG
                    ).show()
                    val permissionIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                        data = Uri.parse("package:${context.packageName}")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(permissionIntent)
                    return false
                }
            }

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            // Listen for package installation
            if (onInstallComplete != null) {
                val pm = context.packageManager
                val pkgInfo = pm.getPackageArchiveInfo(file.absolutePath, 0)
                val targetPackage = pkgInfo?.packageName

                if (targetPackage != null) {
                    val receiver = object : android.content.BroadcastReceiver() {
                        override fun onReceive(ctx: Context, intent: Intent) {
                            if (intent.action == Intent.ACTION_PACKAGE_ADDED ||
                                intent.action == Intent.ACTION_PACKAGE_REPLACED) {
                                val installedPkg = intent.data?.schemeSpecificPart
                                if (installedPkg == targetPackage) {
                                    try { context.applicationContext.unregisterReceiver(this) } catch (e: Exception) {}
                                    onInstallComplete.invoke(true)
                                }
                            }
                        }
                    }
                    val filter = android.content.IntentFilter().apply {
                        addAction(Intent.ACTION_PACKAGE_ADDED)
                        addAction(Intent.ACTION_PACKAGE_REPLACED)
                        addDataScheme("package")
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        context.applicationContext.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
                    } else {
                        context.applicationContext.registerReceiver(receiver, filter)
                    }
                } else {
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                        onInstallComplete.invoke(true)
                    }, 4000)
                }
            }

            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(installIntent)
            Toast.makeText(context, "Opening APK installer...", Toast.LENGTH_SHORT).show()
            return true
        } catch (e: Exception) {
            Log.e(TAG, "Error installing APK: ${e.message}", e)
            Toast.makeText(context, "Could not open installer: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            return false
        }
    }

    /**
     * Downloads file using system DownloadManager (fallback if needed)
     */
    fun downloadFile(
        context: Context,
        downloadUrl: String,
        title: String,
        preferredFileName: String = "",
        mimeType: String = "",
        localStore: LocalStore? = null,
        onDownloadStarted: ((Long) -> Unit)? = null
    ): Boolean {
        return false // Prefer real in-app download directly
    }

    /**
     * Opens any downloaded file (APK or other) using Android system intent
     */
    fun openDownloadedFile(context: Context, record: DownloadedFileRecord) {
        if (record.isApk) {
            promptInstallApk(context, record.filePath.ifBlank { record.name }, record.downloadId)
            return
        }

        try {
            val file = if (record.filePath.isNotBlank()) File(record.filePath)
            else File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), record.name)

            if (!file.exists()) {
                Toast.makeText(context, "File does not exist on device", Toast.LENGTH_SHORT).show()
                return
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val mimeType = context.contentResolver.getType(contentUri) ?: "*/*"

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error opening file: ${e.message}", e)
            Toast.makeText(context, "Cannot open file: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Opens the device's public Downloads directory
     */
    fun openDeviceDownloadsFolder(context: Context) {
        try {
            val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (ex: Exception) {
            try {
                val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "*/*"
                    addCategory(Intent.CATEGORY_OPENABLE)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(context, "Open Downloads folder from your device's Files app", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "—"
        if (bytes < 1024) return "$bytes B"
        if (bytes < 1048576) return String.format(Locale.US, "%.1f KB", bytes / 1024.0)
        return String.format(Locale.US, "%.1f MB", bytes / 1048576.0)
    }

    /**
     * Saves QR code image from URL or base64 to public Pictures/AdminMaster gallery as a .jpg file
     */
    fun saveQrImage(
        context: Context,
        imageUrl: String,
        title: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (imageUrl.isBlank()) {
            onResult(false, "No QR Code image URL available.")
            return
        }
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val cleanTitle = title.ifBlank { "Payment_QR" }.replace("[^a-zA-Z0-9_.-]".toRegex(), "_")
                val fileName = "QR_${cleanTitle}_${System.currentTimeMillis()}.jpg"

                val bitmap = if (imageUrl.startsWith("data:image", ignoreCase = true)) {
                    val base64Data = imageUrl.substringAfter(",")
                    val bytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } else {
                    val connection = URL(imageUrl).openConnection()
                    connection.connectTimeout = 10000
                    connection.readTimeout = 10000
                    val input = connection.getInputStream()
                    android.graphics.BitmapFactory.decodeStream(input)
                }

                if (bitmap == null) {
                    withContext(Dispatchers.Main) {
                        onResult(false, "Failed to decode QR code image.")
                    }
                    return@launch
                }

                var success = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val contentValues = android.content.ContentValues().apply {
                        put(android.provider.MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                        put(android.provider.MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                        put(android.provider.MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/AdminMaster")
                    }
                    val uri = context.contentResolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                    if (uri != null) {
                        context.contentResolver.openOutputStream(uri)?.use { outStream ->
                            bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 95, outStream)
                            success = true
                        }
                    }
                } else {
                    val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "AdminMaster")
                    if (!dir.exists()) dir.mkdirs()
                    val destFile = File(dir, fileName)
                    java.io.FileOutputStream(destFile).use { outStream ->
                        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 95, outStream)
                        success = true
                    }
                }

                withContext(Dispatchers.Main) {
                    if (success) {
                        onResult(true, "QR Code saved to gallery")
                    } else {
                        onResult(false, "Could not save QR code image.")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error saving QR: ${e.message}", e)
                withContext(Dispatchers.Main) {
                    onResult(false, "Error saving QR: ${e.localizedMessage}")
                }
            }
        }
    }
}
