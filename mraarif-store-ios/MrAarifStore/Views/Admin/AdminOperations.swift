import SwiftUI

// Android PaymentsSection, PushNotifySection, AdminMessengerSection
// + Users (Android me alag section nahi hai — task ke hisaab se users/user_courses).

// MARK: - Payments (Payment Verifications)

struct AdminPaymentsView: View {
    @EnvironmentObject private var repository: StoreRepository

    private enum Filter: String, CaseIterable {
        case all = "All"
        case pending = "PENDING"
        case approved = "APPROVED"
        case rejected = "REJECTED"
    }

    @State private var filter: Filter = .pending
    @State private var search = ""
    @State private var processingId: String? = nil
    @State private var screenshotPayment: PaymentRecord? = nil
    @State private var errorMessage: String? = nil
    @State private var successMessage: String? = nil

    private var filtered: [PaymentRecord] {
        repository.payments.filter { payment in
            let matchesFilter = filter == .all || payment.status.uppercased() == filter.rawValue
            let matchesSearch = search.isEmpty
                || payment.userEmail.localizedCaseInsensitiveContains(search)
                || payment.courseTitle.localizedCaseInsensitiveContains(search)
                || payment.utrNumber.localizedCaseInsensitiveContains(search)
            return matchesFilter && matchesSearch
        }
    }

    private var pendingCount: Int {
        repository.payments.filter { $0.status.uppercased() == "PENDING" }.count
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }
                if let successMessage { AdminSuccessBanner(message: successMessage) }

                Picker("Status", selection: $filter) {
                    ForEach(Filter.allCases, id: \.self) { item in
                        Text(item == .pending ? "PENDING (\(pendingCount))" : item.rawValue).tag(item)
                    }
                }
                .pickerStyle(.segmented)

                TextField("Search email, item or UTR...", text: $search)
                    .textFieldStyle(.roundedBorder)

                if filtered.isEmpty {
                    AdminEmptyState(message: "No payment submissions yet.", systemImage: "creditcard")
                }

                ForEach(filtered) { payment in
                    AdminCard {
                        HStack(alignment: .top) {
                            VStack(alignment: .leading, spacing: 3) {
                                Text(payment.courseTitle)
                                    .font(.subheadline.bold())
                                    .foregroundColor(AppTheme.textPrimary)
                                Text(payment.userEmail)
                                    .font(.caption)
                                    .foregroundColor(AppTheme.textSecondary)
                                Text(AdminFormat.dateTime(payment.timestamp))
                                    .font(.caption2)
                                    .foregroundColor(AppTheme.textMuted)
                            }
                            Spacer()
                            VStack(alignment: .trailing, spacing: 3) {
                                Text(AdminFormat.rupees(payment.amount))
                                    .font(.headline)
                                    .foregroundColor(AppTheme.textPrimary)
                                AdminStatusChip.payment(payment.status)
                            }
                        }

                        HStack(spacing: 8) {
                            Text("UTR: \(payment.utrNumber.isEmpty ? "—" : payment.utrNumber)")
                                .font(.caption.bold())
                                .foregroundColor(AppTheme.textPrimary)
                                .textSelection(.enabled)
                            Button("Copy") {
                                AdminFormat.copyToClipboard(payment.utrNumber)
                            }
                            .font(.caption.bold())
                            Spacer()
                            if isImageURL(payment.screenshot) {
                                Button("Screenshot") {
                                    screenshotPayment = payment
                                }
                                .font(.caption.bold())
                            }
                        }

                        if !payment.userUpiId.isEmpty {
                            Text("User UPI: \(payment.userUpiId)")
                                .font(.caption)
                                .foregroundColor(AppTheme.textSecondary)
                                .textSelection(.enabled)
                        }

                        if payment.status.uppercased() == "PENDING" {
                            HStack(spacing: 10) {
                                Button {
                                    process(payment, approve: true)
                                } label: {
                                    if processingId == payment.id {
                                        ProgressView()
                                    } else {
                                        Text("Approve Access").font(.subheadline.bold())
                                    }
                                }
                                .buttonStyle(.borderedProminent)
                                .tint(AppTheme.accentSuccess)
                                .disabled(processingId != nil)

                                Button(role: .destructive) {
                                    process(payment, approve: false)
                                } label: {
                                    Text("Reject").font(.subheadline.bold())
                                }
                                .buttonStyle(.bordered)
                                .disabled(processingId != nil)
                                Spacer()
                            }
                        }
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .task { await repository.fetchPayments() }
        .refreshable { await repository.fetchPayments() }
        .sheet(item: $screenshotPayment) { payment in
            NavigationStack {
                ScrollView {
                    VStack(spacing: 12) {
                        AdminThumb(urlString: payment.screenshot, width: 340, height: 480, systemImage: "photo")
                        Text("UTR: \(payment.utrNumber)")
                            .font(.caption)
                            .textSelection(.enabled)
                    }
                    .padding(16)
                }
                .navigationTitle("Payment Proof Screenshot")
                .navigationBarTitleDisplayMode(.inline)
                .toolbar {
                    ToolbarItem(placement: .confirmationAction) {
                        Button("Close") { screenshotPayment = nil }
                    }
                }
            }
        }
    }

    private func isImageURL(_ text: String) -> Bool {
        text.hasPrefix("http://") || text.hasPrefix("https://")
    }

    private func process(_ payment: PaymentRecord, approve: Bool) {
        processingId = payment.id
        errorMessage = nil
        successMessage = nil
        Task {
            do {
                try await repository.adminProcessPayment(payment, approve: approve)
                successMessage = approve
                    ? "Approved — \(payment.userEmail) ko access mil gaya."
                    : "Rejected — \(payment.userEmail) ka payment reject ho gaya."
            } catch {
                errorMessage = error.localizedDescription
            }
            processingId = nil
        }
    }
}

// MARK: - Push Notify (Broadcast Alerts)

struct AdminPushNotifyView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var targetType = "ALL"
    @State private var targetEmail = ""
    @State private var message = ""
    @State private var link = ""
    @State private var icon = "fa-bell"
    @State private var isSending = false
    @State private var deleteNotification: AppNotification? = nil
    @State private var errorMessage: String? = nil
    @State private var successMessage: String? = nil

