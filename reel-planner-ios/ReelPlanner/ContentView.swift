import SwiftUI

struct ContentView: View {
    var body: some View {
        TabView {
            ReelsView()
                .tabItem {
                    Label("Reels", systemImage: "play.rectangle.fill")
                }

            StatsView()
                .tabItem {
                    Label("Stats", systemImage: "chart.bar.fill")
                }
        }
    }
}

// MARK: - Reels list

struct ReelsView: View {
    @EnvironmentObject private var store: ReelStore
    @State private var searchText = ""
    @State private var channelFilter: Channel?
    @State private var statusFilter: ReelStatus?
    @State private var showingAdd = false
    @State private var editingReel: Reel?

    private var filteredReels: [Reel] {
        store.reels.filter { reel in
            let matchesSearch = searchText.isEmpty
                || reel.title.localizedCaseInsensitiveContains(searchText)
                || reel.channel.rawValue.localizedCaseInsensitiveContains(searchText)
            let matchesChannel = channelFilter == nil || reel.channel == channelFilter
            let matchesStatus = statusFilter == nil || reel.status == statusFilter
            return matchesSearch && matchesChannel && matchesStatus
        }
    }

    var body: some View {
        NavigationStack {
            VStack(spacing: 0) {
                filterBar
                List {
                    if filteredReels.isEmpty {
                        Text("Koi reel nahi mila. Upar + dabakar naya reel add karo.")
                            .foregroundStyle(.secondary)
                    }
                    ForEach(filteredReels) { reel in
                        Button {
                            editingReel = reel
                        } label: {
                            ReelRow(reel: reel)
                        }
                        .buttonStyle(.plain)
                    }
                    .onDelete { offsets in
                        store.delete(at: offsets, from: filteredReels)
                    }
                }
                .listStyle(.insetGrouped)
            }
            .navigationTitle("Reel Planner")
            .searchable(text: $searchText, prompt: "Reel search karo")
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button {
                        showingAdd = true
                    } label: {
                        Image(systemName: "plus")
                    }
                    .accessibilityLabel("Naya reel add karo")
                }
            }
            .sheet(isPresented: $showingAdd) {
                ReelFormView(reel: nil) { newReel in
                    store.add(newReel)
                }
            }
            .sheet(item: $editingReel) { reel in
                ReelFormView(reel: reel, onSave: { updated in
                    store.update(updated)
                }, onDelete: {
                    store.delete(reel)
                })
            }
        }
    }

    private var filterBar: some View {
        HStack(spacing: 12) {
            Picker("Channel", selection: $channelFilter) {
                Text("Sab channels").tag(Channel?.none)
                ForEach(Channel.allCases) { channel in
                    Text(channel.rawValue).tag(Channel?.some(channel))
                }
            }
            .pickerStyle(.menu)

            Picker("Status", selection: $statusFilter) {
                Text("Sab status").tag(ReelStatus?.none)
                ForEach(ReelStatus.allCases) { status in
                    Text(status.rawValue).tag(ReelStatus?.some(status))
                }
            }
            .pickerStyle(.menu)

            Spacer()
        }
        .padding(.horizontal)
        .padding(.vertical, 8)
    }
}

struct ReelRow: View {
    let reel: Reel

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(reel.title)
                .font(.headline)
                .foregroundStyle(.primary)
                .multilineTextAlignment(.leading)

            HStack(spacing: 8) {
                Text(reel.channel.rawValue)
                    .font(.caption)
                    .foregroundStyle(.secondary)

                Text(reel.status.rawValue)
                    .font(.caption2.bold())
                    .padding(.horizontal, 8)
                    .padding(.vertical, 3)
                    .background(statusColor.opacity(0.18))
                    .foregroundStyle(statusColor)
                    .clipShape(Capsule())
            }

            HStack(spacing: 14) {
                if !reel.scheduleText.isEmpty {
                    Label(reel.scheduleText, systemImage: "clock")
                }
                Label("\(reel.views)", systemImage: "eye")
                Label("\(reel.likes)", systemImage: "heart")
                Label("\(reel.comments)", systemImage: "bubble.right")
            }
            .font(.caption)
            .foregroundStyle(.secondary)
        }
        .padding(.vertical, 4)
    }

    private var statusColor: Color {
        switch reel.status {
        case .idea: return .gray
        case .script: return .purple
        case .videoReady: return .orange
        case .scheduled: return .blue
        case .posted: return .green
        }
    }
}

// MARK: - Add / Edit form

struct ReelFormView: View {
    @Environment(\.dismiss) private var dismiss

    let reel: Reel?
    var onSave: (Reel) -> Void
    var onDelete: (() -> Void)?

    @State private var title: String
    @State private var channel: Channel
    @State private var status: ReelStatus
    @State private var scheduleText: String
    @State private var viewsText: String
    @State private var likesText: String
    @State private var commentsText: String
    @State private var notes: String
    @State private var showingDeleteConfirm = false

    init(reel: Reel?, onSave: @escaping (Reel) -> Void, onDelete: (() -> Void)? = nil) {
        self.reel = reel
        self.onSave = onSave
        self.onDelete = onDelete
        _title = State(initialValue: reel?.title ?? "")
        _channel = State(initialValue: reel?.channel ?? .orcAlaric)
        _status = State(initialValue: reel?.status ?? .idea)
        _scheduleText = State(initialValue: reel?.scheduleText ?? "")
        _viewsText = State(initialValue: reel.map { String($0.views) } ?? "0")
        _likesText = State(initialValue: reel.map { String($0.likes) } ?? "0")
        _commentsText = State(initialValue: reel.map { String($0.comments) } ?? "0")
        _notes = State(initialValue: reel?.notes ?? "")
    }

