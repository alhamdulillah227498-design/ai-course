package com.example.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.LocalStore
import com.example.data.supabase.SupabaseClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.util.concurrent.TimeUnit

class NotificationSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            checkAndDeliverNotifications(applicationContext)
            scheduleNextAlarm(applicationContext)
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "NotificationSyncWorker error: ${e.message}")
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "NotificationSyncWorker"
        private const val UNIQUE_WORK_NAME = "mraarif_notification_sync_periodic"
        private val workerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun schedulePeriodicSync(context: Context) {
            try {
                // 1. Enqueue WorkManager periodic work (every 15 mins)
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

                val workRequest = PeriodicWorkRequestBuilder<NotificationSyncWorker>(
                    15, TimeUnit.MINUTES,
                    5, TimeUnit.MINUTES
                )
                    .setConstraints(constraints)
                    .build()

                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    UNIQUE_WORK_NAME,
                    ExistingPeriodicWorkPolicy.UPDATE,
                    workRequest
                )

                // 2. Schedule AlarmManager exact/allow-while-idle repeating alarm (1 min interval)
                scheduleNextAlarm(context)

                // 3. Start keep-alive service
                NotificationKeepAliveService.startService(context)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to schedule background sync: ${e.message}")
            }
        }

        fun scheduleNextAlarm(context: Context) {
            try {
                val alarmMgr = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val intent = Intent(context, BootAndNetworkReceiver::class.java).apply {
                    action = BootAndNetworkReceiver.ACTION_CHECK_NOTIFICATIONS
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    8891,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                // 1 minute interval for immediate background notifications even when killed!
                val intervalMs = 60 * 1000L
                val triggerAt = SystemClock.elapsedRealtime() + intervalMs

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmMgr.canScheduleExactAlarms()) {
                        alarmMgr.setExactAndAllowWhileIdle(
                            AlarmManager.ELAPSED_REALTIME_WAKEUP,
                            triggerAt,
                            pi
                        )
                    } else {
                        alarmMgr.setAndAllowWhileIdle(
                            AlarmManager.ELAPSED_REALTIME_WAKEUP,
                            triggerAt,
                            pi
                        )
                    }
                } else {
                    alarmMgr.set(
                        AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        triggerAt,
                        pi
                    )
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to schedule next alarm: ${e.message}")
            }
        }

        fun triggerImmediateSync(context: Context) {
            try {
                val oneTimeReq = OneTimeWorkRequestBuilder<NotificationSyncWorker>()
                    .setConstraints(
                        Constraints.Builder()
                            .setRequiredNetworkType(NetworkType.CONNECTED)
                            .build()
                    )
                    .build()
                WorkManager.getInstance(context).enqueue(oneTimeReq)
            } catch (_: Exception) {}

            workerScope.launch {
                try {
                    checkAndDeliverNotifications(context)
                } catch (e: Exception) {
                    Log.w(TAG, "Immediate sync failed: ${e.message}")
                }
            }
        }

        suspend fun checkAndDeliverNotifications(context: Context) {
            if (!AppNotificationHelper.isOnline(context)) {
                return
            }

            val localStore = LocalStore(context)
            val studentId = localStore.getOrCreateStudentId()
            val authPrefs = context.getSharedPreferences("admin_master_supabase_auth_prefs", Context.MODE_PRIVATE)
            val isUserLoggedIn = !authPrefs.getString("user_uid", null).isNullOrBlank()
            val savedUid = authPrefs.getString("user_uid", null)?.ifEmpty { null } ?: studentId
            val savedEmail = (authPrefs.getString("user_email", "") ?: "").lowercase().trim()
            val savedRole = authPrefs.getString("user_role", "STUDENT")
            val isAdmin = savedRole.equals("ADMIN", ignoreCase = true)

            val seenNotifIds = localStore.getSeenNotificationIds().toMutableSet()
            val seenPaymentIds = localStore.getSeenPaymentNotificationIds().toMutableSet()
            val seenChatIds = localStore.getSeenChatNotificationIds().toMutableSet()
            val isInitial = !localStore.isInitialSyncCompleted()

            val client = SupabaseClient(context)

            // 1. CHECK SUPABASE NOTIFICATIONS TABLE
            try {
                val notifResp = client.get("/rest/v1/notifications?select=*&order=timestamp.desc&limit=30")
                if (notifResp.isSuccess) {
                    val array = JSONArray(notifResp.getOrNull() ?: "[]")
                    for (i in 0 until array.length()) {
                        val item = array.getJSONObject(i)
                        val key = item.optString("id", "")
                        val targetType = item.optString("target_type", item.optString("targetType", "ALL"))
                        val targetUserId = item.optString("target_user_id", item.optString("targetUserId", ""))
                        val targetEmail = item.optString("target_email", item.optString("targetEmail", ""))
                        val message = item.optString("message", "")
                        val link = item.optString("link", "")

                        if (key.isEmpty()) continue

                        if (isInitial) {
                            seenNotifIds.add(key)
                            localStore.markNotificationSeen(key)
                            continue
                        }

                        val notifTime = item.optLong("timestamp", System.currentTimeMillis())
                        val joinedTime = localStore.getUserJoinedTimestamp(savedUid)
                        val minAllowedTime = if (joinedTime > 0) joinedTime else localStore.getAppFirstInstallTime()
                        val clearedTime = localStore.getNotificationsClearedTimestamp(savedUid)
                        val clearedIds = localStore.getClearedNotificationIds(savedUid)

                        // Do not show cleared notifications
                        if (clearedIds.contains(key) || (clearedTime > 0 && notifTime <= clearedTime)) {
                            seenNotifIds.add(key)
                            localStore.markNotificationSeen(key)
                            continue
                        }

                        // Do not show old broadcast notifications to new users
                        if (targetType == "ALL" && !isAdmin && notifTime < (minAllowedTime - 30_000L)) {
                            seenNotifIds.add(key)
                            localStore.markNotificationSeen(key)
                            continue
                        }

                        if (!seenNotifIds.contains(key) && message.isNotBlank()) {
                            seenNotifIds.add(key)
                            localStore.markNotificationSeen(key)

                            val isTargetMe = targetUserId == savedUid || targetUserId == studentId ||
                                    (savedEmail.isNotEmpty() && (targetUserId.equals(savedEmail, ignoreCase = true) || targetEmail.equals(savedEmail, ignoreCase = true)))

                            if ((targetType == "ALL" && !isAdmin) || (targetType == "SINGLE" && !isAdmin && isTargetMe)) {
                                val isUpdateNotif = link.contains("update", ignoreCase = true) ||
                                        link.startsWith("app_update", ignoreCase = true) ||
                                        message.contains("update", ignoreCase = true) ||
                                        message.contains("version", ignoreCase = true) ||
                                        message.contains("new release", ignoreCase = true) ||
                                        link.contains("download", ignoreCase = true)

                                // Bina login aur bina sign up walo ko sirf update wale notifications dena
                                if (!isUserLoggedIn && !isUpdateNotif) {
                                    continue
                                }

                                val notifTitle = when {
                                    link.contains("support", ignoreCase = true) || message.contains("Admin Reply", ignoreCase = true) -> "Support Master 🛡️ Admin Reply"
                                    link.startsWith("app_update") -> "🚀 App Update Available!"
                                    link.startsWith("app_") -> "✨ New Store App Available!"
                                    link.startsWith("course_") -> "🎬 New Course / Episode Alert!"
                                    else -> "MrAarif Store 🔔"
                                }
                                AppNotificationHelper.showSystemNotification(
                                    context = context,
                                    title = notifTitle,
                                    message = message,
                                    role = "user",
                                    url = link,
                                    notificationKey = key
                                )
                            } else if (targetType == "ADMIN" && isAdmin) {
                                val notifTitle = when {
                                    link.contains("approval", ignoreCase = true) || link.contains("payment", ignoreCase = true) || link.contains("PAYMENTS", ignoreCase = true) -> "Payment Verification Alert 💰"
                                    link.contains("messenger", ignoreCase = true) || message.contains("Support Chat", ignoreCase = true) -> "New Support Chat Message 💬"
                                    else -> "Admin Portal 🔔"
                                }
                                AppNotificationHelper.showSystemNotification(
                                    context = context,
                                    title = notifTitle,
                                    message = message,
                                    role = "admin",
                                    url = link,
                                    notificationKey = key
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Sync notifications check error: ${e.message}")
            }

            // 2. CHECK SUPABASE PAYMENTS TABLE
            try {
                val payResp = client.get("/rest/v1/payments?select=*&order=timestamp.desc&limit=30")
                if (payResp.isSuccess) {
                    val array = JSONArray(payResp.getOrNull() ?: "[]")
                    for (i in 0 until array.length()) {
                        val item = array.getJSONObject(i)
                        val key = item.optString("id", "")
                        val status = item.optString("status", "PENDING")
                        val userEmail = item.optString("user_email", item.optString("userEmail", ""))
                        val userId = item.optString("user_id", item.optString("userId", ""))
                        val courseTitle = item.optString("course_title", item.optString("courseTitle", "Course"))
                        val amount = item.optDouble("amount", 0.0)

                        if (key.isEmpty()) continue

                        if (isInitial) {
                            seenPaymentIds.add(key)
                            localStore.markPaymentNotificationSeen(key)
                            continue
                        }

                        if (!seenPaymentIds.contains(key)) {
                            seenPaymentIds.add(key)
                            localStore.markPaymentNotificationSeen(key)

                            if (isAdmin && status.equals("PENDING", ignoreCase = true)) {
                                AppNotificationHelper.notifyPaymentVerificationSubmitted(
                                    context = context,
                                    userEmail = userEmail,
                                    courseTitle = courseTitle,
                                    amount = amount
                                )
                            } else if (!isAdmin && isUserLoggedIn && status.equals("APPROVED", ignoreCase = true)) {
                                val isForMe = (savedUid.isNotEmpty() && userId == savedUid) ||
                                        (userId == studentId) ||
                                        (savedEmail.isNotEmpty() && userEmail.trim().equals(savedEmail, ignoreCase = true))
                                if (isForMe) {
                                    val isSoftware = courseTitle.startsWith("[SOFTWARE]")
                                    val isApp = courseTitle.startsWith("[APP]")
                                    AppNotificationHelper.notifyItemUnlocked(
                                        context = context,
                                        rawTitle = courseTitle,
                                        isSoftware = isSoftware,
                                        isApp = isApp
                                    )
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Sync payments check error: ${e.message}")
            }

            // 3. CHECK SUPABASE SUPPORT CHATS TABLE (Support Chat Alerts for Admin & User)
            try {
                val chatsResp = client.get("/rest/v1/support_chats?select=*&order=timestamp.desc&limit=30")
                if (chatsResp.isSuccess) {
                    val array = JSONArray(chatsResp.getOrNull() ?: "[]")
                    val now = System.currentTimeMillis()

                    for (i in 0 until array.length()) {
                        val msgItem = array.getJSONObject(i)
                        val msgId = msgItem.optString("id", "")
                        val msgText = msgItem.optString("message", "")
                        val isFromAdmin = msgItem.optBoolean("is_from_admin", msgItem.optBoolean("isFromAdmin", false))
                        val senderName = msgItem.optString("sender_name", msgItem.optString("senderName", "Student"))
                        val senderUid = msgItem.optString("sender_uid", msgItem.optString("senderUid", ""))
                        val recipientUid = msgItem.optString("recipient_uid", msgItem.optString("recipientUid", ""))
                        val ts = msgItem.optLong("timestamp", 0L)

                        if (msgId.isEmpty()) continue

                        if (isInitial) {
                            seenChatIds.add(msgId)
                            localStore.markChatNotificationSeen(msgId)
                            continue
                        }

                        val isRecent = (now - ts) < 4 * 3600 * 1000L
                        if (!seenChatIds.contains(msgId) && isRecent && msgText.isNotBlank()) {
                            seenChatIds.add(msgId)
                            localStore.markChatNotificationSeen(msgId)

                            if (isAdmin && !isFromAdmin) {
                                // ADMIN gets notification when student sends message
                                AppNotificationHelper.notifyAdminNewUserMessage(
                                    context = context,
                                    studentName = senderName,
                                    messageText = msgText
                                )
                            } else if (!isAdmin && isUserLoggedIn && isFromAdmin) {
                                // USER gets notification when admin replies to them
                                val isForMe = recipientUid == savedUid || recipientUid == studentId ||
                                        (savedEmail.isNotEmpty() && recipientUid.equals(savedEmail, ignoreCase = true)) ||
                                        senderUid == savedUid || senderUid == studentId
                                if (isForMe) {
                                    AppNotificationHelper.notifyStudentMessageReply(
                                        context = context,
                                        adminReplyText = msgText
                                    )
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Sync support chats check error: ${e.message}")
            }

            if (isInitial) {
                localStore.setInitialSyncCompleted(true)
            }
        }
    }
}