    private let icons = ["fa-bell", "fa-book", "fa-mobile", "fa-video", "fa-unlock", "fa-comment", "fa-credit-card"]

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }
                if let successMessage { AdminSuccessBanner(message: successMessage) }

                AdminCard(title: "Send Notification") {
                    Picker("Target", selection: $targetType) {
                        Text("All Users").tag("ALL")
                        Text("Single User").tag("SINGLE")
                    }
                    .pickerStyle(.segmented)

                    if targetType == "SINGLE" {
                        AdminTextField(label: "Target User Email", text: $targetEmail, keyboard: .emailAddress, autocapitalization: .never)
                    }

                    AdminTextEditor(label: "Notification Message", text: $message, minHeight: 70)
                    AdminTextField(label: "Action Link (Optional)", text: $link, autocapitalization: .never)

                    HStack {
                        Text("Icon")
                            .font(.caption.bold())
                            .foregroundColor(AppTheme.textSecondary)
                        Spacer()
                        Picker("Icon", selection: $icon) {
                            ForEach(icons, id: \.self) { item in
                                Text(item).tag(item)
                            }
                        }
                        .pickerStyle(.menu)
                    }

                    AdminSaveButton(
                        title: "Send Notification",
                        isSaving: isSending,
                        isDisabled: message.trimmingCharacters(in: .whitespaces).isEmpty
                            || (targetType == "SINGLE" && targetEmail.trimmingCharacters(in: .whitespaces).isEmpty)
                    ) {
                        send()
                    }

                    Text("Note: iOS par abhi in-app notification jayega (notifications table). FCM/APNs push alag phase me aayega.")
                        .font(.caption2)
                        .foregroundColor(AppTheme.textMuted)
                }

                AdminCard(title: "Recent Notifications") {
                    if repository.notifications.isEmpty {
                        Text("No notifications yet.")
                            .font(.subheadline)
                            .foregroundColor(AppTheme.textSecondary)
                    }
                    ForEach(repository.notifications) { notification in
                        HStack(alignment: .top, spacing: 10) {
                            Image(systemName: "bell.fill")
                                .foregroundColor(AppTheme.brandPrimary)
                            VStack(alignment: .leading, spacing: 2) {
                                Text(notification.message)
                                    .font(.subheadline)
                                    .foregroundColor(AppTheme.textPrimary)
                                Text("\(notification.targetType)\(notification.targetEmail.isEmpty ? "" : " • \(notification.targetEmail)") • \(AdminFormat.dateTime(notification.timestamp))")
                                    .font(.caption2)
                                    .foregroundColor(AppTheme.textMuted)
                                if !notification.link.isEmpty {
                                    Text(notification.link)
                                        .font(.caption2)
                                        .foregroundColor(AppTheme.textSecondary)
                                        .lineLimit(1)
                                }
                            }
                            Spacer()
                            Button(role: .destructive) {
                                deleteNotification = notification
                            } label: {
                                Image(systemName: "trash")
                            }
                            .buttonStyle(.bordered)
                        }
                        Divider()
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .refreshable { await repository.fetchNotifications() }
        .confirmationDialog(
            "Delete Notification",
            isPresented: Binding(get: { deleteNotification != nil }, set: { if !$0 { deleteNotification = nil } }),
            presenting: deleteNotification
        ) { notification in
            Button("Delete", role: .destructive) {
                Task {
                    do {
                        try await repository.adminDeleteNotification(notification.id)
                    } catch {
                        errorMessage = error.localizedDescription
                    }
                    deleteNotification = nil
                }
            }
            Button("Cancel", role: .cancel) { deleteNotification = nil }
        } message: { notification in
            Text(notification.message)
        }
    }

    private func send() {
        isSending = true
        errorMessage = nil
        successMessage = nil
        let notification = AppNotification(
            targetType: targetType,
            targetEmail: targetType == "SINGLE"
                ? targetEmail.trimmingCharacters(in: .whitespaces).lowercased()
                : "",
            message: message.trimmingCharacters(in: .whitespacesAndNewlines),
            link: link.trimmingCharacters(in: .whitespaces),
            icon: icon
        )
        Task {
            do {
                try await repository.adminSendNotification(notification)
                successMessage = "Notification bhej diya gaya."
                message = ""
                link = ""
            } catch {
                errorMessage = error.localizedDescription
            }
            isSending = false
        }
    }
}

