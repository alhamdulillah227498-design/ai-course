import Foundation

// Admin panel ke saare Supabase writes.
// Android data/supabase/SupabaseDbManager.kt ke payloads ki parity:
// wahi tables, wahi columns, wahi ID prefixes, wahi notification messages.
// Shared files (Models/StoreRepository/SupabaseClient) edit nahi kiye gaye —
// ye extension unhi ke generic upsert/update/delete/select use karta hai.

extension StoreRepository {

    // MARK: - Helpers

    /// Android jaisa client-generated ID: "course_" + UUID ke pehle 8 chars.
    nonisolated static func adminNewId(_ prefix: String) -> String {
        prefix + String(UUID().uuidString.prefix(8)).lowercased()
    }

    nonisolated static var adminNowMillis: Int64 { Int64(Date().timeIntervalSince1970 * 1000) }

    /// PostgREST filter value ko safe encode karo (email me +/@ aadi).
    nonisolated static func adminQueryValue(_ value: String) -> String {
        var allowed = CharacterSet.urlQueryAllowed
        allowed.remove(charactersIn: "&=+")
        return value.addingPercentEncoding(withAllowedCharacters: allowed) ?? value
    }

    private var adminClient: SupabaseClient { SupabaseClient.shared }

    /// Admin data ek saath: catalog/settings (refresh) + payments + support chats.
    /// refresh() payments/chats nahi laata, isliye admin shell ye call karta hai.
    func refreshAdminData() async {
        await refresh()
        await fetchPayments()
        await fetchSupportChats()
    }

    // MARK: - Courses (Android addCourse/updateCourse/deleteCourse)

    func adminSaveCourse(_ course: Course, notifyUsers: Bool) async throws {
        var saved = course
        let isNew = saved.id.isEmpty
        if isNew { saved.id = Self.adminNewId("course_") }
        // Edit save par server ka fresh views_count rakho, warna
        // purane snapshot ka upsert shared counter peeche kar dega.
        if !isNew,
           let freshViews = await freshCourseViewsCount(id: saved.id) {
            saved.viewsCount = freshViews
        }
        saved.episodes = saved.episodes.map { episode in
            var ep = episode
            if ep.id.isEmpty { ep.id = Self.adminNewId("ep_") }
            return ep
        }
        _ = try await adminClient.upsert("courses", saved)

        // Android: naya course hamesha notify, edit sirf toggle ON ho to.
        if isNew || notifyUsers {
            let message = isNew
                ? "Master a new skill! \"\(saved.title)\" has just been added. Enroll now to start learning!"
                : "Update in \"\(saved.title)\": Course content has been updated. Check out what's new!"
            try? await adminSendNotification(AppNotification(
                targetType: "ALL",
                message: message,
                link: "course_\(saved.id)",
                icon: "fa-book"
            ))
        }
        await refresh()
    }

    func adminDeleteCourse(_ courseId: String) async throws {
        try await adminClient.delete("courses", query: "id=eq.\(Self.adminQueryValue(courseId))")
        await refresh()
    }

    // MARK: - Store Apps (Android addOrUpdateApp/deleteApp)

    func adminSaveStoreApp(_ app: StoreApp, notifyUsers: Bool) async throws {
        var saved = app
        let isNew = saved.id.isEmpty
        if isNew { saved.id = Self.adminNewId("app_") }
        if saved.timestamp == 0 { saved.timestamp = Self.adminNowMillis }
        let existing = storeApps.first { $0.id == saved.id }
        let downloadUrlChanged = existing != nil
            && existing?.downloadUrl != saved.downloadUrl
            && !saved.downloadUrl.isEmpty
        _ = try await adminClient.upsert("store_apps", saved)

        // Android: naya app / download URL change / notify toggle par broadcast.
        if isNew || downloadUrlChanged || notifyUsers {
            let message: String
            if isNew && saved.isSoftware {
                message = "\"\(saved.title)\" software is now live. Explore features and download!"
            } else if isNew {
                message = "\"\(saved.title)\" app is now live. Download & enjoy!"
            } else {
                message = "Update available for \"\(saved.title)\" (v\(saved.version)). Download the latest version now!"
            }
            try? await adminSendNotification(AppNotification(
                targetType: "ALL",
                message: message,
                link: saved.isSoftware ? "software_\(saved.id)" : "app_\(saved.id)",
                icon: "fa-mobile"
            ))
        }
        await refresh()
    }

    func adminDeleteStoreApp(_ appId: String) async throws {
        try await adminClient.delete("store_apps", query: "id=eq.\(Self.adminQueryValue(appId))")
        await refresh()
    }

    // MARK: - Categories / Promotions (Banners) / Highlights

    func adminSaveCategory(_ category: Category) async throws {
        var saved = category
        if saved.id.isEmpty { saved.id = Self.adminNewId("cat_") }
        _ = try await adminClient.upsert("categories", saved)
        await refresh()
    }

