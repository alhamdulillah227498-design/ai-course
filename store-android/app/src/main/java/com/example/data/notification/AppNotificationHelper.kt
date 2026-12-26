package com.example.data.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.data.supabase.SupabaseClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class PendingNotification(
    val title: String,
    val message: String,
    val role: String = "user",
    val url: String = ""
)

object AppNotificationHelper {

    private const val TAG = "AppNotificationHelper"

    // Separate Channels for Admin and User (Problem 4)
    const val ADMIN_CHANNEL_ID = "admin_channel"
    const val ADMIN_CHANNEL_NAME = "Admin Notifications"

    const val USER_CHANNEL_ID = "user_channel"
    const val USER_CHANNEL_NAME = "User Notifications"

    // Fallback legacy channel
    const val DEFAULT_CHANNEL_ID = "course_alerts_channel_v2"

    private val pendingQueue = mutableListOf<PendingNotification>()
    private val recentlyShownNotifs = java.util.concurrent.ConcurrentHashMap<String, Long>()
    private var isNetworkCallbackRegistered = false
    private val scope = CoroutineScope(Dispatchers.IO)

    fun initChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return

            // 1. Admin Channel
            val adminChannel = NotificationChannel(
                ADMIN_CHANNEL_ID,
                ADMIN_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "High priority notifications for admins regarding orders, payments, and users"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 150, 300)
                enableLights(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                setSound(soundUri, null)
            }
            manager.createNotificationChannel(adminChannel)

            // 2. User Channel
            val userChannel = NotificationChannel(
                USER_CHANNEL_ID,
                USER_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Learning updates, course unlocks, and announcements for students"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 100, 250)
                enableLights(true)
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                setSound(soundUri, null)
            }
            manager.createNotificationChannel(userChannel)

