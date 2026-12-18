import Foundation

// Android LocalStore (SharedPreferences) ka user-side hissa — UserDefaults me.
// Read/cleared notifications, watched episodes, watch history, quiz state,
// coupon-100 app unlocks, liked highlights, theme mode.

enum StudentLocalStore {
    private static var defaults: UserDefaults { .standard }

    // MARK: - Generic helpers

    private static func stringSet(_ key: String) -> Set<String> {
        Set(defaults.stringArray(forKey: key) ?? [])
    }

    private static func saveStringSet(_ set: Set<String>, _ key: String) {
        defaults.set(Array(set), forKey: key)
    }

    // MARK: - Notifications read / cleared (local, Android jaisa)

    static func readNotificationIds() -> Set<String> { stringSet("student_notif_read_ids") }
    static func clearedNotificationIds() -> Set<String> { stringSet("student_notif_cleared_ids") }

    static func markNotificationRead(_ id: String) {
        var set = readNotificationIds()
        set.insert(id)
        saveStringSet(set, "student_notif_read_ids")
    }

    static func markAllNotificationsRead(_ ids: [String]) {
        var set = readNotificationIds()
        set.formUnion(ids)
        saveStringSet(set, "student_notif_read_ids")
    }

    static func clearNotification(_ id: String) {
        var set = clearedNotificationIds()
        set.insert(id)
        saveStringSet(set, "student_notif_cleared_ids")
    }

    static func clearAllNotifications(_ ids: [String]) {
        var set = clearedNotificationIds()
        set.formUnion(ids)
        saveStringSet(set, "student_notif_cleared_ids")
    }

    // MARK: - Watched episodes (Mark Done)

    private static func watchedKey(courseId: String) -> String {
        "student_watched_\(courseId)"
    }

    static func watchedEpisodeIds(courseId: String) -> Set<String> {
        stringSet(watchedKey(courseId: courseId))
    }

    @discardableResult
    static func toggleWatched(courseId: String, episodeId: String) -> Set<String> {
        var set = watchedEpisodeIds(courseId: courseId)
        if set.contains(episodeId) {
            set.remove(episodeId)
        } else {
            set.insert(episodeId)
        }
        saveStringSet(set, watchedKey(courseId: courseId))
        return set
    }

    static func markWatched(courseId: String, episodeId: String) {
        var set = watchedEpisodeIds(courseId: courseId)
        set.insert(episodeId)
        saveStringSet(set, watchedKey(courseId: courseId))
    }

    /// Saare courses me kul watched episodes (Profile "Lessons Done").
    static func totalWatchedCount(courseIds: [String]) -> Int {
        courseIds.reduce(0) { $0 + watchedEpisodeIds(courseId: $1).count }
    }

    // MARK: - Watch history

    static func watchHistory() -> [WatchHistoryItem] {
        guard let data = defaults.data(forKey: "student_watch_history"),
              let items = try? JSONDecoder().decode([WatchHistoryItem].self, from: data)
        else { return [] }
        return items.sorted { $0.watchedTimestamp > $1.watchedTimestamp }
    }

    static func addWatchHistory(_ item: WatchHistoryItem) {
        var items = watchHistory().filter { $0.episodeId != item.episodeId }
        items.insert(item, at: 0)
        if items.count > 100 { items = Array(items.prefix(100)) }
        if let data = try? JSONEncoder().encode(items) {
            defaults.set(data, forKey: "student_watch_history")
        }
    }

    static func clearWatchHistory() {
        defaults.removeObject(forKey: "student_watch_history")
    }

    // MARK: - Coupon-100 app unlocks (local record, Android parity)

    private static func couponKey(userId: String) -> String {
        "student_coupon100_apps_\(userId)"
    }

    static func coupon100UnlockedAppIds(userId: String) -> Set<String> {
        stringSet(couponKey(userId: userId))
    }

    static func unlockAppWithCoupon100(userId: String, appId: String) {
        var set = coupon100UnlockedAppIds(userId: userId)
        set.insert(appId)
        saveStringSet(set, couponKey(userId: userId))
    }

    // MARK: - Liked highlights

    static func likedHighlightIds() -> Set<String> { stringSet("student_liked_highlights") }

    @discardableResult
    static func toggleLikedHighlight(_ id: String) -> Bool {
        var set = likedHighlightIds()
        let nowLiked: Bool
        if set.contains(id) {
            set.remove(id)
            nowLiked = false
        } else {
            set.insert(id)
            nowLiked = true
        }
        saveStringSet(set, "student_liked_highlights")
        return nowLiked
    }

    // MARK: - Creator Quiz (points + 30/day, 10/hour limits)

    static var quizPoints: Int {
        get { defaults.integer(forKey: "student_quiz_points") }
        set { defaults.set(newValue, forKey: "student_quiz_points") }
    }

    private static func dayStamp(_ date: Date = Date()) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: date)
    }

    private static func hourStamp(_ date: Date = Date()) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd-HH"
        return formatter.string(from: date)
    }

    static var quizDailyAnswered: Int {
        guard defaults.string(forKey: "student_quiz_day") == dayStamp() else { return 0 }
        return defaults.integer(forKey: "student_quiz_daily_count")
    }

    static var quizHourlyAnswered: Int {
        guard defaults.string(forKey: "student_quiz_hour") == hourStamp() else { return 0 }
        return defaults.integer(forKey: "student_quiz_hourly_count")
    }

    static func recordQuizAnswer(correct: Bool) {
        let daily = quizDailyAnswered
        let hourly = quizHourlyAnswered
        defaults.set(dayStamp(), forKey: "student_quiz_day")
        defaults.set(daily + 1, forKey: "student_quiz_daily_count")
        defaults.set(hourStamp(), forKey: "student_quiz_hour")
        defaults.set(hourly + 1, forKey: "student_quiz_hourly_count")
        if correct {
            quizPoints += 10
        }
    }
}
