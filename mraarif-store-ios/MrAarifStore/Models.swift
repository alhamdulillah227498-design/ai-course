import Foundation

// Android data/model/Models.kt ka Swift version.
// Supabase table columns snake_case hain (CodingKeys me mapping),
// lekin JSONB ke andar ke objects (episodes, blocks, app_settings.data)
// Android camelCase me save karta hai — unke keys camelCase hi rakhe hain.

// MARK: - Flexible decoding helpers (Android optString/optInt jaisi tolerance)

extension KeyedDecodingContainer {
    func flexString(_ key: Key, default fallback: String = "") -> String {
        if let value = try? decodeIfPresent(String.self, forKey: key) { return value }
        if let value = try? decodeIfPresent(Double.self, forKey: key) {
            return value == value.rounded() ? String(Int64(value)) : String(value)
        }
        if let value = try? decodeIfPresent(Bool.self, forKey: key) { return String(value) }
        return fallback
    }

    func flexDouble(_ key: Key, default fallback: Double = 0) -> Double {
        if let value = try? decodeIfPresent(Double.self, forKey: key) { return value }
        if let value = try? decodeIfPresent(String.self, forKey: key),
           let number = Double(value) { return number }
        return fallback
    }

    func flexInt(_ key: Key, default fallback: Int = 0) -> Int {
        Int(flexDouble(key, default: Double(fallback)))
    }

    func flexInt64(_ key: Key, default fallback: Int64 = 0) -> Int64 {
        if let value = try? decodeIfPresent(Int64.self, forKey: key) { return value }
        return Int64(flexDouble(key, default: Double(fallback)))
    }

    func flexBool(_ key: Key, default fallback: Bool = false) -> Bool {
        if let value = try? decodeIfPresent(Bool.self, forKey: key) { return value }
        if let value = try? decodeIfPresent(String.self, forKey: key) {
            return value.lowercased() == "true" || value == "1"
        }
        if let value = try? decodeIfPresent(Double.self, forKey: key) { return value != 0 }
        return fallback
    }

    /// JSONB array ya JSON-string dono handle karta hai (Android bhi dono padhta hai).
    func flexArray<T: Decodable>(_ type: T.Type, _ key: Key) -> [T] {
        if let value = try? decodeIfPresent([T].self, forKey: key) { return value }
        if let text = try? decodeIfPresent(String.self, forKey: key),
           let data = text.data(using: .utf8),
           let decoded = try? JSONDecoder().decode([T].self, from: data) {
            return decoded
        }
        return []
    }

    func flexStringArray(_ key: Key) -> [String] {
        flexArray(String.self, key).filter { !$0.isEmpty }
    }
}

private func nowMillis() -> Int64 { Int64(Date().timeIntervalSince1970 * 1000) }

// MARK: - Enums

enum UserRole: String, Codable, CaseIterable {
    case admin = "ADMIN"
    case student = "STUDENT"
}

enum PortalMode: String, Codable, CaseIterable {
    case admin = "ADMIN"
    case student = "STUDENT"
}

/// Android AppViewModel.StudentTab
enum StudentTab: String, CaseIterable {
    case home, courses, apps, software, profile
}

/// Android AppViewModel.AdminTab
enum AdminTab: String, CaseIterable {
    case dashboard, analytics, homepageCustomizer, appControls, courses, apps,
         categories, slider, live, payments, notifications, manageAdmins,
         settings, messenger, promptPosts
}

// MARK: - Course

struct CourseEpisode: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var episodeNumber: Int = 1
    var title: String = ""
    var description: String = ""
    var videoUrl: String = ""
    var duration: String = ""
    var notesUrl: String = ""
    var isFree: Bool = false
}

extension CourseEpisode {
    enum CodingKeys: String, CodingKey {
        case id, episodeNumber, title, description, videoUrl, duration, notesUrl, isFree
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        episodeNumber = c.flexInt(.episodeNumber, default: 1)
        title = c.flexString(.title)
        description = c.flexString(.description)
        videoUrl = c.flexString(.videoUrl)
        duration = c.flexString(.duration)
        notesUrl = c.flexString(.notesUrl)
        isFree = c.flexBool(.isFree)
    }
}

