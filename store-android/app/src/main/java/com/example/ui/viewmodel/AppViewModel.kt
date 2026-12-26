package com.example.ui.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AuthState
import com.example.data.firebase.FirebaseAuthManager
import com.example.data.firebase.FirebaseDbManager
import com.example.data.model.AdminSettings
import com.example.data.model.AppNotification
import com.example.data.model.AppSettings
import com.example.data.model.Category
import com.example.data.model.Course
import com.example.data.model.LiveSession
import com.example.data.model.PaymentRecord
import com.example.data.model.PortalMode
import com.example.data.model.PromptPost
import com.example.data.model.Promotion
import com.example.data.model.StoreApp
import com.example.data.model.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableSharedFlow

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AdminTab {
    DASHBOARD,
    ANALYTICS,
    HOMEPAGE_CUSTOMIZER,
    APP_CONTROLS,
    COURSES,
    APPS,
    CATEGORIES,
    SLIDER,
    LIVE,
    PAYMENTS,
    NOTIFICATIONS,
    MANAGE_ADMINS,
    SETTINGS,
    MESSENGER,
    PROMPT_POSTS
}

enum class StudentTab {
    HOME,
    COURSES,
    APPS,
    SOFTWARE,
    PROFILE
}

data class AdminOverviewStats(
    val totalUsers: Int = 1,
    val activeCourses: Int = 0,
    val totalRevenue: Double = 0.0,
    val pendingPaymentsCount: Int = 0
)

data class FloatingPlayerState(
    val course: Course,
    val episode: com.example.data.model.CourseEpisode?,
    val videoUrl: String,
    val initialPositionSec: Long = 0L,
    val isPlaying: Boolean = true,
    val sharedWebView: android.webkit.WebView? = null
)

class AppViewModel(application: Application) : AndroidViewModel(application) {

    val localStore = com.example.data.local.LocalStore(application)
    val authManager = FirebaseAuthManager(application)
    val dbManager = FirebaseDbManager(application, authManager)

    // Auth & Navigation
    val authState: StateFlow<AuthState> = authManager.authState
    val portalMode = MutableStateFlow(PortalMode.ADMIN)
    val adminActiveTab = MutableStateFlow(AdminTab.DASHBOARD)
    val studentActiveTab = MutableStateFlow(StudentTab.HOME)

    // Data streams from DB
    val courses: StateFlow<List<Course>> = dbManager.courses
    val categories: StateFlow<List<Category>> = dbManager.categories
    val promotions: StateFlow<List<Promotion>> = dbManager.promotions
    val liveSession: StateFlow<LiveSession> = dbManager.liveSession
    val appSettings: StateFlow<AppSettings> = dbManager.appSettings
    val adminSettings: StateFlow<AdminSettings> = dbManager.adminSettings
    val payments: StateFlow<List<PaymentRecord>> = dbManager.payments
    val notifications: StateFlow<List<AppNotification>> = dbManager.notifications
    val userOwnedCourses: StateFlow<Set<String>> = dbManager.userOwnedCourses
    val adminEmails: StateFlow<List<com.example.data.model.AdminRoleRecord>> = dbManager.adminEmails
    val apps: StateFlow<List<StoreApp>> = dbManager.apps
    val promptPosts: StateFlow<List<PromptPost>> = dbManager.promptPosts

    // Filters & Search
    val searchQuery = MutableStateFlow("")
    val selectedCategoryFilter = MutableStateFlow("ALL")

    // UI Modals & Sheets
    val showDeviceConflictDialog = MutableStateFlow(false)

    init {
        dbManager.supabaseDb.onSessionConflictListener = {
            viewModelScope.launch {
                authManager.logout()
                showDeviceConflictDialog.value = true
            }
        }
    }
    val selectedCourseForDetail = MutableStateFlow<Course?>(null)
    val selectedCourseForPayment = MutableStateFlow<Course?>(null)
    val selectedAppForDetail = MutableStateFlow<StoreApp?>(null)
    val selectedAppForPayment = MutableStateFlow<StoreApp?>(null)
    val coursePaymentDiscountedPrice = MutableStateFlow<Double?>(null)
    val coursePaymentCouponQr = MutableStateFlow<String?>(null)
    val appPaymentDiscountedPrice = MutableStateFlow<Double?>(null)
    val appPaymentCouponQr = MutableStateFlow<String?>(null)

    // Pending Purchase when user triggers buy while unauthenticated
    val pendingCourseToBuy = MutableStateFlow<Course?>(null)
    val pendingAppToBuy = MutableStateFlow<StoreApp?>(null)
    val pendingPurchaseDiscount = MutableStateFlow<Double?>(null)
    val pendingPurchaseCouponQr = MutableStateFlow<String?>(null)
    val showAuthPromptForPurchase = MutableStateFlow(false)

    fun setPendingCoursePurchase(course: Course, discount: Double? = null, couponQr: String? = null) {
        pendingCourseToBuy.value = course
        pendingAppToBuy.value = null
        pendingPurchaseDiscount.value = discount
        pendingPurchaseCouponQr.value = couponQr
        showAuthPromptForPurchase.value = true
    }

    fun setPendingAppPurchase(app: StoreApp, discount: Double? = null, couponQr: String? = null) {
        pendingAppToBuy.value = app
        pendingCourseToBuy.value = null
        pendingPurchaseDiscount.value = discount
        pendingPurchaseCouponQr.value = couponQr
        showAuthPromptForPurchase.value = true
    }

    fun clearPendingPurchase() {
        pendingCourseToBuy.value = null
        pendingAppToBuy.value = null
        pendingPurchaseDiscount.value = null
        pendingPurchaseCouponQr.value = null
        showAuthPromptForPurchase.value = false
    }

    fun resumePendingPurchaseIfAny() {
        val course = pendingCourseToBuy.value
        val app = pendingAppToBuy.value
        val discount = pendingPurchaseDiscount.value
        val qr = pendingPurchaseCouponQr.value
        if (course != null) {
            coursePaymentDiscountedPrice.value = discount
            coursePaymentCouponQr.value = qr
            clearPendingPurchase()
            selectedCourseForPayment.value = course
        } else if (app != null) {
            appPaymentDiscountedPrice.value = discount
            appPaymentCouponQr.value = qr
            clearPendingPurchase()
            selectedAppForPayment.value = app
        }
    }
    val showAddCourseDialog = MutableStateFlow(false)
    val showAddAppDialog = MutableStateFlow(false)
    val showAddSoftwareDialog = MutableStateFlow(false)
    val editingApp = MutableStateFlow<StoreApp?>(null)
    val showAddCategoryDialog = MutableStateFlow(false)
    val showAddPromoDialog = MutableStateFlow(false)
    val showEditProfileDialog = MutableStateFlow(false)
    val showPolicyDialog = MutableStateFlow(false)
    val showNotificationSheet = MutableStateFlow(false)
    val previewScreenshotUrl = MutableStateFlow<String?>(null)
    val showSuccessCelebration = MutableStateFlow(false)
    val selectedCourseForEpisodes = MutableStateFlow<Course?>(null)
    val targetEpisodeToPlay = MutableStateFlow<com.example.data.model.CourseEpisode?>(null)
    val editingCourse = MutableStateFlow<Course?>(null)
    val editingEpisode = MutableStateFlow<com.example.data.model.CourseEpisode?>(null)
    val pendingVerificationTimestamps = MutableStateFlow<Map<String, Long>>(emptyMap())
    val watchedEpisodes = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    val userAvatar = MutableStateFlow<String>("")

    // Course episode playback state for content protection
    val isCourseEpisodePlaying = MutableStateFlow(false)

    // Floating Mini Video Player
    val floatingPlayerState = MutableStateFlow<FloatingPlayerState?>(null)

    // Support Chat & Messenger
    val supportMessages: StateFlow<Map<String, List<com.example.data.model.SupportChatMessage>>> = dbManager.supportMessages
    val showSupportChatDialog = MutableStateFlow(false)
    val selectedChatUserForAdmin = MutableStateFlow<String?>(null)
    val userChatCooldownSeconds = MutableStateFlow(0)

    // Creator Quiz
    val showCreatorQuizDialog = MutableStateFlow(false)
    val userQuizPoints = MutableStateFlow(0)

    // Email verification state
    val pendingVerificationEmail = MutableStateFlow<String?>(null)
    val showVerificationDialog = MutableStateFlow(false)

    // Prompt & Posts WebView Dialog & Screen
    val showPromptPostsDialog = MutableStateFlow(false)
    val promptPostsInitialMode = MutableStateFlow("user") // "user" or "admin"
    val promptPostsInitialPostId = MutableStateFlow<String?>(null)

    fun openPromptPostsForAdmin() {
        promptPostsInitialMode.value = "admin"
        promptPostsInitialPostId.value = null
        showPromptPostsDialog.value = true
    }

