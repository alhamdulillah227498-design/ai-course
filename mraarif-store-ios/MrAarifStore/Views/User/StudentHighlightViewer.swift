import SwiftUI
import AVKit

// Android highlights/stories reel viewer ka basic SwiftUI version:
// fullscreen paging swipe, like toggle, view count increment.
// Video: direct mp4/hls AVPlayer se, warna external link button.

struct StudentHighlightViewer: View {
    let highlights: [HighlightItem]
    let startId: String

    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss
    @State private var selection: String = ""

    var body: some View {
        NavigationStack {
            TabView(selection: $selection) {
                ForEach(highlights) { item in
                    StudentHighlightPage(item: item)
                        .tag(item.id)
                }
            }
            .tabViewStyle(.page(indexDisplayMode: .never))
            .background(Color.black)
            .navigationTitle("Highlights & Stories")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Band karo") { dismiss() }
                }
            }
            .onAppear {
                selection = startId
            }
        }
    }
}

struct StudentHighlightPage: View {
    let item: HighlightItem

    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.openURL) private var openURL
    @State private var isLiked = false
    @State private var likesCount: Int64 = 0
    @State private var player: AVPlayer?

    var body: some View {
        ZStack(alignment: .bottomLeading) {
            mediaSection
                .frame(maxWidth: .infinity, maxHeight: .infinity)

            VStack(alignment: .leading, spacing: 8) {
                if !item.title.isEmpty {
                    Text(item.title)
                        .font(.headline)
                        .foregroundStyle(.white)
                }
                Text("\(StudentFormat.compactCount(item.viewsCount)) views • \(StudentFormat.compactCount(likesCount)) likes")
                    .font(.caption)
                    .foregroundStyle(.white.opacity(0.85))
                HStack(spacing: 16) {
                    Button {
                        toggleLike()
                    } label: {
                        Label("\(likesCount)",
                              systemImage: isLiked ? "heart.fill" : "heart")
                            .font(.subheadline.bold())
                            .foregroundStyle(isLiked ? AppTheme.accentCoral : .white)
                    }
                    if item.isVideo && !StudentFormat.isDirectVideo(item.mediaUrl),
                       let url = StudentFormat.url(item.mediaUrl) {
                        Button {
                            openURL(url)
                        } label: {
                            Label("Watch Now", systemImage: "play.fill")
                                .font(.subheadline.bold())
                                .foregroundStyle(.white)
                        }
                    }
                }
            }
            .padding(20)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(
                LinearGradient(colors: [.clear, .black.opacity(0.75)],
                               startPoint: .top, endPoint: .bottom)
            )
        }
        .onAppear {
            isLiked = StudentLocalStore.likedHighlightIds().contains(item.id)
            likesCount = item.likesCount
            Task {
                await repository.studentIncrementHighlightViews(item)
            }
        }
        .onDisappear {
            player?.pause()
        }
    }

    @ViewBuilder
    private var mediaSection: some View {
        if item.isVideo && StudentFormat.isDirectVideo(item.mediaUrl),
           let url = StudentFormat.url(item.mediaUrl) {
            VideoPlayer(player: player)
                .onAppear {
                    if player == nil {
                        player = AVPlayer(url: url)
                        player?.play()
                    }
                }
        } else {
            StudentRemoteImage(
                urlString: item.thumbnailUrl.isEmpty ? item.mediaUrl : item.thumbnailUrl,
                systemFallback: "sparkles",
                contentMode: .fill
            )
            .clipped()
        }
    }

    private func toggleLike() {
        let nowLiked = StudentLocalStore.toggleLikedHighlight(item.id)
        isLiked = nowLiked
        likesCount = max(0, likesCount + (nowLiked ? 1 : -1))
        Task {
            await repository.studentIncrementHighlightLikes(
                item, delta: nowLiked ? 1 : -1
            )
        }
    }
}