// MARK: - Messenger (Messenger Support)

struct AdminMessengerView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var search = ""

    private struct Conversation: Identifiable {
        var id: String { userUid }
        let userUid: String
        let name: String
        let email: String
        let isPremium: Bool
        let lastMessage: SupportChatMessage
        let messages: [SupportChatMessage]
    }

    private var conversations: [Conversation] {
        var grouped: [String: [SupportChatMessage]] = [:]
        for chat in repository.supportChats {
            let userUid = chat.isFromAdmin ? chat.recipientUid : chat.senderUid
            guard !userUid.isEmpty, userUid != "admin" else { continue }
            grouped[userUid, default: []].append(chat)
        }
        return grouped.compactMap { userUid, messages in
            let sorted = messages.sorted { $0.timestamp < $1.timestamp }
            guard let last = sorted.last else { return nil }
            let userMessage = sorted.last { !$0.isFromAdmin }
            return Conversation(
                userUid: userUid,
                name: userMessage?.senderName ?? "Student",
                email: userMessage?.senderEmail ?? "",
                isPremium: sorted.contains { $0.isUserPremium },
                lastMessage: last,
                messages: sorted
            )
        }
        .filter {
            search.isEmpty
                || $0.name.localizedCaseInsensitiveContains(search)
                || $0.email.localizedCaseInsensitiveContains(search)
        }
        .sorted { $0.lastMessage.timestamp > $1.lastMessage.timestamp }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                TextField("Search by user name or email...", text: $search)
                    .textFieldStyle(.roundedBorder)

                if conversations.isEmpty {
                    AdminEmptyState(message: "No user conversations yet.", systemImage: "envelope")
                }

                ForEach(conversations) { conversation in
                    NavigationLink(value: AdminChatRoute(
                        userUid: conversation.userUid,
                        name: conversation.name,
                        email: conversation.email,
                        isPremium: conversation.isPremium
                    )) {
                        AdminCard {
                            HStack(spacing: 12) {
                                ZStack {
                                    Circle()
                                        .fill(AppTheme.brandGradient)
                                        .frame(width: 44, height: 44)
                                    Text(String(conversation.name.prefix(1)).uppercased())
                                        .font(.headline)
                                        .foregroundColor(.white)
                                }
                                VStack(alignment: .leading, spacing: 2) {
                                    HStack(spacing: 6) {
                                        Text(conversation.name)
                                            .font(.subheadline.bold())
                                            .foregroundColor(AppTheme.textPrimary)
                                        if conversation.isPremium {
                                            AdminStatusChip(text: "Premium", color: AppTheme.accentGold)
                                        }
                                    }
                                    if !conversation.email.isEmpty {
                                        Text(conversation.email)
                                            .font(.caption2)
                                            .foregroundColor(AppTheme.textMuted)
                                    }
                                    Text(conversation.lastMessage.message)
                                        .font(.caption)
                                        .foregroundColor(AppTheme.textSecondary)
                                        .lineLimit(1)
                                }
                                Spacer()
                                VStack(alignment: .trailing, spacing: 2) {
                                    Text(AdminFormat.dateTime(conversation.lastMessage.timestamp))
                                        .font(.caption2)
                                        .foregroundColor(AppTheme.textMuted)
                                    Image(systemName: "chevron.right")
                                        .font(.caption)
                                        .foregroundColor(AppTheme.textMuted)
                                }
                            }
                        }
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .navigationDestination(for: AdminChatRoute.self) { route in
            AdminChatThreadView(
                userUid: route.userUid,
                name: route.name,
                email: route.email,
                isPremium: route.isPremium
            )
        }
        .task { await repository.fetchSupportChats() }
        .refreshable { await repository.fetchSupportChats() }
    }
}

struct AdminChatRoute: Hashable {
    let userUid: String
    let name: String
    let email: String
    let isPremium: Bool
}

struct AdminChatThreadView: View {
    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager

    let userUid: String
    let name: String
    let email: String
    let isPremium: Bool

    @State private var reply = ""
    @State private var isSending = false
    @State private var errorMessage: String? = nil

    private var messages: [SupportChatMessage] {
        repository.supportChats
            .filter { chat in
                chat.isFromAdmin ? chat.recipientUid == userUid : chat.senderUid == userUid
            }
            .sorted { $0.timestamp < $1.timestamp }
    }

    var body: some View {
        VStack(spacing: 0) {
            ScrollViewReader { proxy in
                ScrollView {
                    VStack(alignment: .leading, spacing: 10) {
                        HStack(spacing: 6) {
                            Text(name)
                                .font(.headline)
                                .foregroundColor(AppTheme.textPrimary)
                            if isPremium {
                                AdminStatusChip(text: "⭐ Premium", color: AppTheme.accentGold)
                            }
                        }
                        if !email.isEmpty {
                            Text(email)
                                .font(.caption)
                                .foregroundColor(AppTheme.textSecondary)
                        }
                        if let errorMessage { AdminErrorBanner(message: errorMessage) }

                        ForEach(messages) { message in
                            HStack {
                                if message.isFromAdmin { Spacer(minLength: 48) }
                                VStack(alignment: message.isFromAdmin ? .trailing : .leading, spacing: 2) {
                                    Text(message.message)
                                        .font(.subheadline)
                                        .foregroundColor(message.isFromAdmin ? .white : AppTheme.textPrimary)
                                        .padding(.horizontal, 12)
                                        .padding(.vertical, 8)
                                        .background(
                                            message.isFromAdmin
                                                ? AnyShapeStyle(AppTheme.brandGradient)
                                                : AnyShapeStyle(AppTheme.surfaceVariant)
                                        )
                                        .clipShape(RoundedRectangle(cornerRadius: 16))
                                    Text(AdminFormat.dateTime(message.timestamp))
                                        .font(.caption2)
                                        .foregroundColor(AppTheme.textMuted)
                                }
                                if !message.isFromAdmin { Spacer(minLength: 48) }
                            }
                            .id(message.id)
                        }
                    }
                    .padding(16)
                }
                .onChange(of: messages.count) { _ in
                    if let last = messages.last {
                        withAnimation { proxy.scrollTo(last.id, anchor: .bottom) }
                    }
                }
            }

            Divider()
            HStack(spacing: 10) {
                TextField("Reply as Admin...", text: $reply, axis: .vertical)
                    .textFieldStyle(.roundedBorder)
                    .lineLimit(1...4)
                Button {
                    sendReply()
                } label: {
                    if isSending {
                        ProgressView()
                    } else {
                        Image(systemName: "paperplane.fill")
                            .font(.title3)
                    }
                }
                .disabled(isSending || reply.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
            }
            .padding(12)
            .background(AppTheme.surface)
        }
        .background(AppTheme.background)
        .navigationTitle("Messenger Support")
        .navigationBarTitleDisplayMode(.inline)
        .task { await repository.fetchSupportChats() }
        .refreshable { await repository.fetchSupportChats() }
    }

    private func sendReply() {
        let text = reply.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return }
        isSending = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminSendChatReply(
                    recipientUid: userUid,
                    message: text,
                    adminEmail: auth.currentUser?.email ?? ""
                )
                reply = ""
            } catch {
                errorMessage = error.localizedDescription
            }
            isSending = false
        }
    }
}

