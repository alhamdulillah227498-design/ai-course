import SwiftUI

// Notifications bottom sheet (audit §10): header + count pill + Clear
// All + close X, card rows, per-item X delete, khulte hi sab read.
// Guest ko sirf ALL; login user ko ALL + apne SINGLE. ADMIN type aur
// payment-verification notifications user ko nahi dikhte (§10.7).

enum StudentNotificationFilter {
    static func visible(_ notifications: [AppNotification],
                        user: AppUser?) -> [AppNotification] {
        let cleared = StudentLocalStore.clearedNotificationIds()
        return notifications.filter { item in
            if cleared.contains(item.id) { return false }
            let message = item.message.lowercased()
            if message.contains("payment verification")
                || message.contains("verify payment")
                || message.contains("utr") {
                return false
            }
            switch item.targetType.uppercased() {
            case "ALL":
                return true
            case "SINGLE":
                guard let user else { return false }
                return item.targetUserId == user.uid
                    || item.targetEmail.lowercased() == user.email.lowercased()
            default:
                // ADMIN type user ko nahi dikhta
                return false
            }
        }
    }

    static func unreadCount(_ notifications: [AppNotification],
                            user: AppUser?) -> Int {
        let read = StudentLocalStore.readNotificationIds()
        return visible(notifications, user: user)
            .filter { !read.contains($0.id) }
            .count
    }
}

struct NotificationsView: View {
    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.openURL) private var openURL
    @Environment(\.dismiss) private var dismiss

    @State private var refreshToken = 0

    private var items: [AppNotification] {
        _ = refreshToken
        return StudentNotificationFilter.visible(
            repository.notifications, user: auth.currentUser
        )
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            headerRow
            if items.isEmpty {
                emptyState
            } else {
                ScrollView {
                    VStack(spacing: 10) {
                        ForEach(items) { item in
                            notificationCard(item)
                        }
                    }
                    .padding(.bottom, 20)
                }
            }
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 16)
        .padding(.top, 20)
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .top)
        .background(Color(light: 0xFFFFFF, dark: 0x14172B))
        .presentationDetents([.large])
        .onAppear {
            // Sheet khulte hi sab read, badge clear (audit §1.11/§10.4).
            StudentLocalStore.markAllNotificationsRead(items.map(\.id))
        }
        .studentTheme()
    }

    private var headerRow: some View {
        HStack(spacing: 8) {
            Text("Notifications")
                .font(.system(size: 20, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            Text("\(items.count)")
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(AppTheme.brandPrimary)
                .padding(.horizontal, 8)
                .padding(.vertical, 2)
                .background(StudentAndroidUI.lavenderBg)
                .clipShape(RoundedRectangle(cornerRadius: 12,
                                            style: .continuous))
            Spacer()
            if !items.isEmpty {
                Button {
                    StudentLocalStore.clearAllNotifications(items.map(\.id))
                    refreshToken += 1
                } label: {
                    HStack(spacing: 4) {
                        Image(systemName: "trash")
                            .font(.system(size: 18))
                        Text("Clear All")
                            .font(.system(size: 13, weight: .semibold))
                    }
                    .foregroundStyle(Color(hex: 0xE53935))
                }
                .buttonStyle(.plain)
            }
            Button {
                dismiss()
            } label: {
                Image(systemName: "xmark")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(width: 36, height: 36)
            }
            .buttonStyle(.plain)
        }
    }

    // Audit §10.2.
    private var emptyState: some View {
        VStack(spacing: 0) {
            ZStack {
                Circle()
                    .fill(Color(light: 0xEDE7F6, dark: 0x252A42))
                    .frame(width: 64, height: 64)
                Image(systemName: "bell.slash.fill")
                    .font(.system(size: 32))
                    .foregroundStyle(AppTheme.brandPrimary)
            }
            .padding(.bottom, 14)
            Text("No notifications yet")
                .font(.system(size: 16, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
                .padding(.bottom, 4)
            Text("You're all caught up! New alerts will appear here.")
                .font(.system(size: 13))
                .foregroundStyle(AppTheme.textSecondary)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 48)
        .padding(.horizontal, 20)
    }

    // Audit §10.3 card row.
    private func notificationCard(_ item: AppNotification) -> some View {
        HStack(alignment: .top, spacing: 12) {
            Button {
                StudentLocalStore.markNotificationRead(item.id)
                if let url = StudentFormat.url(item.link) {
                    openURL(url)
                    dismiss()
                }
            } label: {
                HStack(alignment: .top, spacing: 12) {
                    ZStack {
                        RoundedRectangle(cornerRadius: 10, style: .continuous)
                            .fill(Color(light: 0xEDE7F6, dark: 0x2A2E4B))
                            .frame(width: 38, height: 38)
                        Image(systemName: "bell.fill")
                            .font(.system(size: 20))
                            .foregroundStyle(AppTheme.brandPrimary)
                    }
                    VStack(alignment: .leading, spacing: 4) {
                        Text(item.message)
                            .font(.system(size: 14, weight: .semibold))
                            .foregroundStyle(AppTheme.textPrimary)
                            .multilineTextAlignment(.leading)
                        Text(StudentFormat.timeAgo(millis: item.timestamp))
                            .font(.system(size: 11))
                            .foregroundStyle(AppTheme.textSecondary)
                        if !item.link.isEmpty {
                            HStack(spacing: 4) {
                                Text("Tap to Open")
                                    .font(.system(size: 12, weight: .bold))
                                Image(systemName: "arrow.right")
                                    .font(.system(size: 12, weight: .bold))
                            }
                            .foregroundStyle(AppTheme.brandPrimary)
                            .padding(.top, 2)
                        }
                    }
                    Spacer()
                }
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)

            Button {
                StudentLocalStore.clearNotification(item.id)
                refreshToken += 1
            } label: {
                Image(systemName: "xmark")
                    .font(.system(size: 16, weight: .semibold))
                    .foregroundStyle(AppTheme.textMuted)
                    .frame(width: 32, height: 32)
            }
            .buttonStyle(.plain)
        }
        .padding(14)
        .background(Color(light: 0xF9FAFD, dark: 0x1E2238))
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
    }
}