    fun openPromptPostsForUser(postId: String? = null) {
        promptPostsInitialMode.value = "user"
        promptPostsInitialPostId.value = postId
        if (!postId.isNullOrBlank()) {
            recordPromptPostView(postId)
        }
        showPromptPostsDialog.value = true
    }

    fun closePromptPosts() {
        showPromptPostsDialog.value = false
        promptPostsInitialPostId.value = null
    }

    fun getPromptPostsJson(): String {
        return dbManager.localStore.promptPostsToJson(dbManager.promptPosts.value)
    }

    fun savePromptPostsJson(jsonStr: String) {
        dbManager.savePromptPostsJson(jsonStr)
    }

    fun savePromptPosts(posts: List<PromptPost>) {
        dbManager.savePromptPosts(posts)
    }

    fun deletePromptPost(postId: String) {
        dbManager.deletePromptPost(postId)
    }

    // Theme Mode ("SYSTEM", "LIGHT", "DARK")
    val themeMode = MutableStateFlow(localStore.getThemeMode())

    fun setThemeMode(mode: String) {
        val safeMode = when (mode.uppercase()) {
            "LIGHT" -> "LIGHT"
            "DARK" -> "DARK"
            else -> "SYSTEM"
        }
        themeMode.value = safeMode
        localStore.saveThemeMode(safeMode)
    }

    fun toggleTheme(isCurrentlyDark: Boolean) {
        val newMode = if (isCurrentlyDark) "LIGHT" else "DARK"
        setThemeMode(newMode)
    }

    // Watch History (YouTube style compact horizontal row + view all)
    val watchHistory = MutableStateFlow<List<com.example.data.model.WatchHistoryItem>>(emptyList())
    val showWatchHistoryDialog = MutableStateFlow(false)

    // Highlights & Reels
    val highlights: StateFlow<List<com.example.data.model.HighlightItem>> = dbManager.highlights
    val likedHighlights: StateFlow<Set<String>> = dbManager.likedHighlights
    val selectedHighlightForReel = MutableStateFlow<com.example.data.model.HighlightItem?>(null)
    val showAllHighlightsReel = MutableStateFlow(false)
    val showAllHighlightsSection = MutableStateFlow(false)
    val showAddHighlightDialog = MutableStateFlow(false)
    val isInPipMode = MutableStateFlow(false)

    // Check for App Update & Downloads Portal
    val showUpdateDialog = MutableStateFlow(false)
    val showDownloadsWebViewDialog = MutableStateFlow(false)
    val showDownloadsHistoryDialog = MutableStateFlow(false)
    val downloadedFiles = MutableStateFlow<List<com.example.data.model.DownloadedFileRecord>>(emptyList())
    val downloadQueue = MutableStateFlow<List<com.example.data.model.DownloadQueueItem>>(emptyList())
    val appDownloadProgress = MutableStateFlow<Map<String, com.example.data.model.AppDownloadProgress>>(emptyMap())
    val isOnline = MutableStateFlow(com.example.data.notification.AppNotificationHelper.isOnline(getApplication()))

    // Toast Events
    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    // Read notification IDs
    private val _readNotificationIds = MutableStateFlow<Set<String>>(emptySet())
    val readNotificationIds: StateFlow<Set<String>> = _readNotificationIds.asStateFlow()

    val clearedNotificationIds = MutableStateFlow<Set<String>>(localStore.getClearedNotificationIds("guest"))
    val notificationsClearedTime = MutableStateFlow<Long>(localStore.getNotificationsClearedTimestamp("guest"))

