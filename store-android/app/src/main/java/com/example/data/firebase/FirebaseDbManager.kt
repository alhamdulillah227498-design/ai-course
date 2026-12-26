package com.example.data.firebase

import android.content.Context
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
import com.example.data.model.Promotion
import com.example.data.model.StoreApp
import com.example.data.model.SupportChatMessage
import com.example.data.supabase.SupabaseDbManager
import kotlinx.coroutines.flow.StateFlow

/**
 * FirebaseDbManager is now fully migrated to and powered by Supabase.
 * Disconnected from Firebase Realtime Database and Firestore, routing all CRUD,
 * Realtime Sync, Notifications, Course Unlocks, and Payments directly through Supabase.
 */
class FirebaseDbManager(
    private val context: Context,
    val authManager: FirebaseAuthManager = FirebaseAuthManager(context)
) {

    val supabaseDb = SupabaseDbManager(context)
    val localStore: LocalStore = supabaseDb.localStore

    // Reactive StateFlows delegated to SupabaseDbManager
    val courses: StateFlow<List<Course>> = supabaseDb.courses
    val categories: StateFlow<List<Category>> = supabaseDb.categories
    val promotions: StateFlow<List<Promotion>> = supabaseDb.promotions
    val liveSession: StateFlow<LiveSession> = supabaseDb.liveSession
    val appSettings: StateFlow<AppSettings> = supabaseDb.appSettings
    val adminSettings: StateFlow<AdminSettings> = supabaseDb.adminSettings
    val payments: StateFlow<List<PaymentRecord>> = supabaseDb.payments
    val notifications: StateFlow<List<AppNotification>> = supabaseDb.notifications
    val apps: StateFlow<List<StoreApp>> = supabaseDb.apps
    val userOwnedCourses: StateFlow<Set<String>> = supabaseDb.userOwnedCourses
    val highlights: StateFlow<List<HighlightItem>> = supabaseDb.highlights
    val likedHighlights: StateFlow<Set<String>> = supabaseDb.likedHighlights
    val promptPosts: StateFlow<List<PromptPost>> = supabaseDb.promptPosts
    val totalUsersCount: StateFlow<Int> = supabaseDb.totalUsersCount
    val adminEmails: StateFlow<List<AdminRoleRecord>> = supabaseDb.adminEmails
    val supportMessages: StateFlow<Map<String, List<SupportChatMessage>>> = supabaseDb.supportMessages
    val isSupabaseConnected: StateFlow<Boolean> = supabaseDb.isSupabaseConnected
    val syncStatus: StateFlow<String> = supabaseDb.syncStatus

    fun setCurrentUser(userId: String, email: String = "") {
        supabaseDb.setCurrentUser(userId, email)
    }

    fun clearCurrentUser() {
        supabaseDb.clearCurrentUser()
    }

    fun clearAllNotifications() {
        supabaseDb.clearAllNotifications()
    }

    fun removeNotification(id: String) {
        supabaseDb.removeNotification(id)
    }

    suspend fun addCourse(course: Course, notifyUsers: Boolean = false): Result<Unit> = supabaseDb.addCourse(course, notifyUsers)
    suspend fun updateCourse(course: Course, notifyUsers: Boolean = false): Result<Unit> = supabaseDb.updateCourse(course, notifyUsers)
    suspend fun deleteCourse(courseId: String): Result<Unit> = supabaseDb.deleteCourse(courseId)

    suspend fun addEpisodeToCourse(courseId: String, episode: CourseEpisode): Result<Unit> =
        supabaseDb.addEpisodeToCourse(courseId, episode)

    suspend fun updateEpisode(courseId: String, episode: CourseEpisode): Result<Unit> =
        supabaseDb.updateEpisode(courseId, episode)

    suspend fun deleteEpisode(courseId: String, episodeId: String): Result<Unit> =
        supabaseDb.deleteEpisode(courseId, episodeId)

    suspend fun addOrUpdateApp(app: StoreApp, notifyUsers: Boolean = false): Result<Unit> = supabaseDb.addOrUpdateApp(app, notifyUsers)
    suspend fun deleteApp(appId: String): Result<Unit> = supabaseDb.deleteApp(appId)

    suspend fun addCategory(category: Category): Result<Unit> = supabaseDb.addCategory(category)
    suspend fun addCategory(name: String, type: String = "COURSE"): Result<Unit> = supabaseDb.addCategory(name, type)
    suspend fun deleteCategory(categoryId: String): Result<Unit> = supabaseDb.deleteCategory(categoryId)

    suspend fun addPromotion(promotion: Promotion): Result<Unit> = supabaseDb.addPromotion(promotion)
    suspend fun addPromotion(img: String, link: String): Result<Unit> = supabaseDb.addPromotion(img, link)
    suspend fun deletePromotion(promoId: String): Result<Unit> = supabaseDb.deletePromotion(promoId)

    suspend fun updateLiveSession(live: LiveSession): Result<Unit> = supabaseDb.updateLiveSession(live)
    suspend fun saveAppSettings(settings: AppSettings): Result<Unit> = supabaseDb.saveAppSettings(settings)
    suspend fun saveAdminSettings(upi: String, qr: String): Result<Unit> = supabaseDb.saveAdminSettings(upi, qr)
    suspend fun saveAdminSettings(settings: AdminSettings): Result<Unit> = supabaseDb.saveAdminSettings(settings)

    suspend fun updateFeaturedVideo(url: String, title: String, thumbnail: String = "", desc: String = ""): Result<Unit> =
        supabaseDb.updateFeaturedVideo(url, title, thumbnail, desc)

    suspend fun sendNotification(notif: AppNotification): Result<Unit> = supabaseDb.sendNotification(notif)

    suspend fun submitPaymentProof(
        userId: String,
        userEmail: String,
        courseId: String,
        courseTitle: String,
        amount: Double,
        utrNumber: String,
        userUpiId: String = ""
    ): Result<Unit> = supabaseDb.submitPaymentProof(userId, userEmail, courseId, courseTitle, amount, utrNumber, userUpiId)

    suspend fun processPayment(paymentId: String, userId: String, courseId: String, approve: Boolean): Result<Unit> =
        supabaseDb.processPayment(paymentId, userId, courseId, approve)

    suspend fun unlockDirectly(courseId: String, userId: String): Result<Unit> =
        supabaseDb.unlockDirectly(courseId, userId)

    suspend fun unlockDirectly(userId: String, userEmail: String, courseId: String, courseTitle: String): Result<Unit> =
        supabaseDb.unlockDirectly(userId, userEmail, courseId, courseTitle)

    suspend fun unlockAppWithCoupon100(userId: String, userEmail: String, appId: String, appTitle: String, appVersion: String): Result<Unit> =
        supabaseDb.unlockAppWithCoupon100(userId, userEmail, appId, appTitle, appVersion)

    suspend fun unlockCourseWithCoupon100(userId: String, userEmail: String, courseId: String, courseTitle: String): Result<Unit> =
        supabaseDb.unlockCourseWithCoupon100(userId, userEmail, courseId, courseTitle)

    suspend fun sendUserChatMessage(
        message: String,
        userId: String = "",
        userName: String = "Student",
        userEmail: String = "",
        isPremium: Boolean = false,
        senderUid: String = userId,
        senderName: String = userName,
        senderEmail: String = userEmail
    ): Result<Unit> = supabaseDb.sendUserChatMessage(message, userId, userName, userEmail, isPremium, senderUid, senderName, senderEmail)

    suspend fun sendAdminChatMessage(recipientUid: String = "", message: String = "", targetUserId: String = recipientUid): Result<Unit> =
        supabaseDb.sendAdminChatMessage(recipientUid, message, targetUserId)

    suspend fun addHighlight(highlight: HighlightItem): Result<Unit> = supabaseDb.addHighlight(highlight)
    suspend fun deleteHighlight(highlightId: String): Result<Unit> = supabaseDb.deleteHighlight(highlightId)
    suspend fun incrementHighlightView(highlightId: String) = supabaseDb.incrementHighlightView(highlightId)
    suspend fun toggleHighlightLike(highlightId: String) = supabaseDb.toggleHighlightLike(highlightId)

    fun savePromptPosts(posts: List<PromptPost>): Result<Unit> = supabaseDb.savePromptPosts(posts)
    fun savePromptPostsJson(jsonArrayString: String): Result<Unit> = supabaseDb.savePromptPostsJson(jsonArrayString)
    fun deletePromptPost(postId: String): Result<Unit> = supabaseDb.deletePromptPost(postId)

    suspend fun addAdminRole(email: String): Result<Unit> = supabaseDb.addAdminRole(email)
    suspend fun removeAdminRole(email: String): Result<Unit> = supabaseDb.removeAdminRole(email)

    suspend fun recordCourseView(courseId: String) = supabaseDb.recordCourseView(courseId)
    suspend fun updateUserName(userId: String, newName: String): Result<Unit> = supabaseDb.updateUserName(userId, newName)
    suspend fun syncAllLocalDataToSupabase(): Result<String> = supabaseDb.syncAllLocalDataToSupabase()
}