struct Course: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var title: String = ""
    var categoryId: String = ""
    var categoryName: String = ""
    var description: String = ""
    var price: Double = 0
    var originalPrice: Double = 0
    var discountPercent: Int = 0
    var bannerUrl: String = ""
    var videoUrl: String = ""
    var notesUrl: String = ""
    var qrUrl: String = ""
    var upiId: String = ""
    var episodes: [CourseEpisode] = []
    var viewsCount: Int64 = 0
    var coupon20: String = ""
    var coupon50: String = ""
    var coupon100: String = ""
    var coupon20Qr: String = ""
    var coupon50Qr: String = ""
    var coupon100Qr: String = ""
    var isComingSoon: Bool = false

    var isFree: Bool { price <= 0 && !isComingSoon }
    var totalEpisodes: Int { episodes.count }
    var effectiveVideoUrl: String { videoUrl.isEmpty ? (episodes.first?.videoUrl ?? "") : videoUrl }

    var effectiveDiscountPercent: Int {
        if discountPercent > 0 { return discountPercent }
        if originalPrice > price && originalPrice > 0 {
            return Int(((originalPrice - price) / originalPrice) * 100)
        }
        return 0
    }

    var effectiveOriginalPrice: Double {
        if originalPrice > 0 { return originalPrice }
        if discountPercent > 0 && price > 0 {
            return price / (1.0 - min(Double(discountPercent) / 100.0, 0.95))
        }
        return price
    }
}

extension Course {
    enum CodingKeys: String, CodingKey {
        case id, title, description, price, episodes
        case categoryId = "category_id"
        case categoryName = "category_name"
        case originalPrice = "original_price"
        case discountPercent = "discount_percent"
        case bannerUrl = "banner_url"
        case videoUrl = "video_url"
        case notesUrl = "notes_url"
        case qrUrl = "qr_url"
        case upiId = "upi_id"
        case viewsCount = "views_count"
        case coupon20, coupon50, coupon100
        case coupon20Qr = "coupon20_qr"
        case coupon50Qr = "coupon50_qr"
        case coupon100Qr = "coupon100_qr"
        case isComingSoon = "is_coming_soon"
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        title = c.flexString(.title)
        categoryId = c.flexString(.categoryId)
        categoryName = c.flexString(.categoryName)
        description = c.flexString(.description)
        price = c.flexDouble(.price)
        originalPrice = c.flexDouble(.originalPrice)
        discountPercent = c.flexInt(.discountPercent)
        bannerUrl = c.flexString(.bannerUrl)
        videoUrl = c.flexString(.videoUrl)
        notesUrl = c.flexString(.notesUrl)
        qrUrl = c.flexString(.qrUrl)
        upiId = c.flexString(.upiId)
        episodes = c.flexArray(CourseEpisode.self, .episodes)
            .sorted { $0.episodeNumber < $1.episodeNumber }
        viewsCount = c.flexInt64(.viewsCount)
        coupon20 = c.flexString(.coupon20)
        coupon50 = c.flexString(.coupon50)
        coupon100 = c.flexString(.coupon100)
        coupon20Qr = c.flexString(.coupon20Qr)
        coupon50Qr = c.flexString(.coupon50Qr)
        coupon100Qr = c.flexString(.coupon100Qr)
        isComingSoon = c.flexBool(.isComingSoon)
    }
}

// MARK: - Store App

struct StoreApp: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var title: String = ""
    var category: String = "Tools"
    var logo: String = ""
    var screenshots: [String] = []
    var description: String = ""
    var isFree: Bool = true
    var price: Double = 0
    var originalPrice: Double = 0
    var discountPercent: Int = 0
    var qrCodeUrl: String = ""
    var downloadUrl: String = ""
    var rating: String = "4.9"
    var downloadsCount: String = "10K+"
    var timestamp: Int64 = nowMillis()
    var upiId: String = ""
    var size: String = "25 MB"
    var opensCount: Int64 = 0
    var coupon20: String = ""
    var coupon50: String = ""
    var coupon100: String = ""
    var coupon20Qr: String = ""
    var coupon50Qr: String = ""
    var coupon100Qr: String = ""
    var version: String = "1.0.0"
    var isSoftware: Bool = false

    var effectiveDiscountPercent: Int {
        if discountPercent > 0 { return discountPercent }
        if originalPrice > price && originalPrice > 0 {
            return Int(((originalPrice - price) / originalPrice) * 100)
        }
        return 0
    }

    var effectiveOriginalPrice: Double {
        if originalPrice > 0 { return originalPrice }
        if discountPercent > 0 && price > 0 {
            return price / (1.0 - min(Double(discountPercent) / 100.0, 0.95))
        }
        return price
    }
}