// MARK: - Users (users + user_courses grant/revoke)

struct AdminUsersView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var users: [AppUser] = []
    @State private var search = ""
    @State private var isLoading = false
    @State private var errorMessage: String? = nil

    private var filtered: [AppUser] {
        users.filter {
            search.isEmpty
                || $0.name.localizedCaseInsensitiveContains(search)
                || $0.email.localizedCaseInsensitiveContains(search)
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                TextField("Search by user name or email...", text: $search)
                    .textFieldStyle(.roundedBorder)

                if isLoading && users.isEmpty {
                    ProgressView()
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 32)
                } else if filtered.isEmpty {
                    AdminEmptyState(message: "No users found.", systemImage: "person.2")
                }

                ForEach(filtered) { user in
                    NavigationLink(value: user) {
                        AdminCard {
                            HStack(spacing: 12) {
                                ZStack {
                                    Circle()
                                        .fill(AppTheme.brandGradient)
                                        .frame(width: 44, height: 44)
                                    Text(String((user.name.isEmpty ? user.email : user.name).prefix(1)).uppercased())
                                        .font(.headline)
                                        .foregroundColor(.white)
                                }
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(user.name.isEmpty ? "Student" : user.name)
                                        .font(.subheadline.bold())
                                        .foregroundColor(AppTheme.textPrimary)
                                    Text(user.email)
                                        .font(.caption)
                                        .foregroundColor(AppTheme.textSecondary)
                                    Text("\(user.role) • Quiz points: \(user.quizPoints)")
                                        .font(.caption2)
                                        .foregroundColor(AppTheme.textMuted)
                                }
                                Spacer()
                                if user.isAdmin {
                                    AdminStatusChip(text: "ADMIN", color: AppTheme.brandPurple)
                                }
                                Image(systemName: "chevron.right")
                                    .font(.caption)
                                    .foregroundColor(AppTheme.textMuted)
                            }
                        }
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .navigationDestination(for: AppUser.self) { user in
            AdminUserDetailView(user: user)
        }
        .task { await loadUsers() }
        .refreshable { await loadUsers() }
    }

    private func loadUsers() async {
        isLoading = true
        do {
            users = try await repository.adminFetchUsers()
            errorMessage = nil
        } catch {
            errorMessage = error.localizedDescription
        }
        isLoading = false
    }
}

