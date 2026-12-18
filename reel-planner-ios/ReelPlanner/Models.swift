import Foundation

enum Channel: String, Codable, CaseIterable, Identifiable {
    case orcAlaric = "Orc Alaric"
    case storyByAarif = "StorybyAarif"
    case mrAarifGaming = "MrAarif Gaming"
    case instagram = "Instagram @mr_aarif_xv"

    var id: String { rawValue }
}

enum ReelStatus: String, Codable, CaseIterable, Identifiable {
    case idea = "Idea"
    case script = "Script"
    case videoReady = "Video Ready"
    case scheduled = "Scheduled"
    case posted = "Posted"

    var id: String { rawValue }
}

struct Reel: Identifiable, Codable, Equatable {
    var id: UUID
    var title: String
    var channel: Channel
    var status: ReelStatus
    /// Free-text schedule, e.g. "Aaj 9:00 PM IST" ya "Kal 6:00 AM IST".
    var scheduleText: String
    var views: Int
    var likes: Int
    var comments: Int
    var notes: String
    var createdAt: Date

    init(
        id: UUID = UUID(),
        title: String,
        channel: Channel,
        status: ReelStatus = .idea,
        scheduleText: String = "",
        views: Int = 0,
        likes: Int = 0,
        comments: Int = 0,
        notes: String = "",
        createdAt: Date = Date()
    ) {
        self.id = id
        self.title = title
        self.channel = channel
        self.status = status
        self.scheduleText = scheduleText
        self.views = views
        self.likes = likes
        self.comments = comments
        self.notes = notes
        self.createdAt = createdAt
    }
}

final class ReelStore: ObservableObject {
    @Published var reels: [Reel] {
        didSet { save() }
    }

    private let storageKey = "reelPlanner.reels.v1"

    init() {
        if let data = UserDefaults.standard.data(forKey: storageKey),
           let decoded = try? JSONDecoder().decode([Reel].self, from: data) {
            reels = decoded
        } else {
            reels = ReelStore.seedReels
        }
    }

    func add(_ reel: Reel) {
        reels.insert(reel, at: 0)
    }

    func update(_ reel: Reel) {
        guard let index = reels.firstIndex(where: { $0.id == reel.id }) else { return }
        reels[index] = reel
    }

    func delete(_ reel: Reel) {
        reels.removeAll { $0.id == reel.id }
    }

    func delete(at offsets: IndexSet, from list: [Reel]) {
        let ids = offsets.map { list[$0].id }
        reels.removeAll { ids.contains($0.id) }
    }

    private func save() {
        if let data = try? JSONEncoder().encode(reels) {
            UserDefaults.standard.set(data, forKey: storageKey)
        }
    }

    // Pehli baar app khulne par ye reels pehle se loaded milenge.
    // Views purane snapshot hain — app me edit karke update kar sakte ho.
    static let seedReels: [Reel] = [
        Reel(
            title: "Phone Ka Password Kya Hai? ❤️",
            channel: .storyByAarif,
            status: .posted,
            notes: "Shohar–Biwi reel, Md Aarif ke saath collab."
        ),
        Reel(
            title: "Retired K9 Heard His Handler's Voice After 6 Years",
            channel: .orcAlaric,
            status: .posted,
            views: 331,
            notes: "Daily Orc Alaric reel slot: 9:00 PM IST."
        ),
        Reel(
            title: "Army Dad Walked Into Her School Gym… She Froze",
            channel: .orcAlaric,
            status: .posted,
            views: 6
        ),
        Reel(
            title: "This Soldier Came Home, But His Dog Knew First",
            channel: .orcAlaric,
            status: .posted,
            views: 339
        ),
        Reel(
            title: "Lost Medal Returned After 40 Years In A Grocery Store",
            channel: .orcAlaric,
            status: .posted,
            views: 334
        ),
        Reel(
            title: "Young Recruit Laughed… Then The Old Veteran Beat Everyone",
            channel: .orcAlaric,
            status: .posted,
            views: 318
        ),
        Reel(
            title: "A Goat Joined The Drill Line And Nobody Could Stop Laughing",
            channel: .orcAlaric,
            status: .videoReady,
            scheduleText: "9:00 PM IST"
        ),
        Reel(
            title: "The Whole Diner Stood Up For This Vietnam Veteran",
            channel: .orcAlaric,
            status: .videoReady,
            scheduleText: "9:00 PM IST"
        ),
        Reel(
            title: "98-Year-Old Veteran Caught The Flag Before It Touched The Ground",
            channel: .orcAlaric,
            status: .videoReady,
            scheduleText: "9:00 PM IST"
        ),
        Reel(
            title: "Army Mom Surprised Her Son At Graduation",
            channel: .orcAlaric,
            status: .videoReady,
            scheduleText: "9:00 PM IST"
        ),
        Reel(
            title: "A Duck Followed The Soldiers Like A Tiny Recruit",
            channel: .orcAlaric,
            status: .videoReady,
            scheduleText: "9:00 PM IST"
        )
    ]
}