extension StoreApp {
    enum CodingKeys: String, CodingKey {
        case id, title, category, logo, screenshots, description, price
        case isFree = "is_free"
        case originalPrice = "original_price"
        case discountPercent = "discount_percent"
        case qrCodeUrl = "qr_code_url"
        case downloadUrl = "download_url"
        case rating
        case downloadsCount = "downloads_count"
        case timestamp
        case upiId = "upi_id"
        case size
        case opensCount = "opens_count"
        case coupon20, coupon50, coupon100
        case coupon20Qr = "coupon20_qr"
        case coupon50Qr = "coupon50_qr"
        case coupon100Qr = "coupon100_qr"
        case version
        case isSoftware = "is_software"
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        title = c.flexString(.title)
        category = c.flexString(.category, default: "Tools")
        logo = c.flexString(.logo)
        screenshots = c.flexStringArray(.screenshots)
        description = c.flexString(.description)
        isFree = c.flexBool(.isFree, default: true)
        price = c.flexDouble(.price)
        originalPrice = c.flexDouble(.originalPrice)
        discountPercent = c.flexInt(.discountPercent)
        qrCodeUrl = c.flexString(.qrCodeUrl)
        downloadUrl = c.flexString(.downloadUrl)
        rating = c.flexString(.rating, default: "4.9")
        downloadsCount = c.flexString(.downloadsCount, default: "10K+")
        timestamp = c.flexInt64(.timestamp, default: nowMillis())
        upiId = c.flexString(.upiId)
        size = c.flexString(.size, default: "25 MB")
        opensCount = c.flexInt64(.opensCount)
        coupon20 = c.flexString(.coupon20)
        coupon50 = c.flexString(.coupon50)
        coupon100 = c.flexString(.coupon100)
        coupon20Qr = c.flexString(.coupon20Qr)
        coupon50Qr = c.flexString(.coupon50Qr)
        coupon100Qr = c.flexString(.coupon100Qr)
        version = c.flexString(.version, default: "1.0.0")
        isSoftware = c.flexBool(.isSoftware)
    }
}

// MARK: - Category / Promotion / Highlight / Live

struct Category: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var name: String = ""
    var type: String = "COURSE" // "COURSE" or "APP"
}

extension Category {
    enum CodingKeys: String, CodingKey { case id, name, type }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        name = c.flexString(.name)
        type = c.flexString(.type, default: "COURSE").uppercased()
    }
}

struct Promotion: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var img: String = ""
    var link: String = ""
}

extension Promotion {
    enum CodingKeys: String, CodingKey { case id, img, link }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        img = c.flexString(.img)
        link = c.flexString(.link)
    }
}

struct HighlightItem: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var title: String = ""
    var mediaUrl: String = ""
    var thumbnailUrl: String = ""
    var isVideo: Bool = false
    var viewsCount: Int64 = 0
    var likesCount: Int64 = 0
    var timestamp: Int64 = nowMillis()
}

extension HighlightItem {
    enum CodingKeys: String, CodingKey {
        case id, title, timestamp
        case mediaUrl = "media_url"
        case thumbnailUrl = "thumbnail_url"
        case isVideo = "is_video"
        case viewsCount = "views_count"
        case likesCount = "likes_count"
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        title = c.flexString(.title)
        mediaUrl = c.flexString(.mediaUrl)
        thumbnailUrl = c.flexString(.thumbnailUrl)
        isVideo = c.flexBool(.isVideo)
        viewsCount = c.flexInt64(.viewsCount)
        likesCount = c.flexInt64(.likesCount)
        timestamp = c.flexInt64(.timestamp, default: nowMillis())
    }
}

struct LiveSession: Codable, Equatable, Hashable {
    var description: String = ""
    var link: String = ""
    var price: Double = 0
    var status: String = "OFF" // "ON" or "OFF"

