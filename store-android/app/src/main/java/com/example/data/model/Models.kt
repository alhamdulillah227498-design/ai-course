package com.example.data.model

data class CourseEpisode(
    val id: String = "",
    val episodeNumber: Int = 1,
    val title: String = "",
    val description: String = "",
    val videoUrl: String = "",
    val duration: String = "",
    val notesUrl: String = "",
    val isFree: Boolean = false
)

data class Course(
    val id: String = "",
    val title: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val discountPercent: Int = 0,
    val bannerUrl: String = "",
    val videoUrl: String = "",
    val notesUrl: String = "",
    val qrUrl: String = "",
    val upiId: String = "",
    val episodes: List<CourseEpisode> = emptyList(),
    val viewsCount: Long = 0L,
    val coupon20: String = "",
    val coupon50: String = "",
    val coupon100: String = "",
    val coupon20Qr: String = "",
    val coupon50Qr: String = "",
    val coupon100Qr: String = "",
    val isComingSoon: Boolean = false
) {
    val isFree: Boolean get() = price <= 0.0 && !isComingSoon
    val totalEpisodes: Int get() = episodes.size
    val effectiveVideoUrl: String get() = videoUrl.ifEmpty { episodes.firstOrNull()?.videoUrl ?: "" }

    val effectiveDiscountPercent: Int
        get() = if (discountPercent > 0) discountPercent
        else if (originalPrice > price && originalPrice > 0.0) (((originalPrice - price) / originalPrice) * 100).toInt()
        else 0

    val effectiveOriginalPrice: Double
        get() = if (originalPrice > 0.0) originalPrice
        else if (discountPercent > 0 && price > 0.0) (price / (1.0 - (discountPercent / 100.0).coerceAtMost(0.95)))
        else price
}

data class AdminRoleRecord(
    val email: String = "",
    val addedAt: Long = System.currentTimeMillis(),
    val isPrimary: Boolean = false
)

data class Category(
    val id: String = "",
    val name: String = "",
    val type: String = "COURSE" // "COURSE" or "APP"
)

data class Promotion(
    val id: String = "",
    val img: String = "",
    val link: String = ""
)

data class LiveSession(
    val description: String = "",
    val link: String = "",
    val price: Double = 0.0,
    val status: String = "OFF" // "ON" or "OFF"
) {
    val isLive: Boolean get() = status.equals("ON", ignoreCase = true)
}

data class PaymentRecord(
    val id: String = "",
    val userId: String = "",
    val userEmail: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val amount: Double = 0.0,
    val screenshot: String = "",
    val transactionId: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val timestamp: Long = System.currentTimeMillis(),
    val userUpiId: String = ""
) {
    val utrNumber: String get() = transactionId.ifEmpty { screenshot }
}

data class AppNotification(
    val id: String = "",
    val targetType: String = "ALL", // ALL or SINGLE
    val targetEmail: String = "",
    val targetUserId: String = "",
    val message: String = "",
    val link: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val icon: String = "fa-bell"
)

data class SupportLink(
    val id: String = "",
    val title: String = "",
    val url: String = ""
)

data class AppSettings(
    val appName: String = "Admin Master",
    val appLogo: String = "",
    val supportLink: String = "",
    val policyText: String = "Welcome to our learning platform. We protect your privacy and ensure your personal data is handled securely.",
    val featuredVideoUrl: String = "",
    val featuredVideoTitle: String = "Creator Masterclass: Viral Content & Editing",
    val featuredVideoThumbnail: String = "",
    val featuredVideoDesc: String = "Official featured masterclass selected by admin.",
    val homepageHeadline: String = "Become a Creator",
    val homepageSubtitle: String = "YouTube & Facebook Mastery",
    val showHomepageHeadline: Boolean = true,
    val showFeaturedVideo: Boolean = true,
    val latestVersionName: String = "2.1",
    val latestVersionCode: Int = 2,
    val updateDownloadUrl: String = "",
    val updateReleaseNotes: String = "Bug fixes, direct APK download, performance boosts, and updated creator catalog.",
    val isUpdateForce: Boolean = false,
    val quizTitle: String = "Become a Creator",
    val quizSubtitle: String = "YouTube & Facebook Mastery",
    val quizDescription: String = "Play interactive bilingual creator quizzes, master viral algorithms, and earn points on your profile!",
    val quizBadge: String = "Daily Quiz",
    val featuredCourseIds: List<String> = emptyList(),
    val supportLinks: List<SupportLink> = emptyList(),
    val homepageFootline: String = "Empowering Creators Worldwide",
    val homepageFootSubtitle: String = "Start your digital journey with proven courses and premium tools",
    val showHomepageFootline: Boolean = true,
    val promptPostsUrl: String = "https://mraarifxv.github.io/mraarif-prompts/"
)

