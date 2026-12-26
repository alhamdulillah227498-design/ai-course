import SwiftUI

struct Video: Identifiable {
    let id: String
    let title: String
    let published: String
    let views: Int
    var thumb: URL { URL(string: "https://i.ytimg.com/vi/\(id)/hqdefault.jpg")! }
}

@MainActor
class Store: ObservableObject {
    @Published var handle = UserDefaults.standard.string(forKey: "handle") ?? "@MrAarif"
    @Published var videos: [Video] = []
    @Published var channelName = ""
    @Published var loading = false
    @Published var error = ""

    func load() async {
        loading = true; error = ""
        defer { loading = false }
        let h = handle.hasPrefix("@") ? handle : "@" + handle
        UserDefaults.standard.set(h, forKey: "handle")
        do {
            var req = URLRequest(url: URL(string: "https://www.youtube.com/\(h)")!)
            req.setValue("Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15", forHTTPHeaderField: "User-Agent")
            let (data, _) = try await URLSession.shared.data(for: req)
            let html = String(decoding: data, as: UTF8.self)
            guard let cid = firstMatch(html, "\"channelId\":\"(UC[^\"]+)\"") else {
                error = "Channel nahi mila. Handle check karo."; return
            }
            channelName = firstMatch(html, "\"title\":\"([^\"]+)\",\"description\"") ?? h
            let rss = URL(string: "https://www.youtube.com/feeds/videos.xml?channel_id=\(cid)")!
            let (rdata, _) = try await URLSession.shared.data(from: rss)
            videos = parseRSS(String(decoding: rdata, as: UTF8.self))
            if videos.isEmpty { error = "Videos load nahi hue. Refresh karo." }
        } catch { self.error = "Internet error: \(error.localizedDescription)" }
    }

    func firstMatch(_ s: String, _ pattern: String) -> String? {
        guard let r = try? NSRegularExpression(pattern: pattern),
              let m = r.firstMatch(in: s, range: NSRange(s.startIndex..., in: s)),
              m.numberOfRanges > 1, let range = Range(m.range(at: 1), in: s) else { return nil }
        return String(s[range])
    }

    func parseRSS(_ xml: String) -> [Video] {
        var out: [Video] = []
        for entry in xml.components(separatedBy: "<entry>").dropFirst() {
            guard let vid = firstMatch(entry, "<yt:videoId>([^<]+)</yt:videoId>") else { continue }
            let title = (firstMatch(entry, "<title>([^<]+)</title>") ?? "Video")
                .replacingOccurrences(of: "&amp;", with: "&").replacingOccurrences(of: "&quot;", with: "\"").replacingOccurrences(of: "&#39;", with: "'")
            let pub = String((firstMatch(entry, "<published>([^<]+)</published>") ?? "").prefix(10))
            let views = Int(firstMatch(entry, "views=\"([0-9]+)\"") ?? "0") ?? 0
            out.append(Video(id: vid, title: title, published: pub, views: views))
        }
        return out
    }
}

func fmt(_ n: Int) -> String {
    if n >= 1_000_000 { return String(format: "%.1fM", Double(n)/1_000_000) }
    if n >= 1_000 { return String(format: "%.1fK", Double(n)/1_000) }
    return "\(n)"
}

struct VideoRow: View {
    let v: Video
    var body: some View {
        HStack(spacing: 12) {
            AsyncImage(url: v.thumb) { img in img.resizable().scaledToFill() } placeholder: { Color.gray.opacity(0.3) }
                .frame(width: 128, height: 72).clipped().cornerRadius(8)
            VStack(alignment: .leading, spacing: 4) {
                Text(v.title).font(.subheadline).bold().lineLimit(2)
                Text("\(fmt(v.views)) views • \(v.published)").font(.caption).foregroundColor(.secondary)
            }
        }
    }
}