    var isLive: Bool { status.uppercased() == "ON" }
}

extension LiveSession {
    enum CodingKeys: String, CodingKey { case description, link, price, status }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        description = c.flexString(.description)
        link = c.flexString(.link)
        price = c.flexDouble(.price)
        status = c.flexString(.status, default: "OFF")
    }
}

// MARK: - Prompt Posts

struct PromptPostBlock: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var type: String = "text" // "header", "text", "cctext", "image"
    var content: String = ""
}

extension PromptPostBlock {
    enum CodingKeys: String, CodingKey { case id, type, content }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        type = c.flexString(.type, default: "text")
        content = c.flexString(.content)
    }
}

struct PromptPost: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var title: String = ""
    var createdAt: Int64 = nowMillis()
    var updatedAt: Int64 = nowMillis()
    var blocks: [PromptPostBlock] = []
}

extension PromptPost {
    enum CodingKeys: String, CodingKey {
        case id, title, blocks
        case createdAt = "created_at"
        case updatedAt = "updated_at"
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        title = c.flexString(.title)
        createdAt = c.flexInt64(.createdAt)
        updatedAt = c.flexInt64(.updatedAt)
        blocks = c.flexArray(PromptPostBlock.self, .blocks)
    }
}

// MARK: - Notification / Payment / Support Chat

struct AppNotification: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var targetType: String = "ALL" // ALL, SINGLE, ADMIN
    var targetEmail: String = ""
    var targetUserId: String = ""
    var message: String = ""
    var link: String = ""
    var timestamp: Int64 = nowMillis()
    var icon: String = "fa-bell"
}

extension AppNotification {
    enum CodingKeys: String, CodingKey {
        case id, message, link, timestamp, icon
        case targetType = "target_type"
        case targetEmail = "target_email"
        case targetUserId = "target_user_id"
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        targetType = c.flexString(.targetType, default: "ALL")
        targetEmail = c.flexString(.targetEmail)
        targetUserId = c.flexString(.targetUserId)
        message = c.flexString(.message)
        link = c.flexString(.link)
        timestamp = c.flexInt64(.timestamp, default: nowMillis())
        icon = c.flexString(.icon, default: "fa-bell")
    }
}

struct PaymentRecord: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var userId: String = ""
    var userEmail: String = ""
    var courseId: String = ""
    var courseTitle: String = ""
    var amount: Double = 0
    var screenshot: String = ""
    var transactionId: String = ""
    var status: String = "PENDING" // PENDING, APPROVED, REJECTED
    var timestamp: Int64 = nowMillis()
    var userUpiId: String = ""

    var utrNumber: String { transactionId.isEmpty ? screenshot : transactionId }
}

extension PaymentRecord {
    enum CodingKeys: String, CodingKey {
        case id, amount, screenshot, status, timestamp
        case userId = "user_id"
        case userEmail = "user_email"
        case courseId = "course_id"
        case courseTitle = "course_title"
        case transactionId = "transaction_id"
        case userUpiId = "user_upi_id"
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        userId = c.flexString(.userId)
        userEmail = c.flexString(.userEmail)
        courseId = c.flexString(.courseId)
        courseTitle = c.flexString(.courseTitle, default: "Course")
        amount = c.flexDouble(.amount)
        screenshot = c.flexString(.screenshot)
        transactionId = c.flexString(.transactionId)
        status = c.flexString(.status, default: "PENDING")
        timestamp = c.flexInt64(.timestamp, default: nowMillis())
        userUpiId = c.flexString(.userUpiId)
    }
}

struct SupportChatMessage: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var senderUid: String = ""
    var senderName: String = ""
    var senderEmail: String = ""
    var recipientUid: String = "" // "admin" or user's UID
    var message: String = ""
    var isFromAdmin: Bool = false
    var isUserPremium: Bool = false
    var timestamp: Int64 = nowMillis()
}

