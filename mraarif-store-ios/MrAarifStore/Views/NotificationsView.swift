import SwiftUI

// Notifications (Android bell sheet): list, unread dot, time-ago,
// Tap to Open link, per-item remove (swipe), Clear All, read state local.
// Guest ko sirf ALL notifications; login user ko ALL + apne SINGLE.

enum StudentNotificationFilter {
    static func visible(_ notifications: [AppNotification],
                        user: AppUser?) -> [AppNotification] {
        let cleared = StudentLocalStore.clearedNotificationIds()
        return notifications.filter { item in
            if cleared.contains(item.id) { return false }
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

    @State private var readIds: Set<String> = []
    @State private var refreshToken = 0

    private var items: [AppNotification] {
        _ = refreshToken
        return StudentNotificationFilter.visible(
            repository.notifications, user: auth.currentUser
        )
    }

    var body: some View {
        Group {
            if items.isEmpty {
                ScrollView {
                    StudentEmptyState(
                        systemImage: "bell.slash.fill",
                        title: "No notifications yet",
                        detail: "You're all caught up! New alerts will appear here."
                    )
                    .padding(.top, 60)
                }
            } else {
                List {
                    ForEach(items) { item in
                        notificationRow(item)
                            .listRowBackground(AppTheme.background)
                            .swipeActions(edge: .trailing) {
                                Button(role: .destructive) {
                                    StudentLocalStore.clearNotification(item.id)
                                    refreshToken += 1
                                } label: {
                                    Label("Remove", systemImage: "trash.fill")
                                }
                            }
                    }
                }
                .listStyle(.plain)
                .scrollContentBackground(.hidden)
            }
        }
        .background(AppTheme.background)
        .navigationTitle("Notifications")
        .toolbar {
            if !items.isEmpty {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Menu {
                        Button("Mark all as read") {
                            StudentLocalStore.markAllNotificationsRead(items.map(\.id))
                            readIds = StudentLocalStore.readNotificationIds()
                        }
                        Button("Clear All", role: .destructive) {
                            StudentLocalStore.clearAllNotifications(items.map(\.id))
                            refreshToken += 1
                        }
                    } label: {
                        Image(systemName: "ellipsis.circle")
                    }
                }
            }
        }
        .refreshable {
            await repository.refresh()
            readIds = StudentLocalStore.readNotificationIds()
        }
        .onAppear {
            readIds = StudentLocalStore.readNotificationIds()
        }
        .studentTheme()
    }

    private func notificationRow(_ item: AppNotification) -> some View {
        let isUnread = !readIds.contains(item.id)
        return Button {
            StudentLocalStore.markNotificationRead(item.id)
            readIds = StudentLocalStore.readNotificationIds()
            if let url = StudentFormat.url(item.link) {
                openURL(url)
            }
        } label: {
            HStack(alignment: .top, spacing: 12) {
                ZStack {
                    Circle()
                        .fill(AppTheme.brandGradient)
                        .frame(width: 42, height: 42)
                    Image(systemName: "bell.fill")
                        .foregroundStyle(.white)
                }
                VStack(alignment: .leading, spacing: 4) {
                    Text(item.message)
                        .font(.subheadline)
                        .fontWeight(isUnread ? .bold : .regular)
                        .foregroundStyle(AppTheme.textPrimary)
                        .multilineTextAlignment(.leading)
                    HStack(spacing: 8) {
                        Text(StudentFormat.timeAgo(millis: item.timestamp))
                        if !item.link.isEmpty {
                            Text("Tap to Open")
                                .foregroundStyle(AppTheme.brandPrimary)
                                .fontWeight(.bold)
                        }
                    }
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
                }
                Spacer()
                if isUnread {
                    Circle()
                        .fill(AppTheme.accentCoral)
                        .frame(width: 10, height: 10)
                        .padding(.top, 6)
                }
            }
            .padding(.vertical, 6)
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}
