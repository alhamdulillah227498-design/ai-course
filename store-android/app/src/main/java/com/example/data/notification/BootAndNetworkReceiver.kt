package com.example.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BootAndNetworkReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_CHECK_NOTIFICATIONS = "com.example.ACTION_CHECK_NOTIFICATIONS"
        private const val TAG = "BootAndNetworkReceiver"
        private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        Log.d(TAG, "Received broadcast action: $action")

        when (action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            ACTION_CHECK_NOTIFICATIONS -> {
                val pendingResult = goAsync()
                val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                val wakeLock = powerManager?.newWakeLock(
                    PowerManager.PARTIAL_WAKE_LOCK,
                    "MrAarif:BootAndNetworkSync"
                )?.apply {
                    setReferenceCounted(false)
                    acquire(45000L) // 45 seconds max timeout
                }

                receiverScope.launch {
                    try {
                        AppNotificationHelper.initChannels(context)

                        // Always reschedule next alarm immediately so repeating cycle is never broken
                        NotificationSyncWorker.scheduleNextAlarm(context)

                        // Start keep alive service
                        NotificationKeepAliveService.startService(context)

                        // Check and deliver notifications directly while CPU is kept awake
                        if (AppNotificationHelper.isOnline(context)) {
                            NotificationSyncWorker.checkAndDeliverNotifications(context)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error during background broadcast execution: ${e.message}", e)
                    } finally {
                        wakeLock?.let {
                            if (it.isHeld) {
                                try { it.release() } catch (_: Exception) {}
                            }
                        }
                        pendingResult.finish()
                    }
                }
            }
        }
    }
}
