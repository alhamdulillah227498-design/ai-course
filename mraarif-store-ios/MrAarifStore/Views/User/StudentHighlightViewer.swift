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
    @State private var selection: String

    init(highlights: [HighlightItem], startId: String) {
        self.highlights = highlights
        self.startId = startId
        // Pehle selection onAppear me set hota tha — pehli highlight
        // ek pal dikh kar jump hoti thi. Ab seedha tapped wali khulti hai.
        _selection = State(initialValue: startId)
    }

    var body: some View {
        ZStack(alignment: .topLeading) {
            // Size GeometryReader se (UIScreen.main.bounds nahi):
            // fullScreenCover ke asal size ke hisaab se page banta hai,
            // photo offset/kata nahi lagta.
            GeometryReader { geo in
                TabView(selection: $selection) {
                    ForEach(highlights) { item in
                        StudentHighlightPage(item: item)
                            .tag(item.id)
                            .rotationEffect(.degrees(-90))
                            .frame(width: geo.size.height,
                                   height: geo.size.width)
                    }
                }
                .frame(width: geo.size.height, height: geo.size.width)
                .rotationEffect(.degrees(90), anchor: .topLeading)
                .offset(x: geo.size.width)
                .tabViewStyle(.page(indexDisplayMode: .never))
                .background(Color.black)
            }
            .ignoresSafeArea()

            // Close button safe area ke andar rehta hai (pehle pura
            // ZStack ignoresSafeArea tha, X notch ke neeche chala
            // jata tha aur tap miss hota tha).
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
                .frame(width: 48, height: 48)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Close")
            .padding(.leading, 12)
            .padding(.top, 8)
            .zIndex(1)
        }
        .background(Color.black.ignoresSafeArea())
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
            // Media ko page ka exact size milta hai; bina fixed frame
            // ke aspectFill/Fit image page se bahar phailti thi aur
            // photo kata/stretched lagta tha.
            GeometryReader { geo in
                mediaSection(size: geo.size)
                    .frame(width: geo.size.width,
                           height: geo.size.height)
                    .clipped()
            }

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
    private func mediaSection(size: CGSize) -> some View {
        if item.isVideo && StudentFormat.isDirectVideo(item.mediaUrl),
           let url = StudentFormat.url(item.mediaUrl) {
            VideoPlayer(player: player)
                .frame(width: size.width, height: size.height)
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
                    .frame(width: size.width, height: size.height)
                    .clipped()
                    Image(systemName: "play.circle.fill")
                        .font(.system(size: 64))
                        .foregroundStyle(.white.opacity(0.9))
                }
                .frame(width: size.width, height: size.height)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
        } else {
            // Android viewer: mediaUrl pehle (thumbnail nahi) aur
            // ContentScale.Fit — puri photo dikhti hai, katti nahi,
            // stretch bhi nahi hoti; khali jagah black rehti hai.
            // Pehle yahan thumbnail + .fill tha, isliye photo kata
            // hua aur low-quality lagta tha.
            StudentRemoteImage(
                urlString: item.mediaUrl.isEmpty
                    ? item.thumbnailUrl : item.mediaUrl,
                systemFallback: "sparkles",
                contentMode: .fit
            )
            .frame(width: size.width, height: size.height)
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
