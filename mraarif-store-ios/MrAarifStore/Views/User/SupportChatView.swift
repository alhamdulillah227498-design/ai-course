import SwiftUI

// Android SupportChatScreen: user <-> admin direct chat, premium badge,
// har message ke baad 15-second cooldown, polling refresh (Realtime nahi).

struct SupportChatView: View {
    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager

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
        Group {
            if auth.currentUser == nil {
                guestView
            } else {
                chatView
            }
        }
        .background(AppTheme.background)
        .navigationTitle("Support Chat")
        .navigationBarTitleDisplayMode(.inline)
        .sheet(isPresented: $showAuth) {
            AuthView()
        }
        .task {
            await repository.fetchSupportChats()
            // Polling refresh (Android sync jaisa) — screen khuli ho tab tak
            while !Task.isCancelled {
                try? await Task.sleep(nanoseconds: 10_000_000_000)
                if Task.isCancelled { break }
                await repository.fetchSupportChats()
            }
        }
    }

    private var guestView: some View {
        VStack(spacing: 16) {
            StudentEmptyState(
                systemImage: "bubble.left.and.bubble.right.fill",
                title: "Direct Line with Admin Support",
                detail: "Support chat ke liye pehle login karo, taaki admin aapko reply kar sake."
            )
            StudentPrimaryButton(title: "Login / Sign Up",
                                 systemImage: "person.fill") {
                showAuth = true
            }
            .padding(.horizontal, 32)
            Spacer()
        }
        .padding(.top, 40)
    }

    private var chatView: some View {
        VStack(spacing: 0) {
            headerBar
            ScrollViewReader { proxy in
                ScrollView {
                    LazyVStack(spacing: 10) {
                        if messages.isEmpty {
                            StudentEmptyState(
                                systemImage: "bubble.left.and.bubble.right.fill",
                                title: "No messages yet. Send a message to start chatting!"
                            )
                            .padding(.top, 40)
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
                    .font(.caption)
                    .foregroundStyle(AppTheme.accentCoral)
                    .padding(.horizontal, 16)
                    .padding(.bottom, 4)
            }
            if cooldownSeconds > 0 {
                Text("Please wait \(cooldownSeconds)s before sending your next message.")
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
                    .padding(.horizontal, 16)
                    .padding(.bottom, 4)
            }
            inputBar
        }
    }

    private var headerBar: some View {
        VStack(alignment: .leading, spacing: 4) {
            HStack(spacing: 10) {
                ZStack {
                    Circle()
                        .fill(AppTheme.brandGradient)
                        .frame(width: 40, height: 40)
                    Image(systemName: "shield.fill")
                        .foregroundStyle(.white)
                }
                VStack(alignment: .leading, spacing: 1) {
                    Text("Admin Support 🛡️")
                        .font(.subheadline.bold())
                        .foregroundStyle(AppTheme.textPrimary)
                    Text("Online • Instant Replies")
                        .font(.caption)
                        .foregroundStyle(AppTheme.accentSuccess)
                }
                Spacer()
                Button {
                    Task { await repository.fetchSupportChats() }
                } label: {
                    Image(systemName: "arrow.clockwise")
                        .foregroundStyle(AppTheme.brandPrimary)
                }
            }
            if isPremium {
                Text("⭐ Premium Member: High Priority Support")
                    .font(.caption.bold())
                    .foregroundStyle(AppTheme.accentGold)
            }
            Text("Please wait 15 seconds after sending 1 message to send another")
                .font(.caption2)
                .foregroundStyle(AppTheme.textMuted)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(AppTheme.surface)
    }

    private func messageBubble(_ message: SupportChatMessage) -> some View {
        let isMine = !message.isFromAdmin
        return HStack {
            if isMine { Spacer(minLength: 48) }
            VStack(alignment: isMine ? .trailing : .leading, spacing: 3) {
                Text(message.message)
                    .font(.subheadline)
                    .foregroundStyle(isMine ? .white : AppTheme.textPrimary)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 10)
                    .background(
                        isMine
                            ? AnyShapeStyle(AppTheme.brandGradient)
                            : AnyShapeStyle(AppTheme.surfaceVariant)
                    )
                    .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
                Text(StudentFormat.timeAgo(millis: message.timestamp))
                    .font(.caption2)
                    .foregroundStyle(AppTheme.textMuted)
            }
            if !isMine { Spacer(minLength: 48) }
        }
    }

    private var inputBar: some View {
        HStack(spacing: 10) {
            TextField("Type your message…", text: $draft, axis: .vertical)
                .lineLimit(1...4)
                .padding(.horizontal, 14)
                .padding(.vertical, 11)
                .background(AppTheme.chipBackground)
                .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
            Button {
                send()
            } label: {
                ZStack {
                    Circle()
                        .fill(canSend
                              ? AnyShapeStyle(AppTheme.brandGradient)
                              : AnyShapeStyle(Color.gray.opacity(0.4)))
                        .frame(width: 46, height: 46)
                    if isSending {
                        ProgressView()
                            .tint(.white)
                    } else if cooldownSeconds > 0 {
                        Text("\(cooldownSeconds)s")
                            .font(.caption.bold())
                            .foregroundStyle(.white)
                    } else {
                        Image(systemName: "paperplane.fill")
                            .foregroundStyle(.white)
                    }
                }
            }
            .buttonStyle(.plain)
            .disabled(!canSend)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(.ultraThinMaterial)
    }

    private var canSend: Bool {
        !isSending && cooldownSeconds == 0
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
                sendError = "Message nahi gaya: \(error.localizedDescription). Connect to internet to send messages."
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
