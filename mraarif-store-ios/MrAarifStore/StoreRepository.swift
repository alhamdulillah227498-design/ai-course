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
    /// ownedCourseIds kis account ke hain — access sirf usi ID ko
    /// milega jisne buy/grant liya hai, dusre account ko kabhi nahi.
    private(set) var ownedCourseIdsOwnerId: String = "" 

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

    /// Owned check hamesha account ID ke saath: purane user ke
    /// ownedCourseIds naye user ko access nahi de sakte.
    func ownsCourse(_ courseId: String, userId: String) -> Bool {
        !userId.isEmpty && ownedCourseIdsOwnerId == userId
            && ownedCourseIds.contains(courseId)
    }

    /// Logout / account switch par purane user ka access turant
    /// saaf karo (naya data aane ka wait nahi).
    func clearUserOwnedData() {
        ownedCourseIds = []
        ownedCourseIdsOwnerId = ""
    }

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
        guard !userId.isEmpty else {
            clearUserOwnedData()
            return
        }
        // Account badla hai to purane user ke owned courses fetch
        // complete hone se pehle hi hata do — beech me dusra
        // account paid course access na kar paye.
        if ownedCourseIdsOwnerId != userId {
            clearUserOwnedData()
        }
        if let rows: [UserCourse] = try? await client.select(
            "user_courses", query: "user_id=eq.\(userId)&select=course_id"
        ) {
            ownedCourseIds = Set(rows.map(\.courseId).filter { !$0.isEmpty })
            ownedCourseIdsOwnerId = userId
        } else if ownedCourseIdsOwnerId != userId {
            // Fetch fail: purana access wapas mat lao, khaali rakho.
            clearUserOwnedData()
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
            self.detectNewApps(self.storeApps)
        }
    }

    func fetchCourses() async {
        await load("courses", query: "select=*&order=created_at.desc") { (rows: [Course]) in
            self.courses = rows.filter { !$0.id.isEmpty && !$0.title.isEmpty }
            self.detectNewCourses(self.courses)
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
            self.detectNewPromptPosts(self.promptPosts)
        }
    }

    func fetchNotifications() async {
        await load("notifications", query: "select=*&order=timestamp.desc&limit=50") { (rows: [AppNotification]) in
            self.notifications = rows.filter { !$0.id.isEmpty && !$0.message.isEmpty }
            self.detectNewNotifications(self.notifications)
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

    // MARK: - New-content local notifications
    //
    // Har successful fetch ke baad last-seen fingerprints se compare
    // hota hai (StudentLocalStore). Pehli fetch sirf baseline set
    // karti hai. Naye/badle items queue hote hain aur thodi der
    // (debounce) baad ek saath bheje jate hain taaki parallel refresh
    // me har table alag-alag spam na kare. In-app sheet/badge
    // notifications table se pehle ki tarah @Published se update hota
    // hai. Asli APNs push sideload IPA me mumkin nahi — ye local
    // notification hi best possible hai (NotificationsView.swift
    // me LocalNotificationCenter dekho).

    private struct PendingLocalNotification {
        let identifier: String
        let title: String
        let body: String
        let link: String
        /// Banner tap par app ke andar khulne wala item (type + id
        /// userInfo me jata hai). Nil ho to link se parse hota hai.
        let deepLink: NotificationDeepLink?
        let notificationId: String
    }

    private var pendingLocalNotifications: [PendingLocalNotification] = []
    private var flushTask: Task<Void, Never>?

    private func queueLocalNotification(identifier: String, title: String,
                                        body: String, link: String = "",
                                        deepLink: NotificationDeepLink? = nil,
                                        notificationId: String = "") {
        pendingLocalNotifications.append(PendingLocalNotification(
            identifier: identifier, title: title, body: body, link: link,
            deepLink: deepLink, notificationId: notificationId
        ))
        flushTask?.cancel()
        flushTask = Task { [weak self] in
            try? await Task.sleep(nanoseconds: 800_000_000)
            guard !Task.isCancelled else { return }
            self?.flushPendingLocalNotifications()
        }
    }

    /// Queue hue notifications turant bhejo. Background refresh handler
    /// ise refresh() ke baad bulata hai taaki task khatam hone se
    /// pehle deliver ho jayein.
    func flushPendingLocalNotifications() {
        flushTask?.cancel()
        flushTask = nil
        let pending = pendingLocalNotifications
        pendingLocalNotifications = []
        guard !pending.isEmpty else { return }
        if pending.count <= 3 {
            for item in pending {
                LocalNotificationCenter.post(
                    identifier: item.identifier,
                    title: item.title, body: item.body, link: item.link,
                    deepLink: item.deepLink,
                    notificationId: item.notificationId
                )
            }
        } else {
            // Admin bulk add kare to 20 banner nahi, ek summary.
            let preview = pending.prefix(2).map(\.body).joined(separator: "\n")
            LocalNotificationCenter.post(
                identifier: "content-summary-\(Int(Date().timeIntervalSince1970))",
                title: "\(pending.count) New Updates 🎉",
                body: preview + "\nTap to open MrAarif Store and see all.",
                deepLink: .notifications
            )
        }
    }

    private func detectNewCourses(_ courses: [Course]) {
        let changed = StudentLocalStore.detectNewContent(
            .course,
            current: courses.map {
                (id: $0.id,
                 fingerprint: "\($0.title)|\($0.price)|\($0.episodes.count)|\($0.isComingSoon)")
            }
        )
        for change in changed {
            guard let course = courses.first(where: { $0.id == change.id })
            else { continue }
            queueLocalNotification(
                identifier: "course-\(course.id)",
                title: change.isNew ? "New Course Added 🎓" : "Course Updated 🎓",
                body: course.title,
                deepLink: .course(id: course.id)
            )
        }
    }

    private func detectNewApps(_ apps: [StoreApp]) {
        // Apps aur software alag kind: ek ka baseline doosre ko
        // disturb na kare, aur notification text sahi aaye.
        for (kind, subset) in [
            (StudentLocalStore.SeenContentKind.app, apps.filter { !$0.isSoftware }),
            (StudentLocalStore.SeenContentKind.software, apps.filter(\.isSoftware))
        ] {
            let changed = StudentLocalStore.detectNewContent(
                kind,
                current: subset.map {
                    (id: $0.id,
                     fingerprint: "\($0.title)|\($0.version)|\($0.price)|\($0.downloadUrl)|\($0.size)")
                }
            )
            for change in changed {
                guard let app = subset.first(where: { $0.id == change.id })
                else { continue }
                let label = app.isSoftware ? "Software 💻" : "App 📱"
                queueLocalNotification(
                    identifier: "\(kind.rawValue)-\(app.id)",
                    title: change.isNew ? "New \(label) Added" : "\(label) Updated",
                    body: app.title,
                    deepLink: app.isSoftware
                        ? .software(id: app.id) : .app(id: app.id)
                )
            }
        }
    }

    private func detectNewPromptPosts(_ posts: [PromptPost]) {
        let changed = StudentLocalStore.detectNewContent(
            .prompt,
            current: posts.map {
                (id: $0.id,
                 fingerprint: "\($0.title)|\($0.updatedAt)|\($0.blocks.count)")
            }
        )
        for change in changed {
            guard let post = posts.first(where: { $0.id == change.id })
            else { continue }
            queueLocalNotification(
                identifier: "prompt-\(post.id)",
                title: change.isNew ? "New Prompt Post ✨" : "Prompt Post Updated ✨",
                body: post.title.isEmpty ? "New prompt post available" : post.title,
                deepLink: .prompt(id: post.id)
            )
        }
    }

    private func detectNewNotifications(_ notifications: [AppNotification]) {
        // Sirf ALL type ka local banner: SINGLE kisi ek user ke liye
        // hota hai (repository ko current user nahi pata, aur galat
        // user/logout ke baad banner leak hoga) — woh in-app sheet/
        // badge me pehle ki tarah dikhega. ADMIN aur payment-
        // verification wale user ko kabhi nahi (audit §10.7).
        let visible = notifications.filter { item in
            guard item.targetType.uppercased() == "ALL" else { return false }
            let message = item.message.lowercased()
            return !message.contains("payment verification")
                && !message.contains("verify payment")
                && !message.contains("utr")
        }
        let changed = StudentLocalStore.detectNewContent(
            .notification,
            current: visible.map {
                (id: $0.id, fingerprint: "\($0.message)|\($0.link)")
            }
        )
        for change in changed where change.isNew {
            guard let item = visible.first(where: { $0.id == change.id })
            else { continue }
            queueLocalNotification(
                identifier: "notification-\(item.id)",
                title: "MrAarif Store 🔔",
                body: item.message,
                link: item.link,
                // Internal link ("course_<id>" waghera) app ke andar
                // khulega; external link post() browser ke liye rakhta
                // hai; link khali ho to notifications list khulti hai.
                deepLink: NotificationDeepLink.parse(link: item.link)
                    ?? (NotificationDeepLink.externalURL(link: item.link) == nil
                        ? .notifications : nil),
                notificationId: item.id
            )
        }
    }

    // MARK: - Shared counters (Android + iPhone ek hi Supabase count)
    //
    // Highlights: highlights.views_count / likes_count (Android
    // incrementHighlightView/toggleHighlightLike yahi columns upsert
    // karta hai). Course: courses.views_count.
    //
    // Purana iOS code screen par aaye stale snapshot par +1 karke
    // PATCH karta tha aur local state update hi nahi karta tha, isliye
    // count aage badhta hi nahi tha aur dusri taraf (Android) ke
    // increments overwrite ho sakte the. Ab har increment pehle
    // server se fresh count padhta hai, phir conditional PATCH
    // (column=eq.puranaCount) karta hai — beech me kisi aur ne count
    // badhaya ho to PATCH khaali lautta hai aur fresh count ke saath
    // retry hota hai, kisi ka increment khoya nahi jata. Naya count
    // local @Published state me bhi lag jata hai taaki card/detail
    // turant wahi dikhaye jo server par hai; refresh() bhi hamesha
    // select=* se fresh counters laata hai.

    private struct ViewsCountRow: Codable {
        var viewsCount: Int64
        enum CodingKeys: String, CodingKey {
            case viewsCount = "views_count"
        }
    }

    private struct LikesCountRow: Codable {
        var likesCount: Int64
        enum CodingKeys: String, CodingKey {
            case likesCount = "likes_count"
        }
    }

    private static func counterQueryValue(_ value: String) -> String {
        var allowed = CharacterSet.alphanumerics
        allowed.insert(charactersIn: "-_.~")
        return value.addingPercentEncoding(
            withAllowedCharacters: allowed) ?? value
    }

    /// Ek counter column ko delta se badhao/gatao (0 se neeche nahi).
    /// Server par final count return hota hai; network fail par nil.
    private func adjustCounter(
        table: String, id: String, column: String, delta: Int64
    ) async -> Int64? {
        guard !id.isEmpty, delta != 0 else { return nil }
        let encodedId = Self.counterQueryValue(id)
        for _ in 0..<4 {
            // 1) Fresh count server se (stale snapshot kabhi nahi).
            let current: Int64?
            if column == "likes_count" {
                let rows: [LikesCountRow]? = try? await client.select(
                    table, query: "id=eq.\(encodedId)&select=likes_count")
                current = rows?.first?.likesCount
            } else {
                let rows: [ViewsCountRow]? = try? await client.select(
                    table, query: "id=eq.\(encodedId)&select=views_count")
                current = rows?.first?.viewsCount
            }
            guard let current else { return nil }
            let updated = max(0, current + delta)
            if updated == current { return current }
            // 2) Conditional PATCH: sirf tab lage jab count abhi bhi
            //    wahi ho jo humne padha tha.
            let query = "id=eq.\(encodedId)&\(column)=eq.\(current)"
            do {
                let data: Data
                if column == "likes_count" {
                    data = try await client.update(
                        table, query: query,
                        LikesCountRow(likesCount: updated))
                } else {
                    data = try await client.update(
                        table, query: query,
                        ViewsCountRow(viewsCount: updated))
                }
                // Representation khaali = beech me count badal gaya,
                // fresh count padh ke dobara try karo.
                let applied = (try? JSONSerialization.jsonObject(
                    with: data) as? [Any])?.isEmpty == false
                if applied { return updated }
            } catch {
                return nil
            }
        }
        return nil
    }

    /// Course khulne par views +1 (Android recordCourseView wala
    /// event: course detail open). Local state bhi update hoti hai.
    @discardableResult
    func incrementCourseViews(id: String) async -> Int64? {
        // Optimistic: UI turant +1 dikhaye, server result se reconcile.
        if let index = courses.firstIndex(where: { $0.id == id }) {
            courses[index].viewsCount += 1
        }
        let result = await adjustCounter(
            table: "courses", id: id, column: "views_count", delta: 1)
        if let result,
           let index = courses.firstIndex(where: { $0.id == id }) {
            courses[index].viewsCount = result
        }
        return result
    }

    /// Highlight page active hone par views +1 (Android viewer ka
    /// LaunchedEffect(hl.id) -> incrementHighlightView).
    @discardableResult
    func incrementHighlightViews(id: String) async -> Int64? {
        if let index = highlights.firstIndex(where: { $0.id == id }) {
            highlights[index].viewsCount += 1
        }
        let result = await adjustCounter(
            table: "highlights", id: id, column: "views_count", delta: 1)
        if let result,
           let index = highlights.firstIndex(where: { $0.id == id }) {
            highlights[index].viewsCount = result
        }
        return result
    }

    /// Like toggle par likes +/-1 (Android toggleHighlightLike;
    /// liked state dono taraf device-local set me rehta hai).
    @discardableResult
    func adjustHighlightLikes(id: String, delta: Int64) async -> Int64? {
        if let index = highlights.firstIndex(where: { $0.id == id }) {
            highlights[index].likesCount = max(
                0, highlights[index].likesCount + delta)
        }
        let result = await adjustCounter(
            table: "highlights", id: id, column: "likes_count",
            delta: delta)
        if let result,
           let index = highlights.firstIndex(where: { $0.id == id }) {
            highlights[index].likesCount = result
        }
        return result
    }

    /// Admin save se pehle server ke fresh counters utha lo taaki
    /// purane snapshot ka upsert views/likes peeche na kar de.
    func freshCourseViewsCount(id: String) async -> Int64? {
        let rows: [ViewsCountRow]? = try? await client.select(
            "courses",
            query: "id=eq.\(Self.counterQueryValue(id))&select=views_count")
        return rows?.first?.viewsCount
    }

    func freshHighlightCounts(
        id: String
    ) async -> (views: Int64, likes: Int64)? {
        struct Row: Decodable {
            var viewsCount: Int64
            var likesCount: Int64
            enum CodingKeys: String, CodingKey {
                case viewsCount = "views_count"
                case likesCount = "likes_count"
            }
        }
        let rows: [Row]? = try? await client.select(
            "highlights",
            query: "id=eq.\(Self.counterQueryValue(id))"
                + "&select=views_count,likes_count")
        guard let row = rows?.first else { return nil }
        return (row.viewsCount, row.likesCount)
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