struct ContentView: View {
    @StateObject var store = Store()
    var totalViews: Int { store.videos.reduce(0) { $0 + $1.views } }
    var body: some View {
        TabView {
            NavigationStack {
                ScrollView {
                    VStack(alignment: .leading, spacing: 16) {
                        HStack {
                            Text(store.channelName.isEmpty ? store.handle : store.channelName).font(.title2).bold()
                            Spacer()
                            Text("UNOFFICIAL").font(.caption2).bold().padding(6).background(Color.red).foregroundColor(.white).cornerRadius(6)
                        }
                        Text("Ye official YouTube Studio nahi hai. Sirf public data dikhta hai.").font(.caption).foregroundColor(.secondary)
                        HStack {
                            TextField("@handle", text: $store.handle).textFieldStyle(.roundedBorder).autocapitalization(.none)
                            Button("Load") { Task { await store.load() } }.buttonStyle(.borderedProminent).tint(.red)
        .preferredColorScheme(.dark)
                        }
                        if store.loading { ProgressView() }
                        if !store.error.isEmpty { Text(store.error).foregroundColor(.red).font(.caption) }
                        HStack(spacing: 12) {
                            StatCard(title: "Channel analytics • Videos", value: "\(store.videos.count)")
                            StatCard(title: "Views (public, recent)", value: fmt(totalViews))
                        }
                        Text("Latest published content").font(.headline)
                        ForEach(store.videos.prefix(5)) { v in VideoRow(v: v) }
                    }.padding()
                }
                .navigationTitle("YT Studio by MrAarif")
                .refreshable { await store.load() }
            }.tabItem { Label("Dashboard", systemImage: "chart.bar.fill") }

            NavigationStack {
                List(store.videos) { v in
                    Link(destination: URL(string: "https://www.youtube.com/watch?v=\(v.id)")!) { VideoRow(v: v) }
                }.navigationTitle("Content")
                .refreshable { await store.load() }
            }.tabItem { Label("Content", systemImage: "play.rectangle.fill") }

            NavigationStack {
                ScrollView {
                    VStack(alignment: .leading, spacing: 16) {
                        Text("Analytics (Public)").font(.title2).bold()
                        StatCard(title: "Total views (recent \(store.videos.count) videos)", value: fmt(totalViews))
                        StatCard(title: "Average views / video", value: store.videos.isEmpty ? "0" : fmt(totalViews / max(store.videos.count,1)))
                        Text("Top video").font(.headline)
                        if let top = store.videos.max(by: { $0.views < $1.views }) { VideoRow(v: top) }
                        Text("Watch time, CTR, subscribers aur revenue private metrics hain — ye app unhe invent nahi karta. Official YouTube Studio me dekho.").font(.caption).foregroundColor(.secondary)
                    }.padding()
                }.navigationTitle("Analytics")
            }.tabItem { Label("Analytics", systemImage: "chart.line.uptrend.xyaxis") }

            NavigationStack {
                VStack(spacing: 12) {
                    Image(systemName: "lock.fill").font(.largeTitle).foregroundColor(.secondary)
                    Text("Comments private hain").bold()
                    Text("Comment moderation ke liye official YouTube Studio use karo.").font(.caption).foregroundColor(.secondary).multilineTextAlignment(.center)
                }.padding().navigationTitle("Comments")
            }.tabItem { Label("Comments", systemImage: "bubble.left.fill") }

            NavigationStack {
                VStack(spacing: 12) {
                    Image(systemName: "lock.fill").font(.largeTitle).foregroundColor(.secondary)
                    Text("Revenue private hai").bold()
                    Text("Earn / monetization data official YouTube Studio me hi milega. Yahan koi fake estimate nahi dikhaya jata.").font(.caption).foregroundColor(.secondary).multilineTextAlignment(.center)
                }.padding().navigationTitle("Earn")
            }.tabItem { Label("Earn", systemImage: "indianrupeesign.circle.fill") }
        }
        .tint(.red)
        .preferredColorScheme(.dark)
        .task { await store.load() }
    }
}

struct StatCard: View {
    let title: String; let value: String
    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(title).font(.caption).foregroundColor(.secondary)
            Text(value).font(.title).bold()
        }.frame(maxWidth: .infinity, alignment: .leading).padding()
        .background(Color.gray.opacity(0.12)).cornerRadius(12)
    }
}

@main
struct YTStudioApp: App {
    var body: some Scene { WindowGroup { ContentView() } }
}