extension SupportChatMessage {
    enum CodingKeys: String, CodingKey {
        case id, message, timestamp
        case senderUid = "sender_uid"
        case senderName = "sender_name"
        case senderEmail = "sender_email"
        case recipientUid = "recipient_uid"
        case isFromAdmin = "is_from_admin"
        case isUserPremium = "is_user_premium"
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        senderUid = c.flexString(.senderUid)
        senderName = c.flexString(.senderName, default: "Student")
        senderEmail = c.flexString(.senderEmail)
        recipientUid = c.flexString(.recipientUid)
        message = c.flexString(.message)
        isFromAdmin = c.flexBool(.isFromAdmin)
        isUserPremium = c.flexBool(.isUserPremium)
        timestamp = c.flexInt64(.timestamp, default: nowMillis())
    }
}

// MARK: - User / Admin

struct AppUser: Identifiable, Codable, Equatable, Hashable {
    var uid: String = ""
    var email: String = ""
    var name: String = ""
    var role: String = "student"
    var courses: [String: Bool] = [:]
    var quizPoints: Int = 0
    var currentDeviceId: String = ""

    var id: String { uid }
    var isAdmin: Bool { role.lowercased() == "admin" }
    func ownsCourse(_ courseId: String) -> Bool { courses[courseId] == true }
}

extension AppUser {
    // users table: id, email, name, role, quiz_points, current_device_id
    // (courses map table column nahi hai — user_courses se aata hai)
    enum CodingKeys: String, CodingKey {
        case email, name, role
        case uid = "id"
        case quizPoints = "quiz_points"
        case currentDeviceId = "current_device_id"
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        uid = c.flexString(.uid)
        email = c.flexString(.email)
        name = c.flexString(.name)
        role = c.flexString(.role, default: "student")
        courses = [:]
        quizPoints = c.flexInt(.quizPoints)
        currentDeviceId = c.flexString(.currentDeviceId)
    }
}

struct AdminRoleRecord: Identifiable, Codable, Equatable, Hashable {
    var email: String = ""
    var addedAt: Int64 = nowMillis()
    var isPrimary: Bool = false

    var id: String { email }
}

extension AdminRoleRecord {
    enum CodingKeys: String, CodingKey {
        case email
        case addedAt = "added_at"
        case isPrimary = "is_primary"
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        email = c.flexString(.email)
        addedAt = c.flexInt64(.addedAt)
        isPrimary = c.flexBool(.isPrimary)
    }
}

/// user_courses table row
struct UserCourse: Codable, Equatable, Hashable {
    var userId: String = ""
    var courseId: String = ""

    enum CodingKeys: String, CodingKey {
        case userId = "user_id"
        case courseId = "course_id"
    }
}

/// user_sessions table row
struct UserSessionRecord: Codable, Equatable, Hashable {
    var userId: String = ""
    var email: String = ""
    var currentDeviceId: String = ""
    var updatedAt: Int64 = nowMillis()

    enum CodingKeys: String, CodingKey {
        case email
        case userId = "user_id"
        case currentDeviceId = "current_device_id"
        case updatedAt = "updated_at"
    }
}

// MARK: - Settings

struct SupportLink: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var title: String = ""
    var url: String = ""
}

extension SupportLink {
    enum CodingKeys: String, CodingKey { case id, title, url }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        id = c.flexString(.id)
        title = c.flexString(.title)
        url = c.flexString(.url)
    }
}

/// app_settings.data JSONB ke andar camelCase me save hota hai (Android parity).
struct AppSettings: Codable, Equatable, Hashable {
    var appName: String = "MrAarif Store"
    var appLogo: String = ""
    var supportLink: String = ""
    var policyText: String = "Welcome to our learning platform. We protect your privacy and ensure your personal data is handled securely."
    var featuredVideoUrl: String = ""
    var featuredVideoTitle: String = "Creator Masterclass: Viral Content & Editing"
    var featuredVideoThumbnail: String = ""
    var featuredVideoDesc: String = "Official featured masterclass selected by admin."
    var homepageHeadline: String = "Become a Creator"
    var homepageSubtitle: String = "YouTube & Facebook Mastery"
    var showHomepageHeadline: Bool = true
    var showFeaturedVideo: Bool = true
    var latestVersionName: String = "2.1"
    var latestVersionCode: Int = 2
    var updateDownloadUrl: String = ""
    var updateReleaseNotes: String = "Bug fixes, direct APK download, performance boosts, and updated creator catalog."
    var isUpdateForce: Bool = false
    var quizTitle: String = "Become a Creator"
    var quizSubtitle: String = "YouTube & Facebook Mastery"
    var quizDescription: String = "Play interactive bilingual creator quizzes, master viral algorithms, and earn points on your profile!"
    var quizBadge: String = "Daily Quiz"
    var featuredCourseIds: [String] = []
    var supportLinks: [SupportLink] = []
    var homepageFootline: String = "Empowering Creators Worldwide"
    var homepageFootSubtitle: String = "Start your digital journey with proven courses and premium tools"
    var showHomepageFootline: Bool = true
    var promptPostsUrl: String = "https://mraarifxv.github.io/mraarif-prompts/"
}

