import SwiftUI

// Android PaymentsSection, PushNotifySection, AdminMessengerSection.
// Users section Android drawer me nahi hai — view code rakha hai lekin
// menu se reachable nahi hai (parity).

// MARK: - Payments (Payment Verifications)

struct AdminPaymentsView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var processingId: String? = nil
    @State private var screenshotPayment: PaymentRecord? = nil
    @State private var copiedUtrId: String? = nil
    @State private var errorMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                Text("Payment Verifications (\(repository.payments.count))")
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(AdminPalette.textMain)

                if repository.payments.isEmpty {
                    AdminEmptyState(message: "No payment submissions yet.")
                }

                ForEach(repository.payments) { payment in
                    AdminCard(radius: 18) {
                        HStack(alignment: .top) {
                            VStack(alignment: .leading, spacing: 2) {
                                Text(payment.courseTitle)
                                    .font(.system(size: 16, weight: .bold))
                                    .foregroundColor(AdminPalette.textMain)
                                Text(payment.userEmail)
                                    .font(.system(size: 12))
                                    .foregroundColor(AdminPalette.textSlate)
                            }
                            Spacer()
                            AdminStatusChip.payment(payment.status)
                        }

                        Text("Amount: \(AdminFormat.rupeesInt(payment.amount))")
                            .font(.system(size: 15, weight: .bold))
                            .foregroundColor(AppTheme.brandPrimary)

                        // UTR lavender sub-card
                        HStack(spacing: 10) {
                            VStack(alignment: .leading, spacing: 2) {
                                Text("UTR / UPI TRANSACTION ID")
                                    .font(.system(size: 10, weight: .bold))
                                    .tracking(0.5)
                                    .foregroundColor(AppTheme.brandDeepIndigo)
                                Text(payment.utrNumber.isEmpty ? "Not Provided" : payment.utrNumber)
                                    .font(.system(size: 15, weight: .bold))
                                    .foregroundColor(AppTheme.brandPrimary)
                                    .textSelection(.enabled)
                                    .lineLimit(1)
                                    .minimumScaleFactor(0.7)
                                if copiedUtrId == payment.id {
                                    Text("UTR Copied to clipboard")
                                        .font(.system(size: 11, weight: .bold))
                                        .foregroundColor(AdminPalette.greenText)
                                }
                            }
                            Spacer()
                            if !payment.utrNumber.isEmpty {
                                AdminIconButton(systemImage: "doc.on.doc", color: AppTheme.brandPrimary) {
                                    AdminFormat.copyToClipboard(payment.utrNumber)
                                    copiedUtrId = payment.id
                                }
                            }
                        }
                        .padding(.horizontal, 14)
                        .padding(.vertical, 10)
                        .background(AdminPalette.utrBg)
                        .clipShape(RoundedRectangle(cornerRadius: 12))

                        if isImageURL(payment.screenshot) {
                            Button { screenshotPayment = payment } label: {
                                AdminThumb(
                                    urlString: payment.screenshot,
                                    width: 300,
                                    height: 120,
                                    systemImage: "photo",
                                    cornerRadius: 10
                                )
                                .frame(maxWidth: .infinity)
                            }
                            .buttonStyle(.plain)
                        }

                        if payment.status.uppercased() == "PENDING" {
                            HStack(spacing: 10) {
                                Button { process(payment, approve: true) } label: {
                                    Group {
                                        if processingId == payment.id {
                                            ProgressView().tint(.white)
                                        } else {
                                            Text("Approve Access")
                                                .font(.system(size: 12, weight: .bold))
                                                .foregroundColor(.white)
                                        }
                                    }
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 42)
                                    .background(AppTheme.brandPrimary)
                                    .clipShape(RoundedRectangle(cornerRadius: 10))
                                }
                                .buttonStyle(.plain)
                                .disabled(processingId != nil)

                                Button { process(payment, approve: false) } label: {
                                    Text("Reject")
                                        .font(.system(size: 12, weight: .bold))
                                        .foregroundColor(AppTheme.accentCoral)
                                        .frame(maxWidth: .infinity)
                                        .frame(height: 42)
                                        .background(AppTheme.cardBackground)
                                        .clipShape(RoundedRectangle(cornerRadius: 10))
                                        .overlay(
                                            RoundedRectangle(cornerRadius: 10)
                                                .stroke(AppTheme.accentCoral, lineWidth: 1)
                                        )
                                }
                                .buttonStyle(.plain)
                                .disabled(processingId != nil)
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
                    AdminThumb(
                        urlString: payment.screenshot,
                        width: 340,
                        height: 350,
                        systemImage: "photo",
                        cornerRadius: 12
                    )
                    .frame(maxWidth: .infinity)
                    .padding(16)
                }
                .background(AppTheme.background)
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
        Task {
            do {
                try await repository.adminProcessPayment(payment, approve: approve)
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
    @State private var isSending = false
    @State private var errorMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                AdminCard(radius: 20, padding: 20) {
                    Text("Send Alert & Notifications")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)

                    HStack(spacing: 10) {
                        audienceBox("All Users", type: "ALL")
                        audienceBox("Single User", type: "SINGLE")
                    }

                    if targetType == "SINGLE" {
                        AdminTextField(label: "Target User Email", text: $targetEmail, keyboard: .emailAddress, autocapitalization: .never)
                    }

                    AdminTextEditor(label: "Notification Message", text: $message, minHeight: 70)
                    AdminTextField(label: "Action Link (Optional)", text: $link, autocapitalization: .never)

                    AdminSaveButton(title: "Send Notification", isSaving: isSending) {
                        send()
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .refreshable { await repository.fetchNotifications() }
    }

    private func audienceBox(_ title: String, type: String) -> some View {
        let selected = targetType == type
        return Button { targetType = type } label: {
            Text(title)
                .font(.system(size: 13, weight: .bold))
                .foregroundColor(selected ? .white : AdminPalette.textSlate)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 10)
                .background(selected ? AppTheme.brandPrimary : Color(hex: 0xF0F4F8))
                .clipShape(RoundedRectangle(cornerRadius: 10))
        }
        .buttonStyle(.plain)
    }

    private func send() {
        isSending = true
        errorMessage = nil
        let notification = AppNotification(
            targetType: targetType,
            targetEmail: targetType == "SINGLE"
                ? targetEmail.trimmingCharacters(in: .whitespaces).lowercased()
                : "",
            message: message.trimmingCharacters(in: .whitespacesAndNewlines),
            link: link.trimmingCharacters(in: .whitespaces),
            icon: "fa-bell"
        )
        Task {
            do {
                try await repository.adminSendNotification(notification)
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
    @State private var readThreadIds: Set<String> = []
    @State private var selectedRoute: AdminChatRoute? = nil

    private struct Conversation: Identifiable {
        var id: String { userUid }
        let userUid: String
        let name: String
        let email: String
        let isPremium: Bool
        let lastMessage: SupportChatMessage
        let unreadCount: Int
    }

    private var conversations: [Conversation] {
        let approved = repository.payments.filter { $0.status.uppercased() == "APPROVED" }
        let approvedIds = Set(approved.map(\.userId))
        let approvedEmails = Set(approved.map { $0.userEmail.lowercased() })

        var grouped: [String: [SupportChatMessage]] = [:]
        for chat in repository.supportChats {
            let userUid = chat.isFromAdmin ? chat.recipientUid : chat.senderUid
            guard !userUid.isEmpty, userUid != "admin" else { continue }
            grouped[userUid, default: []].append(chat)
        }
        return grouped.compactMap { userUid, messages in
            let sorted = messages.sorted { $0.timestamp < $1.timestamp }
            guard let last = sorted.last else { return nil }
            let userMessage = sorted.first { !$0.isFromAdmin } ?? last
            let name = userMessage.senderName.isEmpty
                ? "Student (\(userUid))"
                : userMessage.senderName
            let isPremium = last.isUserPremium
                || userMessage.isUserPremium
                || approvedIds.contains(userUid)
                || approvedEmails.contains(userMessage.senderEmail.lowercased())
            let rawUnread = sorted.filter { !$0.isFromAdmin }.count
            return Conversation(
                userUid: userUid,
                name: name,
                email: userMessage.senderEmail,
                isPremium: isPremium,
                lastMessage: last,
                unreadCount: readThreadIds.contains(userUid) ? 0 : rawUnread
            )
        }
        .filter {
            search.isEmpty
                || $0.name.localizedCaseInsensitiveContains(search)
                || $0.email.localizedCaseInsensitiveContains(search)
                || $0.lastMessage.message.localizedCaseInsensitiveContains(search)
        }
        .sorted { $0.lastMessage.timestamp > $1.lastMessage.timestamp }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                AdminCard {
                    HStack(spacing: 10) {
                        Image(systemName: "envelope.fill")
                            .font(.system(size: 22))
                            .foregroundColor(AppTheme.brandPrimary)
                        Text("Messenger Support")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(AdminPalette.textMain)
                        Spacer()
                        AdminBadge(
                            text: "\(conversations.count) Active Chats",
                            bg: AdminPalette.violetBg,
                            fg: AppTheme.brandPrimary,
                            radius: 12,
                            fontSize: 12
                        )
                    }
                    AdminSearchField(
                        placeholder: "Search by user name or email...",
                        text: $search
                    )
                }

                if conversations.isEmpty {
                    AdminEmptyState(message: "No user conversations yet.")
                }

                ForEach(conversations) { conversation in
                    Button {
                        readThreadIds.insert(conversation.userUid)
                        selectedRoute = AdminChatRoute(
                            userUid: conversation.userUid,
                            name: conversation.name,
                            email: conversation.email,
                            isPremium: conversation.isPremium
                        )
                    } label: {
                        AdminCard(radius: 14, padding: 14) {
                            HStack(spacing: 12) {
                                ZStack {
                                    Circle()
                                        .fill(conversation.isPremium ? AdminPalette.amberBg : AdminPalette.slateBg)
                                        .frame(width: 46, height: 46)
                                    Image(systemName: "person.fill")
                                        .font(.system(size: 22))
                                        .foregroundColor(
                                            conversation.isPremium
                                                ? AdminPalette.amberText
                                                : AdminPalette.textSlate
                                        )
                                }
                                VStack(alignment: .leading, spacing: 2) {
                                    HStack(spacing: 6) {
                                        Text(conversation.name)
                                            .font(.system(size: 14, weight: .bold))
                                            .foregroundColor(AdminPalette.textMain)
                                            .lineLimit(1)
                                        if conversation.isPremium {
                                            premiumBadge
                                        }
                                    }
                                    if !conversation.email.isEmpty {
                                        Text(conversation.email)
                                            .font(.system(size: 11))
                                            .foregroundColor(AdminPalette.textSlate)
                                            .lineLimit(1)
                                    }
                                    Text(conversation.lastMessage.message)
                                        .font(.system(size: 12))
                                        .foregroundColor(Color(light: 0x334155, dark: 0xCBD5E1))
                                        .lineLimit(1)
                                }
                                Spacer()
                                VStack(alignment: .trailing, spacing: 5) {
                                    Text(AdminFormat.timeOnly(conversation.lastMessage.timestamp))
                                        .font(.system(size: 10))
                                        .foregroundColor(AdminPalette.textSlate)
                                    if conversation.unreadCount > 0 {
                                        Text("\(conversation.unreadCount)")
                                            .font(.system(size: 11, weight: .bold))
                                            .foregroundColor(.white)
                                            .frame(minWidth: 20, minHeight: 20)
                                            .background(AppTheme.brandPrimary)
                                            .clipShape(Circle())
                                    }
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
        .navigationDestination(item: $selectedRoute) { route in
            AdminChatThreadView(
                userUid: route.userUid,
                name: route.name,
                email: route.email,
                isPremium: route.isPremium
            )
        }
        .task {
            await repository.fetchSupportChats()
            await repository.fetchPayments()
        }
        .refreshable { await repository.fetchSupportChats() }
    }

    private var premiumBadge: some View {
        HStack(spacing: 3) {
            Image(systemName: "star.fill")
                .font(.system(size: 9))
                .foregroundColor(AdminPalette.amberText)
            Text("Premium")
                .font(.system(size: 10, weight: .bold))
                .foregroundColor(Color(hex: 0xB45309))
        }
        .padding(.horizontal, 7)
        .padding(.vertical, 3)
        .background(AdminPalette.amberBg)
        .clipShape(RoundedRectangle(cornerRadius: 8))
    }
}

struct AdminChatRoute: Hashable, Identifiable {
    let userUid: String
    let name: String
    let email: String
    let isPremium: Bool
    var id: String { userUid }
}

struct AdminChatThreadView: View {
    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.dismiss) private var dismiss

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

    private var canSend: Bool {
        !isSending && !reply.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }

    var body: some View {
        VStack(spacing: 0) {
            // Fixed header (Android chat header)
            HStack(spacing: 10) {
                Button { dismiss() } label: {
                    Image(systemName: "arrow.left")
                        .font(.system(size: 17, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                        .frame(width: 36, height: 36)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)

                VStack(alignment: .leading, spacing: 1) {
                    HStack(spacing: 6) {
                        Text(name)
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(AdminPalette.textMain)
                            .lineLimit(1)
                        if isPremium {
                            HStack(spacing: 3) {
                                Image(systemName: "star.fill")
                                    .font(.system(size: 9))
                                    .foregroundColor(AdminPalette.amberText)
                                Text("Premium")
                                    .font(.system(size: 10, weight: .bold))
                                    .foregroundColor(Color(hex: 0xB45309))
                            }
                            .padding(.horizontal, 7)
                            .padding(.vertical, 3)
                            .background(AdminPalette.amberBg)
                            .clipShape(RoundedRectangle(cornerRadius: 8))
                        }
                    }
                    if !email.isEmpty {
                        Text(email)
                            .font(.system(size: 11))
                            .foregroundColor(AdminPalette.textSlate)
                            .lineLimit(1)
                    }
                }
                Spacer()
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .background(AppTheme.surface)
            .overlay(alignment: .bottom) {
                Rectangle()
                    .fill(AppTheme.border)
                    .frame(height: 1)
            }

            ScrollViewReader { proxy in
                ScrollView {
                    VStack(alignment: .leading, spacing: 10) {
                        if let errorMessage { AdminErrorBanner(message: errorMessage) }

                        ForEach(messages) { message in
                            HStack(alignment: .bottom) {
                                if message.isFromAdmin { Spacer(minLength: 48) }
                                VStack(alignment: message.isFromAdmin ? .trailing : .leading, spacing: 2) {
                                    if !message.isFromAdmin && isPremium {
                                        Text("⭐ Premium")
                                            .font(.system(size: 9, weight: .bold))
                                            .foregroundColor(AdminPalette.amberText)
                                    }
                                    Text(message.message)
                                        .font(.system(size: 14))
                                        .foregroundColor(message.isFromAdmin ? .white : AdminPalette.textMain)
                                        .padding(.horizontal, 12)
                                        .padding(.vertical, 9)
                                        .background(
                                            message.isFromAdmin
                                                ? AppTheme.brandPrimary
                                                : AppTheme.cardBackground
                                        )
                                        .clipShape(
                                            UnevenRoundedRectangle(
                                                topLeadingRadius: 16,
                                                bottomLeadingRadius: message.isFromAdmin ? 16 : 4,
                                                bottomTrailingRadius: message.isFromAdmin ? 4 : 16,
                                                topTrailingRadius: 16
                                            )
                                        )
                                        .shadow(color: Color.black.opacity(0.05), radius: 3, x: 0, y: 1)
                                    HStack(spacing: 3) {
                                        Text(AdminFormat.timeOnly(message.timestamp))
                                            .font(.system(size: 10))
                                            .foregroundColor(AppTheme.textMuted)
                                        if message.isFromAdmin {
                                            Image(systemName: "checkmark")
                                                .font(.system(size: 11, weight: .bold))
                                                .foregroundColor(AppTheme.textMuted)
                                        }
                                    }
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
                    .font(.system(size: 13))
                    .foregroundColor(AppTheme.textPrimary)
                    .lineLimit(1...4)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 12)
                    .background(AppTheme.cardBackground)
                    .clipShape(RoundedRectangle(cornerRadius: 24))
                    .overlay(
                        RoundedRectangle(cornerRadius: 24)
                            .stroke(AppTheme.border, lineWidth: 1)
                    )

                Button { sendReply() } label: {
                    ZStack {
                        Circle()
                            .fill(canSend ? AppTheme.brandPrimary : Color(hex: 0xCBD5E1))
                            .frame(width: 48, height: 48)
                        if isSending {
                            ProgressView().tint(.white)
                        } else {
                            Image(systemName: "paperplane.fill")
                                .font(.system(size: 18))
                                .foregroundColor(.white)
                        }
                    }
                }
                .buttonStyle(.plain)
                .disabled(!canSend)
            }
            .padding(12)
            .background(AppTheme.surface)
        }
        .background(AppTheme.background)
        .toolbar(.hidden, for: .navigationBar)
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

// MARK: - Users (Android drawer me nahi hai; code rakha hai, menu se hidden)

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

                AdminSearchField(placeholder: "Search by user name or email...", text: $search)

                if isLoading && users.isEmpty {
                    ProgressView()
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 32)
                } else if filtered.isEmpty {
                    AdminEmptyState(message: "No users found.")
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
                                        .font(.system(size: 14, weight: .bold))
                                        .foregroundColor(AdminPalette.textMain)
                                    Text(user.email)
                                        .font(.system(size: 12))
                                        .foregroundColor(AdminPalette.textSlate)
                                    Text("\(user.role) • Quiz points: \(user.quizPoints)")
                                        .font(.system(size: 11))
                                        .foregroundColor(AppTheme.textMuted)
                                }
                                Spacer()
                                if user.isAdmin {
                                    AdminBadge(text: "ADMIN", bg: AdminPalette.violetBg, fg: AppTheme.brandPurple, radius: 8)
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
                        .font(.system(size: 14))
                        .foregroundColor(AppTheme.textSecondary)
                        .textSelection(.enabled)
                    Text("Role: \(user.role) • Quiz points: \(user.quizPoints)")
                        .font(.system(size: 12))
                        .foregroundColor(AppTheme.textMuted)
                    Text("User ID: \(user.uid)")
                        .font(.system(size: 11))
                        .foregroundColor(AppTheme.textMuted)
                        .textSelection(.enabled)
                }

                AdminCard(title: "Owned Courses & Apps (\(ownedCourseIds.count))") {
                    if isLoading {
                        ProgressView()
                    } else if ownedCourseIds.isEmpty {
                        Text("This user has no unlocked courses or apps.")
                            .font(.system(size: 14))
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
                            Text("Everything is already granted")
                        }
                        ForEach(grantableCourses) { course in
                            Button("🎓 \(course.title)") { grant(course.id, title: course.title) }
                        }
                        ForEach(grantableApps) { app in
                            Button("\(app.isSoftware ? "💻" : "📱") \(app.title)") { grant(app.id, title: app.title) }
                        }
                    } label: {
                        Label("Grant Course / App", systemImage: "plus.circle.fill")
                            .font(.system(size: 14, weight: .bold))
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
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(AppTheme.textPrimary)
                Text(subtitle)
                    .font(.system(size: 12))
                    .foregroundColor(AppTheme.textSecondary)
            }
            Spacer()
            Button(role: .destructive) {
                revoke(itemId, title: title)
            } label: {
                Text("Revoke").font(.system(size: 12, weight: .bold))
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
                successMessage = "\"\(title)\" granted."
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
                successMessage = "\"\(title)\" revoked."
                await loadOwned()
            } catch {
                errorMessage = error.localizedDescription
            }
        }
    }
}
