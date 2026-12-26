package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.local.LocalStore
import com.example.data.notification.AppFirebaseMessagingService
import com.example.data.notification.AppNotificationHelper
import com.example.data.notification.FcmNotificationDispatcher
import com.example.data.notification.NotificationKeepAliveService
import com.example.data.notification.NotificationSyncWorker
import com.example.data.supabase.SupabaseConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging

class MyApplication : Application(), ImageLoaderFactory {

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.35)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(512L * 1024 * 1024)
                    .build()
            }
            .respectCacheHeaders(false)
            .allowHardware(true)
            .crossfade(true)
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        Log.i("MyApplication", "Connected to Supabase Project: ${SupabaseConfig.getSupabaseUrl(this)}")

        // 1. Initialize notification channels and network listeners
        AppNotificationHelper.initChannels(this)
        AppNotificationHelper.registerNetworkListener(this)

        // 2. Safe FCM v1 Check: only register if a valid Firebase Android App is initialized
        try {
            if (FirebaseApp.getApps(this).isNotEmpty()) {
                val app = FirebaseApp.getInstance()
                val appId = app.options.applicationId
                // Validate appId format (must match valid Android App ID pattern, not placeholder)
                val isValidAndroidAppId = appId.isNotBlank() &&
                        !appId.contains("adminmaster") &&
                        appId.matches(Regex("^1:[0-9]+:android:[0-9a-f]+$"))

                if (isValidAndroidAppId) {
                    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                        if (task.isSuccessful && !task.result.isNullOrEmpty()) {
                            val token = task.result
                            Log.i("MyApplication", "FCM token retrieved: $token")
                            val localStore = LocalStore(this)
                            localStore.saveFcmToken(token)

                            val authPrefs = getSharedPreferences("admin_master_supabase_auth_prefs", Context.MODE_PRIVATE)
                            val savedUid = authPrefs.getString("user_uid", null) ?: localStore.getOrCreateStudentId()
                            val savedRole = authPrefs.getString("user_role", "STUDENT")
                            val isAdmin = savedRole.equals("ADMIN", ignoreCase = true)

                            AppFirebaseMessagingService.registerFcmTopics(this, isAdmin, savedUid)
                            FcmNotificationDispatcher.syncDeviceTokenToBackend(this, token, savedUid, isAdmin)
                        }
                    }
                } else {
                    Log.i("MyApplication", "Using native Supabase notification engine with background keep-alive")
                }
            } else {
                Log.i("MyApplication", "Using native Supabase notification engine with background keep-alive")
            }
        } catch (e: Throwable) {
            Log.d("MyApplication", "FCM setup skipped: ${e.message}")
        }

        // 4. Start keep alive service and schedule periodic alarms + WorkManager
        NotificationKeepAliveService.startService(this)
        NotificationSyncWorker.schedulePeriodicSync(this)
    }
}