extension AppSettings {
    enum CodingKeys: String, CodingKey {
        case appName, appLogo, supportLink, policyText
        case featuredVideoUrl, featuredVideoTitle, featuredVideoThumbnail, featuredVideoDesc
        case homepageHeadline, homepageSubtitle, showHomepageHeadline, showFeaturedVideo
        case latestVersionName, latestVersionCode, updateDownloadUrl, updateReleaseNotes, isUpdateForce
        case quizTitle, quizSubtitle, quizDescription, quizBadge
        case featuredCourseIds, supportLinks
        case homepageFootline, homepageFootSubtitle, showHomepageFootline
        case promptPostsUrl, promptPostUrl
    }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        let d = AppSettings()
        appName = c.flexString(.appName, default: d.appName)
        appLogo = c.flexString(.appLogo, default: d.appLogo)
        supportLink = c.flexString(.supportLink, default: d.supportLink)
        policyText = c.flexString(.policyText, default: d.policyText)
        featuredVideoUrl = c.flexString(.featuredVideoUrl, default: d.featuredVideoUrl)
        featuredVideoTitle = c.flexString(.featuredVideoTitle, default: d.featuredVideoTitle)
        featuredVideoThumbnail = c.flexString(.featuredVideoThumbnail, default: d.featuredVideoThumbnail)
        featuredVideoDesc = c.flexString(.featuredVideoDesc, default: d.featuredVideoDesc)
        homepageHeadline = c.flexString(.homepageHeadline, default: d.homepageHeadline)
        homepageSubtitle = c.flexString(.homepageSubtitle, default: d.homepageSubtitle)
        showHomepageHeadline = c.flexBool(.showHomepageHeadline, default: d.showHomepageHeadline)
        showFeaturedVideo = c.flexBool(.showFeaturedVideo, default: d.showFeaturedVideo)
        latestVersionName = c.flexString(.latestVersionName, default: d.latestVersionName)
        latestVersionCode = c.flexInt(.latestVersionCode, default: d.latestVersionCode)
        updateDownloadUrl = c.flexString(.updateDownloadUrl, default: d.updateDownloadUrl)
        updateReleaseNotes = c.flexString(.updateReleaseNotes, default: d.updateReleaseNotes)
        isUpdateForce = c.flexBool(.isUpdateForce, default: d.isUpdateForce)
        quizTitle = c.flexString(.quizTitle, default: d.quizTitle)
        quizSubtitle = c.flexString(.quizSubtitle, default: d.quizSubtitle)
        quizDescription = c.flexString(.quizDescription, default: d.quizDescription)
        quizBadge = c.flexString(.quizBadge, default: d.quizBadge)
        featuredCourseIds = c.flexStringArray(.featuredCourseIds)
        supportLinks = c.flexArray(SupportLink.self, .supportLinks)
        homepageFootline = c.flexString(.homepageFootline, default: d.homepageFootline)
        homepageFootSubtitle = c.flexString(.homepageFootSubtitle, default: d.homepageFootSubtitle)
        showHomepageFootline = c.flexBool(.showHomepageFootline, default: d.showHomepageFootline)
        // Supabase me purani singular key (promptPostUrl) bhi ho sakti hai —
        // Android ki tarah dono padho, warna admin ka badla link iPhone par ignore hoga.
        let promptsUrl = c.flexString(.promptPostsUrl)
        let legacyPromptsUrl = c.flexString(.promptPostUrl)
        promptPostsUrl = !promptsUrl.isEmpty ? promptsUrl
            : (!legacyPromptsUrl.isEmpty ? legacyPromptsUrl : d.promptPostsUrl)
    }
    func encode(to encoder: Encoder) throws {
        var c = encoder.container(keyedBy: CodingKeys.self)
        try c.encode(appName, forKey: .appName)
        try c.encode(appLogo, forKey: .appLogo)
        try c.encode(supportLink, forKey: .supportLink)
        try c.encode(policyText, forKey: .policyText)
        try c.encode(featuredVideoUrl, forKey: .featuredVideoUrl)
        try c.encode(featuredVideoTitle, forKey: .featuredVideoTitle)
        try c.encode(featuredVideoThumbnail, forKey: .featuredVideoThumbnail)
        try c.encode(featuredVideoDesc, forKey: .featuredVideoDesc)
        try c.encode(homepageHeadline, forKey: .homepageHeadline)
        try c.encode(homepageSubtitle, forKey: .homepageSubtitle)
        try c.encode(showHomepageHeadline, forKey: .showHomepageHeadline)
        try c.encode(showFeaturedVideo, forKey: .showFeaturedVideo)
        try c.encode(latestVersionName, forKey: .latestVersionName)
        try c.encode(latestVersionCode, forKey: .latestVersionCode)
        try c.encode(updateDownloadUrl, forKey: .updateDownloadUrl)
        try c.encode(updateReleaseNotes, forKey: .updateReleaseNotes)
        try c.encode(isUpdateForce, forKey: .isUpdateForce)
        try c.encode(quizTitle, forKey: .quizTitle)
        try c.encode(quizSubtitle, forKey: .quizSubtitle)
        try c.encode(quizDescription, forKey: .quizDescription)
        try c.encode(quizBadge, forKey: .quizBadge)
        try c.encode(featuredCourseIds, forKey: .featuredCourseIds)
        try c.encode(supportLinks, forKey: .supportLinks)
        try c.encode(homepageFootline, forKey: .homepageFootline)
        try c.encode(homepageFootSubtitle, forKey: .homepageFootSubtitle)
        try c.encode(showHomepageFootline, forKey: .showHomepageFootline)
        // Dono keys likho taaki purana Android (singular) aur naya code
        // (plural) dono admin ka link padh sakein.
        try c.encode(promptPostsUrl, forKey: .promptPostsUrl)
        try c.encode(promptPostsUrl, forKey: .promptPostUrl)
    }
}