data class HighlightItem(
    val id: String = "",
    val title: String = "",
    val mediaUrl: String = "",
    val thumbnailUrl: String = "",
    val isVideo: Boolean = false,
    val viewsCount: Long = 0L,
    val likesCount: Long = 0L,
    val timestamp: Long = System.currentTimeMillis()
)

data class WatchHistoryItem(
    val id: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val episodeId: String = "",
    val episodeTitle: String = "",
    val thumbnailUrl: String = "",
    val videoUrl: String = "",
    val durationText: String = "",
    val watchedTimestamp: Long = System.currentTimeMillis()
)

data class AdminSettings(
    val upi: String = "",
    val qr: String = ""
)

data class AppUser(
    val uid: String = "",
    val email: String = "",
    val name: String = "",
    val role: String = "student",
    val courses: Map<String, Boolean> = emptyMap(),
    val quizPoints: Int = 0
) {
    val isAdmin: Boolean get() = role.equals("admin", ignoreCase = true)
    fun ownsCourse(courseId: String): Boolean = courses[courseId] == true
}

data class CreatorQuizQuestion(
    val id: String = "",
    val questionEn: String = "",
    val questionHi: String = "",
    val optionsEn: List<String> = emptyList(),
    val optionsHi: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val explanationEn: String = "",
    val explanationHi: String = ""
)

data class SupportChatMessage(
    val id: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderEmail: String = "",
    val recipientUid: String = "", // "admin" or user's UID
    val message: String = "",
    val isFromAdmin: Boolean = false,
    val isUserPremium: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

enum class UserRole {
    ADMIN,
    STUDENT
}

enum class PortalMode {
    ADMIN,
    STUDENT
}

data class StoreApp(
    val id: String = "",
    val title: String = "",
    val category: String = "Tools",
    val logo: String = "",
    val screenshots: List<String> = emptyList(), // up to 5 screenshots
    val description: String = "",
    val isFree: Boolean = true,
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val discountPercent: Int = 0,
    val qrCodeUrl: String = "",
    val downloadUrl: String = "",
    val rating: String = "4.9",
    val downloadsCount: String = "10K+",
    val timestamp: Long = System.currentTimeMillis(),
    val upiId: String = "",
    val size: String = "25 MB",
    val opensCount: Long = 0L,
    val coupon20: String = "",
    val coupon50: String = "",
    val coupon100: String = "",
    val coupon20Qr: String = "",
    val coupon50Qr: String = "",
    val coupon100Qr: String = "",
    val version: String = "1.0.0",
    val isSoftware: Boolean = false
) {
    val effectiveDiscountPercent: Int
        get() = if (discountPercent > 0) discountPercent
        else if (originalPrice > price && originalPrice > 0.0) (((originalPrice - price) / originalPrice) * 100).toInt()
        else 0

    val effectiveOriginalPrice: Double
        get() = if (originalPrice > 0.0) originalPrice
        else if (discountPercent > 0 && price > 0.0) (price / (1.0 - (discountPercent / 100.0).coerceAtMost(0.95)))
        else price
}

data class DownloadedFileRecord(
    val id: String = "",
    val downloadId: Long = 0L,
    val userId: String = "",
    val appId: String = "",
    val name: String = "",
    val title: String = "",
    val url: String = "",
    val uri: String = "",
    val filePath: String = "",
    val sizeBytes: Long = 0L,
    val sizeFormatted: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isApk: Boolean = false,
    val status: String = "COMPLETED"
)

data class AppDownloadProgress(
    val appId: String = "",
    val downloadId: Long = -1L,
    val isDownloading: Boolean = false,
    val isInstalling: Boolean = false,
    val isPaused: Boolean = false,
    val progressPercent: Int = 0,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val isCompleted: Boolean = false,
    val isFailed: Boolean = false,
    val downloadedFilePath: String = "",
    val errorMessage: String = ""
)

enum class DownloadStatus {
    IDLE,
    PREPARING,
    FETCHING,
    SAVING,
    COMPLETED,
    ERROR,
    FALLBACK_BROWSER
}

data class DownloadQueueItem(
    val id: String = "",
    val rawUrl: String = "",
    val convertedUrl: String = "",
    val fileName: String = "",
    val isGoogleDrive: Boolean = false,
    val status: DownloadStatus = DownloadStatus.IDLE,
    val statusMessage: String = "",
    val progress: Float = 0f,
    val localFilePath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class PromptPostBlock(
    val id: String = "",
    val type: String = "text", // "header", "text", "cctext", "image"
    val content: String = ""
)

data class PromptPost(
    val id: String = "",
    val title: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val blocks: List<PromptPostBlock> = emptyList()
)

data class Coupon100UnlockRecord(
    val userId: String = "",
    val itemId: String = "",
    val itemVersion: String = "",
    val appLatestVersion: String = "",
    val buildVersion: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

