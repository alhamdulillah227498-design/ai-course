import Foundation

// User/student side ke liye StoreRepository extensions.
// Existing StoreRepository.swift edit nahi kiya gaya (admin agent parallel
// kaam kar raha hai) — saare naye methods yahin hain, `student` prefix ke
// saath taaki admin side ke methods se naam takraye nahi.

extension StoreRepository {

    // MARK: - Payments (Android payment sheet -> payments table, PENDING)

    /// UTR submit: payments table me PENDING record (Android parity:
    /// app ke liye bhi course_id field hi use hota hai, title me [APP] prefix).
    func studentSubmitPayment(
        user: AppUser,
        itemId: String,
        itemTitle: String,
        amount: Double,
        utr: String,
        isApp: Bool
    ) async throws {
        let record = PaymentRecord(
            id: "pay_" + UUID().uuidString,
            userId: user.uid,
            userEmail: user.email,
            courseId: itemId,
            courseTitle: isApp ? "[APP] \(itemTitle)" : itemTitle,
            amount: amount,
            screenshot: utr,
            transactionId: utr,
            status: "PENDING",
            timestamp: Int64(Date().timeIntervalSince1970 * 1000),
            userUpiId: ""
        )
        try await upsert("payments", record)
        await fetchPayments()
    }

    /// Login user ke apne payments (payments list pehle fetchPayments() se aati hai).
    func studentMyPayments(user: AppUser) -> [PaymentRecord] {
        payments.filter {
            $0.userId == user.uid
                || $0.userEmail.lowercased() == user.email.lowercased()
        }
    }

    /// Kisi item ke liye user ka latest payment (status check ke liye).
    func studentPayment(itemId: String, user: AppUser) -> PaymentRecord? {
        studentMyPayments(user: user)
            .filter { $0.courseId == itemId }
            .sorted { $0.timestamp > $1.timestamp }
            .first
    }

    func studentHasPendingPayment(itemId: String, user: AppUser) -> Bool {
        studentPayment(itemId: itemId, user: user)?.status.uppercased() == "PENDING"
    }

    func studentHasApprovedPayment(itemId: String, user: AppUser) -> Bool {
        studentMyPayments(user: user).contains {
            $0.courseId == itemId && $0.status.uppercased() == "APPROVED"
        }
    }

    // MARK: - Ownership

    /// Course owned hai ya nahi: user_courses + approved payment dono se
    /// (Android owned courses isi tarah recalculate hota hai).
    func studentOwnsCourse(_ course: Course, user: AppUser?) -> Bool {
        if course.isFree { return true }
        guard let user else { return false }
        if ownsCourse(course.id) { return true }
        return studentHasApprovedPayment(itemId: course.id, user: user)
    }

    /// App owned: approved payment ya coupon-100 local unlock
    /// (owned apps ke liye alag table nahi hai — Android parity).
    func studentOwnsApp(_ app: StoreApp, user: AppUser?) -> Bool {
        if app.isFree || app.price <= 0 { return true }
        guard let user else { return false }
        if StudentLocalStore.coupon100UnlockedAppIds(userId: user.uid).contains(app.id) {
            return true
        }
        return studentHasApprovedPayment(itemId: app.id, user: user)
    }

    /// Coupon 100% course unlock: user_courses me row + owned refresh.
    func studentUnlockCourseWithCoupon100(user: AppUser, course: Course) async throws {
        let row = UserCourse(userId: user.uid, courseId: course.id)
        try await upsert("user_courses", row)
        await refreshUserData(userId: user.uid)
    }

    // MARK: - Support chat (support_chats table, recipient "admin")

    func studentSendSupportMessage(user: AppUser, message: String, isPremium: Bool) async throws {
        let record = SupportChatMessage(
            id: "chat_" + UUID().uuidString,
            senderUid: user.uid,
            senderName: user.name,
            senderEmail: user.email,
            recipientUid: "admin",
            message: message,
            isFromAdmin: false,
            isUserPremium: isPremium,
            timestamp: Int64(Date().timeIntervalSince1970 * 1000)
        )
        try await upsert("support_chats", record)
        await fetchSupportChats()
    }

    /// Sirf is user aur admin ke beech ke messages, time order me.
    func studentSupportThread(user: AppUser) -> [SupportChatMessage] {
        supportChats.filter { msg in
            let mine = msg.senderUid == user.uid
                || msg.senderEmail.lowercased() == user.email.lowercased()
            if !msg.isFromAdmin {
                return mine && msg.recipientUid == "admin"
            }
            return msg.recipientUid == user.uid
                || msg.senderEmail.lowercased() == user.email.lowercased()
        }
        .sorted { $0.timestamp < $1.timestamp }
    }

    // MARK: - Profile / quiz sync (users table PATCH, best effort)

    func studentUpdateUserName(user: AppUser, newName: String) async {
        struct NamePatch: Encodable { var name: String }
        _ = try? await SupabaseClient.shared.update(
            "users", query: "id=eq.\(user.uid)", NamePatch(name: newName)
        )
    }

    func studentSyncQuizPoints(user: AppUser, points: Int) async {
        struct PointsPatch: Encodable {
            var quizPoints: Int
            enum CodingKeys: String, CodingKey { case quizPoints = "quiz_points" }
        }
        _ = try? await SupabaseClient.shared.update(
            "users", query: "id=eq.\(user.uid)", PointsPatch(quizPoints: points)
        )
    }

    // MARK: - View / like counters (best effort, Android jaisa increment)

    func studentIncrementCourseViews(_ course: Course) async {
        struct ViewsPatch: Encodable {
            var viewsCount: Int64
            enum CodingKeys: String, CodingKey { case viewsCount = "views_count" }
        }
        _ = try? await SupabaseClient.shared.update(
            "courses", query: "id=eq.\(course.id)",
            ViewsPatch(viewsCount: course.viewsCount + 1)
        )
    }

    func studentIncrementHighlightViews(_ item: HighlightItem) async {
        struct ViewsPatch: Encodable {
            var viewsCount: Int64
            enum CodingKeys: String, CodingKey { case viewsCount = "views_count" }
        }
        _ = try? await SupabaseClient.shared.update(
            "highlights", query: "id=eq.\(item.id)",
            ViewsPatch(viewsCount: item.viewsCount + 1)
        )
    }

    func studentIncrementHighlightLikes(_ item: HighlightItem, delta: Int64) async {
        struct LikesPatch: Encodable {
            var likesCount: Int64
            enum CodingKeys: String, CodingKey { case likesCount = "likes_count" }
        }
        _ = try? await SupabaseClient.shared.update(
            "highlights", query: "id=eq.\(item.id)",
            LikesPatch(likesCount: max(0, item.likesCount + delta))
        )
    }
}