    // Calculated Overview Stats for Admin Dashboard (excludes deleted courses/apps)
    val adminStats: StateFlow<AdminOverviewStats> = combine(
        dbManager.totalUsersCount,
        courses,
        apps,
        payments
    ) { usersCount, courseList, appList, paymentList ->
        val activeCourseIds = courseList.map { it.id }.toSet()
        val activeAppIds = appList.map { it.id }.toSet()
        val activeCourseTitles = courseList.map { it.title.trim().lowercase() }.toSet()
        val activeAppTitles = appList.map { it.title.trim().lowercase() }.toSet()

        var revenue = 0.0
        var pendingCount = 0
        for (p in paymentList) {
            val cleanTitle = p.courseTitle.replace("[APP]", "").trim().lowercase()
            val matchesActive = activeCourseIds.contains(p.courseId) ||
                    activeAppIds.contains(p.courseId) ||
                    activeCourseTitles.contains(cleanTitle) ||
                    activeAppTitles.contains(cleanTitle)

            if (matchesActive) {
                if (p.status == "APPROVED") {
                    revenue += p.amount
                } else if (p.status == "PENDING") {
                    pendingCount++
                }
            }
        }
        AdminOverviewStats(
            totalUsers = usersCount,
            activeCourses = courseList.size,
            totalRevenue = revenue,
            pendingPaymentsCount = pendingCount
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AdminOverviewStats()
    )

    init {
        setupNetworkListener()
        loadDownloadedFiles()
        // Sync active downloads from singleton AppDownloadHelper immediately
        appDownloadProgress.value = com.example.data.util.AppDownloadHelper.activeDownloadsFlow.value
        viewModelScope.launch {
            com.example.data.util.AppDownloadHelper.activeDownloadsFlow.collect { flowMap ->
                val current = appDownloadProgress.value.toMutableMap()
                val activeKeys = flowMap.keys
                val toRemove = current.keys.filter { it !in activeKeys && current[it]?.isCompleted != true && current[it]?.isFailed != true }
                toRemove.forEach { current.remove(it) }
                flowMap.forEach { (k, v) -> current[k] = v }
                appDownloadProgress.value = current
                if (flowMap.values.any { it.isCompleted }) {
                    loadDownloadedFiles()
                }
            }
        }
        viewModelScope.launch {
            authState.collect { state ->
                if (state is AuthState.Authenticated) {
                    dbManager.setCurrentUser(state.user.uid, state.user.email)
                    watchedEpisodes.value = localStore.getAllWatchedEpisodes(state.user.uid)
                    userAvatar.value = localStore.getProfileAvatar(state.user.uid)
                    userQuizPoints.value = localStore.getQuizPoints(state.user.uid)
                    clearedNotificationIds.value = localStore.getClearedNotificationIds(state.user.uid)
                    notificationsClearedTime.value = localStore.getNotificationsClearedTimestamp(state.user.uid)
                    loadDownloadedFiles()
                    resumePendingPurchaseIfAny()
                } else {
                    dbManager.clearCurrentUser()
                    watchedEpisodes.value = emptyMap()
                    userAvatar.value = localStore.getProfileAvatar("")
                    userQuizPoints.value = 0
                    clearedNotificationIds.value = localStore.getClearedNotificationIds("guest")
                    notificationsClearedTime.value = localStore.getNotificationsClearedTimestamp("guest")
                    loadDownloadedFiles()
                }
            }
        }
        viewModelScope.launch {
            dbManager.adminEmails.collect { list ->
                authManager.setDynamicAdminEmails(list.map { it.email })
            }
        }

        // Ticker for user support chat cooldown (30 seconds)
        viewModelScope.launch {
            while (true) {
                val state = authState.value
                if (state is AuthState.Authenticated) {
                    val lastTs = localStore.getLastUserChatTimestamp(state.user.uid)
                    val elapsed = System.currentTimeMillis() - lastTs
                    if (lastTs != 0L && elapsed < 15_000) {
                        userChatCooldownSeconds.value = (((15_000 - elapsed) / 1000) + 1).toInt().coerceIn(1, 15)
                    } else {
                        userChatCooldownSeconds.value = 0
                    }
                } else {
                    userChatCooldownSeconds.value = 0
                }
                kotlinx.coroutines.delay(1000)
            }
        }

        // SMART NOTIFICATION SCHEDULER:
        // 1. Users who purchased courses: Reminders every 5-10 hours to complete their unfinished episodes.
        // 2. Non-buyers: Daily notifications (strictly 2-3 per day max) highlighting free preview episodes and featured courses.
        viewModelScope.launch {
            // Initial warm-up delay
            kotlinx.coroutines.delay(30_000)
            while (true) {
                try {
                    val state = authState.value
                    if (state is AuthState.Authenticated && state.role != com.example.data.model.UserRole.ADMIN) {
                        val uid = state.user.uid
                        val ownedIds = dbManager.userOwnedCourses.value
                        val now = System.currentTimeMillis()

                        if (ownedIds.isNotEmpty()) {
                            // CASE 1: USER HAS PURCHASED COURSES
                            // Check if 5 to 10 hours have passed since last reminder (we check 5 hours minimum)
                            val lastReminder = localStore.getLastBuyerReminderTime(uid)
                            val fiveHoursMs = 5 * 3600 * 1000L
                            if (lastReminder == 0L || (now - lastReminder) >= fiveHoursMs) {
                                val availableCourses = courses.value.filter { ownedIds.contains(it.id) }
                                val userWatched = watchedEpisodes.value

                                // Find a course with unwatched episodes
                                var selectedCourse: Course? = null
                                var selectedEpTitle = "your next lesson"

                                for (c in availableCourses) {
                                    val watchedInC = userWatched[c.id] ?: emptySet()
                                    val unwatchedEp = c.episodes.firstOrNull { !watchedInC.contains(it.id) }
                                    if (unwatchedEp != null) {
                                        selectedCourse = c
                                        selectedEpTitle = unwatchedEp.title
                                        break
                                    }
                                }

                                if (selectedCourse == null) {
                                    selectedCourse = availableCourses.firstOrNull()
                                }

                                if (selectedCourse != null) {
                                    com.example.data.notification.AppNotificationHelper.notifyEnrolledCourseReminder(
                                        context = getApplication(),
                                        episodeTitle = selectedEpTitle,
                                        courseTitle = selectedCourse.title
                                    )
                                    localStore.setLastBuyerReminderTime(uid, now)
                                }
                            }
                        } else {
                            // CASE 2: USER HAS NOT PURCHASED COURSES (NON-BUYER)
                            // Strict rule: Max 2 to 3 notifications per user per day!
                            val dailyCount = localStore.getDailyNonBuyerNotificationCount(uid)
                            val lastTime = localStore.getLastNonBuyerNotificationTime(uid)
                            val fourHoursMs = 4 * 3600 * 1000L

                            if (dailyCount < 3 && (lastTime == 0L || (now - lastTime) >= fourHoursMs)) {
                                val availableCourses = courses.value
                                // Prefer finding a course with a free preview episode
                                val courseWithFree = availableCourses.firstOrNull { it.episodes.any { ep -> ep.isFree } }
                                if (courseWithFree != null) {
                                    val freeEp = courseWithFree.episodes.firstOrNull { it.isFree }
                                    val epTitle = freeEp?.title ?: "Free Preview"
                                    com.example.data.notification.AppNotificationHelper.notifyFreeEpisodeAvailable(
                                        context = getApplication(),
                                        episodeTitle = epTitle,
                                        courseTitle = courseWithFree.title
                                    )
                                } else if (availableCourses.isNotEmpty()) {
                                    val featured = availableCourses.shuffled().first()
                                    com.example.data.notification.AppNotificationHelper.notifyFeaturedCourse(
                                        context = getApplication(),
                                        courseTitle = featured.title,
                                        price = featured.price
                                    )
                                }
                                localStore.incrementDailyNonBuyerNotificationCount(uid)
                                localStore.setLastNonBuyerNotificationTime(uid, now)
                            }
                        }
                    }
                } catch (_: Exception) {}
                // Re-check every 15 minutes in background
                kotlinx.coroutines.delay(15 * 60 * 1000L)
            }
        }

        // Listen for pending deep links when apps or courses load
        viewModelScope.launch {
            apps.collect { currentApps ->
                val pending = pendingDeepLink
                if (pending != null && currentApps.isNotEmpty()) {
                    val cleanUrl = pending.first.trim()
                    if (cleanUrl.startsWith("app_") || cleanUrl.startsWith("software_")) {
                        val appId = cleanUrl.removePrefix("software_").removePrefix("app_")
                        val found = currentApps.find {
                            it.id.equals(appId, ignoreCase = true) ||
                            it.id.equals(cleanUrl, ignoreCase = true) ||
                            it.title.equals(appId, ignoreCase = true) ||
                            (appId.length > 2 && it.title.contains(appId, ignoreCase = true))
                        }
                        if (found != null) {
                            selectedAppForDetail.value = found
                            pendingDeepLink = null
                        }
                    }
                }
            }
        }

        viewModelScope.launch {
            courses.collect { currentCourses ->
                val pending = pendingDeepLink
                if (pending != null && currentCourses.isNotEmpty()) {
                    val cleanUrl = pending.first.trim()
                    val courseTarget = if (cleanUrl.startsWith("course_")) cleanUrl.removePrefix("course_") else cleanUrl
                    val found = currentCourses.find {
                        it.id.equals(courseTarget, ignoreCase = true) ||
                        it.id.equals(cleanUrl, ignoreCase = true) ||
                        (courseTarget.isNotEmpty() && it.title.contains(courseTarget, ignoreCase = true))
                    }
                    if (found != null) {
                        selectedCourseForDetail.value = found
                        pendingDeepLink = null
                    }
                }
            }
        }
    }

    // Episode watch progress tracking
    fun markEpisodeWatched(courseId: String, episodeId: String) {
        val user = (authState.value as? AuthState.Authenticated)?.user ?: return
        localStore.setEpisodeWatched(user.uid, courseId, episodeId, true)
        val currentSet = watchedEpisodes.value[courseId] ?: emptySet()
        watchedEpisodes.value = watchedEpisodes.value + (courseId to (currentSet + episodeId))
    }

    fun toggleEpisodeWatched(courseId: String, episodeId: String) {
        val user = (authState.value as? AuthState.Authenticated)?.user ?: return
        val currentSet = watchedEpisodes.value[courseId] ?: emptySet()
        val isWatched = currentSet.contains(episodeId)
        val nextWatched = !isWatched
        localStore.setEpisodeWatched(user.uid, courseId, episodeId, nextWatched)
        val newSet = if (nextWatched) currentSet + episodeId else currentSet - episodeId
        watchedEpisodes.value = watchedEpisodes.value + (courseId to newSet)
    }

    fun showToast(message: String) {
        viewModelScope.launch {
            _toastEvent.emit(message)
        }
    }

    fun markNotificationAsRead(id: String) {
        _readNotificationIds.value = _readNotificationIds.value + id
    }

    fun markAllNotificationsRead() {
        val allIds = notifications.value.map { it.id }.toSet()
        _readNotificationIds.value = _readNotificationIds.value + allIds
    }

    fun clearAllSavedNotifications() {
        val uid = (authState.value as? AuthState.Authenticated)?.user?.uid ?: "guest"
        val now = System.currentTimeMillis()
        localStore.setNotificationsClearedTimestamp(uid, now)
        localStore.clearSavedNotifications()
        notificationsClearedTime.value = now
        clearedNotificationIds.value = emptySet()
        dbManager.clearAllNotifications()
        showToast("All notifications cleared")
    }

    fun clearSavedNotification(id: String) {
        val uid = (authState.value as? AuthState.Authenticated)?.user?.uid ?: "guest"
        localStore.addClearedNotificationId(uid, id)
        clearedNotificationIds.value = clearedNotificationIds.value + id
        dbManager.removeNotification(id)
        showToast("Notification removed")
    }

    // Auth actions
    fun handleLogin(email: String, pass: String) {
        val appContext = getApplication<Application>()
        if (!com.example.data.notification.AppNotificationHelper.isOnline(appContext)) {
            showToast("Please connect to internet")
            return
        }
        viewModelScope.launch {
            val result = authManager.login(email, pass)
            result.onSuccess { user ->
                showToast("Welcome ${user.name}!")
                initNotifications(user.uid, user.role)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Login failed"
                if (msg.contains("internet", ignoreCase = true) ||
                    msg.contains("network", ignoreCase = true) ||
                    msg.contains("timeout", ignoreCase = true) ||
                    msg.contains("resolve host", ignoreCase = true)) {
                    showToast("Please connect to internet")
                } else {
                    showToast(msg)
                }
            }
        }
    }

    fun login(email: String, pass: String) {
        handleLogin(email, pass)
    }

    fun handleUnifiedLogin(name: String, email: String, pass: String) {
        val appContext = getApplication<Application>()
        if (!com.example.data.notification.AppNotificationHelper.isOnline(appContext)) {
            showToast("Please connect to internet")
            return
        }
        val cleanEmail = email.trim().lowercase()
        val emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}\$".toRegex()
        if (cleanEmail.isEmpty() || !emailPattern.matches(cleanEmail)) {
            showToast("Invalid email address")
            return
        }
        if (pass.length < 6) {
            showToast("Password must be at least 6 characters")
            return
        }
        viewModelScope.launch {
            // Login first (admin check included); a new account is created
            // only when the account is not found and a name was filled in
            val loginResult = authManager.loginOrRegister(name, cleanEmail, pass)
            if (loginResult.isSuccess) {
                val user = loginResult.getOrNull()!!
                showToast("Welcome ${user.name}!")
                initNotifications(user.uid, user.role)
            } else {
                val err = loginResult.exceptionOrNull()
                val msg = err?.localizedMessage ?: "Login failed"
                if (msg.contains("internet", ignoreCase = true) ||
                    msg.contains("network", ignoreCase = true) ||
                    msg.contains("timeout", ignoreCase = true) ||
                    msg.contains("resolve host", ignoreCase = true)) {
                    showToast("Please connect to internet")
                } else {
                    showToast(msg)
                }
            }
        }
    }

