import Foundation

// Android data/supabase/SupabaseDbManager.kt (syncFromSupabase) ka Swift version.
// Admin jo bhi post/update kare, refresh() par turant dikhega —
// UI me .refreshable { await repository.refresh() } lagana hai.

@MainActor
final class StoreRepository: ObservableObject {
    @Published private(set) var storeApps: [StoreApp] = []
    @Published private(set) var courses: [Course] = []
    @Published private(set) var categories: [Category] = []
    @Published private(set) var highlights: [HighlightItem] = []
    @Published private(set) var promotions: [Promotion] = []
    @Published private(set) var promptPosts: [PromptPost] = []
    @Published private(set) var notifications: [AppNotification] = []
    @Published private(set) var payments: [PaymentRecord] = []
    @Published private(set) var supportChats: [SupportChatMessage] = []
    @Published private(set) var appSettings = AppSettings()
    @Published private(set) var adminSettings = AdminSettings()
    @Published private(set) var liveSession = LiveSession()
    @Published private(set) var adminEmails: [AdminRoleRecord] = []
    @Published private(set) var ownedCourseIds: Set<String> = []

    @Published private(set) var isRefreshing = false
    @Published private(set) var lastRefreshedAt: Date?
    @Published var lastError: String?

    private let client = SupabaseClient.shared

    // MARK: - Derived helpers (UI subagents ke liye)

    var softwareApps: [StoreApp] { storeApps.filter(\.isSoftware) }
    var regularApps: [StoreApp] { storeApps.filter { !$0.isSoftware } }
    var courseCategories: [Category] { categories.filter { $0.type == "COURSE" } }
    var appCategories: [Category] { categories.filter { $0.type == "APP" } }
    var featuredCourses: [Course] {
        let ids = appSettings.featuredCourseIds
        guard !ids.isEmpty else { return courses }
        return ids.compactMap { id in courses.first { $0.id == id } }
    }

    func ownsCourse(_ courseId: String) -> Bool { ownedCourseIds.contains(courseId) }

    // MARK: - Refresh (pull-to-refresh ready)

    /// Saara public data ek saath fresh fetch karta hai.
    /// Ek table fail ho to baaki phir bhi update hote hain, purana data bana rehta hai.
    func refresh() async {
        guard !isRefreshing else { return }
        isRefreshing = true
        defer {
            isRefreshing = false
            lastRefreshedAt = Date()
        }

        async let apps: Void = fetchStoreApps()
        async let coursesTask: Void = fetchCourses()
        async let categoriesTask: Void = fetchCategories()
        async let highlightsTask: Void = fetchHighlights()
        async let promotionsTask: Void = fetchPromotions()
        async let postsTask: Void = fetchPromptPosts()
        async let notificationsTask: Void = fetchNotifications()
        async let settingsTask: Void = fetchSettings()
        async let adminsTask: Void = fetchAdminEmails()

        _ = await (apps, coursesTask, categoriesTask, highlightsTask, promotionsTask,
                   postsTask, notificationsTask, settingsTask, adminsTask)
    }

    /// Login user ke owned courses (user_courses) + payments/chats jab zaroorat ho.
    func refreshUserData(userId: String) async {
        guard !userId.isEmpty else { return }
        if let rows: [UserCourse] = try? await client.select(
            "user_courses", query: "user_id=eq.\(userId)&select=course_id"
        ) {
            ownedCourseIds = Set(rows.map(\.courseId).filter { !$0.isEmpty })
        }
    }

    func fetchPayments() async {
        await load("payments", query: "select=*&order=timestamp.desc") { (rows: [PaymentRecord]) in
            self.payments = rows.filter { !$0.id.isEmpty }
        }
    }

    func fetchSupportChats() async {
        await load("support_chats", query: "select=*&order=timestamp.asc") { (rows: [SupportChatMessage]) in
            self.supportChats = rows.filter { !$0.id.isEmpty && !$0.message.isEmpty }
        }
    }

    // MARK: - Individual fetches (Android queries jaisi)

    func fetchStoreApps() async {
        await load("store_apps", query: "select=*&order=timestamp.desc") { (rows: [StoreApp]) in
            self.storeApps = rows.filter { !$0.id.isEmpty && !$0.title.isEmpty }
        }
    }

    func fetchCourses() async {
        await load("courses", query: "select=*&order=created_at.desc") { (rows: [Course]) in
            self.courses = rows.filter { !$0.id.isEmpty && !$0.title.isEmpty }
        }
    }

    func fetchCategories() async {
        await load("categories", query: "select=*") { (rows: [Category]) in
            var seen = Set<String>()
            self.categories = rows.filter {
                !$0.id.isEmpty && !$0.name.isEmpty && seen.insert($0.id).inserted
            }
        }
    }

    func fetchHighlights() async {
        await load("highlights", query: "select=*&order=timestamp.desc") { (rows: [HighlightItem]) in
            self.highlights = rows.filter { !$0.id.isEmpty }
        }
    }

    func fetchPromotions() async {
        await load("promotions", query: "select=*") { (rows: [Promotion]) in
            self.promotions = rows.filter { !$0.id.isEmpty && !$0.img.isEmpty }
        }
    }

    func fetchPromptPosts() async {
        await load("prompt_posts", query: "select=*&order=created_at.desc") { (rows: [PromptPost]) in
            self.promptPosts = rows.filter { !$0.id.isEmpty }
        }
    }

    func fetchNotifications() async {
        await load("notifications", query: "select=*&order=timestamp.desc&limit=50") { (rows: [AppNotification]) in
            self.notifications = rows.filter { !$0.id.isEmpty && !$0.message.isEmpty }
        }
    }

    func fetchAdminEmails() async {
        await load("admin_emails", query: "select=*") { (rows: [AdminRoleRecord]) in
            self.adminEmails = rows.filter { !$0.email.isEmpty }
        }
    }

    func fetchSettings() async {
        if let rows: [AppSettingsRow] = try? await client.select(
            "app_settings", query: "id=eq.global&select=*"
        ), let row = rows.first {
            appSettings = row.data
        }
        if let rows: [AdminSettings] = try? await client.select(
            "admin_settings", query: "id=eq.global&select=*"
        ), let row = rows.first {
            adminSettings = row
        }
        if let rows: [LiveSession] = try? await client.select(
            "live_session", query: "id=eq.global&select=*"
        ), let row = rows.first {
            liveSession = row
        }
    }

    // MARK: - Generic write passthrough (admin UI ke liye)

    func upsert<T: Encodable>(_ table: String, _ value: T) async throws {
        _ = try await client.upsert(table, value)
    }

    func delete(_ table: String, query: String) async throws {
        try await client.delete(table, query: query)
    }

    // MARK: - Private

    private func load<T: Decodable>(
        _ table: String,
        query: String,
        apply: ([T]) -> Void
    ) async {
        do {
            let rows: [T] = try await client.select(table, query: query)
            // Success par empty list bhi apply hoti hai taaki admin ka
            // delete kiya hua item refresh par gayab ho jaye.
            apply(rows)
        } catch {
            lastError = "\(table): \(error.localizedDescription)"
        }
    }
}
