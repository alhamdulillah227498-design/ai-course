package com.example.data.notification

import android.content.Context
import android.util.Log
import com.example.data.local.LocalStore
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object FcmNotificationDispatcher {

    private const val TAG = "FcmNotificationDispatcher"
    private val scope = CoroutineScope(Dispatchers.IO)

    /**
     * Saves the FCM registration token to both Firestore and Supabase backend collections
     * with the appropriate role (ADMIN or STUDENT/USER) and active status.
     */
    fun syncDeviceTokenToBackend(
        context: Context,
        token: String,
        userId: String,
        isAdmin: Boolean
    ) {
        if (token.isBlank() || userId.isBlank()) return

        scope.launch {
            try {
                val roleStr = if (isAdmin) "admin" else "user"
                // 1. Sync to Supabase
                AppNotificationHelper.saveTokenToBackend(userId, roleStr, token, context)

                // 2. Sync to Firestore (collection: admin_tokens or user_tokens)
                try {
                    val firestore = FirebaseFirestore.getInstance()
                    val targetCollection = if (isAdmin) "admin_tokens" else "user_tokens"
                    val tokenData = mapOf(
                        "token" to token,
                        "userId" to userId,
                        "role" to roleStr,
                        "updatedAt" to com.google.firebase.Timestamp.now(),
                        "active" to true
                    )
                    firestore.collection(targetCollection)
                        .document(userId)
                        .set(tokenData, SetOptions.merge())
                        .addOnSuccessListener {
                            Log.d(TAG, "Token synced to Firestore ($targetCollection / $userId)")
                        }
                } catch (fe: Exception) {
                    Log.w(TAG, "Firestore token sync skipped: ${fe.message}")
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed syncing token to backend: ${e.message}")
            }
        }
    }

    /**
     * Triggered when a Student sends a support chat message.
     * Admin must receive instant push notification even if app is killed in background.
     */
    fun dispatchSupportChatToAdmin(
        context: Context,
        studentName: String,
        studentUid: String,
        message: String
    ) {
        scope.launch {
            try {
                // Record in Firestore for Cloud Function FCM broadcast
                try {
                    val firestore = FirebaseFirestore.getInstance()
                    val chatNotif = mapOf(
                        "type" to "support_chat",
                        "senderName" to studentName,
                        "senderUid" to studentUid,
                        "message" to message,
                        "targetRole" to "admin",
                        "timestamp" to com.google.firebase.Timestamp.now()
                    )
                    firestore.collection("pending_fcm_notifications").add(chatNotif)
                } catch (_: Exception) {}

                // Trigger sync immediately on this device if admin is running on this device
                val authPrefs = context.getSharedPreferences("admin_master_supabase_auth_prefs", Context.MODE_PRIVATE)
                val role = authPrefs.getString("user_role", "STUDENT")
                if (role.equals("ADMIN", ignoreCase = true)) {
                    AppNotificationHelper.notifyAdminNewUserMessage(context, studentName, message)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error dispatching support chat to admin: ${e.message}")
            }
        }
    }

    /**
     * Triggered when Admin sends a reply in support chat.
     * The recipient student must receive instant push notification even if app is killed in background.
     */
    fun dispatchSupportReplyToUser(
        context: Context,
        recipientUid: String,
        replyMessage: String
    ) {
        scope.launch {
            try {
                // Record in Firestore for Cloud Function FCM broadcast
                try {
                    val firestore = FirebaseFirestore.getInstance()
                    val replyNotif = mapOf(
                        "type" to "admin_reply",
                        "recipientUid" to recipientUid,
                        "message" to replyMessage,
                        "targetRole" to "user",
                        "timestamp" to com.google.firebase.Timestamp.now()
                    )
                    firestore.collection("pending_fcm_notifications").add(replyNotif)
                } catch (_: Exception) {}

                // If recipient matches this device's student ID or uid, deliver immediately
                val localStore = LocalStore(context)
                val currentStudentId = localStore.getOrCreateStudentId()
                val authPrefs = context.getSharedPreferences("admin_master_supabase_auth_prefs", Context.MODE_PRIVATE)
                val currentUid = authPrefs.getString("user_uid", "") ?: ""

                if (recipientUid == currentStudentId || (currentUid.isNotEmpty() && recipientUid == currentUid)) {
                    AppNotificationHelper.notifyStudentMessageReply(context, replyMessage)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error dispatching support reply to user: ${e.message}")
            }
        }
    }

    /**
     * Triggered when payment is approved and course/app/software is unlocked for a user.
     */
    fun dispatchItemUnlocked(
        context: Context,
        userId: String,
        rawTitle: String,
        isSoftware: Boolean,
        isApp: Boolean
    ) {
        scope.launch {
            try {
                val cleanName = rawTitle.replace("[APP]", "").replace("[SOFTWARE]", "").trim()
                try {
                    val firestore = FirebaseFirestore.getInstance()
                    val unlockNotif = mapOf(
                        "type" to "item_unlocked",
                        "recipientUid" to userId,
                        "rawTitle" to rawTitle,
                        "cleanName" to cleanName,
                        "isSoftware" to isSoftware,
                        "isApp" to isApp,
                        "targetRole" to "user",
                        "timestamp" to com.google.firebase.Timestamp.now()
                    )
                    firestore.collection("pending_fcm_notifications").add(unlockNotif)
                } catch (_: Exception) {}

                val localStore = LocalStore(context)
                val currentStudentId = localStore.getOrCreateStudentId()
                val authPrefs = context.getSharedPreferences("admin_master_supabase_auth_prefs", Context.MODE_PRIVATE)
                val currentUid = authPrefs.getString("user_uid", "") ?: ""
                if (userId == currentStudentId || (currentUid.isNotEmpty() && userId == currentUid)) {
                    AppNotificationHelper.notifyItemUnlocked(context, rawTitle, isSoftware, isApp)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error dispatching unlock: ${e.message}")
            }
        }
    }

    /**
     * Triggered when Admin adds a new course, episode, app, or software.
     */
    fun dispatchBroadcastContent(
        context: Context,
        title: String,
        message: String,
        link: String
    ) {
        scope.launch {
            try {
                try {
                    val firestore = FirebaseFirestore.getInstance()
                    val bNotif = mapOf(
                        "type" to "broadcast_content",
                        "title" to title,
                        "message" to message,
                        "link" to link,
                        "targetRole" to "user",
                        "timestamp" to com.google.firebase.Timestamp.now()
                    )
                    firestore.collection("pending_fcm_notifications").add(bNotif)
                } catch (_: Exception) {}
            } catch (e: Exception) {
                Log.w(TAG, "Error dispatching broadcast: ${e.message}")
            }
        }
    }
}
