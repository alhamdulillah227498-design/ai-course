import SwiftUI
import AVKit

// Android highlight viewer (audit §3.9-§3.10): fullscreen black, media
// full-bleed, top/bottom gradients, bottom-left title + views,
// bottom-right vertical like/views actions, top-left close X circle.
// Vertical swipe reel style, like tap toggle, view count increment.

struct StudentHighlightViewer: View {
    let highlights: [HighlightItem]
    let startId: String

    @Environment(\.dismiss) private var dismiss
    @State private var selection: String = ""

    var body: some View {
        ZStack(alignment: .topLeading) {
            TabView(selection: $selection) {
                ForEach(highlights) { item in
                    StudentHighlightPage(item: item)
                        .tag(item.id)
                        .rotationEffect(.degrees(-90))
                        .frame(
                            width: UIScreen.main.bounds.height,
                            height: UIScreen.main.bounds.width
                        )
                }
            }
            .frame(
                width: UIScreen.main.bounds.height,
                height: UIScreen.main.bounds.width
            )
            .rotationEffect(.degrees(90), anchor: .topLeading)
            .offset(x: UIScreen.main.bounds.width)
            .tabViewStyle(.page(indexDisplayMode: .never))
            .background(Color.black)
            .ignoresSafeArea()

            Button {
                dismiss()
            } label: {
                ZStack {
                    Circle()
                        .fill(Color.black.opacity(0.4))
                        .frame(width: 40, height: 40)
                    Image(systemName: "xmark")
                        .font(.system(size: 20, weight: .bold))
                        .foregroundStyle(.white)
                }
            }
            .buttonStyle(.plain)
            .padding(.leading, 16)
            .padding(.top, 12)
        }
        .background(Color.black)
        .ignoresSafeArea()
        .onAppear {
            selection = startId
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
        ZStack {
            Color.black
            mediaSection
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .clipped()

            VStack(spacing: 0) {
                LinearGradient(
                    colors: [.black.opacity(0.7), .clear],
                    startPoint: .top, endPoint: .bottom
                )
                .frame(height: 110)
                Spacer()
                LinearGradient(
                    colors: [.clear, .black.opacity(0.9)],
                    startPoint: .top, endPoint: .bottom
                )
                .frame(height: 170)
            }
            .allowsHitTesting(false)

            VStack {
                Spacer()
                HStack(alignment: .bottom, spacing: 16) {
                    VStack(alignment: .leading, spacing: 6) {
                        Text(item.title.isEmpty
                             ? "Creator Highlight" : item.title)
                            .font(.system(size: 16, weight: .bold))
                            .foregroundStyle(.white)
                            .multilineTextAlignment(.leading)
                        HStack(spacing: 5) {
                            Image(systemName: "eye.fill")
                                .font(.system(size: 13))
                            Text("\(item.viewsCount) views")
                                .font(.system(size: 12))
                        }
                        .foregroundStyle(Color(hex: 0xD1D5DB))
                    }
                    Spacer()
                    VStack(spacing: 16) {
                        VStack(spacing: 4) {
                            Button {
                                toggleLike()
                            } label: {
                                ZStack {
                                    Circle()
                                        .fill(Color.black.opacity(0.2))
                                        .frame(width: 52, height: 52)
                                    Image(systemName: isLiked
                                          ? "heart.fill" : "heart")
                                        .font(.system(size: 28))
                                        .foregroundStyle(isLiked
                                                         ? Color(hex: 0xEF4444)
                                                         : .white)
                                }
                            }
                            .buttonStyle(.plain)
                            Text("\(likesCount)")
                                .font(.system(size: 12, weight: .semibold))
                                .foregroundStyle(.white)
                        }
                        VStack(spacing: 4) {
                            ZStack {
                                Circle()
                                    .fill(Color.black.opacity(0.2))
                                    .frame(width: 52, height: 52)
                                Image(systemName: "eye.fill")
                                    .font(.system(size: 24))
                                    .foregroundStyle(.white)
                            }
                            Text("\(item.viewsCount)")
                                .font(.system(size: 12, weight: .semibold))
                                .foregroundStyle(.white)
                        }
                    }
                }
                .padding(.horizontal, 18)
                .padding(.bottom, 28)
            }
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
        } else if item.isVideo, let url = StudentFormat.url(item.mediaUrl) {
            // YouTube/external video: thumbnail par tap = browser player.
            Button {
                openURL(url)
            } label: {
                ZStack {
                    StudentRemoteImage(
                        urlString: item.thumbnailUrl.isEmpty
                            ? item.mediaUrl : item.thumbnailUrl,
                        systemFallback: "sparkles",
                        contentMode: .fill
                    )
                    Image(systemName: "play.circle.fill")
                        .font(.system(size: 64))
                        .foregroundStyle(.white.opacity(0.9))
                }
            }
            .buttonStyle(.plain)
        } else {
            StudentRemoteImage(
                urlString: item.thumbnailUrl.isEmpty
                    ? item.mediaUrl : item.thumbnailUrl,
                systemFallback: "sparkles",
                contentMode: .fill
            )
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
