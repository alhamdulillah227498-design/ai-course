package com.example.data.notification

import android.content.Context
import android.util.Log
import com.example.data.local.LocalStore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "AppFirebaseMsgService"
        const val TOPIC_ALL_USERS = "all_users"
        const val TOPIC_ADMIN_ALERTS = "admin_alerts"
        const val TOPIC_USER_ALERTS = "user_alerts"

        fun registerFcmTopics(context: Context, isAdmin: Boolean, userId: String) {
            try {
                if (com.google.firebase.FirebaseApp.getApps(context).isEmpty()) return
                val fcm = FirebaseMessaging.getInstance()
                fcm.subscribeToTopic(TOPIC_ALL_USERS)
                if (isAdmin) {
                    fcm.subscribeToTopic(TOPIC_ADMIN_ALERTS)
                    fcm.unsubscribeFromTopic(TOPIC_USER_ALERTS)
                } else {
                    fcm.subscribeToTopic(TOPIC_USER_ALERTS)
                    fcm.unsubscribeFromTopic(TOPIC_ADMIN_ALERTS)
                    if (userId.isNotEmpty()) {
                        val sanitizedUid = userId.replace(Regex("[^a-zA-Z0-9-_.~%]"), "_")
                        fcm.subscribeToTopic("user_$sanitizedUid")
                    }
                }
                Log.d(TAG, "Subscribed to FCM topics (isAdmin=$isAdmin, uid=$userId)")
            } catch (e: Exception) {
                Log.w(TAG, "Topic subscription error: ${e.message}")
            }
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.i(TAG, "New FCM Token generated: $token")
        val localStore = LocalStore(applicationContext)
        localStore.saveFcmToken(token)

        val authPrefs = getSharedPreferences("admin_master_supabase_auth_prefs", Context.MODE_PRIVATE)
        val savedUid = authPrefs.getString("user_uid", null) ?: localStore.getOrCreateStudentId()
        val savedRole = authPrefs.getString("user_role", "STUDENT")
        val isAdmin = savedRole.equals("ADMIN", ignoreCase = true)

        registerFcmTopics(applicationContext, isAdmin, savedUid)

        serviceScope.launch {
            FcmNotificationDispatcher.syncDeviceTokenToBackend(
                context = applicationContext,
                token = token,
                userId = savedUid,
                isAdmin = isAdmin
            )
        }
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        Log.i(TAG, "FCM message received from: ${remoteMessage.from}")

        val authPrefs = getSharedPreferences("admin_master_supabase_auth_prefs", Context.MODE_PRIVATE)
        val savedRole = authPrefs.getString("user_role", "STUDENT")
        val isAdmin = savedRole.equals("ADMIN", ignoreCase = true)
        val localStore = LocalStore(applicationContext)
        val savedUid = authPrefs.getString("user_uid", null) ?: localStore.getOrCreateStudentId()
        val savedEmail = (authPrefs.getString("user_email", "") ?: "").lowercase().trim()

        val data = remoteMessage.data
        val notif = remoteMessage.notification

        val title = notif?.title ?: data["title"] ?: "MrAarif Store"
        val body = notif?.body ?: data["body"] ?: data["message"] ?: ""
        val role = data["role"] ?: "all"
        val targetType = data["target_type"] ?: data["targetType"] ?: "ALL"
        val targetUserId = data["target_user_id"] ?: data["targetUserId"] ?: ""
        val targetEmail = data["target_email"] ?: data["targetEmail"] ?: ""
        val url = data["url"] ?: data["link"] ?: ""

        if (body.isBlank()) return

        // Filter based on role and target
        val isForAdmin = role.equals("admin", ignoreCase = true) || targetType.equals("ADMIN", ignoreCase = true)
        val isForUser = role.equals("user", ignoreCase = true) || targetType.equals("ALL", ignoreCase = true) || targetType.equals("SINGLE", ignoreCase = true)

        val isUserLoggedIn = !authPrefs.getString("user_uid", null).isNullOrBlank()

        var shouldDisplay = false
        if (isAdmin && isForAdmin) {
            shouldDisplay = true
        } else if (!isAdmin && isForUser) {
            if (!isUserLoggedIn) {
                // Bina login aur bina sign up walo ko sirf update wale notifications dena
                val isUpdateNotif = url.contains("update", ignoreCase = true) ||
                        url.startsWith("app_update", ignoreCase = true) ||
                        title.contains("update", ignoreCase = true) ||
                        body.contains("update", ignoreCase = true) ||
                        body.contains("version", ignoreCase = true) ||
                        body.contains("new release", ignoreCase = true) ||
                        url.contains("download", ignoreCase = true)
                shouldDisplay = isUpdateNotif
            } else if (targetType.equals("SINGLE", ignoreCase = true)) {
                val studentId = localStore.getOrCreateStudentId()
                shouldDisplay = (targetUserId == savedUid || targetUserId == studentId ||
                        (savedEmail.isNotEmpty() && (targetUserId.equals(savedEmail, ignoreCase = true) || targetEmail.equals(savedEmail, ignoreCase = true))))
            } else {
                shouldDisplay = true
            }
        }

        if (shouldDisplay) {
            AppNotificationHelper.showSystemNotification(
                context = applicationContext,
                title = title,
                message = body,
                role = if (isAdmin) "admin" else "user",
                url = url
            )
        }

        // Trigger background sync in case local data needs updating
        serviceScope.launch {
            try {
                NotificationSyncWorker.checkAndDeliverNotifications(applicationContext)
            } catch (_: Exception) {}
        }
    }
}