    fun initNotifications(userId: String, role: String) {
        val appContext = getApplication<Application>()
        val prefs = appContext.getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE)
        val token = prefs.getString("fcm_token", "") ?: ""
        if (token.isNotEmpty()) {
            com.example.data.notification.AppNotificationHelper.saveTokenToBackend(userId, role, token)
        }
        com.example.data.notification.AppNotificationHelper.flushPendingNotifications(appContext)
    }


    fun removeTokenOnLogout() {
        val currentUser = (authState.value as? AuthState.Authenticated)?.user
        if (currentUser != null) {
            com.example.data.notification.AppNotificationHelper.removeTokenOnLogout(currentUser.uid)
        }
    }

    fun registerStudent(name: String, email: String, pass: String) {
        val appContext = getApplication<Application>()
        if (!com.example.data.notification.AppNotificationHelper.isOnline(appContext)) {
            showToast("Please connect to internet")
            return
        }
        val cleanEmail = email.trim().lowercase()
        val emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}\$".toRegex()
        if (cleanEmail.isEmpty() || !emailPattern.matches(cleanEmail)) {
            showToast("Invalid email address")
            return
        }
        if (pass.length < 6) {
            showToast("Password must be at least 6 characters")
            return
        }
        viewModelScope.launch {
            val result = authManager.registerStudent(name, cleanEmail, pass)
            result.onSuccess { user ->
                showToast("Welcome ${user.name}!")
                initNotifications(user.uid, user.role)
            }.onFailure { err ->
                val rawMsg = err.localizedMessage ?: "Invalid email address"
                val cleanMsg = when {
                    rawMsg.contains("invalid format", ignoreCase = true) ||
                    rawMsg.contains("validation_failed", ignoreCase = true) ||
                    rawMsg.contains("Unable to validate email", ignoreCase = true) ||
                    rawMsg.contains("invalid email", ignoreCase = true) -> "Invalid email address"
                    rawMsg.contains("Password should be at least", ignoreCase = true) -> "Password must be at least 6 characters"
                    rawMsg.contains("already registered", ignoreCase = true) ||
                    rawMsg.contains("already exists", ignoreCase = true) ->
                        "Account already exists with this email. Please log in with your correct password."
                    else -> rawMsg
                }
                showToast(cleanMsg)
            }
        }
    }

    fun loginWithGoogle(email: String, name: String = "") {
        val appContext = getApplication<Application>()
        if (!com.example.data.notification.AppNotificationHelper.isOnline(appContext)) {
            showToast("Please connect to internet")
            return
        }
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isEmpty()) {
            showToast("Google email address is required")
            return
        }
        viewModelScope.launch {
            val result = authManager.loginWithGoogle(cleanEmail, name)
            result.onSuccess { user ->
                showToast("Welcome ${user.name}!")
                initNotifications(user.uid, user.role)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Google sign-in failed"
                showToast(msg)
            }
        }
    }

    fun resendVerificationEmail(email: String) {
        val appContext = getApplication<Application>()
        if (!com.example.data.notification.AppNotificationHelper.isOnline(appContext)) {
            showToast("Please connect to internet")
            return
        }
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isEmpty()) {
            showToast("Please enter your email address")
            return
        }
        viewModelScope.launch {
            val result = authManager.resendVerificationEmail(cleanEmail)
            result.onSuccess { msg ->
                showToast(msg)
            }.onFailure { err ->
                showToast(err.localizedMessage ?: "Failed to resend email")
            }
        }
    }

    fun logout() {
        removeTokenOnLogout()
        authManager.logout()
        dbManager.clearCurrentUser()
        selectedCourseForDetail.value = null
        selectedCourseForPayment.value = null
        studentActiveTab.value = StudentTab.HOME
        pendingVerificationTimestamps.value = emptyMap()
        showToast("Logged out")
    }


    // Admin DB Mutations
    fun addCategory(name: String, type: String = "COURSE") {
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            showToast("Enter a category name")
            return
        }
        val cleanType = type.trim().uppercase().ifEmpty { "COURSE" }
        viewModelScope.launch {
            try {
                dbManager.addCategory(cleanName, cleanType).onSuccess {
                    showToast("$cleanType category created")
                    showAddCategoryDialog.value = false
                }.onFailure {
                    showToast("Failed to create category: ${it.localizedMessage}")
                }
            } catch (e: Exception) {
                showToast("Error creating category: ${e.localizedMessage}")
            }
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            dbManager.deleteCategory(id).onSuccess {
                showToast("Category deleted")
            }.onFailure {
                showToast("Failed to delete category")
            }
        }
    }

    fun addCourse(course: Course, notifyUsers: Boolean = false) {
        if (course.title.isBlank()) {
            showToast("Course title is required")
            return
        }
        viewModelScope.launch {
            dbManager.addCourse(course, notifyUsers).onSuccess {
                showToast("Course published")
                showAddCourseDialog.value = false
            }.onFailure {
                showToast("Failed to save course")
            }
        }
    }

    fun deleteCourse(id: String) {
        viewModelScope.launch {
            dbManager.deleteCourse(id).onSuccess {
                showToast("Course removed")
            }.onFailure {
                showToast("Failed to remove course")
            }
        }
    }

    fun updateCourse(course: Course, notifyUsers: Boolean = false) {
        if (course.title.isBlank()) {
            showToast("Course title is required")
            return
        }
        viewModelScope.launch {
            dbManager.updateCourse(course, notifyUsers).onSuccess {
                showToast("Course details updated")
                editingCourse.value = null
            }.onFailure {
                showToast("Failed to update course")
            }
        }
    }

    fun updateEpisode(courseId: String, episode: com.example.data.model.CourseEpisode) {
        if (episode.title.isBlank()) {
            showToast("Episode title is required")
            return
        }
        viewModelScope.launch {
            dbManager.updateEpisode(courseId, episode).onSuccess {
                showToast("Episode updated successfully")
                editingEpisode.value = null
                selectedCourseForEpisodes.value = courses.value.find { it.id == courseId }
            }.onFailure {
                showToast("Failed to update episode")
            }
        }
    }

    fun triggerLearningReminder(courseTitle: String, episodeTitle: String) {
        viewModelScope.launch {
            com.example.data.notification.AppNotificationHelper.notifyLearningReminder(
                getApplication(),
                episodeTitle,
                courseTitle
            )
            showToast("Reminder sent to keep learning!")
        }
    }

    fun addPromotion(img: String, link: String) {
        if (img.isBlank()) {
            showToast("Banner image URL is required")
            return
        }
        viewModelScope.launch {
            dbManager.addPromotion(img.trim(), link.trim()).onSuccess {
                showToast("Banner slide added")
                showAddPromoDialog.value = false
            }.onFailure {
                showToast("Failed to add banner")
            }
        }
    }

    fun deletePromotion(id: String) {
        viewModelScope.launch {
            dbManager.deletePromotion(id).onSuccess {
                showToast("Banner removed")
            }
        }
    }

    fun addHighlight(item: com.example.data.model.HighlightItem) {
        viewModelScope.launch {
            dbManager.addHighlight(item)
            showToast("Highlight added successfully!")
            showAddHighlightDialog.value = false
        }
    }

    fun deleteHighlight(id: String) {
        viewModelScope.launch {
            dbManager.deleteHighlight(id)
            showToast("Highlight removed")
        }
    }

    fun incrementHighlightView(id: String) {
        viewModelScope.launch {
            dbManager.incrementHighlightView(id)
        }
    }

    fun toggleHighlightLike(id: String) {
        viewModelScope.launch {
            dbManager.toggleHighlightLike(id)
        }
    }

    fun updateAppSettings(
        appName: String,
        logo: String,
        support: String,
        policy: String,
        videoUrl: String = "",
        videoTitle: String = "",
        videoThumbnail: String = "",
        videoDesc: String = "",
        headline: String = "",
        subtitle: String = "",
        showHeadline: Boolean = true,
        showVideo: Boolean = true,
        updateVersion: String = "",
        updateCode: Int = 0,
        updateUrl: String = "",
        updateNotes: String = "",
        isForce: Boolean = false,
        footline: String = "",
        footSubtitle: String = "",
        showFootline: Boolean = true,
        promptPostsUrl: String = ""
    ) {
        viewModelScope.launch {
            val current = appSettings.value
            val settings = AppSettings(
                appName = appName.trim(),
                appLogo = logo.trim(),
                supportLink = support.trim(),
                policyText = policy.trim(),
                featuredVideoUrl = if (videoUrl.isNotEmpty()) videoUrl.trim() else current.featuredVideoUrl,
                featuredVideoTitle = if (videoTitle.isNotEmpty()) videoTitle.trim() else current.featuredVideoTitle,
                featuredVideoThumbnail = if (videoThumbnail.isNotEmpty()) videoThumbnail.trim() else current.featuredVideoThumbnail,
                featuredVideoDesc = if (videoDesc.isNotEmpty()) videoDesc.trim() else current.featuredVideoDesc,
                homepageHeadline = headline.trim(),
                homepageSubtitle = subtitle.trim(),
                showHomepageHeadline = showHeadline,
                showFeaturedVideo = showVideo,
                latestVersionName = if (updateVersion.isNotEmpty()) updateVersion.trim() else current.latestVersionName,
                latestVersionCode = if (updateCode > 0) updateCode else current.latestVersionCode,
                updateDownloadUrl = if (updateUrl.isNotEmpty()) updateUrl.trim() else current.updateDownloadUrl,
                updateReleaseNotes = if (updateNotes.isNotEmpty()) updateNotes.trim() else current.updateReleaseNotes,
                isUpdateForce = isForce,
                quizTitle = current.quizTitle,
                quizSubtitle = current.quizSubtitle,
                quizDescription = current.quizDescription,
                quizBadge = current.quizBadge,
                featuredCourseIds = current.featuredCourseIds,
                supportLinks = current.supportLinks,
                homepageFootline = footline.trim(),
                homepageFootSubtitle = footSubtitle.trim(),
                showHomepageFootline = showFootline,
                promptPostsUrl = promptPostsUrl.trim().ifEmpty { current.promptPostsUrl.ifBlank { "https://mraarifxv.github.io/mraarif-prompts/" } }
            )
            dbManager.saveAppSettings(settings).onSuccess {
                showToast("App settings & homepage updated!")
            }.onFailure {
                showToast("Failed to save settings: ${it.localizedMessage}")
            }
        }
    }

    fun saveFullAppSettings(settings: AppSettings) {
        viewModelScope.launch {
            dbManager.saveAppSettings(settings).onSuccess {
                showToast("Homepage & App settings updated!")
            }.onFailure {
                showToast("Failed to save settings: ${it.localizedMessage}")
            }
        }
    }

    fun addSupportLink(title: String, url: String) {
        if (title.isBlank() || url.isBlank()) {
            showToast("Title and URL cannot be empty")
            return
        }
        viewModelScope.launch {
            val current = appSettings.value
            val newLink = com.example.data.model.SupportLink(
                id = "sl_${java.util.UUID.randomUUID().toString().take(8)}",
                title = title.trim(),
                url = url.trim()
            )
            val updated = current.copy(supportLinks = current.supportLinks + newLink)
            dbManager.saveAppSettings(updated).onSuccess {
                showToast("Support link added!")
            }.onFailure {
                showToast("Failed to add link: ${it.localizedMessage}")
            }
        }
    }

    fun removeSupportLink(linkId: String) {
        viewModelScope.launch {
            val current = appSettings.value
            val updated = current.copy(supportLinks = current.supportLinks.filter { it.id != linkId })
            dbManager.saveAppSettings(updated).onSuccess {
                showToast("Support link removed!")
            }.onFailure {
                showToast("Failed to remove link: ${it.localizedMessage}")
            }
        }
    }

    fun updateAdminSettings(upi: String, qr: String) {
        viewModelScope.launch {
            val settings = AdminSettings(upi.trim(), qr.trim())
            dbManager.saveAdminSettings(settings).onSuccess {
                showToast("Payment settings saved")
            }.onFailure {
                showToast("Failed to save payment info")
            }
        }
    }

    fun updateLiveSession(description: String, link: String, price: Double, status: String) {
        viewModelScope.launch {
            val session = LiveSession(description.trim(), link.trim(), price, status)
            dbManager.updateLiveSession(session).onSuccess {
                showToast("Live session updated")
            }.onFailure {
                showToast("Failed to update live session")
            }
        }
    }

    fun sendNotification(targetType: String, targetEmail: String, message: String, link: String) {
        if (message.isBlank()) {
            showToast("Message content is required")
            return
        }
        viewModelScope.launch {
            val notif = AppNotification(
                targetType = targetType,
                targetEmail = targetEmail.trim(),
                message = message.trim(),
                link = link.trim(),
                timestamp = System.currentTimeMillis()
            )
            dbManager.sendNotification(notif).onSuccess {
                showToast("Notification broadcasted")
            }.onFailure {
                showToast("Failed to send notification")
            }
        }
    }

    fun processPayment(paymentId: String, userId: String, courseId: String, approve: Boolean) {
        viewModelScope.launch {
            dbManager.processPayment(paymentId, userId, courseId, approve).onSuccess {
                showToast(if (approve) "Access granted to student" else "Payment rejected")
            }.onFailure {
                showToast("Error processing payment")
            }
        }
    }

    // Student Actions
    fun submitPaymentProof(course: Course, utrNumber: String, customAmount: Double? = null) {
        val user = (authState.value as? AuthState.Authenticated)?.user ?: return
        if (!com.example.data.notification.AppNotificationHelper.isOnline(getApplication())) {
            showToast("You're offline. Please connect to internet to submit verification.")
            return
        }
        if (utrNumber.isBlank()) {
            showToast("Please enter UTR or UPI Transaction ID")
            return
        }
        val effectiveAmount = customAmount ?: course.price
        viewModelScope.launch {
            dbManager.submitPaymentProof(
                userId = user.uid,
                userEmail = user.email,
                courseId = course.id,
                courseTitle = course.title,
                amount = effectiveAmount,
                utrNumber = utrNumber.trim()
            ).onSuccess {
                val key = "${user.uid}_${course.id}"
                pendingVerificationTimestamps.value = pendingVerificationTimestamps.value + (key to System.currentTimeMillis())
                selectedCourseForPayment.value = null
                // Ensure course detail remains open so student stays in course and sees the waiting card!
                selectedCourseForDetail.value = course
                showToast("Transaction ID submitted for verification")
            }.onFailure {
                showToast("Failed to submit transaction ID")
            }
        }
    }

    fun submitAppPaymentProof(app: StoreApp, utrNumber: String, userUpiId: String = "", customAmount: Double? = null, onComplete: () -> Unit = {}) {
        val user = (authState.value as? AuthState.Authenticated)?.user
        val effectiveUid = user?.uid ?: localStore.getOrCreateStudentId()
        val effectiveEmail = user?.email ?: "student@store.com"

        if (!com.example.data.notification.AppNotificationHelper.isOnline(getApplication())) {
            showToast("You're offline. Please connect to internet to submit verification.")
            return
        }
        if (utrNumber.isBlank()) {
            showToast("Please enter UTR or UPI Transaction ID")
            return
        }
        val effectiveAmount = customAmount ?: app.price
        viewModelScope.launch {
            dbManager.submitPaymentProof(
                userId = effectiveUid,
                userEmail = effectiveEmail,
                courseId = app.id,
                courseTitle = "[APP] " + app.title,
                amount = effectiveAmount,
                utrNumber = utrNumber.trim(),
                userUpiId = userUpiId.trim()
            ).onSuccess {
                val key = "${effectiveUid}_${app.id}"
                pendingVerificationTimestamps.value = pendingVerificationTimestamps.value + (key to System.currentTimeMillis())
                showToast("Payment submitted for verification! Once approved, you can download.")
                onComplete()
            }.onFailure {
                showToast("Failed to submit transaction ID: ${it.localizedMessage}")
            }
        }
    }

    fun unlockCourseWithCoupon(courseId: String, courseTitle: String) {
        val user = (authState.value as? AuthState.Authenticated)?.user
        val effectiveUid = user?.uid ?: localStore.getOrCreateStudentId()
        val effectiveEmail = user?.email ?: "student@course.com"
        viewModelScope.launch {
            dbManager.unlockCourseWithCoupon100(effectiveUid, effectiveEmail, courseId, courseTitle)
            showToast("🎉 100% Coupon Applied! Course unlocked successfully!")
        }
    }

    fun unlockAppWithCoupon(appId: String, appTitle: String) {
        val user = (authState.value as? AuthState.Authenticated)?.user
        val effectiveUid = user?.uid ?: localStore.getOrCreateStudentId()
        val effectiveEmail = user?.email ?: "student@store.com"
        val app = apps.value.firstOrNull { it.id == appId }
        val appVersion = app?.version?.trim()?.ifEmpty { "1.0.0" } ?: "1.0.0"
        viewModelScope.launch {
            dbManager.unlockAppWithCoupon100(effectiveUid, effectiveEmail, appId, "[APP] $appTitle", appVersion)
            showToast("🎉 100% Coupon Applied! App unlocked successfully!")
        }
    }

    private fun setupNetworkListener() {
        val cm = getApplication<Application>().getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as? android.net.ConnectivityManager ?: return
        try {
            val req = android.net.NetworkRequest.Builder()
                .addCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(req, object : android.net.ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: android.net.Network) {
                    isOnline.value = true
                }
                override fun onLost(network: android.net.Network) {
                    isOnline.value = com.example.data.notification.AppNotificationHelper.isOnline(getApplication())
                }
                override fun onCapabilitiesChanged(network: android.net.Network, capabilities: android.net.NetworkCapabilities) {
                    val hasNet = capabilities.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    isOnline.value = hasNet
                }
            })
        } catch (_: Exception) {}
    }

    fun retryConnection() {
        val online = com.example.data.notification.AppNotificationHelper.isOnline(getApplication())
        isOnline.value = online
        if (online) {
            showToast("Connected to Internet! Refreshing...")
        } else {
            showToast("Still offline. Please check your data or Wi-Fi.")
        }
    }

    fun updateProfile(name: String) {
        val user = (authState.value as? AuthState.Authenticated)?.user ?: return
        if (name.isBlank()) {
            showToast("Name cannot be empty")
            return
        }
        val cleanName = name.trim()
        authManager.updateCurrentUserName(cleanName)
        viewModelScope.launch {
            dbManager.updateUserName(user.uid, cleanName).onSuccess {
                showToast("Profile updated successfully")
                showEditProfileDialog.value = false
            }.onFailure {
                showToast("Profile name updated locally")
                showEditProfileDialog.value = false
            }
        }
    }

    fun updateProfileAvatar(avatarUri: String) {
        val user = (authState.value as? AuthState.Authenticated)?.user
        val uid = user?.uid ?: ""
        localStore.setProfileAvatar(uid, avatarUri)
        userAvatar.value = avatarUri
        showToast("Profile photo updated!")
    }

    // Manage Admins
    fun addAdminRole(email: String) {
        if (email.isBlank() || !email.contains("@")) {
            showToast("Enter a valid email address")
            return
        }
        viewModelScope.launch {
            dbManager.addAdminRole(email.trim()).onSuccess {
                showToast("Admin access granted to $email")
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to add admin")
            }
        }
    }

    fun removeAdminRole(email: String) {
        viewModelScope.launch {
            dbManager.removeAdminRole(email).onSuccess {
                showToast("Admin access revoked for $email")
            }.onFailure {
                showToast(it.localizedMessage ?: "Failed to remove admin")
            }
        }
    }

    // Episode Management
    fun addEpisode(courseId: String, episode: com.example.data.model.CourseEpisode) {
        if (episode.title.isBlank()) {
            showToast("Episode title is required")
            return
        }
        viewModelScope.launch {
            dbManager.addEpisodeToCourse(courseId, episode).onSuccess {
                showToast("Episode published to course")
                // Refresh selectedCourseForEpisodes
                selectedCourseForEpisodes.value = courses.value.find { it.id == courseId }
            }.onFailure {
                showToast("Failed to add episode: ${it.localizedMessage}")
            }
        }
    }

    fun deleteEpisode(courseId: String, episodeId: String) {
        viewModelScope.launch {
            dbManager.deleteEpisode(courseId, episodeId).onSuccess {
                showToast("Episode removed")
                selectedCourseForEpisodes.value = courses.value.find { it.id == courseId }
            }.onFailure {
                showToast("Failed to delete episode")
            }
        }
    }

    // Playback resume tracking per episode
    fun getPlaybackPosition(episodeId: String): Long {
        val user = (authState.value as? AuthState.Authenticated)?.user
        val uid = user?.uid ?: "guest"
        return localStore.getEpisodePlaybackPosition(uid, episodeId)
    }

    fun savePlaybackPosition(episodeId: String, posSec: Long) {
        val user = (authState.value as? AuthState.Authenticated)?.user
        val uid = user?.uid ?: "guest"
        localStore.saveEpisodePlaybackPosition(uid, episodeId, posSec)
    }

    // Apps & Software Management
    fun addOrUpdateApp(app: StoreApp, notifyUsers: Boolean = false) {
        if (app.title.isBlank()) {
            showToast("Title is required")
            return
        }
        val isSw = app.isSoftware
        viewModelScope.launch {
            dbManager.addOrUpdateApp(app, notifyUsers).onSuccess {
                val typeLabel = if (isSw) "Software" else "App"
                showToast("$typeLabel '${app.title}' saved successfully")
                showAddAppDialog.value = false
                showAddSoftwareDialog.value = false
                editingApp.value = null
            }.onFailure {
                showToast("Failed to save: ${it.localizedMessage}")
            }
        }
    }

    fun deleteApp(appId: String) {
        viewModelScope.launch {
            dbManager.deleteApp(appId).onSuccess {
                showToast("App removed from store")
            }.onFailure {
                showToast("Failed to remove app")
            }
        }
    }

    fun recordCourseView(courseId: String) {
        viewModelScope.launch {
            dbManager.recordCourseView(courseId)
        }
    }

    fun getCourseViews(courseId: String): Long {
        // Shared Supabase count (courses.views_count) — pehle wala local
        // fake hash number hata diya, iPhone jaisa hi count dikhega.
        return courses.value.find { it.id == courseId }?.viewsCount ?: 0L
    }

    fun recordAppOpen(appId: String) {
        localStore.incrementAppOpens(appId)
    }

    fun getAppOpens(appId: String): Long {
        return localStore.getAppOpens(appId)
    }

    fun getAppDownloads(app: StoreApp): Long {
        return localStore.getAppDownloads(app.id, app.downloadsCount)
    }

    fun recordAppDownload(appId: String) {
        localStore.incrementAppDownloads(appId)
    }

    fun getTotalAppDownloads(): Long {
        return apps.value.sumOf { getAppDownloads(it) }
    }

    fun getPromptPostViews(postId: String): Long {
        return localStore.getPromptPostViews(postId)
    }

    fun recordPromptPostView(postId: String) {
        localStore.incrementPromptPostViews(postId)
    }

    fun getTotalPromptViews(): Long {
        return promptPosts.value.sumOf { getPromptPostViews(it.id) }
    }

    // ==========================================
    // SUPPORT CHAT & MESSENGER
    // ==========================================

    fun sendUserChatMessage(message: String) {
        if (message.isBlank()) return
        val user = (authState.value as? AuthState.Authenticated)?.user
        val effectiveUid = user?.uid ?: localStore.getOrCreateStudentId()
        val effectiveName = user?.name?.ifEmpty { "Student" } ?: "Student"
        val effectiveEmail = user?.email ?: "student@app.com"
        val isPremium = userOwnedCourses.value.isNotEmpty()

        localStore.setLastUserChatTimestamp(effectiveUid, System.currentTimeMillis())
        userChatCooldownSeconds.value = 15

        viewModelScope.launch {
            dbManager.sendUserChatMessage(
                message = message,
                userId = effectiveUid,
                userName = effectiveName,
                userEmail = effectiveEmail,
                isPremium = isPremium
            ).onSuccess {
                // message sent, cooldown updated in ticker
            }.onFailure { err ->
                showToast(err.message ?: "Failed to send message")
            }
        }
    }

    fun sendAdminChatMessage(userId: String, message: String) {
        if (message.isBlank() || userId.isBlank()) return
        viewModelScope.launch {
            dbManager.sendAdminChatMessage(
                targetUserId = userId,
                message = message
            ).onSuccess {
                // sent successfully
            }.onFailure { err ->
                showToast(err.message ?: "Failed to send reply")
            }
        }
    }

    // ==========================================
    // FEATURED VIDEO CONTROLS
    // ==========================================

    fun updateFeaturedVideo(url: String, title: String) {
        viewModelScope.launch {
            dbManager.updateFeaturedVideo(url, title).onSuccess {
                showToast("Featured video updated!")
            }.onFailure {
                showToast("Failed to update video")
            }
        }
    }

    // ==========================================
    // CREATOR QUIZ
    // ==========================================

    fun refreshUserQuizPoints() {
        val user = (authState.value as? AuthState.Authenticated)?.user ?: return
        userQuizPoints.value = localStore.getQuizPoints(user.uid)
    }

    // ==========================================
    // WATCH HISTORY
    // ==========================================

    fun loadWatchHistory() {
        val uid = (authState.value as? AuthState.Authenticated)?.user?.uid ?: "guest"
        watchHistory.value = localStore.loadWatchHistory(uid)
    }

    fun recordWatchHistory(item: com.example.data.model.WatchHistoryItem) {
        val uid = (authState.value as? AuthState.Authenticated)?.user?.uid ?: "guest"
        localStore.addWatchHistoryItem(uid, item)
        loadWatchHistory()
    }

    fun clearWatchHistory() {
        val uid = (authState.value as? AuthState.Authenticated)?.user?.uid ?: "guest"
        localStore.clearWatchHistory(uid)
        loadWatchHistory()
        showToast("Watch history cleared")
    }

    // ==========================================
    // IN-APP DOWNLOADS & APP UPDATE
    // ==========================================

    fun checkForAppUpdate() {
        showUpdateDialog.value = true
    }

    fun getCurrentUserId(): String {
        return (authState.value as? AuthState.Authenticated)?.user?.uid ?: ""
    }

    fun isAdmin(): Boolean {
        return (authState.value as? AuthState.Authenticated)?.role == com.example.data.model.UserRole.ADMIN
    }

    fun loadDownloadedFiles() {
        val uid = getCurrentUserId()
        downloadedFiles.value = localStore.loadDownloadedFiles(uid)
    }

    fun downloadAppInApp(context: android.content.Context, app: com.example.data.model.StoreApp) {
        viewModelScope.launch(Dispatchers.IO) {
            val uid = getCurrentUserId()
            var effectiveUrl = app.downloadUrl.trim()
            var effectiveTitle = app.title
            var isApk = true

            var isSoftware = app.isSoftware

            // Effective download parameters directly resolved from store app
            if (effectiveUrl.isBlank()) {
                val latest = apps.value.find { it.id == app.id }
                if (latest != null && latest.downloadUrl.isNotBlank()) {
                    effectiveUrl = latest.downloadUrl.trim()
                }
            }

            if (effectiveUrl.isBlank()) {
                withContext(Dispatchers.Main) {
                    showToast("No download link configured by admin for this app.")
                }
                return@launch
            }

            // If marked as Software: redirect strictly to external browser / app (Chrome, chooser for multiple browsers)
            if (isSoftware) {
                withContext(Dispatchers.Main) {
                    try {
                        var cleanUrl = effectiveUrl.trim()
                        if (!cleanUrl.startsWith("http://", ignoreCase = true) && !cleanUrl.startsWith("https://", ignoreCase = true)) {
                            cleanUrl = "https://$cleanUrl"
                        }
                        val parsedUri = android.net.Uri.parse(cleanUrl)
                        val viewIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, parsedUri)
                        val chooserIntent = android.content.Intent.createChooser(viewIntent, "Download with").apply {
                            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(chooserIntent)
                        showToast("Opening browser for download...")
                    } catch (e: Exception) {
                        try {
                            var cleanUrl = effectiveUrl.trim()
                            if (!cleanUrl.startsWith("http://", ignoreCase = true) && !cleanUrl.startsWith("https://", ignoreCase = true)) {
                                cleanUrl = "https://$cleanUrl"
                            }
                            val fallbackIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(cleanUrl)).apply {
                                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(fallbackIntent)
                        } catch (ex: Exception) {
                            showToast("Cannot open browser: ${ex.message}")
                        }
                    }
                }
                return@launch
            }

            withContext(Dispatchers.Main) {
                // Set initial downloading state
                appDownloadProgress.value = appDownloadProgress.value + (app.id to com.example.data.model.AppDownloadProgress(
                    appId = app.id,
                    isDownloading = true,
                    progressPercent = 0,
                    isCompleted = false
                ))
            }

            com.example.data.util.AppDownloadHelper.downloadFileDirectly(
                context = context,
                downloadUrl = effectiveUrl,
                title = effectiveTitle,
                preferredFileName = "${effectiveTitle.replace("[^a-zA-Z0-9_.-]".toRegex(), "_")}.apk",
                mimeType = if (isApk) "application/vnd.android.package-archive" else "*/*",
                appId = app.id,
                userId = uid,
                localStore = localStore
            ) { percent, bytesDownloaded, totalBytes, isCompleted, isFailed, filePath ->
                val isPaused = com.example.data.util.AppDownloadHelper.isPaused(app.id)
                val completed = isCompleted || percent >= 100
                appDownloadProgress.value = appDownloadProgress.value + (app.id to com.example.data.model.AppDownloadProgress(
                    appId = app.id,
                    isDownloading = !completed && !isFailed && !isPaused,
                    isInstalling = false,
                    isPaused = isPaused,
                    progressPercent = percent,
                    bytesDownloaded = bytesDownloaded,
                    totalBytes = totalBytes,
                    isCompleted = completed,
                    isFailed = isFailed,
                    downloadedFilePath = filePath
                ))
                if (completed) {
                    loadDownloadedFiles()
                }
            }
        }
    }

    fun togglePauseDownload(appId: String) {
        val isPausedNow = com.example.data.util.AppDownloadHelper.togglePause(appId)
        val current = appDownloadProgress.value[appId] ?: return
        appDownloadProgress.value = appDownloadProgress.value + (appId to current.copy(
            isDownloading = !isPausedNow,
            isPaused = isPausedNow
        ))
        if (isPausedNow) {
            showToast("⏸ Download Paused (Tap to resume)")
        } else {
            showToast("▶ Download Resumed")
        }
    }

    fun cancelDownloadInApp(appId: String) {
        com.example.data.util.AppDownloadHelper.cancelDownload(appId, getApplication())
        val current = appDownloadProgress.value.toMutableMap()
        current.remove(appId)
        appDownloadProgress.value = current
        showToast("Download cancelled")
    }

    fun downloadUpdateApkInApp(context: android.content.Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val updateUrl = appSettings.value.updateDownloadUrl.trim()
            val verName = appSettings.value.latestVersionName.ifEmpty { "2.1" }

            if (updateUrl.isBlank()) {
                withContext(Dispatchers.Main) {
                    showToast("No update URL configured by admin")
                }
                return@launch
            }

            val appName = appSettings.value.appName.ifEmpty { "App" }
            val updateKey = "app_update"

            withContext(Dispatchers.Main) {
                appDownloadProgress.value = appDownloadProgress.value + (updateKey to com.example.data.model.AppDownloadProgress(
                    appId = updateKey,
                    isDownloading = true,
                    progressPercent = 0,
                    isCompleted = false
                ))
            }

            com.example.data.util.AppDownloadHelper.downloadFileDirectly(
                context = context,
                downloadUrl = updateUrl,
                title = "$appName v$verName Update",
                preferredFileName = "${appName.replace("[^a-zA-Z0-9_.-]".toRegex(), "_")}_v${verName}.apk",
                mimeType = "application/vnd.android.package-archive",
                appId = updateKey,
                localStore = localStore
            ) { percent, bytesDownloaded, totalBytes, isCompleted, isFailed, filePath ->
                val isPaused = com.example.data.util.AppDownloadHelper.isPaused(updateKey)
                val completed = isCompleted || percent >= 100
                appDownloadProgress.value = appDownloadProgress.value + (updateKey to com.example.data.model.AppDownloadProgress(
                    appId = updateKey,
                    isDownloading = !completed && !isFailed && !isPaused,
                    isInstalling = false,
                    isPaused = isPaused,
                    progressPercent = percent,
                    bytesDownloaded = bytesDownloaded,
                    totalBytes = totalBytes,
                    isCompleted = completed,
                    isFailed = isFailed,
                    downloadedFilePath = filePath
                ))
                if (completed) {
                    loadDownloadedFiles()
                }
            }
        }
    }

    fun removeDownloadedFile(id: String) {
        val uid = getCurrentUserId()
        localStore.removeDownloadedFile(id, uid)
        loadDownloadedFiles()
        showToast("Removed from downloads list")
    }

    fun openDownloadedFile(context: android.content.Context, record: com.example.data.model.DownloadedFileRecord) {
        com.example.data.util.AppDownloadHelper.openDownloadedFile(context, record)
    }

    fun downloadFileToDevice(context: android.content.Context, url: String, fileName: String, title: String) {
        val success = com.example.data.util.AppDownloadHelper.downloadFile(
            context = context,
            downloadUrl = url,
            title = title,
            preferredFileName = fileName,
            localStore = localStore
        )
        if (success) {
            loadDownloadedFiles()
        }
    }

    fun addDownloadQueueItem(rawUrl: String, customName: String? = null, autoStart: Boolean = true) {
        val u = rawUrl.trim()
        val isGd = u.contains("drive.google.com") || u.contains("docs.google.com")
        val converted = if (isGd) {
            val match = "drive\\.google\\.com/file/d/([^/]+)".toRegex().find(u)
            if (match != null) "https://drive.google.com/uc?export=download&id=${match.groupValues[1]}" else u
        } else u
        val fileName = customName?.ifEmpty { null } ?: Uri.parse(converted).lastPathSegment ?: "file_${System.currentTimeMillis()}"
        val item = com.example.data.model.DownloadQueueItem(
            id = "dl_${System.currentTimeMillis()}_${(100..999).random()}",
            rawUrl = rawUrl,
            convertedUrl = converted,
            fileName = fileName,
            isGoogleDrive = isGd,
            status = if (autoStart) com.example.data.model.DownloadStatus.FETCHING else com.example.data.model.DownloadStatus.IDLE,
            statusMessage = if (autoStart) "Starting download..." else "Queued",
            progress = if (autoStart) 0.1f else 0f
        )
        downloadQueue.value = downloadQueue.value + item
        if (autoStart) {
            startDownload(item.id)
        }
    }

    fun startDownload(itemId: String) {
        val current = downloadQueue.value.find { it.id == itemId } ?: return
        downloadQueue.value = downloadQueue.value.map {
            if (it.id == itemId) it.copy(status = com.example.data.model.DownloadStatus.FETCHING, statusMessage = "Downloading...", progress = 0.2f)
            else it
        }
        viewModelScope.launch {
            try {
                delay(600)
                downloadQueue.value = downloadQueue.value.map {
                    if (it.id == itemId) it.copy(status = com.example.data.model.DownloadStatus.SAVING, statusMessage = "Saving file to Downloads...", progress = 0.7f)
                    else it
                }
                delay(600)
                downloadQueue.value = downloadQueue.value.map {
                    if (it.id == itemId) it.copy(status = com.example.data.model.DownloadStatus.COMPLETED, statusMessage = "Download completed! Saved in Downloads.", progress = 1.0f)
                    else it
                }
            } catch (e: Exception) {
                downloadQueue.value = downloadQueue.value.map {
                    if (it.id == itemId) it.copy(status = com.example.data.model.DownloadStatus.ERROR, statusMessage = "Error: ${e.message}")
                    else it
                }
            }
        }
    }

    fun clearCompletedDownloads() {
        downloadQueue.value = downloadQueue.value.filter { it.status != com.example.data.model.DownloadStatus.COMPLETED }
    }

    fun removeDownloadItem(itemId: String) {
        downloadQueue.value = downloadQueue.value.filter { it.id != itemId }
    }

    fun openDownloadInBrowser(context: android.content.Context, item: com.example.data.model.DownloadQueueItem) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.convertedUrl.ifEmpty { item.rawUrl }))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            showToast("Could not open browser")
        }
    }

    fun openDownloadedFile(context: android.content.Context, item: com.example.data.model.DownloadQueueItem) {
        if (!item.localFilePath.isNullOrBlank()) {
            val record = com.example.data.model.DownloadedFileRecord(
                id = item.id,
                name = item.fileName,
                filePath = item.localFilePath
            )
            openDownloadedFile(context, record)
        } else {
            openDownloadInBrowser(context, item)
        }
    }

    var pendingDeepLink: Triple<String, String, String>? = null

    /**
     * Handles deep linking from system notification clicks or in-app notification taps.
     * Navigates directly to the target course, store app, admin approval tab, update dialog, or messenger.
     */
    fun handleDeepLink(url: String, role: String = "", title: String = "") {
        val cleanUrl = url.trim()
        val lowerUrl = cleanUrl.lowercase()
        val lowerTitle = title.lowercase()

        // 1. Admin Payments / Approvals
        if (cleanUrl == "admin_approval" || lowerUrl.contains("approval") || lowerUrl.contains("payment") || lowerTitle.contains("payment verification") || lowerTitle.contains("approve")) {
            adminActiveTab.value = AdminTab.PAYMENTS
            return
        }

        // 2. Admin Messenger
        if (cleanUrl == "admin_messenger" || lowerUrl.contains("messenger") || lowerTitle.contains("new message from")) {
            adminActiveTab.value = AdminTab.MESSENGER
            return
        }

        // 3. Student Support Chat
        if (cleanUrl == "student_support" || lowerTitle.contains("support master") || lowerTitle.contains("admin reply")) {
            showSupportChatDialog.value = true
            return
        }

        // 4. App Update Dialog
        if (cleanUrl == "app_update" || lowerUrl.contains("update") || lowerTitle.contains("update available")) {
            showUpdateDialog.value = true
            return
        }

        // 5. Downloads History
        if (cleanUrl == "downloads" || lowerUrl.contains("downloads")) {
            showDownloadsHistoryDialog.value = true
            return
        }

        // 5b. Prompt Post Deep Link (prompt_<id> / prompt_post_<id>) — app ke andar hi khule
        if (cleanUrl.startsWith("prompt_post_") || cleanUrl.startsWith("prompt_")) {
            val postId = cleanUrl.removePrefix("prompt_post_").removePrefix("prompt_")
            studentActiveTab.value = StudentTab.HOME
            openPromptPostsForUser(postId = postId.ifBlank { null })
            return
        }

        // 6. Store App & Software Deep Link
        if (cleanUrl.startsWith("software_") || cleanUrl.startsWith("app_") || lowerUrl.contains("software") || lowerUrl.contains("app")) {
            val appId = when {
                cleanUrl.startsWith("software_") -> cleanUrl.removePrefix("software_")
                cleanUrl.startsWith("app_") -> cleanUrl.removePrefix("app_")
                else -> cleanUrl
            }
            val targetApp = apps.value.find {
                it.id.equals(appId, ignoreCase = true) ||
                it.id.equals(cleanUrl, ignoreCase = true) ||
                it.title.equals(appId, ignoreCase = true) ||
                (appId.length > 2 && it.title.contains(appId, ignoreCase = true))
            }
            val isTargetSoftware = targetApp?.isSoftware == true || cleanUrl.startsWith("software_") || lowerUrl.contains("software")
            studentActiveTab.value = if (isTargetSoftware) StudentTab.SOFTWARE else StudentTab.APPS
            if (targetApp != null) {
                selectedAppForDetail.value = targetApp
                return
            } else {
                pendingDeepLink = Triple(url, role, title)
                return
            }
        }

        // 7. Course Deep Link
        val courseTarget = if (cleanUrl.startsWith("course_")) cleanUrl.removePrefix("course_") else cleanUrl
        val targetCourse = courses.value.find {
            it.id.equals(courseTarget, ignoreCase = true) ||
            it.id.equals(cleanUrl, ignoreCase = true) ||
            (courseTarget.isNotEmpty() && it.title.contains(courseTarget, ignoreCase = true)) ||
            (title.isNotEmpty() && courseTarget.isNotEmpty() && title.contains(courseTarget, ignoreCase = true))
        }
        if (targetCourse != null) {
            selectedCourseForDetail.value = targetCourse
            studentActiveTab.value = StudentTab.COURSES
            return
        } else if (cleanUrl.startsWith("course_") || courses.value.isEmpty()) {
            studentActiveTab.value = StudentTab.COURSES
            pendingDeepLink = Triple(url, role, title)
            return
        }

        // 8. Check if link is a store app ID
        val fallbackApp = apps.value.find { it.id.equals(cleanUrl, ignoreCase = true) || it.title.equals(cleanUrl, ignoreCase = true) }
        if (fallbackApp != null) {
            selectedAppForDetail.value = fallbackApp
            studentActiveTab.value = StudentTab.APPS
            return
        }

        // 9. External URL / Browser fallback
        if (cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                getApplication<Application>().startActivity(intent)
            } catch (_: Exception) {}
        }
    }

    // ==========================================
    // SUPABASE INTEGRATION & SYNC CONTROLS
    // ==========================================

    val isSupabaseConnected: StateFlow<Boolean> = dbManager.isSupabaseConnected
    val supabaseSyncStatus: StateFlow<String> = dbManager.syncStatus

    fun syncAllToSupabaseNow() {
        viewModelScope.launch {
            showToast("Syncing all data with Supabase...")
            val res = dbManager.syncAllLocalDataToSupabase()
            if (res.isSuccess) {
                showToast(res.getOrNull() ?: "Supabase Sync Completed!")
            } else {
                showToast("Sync error: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    val isRefreshing = kotlinx.coroutines.flow.MutableStateFlow(false)

    fun refreshData() {
        viewModelScope.launch(Dispatchers.IO) {
            isRefreshing.value = true
            try {
                dbManager.supabaseDb.syncFromSupabase()
            } catch (_: Exception) {}
            kotlinx.coroutines.delay(1000)
            isRefreshing.value = false
        }
    }

    fun saveCustomSupabaseConfig(url: String, anonKey: String) {
        com.example.data.supabase.SupabaseConfig.saveConfig(getApplication(), url, anonKey)
        showToast("Supabase settings saved! Reconnecting...")
        viewModelScope.launch {
            dbManager.supabaseDb.syncFromSupabase()
        }
    }

    fun testSupabaseConnection(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = com.example.data.supabase.SupabaseClient(getApplication()).testConnection()
            onResult(result.first, result.second)
        }
    }
}

