package com.example.data.supabase

import android.content.Context
import android.util.Log
import com.example.data.local.LocalStore
import com.example.data.model.AdminRoleRecord
import com.example.data.model.AdminSettings
import com.example.data.model.AppNotification
import com.example.data.model.AppSettings
import com.example.data.model.Category
import com.example.data.model.Course
import com.example.data.model.CourseEpisode
import com.example.data.model.HighlightItem
import com.example.data.model.LiveSession
import com.example.data.model.PaymentRecord
import com.example.data.model.PromptPost
import com.example.data.model.PromptPostBlock
import com.example.data.model.Promotion
import com.example.data.model.StoreApp
import com.example.data.model.SupportChatMessage
import com.example.data.notification.AppNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class SupabaseDbManager(
    private val context: Context,
    val authManager: SupabaseAuthManager = SupabaseAuthManager(context)
) {

    private val TAG = "SupabaseDbManager"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val localStore = LocalStore(context)
    val client = SupabaseClient(context)

    // Reactive StateFlows initialized from LocalStore cache
    private val _courses = MutableStateFlow<List<Course>>(localStore.loadCourses())
    val courses: StateFlow<List<Course>> = _courses.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(localStore.loadCategories())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _promotions = MutableStateFlow<List<Promotion>>(localStore.loadPromotions())
    val promotions: StateFlow<List<Promotion>> = _promotions.asStateFlow()

    private val _liveSession = MutableStateFlow(
        localStore.loadLiveSession() ?: LiveSession(
            description = "Full-Stack Masterclass Live Q&A",
            link = "https://meet.google.com",
            price = 0.0,
            status = "OFF"
        )
    )
    val liveSession: StateFlow<LiveSession> = _liveSession.asStateFlow()

    private val _appSettings = MutableStateFlow(
        localStore.loadAppSettings() ?: AppSettings(
            appName = "MrAarif Store",
            appLogo = "",
            supportLink = "https://t.me/support",
            policyText = "Welcome to our learning platform. We safeguard your privacy and maintain secure learning environments."
        )
    )
    val appSettings: StateFlow<AppSettings> = _appSettings.asStateFlow()

    private val _adminSettings = MutableStateFlow(
        localStore.loadAdminSettings() ?: AdminSettings(
            upi = "aarifadmin@okaxis",
            qr = "https://images.unsplash.com/photo-1595079672139-545c064f2105?w=400"
        )
    )
    val adminSettings: StateFlow<AdminSettings> = _adminSettings.asStateFlow()

    private val _payments = MutableStateFlow<List<PaymentRecord>>(localStore.loadPayments())
    val payments: StateFlow<List<PaymentRecord>> = _payments.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(localStore.loadNotifications())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _apps = MutableStateFlow<List<StoreApp>>(localStore.getApps())
    val apps: StateFlow<List<StoreApp>> = _apps.asStateFlow()

    private val _userOwnedCourses = MutableStateFlow<Set<String>>(emptySet())
    val userOwnedCourses: StateFlow<Set<String>> = _userOwnedCourses.asStateFlow()

    private val _highlights = MutableStateFlow<List<HighlightItem>>(localStore.loadHighlights())
    val highlights: StateFlow<List<HighlightItem>> = _highlights.asStateFlow()

    private val _likedHighlights = MutableStateFlow<Set<String>>(localStore.loadLikedHighlights())
    val likedHighlights: StateFlow<Set<String>> = _likedHighlights.asStateFlow()

    private val _promptPosts = MutableStateFlow<List<PromptPost>>(localStore.loadPromptPosts())
    val promptPosts: StateFlow<List<PromptPost>> = _promptPosts.asStateFlow()

    private val _totalUsersCount = MutableStateFlow(1)
    val totalUsersCount: StateFlow<Int> = _totalUsersCount.asStateFlow()

    private val _adminEmails = MutableStateFlow<List<AdminRoleRecord>>(
        localStore.loadAdminEmails().ifEmpty {
            listOf(AdminRoleRecord(email = "aarifadmin@gmail.com", isPrimary = true))
        }
    )
    val adminEmails: StateFlow<List<AdminRoleRecord>> = _adminEmails.asStateFlow()

    private val _supportMessages = MutableStateFlow<Map<String, List<SupportChatMessage>>>(localStore.loadAllSupportChats())
    val supportMessages: StateFlow<Map<String, List<SupportChatMessage>>> = _supportMessages.asStateFlow()

    private val _isSupabaseConnected = MutableStateFlow(false)
    val isSupabaseConnected: StateFlow<Boolean> = _isSupabaseConnected.asStateFlow()

    private val _syncStatus = MutableStateFlow("Initializing Supabase...")
    val syncStatus: StateFlow<String> = _syncStatus.asStateFlow()

    private var currentUserId: String = ""
    private var currentUserEmail: String = ""
    private val _directOwnedCourses = MutableStateFlow<Set<String>>(emptySet())

    init {
        authManager.setDynamicAdminEmails(_adminEmails.value.map { it.email })
        startSupabaseRealtimeSync()
    }

    private var firestoreSessionListener: com.google.firebase.firestore.ListenerRegistration? = null

    private fun listenToFirestoreDeviceSession(userId: String) {
        if (userId.isBlank()) return
        try {
            firestoreSessionListener?.remove()
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            firestoreSessionListener = firestore.collection("active_user_devices")
                .document(userId)
                .addSnapshotListener { snapshot, e ->
                    if (e != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
                    val remoteDeviceId = snapshot.getString("deviceId") ?: ""
                    val localDeviceId = localStore.getOrCreateStudentId()
                    if (remoteDeviceId.isNotBlank() && remoteDeviceId != localDeviceId) {
                        Log.w(TAG, "Realtime Firestore device conflict! Local: $localDeviceId vs Remote: $remoteDeviceId")
                        scope.launch(Dispatchers.Main) {
                            onSessionConflictListener?.invoke()
                        }
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "listenToFirestoreDeviceSession error: ${e.message}")
        }
    }

    private var realTimeUnlockListener: com.google.firebase.firestore.ListenerRegistration? = null

    private fun listenForRealTimeUserUnlocks(userId: String) {
        if (userId.isBlank()) return
        try {
            realTimeUnlockListener?.remove()
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            realTimeUnlockListener = firestore.collection("user_unlocks")
                .whereEqualTo("userId", userId)
                .addSnapshotListener { snapshot, e ->
                    if (e != null || snapshot == null) return@addSnapshotListener
                    val unlockedCourseIds = mutableSetOf<String>()
                    for (doc in snapshot.documents) {
                        val cId = doc.getString("courseId") ?: ""
                        if (cId.isNotBlank()) {
                            unlockedCourseIds.add(cId)
                        }
                    }
                    if (unlockedCourseIds.isNotEmpty()) {
                        Log.d(TAG, "Realtime unlock received for courses: $unlockedCourseIds")
                        _directOwnedCourses.value = _directOwnedCourses.value + unlockedCourseIds
                        localStore.saveUserOwnedCourses(userId, _directOwnedCourses.value)
                        recalculateOwnedCourses()
                    }
                }
        } catch (e: Exception) {
            Log.w(TAG, "listenForRealTimeUserUnlocks error: ${e.message}")
        }
    }

    fun setCurrentUser(userId: String, email: String = "") {
        currentUserId = userId
        currentUserEmail = email.trim().lowercase()
        if (userId.isNotEmpty()) {
            listenToFirestoreDeviceSession(userId)
            listenForRealTimeUserUnlocks(userId)
            _directOwnedCourses.value = localStore.loadUserOwnedCourses(userId)
            val allLocalChats = localStore.loadAllSupportChats()
            val merged = _supportMessages.value.toMutableMap()
            allLocalChats.forEach { (uId, msgs) ->
                val existing = merged[uId] ?: emptyList()
                merged[uId] = (existing + msgs).distinctBy { it.id }.sortedBy { it.timestamp }
            }
            _supportMessages.value = merged
            scope.launch { fetchUserPurchasesFromSupabase(userId) }
        } else {
            firestoreSessionListener?.remove()
            firestoreSessionListener = null
            realTimeUnlockListener?.remove()
            realTimeUnlockListener = null
            _directOwnedCourses.value = emptySet()
        }
        recalculateOwnedCourses()
    }

    fun clearCurrentUser() {
        firestoreSessionListener?.remove()
        firestoreSessionListener = null
        realTimeUnlockListener?.remove()
        realTimeUnlockListener = null
        currentUserId = ""
        currentUserEmail = ""
        _directOwnedCourses.value = emptySet()
        _userOwnedCourses.value = emptySet()
    }

    fun recalculateOwnedCourses() {
        if (currentUserId.isEmpty() && currentUserEmail.isEmpty()) {
            _userOwnedCourses.value = emptySet()
            return
        }

        val approvedFromPayments = _payments.value.filter { p ->
            p.status.equals("APPROVED", ignoreCase = true) && (
                (currentUserId.isNotEmpty() && p.userId == currentUserId) ||
                (currentUserEmail.isNotEmpty() && p.userEmail.trim().equals(currentUserEmail, ignoreCase = true))
            )
        }.map { it.courseId }.toSet()

        // 100% coupon code check:
        // Rule: Only for 100% off coupon code users! If admin updates the app/software version or app version, it re-locks.
        // Paid approval users (approvedFromPayments) are NEVER locked by version updates.
        val couponMap = localStore.loadCoupon100Unlocks(currentUserId)
        val validDirectOwned = _directOwnedCourses.value.toMutableSet()

        if (couponMap.isNotEmpty()) {
            val toRemove = mutableSetOf<String>()
            for (itemId in validDirectOwned) {
                // If user purchased with real payment and got approved, they are permanently unlocked!
                if (approvedFromPayments.contains(itemId)) continue

                val record = couponMap[itemId] ?: continue
                val matchedApp = _apps.value.find { it.id == itemId }
                val isExpired = when {
                    matchedApp != null -> {
                        // Check if admin updated the app/software's version, OR app settings/build version changed
                        val currentAppVer = matchedApp.version.trim().ifEmpty { "1.0.0" }
                        val recordAppVer = record.itemVersion.trim().ifEmpty { "1.0.0" }
                        val versionMismatch = !currentAppVer.equals(recordAppVer, ignoreCase = true)

                        val currentSettingsVer = _appSettings.value.latestVersionName.trim().ifEmpty { "1.0.0" }
                        val recordSettingsVer = record.appLatestVersion.trim().ifEmpty { "1.0.0" }
                        val settingsMismatch = recordSettingsVer.isNotEmpty() && !currentSettingsVer.equals(recordSettingsVer, ignoreCase = true)

                        val buildMismatch = record.buildVersion.isNotEmpty() && record.buildVersion != com.example.BuildConfig.VERSION_NAME

                        versionMismatch || settingsMismatch || buildMismatch
                    }
                    else -> {
                        // For course or generic item: check if app version changed
                        val buildMismatch = record.buildVersion.isNotEmpty() && record.buildVersion != com.example.BuildConfig.VERSION_NAME
                        val currentSettingsVer = _appSettings.value.latestVersionName.trim().ifEmpty { "1.0.0" }
                        val recordSettingsVer = record.appLatestVersion.trim().ifEmpty { "1.0.0" }
                        val settingsMismatch = recordSettingsVer.isNotEmpty() && !currentSettingsVer.equals(recordSettingsVer, ignoreCase = true)
                        settingsMismatch || buildMismatch
                    }
                }

                if (isExpired) {
                    toRemove.add(itemId)
                }
            }

            if (toRemove.isNotEmpty()) {
                validDirectOwned.removeAll(toRemove)
                _directOwnedCourses.value = validDirectOwned
                for (remId in toRemove) {
                    localStore.removeCoupon100Unlock(currentUserId, remId)
                    scope.launch(Dispatchers.IO) {
                        try {
                            client.delete("user_courses", "user_id=eq.$currentUserId&course_id=eq.$remId")
                        } catch (_: Exception) {}
                    }
                }
            }
        }

        val allOwned = validDirectOwned + approvedFromPayments
        _userOwnedCourses.value = allOwned
        if (currentUserId.isNotEmpty()) {
            localStore.saveUserOwnedCourses(currentUserId, allOwned)
        }
    }

    private fun startSupabaseRealtimeSync() {
        scope.launch {
            while (isActive) {
                try {
                    if (AppNotificationHelper.isOnline(context)) {
                        syncFromSupabase()
                        _isSupabaseConnected.value = true
                        _syncStatus.value = "Connected to Supabase"
                    } else {
                        _syncStatus.value = "Offline (Cached data)"
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Sync error: ${e.message}")
                    _syncStatus.value = "Syncing with Supabase..."
                }
                delay(30000)
            }
        }
    }

    var onSessionConflictListener: (() -> Unit)? = null

    suspend fun saveUserDeviceSession(userId: String, email: String, deviceId: String) = withContext(Dispatchers.IO) {
        if (userId.isBlank() || deviceId.isBlank()) return@withContext
        try {
            val payload = JSONObject().apply {
                put("user_id", userId)
                put("email", email.lowercase().trim())
                put("current_device_id", deviceId)
                put("updated_at", System.currentTimeMillis())
            }.toString()
            client.upsert("user_sessions", payload)
        } catch (e: Exception) {
            Log.w(TAG, "saveUserDeviceSession error: ${e.message}")
        }
    }

    suspend fun checkDeviceSessionConflict(userId: String, localDeviceId: String): Boolean = withContext(Dispatchers.IO) {
        if (userId.isBlank() || localDeviceId.isBlank()) return@withContext false
        try {
            val resp = client.get("/rest/v1/users?id=eq.$userId")
            if (resp.isSuccess) {
                val jsonStr = resp.getOrNull() ?: "[]"
                val arr = JSONArray(jsonStr)
                if (arr.length() > 0) {
                    val obj = arr.getJSONObject(0)
                    val remoteDeviceId = obj.optString("current_device_id", "")
                    if (remoteDeviceId.isNotBlank() && remoteDeviceId != localDeviceId) {
                        Log.w(TAG, "Device session conflict detected in users table! Local: $localDeviceId vs Remote: $remoteDeviceId")
                        return@withContext true
                    }
                }
            }

            val resp2 = client.get("/rest/v1/user_sessions?user_id=eq.$userId")
            if (resp2.isSuccess) {
                val jsonStr2 = resp2.getOrNull() ?: "[]"
                val arr2 = JSONArray(jsonStr2)
                if (arr2.length() > 0) {
                    val obj2 = arr2.getJSONObject(0)
                    val remoteDeviceId2 = obj2.optString("current_device_id", "")
                    if (remoteDeviceId2.isNotBlank() && remoteDeviceId2 != localDeviceId) {
                        Log.w(TAG, "Device session conflict detected in user_sessions table! Local: $localDeviceId vs Remote: $remoteDeviceId2")
                        return@withContext true
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "checkDeviceSessionConflict error: ${e.message}")
        }
        return@withContext false
    }

    suspend fun syncFromSupabase() = withContext(Dispatchers.IO) {
        fetchCourses()
        fetchStoreApps()
        fetchCategories()
        fetchPromotions()
        fetchNotifications()
        fetchPayments()
        fetchSupportChats()
        fetchSettings()
        fetchHighlightsAndPosts()

        if (currentUserId.isNotBlank()) {
            val localDeviceId = localStore.getOrCreateStudentId()
            val isConflict = checkDeviceSessionConflict(currentUserId, localDeviceId)
            if (isConflict) {
                withContext(Dispatchers.Main) {
                    onSessionConflictListener?.invoke()
                }
            }
        }
    }

    private suspend fun fetchCourses() {
        try {
            val res = client.get("/rest/v1/courses?select=*&order=created_at.desc")
            if (res.isSuccess) {
                val array = JSONArray(res.getOrNull() ?: "[]")
                val list = mutableListOf<Course>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id", "")
                    val title = obj.optString("title", "")
                    if (id.isEmpty() || title.isEmpty()) continue

                    val epList = mutableListOf<CourseEpisode>()
                    val epRaw = obj.opt("episodes")
                    val epArray = when (epRaw) {
                        is JSONArray -> epRaw
                        is String -> try { JSONArray(epRaw) } catch (_: Exception) { JSONArray() }
                        else -> JSONArray()
                    }
                    for (j in 0 until epArray.length()) {
                        val epObj = epArray.getJSONObject(j)
                        epList.add(
                            CourseEpisode(
                                id = epObj.optString("id", "ep_$j"),
                                episodeNumber = epObj.optInt("episodeNumber", j + 1),
                                title = epObj.optString("title", "Episode ${j + 1}"),
                                description = epObj.optString("description", ""),
                                videoUrl = epObj.optString("videoUrl", ""),
                                duration = epObj.optString("duration", ""),
                                notesUrl = epObj.optString("notesUrl", ""),
                                isFree = epObj.optBoolean("isFree", j == 0)
                            )
                        )
                    }
                    epList.sortBy { it.episodeNumber }

                    list.add(
                        Course(
                            id = id,
                            title = title,
                            categoryId = obj.optString("category_id", ""),
                            categoryName = obj.optString("category_name", ""),
                            description = obj.optString("description", ""),
                            price = obj.optDouble("price", 0.0),
                            originalPrice = obj.optDouble("original_price", 0.0),
                            discountPercent = obj.optInt("discount_percent", 0),
                            bannerUrl = obj.optString("banner_url", ""),
                            videoUrl = obj.optString("video_url", ""),
                            notesUrl = obj.optString("notes_url", ""),
                            qrUrl = obj.optString("qr_url", ""),
                            upiId = obj.optString("upi_id", ""),
                            episodes = epList,
                            viewsCount = obj.optLong("views_count", 0L),
                            coupon20 = obj.optString("coupon20", ""),
                            coupon50 = obj.optString("coupon50", ""),
                            coupon100 = obj.optString("coupon100", ""),
                            coupon20Qr = obj.optString("coupon20_qr", ""),
                            coupon50Qr = obj.optString("coupon50_qr", ""),
                            coupon100Qr = obj.optString("coupon100_qr", ""),
                            isComingSoon = obj.optBoolean("is_coming_soon", false)
                        )
                    )
                }
                if (list.isNotEmpty()) {
                    _courses.value = list
                    localStore.saveCourses(list)
                }
            }
        } catch (_: Exception) {}
    }

    private suspend fun fetchStoreApps() {
        try {
            val res = client.get("/rest/v1/store_apps?select=*&order=timestamp.desc")
            if (res.isSuccess) {
                val array = JSONArray(res.getOrNull() ?: "[]")
                val list = mutableListOf<StoreApp>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id", "")
                    val title = obj.optString("title", "")
                    if (id.isEmpty() || title.isEmpty()) continue

                    val ssList = mutableListOf<String>()
                    val ssRaw = obj.opt("screenshots")
                    val ssArray = when (ssRaw) {
                        is JSONArray -> ssRaw
                        is String -> try { JSONArray(ssRaw) } catch (_: Exception) { JSONArray() }
                        else -> JSONArray()
                    }
                    for (j in 0 until ssArray.length()) {
                        val s = ssArray.optString(j)
                        if (s.isNotEmpty()) ssList.add(s)
                    }

                    list.add(
                        StoreApp(
                            id = id,
                            title = title,
                            category = obj.optString("category", "Tools"),
                            logo = obj.optString("logo", ""),
                            screenshots = ssList,
                            description = obj.optString("description", ""),
                            isFree = obj.optBoolean("is_free", true),
                            price = obj.optDouble("price", 0.0),
                            originalPrice = obj.optDouble("original_price", 0.0),
                            discountPercent = obj.optInt("discount_percent", 0),
                            qrCodeUrl = obj.optString("qr_code_url", ""),
                            downloadUrl = obj.optString("download_url", ""),
                            rating = obj.optString("rating", "4.9"),
                            downloadsCount = obj.optString("downloads_count", "10K+"),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                            upiId = obj.optString("upi_id", ""),
                            size = obj.optString("size", "25 MB"),
                            opensCount = obj.optLong("opens_count", 0L),
                            coupon20 = obj.optString("coupon20", ""),
                            coupon50 = obj.optString("coupon50", ""),
                            coupon100 = obj.optString("coupon100", ""),
                            coupon20Qr = obj.optString("coupon20_qr", ""),
                            coupon50Qr = obj.optString("coupon50_qr", ""),
                            coupon100Qr = obj.optString("coupon100_qr", ""),
                            version = obj.optString("version", "1.0.0"),
                            isSoftware = obj.optBoolean("is_software", false)
                        )
                    )
                }
                if (list.isNotEmpty()) {
                    _apps.value = list
                    localStore.saveApps(list)
                    recalculateOwnedCourses()
                }
            }
        } catch (_: Exception) {}
    }

    private suspend fun fetchCategories() {
        try {
            val res = client.get("/rest/v1/categories?select=*")
            if (res.isSuccess) {
                val array = JSONArray(res.getOrNull() ?: "[]")
                val list = mutableListOf<Category>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id", "")
                    val name = obj.optString("name", "")
                    val type = obj.optString("type", "COURSE")
                    if (id.isNotEmpty() && name.isNotEmpty()) {
                        list.add(Category(id, name, type.uppercase()))
                    }
                }
                if (list.isNotEmpty()) {
                    val deduped = list.distinctBy { it.id }
                    _categories.value = deduped
                    localStore.saveCategories(deduped)
                }
            }
        } catch (_: Exception) {}
    }

    private suspend fun fetchPromotions() {
        try {
            val res = client.get("/rest/v1/promotions?select=*")
            if (res.isSuccess) {
                val array = JSONArray(res.getOrNull() ?: "[]")
                val list = mutableListOf<Promotion>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id", "")
                    val img = obj.optString("img", "")
                    val link = obj.optString("link", "")
                    if (id.isNotEmpty() && img.isNotEmpty()) {
                        list.add(Promotion(id, img, link))
                    }
                }
                if (list.isNotEmpty()) {
                    _promotions.value = list
                    localStore.savePromotions(list)
                }
            }
        } catch (_: Exception) {}
    }

    private suspend fun fetchNotifications() {
        try {
            val res = client.get("/rest/v1/notifications?select=*&order=timestamp.desc&limit=50")
            if (res.isSuccess) {
                val array = JSONArray(res.getOrNull() ?: "[]")
                val list = mutableListOf<AppNotification>()
                val seenIds = localStore.getSeenNotificationIds().toMutableSet()
                val isAdmin = authManager.isCurrentSessionAdmin()

                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id", "")
                    val targetType = obj.optString("target_type", obj.optString("targetType", "ALL"))
                    val targetEmail = obj.optString("target_email", obj.optString("targetEmail", ""))
                    val targetUserId = obj.optString("target_user_id", obj.optString("targetUserId", ""))
                    val message = obj.optString("message", "")
                    val link = obj.optString("link", "")
                    val timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    val icon = obj.optString("icon", "fa-bell")

                    if (id.isEmpty() || message.isEmpty()) continue

                    val item = AppNotification(id, targetType, targetEmail, targetUserId, message, link, timestamp, icon)
                    list.add(item)

                    if (!seenIds.contains(id)) {
                        localStore.markNotificationSeen(id)
                        seenIds.add(id)

                        if ((targetType == "ALL" && !isAdmin) ||
                            (targetType == "SINGLE" && (targetUserId == currentUserId || targetEmail.equals(currentUserEmail, ignoreCase = true)))
                        ) {
                            val userJoinedTime = localStore.getUserJoinedTimestamp(currentUserId)
                            val minAllowedTime = if (userJoinedTime > 0) userJoinedTime else localStore.getAppFirstInstallTime()
                            if (targetType == "ALL" && timestamp < (minAllowedTime - 30_000L)) {
                                // Skip system alert for old broadcast notification to new user
                                continue
                            }

                            val notifTitle = when {
                                link.startsWith("app_update") -> "🚀 App Update Available!"
                                link.startsWith("app_") -> "✨ New Store App Available!"
                                link.startsWith("course_") -> "🎬 New Course / Episode Alert!"
                                else -> "Support Master 🔔"
                            }
                            AppNotificationHelper.showSystemNotification(
                                context = context,
                                title = notifTitle,
                                message = message,
                                role = "user",
                                url = link,
                                notificationKey = id
                            )
                        } else if (targetType == "ADMIN" && isAdmin) {
                            val notifTitle = when {
                                link.contains("approval") || link.contains("payment") || link.contains("PAYMENTS") -> "Payment Verification Alert 💰"
                                link.contains("messenger") -> "Admin Alert 💬"
                                else -> "Admin Portal 🔔"
                            }
                            AppNotificationHelper.showSystemNotification(
                                context = context,
                                title = notifTitle,
                                message = message,
                                role = "admin",
                                url = link,
                                notificationKey = id
                            )
                        }
                    }
                }
                val effectiveUid = currentUserId.ifBlank { "guest" }
                val clearedTime = localStore.getNotificationsClearedTimestamp(effectiveUid)
                val clearedIds = localStore.getClearedNotificationIds(effectiveUid)
                val filtered = list.filter {
                    (clearedTime == 0L || it.timestamp > clearedTime) && !clearedIds.contains(it.id)
                }
                _notifications.value = filtered
                localStore.saveNotifications(filtered)
            }
        } catch (_: Exception) {}
    }

    private suspend fun fetchPayments() {
        try {
            val res = client.get("/rest/v1/payments?select=*&order=timestamp.desc")
            if (res.isSuccess) {
                val array = JSONArray(res.getOrNull() ?: "[]")
                val list = mutableListOf<PaymentRecord>()
                val seenPaymentIds = localStore.getSeenPaymentNotificationIds().toMutableSet()
                val isAdmin = authManager.isCurrentSessionAdmin()

                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id", "")
                    val userId = obj.optString("user_id", obj.optString("userId", ""))
                    val userEmail = obj.optString("user_email", obj.optString("userEmail", ""))
                    val courseId = obj.optString("course_id", obj.optString("courseId", ""))
                    val courseTitle = obj.optString("course_title", obj.optString("courseTitle", "Course"))
                    val amount = obj.optDouble("amount", 0.0)
                    val screenshot = obj.optString("screenshot", "")
                    val transactionId = obj.optString("transaction_id", obj.optString("transactionId", ""))
                    val status = obj.optString("status", "PENDING")
                    val timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                    val userUpiId = obj.optString("user_upi_id", obj.optString("userUpiId", ""))

                    if (id.isEmpty()) continue

                    val item = PaymentRecord(id, userId, userEmail, courseId, courseTitle, amount, screenshot, transactionId, status, timestamp, userUpiId)
                    list.add(item)

                    if (!seenPaymentIds.contains(id)) {
                        localStore.markPaymentNotificationSeen(id)
                        seenPaymentIds.add(id)

                        if (isAdmin && status.equals("PENDING", ignoreCase = true)) {
                            AppNotificationHelper.notifyPaymentVerificationSubmitted(
                                context = context,
                                userEmail = userEmail,
                                courseTitle = courseTitle,
                                amount = amount
                            )
                        } else if (!isAdmin && status.equals("APPROVED", ignoreCase = true)) {
                            val isForMe = (currentUserId.isNotEmpty() && userId == currentUserId) ||
                                    (currentUserEmail.isNotEmpty() && userEmail.trim().equals(currentUserEmail, ignoreCase = true))
                            if (isForMe) {
                                val matchedApp = _apps.value.find { it.id == courseId }
                                val isSoftware = courseTitle.startsWith("[SOFTWARE]") || matchedApp?.isSoftware == true
                                val isApp = courseTitle.startsWith("[APP]") || matchedApp != null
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
                if (list.isNotEmpty()) {
                    _payments.value = list
                    localStore.savePayments(list)
                    recalculateOwnedCourses()
                }
            }
        } catch (_: Exception) {}
    }

    private suspend fun fetchSupportChats() {
        try {
            val res = client.get("/rest/v1/support_chats?select=*&order=timestamp.asc")
            if (res.isSuccess) {
                val array = JSONArray(res.getOrNull() ?: "[]")
                val map = mutableMapOf<String, MutableList<SupportChatMessage>>()
                val seenChatIds = localStore.getSeenChatNotificationIds().toMutableSet()
                val isAdmin = authManager.isCurrentSessionAdmin()
                val now = System.currentTimeMillis()

                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.optString("id", "")
                    val senderUid = obj.optString("sender_uid", obj.optString("senderUid", ""))
                    val senderName = obj.optString("sender_name", obj.optString("senderName", "Student"))
                    val senderEmail = obj.optString("sender_email", obj.optString("senderEmail", ""))
                    val recipientUid = obj.optString("recipient_uid", obj.optString("recipientUid", ""))
                    val message = obj.optString("message", "")
                    val isFromAdmin = obj.optBoolean("is_from_admin", obj.optBoolean("isFromAdmin", false))
                    val isUserPremium = obj.optBoolean("is_user_premium", obj.optBoolean("isUserPremium", false))
                    val timestamp = obj.optLong("timestamp", System.currentTimeMillis())

                    if (id.isEmpty() || message.isEmpty()) continue

                    val msg = SupportChatMessage(id, senderUid, senderName, senderEmail, recipientUid, message, isFromAdmin, isUserPremium, timestamp)
                    val chatKey = if (isFromAdmin) recipientUid else senderUid
                    if (chatKey.isNotEmpty()) {
                        map.getOrPut(chatKey) { mutableListOf() }.add(msg)
                    }

                    if (!seenChatIds.contains(id) && (now - timestamp) < 3 * 3600 * 1000L) {
                        localStore.markChatNotificationSeen(id)
                        seenChatIds.add(id)

                        if (isAdmin && !isFromAdmin) {
                            AppNotificationHelper.notifyAdminNewUserMessage(context, senderName, message)
                        } else if (!isAdmin && isFromAdmin) {
                            if (recipientUid == currentUserId || senderUid == currentUserId || chatKey == currentUserId) {
                                AppNotificationHelper.notifyStudentMessageReply(context, message)
                            }
                        }
                    }
                }
                if (map.isNotEmpty()) {
                    _supportMessages.value = map
                    localStore.saveAllSupportChats(map)
                }
            }
        } catch (_: Exception) {}
    }

    private suspend fun fetchSettings() {
        try {
            val resApp = client.get("/rest/v1/app_settings?id=eq.global&select=*")
            if (resApp.isSuccess) {
                val array = JSONArray(resApp.getOrNull() ?: "[]")
                if (array.length() > 0) {
                    val obj = array.getJSONObject(0)
                    val data = obj.optJSONObject("data") ?: obj

                    val featCourseList = mutableListOf<String>()
                    val featArr = data.optJSONArray("featuredCourseIds")
                    if (featArr != null) {
                        for (k in 0 until featArr.length()) {
                            val cid = featArr.optString(k, "")
                            if (cid.isNotBlank()) featCourseList.add(cid)
                        }
                    } else {
                        featCourseList.addAll(_appSettings.value.featuredCourseIds)
                    }

                    val linksList = mutableListOf<com.example.data.model.SupportLink>()
                    val linksArr = data.optJSONArray("supportLinks")
                    if (linksArr != null) {
                        for (k in 0 until linksArr.length()) {
                            val lObj = linksArr.optJSONObject(k)
                            if (lObj != null) {
                                linksList.add(
                                    com.example.data.model.SupportLink(
                                        id = lObj.optString("id", ""),
                                        title = lObj.optString("title", ""),
                                        url = lObj.optString("url", "")
                                    )
                                )
                            }
                        }
                    } else {
                        linksList.addAll(_appSettings.value.supportLinks)
                    }

                    val s = AppSettings(
                        appName = data.optString("appName", _appSettings.value.appName),
                        appLogo = data.optString("appLogo", _appSettings.value.appLogo),
                        supportLink = data.optString("supportLink", _appSettings.value.supportLink),
                        policyText = data.optString("policyText", _appSettings.value.policyText),
                        featuredVideoUrl = data.optString("featuredVideoUrl", _appSettings.value.featuredVideoUrl),
                        featuredVideoTitle = data.optString("featuredVideoTitle", _appSettings.value.featuredVideoTitle),
                        featuredVideoThumbnail = data.optString("featuredVideoThumbnail", _appSettings.value.featuredVideoThumbnail),
                        featuredVideoDesc = data.optString("featuredVideoDesc", _appSettings.value.featuredVideoDesc),
                        homepageHeadline = data.optString("homepageHeadline", _appSettings.value.homepageHeadline),
                        homepageSubtitle = data.optString("homepageSubtitle", _appSettings.value.homepageSubtitle),
                        showHomepageHeadline = data.optBoolean("showHomepageHeadline", _appSettings.value.showHomepageHeadline),
                        showFeaturedVideo = data.optBoolean("showFeaturedVideo", _appSettings.value.showFeaturedVideo),
                        latestVersionName = data.optString("latestVersionName", _appSettings.value.latestVersionName),
                        latestVersionCode = data.optInt("latestVersionCode", _appSettings.value.latestVersionCode),
                        updateDownloadUrl = data.optString("updateDownloadUrl", _appSettings.value.updateDownloadUrl),
                        updateReleaseNotes = data.optString("updateReleaseNotes", _appSettings.value.updateReleaseNotes),
                        isUpdateForce = data.optBoolean("isUpdateForce", _appSettings.value.isUpdateForce),
                        quizTitle = data.optString("quizTitle", _appSettings.value.quizTitle),
                        quizSubtitle = data.optString("quizSubtitle", _appSettings.value.quizSubtitle),
                        quizDescription = data.optString("quizDescription", _appSettings.value.quizDescription),
                        quizBadge = data.optString("quizBadge", _appSettings.value.quizBadge),
                        homepageFootline = data.optString("homepageFootline", _appSettings.value.homepageFootline),
                        homepageFootSubtitle = data.optString("homepageFootSubtitle", _appSettings.value.homepageFootSubtitle),
                        showHomepageFootline = data.optBoolean("showHomepageFootline", _appSettings.value.showHomepageFootline),
                        promptPostsUrl = data.optString("promptPostsUrl", data.optString("promptPostUrl", _appSettings.value.promptPostsUrl)).ifBlank { "https://mraarifxv.github.io/mraarif-prompts/" },
                        featuredCourseIds = featCourseList,
                        supportLinks = linksList
                    )
                    _appSettings.value = s
                    localStore.saveAppSettings(s)
                }
            }

            val resAdmin = client.get("/rest/v1/admin_settings?id=eq.global&select=*")
            if (resAdmin.isSuccess) {
                val array = JSONArray(resAdmin.getOrNull() ?: "[]")
                if (array.length() > 0) {
                    val obj = array.getJSONObject(0)
                    val upi = obj.optString("upi", _adminSettings.value.upi)
                    val qr = obj.optString("qr", _adminSettings.value.qr)
                    val s = AdminSettings(upi, qr)
                    _adminSettings.value = s
                    localStore.saveAdminSettings(s)
                }
            }

            val resLive = client.get("/rest/v1/live_session?id=eq.global&select=*")
            if (resLive.isSuccess) {
                val array = JSONArray(resLive.getOrNull() ?: "[]")
                if (array.length() > 0) {
                    val obj = array.getJSONObject(0)
                    val s = LiveSession(
                        description = obj.optString("description", _liveSession.value.description),
                        link = obj.optString("link", _liveSession.value.link),
                        price = obj.optDouble("price", _liveSession.value.price),
                        status = obj.optString("status", _liveSession.value.status)
                    )
                    _liveSession.value = s
                    localStore.saveLiveSession(s)
                }
            }
        } catch (_: Exception) {}
    }

    private suspend fun fetchHighlightsAndPosts() {
        try {
            val resHl = client.get("/rest/v1/highlights?select=*&order=timestamp.desc")
            if (resHl.isSuccess) {
                val array = JSONArray(resHl.getOrNull() ?: "[]")
                val list = mutableListOf<HighlightItem>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        HighlightItem(
                            id = obj.optString("id", ""),
                            title = obj.optString("title", ""),
                            mediaUrl = obj.optString("media_url", ""),
                            thumbnailUrl = obj.optString("thumbnail_url", ""),
                            isVideo = obj.optBoolean("is_video", false),
                            viewsCount = obj.optLong("views_count", 0L),
                            likesCount = obj.optLong("likes_count", 0L),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
                if (list.isNotEmpty()) {
                    _highlights.value = list
                    localStore.saveHighlights(list)
                }
            }

            val resPosts = client.get("/rest/v1/prompt_posts?select=*&order=created_at.desc")
            if (resPosts.isSuccess) {
                val array = JSONArray(resPosts.getOrNull() ?: "[]")
                val list = mutableListOf<PromptPost>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val bList = mutableListOf<PromptPostBlock>()
                    val bRaw = obj.opt("blocks")
                    val bArray = when (bRaw) {
                        is JSONArray -> bRaw
                        is String -> try { JSONArray(bRaw) } catch (_: Exception) { JSONArray() }
                        else -> JSONArray()
                    }
                    for (j in 0 until bArray.length()) {
                        val bObj = bArray.getJSONObject(j)
                        bList.add(PromptPostBlock(bObj.optString("id", "b_$j"), bObj.optString("type", "text"), bObj.optString("content", "")))
                    }
                    list.add(PromptPost(obj.optString("id", ""), obj.optString("title", ""), obj.optLong("created_at", 0L), obj.optLong("updated_at", 0L), bList))
                }
                if (list.isNotEmpty()) {
                    _promptPosts.value = list
                    localStore.savePromptPosts(list)
                }
            }
        } catch (_: Exception) {}
    }

    private suspend fun fetchUserPurchasesFromSupabase(userId: String) {
        try {
            val res = client.get("/rest/v1/user_courses?user_id=eq.$userId&select=course_id")
            if (res.isSuccess) {
                val array = JSONArray(res.getOrNull() ?: "[]")
                val set = mutableSetOf<String>()
                for (i in 0 until array.length()) {
                    val cId = array.getJSONObject(i).optString("course_id", "")
                    if (cId.isNotEmpty()) set.add(cId)
                }
                _directOwnedCourses.value = _directOwnedCourses.value + set
                recalculateOwnedCourses()
            }
        } catch (_: Exception) {}
    }

    suspend fun addCourse(course: Course, notifyUsers: Boolean = false): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val key = if (course.id.isNotEmpty()) course.id else "course_" + UUID.randomUUID().toString().take(8)
            val courseWithId = course.copy(id = key)

            val epArray = JSONArray()
            for (ep in courseWithId.episodes) {
                epArray.put(JSONObject().apply {
                    put("id", ep.id.ifEmpty { "ep_" + UUID.randomUUID().toString().take(6) })
                    put("episodeNumber", ep.episodeNumber)
                    put("title", ep.title)
                    put("description", ep.description)
                    put("videoUrl", ep.videoUrl)
                    put("duration", ep.duration)
                    put("notesUrl", ep.notesUrl)
                    put("isFree", ep.isFree)
                })
            }

            val payload = JSONObject().apply {
                put("id", key)
                put("title", courseWithId.title)
                put("category_id", courseWithId.categoryId)
                put("category_name", courseWithId.categoryName)
                put("description", courseWithId.description)
                put("price", courseWithId.price)
                put("original_price", courseWithId.originalPrice)
                put("discount_percent", courseWithId.discountPercent)
                put("banner_url", courseWithId.bannerUrl)
                put("video_url", courseWithId.videoUrl)
                put("notes_url", courseWithId.notesUrl)
                put("qr_url", courseWithId.qrUrl)
                put("upi_id", courseWithId.upiId)
                put("episodes", epArray)
                put("views_count", courseWithId.viewsCount)
                put("coupon20", courseWithId.coupon20)
                put("coupon50", courseWithId.coupon50)
                put("coupon100", courseWithId.coupon100)
                put("coupon20_qr", courseWithId.coupon20Qr)
                put("coupon50_qr", courseWithId.coupon50Qr)
                put("coupon100_qr", courseWithId.coupon100Qr)
                put("is_coming_soon", courseWithId.isComingSoon)
            }.toString()

            client.upsert("courses", payload)

            val isExistingCourse = _courses.value.any { it.id == key }
            val updated = _courses.value.filter { it.id != key }.toMutableList()
            updated.add(0, courseWithId)
            _courses.value = updated
            localStore.saveCourses(updated)

            if (!isExistingCourse || notifyUsers) {
                val notifMsg = if (!isExistingCourse) {
                    "Master a new skill! \"${courseWithId.title}\" has just been added. Enroll now to start learning!"
                } else {
                    "Update in \"${courseWithId.title}\": Course content has been updated. Check out what's new!"
                }
                val notif = AppNotification(
                    id = "notif_" + UUID.randomUUID().toString().take(8),
                    targetType = "ALL",
                    message = notifMsg,
                    link = "course_${courseWithId.id}",
                    timestamp = System.currentTimeMillis(),
                    icon = "fa-book"
                )
                sendNotification(notif)
                com.example.data.notification.FcmNotificationDispatcher.dispatchBroadcastContent(
                    context = context,
                    title = "Course Update: ${courseWithId.title}",
                    message = notifMsg,
                    link = "course_${courseWithId.id}"
                )
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCourse(course: Course, notifyUsers: Boolean = false): Result<Unit> = withContext(Dispatchers.IO) {
        addCourse(course, notifyUsers)
    }

    suspend fun deleteCourse(courseId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.delete("courses", "id=eq.$courseId")
            val updated = _courses.value.filter { it.id != courseId }
            _courses.value = updated
            localStore.saveCourses(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addEpisodeToCourse(courseId: String, episode: CourseEpisode): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val course = _courses.value.find { it.id == courseId }
                ?: return@withContext Result.failure(Exception("Course not found"))

            val epKey = if (episode.id.isNotEmpty()) episode.id else "ep_" + UUID.randomUUID().toString().take(8)
            val epNum = if (episode.episodeNumber > 0) episode.episodeNumber else (course.episodes.size + 1)
            val epWithId = episode.copy(id = epKey, episodeNumber = epNum)

            val updatedEpisodes = course.episodes.filter { it.id != epKey }.toMutableList()
            updatedEpisodes.add(epWithId)
            updatedEpisodes.sortBy { it.episodeNumber }

            val updatedCourse = course.copy(episodes = updatedEpisodes)
            addCourse(updatedCourse)

            val notif = AppNotification(
                id = "notif_" + UUID.randomUUID().toString().take(8),
                targetType = "ALL",
                message = "Fresh content in \"${course.title}\": Episode \"${epWithId.title}\" is now live. Watch now!",
                link = "course_$courseId",
                timestamp = System.currentTimeMillis(),
                icon = "fa-play"
            )
            sendNotification(notif)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEpisode(courseId: String, episode: CourseEpisode): Result<Unit> = withContext(Dispatchers.IO) {
        addEpisodeToCourse(courseId, episode)
    }

    suspend fun deleteEpisode(courseId: String, episodeId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val course = _courses.value.find { it.id == courseId } ?: return@withContext Result.success(Unit)
            val updatedCourse = course.copy(episodes = course.episodes.filter { it.id != episodeId })
            addCourse(updatedCourse)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addOrUpdateApp(app: StoreApp, notifyUsers: Boolean = false): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val key = if (app.id.isNotEmpty()) app.id else "app_" + UUID.randomUUID().toString().take(8)
            val appWithId = app.copy(id = key)

            val ssArray = JSONArray()
            appWithId.screenshots.forEach { ssArray.put(it) }

            val payload = JSONObject().apply {
                put("id", key)
                put("title", appWithId.title)
                put("category", appWithId.category)
                put("logo", appWithId.logo)
                put("screenshots", ssArray)
                put("description", appWithId.description)
                put("is_free", appWithId.isFree)
                put("price", appWithId.price)
                put("original_price", appWithId.originalPrice)
                put("discount_percent", appWithId.discountPercent)
                put("qr_code_url", appWithId.qrCodeUrl)
                put("download_url", appWithId.downloadUrl)
                put("rating", appWithId.rating)
                put("downloads_count", appWithId.downloadsCount)
                put("timestamp", appWithId.timestamp)
                put("upi_id", appWithId.upiId)
                put("size", appWithId.size)
                put("opens_count", appWithId.opensCount)
                put("coupon20", appWithId.coupon20)
                put("coupon50", appWithId.coupon50)
                put("coupon100", appWithId.coupon100)
                put("coupon20_qr", appWithId.coupon20Qr)
                put("coupon50_qr", appWithId.coupon50Qr)
                put("coupon100_qr", appWithId.coupon100Qr)
                put("version", appWithId.version)
                put("is_software", appWithId.isSoftware)
            }.toString()

            client.upsert("store_apps", payload)

            val existingApp = _apps.value.find { it.id == key }
            val isExistingApp = existingApp != null
            val downloadUrlChanged = existingApp != null && existingApp.downloadUrl != appWithId.downloadUrl && appWithId.downloadUrl.isNotEmpty()

            val current = _apps.value.filter { it.id != key }.toMutableList()
            current.add(0, appWithId)
            _apps.value = current
            localStore.saveApps(current)
            recalculateOwnedCourses()

            if (!isExistingApp || downloadUrlChanged || notifyUsers) {
                val notifMsg = when {
                    !isExistingApp && appWithId.isSoftware -> "\"${appWithId.title}\" software is now live. Explore features and download!"
                    !isExistingApp -> "Check out \"${appWithId.title}\" now available in the store. Explore features and download!"
                    downloadUrlChanged -> "New Download Link Update: '${appWithId.title}' download link has been updated. Download the latest version now!"
                    else -> "Update for '${appWithId.title}': Check out the latest updates in the store!"
                }
                val notifLink = if (appWithId.isSoftware) "software_${appWithId.id}" else "app_${appWithId.id}"
                val notif = AppNotification(
                    id = "notif_" + UUID.randomUUID().toString().take(8),
                    targetType = "ALL",
                    message = notifMsg,
                    link = notifLink,
                    timestamp = System.currentTimeMillis(),
                    icon = if (appWithId.isSoftware) "fa-laptop" else "fa-download"
                )
                sendNotification(notif)
                com.example.data.notification.FcmNotificationDispatcher.dispatchBroadcastContent(
                    context = context,
                    title = "Update: ${appWithId.title}",
                    message = notifMsg,
                    link = notifLink
                )
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteApp(appId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.delete("store_apps", "id=eq.$appId")
            val current = _apps.value.filter { it.id != appId }
            _apps.value = current
            localStore.saveApps(current)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addCategory(category: Category): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val key = if (category.id.isNotEmpty()) category.id else "cat_" + UUID.randomUUID().toString().take(6)
            val catWithId = category.copy(id = key)
            val payload = JSONObject().apply {
                put("id", key)
                put("name", catWithId.name)
                put("type", catWithId.type)
            }.toString()
            client.upsert("categories", payload)

            val updated = (_categories.value.filter { it.id != key } + catWithId).distinctBy { it.id }
            _categories.value = updated
            localStore.saveCategories(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addCategory(name: String, type: String = "COURSE"): Result<Unit> =
        addCategory(Category(name = name, type = type))

    suspend fun deleteCategory(categoryId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.delete("categories", "id=eq.$categoryId")
            val updated = _categories.value.filter { it.id != categoryId }
            _categories.value = updated
            localStore.saveCategories(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addPromotion(promotion: Promotion): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val key = if (promotion.id.isNotEmpty()) promotion.id else "promo_" + UUID.randomUUID().toString().take(6)
            val pWithId = promotion.copy(id = key)
            val payload = JSONObject().apply {
                put("id", key)
                put("img", pWithId.img)
                put("link", pWithId.link)
            }.toString()
            client.upsert("promotions", payload)

            val updated = _promotions.value.filter { it.id != key } + pWithId
            _promotions.value = updated
            localStore.savePromotions(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addPromotion(img: String, link: String): Result<Unit> =
        addPromotion(Promotion(img = img, link = link))

    suspend fun deletePromotion(promoId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.delete("promotions", "id=eq.$promoId")
            val updated = _promotions.value.filter { it.id != promoId }
            _promotions.value = updated
            localStore.savePromotions(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateLiveSession(live: LiveSession): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("id", "global")
                put("description", live.description)
                put("link", live.link)
                put("price", live.price)
                put("status", live.status)
            }.toString()
            client.upsert("live_session", payload)
            _liveSession.value = live
            localStore.saveLiveSession(live)

            if (live.isLive) {
                val notif = AppNotification(
                    id = "notif_" + UUID.randomUUID().toString().take(8),
                    targetType = "ALL",
                    message = "🔴 Live Session is NOW LIVE: '${live.description}'! Join the interactive stream now.",
                    link = live.link,
                    timestamp = System.currentTimeMillis(),
                    icon = "fa-video"
                )
                sendNotification(notif)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveAppSettings(settings: AppSettings): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("id", "global")
                put("data", JSONObject().apply {
                    put("appName", settings.appName)
                    put("appLogo", settings.appLogo)
                    put("supportLink", settings.supportLink)
                    put("policyText", settings.policyText)
                    put("featuredVideoUrl", settings.featuredVideoUrl)
                    put("featuredVideoTitle", settings.featuredVideoTitle)
                    put("featuredVideoThumbnail", settings.featuredVideoThumbnail)
                    put("featuredVideoDesc", settings.featuredVideoDesc)
                    put("homepageHeadline", settings.homepageHeadline)
                    put("homepageSubtitle", settings.homepageSubtitle)
                    put("showHomepageHeadline", settings.showHomepageHeadline)
                    put("showFeaturedVideo", settings.showFeaturedVideo)
                    put("latestVersionName", settings.latestVersionName)
                    put("latestVersionCode", settings.latestVersionCode)
                    put("updateDownloadUrl", settings.updateDownloadUrl)
                    put("updateReleaseNotes", settings.updateReleaseNotes)
                    put("isUpdateForce", settings.isUpdateForce)
                    put("quizTitle", settings.quizTitle)
                    put("quizSubtitle", settings.quizSubtitle)
                    put("quizDescription", settings.quizDescription)
                    put("quizBadge", settings.quizBadge)
                    put("homepageFootline", settings.homepageFootline)
                    put("homepageFootSubtitle", settings.homepageFootSubtitle)
                    put("showHomepageFootline", settings.showHomepageFootline)
                    put("promptPostsUrl", settings.promptPostsUrl)

                    val featArray = JSONArray()
                    settings.featuredCourseIds.forEach { featArray.put(it) }
                    put("featuredCourseIds", featArray)

                    val linksArray = JSONArray()
                    settings.supportLinks.forEach { link ->
                        linksArray.put(JSONObject().apply {
                            put("id", link.id)
                            put("title", link.title)
                            put("url", link.url)
                        })
                    }
                    put("supportLinks", linksArray)
                })
            }.toString()
            client.upsert("app_settings", payload)
            _appSettings.value = settings
            localStore.saveAppSettings(settings)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveAdminSettings(upi: String, qr: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("id", "global")
                put("upi", upi)
                put("qr", qr)
            }.toString()
            client.upsert("admin_settings", payload)
            val updated = AdminSettings(upi, qr)
            _adminSettings.value = updated
            localStore.saveAdminSettings(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveAdminSettings(settings: AdminSettings): Result<Unit> =
        saveAdminSettings(settings.upi, settings.qr)

    suspend fun updateFeaturedVideo(url: String, title: String, thumbnail: String = "", desc: String = ""): Result<Unit> = withContext(Dispatchers.IO) {
        val updated = _appSettings.value.copy(
            featuredVideoUrl = url,
            featuredVideoTitle = title,
            featuredVideoThumbnail = thumbnail.ifEmpty { _appSettings.value.featuredVideoThumbnail },
            featuredVideoDesc = desc.ifEmpty { _appSettings.value.featuredVideoDesc }
        )
        saveAppSettings(updated)
    }

    suspend fun sendNotification(notif: AppNotification): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val key = if (notif.id.isNotEmpty()) notif.id else "notif_" + UUID.randomUUID().toString().take(8)
            val n = notif.copy(id = key)

            val payload = JSONObject().apply {
                put("id", key)
                put("target_type", n.targetType)
                put("target_email", n.targetEmail)
                put("target_user_id", n.targetUserId)
                put("message", n.message)
                put("link", n.link)
                put("timestamp", n.timestamp)
                put("icon", n.icon)
            }.toString()

            client.upsert("notifications", payload)

            val updated = _notifications.value.toMutableList()
            updated.removeAll { it.id == key }
            updated.add(0, n)
            _notifications.value = updated
            localStore.saveNotifications(updated)

            // Mark as seen locally immediately so periodic sync loop does not fire it again
            localStore.markNotificationSeen(key)

            val isAdmin = authManager.isCurrentSessionAdmin()
            if (n.targetType == "ADMIN" && isAdmin) {
                AppNotificationHelper.showSystemNotification(
                    context,
                    if (n.link.contains("PAYMENTS")) "Payment Verification Alert 💰" else "Admin Alert 🔔",
                    n.message,
                    "admin",
                    n.link,
                    notificationKey = key
                )
            } else if (n.targetType == "ALL" && !isAdmin) {
                AppNotificationHelper.showSystemNotification(
                    context,
                    "MrAarif Store 🔔",
                    n.message,
                    "user",
                    n.link,
                    notificationKey = key
                )
            } else if (n.targetType == "SINGLE" && (n.targetUserId == currentUserId || n.targetEmail.equals(currentUserEmail, ignoreCase = true))) {
                AppNotificationHelper.showSystemNotification(
                    context,
                    "Course Alert 🎓",
                    n.message,
                    "user",
                    n.link,
                    notificationKey = key
                )
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun clearAllNotifications() {
        val effectiveUid = currentUserId.ifBlank { "guest" }
        val now = System.currentTimeMillis()
        localStore.setNotificationsClearedTimestamp(effectiveUid, now)
        localStore.clearSavedNotifications()
        _notifications.value = emptyList()
    }

    fun removeNotification(id: String) {
        val effectiveUid = currentUserId.ifBlank { "guest" }
        localStore.addClearedNotificationId(effectiveUid, id)
        val updated = _notifications.value.filter { it.id != id }
        _notifications.value = updated
        localStore.saveNotifications(updated)
    }

    suspend fun submitPaymentProof(
        userId: String,
        userEmail: String,
        courseId: String,
        courseTitle: String,
        amount: Double,
        utrNumber: String,
        userUpiId: String = ""
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val key = "pay_" + UUID.randomUUID().toString().take(8)
            val record = PaymentRecord(
                id = key,
                userId = userId,
                userEmail = userEmail,
                courseId = courseId,
                courseTitle = courseTitle,
                amount = amount,
                screenshot = utrNumber,
                transactionId = utrNumber,
                status = "PENDING",
                timestamp = System.currentTimeMillis(),
                userUpiId = userUpiId
            )

            val payload = JSONObject().apply {
                put("id", key)
                put("user_id", record.userId)
                put("user_email", record.userEmail)
                put("course_id", record.courseId)
                put("course_title", record.courseTitle)
                put("amount", record.amount)
                put("screenshot", record.screenshot)
                put("transaction_id", record.transactionId)
                put("status", record.status)
                put("timestamp", record.timestamp)
                put("user_upi_id", record.userUpiId)
            }.toString()

            client.upsert("payments", payload)

            val updated = _payments.value.toMutableList()
            updated.removeAll { it.id == key }
            updated.add(0, record)
            _payments.value = updated
            localStore.savePayments(updated)

            val adminNotif = AppNotification(
                id = "notif_" + UUID.randomUUID().toString().take(8),
                targetType = "ADMIN",
                targetEmail = "",
                message = "New Payment Verification Request: $userEmail submitted payment for '$courseTitle' (₹${"%.0f".format(amount)}). Please review and approve!",
                link = "PAYMENTS",
                timestamp = System.currentTimeMillis(),
                icon = "fa-credit-card"
            )
            sendNotification(adminNotif)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun processPayment(paymentId: String, userId: String, courseId: String, approve: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val status = if (approve) "APPROVED" else "REJECTED"

            val patchPayload = JSONObject().apply { put("status", status) }.toString()
            client.patch("payments", "id=eq.$paymentId", patchPayload)

            if (approve && userId.isNotEmpty() && courseId.isNotEmpty()) {
                val userCoursePayload = JSONObject().apply {
                    put("user_id", userId)
                    put("course_id", courseId)
                }.toString()
                client.upsert("user_courses", userCoursePayload)

                try {
                    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val unlockData = mapOf(
                        "userId" to userId,
                        "courseId" to courseId,
                        "status" to "APPROVED",
                        "timestamp" to com.google.firebase.Timestamp.now()
                    )
                    firestore.collection("user_unlocks")
                        .document("${userId}_${courseId}")
                        .set(unlockData, com.google.firebase.firestore.SetOptions.merge())
                } catch (_: Exception) {}
            }

            _payments.value = _payments.value.map {
                if (it.id == paymentId) it.copy(status = status) else it
            }
            localStore.savePayments(_payments.value)

            if (approve) {
                if (userId.isNotEmpty()) {
                    val userCourses = localStore.loadUserOwnedCourses(userId) + courseId
                    localStore.saveUserOwnedCourses(userId, userCourses)
                }
                if (userId.isNotEmpty() && currentUserId == userId) {
                    _directOwnedCourses.value = _directOwnedCourses.value + courseId
                }

                val payRecord = _payments.value.find { it.id == paymentId }
                val rawTitle = payRecord?.courseTitle?.ifEmpty {
                    _courses.value.find { it.id == courseId }?.title
                        ?: _apps.value.find { it.id == courseId }?.title
                        ?: "Course"
                } ?: "Course"
                val uEmail = payRecord?.userEmail ?: ""

                val matchedApp = _apps.value.find { it.id == courseId }
                val isSoftware = rawTitle.startsWith("[SOFTWARE]") || matchedApp?.isSoftware == true
                val isApp = rawTitle.startsWith("[APP]") || matchedApp != null
                val cleanName = rawTitle.replace("[APP]", "").replace("[SOFTWARE]", "").trim()

                val (notifTitle, notifMsg, notifLink) = when {
                    isSoftware -> Triple(
                        "Software Ready to Download! 💻",
                        "Congrats 🎉 Your Software \"$cleanName\" license is active. Download & install now!",
                        "software_$courseId"
                    )
                    isApp -> Triple(
                        "App Access Unlocked! 🎉",
                        "Congrats 🎉 Your App \"$cleanName\" is now unlocked. Download & enjoy!",
                        "app_$courseId"
                    )
                    else -> Triple(
                        "Course Access Granted! 🎓",
                        "Congrats 🎉 Your Course \"$cleanName\" is now unlocked. All lessons are ready for you. Start learning now!",
                        "course_$courseId"
                    )
                }

                val notif = AppNotification(
                    id = "notif_" + UUID.randomUUID().toString().take(8),
                    targetType = "SINGLE",
                    targetEmail = uEmail,
                    targetUserId = userId,
                    message = notifMsg,
                    link = notifLink,
                    timestamp = System.currentTimeMillis(),
                    icon = "fa-unlock"
                )
                sendNotification(notif)
                com.example.data.notification.FcmNotificationDispatcher.dispatchItemUnlocked(
                    context = context,
                    userId = userId,
                    rawTitle = rawTitle,
                    isSoftware = isSoftware,
                    isApp = isApp
                )
            }
            recalculateOwnedCourses()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unlockDirectly(courseId: String, userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val userCoursePayload = JSONObject().apply {
                put("user_id", userId)
                put("course_id", courseId)
            }.toString()
            client.upsert("user_courses", userCoursePayload)

            val updated = localStore.loadUserOwnedCourses(userId) + courseId
            localStore.saveUserOwnedCourses(userId, updated)
            if (currentUserId == userId) {
                _directOwnedCourses.value = _directOwnedCourses.value + courseId
            }
            recalculateOwnedCourses()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun unlockDirectly(userId: String, userEmail: String, courseId: String, courseTitle: String): Result<Unit> = withContext(Dispatchers.IO) {
        unlockDirectly(courseId, userId)
    }

    suspend fun unlockAppWithCoupon100(
        userId: String,
        userEmail: String,
        appId: String,
        appTitle: String,
        appVersion: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val latestVer = _appSettings.value.latestVersionName.trim().ifEmpty { "1.0.0" }
        localStore.saveCoupon100Unlock(
            userId = userId,
            itemId = appId,
            itemVersion = appVersion.trim().ifEmpty { "1.0.0" },
            appLatestVersion = latestVer,
            buildVersion = com.example.BuildConfig.VERSION_NAME
        )
        unlockDirectly(appId, userId)
    }

    suspend fun unlockCourseWithCoupon100(
        userId: String,
        userEmail: String,
        courseId: String,
        courseTitle: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val latestVer = _appSettings.value.latestVersionName.trim().ifEmpty { "1.0.0" }
        localStore.saveCoupon100Unlock(
            userId = userId,
            itemId = courseId,
            itemVersion = "1.0.0",
            appLatestVersion = latestVer,
            buildVersion = com.example.BuildConfig.VERSION_NAME
        )
        unlockDirectly(courseId, userId)
    }

    suspend fun sendUserChatMessage(
        message: String,
        userId: String = "",
        userName: String = "Student",
        userEmail: String = "",
        isPremium: Boolean = false,
        senderUid: String = userId,
        senderName: String = userName,
        senderEmail: String = userEmail
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val effectiveUid = if (senderUid.isNotEmpty()) senderUid else if (userId.isNotEmpty()) userId else currentUserId
            val effectiveName = if (senderName.isNotEmpty()) senderName else userName
            val effectiveEmail = if (senderEmail.isNotEmpty()) senderEmail else userEmail

            val msgId = "msg_" + UUID.randomUUID().toString().take(8)
            val chatMsg = SupportChatMessage(
                id = msgId,
                senderUid = effectiveUid,
                senderName = effectiveName.ifEmpty { "Student" },
                senderEmail = effectiveEmail,
                recipientUid = "admin",
                message = message,
                isFromAdmin = false,
                isUserPremium = isPremium,
                timestamp = System.currentTimeMillis()
            )

            val payload = JSONObject().apply {
                put("id", msgId)
                put("sender_uid", chatMsg.senderUid)
                put("sender_name", chatMsg.senderName)
                put("sender_email", chatMsg.senderEmail)
                put("recipient_uid", chatMsg.recipientUid)
                put("message", chatMsg.message)
                put("is_from_admin", chatMsg.isFromAdmin)
                put("is_user_premium", chatMsg.isUserPremium)
                put("timestamp", chatMsg.timestamp)
            }.toString()

            client.upsert("support_chats", payload)

            val currentMap = _supportMessages.value.toMutableMap()
            val list = (currentMap[effectiveUid] ?: emptyList()).toMutableList()
            list.add(chatMsg)
            currentMap[effectiveUid] = list
            _supportMessages.value = currentMap
            localStore.saveAllSupportChats(currentMap)

            val notif = AppNotification(
                id = "notif_" + UUID.randomUUID().toString().take(8),
                targetType = "ADMIN",
                message = "💬 Support Chat: New message from $effectiveName: '$message'",
                link = "MESSENGER",
                timestamp = System.currentTimeMillis(),
                icon = "fa-comment"
            )
            sendNotification(notif)

            com.example.data.notification.FcmNotificationDispatcher.dispatchSupportChatToAdmin(
                context = context,
                studentName = effectiveName,
                studentUid = effectiveUid,
                message = message
            )

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendAdminChatMessage(recipientUid: String = "", message: String = "", targetUserId: String = recipientUid): Result<Unit> = withContext(Dispatchers.IO) {
        val target = if (targetUserId.isNotEmpty()) targetUserId else recipientUid
        try {
            val msgId = "msg_" + UUID.randomUUID().toString().take(8)
            val chatMsg = SupportChatMessage(
                id = msgId,
                senderUid = "admin",
                senderName = "Aarif (Admin)",
                senderEmail = "aarifadmin@gmail.com",
                recipientUid = target,
                message = message,
                isFromAdmin = true,
                isUserPremium = false,
                timestamp = System.currentTimeMillis()
            )

            val payload = JSONObject().apply {
                put("id", msgId)
                put("sender_uid", chatMsg.senderUid)
                put("sender_name", chatMsg.senderName)
                put("sender_email", chatMsg.senderEmail)
                put("recipient_uid", chatMsg.recipientUid)
                put("message", chatMsg.message)
                put("is_from_admin", chatMsg.isFromAdmin)
                put("is_user_premium", chatMsg.isUserPremium)
                put("timestamp", chatMsg.timestamp)
            }.toString()

            client.upsert("support_chats", payload)

            val currentMap = _supportMessages.value.toMutableMap()
            val list = (currentMap[target] ?: emptyList()).toMutableList()
            list.add(chatMsg)
            currentMap[target] = list
            _supportMessages.value = currentMap
            localStore.saveAllSupportChats(currentMap)

            val notif = AppNotification(
                id = "notif_" + UUID.randomUUID().toString().take(8),
                targetType = "SINGLE",
                targetUserId = target,
                message = "🛡️ Admin Reply: $message",
                link = "student_support",
                timestamp = System.currentTimeMillis(),
                icon = "fa-comment"
            )
            sendNotification(notif)

            com.example.data.notification.FcmNotificationDispatcher.dispatchSupportReplyToUser(
                context = context,
                recipientUid = target,
                replyMessage = message
            )

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addHighlight(highlight: HighlightItem): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val key = if (highlight.id.isNotEmpty()) highlight.id else "hl_" + UUID.randomUUID().toString().take(6)
            val hlWithId = highlight.copy(id = key)
            val payload = JSONObject().apply {
                put("id", key)
                put("title", hlWithId.title)
                put("media_url", hlWithId.mediaUrl)
                put("thumbnail_url", hlWithId.thumbnailUrl)
                put("is_video", hlWithId.isVideo)
                put("views_count", hlWithId.viewsCount)
                put("likes_count", hlWithId.likesCount)
                put("timestamp", hlWithId.timestamp)
            }.toString()

            client.upsert("highlights", payload)

            val updated = _highlights.value.filter { it.id != key } + hlWithId
            _highlights.value = updated
            localStore.saveHighlights(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHighlight(highlightId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.delete("highlights", "id=eq.$highlightId")
            val updated = _highlights.value.filter { it.id != highlightId }
            _highlights.value = updated
            localStore.saveHighlights(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Shared counters (Android + iPhone ek hi Supabase count, same tables/columns):
    // server se fresh count padho, phir conditional PATCH (column=eq.puranaCount).
    // Beech me dusri taraf se count badha ho to PATCH khaali lautta hai aur fresh
    // count ke saath retry hota hai — kisi ka increment overwrite nahi hota.
    private suspend fun adjustCounter(table: String, id: String, column: String, delta: Long): Long? {
        if (id.isEmpty() || delta == 0L) return null
        val encodedId = java.net.URLEncoder.encode(id, "UTF-8").replace("+", "%20")
        repeat(4) {
            val res = client.get("/rest/v1/$table?id=eq.$encodedId&select=$column")
            if (!res.isSuccess) return null
            val arr = try { JSONArray(res.getOrNull() ?: "[]") } catch (_: Exception) { return null }
            if (arr.length() == 0) return null
            val current = arr.getJSONObject(0).optLong(column, 0L)
            val updated = (current + delta).coerceAtLeast(0L)
            if (updated == current) return current
            val payload = JSONObject().apply { put(column, updated) }.toString()
            val patchRes = client.patch(table, "id=eq.$encodedId&$column=eq.$current", payload)
            if (!patchRes.isSuccess) return null
            val applied = try { JSONArray(patchRes.getOrNull() ?: "[]").length() > 0 } catch (_: Exception) { false }
            if (applied) return updated
        }
        return null
    }

    suspend fun incrementHighlightView(highlightId: String) = withContext(Dispatchers.IO) {
        val current = _highlights.value.find { it.id == highlightId } ?: return@withContext
        _highlights.value = _highlights.value.map {
            if (it.id == highlightId) it.copy(viewsCount = it.viewsCount + 1) else it
        }
        val server = adjustCounter("highlights", highlightId, "views_count", 1L)
        if (server != null) {
            _highlights.value = _highlights.value.map {
                if (it.id == highlightId) it.copy(viewsCount = server) else it
            }
            localStore.saveHighlights(_highlights.value)
        }
    }

    suspend fun toggleHighlightLike(highlightId: String) = withContext(Dispatchers.IO) {
        val isLiked = _likedHighlights.value.contains(highlightId)
        val newSet = if (isLiked) _likedHighlights.value - highlightId else _likedHighlights.value + highlightId
        _likedHighlights.value = newSet
        localStore.saveLikedHighlights(newSet)

        val item = _highlights.value.find { it.id == highlightId } ?: return@withContext
        val delta = if (isLiked) -1L else 1L
        val optimistic = (item.likesCount + delta).coerceAtLeast(0L)
        _highlights.value = _highlights.value.map {
            if (it.id == highlightId) it.copy(likesCount = optimistic) else it
        }
        val server = adjustCounter("highlights", highlightId, "likes_count", delta)
        if (server != null) {
            _highlights.value = _highlights.value.map {
                if (it.id == highlightId) it.copy(likesCount = server) else it
            }
            localStore.saveHighlights(_highlights.value)
        }
    }

    fun savePromptPosts(posts: List<PromptPost>): Result<Unit> {
        val oldPosts = _promptPosts.value
        val newIds = posts.map { it.id }.toSet()
        val deletedPosts = oldPosts.filter { it.id !in newIds }

        _promptPosts.value = posts
        localStore.savePromptPosts(posts)

        scope.launch {
            try {
                // Delete removed posts from Supabase DB
                for (deleted in deletedPosts) {
                    if (deleted.id.isNotBlank()) {
                        client.delete("prompt_posts", "id=eq.${deleted.id}")
                    }
                }
                // Upsert current posts to Supabase DB
                for (p in posts) {
                    if (p.id.isBlank()) continue
                    val bArray = JSONArray()
                    p.blocks.forEach { b ->
                        bArray.put(JSONObject().apply {
                            put("id", b.id)
                            put("type", b.type)
                            put("content", b.content)
                        })
                    }
                    val payload = JSONObject().apply {
                        put("id", p.id)
                        put("title", p.title)
                        put("created_at", p.createdAt)
                        put("updated_at", p.updatedAt)
                        put("blocks", bArray)
                    }.toString()
                    client.upsert("prompt_posts", payload)
                }
            } catch (e: Exception) {
                android.util.Log.w("SupabaseDbManager", "Error saving/deleting prompt_posts: ${e.message}")
            }
        }
        return Result.success(Unit)
    }

    fun savePromptPostsJson(jsonArrayString: String): Result<Unit> {
        localStore.savePromptPostsJson(jsonArrayString)
        val parsed = localStore.jsonToPromptPosts(jsonArrayString)
        savePromptPosts(parsed)
        return Result.success(Unit)
    }

    fun deletePromptPost(postId: String): Result<Unit> {
        val updated = _promptPosts.value.filter { it.id != postId }
        _promptPosts.value = updated
        localStore.savePromptPosts(updated)
        scope.launch {
            try {
                if (postId.isNotBlank()) {
                    client.delete("prompt_posts", "id=eq.$postId")
                }
            } catch (e: Exception) {
                android.util.Log.w("SupabaseDbManager", "Error deleting prompt_post $postId: ${e.message}")
            }
        }
        return Result.success(Unit)
    }

    suspend fun addAdminRole(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim().lowercase()
            val record = AdminRoleRecord(email = cleanEmail, addedAt = System.currentTimeMillis(), isPrimary = false)
            val payload = JSONObject().apply {
                put("email", cleanEmail)
                put("added_at", record.addedAt)
                put("is_primary", false)
            }.toString()
            client.upsert("admin_emails", payload)

            val updated = (_adminEmails.value.filter { it.email != cleanEmail } + record).distinctBy { it.email }
            _adminEmails.value = updated
            localStore.saveAdminEmails(updated)
            authManager.setDynamicAdminEmails(updated.map { it.email })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeAdminRole(email: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim().lowercase()
            client.delete("admin_emails", "email=eq.$cleanEmail")
            val updated = _adminEmails.value.filter { it.email != cleanEmail }
            _adminEmails.value = updated
            localStore.saveAdminEmails(updated)
            authManager.setDynamicAdminEmails(updated.map { it.email })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordCourseView(courseId: String) = withContext(Dispatchers.IO) {
        val course = _courses.value.find { it.id == courseId } ?: return@withContext
        // Optimistic +1, phir Supabase courses.views_count par concurrent-safe
        // increment (iPhone incrementCourseViews jaisa hi, same table/column).
        _courses.value = _courses.value.map {
            if (it.id == courseId) it.copy(viewsCount = it.viewsCount + 1) else it
        }
        val server = adjustCounter("courses", courseId, "views_count", 1L)
        if (server != null) {
            _courses.value = _courses.value.map {
                if (it.id == courseId) it.copy(viewsCount = server) else it
            }
        }
    }

    suspend fun updateUserName(userId: String, newName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("id", userId)
                put("name", newName)
            }.toString()
            client.patch("users", "id=eq.$userId", payload)
            authManager.updateCurrentUserName(newName)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun syncAllLocalDataToSupabase(): Result<String> = withContext(Dispatchers.IO) {
        try {
            _courses.value.forEach { addCourse(it) }
            _apps.value.forEach { addOrUpdateApp(it) }
            _categories.value.forEach { addCategory(it) }
            _promotions.value.forEach { addPromotion(it) }
            saveAppSettings(_appSettings.value)
            saveAdminSettings(_adminSettings.value.upi, _adminSettings.value.qr)
            updateLiveSession(_liveSession.value)
            savePromptPosts(_promptPosts.value)
            _highlights.value.forEach { addHighlight(it) }
            Result.success("All catalog and settings successfully synced to Supabase!")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