    var body: some View {
        NavigationStack {
            Form {
                Section("Reel") {
                    TextField("Title", text: $title)
                    Picker("Channel", selection: $channel) {
                        ForEach(Channel.allCases) { channel in
                            Text(channel.rawValue).tag(channel)
                        }
                    }
                    Picker("Status", selection: $status) {
                        ForEach(ReelStatus.allCases) { status in
                            Text(status.rawValue).tag(status)
                        }
                    }
                    TextField("Schedule (jaise: Aaj 9:00 PM IST)", text: $scheduleText)
                }

                Section("Performance") {
                    HStack {
                        Text("Views")
                        Spacer()
                        TextField("0", text: $viewsText)
                            .keyboardType(.numberPad)
                            .multilineTextAlignment(.trailing)
                            .frame(width: 110)
                    }
                    HStack {
                        Text("Likes")
                        Spacer()
                        TextField("0", text: $likesText)
                            .keyboardType(.numberPad)
                            .multilineTextAlignment(.trailing)
                            .frame(width: 110)
                    }
                    HStack {
                        Text("Comments")
                        Spacer()
                        TextField("0", text: $commentsText)
                            .keyboardType(.numberPad)
                            .multilineTextAlignment(.trailing)
                            .frame(width: 110)
                    }
                }

                Section("Notes") {
                    TextField("Notes", text: $notes, axis: .vertical)
                        .lineLimit(3...6)
                }

                if reel != nil, onDelete != nil {
                    Section {
                        Button("Reel delete karo", role: .destructive) {
                            showingDeleteConfirm = true
                        }
                    }
                }
            }
            .navigationTitle(reel == nil ? "Naya Reel" : "Reel Edit Karo")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
                ToolbarItem(placement: .confirmationAction) {
                    Button("Save") { save() }
                        .disabled(title.trimmingCharacters(in: .whitespaces).isEmpty)
                }
            }
            .confirmationDialog(
                "Ye reel delete kar dun?",
                isPresented: $showingDeleteConfirm,
                titleVisibility: .visible
            ) {
                Button("Delete karo", role: .destructive) {
                    onDelete?()
                    dismiss()
                }
                Button("Cancel", role: .cancel) {}
            }
        }
    }

    private func save() {
        let saved = Reel(
            id: reel?.id ?? UUID(),
            title: title.trimmingCharacters(in: .whitespacesAndNewlines),
            channel: channel,
            status: status,
            scheduleText: scheduleText.trimmingCharacters(in: .whitespacesAndNewlines),
            views: Int(viewsText) ?? 0,
            likes: Int(likesText) ?? 0,
            comments: Int(commentsText) ?? 0,
            notes: notes,
            createdAt: reel?.createdAt ?? Date()
        )
        onSave(saved)
        dismiss()
    }
}

// MARK: - Stats

struct StatsView: View {
    @EnvironmentObject private var store: ReelStore

    private var totalViews: Int { store.reels.reduce(0) { $0 + $1.views } }
    private var totalLikes: Int { store.reels.reduce(0) { $0 + $1.likes } }
    private var totalComments: Int { store.reels.reduce(0) { $0 + $1.comments } }
    private var bestReel: Reel? { store.reels.max { $0.views < $1.views } }

    var body: some View {
        NavigationStack {
            List {
                Section("Total") {
                    statRow("Total reels", value: store.reels.count)
                    statRow("Total views", value: totalViews)
                    statRow("Total likes", value: totalLikes)
                    statRow("Total comments", value: totalComments)
                }

                if let best = bestReel, best.views > 0 {
                    Section("Sabse best reel") {
                        VStack(alignment: .leading, spacing: 4) {
                            Text(best.title)
                                .font(.headline)
                            Text("\(best.channel.rawValue) • \(best.views) views")
                                .font(.caption)
                                .foregroundStyle(.secondary)
                        }
                        .padding(.vertical, 2)
                    }
                }

                Section("Channel-wise") {
                    ForEach(Channel.allCases) { channel in
                        let channelReels = store.reels.filter { $0.channel == channel }
                        let channelViews = channelReels.reduce(0) { $0 + $1.views }
                        VStack(alignment: .leading, spacing: 4) {
                            HStack {
                                Text(channel.rawValue)
                                Spacer()
                                Text("\(channelViews) views")
                                    .foregroundStyle(.secondary)
                            }
                            Text("\(channelReels.count) reels • \(channelReels.filter { $0.status == .posted }.count) posted • \(channelReels.filter { $0.status == .videoReady }.count) ready")
                                .font(.caption)
                                .foregroundStyle(.secondary)
                            if totalViews > 0 {
                                ProgressView(value: Double(channelViews), total: Double(totalViews))
                            }
                        }
                        .padding(.vertical, 2)
                    }
                }

                Section("Status-wise") {
                    ForEach(ReelStatus.allCases) { status in
                        statRow(status.rawValue, value: store.reels.filter { $0.status == status }.count)
                    }
                }
            }
            .navigationTitle("Stats")
        }
    }

    private func statRow(_ label: String, value: Int) -> some View {
        HStack {
            Text(label)
            Spacer()
            Text("\(value)")
                .foregroundStyle(.secondary)
        }
    }
}