struct AdminUserDetailView: View {
    @EnvironmentObject private var repository: StoreRepository

    let user: AppUser

    @State private var ownedCourseIds: [String] = []
    @State private var isLoading = false
    @State private var errorMessage: String? = nil
    @State private var successMessage: String? = nil

    private var ownedCourses: [Course] {
        ownedCourseIds.compactMap { id in repository.courses.first { $0.id == id } }
    }

    private var ownedApps: [StoreApp] {
        ownedCourseIds.compactMap { id in repository.storeApps.first { $0.id == id } }
    }

    private var unknownOwnedIds: [String] {
        ownedCourseIds.filter { id in
            !repository.courses.contains { $0.id == id }
                && !repository.storeApps.contains { $0.id == id }
        }
    }

    private var grantableCourses: [Course] {
        repository.courses.filter { !ownedCourseIds.contains($0.id) }
    }

    private var grantableApps: [StoreApp] {
        repository.storeApps.filter { !ownedCourseIds.contains($0.id) }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }
                if let successMessage { AdminSuccessBanner(message: successMessage) }

                AdminCard(title: user.name.isEmpty ? "Student" : user.name) {
                    Text(user.email)
                        .font(.subheadline)
                        .foregroundColor(AppTheme.textSecondary)
                        .textSelection(.enabled)
                    Text("Role: \(user.role) • Quiz points: \(user.quizPoints)")
                        .font(.caption)
                        .foregroundColor(AppTheme.textMuted)
                    Text("User ID: \(user.uid)")
                        .font(.caption2)
                        .foregroundColor(AppTheme.textMuted)
                        .textSelection(.enabled)
                }

