package com.example.data.util

import android.app.DownloadManager
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast

/**
 * Handles download cancellation triggered directly from the system download notification action button.
 */
class DownloadCancelReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        val action = intent.action ?: return
        if (action != ACTION_CANCEL_DOWNLOAD) return

        val appId = intent.getStringExtra(EXTRA_APP_ID) ?: ""
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
        val downloadId = intent.getLongExtra(EXTRA_DOWNLOAD_ID, -1L)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Download"

        Log.d(TAG, "Cancelling download: appId=$appId, notifId=$notifId, downloadId=$downloadId, title=$title")

        // 1. Cancel in-app direct download stream
        if (appId.isNotBlank()) {
            AppDownloadHelper.cancelDownload(appId, context)
        }

        // 2. Cancel DownloadManager download if applicable
        if (downloadId > 0L) {
            try {
                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                dm?.remove(downloadId)
            } catch (e: Exception) {
                Log.e(TAG, "Error removing DownloadManager id: ${e.message}")
            }
        }

        // 3. Dismiss download notification
        if (notifId != -1) {
            try {
                val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                mgr?.cancel(notifId)
            } catch (_: Exception) {}
        }

        Toast.makeText(context, "❌ Cancelled download: $title", Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val TAG = "DownloadCancelReceiver"
        const val ACTION_CANCEL_DOWNLOAD = "com.example.ACTION_CANCEL_DOWNLOAD"
        const val EXTRA_APP_ID = "extra_app_id"
        const val EXTRA_NOTIF_ID = "extra_notif_id"
        const val EXTRA_DOWNLOAD_ID = "extra_download_id"
        const val EXTRA_TITLE = "extra_title"
    }
}