    func adminDeleteCategory(_ categoryId: String) async throws {
        try await adminClient.delete("categories", query: "id=eq.\(Self.adminQueryValue(categoryId))")
        await refresh()
    }

    func adminSavePromotion(_ promotion: Promotion) async throws {
        var saved = promotion
        if saved.id.isEmpty { saved.id = Self.adminNewId("promo_") }
        _ = try await adminClient.upsert("promotions", saved)
        await refresh()
    }

    func adminDeletePromotion(_ promoId: String) async throws {
        try await adminClient.delete("promotions", query: "id=eq.\(Self.adminQueryValue(promoId))")
        await refresh()
    }

    func adminSaveHighlight(_ highlight: HighlightItem) async throws {
        var saved = highlight
        let isNew = saved.id.isEmpty
        if isNew { saved.id = Self.adminNewId("hl_") }
        // Edit save par fresh views/likes rakho (shared counters).
        if !isNew, let fresh = await freshHighlightCounts(id: saved.id) {
            saved.viewsCount = fresh.views
            saved.likesCount = fresh.likes
        }
        if saved.timestamp == 0 { saved.timestamp = Self.adminNowMillis }
        _ = try await adminClient.upsert("highlights", saved)
        await refresh()
    }

    func adminDeleteHighlight(_ highlightId: String) async throws {
        try await adminClient.delete("highlights", query: "id=eq.\(Self.adminQueryValue(highlightId))")
        await refresh()
    }

    // MARK: - Prompt Posts (Android savePromptPosts/deletePromptPost)

    func adminSavePromptPost(_ post: PromptPost) async throws {
        var saved = post
        if saved.id.isEmpty {
            saved.id = Self.adminNewId("post_")
            saved.createdAt = Self.adminNowMillis
        }
        saved.updatedAt = Self.adminNowMillis
        saved.blocks = saved.blocks.map { block in
            var b = block
            if b.id.isEmpty { b.id = Self.adminNewId("block_") }
            return b
        }
        _ = try await adminClient.upsert("prompt_posts", saved)
        await refresh()
    }

    func adminDeletePromptPost(_ postId: String) async throws {
        try await adminClient.delete("prompt_posts", query: "id=eq.\(Self.adminQueryValue(postId))")
        await refresh()
    }

    // MARK: - Notifications (Android sendNotification)
    // Note: Android FCM push bhi bhejta hai; iOS par APNs setup alag phase hai,
    // yahan sirf notifications table insert hota hai (in-app bell me dikhega).

    func adminSendNotification(_ notification: AppNotification) async throws {
        var saved = notification
        if saved.id.isEmpty { saved.id = Self.adminNewId("notif_") }
        if saved.timestamp == 0 { saved.timestamp = Self.adminNowMillis }
        _ = try await adminClient.upsert("notifications", saved)
        await fetchNotifications()
    }

    func adminDeleteNotification(_ notificationId: String) async throws {
        try await adminClient.delete("notifications", query: "id=eq.\(Self.adminQueryValue(notificationId))")
        await fetchNotifications()
    }

    // MARK: - Payments (Android processPayment)
    // Approve = status APPROVED + user_courses grant + user ko SINGLE notification.
    // Reject = sirf status REJECTED.

    private struct PaymentStatusPatch: Encodable {
        var status: String
    }

    func adminProcessPayment(_ payment: PaymentRecord, approve: Bool) async throws {
        let status = approve ? "APPROVED" : "REJECTED"
        _ = try await adminClient.update(
            "payments",
            query: "id=eq.\(Self.adminQueryValue(payment.id))",
            PaymentStatusPatch(status: status)
        )

        if approve, !payment.userId.isEmpty, !payment.courseId.isEmpty {
            // Course ho ya app/software — Android dono ke liye user_courses grant karta hai.
            _ = try await adminClient.upsert(
                "user_courses",
                UserCourse(userId: payment.userId, courseId: payment.courseId)
            )

            let rawTitle = payment.courseTitle.isEmpty
                ? (courses.first { $0.id == payment.courseId }?.title
                    ?? storeApps.first { $0.id == payment.courseId }?.title
                    ?? "Course")
                : payment.courseTitle
            let matchedApp = storeApps.first { $0.id == payment.courseId }
            let isSoftware = rawTitle.hasPrefix("[SOFTWARE]") || matchedApp?.isSoftware == true
            let isApp = rawTitle.hasPrefix("[APP]") || matchedApp != nil
            let cleanName = rawTitle
                .replacingOccurrences(of: "[APP]", with: "")
                .replacingOccurrences(of: "[SOFTWARE]", with: "")
                .trimmingCharacters(in: .whitespaces)

            let message: String
            let link: String
            if isSoftware {
                message = "Congrats 🎉 Your Software \"\(cleanName)\" license is active. Download & install now!"
                link = "software_\(payment.courseId)"
            } else if isApp {
                message = "Congrats 🎉 Your App \"\(cleanName)\" is now unlocked. Download & enjoy!"
                link = "app_\(payment.courseId)"
            } else {
                message = "Congrats 🎉 Your Course \"\(cleanName)\" is now unlocked. All lessons are ready for you. Start learning now!"
                link = "course_\(payment.courseId)"
            }
            try? await adminSendNotification(AppNotification(
                targetType: "SINGLE",
                targetEmail: payment.userEmail,
                targetUserId: payment.userId,
                message: message,
                link: link,
                icon: "fa-unlock"
            ))
        }
        await fetchPayments()
    }