            // 3. Default Channel
            val defaultChannel = NotificationChannel(
                DEFAULT_CHANNEL_ID,
                "Course Updates & Learning Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableVibration(true)
                enableLights(true)
                setSound(soundUri, null)
            }
            manager.createNotificationChannel(defaultChannel)
        }
    }

    /**
     * Checks if active internet connectivity is present.
     */
    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = cm.activeNetwork ?: return false
            val cap = cm.getNetworkCapabilities(network) ?: return false
            // INTERNET only: VALIDATED is missing on some networks/VPNs and
            // wrongly blocked all data loading.
            return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } else {
            @Suppress("DEPRECATION")
            val netInfo = cm.activeNetworkInfo
            @Suppress("DEPRECATION")
            return netInfo != null && netInfo.isConnected
        }
    }

    /**
     * Registers network callback so when Data is turned ON, any queued notifications flush automatically. (Problem 2)
     */
    fun registerNetworkListener(context: Context) {
        if (isNetworkCallbackRegistered) return
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()

            cm.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    flushPendingNotifications(context)
                    NotificationSyncWorker.triggerImmediateSync(context)
                }
            })

            isNetworkCallbackRegistered = true
        } catch (e: Exception) {
            Log.w(TAG, "Network listener register failed: ${e.message}")
        }
    }

    /**
     * Queues a notification when offline. (Problem 2)
     */
    private fun queueNotification(context: Context, notif: PendingNotification) {
        synchronized(pendingQueue) {
            pendingQueue.add(notif)
            try {
                val prefs = context.getSharedPreferences("pending_notifs_pref", Context.MODE_PRIVATE)
                val arr = JSONArray()
                for (item in pendingQueue) {
                    val obj = JSONObject().apply {
                        put("title", item.title)
                        put("message", item.message)
                        put("role", item.role)
                        put("url", item.url)
                    }
                    arr.put(obj)
                }
                prefs.edit().putString("pending_items", arr.toString()).apply()
            } catch (_: Exception) {}
        }
    }

    /**
     * Flushes queued notifications when internet reconnects. (Problem 2)
     */
    fun flushPendingNotifications(context: Context) {
        scope.launch {
            val itemsToFlush = mutableListOf<PendingNotification>()
            synchronized(pendingQueue) {
                if (pendingQueue.isEmpty()) {
                    try {
                        val prefs = context.getSharedPreferences("pending_notifs_pref", Context.MODE_PRIVATE)
                        val saved = prefs.getString("pending_items", null)
                        if (!saved.isNullOrEmpty()) {
                            val arr = JSONArray(saved)
                            for (i in 0 until arr.length()) {
                                val obj = arr.getJSONObject(i)
                                pendingQueue.add(
                                    PendingNotification(
                                        title = obj.optString("title", "Notification"),
                                        message = obj.optString("message", ""),
                                        role = obj.optString("role", "user"),
                                        url = obj.optString("url", "")
                                    )
                                )
                            }
                        }
                    } catch (_: Exception) {}
                }
                itemsToFlush.addAll(pendingQueue)
                pendingQueue.clear()
                context.getSharedPreferences("pending_notifs_pref", Context.MODE_PRIVATE)
                    .edit().remove("pending_items").apply()
            }

            for (item in itemsToFlush) {
                showSystemNotification(
                    context = context,
                    title = item.title,
                    message = item.message,
                    role = item.role,
                    url = item.url
                )
                delay(500)
            }
        }
    }

    /**
     * Shows a system notification or queues it if device data is OFF.
     * Guaranteed deduplication: will not repeat identical notifications within 40 seconds,
     * and uses deterministic notification IDs so Android updates in place rather than stacking copies.
     */
    fun showSystemNotification(
        context: Context,
        title: String,
        message: String,
        role: String = "user",
        url: String = "",
        notificationId: Int = 0,
        notificationKey: String = ""
    ) {
        val stableKey = when {
            notificationKey.isNotBlank() -> notificationKey.trim()
            url.isNotBlank() -> "$url:${title.trim()}:${message.trim()}"
            else -> "${title.trim()}:${message.trim()}"
        }

        val now = System.currentTimeMillis()
        val lastShown = recentlyShownNotifs[stableKey] ?: 0L
        if (now - lastShown < 40_000L) {
            // Suppress duplicate notification
            return
        }
        recentlyShownNotifs[stableKey] = now

        registerNetworkListener(context)

        // If offline (Data OFF), queue notification until internet connects!
        if (!isOnline(context)) {
            queueNotification(context, PendingNotification(title, message, role, url))
            return
        }

        try {
            initChannels(context)

            // Verify permission on Android 13+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    return
                }
            }

            val managerCompat = NotificationManagerCompat.from(context)
            if (!managerCompat.areNotificationsEnabled()) {
                return
            }

            val targetNotifId = if (notificationId != 0) notificationId else (stableKey.hashCode() and 0x7FFFFFFF)

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("notification_url", url)
                putExtra("link", url)
                putExtra("role", role)
                putExtra("title", title)
                putExtra("message", message)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                targetNotifId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val smallIconRes = try {
                com.example.R.drawable.ic_app_icon
            } catch (_: Throwable) {
                com.example.R.mipmap.ic_launcher
            }

            val appLogoBitmap = try {
                android.graphics.BitmapFactory.decodeResource(context.resources, com.example.R.drawable.ic_app_icon)
                    ?: android.graphics.BitmapFactory.decodeResource(context.resources, com.example.R.mipmap.ic_launcher)
            } catch (_: Throwable) {
                null
            }

            val targetChannelId = if (role == "admin") ADMIN_CHANNEL_ID else USER_CHANNEL_ID

            val notificationBuilder = NotificationCompat.Builder(context, targetChannelId)
                .setSmallIcon(smallIconRes)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setCategory(NotificationCompat.CATEGORY_EVENT)
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
                .setVibrate(longArrayOf(0, 300, 150, 300))
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            if (appLogoBitmap != null) {
                notificationBuilder.setLargeIcon(appLogoBitmap)
            }

            val notification = notificationBuilder.build()

            managerCompat.notify(targetNotifId, notification)
        } catch (_: Exception) {}
    }

    // Role-based Token Management to Backend (Supabase)
    fun saveTokenToBackend(userId: String, role: String, token: String, context: Context? = null) {
        if (userId.isBlank() || token.isBlank()) return
        scope.launch {
            try {
                if (context != null) {
                    val client = SupabaseClient(context)
                    val table = if (role.equals("admin", ignoreCase = true)) "admin_tokens" else "user_tokens"
                    val payload = JSONObject().apply {
                        put("token", token)
                        put("role", role)
                        put("user_id", userId)
                        put("active", true)
                    }.toString()
                    client.upsert(table, payload)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Save token to Supabase failed: ${e.message}")
            }
        }
    }

    fun removeTokenOnLogout(userId: String, context: Context? = null) {
        if (userId.isBlank() || context == null) return
        scope.launch {
            try {
                val client = SupabaseClient(context)
                client.delete("user_tokens", "user_id=eq.$userId")
                client.delete("admin_tokens", "user_id=eq.$userId")
            } catch (_: Exception) {}
        }
    }

    fun isUserLoggedIn(context: Context): Boolean {
        val authPrefs = context.getSharedPreferences("admin_master_supabase_auth_prefs", Context.MODE_PRIVATE)
        return !authPrefs.getString("user_uid", null).isNullOrBlank()
    }

    // USER / STUDENT NOTIFICATIONS (Role: "user")
    fun notifyItemUnlocked(context: Context, rawTitle: String, isSoftware: Boolean = false, isApp: Boolean = false) {
        if (!isUserLoggedIn(context)) return
        val cleanName = rawTitle.replace("[APP]", "").replace("[SOFTWARE]", "").trim()
        val (title, message, url) = when {
            isSoftware || rawTitle.startsWith("[SOFTWARE]") -> Triple(
                "Software Ready to Download! 💻",
                "Congrats 🎉 Your Software \"$cleanName\" license is active. Download & install now!",
                "software_$cleanName"
            )
            isApp || rawTitle.startsWith("[APP]") -> Triple(
                "App Access Unlocked! 🎉",
                "Congrats 🎉 Your App \"$cleanName\" is now unlocked. Download & enjoy!",
                "app_$cleanName"
            )
            else -> Triple(
                "Course Access Granted! 🎓",
                "Congrats 🎉 Your Course \"$cleanName\" is now unlocked. All lessons are ready for you. Start learning now!",
                "course_$cleanName"
            )
        }
        showSystemNotification(
            context = context,
            title = title,
            message = message,
            role = "user",
            url = url,
            notificationKey = "unlocked_${cleanName.lowercase()}"
        )
    }

    fun notifyCourseUnlocked(context: Context, courseTitle: String) {
        notifyItemUnlocked(context, courseTitle)
    }

    fun notifyNewAppAdded(context: Context, appName: String, appId: String = "") {
        showSystemNotification(
            context = context,
            title = "New App Launched! 🚀",
            message = "Check out \"$appName\" now available in the store. Explore features and download!",
            role = "user",
            url = if (appId.isNotEmpty()) "app_$appId" else "app_$appName",
            notificationKey = "new_app_${if (appId.isNotEmpty()) appId else appName}"
        )
    }

    fun notifyNewSoftwareAdded(context: Context, softwareName: String, softwareId: String = "") {
        showSystemNotification(
            context = context,
            title = "New Software Available! ⚡",
            message = "\"$softwareName\" is now live. Boost your workflow—view details and get access today!",
            role = "user",
            url = if (softwareId.isNotEmpty()) "software_$softwareId" else "software_$softwareName",
            notificationKey = "new_sw_${if (softwareId.isNotEmpty()) softwareId else softwareName}"
        )
    }

    fun notifyNewCourseAdded(context: Context, courseName: String, courseId: String = "") {
        showSystemNotification(
            context = context,
            title = "New Course Alert! 📚",
            message = "Master a new skill! \"$courseName\" has just been added. Enroll now to start learning!",
            role = "user",
            url = if (courseId.isNotEmpty()) "course_$courseId" else "course_$courseName",
            notificationKey = "new_course_${if (courseId.isNotEmpty()) courseId else courseName}"
        )
    }

    fun notifyCourseNewEpisodeAdded(context: Context, courseName: String, episodeTitle: String, courseId: String = "") {
        showSystemNotification(
            context = context,
            title = "New Episode Added! 🎬",
            message = "Fresh content in \"$courseName\": Episode \"$episodeTitle\" is now live. Watch now!",
            role = "user",
            url = if (courseId.isNotEmpty()) "course_$courseId" else "course_$courseName",
            notificationKey = "new_ep_${courseId}_${episodeTitle}"
        )
    }

    fun notifyLearningReminder(context: Context, episodeTitle: String, courseTitle: String) {
        if (!isUserLoggedIn(context)) return
        showSystemNotification(
            context = context,
            title = "Complete Your Episode! 🎓",
            message = "Please complete your episode: Watch \"$episodeTitle\" in \"$courseTitle\" now!",
            role = "user",
            url = "course_$courseTitle",
            notificationKey = "reminder_${courseTitle}_${episodeTitle}"
        )
    }

    fun notifyEnrolledCourseReminder(context: Context, episodeTitle: String, courseTitle: String) {
        if (!isUserLoggedIn(context)) return
        showSystemNotification(
            context = context,
            title = "Continue Learning 📚",
            message = "Keep up your momentum! Watch \"$episodeTitle\" in \"$courseTitle\" to finish your course.",
            role = "user",
            url = "course_$courseTitle",
            notificationKey = "cont_learn_${courseTitle}_${episodeTitle}"
        )
    }

    fun notifyFreeEpisodeAvailable(context: Context, episodeTitle: String, courseTitle: String) {
        showSystemNotification(
            context = context,
            title = "Free Episode Available! 🎬",
            message = "Watch free preview episode \"$episodeTitle\" in \"$courseTitle\" now without purchasing!",
            role = "user",
            url = "course_$courseTitle",
            notificationKey = "free_ep_${courseTitle}_${episodeTitle}"
        )
    }

    fun notifyFeaturedCourse(context: Context, courseTitle: String, price: Double) {
        showSystemNotification(
            context = context,
            title = "Explore New Course 🌟",
            message = "Check out \"$courseTitle\" (Full Course: ₹${"%.0f".format(price)}). Start learning today!",
            role = "user",
            url = "course_$courseTitle",
            notificationKey = "featured_${courseTitle}"
        )
    }

    fun notifyStudentMessageReply(context: Context, adminReplyText: String) {
        if (!isUserLoggedIn(context)) return
        showSystemNotification(
            context = context,
            title = "Support Master 🛡️ New Admin Reply",
            message = adminReplyText,
            role = "user",
            url = "student_support",
            notificationKey = "reply_${adminReplyText.hashCode()}"
        )
    }

    // ADMIN NOTIFICATIONS (Role: "admin")
    fun notifyPaymentVerificationSubmitted(context: Context, userEmail: String, courseTitle: String, amount: Double) {
        showSystemNotification(
            context = context,
            title = "Payment Verification Alert 💰",
            message = "User $userEmail submitted payment verification for \"$courseTitle\" (₹${"%.0f".format(amount)}). Please approve to unlock course access.",
            role = "admin",
            url = "admin_approval",
            notificationKey = "payment_submit_${userEmail}_${courseTitle}_${amount.toInt()}"
        )
    }

    fun notifyAdminNewUserMessage(context: Context, studentName: String, messageText: String) {
        showSystemNotification(
            context = context,
            title = "New Message from $studentName 💬",
            message = messageText,
            role = "admin",
            url = "admin_chat",
            notificationKey = "admin_chat_${studentName}_${messageText.hashCode()}"
        )
    }
}
