import SwiftUI

// Android SupportChatScreen (audit §13): top bar + Official badge +
// Premium pill, notice strip (English + Hindi), intro card, bubbles
// tail corner ke saath, 15-second cooldown amber box, polling refresh.

struct SupportChatView: View {
    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.dismiss) private var dismiss

    @StateObject private var network = StudentNetworkMonitor()
    @State private var draft = ""
    @State private var isSending = false
    @State private var sendError: String?
    @State private var cooldownSeconds = 0
    @State private var showAuth = false

    private var isPremium: Bool {
        guard let user = auth.currentUser else { return false }
        return repository.courses.contains {
            repository.studentOwnsCourse($0, user: user) && !$0.isFree
        }
    }

    private var messages: [SupportChatMessage] {
        guard let user = auth.currentUser else { return [] }
        return repository.studentSupportThread(user: user)
    }

    var body: some View {
        VStack(spacing: 0) {
            topBar
            noticeStrip
            if auth.currentUser == nil {
                guestView
            } else {
                chatView
            }
        }
        .background(AppTheme.background)
        .dismissKeyboardOnDisappear()
        .navigationBarHidden(true)
        .sheet(isPresented: $showAuth) {
            AuthView()
        }
        .task {
            await repository.fetchSupportChats()
            while !Task.isCancelled {
                try? await Task.sleep(nanoseconds: 10_000_000_000)
                if Task.isCancelled { break }
                await repository.fetchSupportChats()
            }
        }
    }

    // Audit §13.1 top bar.
    private var topBar: some View {
        HStack(spacing: 10) {
            Button {
                KeyboardDismisser.dismiss()
                dismiss()
            } label: {
                Image(systemName: "arrow.left")
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(width: 38, height: 38)
            }
            .buttonStyle(.plain)
            ZStack {
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .fill(LinearGradient(
                        colors: [AppTheme.brandPurple, AppTheme.brandPrimary],
                        startPoint: .topLeading, endPoint: .bottomTrailing))
                    .frame(width: 42, height: 42)
                Image(systemName: "headphones")
                    .font(.system(size: 22))
                    .foregroundStyle(.white)
            }
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 6) {
                    Text("Support Chat")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                    Text("Official")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundStyle(AppTheme.brandPrimary)
                        .padding(.horizontal, 6)
                        .padding(.vertical, 2)
                        .background(StudentAndroidUI.lavenderBg)
                        .clipShape(RoundedRectangle(cornerRadius: 6,
                                                    style: .continuous))
                }
                HStack(spacing: 5) {
                    Circle()
                        .fill(StudentAndroidUI.green22)
                        .frame(width: 7, height: 7)
                    Text("Online • Instant Replies")
                        .font(.system(size: 11, weight: .medium))
                        .foregroundStyle(AppTheme.textSecondary)
                }
            }
            Spacer()
            if isPremium {
                HStack(spacing: 4) {
                    Image(systemName: "star.fill")
                        .font(.system(size: 13))
                        .foregroundStyle(StudentAndroidUI.amberDark)
                    Text("Premium")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundStyle(Color(hex: 0xB45309))
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 5)
                .background(Color(hex: 0xFEF3C7))
                .clipShape(RoundedRectangle(cornerRadius: 12,
                                            style: .continuous))
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 8)
        .background(AppTheme.surface)
    }

    // Audit §13.2 notice strip (dono lines exact).
    private var noticeStrip: some View {
        VStack(alignment: .leading, spacing: 2) {
            Text("Please wait 15 seconds after sending 1 message to send another")
                .font(.system(size: 13, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            Text("1 मैसेज भेजने के बाद 15 सेकंड्स का वेट करें तभी दूसरा मैसेज भेज पाएंगे")
                .font(.system(size: 12))
                .foregroundStyle(AppTheme.textSecondary)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, 16)
        .padding(.vertical, 8)
        .background(AppTheme.surface)
    }

    private var guestView: some View {
        VStack(spacing: 16) {
            introCard
            StudentPrimaryButton(title: "Login / Sign Up",
                                 systemImage: "person.fill") {
                showAuth = true
            }
            Spacer()
        }
        .padding(16)
    }

    // Audit §13.4 intro card.
    private var introCard: some View {
        VStack(spacing: 8) {
            Image(systemName: "shield.fill")
                .font(.system(size: 32))
                .foregroundStyle(AppTheme.brandPrimary)
            Text("Direct Line with Admin Support")
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            Text("Need help with courses, app downloads, or payments? Leave a message here and our admin team will reply directly.")
                .font(.system(size: 12))
                .foregroundStyle(AppTheme.textSecondary)
                .multilineTextAlignment(.center)
            if isPremium {
                Text("⭐ Premium Member: High Priority Support")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundStyle(Color(hex: 0xB45309))
                    .padding(.horizontal, 10)
                    .padding(.vertical, 5)
                    .background(Color(hex: 0xFEF3C7))
                    .clipShape(RoundedRectangle(cornerRadius: 8,
                                                style: .continuous))
            }
        }
        .frame(maxWidth: .infinity)
        .padding(16)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    private var chatView: some View {
        VStack(spacing: 0) {
            if !network.isOnline {
                offlineBanner
            }
            ScrollViewReader { proxy in
                ScrollView {
                    LazyVStack(spacing: 10) {
                        introCard
                        if messages.isEmpty {
                            Text("No messages yet. Send a message to start chatting!")
                                .font(.system(size: 13))
                                .foregroundStyle(AppTheme.textSecondary)
                                .multilineTextAlignment(.center)
                                .frame(maxWidth: .infinity)
                                .padding(.vertical, 12)
                        }
                        ForEach(messages) { message in
                            messageBubble(message)
                                .id(message.id)
                        }
                    }
                    .padding(16)
                }
                .onChange(of: messages.count) { _ in
                    if let last = messages.last {
                        withAnimation {
                            proxy.scrollTo(last.id, anchor: .bottom)
                        }
                    }
                }
                .onAppear {
                    if let last = messages.last {
                        proxy.scrollTo(last.id, anchor: .bottom)
                    }
                }
            }
            if let sendError {
                Text(sendError)
                    .font(.system(size: 12))
                    .foregroundStyle(Color(hex: 0xDC2626))
                    .padding(.horizontal, 16)
                    .padding(.bottom, 4)
            }
            if cooldownSeconds > 0 {
                HStack(spacing: 8) {
                    Image(systemName: "clock.fill")
                        .font(.system(size: 15))
                        .foregroundStyle(StudentAndroidUI.amberDark)
                    Text("Please wait \(cooldownSeconds)s before sending your next message.")
                        .font(.system(size: 12, weight: .medium))
                        .foregroundStyle(Color(hex: 0x92400E))
                    Spacer()
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 9)
                .background(Color(hex: 0xFFFBEB))
                .clipShape(RoundedRectangle(cornerRadius: 10,
                                            style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 10, style: .continuous)
                        .stroke(Color(hex: 0xFDE68A), lineWidth: 1)
                )
                .padding(.horizontal, 16)
                .padding(.bottom, 8)
            }
            inputBar
        }
    }

    // Audit §13.3 offline banner.
    private var offlineBanner: some View {
        HStack(spacing: 10) {
            Image(systemName: "wifi.slash")
                .font(.system(size: 20))
                .foregroundStyle(Color(hex: 0xDC2626))
            VStack(alignment: .leading, spacing: 1) {
                Text("You're offline")
                    .font(.system(size: 13, weight: .bold))
                    .foregroundStyle(Color(hex: 0x991B1B))
                Text("Connect to internet to send messages")
                    .font(.system(size: 11))
                    .foregroundStyle(Color(hex: 0xB91C1C))
            }
            Spacer()
            Button("Retry") {
                Task { await repository.fetchSupportChats() }
            }
            .font(.system(size: 12, weight: .bold))
            .foregroundStyle(Color(hex: 0xDC2626))
        }
        .padding(12)
        .background(Color(hex: 0xFEE2E2))
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .stroke(Color(hex: 0xFCA5A5), lineWidth: 1)
        )
        .padding(.horizontal, 12)
        .padding(.top, 12)
    }

    // Audit §13.6-§13.7 bubble + clock time + check.
    private func messageBubble(_ message: SupportChatMessage) -> some View {
        let isMine = !message.isFromAdmin
        return HStack {
            if isMine { Spacer(minLength: 48) }
            VStack(alignment: isMine ? .trailing : .leading, spacing: 2) {
                VStack(alignment: .leading, spacing: 3) {
                    if !isMine {
                        Text("Admin Support 🛡️")
                            .font(.system(size: 11, weight: .bold))
                            .foregroundStyle(AppTheme.brandPrimary)
                    }
                    Text(message.message)
                        .font(.system(size: 14))
                        .foregroundStyle(isMine ? .white : AppTheme.textPrimary)
                }
                .padding(.horizontal, 14)
                .padding(.vertical, 10)
                .background(isMine
                            ? AppTheme.brandPrimary
                            : AppTheme.surfaceVariant)
                .clipShape(UnevenRoundedRectangle(
                    topLeadingRadius: 18,
                    bottomLeadingRadius: isMine ? 18 : 4,
                    bottomTrailingRadius: isMine ? 4 : 18,
                    topTrailingRadius: 18,
                    style: .continuous
                ))
                .frame(maxWidth: 290,
                       alignment: isMine ? .trailing : .leading)
                HStack(spacing: 4) {
                    Text(clockTime(millis: message.timestamp))
                        .font(.system(size: 10))
                        .foregroundStyle(AppTheme.textSecondary)
                    if isMine {
                        Image(systemName: "checkmark")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundStyle(Color(hex: 0x94A3B8))
                    }
                }
                .padding(.horizontal, 4)
                .padding(.vertical, 2)
            }
            if !isMine { Spacer(minLength: 48) }
        }
    }

    private func clockTime(millis: Int64) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "hh:mm a"
        return formatter.string(
            from: Date(timeIntervalSince1970: Double(millis) / 1000))
    }

    // Audit §13.9 input bar.
    private var inputBar: some View {
        HStack(spacing: 8) {
            TextField(network.isOnline
                      ? "Ask admin a question..."
                      : "You're offline. Connect to send messages",
                      text: $draft, axis: .vertical)
                .font(.system(size: 13))
                .foregroundStyle(network.isOnline
                                 ? AppTheme.textPrimary
                                 : Color(hex: 0xDC2626))
                .lineLimit(1...4)
                .padding(.horizontal, 14)
                .padding(.vertical, 12)
                .background(Color(light: 0xF8FAFC, dark: 0x1E1E34))
                .clipShape(RoundedRectangle(cornerRadius: 24,
                                            style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 24, style: .continuous)
                        .stroke(Color(light: 0xE2E8F0, dark: 0x33334D),
                                lineWidth: 1)
                )
            Button {
                send()
            } label: {
                ZStack {
                    Circle()
                        .fill(canSend
                              ? AppTheme.brandPrimary
                              : Color(hex: 0x94A3B8))
                        .frame(width: 48, height: 48)
                    if isSending {
                        ProgressView()
                            .tint(.white)
                    } else if cooldownSeconds > 0 {
                        Text("\(cooldownSeconds)s")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundStyle(.white)
                    } else {
                        Image(systemName: "paperplane.fill")
                            .font(.system(size: 20))
                            .foregroundStyle(.white)
                    }
                }
            }
            .buttonStyle(.plain)
            .disabled(!canSend)
        }
        .padding(12)
        .background(AppTheme.surface)
    }

    private var canSend: Bool {
        !isSending && cooldownSeconds == 0 && network.isOnline
            && !draft.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
    }

    private func send() {
        guard let user = auth.currentUser else { return }
        let text = draft.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else { return }
        isSending = true
        sendError = nil
        Task {
            do {
                try await repository.studentSendSupportMessage(
                    user: user, message: text, isPremium: isPremium
                )
                draft = ""
                startCooldown()
            } catch {
                sendError = "Message could not be sent: \(error.localizedDescription). Connect to internet to send messages."
            }
            isSending = false
        }
    }

    private func startCooldown() {
        cooldownSeconds = 15
        Task {
            while cooldownSeconds > 0 {
                try? await Task.sleep(nanoseconds: 1_000_000_000)
                if Task.isCancelled { break }
                cooldownSeconds -= 1
            }
        }
    }
}
