import SwiftUI
import UIKit
import UserNotifications
import BackgroundTasks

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

// MARK: - Local notifications (admin add/update par)
//
// Sach ye hai: asli APNs push unsigned/sideload IPA me nahi ho sakta
// (uske liye paid Apple Developer account + push entitlement +
// server se APNs token chahiye). Isliye yahan local notifications
// hain: app open/refresh par, aur best-effort background refresh par,
// Supabase se naye items detect karke (StoreRepository +
// StudentLocalStore.detectNewContent) yahi se banner bheja jata hai.
// App band ho aur iOS background refresh na chalaye to notification
// agle app-open par aayega — ye iOS ki limit hai, guarantee nahi.

enum LocalNotificationCenter {
    /// Foreground me bhi banner dikhane ke liye delegate zinda rakho.
    private static let delegate = LocalNotificationDelegate()

    /// App launch par ek baar bulao. System prompt sirf pehli baar
    /// (notDetermined) aata hai; deny ke baad dobara nahi poochta.
    static func requestAuthorizationOnce() {
        let center = UNUserNotificationCenter.current()
        center.delegate = delegate
        center.requestAuthorization(options: [.alert, .sound, .badge]) { _, _ in }
    }

    static func post(identifier: String, title: String, body: String,
                     link: String = "") {
        let content = UNMutableNotificationContent()
        content.title = title
        content.body = body
        content.sound = .default
        if !link.isEmpty {
            content.userInfo = ["link": link]
        }
        // trigger nil = turant deliver karo.
        let request = UNNotificationRequest(
            identifier: identifier, content: content, trigger: nil
        )
        UNUserNotificationCenter.current().add(request) { _ in }
    }
}

private final class LocalNotificationDelegate: NSObject,
    UNUserNotificationCenterDelegate {
    // App khula ho tab bhi banner + sound dikhao, warna refresh par
    // bheja gaya notification chup-chaap Notification Center me
    // chala jayega aur user ko pata hi nahi chalega.
    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        willPresent notification: UNNotification,
        withCompletionHandler completionHandler:
            @escaping (UNNotificationPresentationOptions) -> Void
    ) {
        completionHandler([.banner, .list, .sound, .badge])
    }

    func userNotificationCenter(
        _ center: UNUserNotificationCenter,
        didReceive response: UNNotificationResponse,
        withCompletionHandler completionHandler: @escaping () -> Void
    ) {
        if let link = response.notification.request.content
            .userInfo["link"] as? String,
           let url = URL(string: link),
           url.scheme == "http" || url.scheme == "https" {
            UIApplication.shared.open(url)
        }
        completionHandler()
    }
}

// MARK: - Background refresh (best-effort)
//
// BGAppRefreshTask: iOS khud decide karta hai kab chalana hai
// (usage pattern, battery, Low Power Mode par depend) — koi fixed
// interval guarantee nahi hoti, app force-quit ho to bilkul nahi
// chalta. Chal jaye to Supabase refresh karke naye items ka local
// notification bhej deta hai.
//
// ZAROORI: identifier Info.plist ke BGTaskSchedulerPermittedIdentifiers
// me hona chahiye, warna register/submit fail hoga aur background
// refresh kabhi nahi chalega (foreground detection phir bhi chalega).
// project.yml me coordinator ko ye add karna hai — report dekho.

enum BackgroundRefreshScheduler {
    static let taskIdentifier = "com.mraarif.store.supabase.refresh"

    /// App launch (didFinishLaunching ke barabar, App.init) me bulao —
    /// BGTaskScheduler ki requirement hai ki handler launch khatam
    /// hone se pehle register ho.
    static func register() {
        BGTaskScheduler.shared.register(
            forTaskWithIdentifier: taskIdentifier,
            using: nil
        ) { task in
            guard let refreshTask = task as? BGAppRefreshTask else {
                task.setTaskCompleted(success: false)
                return
            }
            handle(refreshTask)
        }
    }

    /// Agla background refresh schedule karo (app background me jaye
    /// tab aur har background run ke baad).
    static func schedule() {
        let request = BGAppRefreshTaskRequest(identifier: taskIdentifier)
        // Sabse jaldi 30 min baad; asal time iOS decide karega.
        request.earliestBeginDate = Date(timeIntervalSinceNow: 30 * 60)
        try? BGTaskScheduler.shared.submit(request)
    }

    private static func handle(_ task: BGAppRefreshTask) {
        // Agla run pehle hi schedule kar do, warna chain toot jayegi.
        schedule()

        let completion = TaskCompletionGuard(task: task)
        let work = Task { @MainActor in
            // Fresh repository: detection fetch ke andar hota hai aur
            // local notifications queue ho jati hain; flush karke
            // turant bhej do taaki task khatam hone se pehle deliver
            // ho jayein.
            let repository = StoreRepository()
            await repository.refresh()
            repository.flushPendingLocalNotifications()
            completion.complete(success: !Task.isCancelled)
        }
        task.expirationHandler = {
            work.cancel()
            completion.complete(success: false)
        }
    }
}

/// setTaskCompleted sirf ek baar bulana hai; expiration aur normal
/// completion dono race kar sakte hain.
private final class TaskCompletionGuard {
    private let task: BGAppRefreshTask
    private let lock = NSLock()
    private var completed = false

    init(task: BGAppRefreshTask) {
        self.task = task
    }

    func complete(success: Bool) {
        lock.lock()
        defer { lock.unlock() }
        guard !completed else { return }
        completed = true
        task.setTaskCompleted(success: success)
    }
}