    // MARK: - Users (users + user_courses)
    // Android me alag Users section nahi hai; task ke hisaab se yahan read/grant/revoke hai.

    func adminFetchUsers() async throws -> [AppUser] {
        let rows: [AppUser] = try await adminClient.select("users", query: "select=*")
        return rows
            .filter { !$0.uid.isEmpty || !$0.email.isEmpty }
            .sorted { $0.email.lowercased() < $1.email.lowercased() }
    }

    func adminFetchUserCourses(userId: String) async throws -> [UserCourse] {
        try await adminClient.select(
            "user_courses",
            query: "user_id=eq.\(Self.adminQueryValue(userId))&select=user_id,course_id"
        )
    }

    func adminGrantCourse(userId: String, courseId: String) async throws {
        _ = try await adminClient.upsert(
            "user_courses",
            UserCourse(userId: userId, courseId: courseId)
        )
    }

    func adminRevokeCourse(userId: String, courseId: String) async throws {
        try await adminClient.delete(
            "user_courses",
            query: "user_id=eq.\(Self.adminQueryValue(userId))&course_id=eq.\(Self.adminQueryValue(courseId))"
        )
    }

    // MARK: - Settings (app_settings / admin_settings / live_session — id = "global")

    func adminSaveAppSettings(_ settings: AppSettings) async throws {
        _ = try await adminClient.upsert(
            "app_settings",
            AppSettingsRow(id: "global", data: settings)
        )
        await refresh()
    }

    private struct AdminSettingsRow: Encodable {
        var id: String = "global"
        var upi: String
        var qr: String
    }

    func adminSaveAdminSettings(upi: String, qr: String) async throws {
        _ = try await adminClient.upsert(
            "admin_settings",
            AdminSettingsRow(upi: upi, qr: qr)
        )
        await refresh()
    }

    private struct LiveSessionRow: Encodable {
        var id: String = "global"
        var description: String
        var link: String
        var price: Double
        var status: String
    }

    func adminSaveLiveSession(_ live: LiveSession) async throws {
        _ = try await adminClient.upsert(
            "live_session",
            LiveSessionRow(description: live.description, link: live.link,
                           price: live.price, status: live.status)
        )
        // Android: LIVE karne par sab users ko broadcast notification jata hai.
        if live.isLive {
            try? await adminSendNotification(AppNotification(
                targetType: "ALL",
                message: "🔴 Live Session is NOW LIVE: '\(live.description)'! Join the interactive stream now.",
                link: live.link,
                icon: "fa-video"
            ))
        }
        await refresh()
    }

    // MARK: - Admin Roles (admin_emails)

    func adminAddAdminEmail(_ email: String) async throws {
        let clean = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        _ = try await adminClient.upsert(
            "admin_emails",
            AdminRoleRecord(email: clean, addedAt: Self.adminNowMillis, isPrimary: false)
        )
        await refresh()
    }

    func adminRemoveAdminEmail(_ email: String) async throws {
        let clean = email.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        try await adminClient.delete(
            "admin_emails",
            query: "email=eq.\(Self.adminQueryValue(clean))"
        )
        await refresh()
    }

    // MARK: - Messenger (Android sendAdminChatMessage)

    func adminSendChatReply(recipientUid: String, message: String, adminEmail: String) async throws {
        let chat = SupportChatMessage(
            id: Self.adminNewId("msg_"),
            senderUid: "admin",
            senderName: "Aarif (Admin)",
            senderEmail: adminEmail,
            recipientUid: recipientUid,
            message: message,
            isFromAdmin: true,
            isUserPremium: false,
            timestamp: Self.adminNowMillis
        )
        _ = try await adminClient.upsert("support_chats", chat)
        // Android reply ke saath user ko SINGLE notification bhi bhejta hai.
        try? await adminSendNotification(AppNotification(
            targetType: "SINGLE",
            targetUserId: recipientUid,
            message: "🛡️ Admin Reply: \(message)",
            link: "student_support",
            icon: "fa-comment"
        ))
        await fetchSupportChats()
    }
}