                AdminCard(title: "Owned Courses & Apps (\(ownedCourseIds.count))") {
                    if isLoading {
                        ProgressView()
                    } else if ownedCourseIds.isEmpty {
                        Text("Is user ke paas koi course/app unlock nahi hai.")
                            .font(.subheadline)
                            .foregroundColor(AppTheme.textSecondary)
                    }
                    ForEach(ownedCourses) { course in
                        ownedRow(title: course.title, subtitle: "Course", itemId: course.id)
                    }
                    ForEach(ownedApps) { app in
                        ownedRow(title: app.title, subtitle: app.isSoftware ? "Software" : "App", itemId: app.id)
                    }
                    ForEach(unknownOwnedIds, id: \.self) { itemId in
                        ownedRow(title: itemId, subtitle: "Unknown item", itemId: itemId)
                    }
                }

                AdminCard(title: "Grant Access") {
                    Menu {
                        if grantableCourses.isEmpty && grantableApps.isEmpty {
                            Text("Sab kuch already granted hai")
                        }
                        ForEach(grantableCourses) { course in
                            Button("🎓 \(course.title)") { grant(course.id, title: course.title) }
                        }
                        ForEach(grantableApps) { app in
                            Button("\(app.isSoftware ? "💻" : "📱") \(app.title)") { grant(app.id, title: app.title) }
                        }
                    } label: {
                        Label("Grant Course / App", systemImage: "plus.circle.fill")
                            .font(.subheadline.bold())
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(AppTheme.brandPrimary)
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .navigationTitle("User Detail")
        .navigationBarTitleDisplayMode(.inline)
        .task { await loadOwned() }
        .refreshable { await loadOwned() }
    }

    private func ownedRow(title: String, subtitle: String, itemId: String) -> some View {
        HStack {
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.subheadline.bold())
                    .foregroundColor(AppTheme.textPrimary)
                Text(subtitle)
                    .font(.caption)
                    .foregroundColor(AppTheme.textSecondary)
            }
            Spacer()
            Button(role: .destructive) {
                revoke(itemId, title: title)
            } label: {
                Text("Revoke").font(.caption.bold())
            }
            .buttonStyle(.bordered)
        }
    }

    private func loadOwned() async {
        isLoading = true
        do {
            ownedCourseIds = try await repository.adminFetchUserCourses(userId: user.uid)
                .map(\.courseId)
                .filter { !$0.isEmpty }
            errorMessage = nil
        } catch {
            errorMessage = error.localizedDescription
        }
        isLoading = false
    }

    private func grant(_ itemId: String, title: String) {
        Task {
            do {
                try await repository.adminGrantCourse(userId: user.uid, courseId: itemId)
                successMessage = "\"\(title)\" grant ho gaya."
                await loadOwned()
            } catch {
                errorMessage = error.localizedDescription
            }
        }
    }

    private func revoke(_ itemId: String, title: String) {
        Task {
            do {
                try await repository.adminRevokeCourse(userId: user.uid, courseId: itemId)
                successMessage = "\"\(title)\" revoke ho gaya."
                await loadOwned()
            } catch {
                errorMessage = error.localizedDescription
            }
        }
    }
}
