package com.example.data.notification

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.util.Log

class NotificationKeepAliveService : Service() {

    companion object {
        private const val TAG = "NotificationKeepAliveService"

        fun startService(context: Context) {
            try {
                val intent = Intent(context, NotificationKeepAliveService::class.java)
                context.startService(intent)
            } catch (e: Exception) {
                Log.w(TAG, "Could not start keepalive service: ${e.message}")
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        NotificationSyncWorker.scheduleNextAlarm(this)
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        // Invoked when user swipes app away from Recents (killing it)
        Log.i(TAG, "Task removed (app killed from recents). Rescheduling alarm immediately!")
        NotificationSyncWorker.scheduleNextAlarm(this)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