/// app_settings table row: id = "global", data = AppSettings JSON
struct AppSettingsRow: Codable, Equatable {
    var id: String = "global"
    var data: AppSettings = AppSettings()
}

struct AdminSettings: Codable, Equatable, Hashable {
    var upi: String = ""
    var qr: String = ""
}

extension AdminSettings {
    enum CodingKeys: String, CodingKey { case upi, qr }
    init(from decoder: Decoder) throws {
        let c = try decoder.container(keyedBy: CodingKeys.self)
        upi = c.flexString(.upi)
        qr = c.flexString(.qr)
    }
}

// MARK: - Local-only models (Android Models.kt, table nahi hai)

struct WatchHistoryItem: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var courseId: String = ""
    var courseTitle: String = ""
    var episodeId: String = ""
    var episodeTitle: String = ""
    var thumbnailUrl: String = ""
    var videoUrl: String = ""
    var durationText: String = ""
    var watchedTimestamp: Int64 = nowMillis()
}

struct CreatorQuizQuestion: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var questionEn: String = ""
    var questionHi: String = ""
    var optionsEn: [String] = []
    var optionsHi: [String] = []
    var correctOptionIndex: Int = 0
    var explanationEn: String = ""
    var explanationHi: String = ""
}

struct Coupon100UnlockRecord: Codable, Equatable, Hashable {
    var userId: String = ""
    var itemId: String = ""
    var itemVersion: String = ""
    var appLatestVersion: String = ""
    var buildVersion: String = ""
    var timestamp: Int64 = nowMillis()
}

struct DownloadedFileRecord: Identifiable, Codable, Equatable, Hashable {
    var id: String = ""
    var userId: String = ""
    var appId: String = ""
    var name: String = ""
    var title: String = ""
    var url: String = ""
    var filePath: String = ""
    var sizeBytes: Int64 = 0
    var sizeFormatted: String = ""
    var timestamp: Int64 = nowMillis()
    var status: String = "COMPLETED"
}
