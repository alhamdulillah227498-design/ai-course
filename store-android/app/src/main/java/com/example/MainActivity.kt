package com.example

import android.Manifest
import android.app.DownloadManager
import android.app.PictureInPictureParams
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.util.Rational
import android.view.ActionMode
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.FrameLayout
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.firebase.AuthState
import com.example.data.model.UserRole
import com.example.ui.admin.AdminDashboard
import com.example.ui.auth.AuthScreen
import com.example.ui.student.StudentScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AdminTab
import com.example.ui.viewmodel.AppViewModel
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class MainActivity : ComponentActivity() {

    private var maxRefreshRate = 60f
    val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } catch (_: Exception) {}
        window.decorView.setBackgroundColor(android.graphics.Color.BLACK)
        try {
            @Suppress("DEPRECATION")
            overridePendingTransition(0, 0)
        } catch (_: Exception) {}
        enableEdgeToEdge()

        // Enable edge-to-edge across display cutouts (notches / punch-holes)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        // Default: Screenshots, screen & audio recording allowed across app when no course video is playing
        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)

        // Enable hardware accelerated rendering for ultra-smooth 60Hz-120Hz display
        window.setFlags(
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED
        )

        // ---------- High refresh rate enable (60Hz to 120Hz unlocked) ----------
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                @Suppress("DEPRECATION")
                val disp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    try { display } catch (_: Exception) { windowManager.defaultDisplay }
                } else {
                    windowManager.defaultDisplay
                }
                val modes = disp?.supportedModes ?: emptyArray()
                var bestMode: android.view.Display.Mode? = null
                var maxRate = 60f
                for (mode in modes) {
                    if (mode.refreshRate > maxRate) {
                        maxRate = mode.refreshRate
                        bestMode = mode
                    }
                }
                maxRefreshRate = if (maxRate > 0f) maxRate else 120f
                val params = window.attributes
                if (bestMode != null) {
                    params.preferredDisplayModeId = bestMode.modeId
                }
                val targetRefreshRate = maxRate.coerceAtLeast(120f)
                params.preferredRefreshRate = targetRefreshRate
                try {
                    val setMinMethod = params.javaClass.getMethod("setPreferredMinDisplayRefreshRate", Float::class.javaPrimitiveType)
                    val setMaxMethod = params.javaClass.getMethod("setPreferredMaxDisplayRefreshRate", Float::class.javaPrimitiveType)
                    setMinMethod.invoke(params, 60f)
                    setMaxMethod.invoke(params, targetRefreshRate)
                } catch (_: Exception) {}
                window.attributes = params
                Log.d("MainActivity", "High refresh rate enabled: 60Hz-${targetRefreshRate}Hz (modeId=${bestMode?.modeId})")
            } catch (e: Exception) {
                Log.w("MainActivity", "High refresh rate setup failed: ${e.message}")
            }
        }

        // Android 13+ runtime POST_NOTIFICATIONS permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        com.example.data.notification.AppNotificationHelper.initChannels(this)
        com.example.data.notification.AppNotificationHelper.registerNetworkListener(this)
        setupNotifications()


        setContent {
            val themeMode by appViewModel.themeMode.collectAsState()
            val systemDark = androidx.compose.foundation.isSystemInDarkTheme()
            val isDark = when (themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> systemDark
            }
            MyApplicationTheme(darkTheme = isDark) {
                MainApp(viewModel = appViewModel)
            }
        }
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    var currentViewModel: AppViewModel? = null

    fun handleIntent(intent: Intent?) {
        if (intent == null) return
        val filePath = intent.getStringExtra("open_file_path")
        val isApk = intent.getBooleanExtra("is_apk", false)
        val appId = intent.getStringExtra("app_id") ?: ""
        val url = intent.getStringExtra("notification_url")
            ?: intent.getStringExtra("link")
            ?: intent.getStringExtra("course_id")
            ?: (if (appId.isNotBlank()) "app_$appId" else null)
            ?: intent.dataString
            ?: ""
        val role = intent.getStringExtra("role") ?: ""
        val title = intent.getStringExtra("title") ?: intent.getStringExtra("message") ?: ""

        val effectiveUrl = when {
            url.isNotBlank() -> url
            appId.isNotBlank() -> "app_$appId"
            else -> ""
        }

        if (effectiveUrl.isNotBlank() || title.isNotBlank()) {
            appViewModel.handleDeepLink(effectiveUrl, role, title)
        }

        if (!filePath.isNullOrBlank()) {
            if (isApk) {
                com.example.data.util.AppDownloadHelper.promptInstallApk(this, filePath)
            } else {
                com.example.data.util.AppDownloadHelper.openDownloadedFile(
                    this,
                    com.example.data.model.DownloadedFileRecord(filePath = filePath)
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        try {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } catch (_: Exception) {}
        com.example.data.util.AppDownloadHelper.checkAndInstallPendingApk(this)
    }

    private var activeActionMode: ActionMode? = null

    override fun onActionModeStarted(mode: ActionMode?) {
        super.onActionModeStarted(mode)
        activeActionMode = mode
    }

    override fun onActionModeFinished(mode: ActionMode?) {
        if (activeActionMode == mode) {
            activeActionMode = null
        }
        try {
            super.onActionModeFinished(mode)
        } catch (_: Exception) {}
    }

    override fun onWindowStartingActionMode(callback: ActionMode.Callback?): ActionMode? {
        return try {
            super.onWindowStartingActionMode(callback)
        } catch (_: Exception) {
            null
        }
    }

    override fun onWindowStartingActionMode(callback: ActionMode.Callback?, type: Int): ActionMode? {
        return try {
            if (type == ActionMode.TYPE_FLOATING && activeActionMode != null) {
                try {
                    activeActionMode?.finish()
                } catch (_: Exception) {}
                activeActionMode = null
            }
            val mode = super.onWindowStartingActionMode(callback, type)
            if (mode != null) {
                activeActionMode = mode
            }
            mode
        } catch (_: Exception) {
            null
        }
    }

    override fun onPause() {
        super.onPause()
        try {
            activeActionMode?.finish()
            activeActionMode = null
        } catch (_: Exception) {}
    }

    fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let {
                it.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )
        }
    }

    fun showSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.show(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
    }

    fun enterPipMode() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                enterPictureInPictureMode(params)
            } catch (e: Exception) {
                Log.w("MainActivity", "enterPipMode error: ${e.message}")
            }
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: android.content.res.Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        appViewModel.isInPipMode.value = isInPictureInPictureMode
        val isVideoPlaying = isInPictureInPictureMode || appViewModel.isCourseEpisodePlaying.value || appViewModel.floatingPlayerState.value != null
        setContentProtection(isVideoPlaying)
        if (!isInPictureInPictureMode) {
            showSystemBars()
        }
    }

    private fun setupNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }

        // Schedule background notification sync worker so notifications continue even when app is closed
        com.example.data.notification.NotificationSyncWorker.schedulePeriodicSync(this)
    }

    /**
     * Controls screenshot, screen recording, and audio recording restrictions dynamically.
     * When enableSecure is true (active episode video playback in normal, floating, or PiP mode):
     *   - Sets FLAG_SECURE to block screenshots and screen recording.
     *   - Sets ALLOW_CAPTURE_BY_NONE to block audio recording by external apps/recorders.
     * When enableSecure is false (video playback paused/stopped, or on any other app screen):
     *   - Clears FLAG_SECURE to allow screenshots and screen recording.
     *   - Sets ALLOW_CAPTURE_BY_ALL to allow audio recording.
     */
    fun setContentProtection(enableSecure: Boolean) {
        runOnUiThread {
            try {
                if (enableSecure) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                        audioManager?.allowedCapturePolicy = android.media.AudioAttributes.ALLOW_CAPTURE_BY_NONE
                    }
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val audioManager = getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                        audioManager?.allowedCapturePolicy = android.media.AudioAttributes.ALLOW_CAPTURE_BY_ALL
                    }
                }
            } catch (e: Exception) {
                Log.w("MainActivity", "setContentProtection error: ${e.message}")
            }
        }
    }

}


