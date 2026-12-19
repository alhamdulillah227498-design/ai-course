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
    @State private var currentIndex: Int
    @State private var dragOffset: CGFloat = 0

    init(highlights: [HighlightItem], startId: String) {
        self.highlights = highlights
        self.startId = startId
        _currentIndex = State(
            initialValue: highlights.firstIndex { $0.id == startId } ?? 0)
    }

    var body: some View {
        ZStack(alignment: .topLeading) {
            // Rotated TabView hack hata diya: usi se media fit bigadta
            // tha aur title left me ghusa/kata lagta tha. Ab seedha
            // vertical drag paging hai (Android VerticalPager jaisa),
            // har page ko screen ka exact size milta hai.
            GeometryReader { geo in
                ZStack {
                    Color.black
                    ForEach(Array(highlights.enumerated()), id: \.element.id) { index, item in
                        if abs(index - currentIndex) <= 1 {
                            StudentHighlightPage(
                                item: item,
                                isActive: index == currentIndex)
                                .frame(width: geo.size.width,
                                       height: geo.size.height)
                                .offset(y: CGFloat(index - currentIndex)
                                        * geo.size.height + dragOffset)
                        }
                    }
                }
                .frame(width: geo.size.width, height: geo.size.height)
                .clipped()
                .contentShape(Rectangle())
                .gesture(
                    DragGesture(minimumDistance: 24)
                        .onChanged { value in
                            dragOffset = value.translation.height
                        }
                        .onEnded { value in
                            let threshold: CGFloat = 70
                            withAnimation(.easeOut(duration: 0.25)) {
                                if value.translation.height < -threshold,
                                   currentIndex < highlights.count - 1 {
                                    currentIndex += 1
                                } else if value.translation.height > threshold,
                                          currentIndex > 0 {
                                    currentIndex -= 1
                                }
                                dragOffset = 0
                            }
                        }
                )
            }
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
    var isActive: Bool = true

    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.openURL) private var openURL
    @State private var isLiked = false
    @State private var likesCount: Int64 = 0
    @State private var viewsCount: Int64 = 0
    @State private var countedView = false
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
                            .lineLimit(2)
                            .truncationMode(.tail)
                            .multilineTextAlignment(.leading)
                            .frame(maxWidth: .infinity,
                                   alignment: .leading)
                        HStack(spacing: 5) {
                            Image(systemName: "eye.fill")
                                .font(.system(size: 13))
                            Text("\(viewsCount) views")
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
                            Text("\(viewsCount)")
                                .font(.system(size: 12, weight: .semibold))
                                .foregroundStyle(.white)
                        }
                    }
                }
                .padding(.leading, 18)
                .padding(.trailing, 16)
                .padding(.bottom, 28)
            }
        }
        .onAppear {
            // Counts repository ke fresh server count se lo (viewer ko
            // mila snapshot purana ho sakta hai).
            let live = repository.highlights.first { $0.id == item.id }
            isLiked = StudentLocalStore.likedHighlightIds().contains(item.id)
            likesCount = live?.likesCount ?? item.likesCount
            viewsCount = live?.viewsCount ?? item.viewsCount
            // Sirf active page ka view count ho — bagal wale pages bhi
            // render hote hain, unka view ginna galat tha.
            if isActive { countView() }
        }
        .onDisappear {
            player?.pause()
        }
        .onChange(of: isActive) { active in
            if active {
                player?.play()
                countView()
            } else {
                player?.pause()
                // Wapas is page par aane par Android pager ki tarah
                // view phir gina jayega.
                countedView = false
            }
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
                        contentMode: .fit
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

    /// Active page ka view shared Supabase counter me +1.
    private func countView() {
        guard !countedView else { return }
        countedView = true
        viewsCount += 1
        Task {
            if let serverCount = await repository
                .incrementHighlightViews(id: item.id) {
                viewsCount = serverCount
            }
        }
    }

    private func toggleLike() {
        let nowLiked = StudentLocalStore.toggleLikedHighlight(item.id)
        isLiked = nowLiked
        let delta: Int64 = nowLiked ? 1 : -1
        likesCount = max(0, likesCount + delta)
        Task {
            if let serverCount = await repository
                .adjustHighlightLikes(id: item.id, delta: delta) {
                likesCount = serverCount
            }
        }
    }
}