/**
 * JavaScript Interface Bridge "AndroidBack" for in-app webview navigation and close
 */
class AndroidBackBridge(private val activity: ComponentActivity) {
    @JavascriptInterface
    fun goBack() {
        activity.runOnUiThread {
            activity.onBackPressedDispatcher.onBackPressed()
        }
    }

    @JavascriptInterface
    fun close() {
        activity.runOnUiThread {
            activity.finish()
        }
    }
}

/**
 * JavaScript Interface Bridge "AndroidPiP" for Picture-in-Picture mode
 */
class AndroidPiPBridge(private val activity: ComponentActivity) {
    @JavascriptInterface
    fun enter() {
        activity.runOnUiThread {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    val params = PictureInPictureParams.Builder()
                        .setAspectRatio(Rational(16, 9))
                        .build()
                    activity.enterPictureInPictureMode(params)
                } catch (e: Exception) {
                    Log.w("AndroidPiPBridge", "PiP enter error: ${e.message}")
                }
            }
        }
    }

    @JavascriptInterface
    fun exit() {
        // System handles PiP exit
    }
}

/**
 * JavaScript Interface Bridge between HTML/JS downloads webview and Android native DownloadManager
 */
class DownloadBridge(
    private val activity: ComponentActivity,
    private val webView: WebView
) {

    @JavascriptInterface
    fun saveAndInstall(base64Data: String, fileName: String, appId: String = "") {
        activity.runOnUiThread {
            try {
                // Android 8+ unknown sources permission
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    if (!activity.packageManager.canRequestPackageInstalls()) {
                        val i = Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES)
                            .setData(Uri.parse("package:${activity.packageName}"))
                        activity.startActivity(i)
                        webView.post {
                            webView.evaluateJavascript(
                                "window.onApkInstallComplete && window.onApkInstallComplete('permission', '$appId')",
                                null
                            )
                        }
                        return@runOnUiThread
                    }
                }

                // File save karo
                val bytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                val dir = File(activity.cacheDir, "apk_downloads").apply { mkdirs() }
                val apkFile = File(dir, fileName)
                apkFile.writeBytes(bytes)

                // FileProvider URI
                val apkUri = FileProvider.getUriForFile(
                    activity,
                    "${activity.packageName}.fileprovider",
                    apkFile
                )

                // APK se target package name nikaalo
                val pm = activity.packageManager
                val pkgInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, 0)
                val targetPackage = pkgInfo?.packageName

                // BroadcastReceiver register karo install complete hone ke liye
                if (targetPackage != null) {
                    val receiver = object : BroadcastReceiver() {
                        override fun onReceive(ctx: Context, intent: Intent) {
                            if (intent.action == Intent.ACTION_PACKAGE_ADDED ||
                                intent.action == Intent.ACTION_PACKAGE_REPLACED) {
                                val installedPkg = intent.data?.schemeSpecificPart
                                if (installedPkg == targetPackage) {
                                    try { activity.unregisterReceiver(this) } catch (e: Exception) {}
                                    webView.post {
                                        webView.evaluateJavascript(
                                            "window.onApkInstallComplete && window.onApkInstallComplete('success', '$appId')",
                                            null
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val filter = IntentFilter().apply {
                        addAction(Intent.ACTION_PACKAGE_ADDED)
                        addAction(Intent.ACTION_PACKAGE_REPLACED)
                        addDataScheme("package")
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        activity.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
                    } else {
                        activity.registerReceiver(receiver, filter)
                    }
                } else {
                    // Fallback
                    webView.postDelayed({
                        webView.evaluateJavascript(
                            "window.onApkInstallComplete && window.onApkInstallComplete('success', '$appId')",
                            null
                        )
                    }, 4000)
                }

                // Default installer se install karo
                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(apkUri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activity.startActivity(installIntent)

            } catch (e: Exception) {
                e.printStackTrace()
                webView.post {
                    webView.evaluateJavascript(
                        "window.onApkInstallComplete && window.onApkInstallComplete('failed', '$appId')",
                        null
                    )
                }
            }
        }
    }

    @JavascriptInterface
    fun saveAndInstall(base64Data: String, fileName: String) {
        saveAndInstall(base64Data, fileName, "")
    }

    @JavascriptInterface
    fun download(url: String, filename: String, mimeType: String) {
        var targetUrl = url.trim()

        // Google Drive link auto-convert (drive.google.com/file/d/ID -> direct download link)
        val gdRegex = "drive\\.google\\.com/file/d/([^/]+)".toRegex()
        val match = gdRegex.find(targetUrl)
        if (match != null) {
            val fileId = match.groupValues[1]
            targetUrl = "https://drive.google.com/uc?export=download&id=$fileId"
        }

        if (targetUrl.isBlank()) {
            activity.runOnUiThread {
                Toast.makeText(activity, "Download URL is empty", Toast.LENGTH_SHORT).show()
            }
            return
        }

        var targetFilename = filename.trim()
        if (targetFilename.isBlank()) {
            targetFilename = try {
                val lastSeg = Uri.parse(targetUrl).lastPathSegment ?: "download"
                if (lastSeg.contains(".")) lastSeg else "$lastSeg.bin"
            } catch (_: Exception) {
                "download"
            }
        }

        val isApk = mimeType.contains("package-archive", ignoreCase = true) ||
                targetFilename.endsWith(".apk", ignoreCase = true) ||
                targetUrl.contains(".apk", ignoreCase = true)
        val finalMime = if (isApk) "application/vnd.android.package-archive" else mimeType.ifBlank { "*/*" }

        try {
            val request = DownloadManager.Request(Uri.parse(targetUrl)).apply {
                setTitle(targetFilename)
                setDescription("Downloading $targetFilename to device...")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, targetFilename)
                setMimeType(finalMime)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
            }

            val dm = activity.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            if (dm == null) {
                activity.runOnUiThread {
                    Toast.makeText(activity, "Download service unavailable", Toast.LENGTH_SHORT).show()
                }
                return
            }

            val downloadId = dm.enqueue(request)
            val destFile = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), targetFilename)
            val localStore = com.example.data.local.LocalStore(activity)
            localStore.saveDownloadedFile(
                com.example.data.model.DownloadedFileRecord(
                    id = "${System.currentTimeMillis()}_${(100..999).random()}",
                    downloadId = downloadId,
                    name = targetFilename,
                    title = targetFilename,
                    url = targetUrl,
                    uri = Uri.fromFile(destFile).toString(),
                    filePath = destFile.absolutePath,
                    sizeBytes = 0L,
                    sizeFormatted = "In progress",
                    timestamp = System.currentTimeMillis(),
                    isApk = isApk,
                    status = "DOWNLOADING"
                )
            )

            // If APK, set up BroadcastReceiver to trigger installation automatically when download completes
            if (isApk && downloadId != -1L) {
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L) ?: -1L
                        if (id == downloadId) {
                            try {
                                activity.unregisterReceiver(this)
                            } catch (_: Exception) {}
                            localStore.saveDownloadedFile(
                                com.example.data.model.DownloadedFileRecord(
                                    id = System.currentTimeMillis().toString(),
                                    downloadId = downloadId,
                                    name = targetFilename,
                                    title = targetFilename,
                                    url = targetUrl,
                                    uri = Uri.fromFile(destFile).toString(),
                                    filePath = destFile.absolutePath,
                                    sizeBytes = if (destFile.exists()) destFile.length() else 0L,
                                    sizeFormatted = com.example.data.util.AppDownloadHelper.formatFileSize(if (destFile.exists()) destFile.length() else 0L),
                                    timestamp = System.currentTimeMillis(),
                                    isApk = isApk,
                                    status = "COMPLETED"
                                )
                            )
                            promptInstallApk(activity, dm, downloadId, targetFilename)
                            webView.post {
                                webView.evaluateJavascript("if (typeof refreshDownloadsList === 'function') refreshDownloadsList();", null)
                            }
                        }
                    }
                }
                ContextCompat.registerReceiver(
                    activity,
                    receiver,
                    IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                    ContextCompat.RECEIVER_EXPORTED
                )
            }

            activity.runOnUiThread {
                Toast.makeText(activity, "Downloading $targetFilename... Check notification", Toast.LENGTH_LONG).show()
            }

            webView.postDelayed({
                webView.evaluateJavascript("if (typeof refreshDownloadsList === 'function') refreshDownloadsList();", null)
            }, 2500)
        } catch (e: Exception) {
            Log.e("DownloadBridge", "Download failed: ${e.message}", e)
            activity.runOnUiThread {
                Toast.makeText(activity, "Download failed: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @JavascriptInterface
    fun getDownloads(): String {
        val dm = activity.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return "[]"
        val resultList = JSONArray()
        try {
            val query = DownloadManager.Query()
            val cursor: Cursor? = dm.query(query)
            cursor?.use { c ->
                val idIdx = c.getColumnIndex(DownloadManager.COLUMN_ID)
                val titleIdx = c.getColumnIndex(DownloadManager.COLUMN_TITLE)
                val sizeIdx = c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val timeIdx = c.getColumnIndex(DownloadManager.COLUMN_LAST_MODIFIED_TIMESTAMP)
                val uriIdx = c.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                val statusIdx = c.getColumnIndex(DownloadManager.COLUMN_STATUS)

                while (c.moveToNext()) {
                    val status = if (statusIdx != -1) c.getInt(statusIdx) else -1
                    val name = if (titleIdx != -1) c.getString(titleIdx) ?: "" else ""
                    val size = if (sizeIdx != -1) c.getLong(sizeIdx) else 0L
                    val time = if (timeIdx != -1) c.getLong(timeIdx) else System.currentTimeMillis()
                    val localUri = if (uriIdx != -1) c.getString(uriIdx) ?: "" else ""

                    if (name.isNotBlank()) {
                        val obj = JSONObject().apply {
                            put("id", if (idIdx != -1) c.getLong(idIdx) else 0L)
                            put("name", name)
                            put("size", size)
                            put("time", time)
                            put("uri", localUri)
                            put("status", status)
                        }
                        resultList.put(obj)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("DownloadBridge", "Query downloads error: ${e.message}")
        }

        // Fallback / complement from public Downloads directory
        if (resultList.length() == 0) {
            try {
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (dir.exists() && dir.isDirectory) {
                    val files = dir.listFiles()?.sortedByDescending { it.lastModified() }?.take(20) ?: emptyList()
                    for (f in files) {
                        val obj = JSONObject().apply {
                            put("name", f.name)
                            put("size", f.length())
                            put("time", f.lastModified())
                            put("uri", Uri.fromFile(f).toString())
                            put("status", DownloadManager.STATUS_SUCCESSFUL)
                        }
                        resultList.put(obj)
                    }
                }
            } catch (_: Exception) {}
        }

        return resultList.toString()
    }

    @JavascriptInterface
    fun openFile(uri: String) {
        if (uri.isBlank()) return
        activity.runOnUiThread {
            try {
                val parsed = Uri.parse(uri)
                var contentUri: Uri = parsed

                if ("file".equals(parsed.scheme, ignoreCase = true)) {
                    val file = File(parsed.path ?: "")
                    if (file.exists()) {
                        contentUri = FileProvider.getUriForFile(
                            activity,
                            "${activity.packageName}.fileprovider",
                            file
                        )
                    }
                } else if (parsed.scheme == null || !parsed.scheme!!.startsWith("content", ignoreCase = true)) {
                    val file = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), uri)
                    if (file.exists()) {
                        contentUri = FileProvider.getUriForFile(
                            activity,
                            "${activity.packageName}.fileprovider",
                            file
                        )
                    }
                }

                val name = parsed.lastPathSegment ?: uri
                val isApk = name.endsWith(".apk", ignoreCase = true) || uri.contains(".apk", ignoreCase = true)
                val mime = if (isApk) {
                    "application/vnd.android.package-archive"
                } else {
                    activity.contentResolver.getType(contentUri) ?: "*/*"
                }

                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(contentUri, mime)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                activity.startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(activity, "Cannot open file: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun promptInstallApk(activity: Context, dm: DownloadManager?, downloadId: Long, filename: String) {
        com.example.data.util.AppDownloadHelper.promptInstallApk(activity, filename, downloadId)
    }
}

@Composable
fun MainApp(viewModel: AppViewModel = viewModel()) {
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val authState by viewModel.authState.collectAsState()
    val adminTab by viewModel.adminActiveTab.collectAsState()
    val studentTab by viewModel.studentActiveTab.collectAsState()
    val showDownloadsDialog by viewModel.showDownloadsWebViewDialog.collectAsState()
    val showPromptPosts by viewModel.showPromptPostsDialog.collectAsState()
    val promptPostsMode by viewModel.promptPostsInitialMode.collectAsState()
    val promptPostsPostId by viewModel.promptPostsInitialPostId.collectAsState()
    val selectedCourseForDetail by viewModel.selectedCourseForDetail.collectAsState()
    val selectedCourseForPayment by viewModel.selectedCourseForPayment.collectAsState()
    val selectedAppForPayment by viewModel.selectedAppForPayment.collectAsState()
    val selectedCourseForEpisodes by viewModel.selectedCourseForEpisodes.collectAsState()
    val isEpisodePlaying by viewModel.isCourseEpisodePlaying.collectAsState()
    val floatingPlayer by viewModel.floatingPlayerState.collectAsState()

    val isInPipMode by viewModel.isInPipMode.collectAsState()

    // Screenshot, Screen Recording & Audio Recording Protection:
    // Restricts screenshots, screen recording AND audio recording ONLY when a course episode video is actively PLAYING (in Normal, Fullscreen, Floating, or PiP mode).
    // Explicitly ALLOWS screenshots, screen recording, and audio recording everywhere else (Home, Apps, Software, Payment QR, Profile, Admin, etc.) and as soon as video playback stops/pauses!
    val isVideoPlayingActive = remember(isEpisodePlaying, floatingPlayer, isInPipMode) {
        isEpisodePlaying || floatingPlayer != null || isInPipMode
    }

    LaunchedEffect(isVideoPlayingActive) {
        val mainAct = activity as? MainActivity
        mainAct?.setContentProtection(isVideoPlayingActive) ?: run {
            if (isVideoPlayingActive) {
                activity.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val audioManager = activity.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                    audioManager?.allowedCapturePolicy = android.media.AudioAttributes.ALLOW_CAPTURE_BY_NONE
                }
            } else {
                activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val audioManager = activity.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
                    audioManager?.allowedCapturePolicy = android.media.AudioAttributes.ALLOW_CAPTURE_BY_ALL
                }
            }
        }
    }

    // Request notification permission on Android 13+ (Tiramisu)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { /* Granted or dismissed */ }

        LaunchedEffect(Unit) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(viewModel) {
        val mainAct = activity as? MainActivity
        if (mainAct != null) {
            mainAct.currentViewModel = viewModel
            mainAct.handleIntent(mainAct.intent)
        }
    }

    // Listen to Toast events
    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    // Back handling for Admin mode
    when (val state = authState) {
        is AuthState.Authenticated -> {
            if (state.role == UserRole.ADMIN) {
                if (adminTab != AdminTab.DASHBOARD) {
                    BackHandler {
                        viewModel.adminActiveTab.value = AdminTab.DASHBOARD
                    }
                }
            }
        }
        else -> {
            // Default system back
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        val state = authState
        if (state is AuthState.Authenticated && state.role == UserRole.ADMIN) {
            AdminDashboard(viewModel = viewModel)
        } else {
            StudentScreen(viewModel = viewModel)
        }

        // Fullscreen In-App Downloads WebView with JavaScript Bridge
        if (showDownloadsDialog) {
            AppDownloadsWebViewDialog(
                activity = activity,
                viewModel = viewModel,
                onDismiss = { viewModel.showDownloadsWebViewDialog.value = false }
            )
        }

        // Fullscreen Linked Prompt & Posts WebView for Admin & User
        if (showPromptPosts) {
            com.example.ui.components.PromptPostsWebViewDialog(
                viewModel = viewModel,
                initialMode = promptPostsMode,
                initialPostId = promptPostsPostId,
                onDismiss = { viewModel.closePromptPosts() }
            )
        }
    }
}

@Composable
fun AppLoadingSplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(com.example.ui.theme.AppColors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                com.example.ui.theme.BrandPurple,
                                com.example.ui.theme.BrandPrimary
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "Logo",
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "MrAarif Store",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = com.example.ui.theme.AppColors.textPrimary
            )
            Spacer(modifier = Modifier.height(14.dp))
            CircularProgressIndicator(
                color = com.example.ui.theme.BrandPrimary,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

/**
 * Renders the HTML Downloads page with the AndroidDownloader JavaScript interface
 */
@Composable
fun AppDownloadsWebViewDialog(
    activity: ComponentActivity,
    viewModel: AppViewModel,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFF5F5F7)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color(0xFF111827)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "App Downloads & Updates",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF111827)
                    )
                }

                AndroidView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                allowFileAccess = true
                                allowContentAccess = true
                                databaseEnabled = true
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                    safeBrowsingEnabled = false
                                }
                            }
                            setBackgroundColor(android.graphics.Color.BLACK)

                            // Scroll smoothness
                            isScrollbarFadingEnabled = true
                            overScrollMode = android.view.View.OVER_SCROLL_NEVER
                            isHorizontalScrollBarEnabled = false

                            // ---------- 120Hz JS bridge ----------
                            addJavascriptInterface(object {
                                @JavascriptInterface
                                fun setHighRefreshRate(enabled: Boolean) {
                                    activity.runOnUiThread {
                                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                            val params = activity.window.attributes
                                            params.preferredRefreshRate = 120f
                                            activity.window.attributes = params
                                        }
                                    }
                                }
                            }, "Android")

                            // WebChromeClient fullscreen fix
                            val mainAct = activity as? MainActivity
                            webChromeClient = object : WebChromeClient() {
                                private var customView: View? = null
                                private var customViewCallback: CustomViewCallback? = null

                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    if (customView != null) { onHideCustomView(); return }
                                    customView = view
                                    customViewCallback = callback
                                    val decor = activity.window.decorView as FrameLayout
                                    decor.addView(view, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT))
                                    mainAct?.hideSystemBars()
                                    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                    visibility = View.GONE
                                }

                                override fun onHideCustomView() {
                                    if (customView == null) return
                                    val decor = activity.window.decorView as FrameLayout
                                    decor.removeView(customView)
                                    customView = null
                                    visibility = View.VISIBLE
                                    customViewCallback?.onCustomViewHidden()
                                    customViewCallback = null
                                    activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                    mainAct?.showSystemBars()
                                }
                            }
                            webViewClient = object : WebViewClient() {
                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    val settings = viewModel.appSettings.value
                                    val updateUrl = settings.updateDownloadUrl
                                    val appVer = BuildConfig.VERSION_NAME
                                    val verName = settings.latestVersionName.ifEmpty { appVer }
                                    val safeNotes = settings.updateReleaseNotes.replace("'", "\\'")
                                    val js = """
                                        if (window.APP_CONFIG) {
                                            window.APP_CONFIG.mainDownloadUrl = '$updateUrl';
                                            window.APP_CONFIG.updateApkUrl = '$updateUrl';
                                            window.APP_CONFIG.updateVersion = 'v$verName';
                                            window.APP_CONFIG.currentVersion = 'v$appVer';
                                        }
                                        const notesEl = document.getElementById('updateNotes');
                                        if (notesEl && '$safeNotes'.length > 0) {
                                            notesEl.textContent = '$safeNotes';
                                        }
                                        if (typeof checkForUpdate === 'function' && '$verName' !== '$appVer' && '$updateUrl'.length > 0) {
                                            checkForUpdate('v$verName', '$updateUrl');
                                        }
                                        if (typeof refreshDownloadsList === 'function') {
                                            refreshDownloadsList();
                                        }
                                    """.trimIndent()
                                    view?.evaluateJavascript(js, null)
                                }
                                override fun onRenderProcessGone(view: WebView?, detail: android.webkit.RenderProcessGoneDetail?): Boolean {
                                    val crashed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) detail?.didCrash() == true else false
                                    Log.w("MainActivity", "Downloads WebView renderer gone (crashed=$crashed)")
                                    return true
                                }
                            }
                            // Attach JavaScript Interfaces as requested:
                            addJavascriptInterface(DownloadBridge(activity, this), "AndroidDownloader")
                            addJavascriptInterface(AndroidBackBridge(activity), "AndroidBack")
                            addJavascriptInterface(AndroidPiPBridge(activity), "AndroidPiP")
                            addJavascriptInterface(object {
                                @android.webkit.JavascriptInterface
                                fun enter() {
                                    activity.runOnUiThread {
                                        activity.window.decorView.systemUiVisibility = (
                                            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
                                            android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                                            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                                            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                                            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                                            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                                        )
                                    }
                                }
                                @android.webkit.JavascriptInterface
                                fun exit() {
                                    activity.runOnUiThread {
                                        activity.window.decorView.systemUiVisibility = android.view.View.SYSTEM_UI_FLAG_VISIBLE
                                    }
                                }
                            }, "AndroidFullscreen")
                            loadUrl("file:///android_asset/downloads.html")
                        }
                    }
                )
            }
        }
    }
}
