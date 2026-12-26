import SwiftUI
import AVKit
import WebKit

// Home tab (Android StudentHomeTab order): headline banner (admin ON) ->
// quiz banner -> live banner (live ho to) -> Highlights -> Prompt & Posts
// -> Apps -> Featured Video (admin ON) -> Courses -> Software -> footline
// (admin ON). Sections empty ho tab bhi header + empty text dikhta hai
// (audit §2.5); Promotions home par render nahi hote (§2.2).

struct HomeView: View {
    @EnvironmentObject private var repository: StoreRepository
    /// Shell (ContentView) header search query — Home ka apna header/
    /// search field nahi hai, duplicate hota (integration fix).
    @Environment(\.studentShellSearch) private var shellSearch: String

    @State private var selectedHighlight: HighlightItem?
    @State private var featuredInlinePlaying = false
    @State private var featuredPlayer: AVPlayer?
    /// Jis URL ke liye inline player chala tha — admin URL badle to
    /// purana player reset ho, galat video na chalta rahe.
    @State private var featuredPlayingUrl = ""
    @State private var featuredPausedByScroll = false
    @StateObject private var featuredWebController =
        FeaturedWebPlayerController()

    private var settings: AppSettings { repository.appSettings }

    /// Search results me dikhne wala query (shell header se).
    private var searchText: String { shellSearch }

    private var isSearching: Bool {
        !shellSearch.trimmingCharacters(in: .whitespaces).isEmpty
    }

    private var sortedHighlights: [HighlightItem] {
        repository.highlights.sorted { $0.timestamp > $1.timestamp }
    }

    /// Sirf admin-selected featured courses; ids empty = koi course nahi (§2.12).
    private var homeCourses: [Course] {
        settings.featuredCourseIds.compactMap { id in
            repository.courses.first { $0.id == id }
        }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 0) {
                    // Header (avatar/Hi/theme/search/bell) shell
                    // ContentView deta hai — yahan duplicate nahi.
                    if isSearching {
                        searchResultsSection
                            .padding(.top, 16)
                    } else {
                        homeSections
                    }
                }
                .padding(.bottom, 100)
            }
            .background(AppTheme.background)
            // Pehla section shell header ke neeche se shuru ho —
            // inset yahin andar lagta hai, bahar wala safeAreaInset
            // NavigationStack ke andar pahunchta nahi tha.
            .studentShellHeaderInset()
            // Shell header hi Home ka header hai; system nav bar hide
            // (warna do nav bar). Pushed screens apna ek custom back
            // dikhati hain, edge swipe-back enabler se chalu rehta hai.
            .toolbar(.hidden, for: .navigationBar)
            .background(StudentSwipeBackEnabler())
            .refreshable {
                await repository.refresh()
            }
            // Sheet nahi, fullScreenCover: viewer Android dialog ki
            // tarah pura screen leta hai, photo sahi fit hoti hai
            // (sheet ke inset size me photo kata/offset lagta tha).
            .fullScreenCover(item: $selectedHighlight) { item in
                StudentHighlightViewer(highlights: sortedHighlights,
                                       startId: item.id)
            }
        }
        .studentTheme()
    }

    // MARK: - Home sections (Android order + per-section top padding §2.6)

    @ViewBuilder
    private var homeSections: some View {
        if settings.showHomepageHeadline
            && (!settings.homepageHeadline.isEmpty
                || !settings.homepageSubtitle.isEmpty) {
            headlineBanner
        }
        quizBanner
        if repository.liveSession.isLive {
            liveBanner
        }
        highlightsSection
            .padding(.top, 16)
        promptPostsSection
            .padding(.top, 18)
        appsSection
            .padding(.top, 20)
        if settings.showFeaturedVideo && !settings.featuredVideoUrl.isEmpty {
            featuredVideoSection
                .padding(.top, 22)
        }
        coursesSection
            .padding(.top, 22)
        softwareSection
            .padding(.top, 22)
        if settings.showHomepageFootline
            && (!settings.homepageFootline.isEmpty
                || !settings.homepageFootSubtitle.isEmpty) {
            footlineSection
        }
    }

    private func emptyText(_ text: String, size: CGFloat = 13) -> some View {
        Text(text)
            .font(.system(size: size))
            .foregroundStyle(AppTheme.textSecondary)
            .padding(.horizontal, 18)
            .padding(.vertical, 12)
    }

    // Audit §2.1: lavender gradient, dark text, radius 20.
    private var headlineBanner: some View {
        VStack(alignment: .leading, spacing: 4) {
            if !settings.homepageHeadline.isEmpty {
                Text(settings.homepageHeadline)
                    .font(.system(size: 19, weight: .heavy))
                    .foregroundStyle(StudentAndroidUI.indigoDarkText)
            }
            if !settings.homepageSubtitle.isEmpty {
                Text(settings.homepageSubtitle)
                    .font(.system(size: 13, weight: .medium))
                    .foregroundStyle(Color(hex: 0x6D28D9))
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(.horizontal, 18)
        .padding(.vertical, 16)
        .background(
            LinearGradient(
                colors: [StudentAndroidUI.lavenderBg.opacity(0.7),
                         Color(hex: 0xF8FAFC)],
                startPoint: .topLeading, endPoint: .bottomTrailing
            )
        )
        .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 20, style: .continuous)
                .stroke(StudentAndroidUI.slateBorder, lineWidth: 1)
        )
        .padding(.horizontal, 18)
        .padding(.vertical, 6)
    }

    // Audit §2.3.
    private var quizBanner: some View {
        NavigationLink {
            CreatorQuizView()
        } label: {
            VStack(alignment: .leading, spacing: 10) {
                HStack(spacing: 12) {
                    ZStack {
                        Circle()
                            .fill(LinearGradient(
                                colors: [StudentAndroidUI.violet,
                                         Color(hex: 0x9333EA)],
                                startPoint: .topLeading,
                                endPoint: .bottomTrailing))
                            .frame(width: 46, height: 46)
                        Image(systemName: "lightbulb.fill")
                            .font(.system(size: 26))
                            .foregroundStyle(.white)
                    }
                    VStack(alignment: .leading, spacing: 2) {
                        Text(settings.quizTitle.isEmpty
                             ? "Daily Creator Quiz" : settings.quizTitle)
                            .font(.system(size: 17, weight: .heavy))
                            .foregroundStyle(StudentAndroidUI.indigoDarkText)
                            .lineLimit(1)
                            .multilineTextAlignment(.leading)
                        Text(settings.quizSubtitle.isEmpty
                             ? "YouTube & Facebook Mastery" : settings.quizSubtitle)
                            .font(.system(size: 12, weight: .semibold))
                            .foregroundStyle(StudentAndroidUI.violet)
                            .lineLimit(1)
                    }
                    Spacer()
                    HStack(spacing: 4) {
                        Image(systemName: "play.fill")
                            .font(.system(size: 12, weight: .bold))
                        Text("Play")
                            .font(.system(size: 13, weight: .bold))
                    }
                    .foregroundStyle(.white)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 7)
                    .background(StudentAndroidUI.violet)
                    .clipShape(Capsule())
                }
                Text(settings.quizDescription.isEmpty
                     ? "Play interactive bilingual creator quizzes, master viral algorithms, and earn points on your profile!"
                     : settings.quizDescription)
                    .font(.system(size: 12))
                    .foregroundStyle(Color(hex: 0x475569))
                    .lineSpacing(6)
                    .multilineTextAlignment(.leading)
            }
            .padding(18)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(
                LinearGradient(
                    colors: [StudentAndroidUI.lavenderBg,
                             Color(hex: 0xF3E8FF), .white],
                    startPoint: .topLeading, endPoint: .bottomTrailing
                )
            )
            .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 22, style: .continuous)
                    .stroke(StudentAndroidUI.slateBorder, lineWidth: 1)
            )
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 18)
        .padding(.vertical, 8)
    }

    // Audit §2.4: surface card, coral border, price nahi.
    private var liveBanner: some View {
        let live = repository.liveSession
        return HStack(spacing: 10) {
            Circle()
                .fill(AppTheme.accentCoral)
                .frame(width: 10, height: 10)
            VStack(alignment: .leading, spacing: 2) {
                Text("🔴 LIVE WORKSHOP NOW")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                Text(live.description.isEmpty
                     ? "Join Live Learning Stream" : live.description)
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(1)
            }
            Spacer()
            if let url = StudentFormat.url(live.link) {
                Link(destination: url) {
                    Text("Join")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 6)
                        .background(AppTheme.accentCoral)
                        .clipShape(RoundedRectangle(cornerRadius: 10,
                                                    style: .continuous))
                }
            }
        }
        .padding(14)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(AppTheme.accentCoral, lineWidth: 1.5)
        )
        .padding(.horizontal, 18)
        .padding(.vertical, 6)
    }

    private var highlightsSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            StudentAndroidSectionHeader(
                title: "Highlights",
                badgeText: "Stories",
                badgeBg: Color(hex: 0xFCE7F3),
                badgeFg: Color(hex: 0xDB2777),
                allDestination: AnyView(StudentAllHighlightsView())
            )
            .padding(.horizontal, 18)
            if sortedHighlights.isEmpty {
                emptyText("No highlights added yet.", size: 12)
            } else {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 10) {
                        ForEach(sortedHighlights) { item in
                            Button {
                                selectedHighlight = item
                            } label: {
                                HomeHighlightCard(item: item)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 18)
                }
            }
        }
    }

    private var promptPostsSection: some View {
        NavigationLink {
            StudentPromptPostsListView()
        } label: {
            StudentAndroidPromptRow()
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 18)
    }

    private var appsSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            StudentAndroidSectionHeader(
                title: "Apps",
                allDestination: AnyView(StudentAppsListView(isSoftware: false))
            )
            .padding(.horizontal, 18)
            if repository.storeApps.isEmpty {
                emptyText("No apps available right now.")
            } else {
                // Pehle 8 apps, software filter nahi (audit §2.9).
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 12) {
                        ForEach(Array(repository.storeApps.prefix(8))) { app in
                            NavigationLink {
                                StudentAppDetailView(app: app)
                            } label: {
                                StudentAndroidAppCard(app: app, compact: true,
                                                      width: 155)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 18)
                }
            }
        }
    }

    // Audit §2.11: Admin Pick badge, 180 thumb, coral play, inline play.
    // Tap = wahi card me video chal padta hai (Android
    // isPlayingHomeFeaturedVideo jaisa): direct mp4/m3u8 AVPlayer se,
    // YouTube/Vimeo/Drive/archive embed WKWebView se — koi new page,
    // sheet ya "Watch Now" step nahi, chahe URL kisi bhi type ka ho.
    private var featuredVideoSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            StudentAndroidSectionHeader(
                title: "Featured Video",
                badgeText: "Admin Pick",
                badgeBg: StudentAndroidUI.lavenderBg,
                badgeFg: AppTheme.brandPrimary,
                badgeFontSize: 11
            )
            .padding(.horizontal, 18)
            VStack(alignment: .leading, spacing: 0) {
                ZStack {
                    Color(hex: 0x0F172A)
                    if featuredInlinePlaying {
                        featuredInlinePlayer
                    } else {
                        StudentRemoteImage(
                            urlString: featuredThumbnailUrl,
                            systemFallback: "play.rectangle.fill"
                        )
                        // Pura thumbnail tappable (Android clickable
                        // box jaisa), sirf play circle nahi.
                        Button {
                            startFeaturedVideo()
                        } label: {
                            ZStack {
                                Circle()
                                    .fill(AppTheme.accentCoral)
                                    .frame(width: 56, height: 56)
                                Image(systemName: "play.fill")
                                    .font(.system(size: 32))
                                    .foregroundStyle(.white)
                            }
                            .frame(maxWidth: .infinity,
                                   maxHeight: .infinity)
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                    }
                }
                .frame(height: 180)
                .frame(maxWidth: .infinity)
                .clipped()
                VStack(alignment: .leading, spacing: 4) {
                    Text(settings.featuredVideoTitle.isEmpty
                         ? "Creator Masterclass: Viral Content & Editing"
                         : settings.featuredVideoTitle)
                        .font(.system(size: 15, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                        .multilineTextAlignment(.leading)
                    Text(settings.featuredVideoDesc.isEmpty
                         ? "Official featured video added by admin • Tap to watch now"
                         : settings.featuredVideoDesc)
                        .font(.system(size: 12))
                        .foregroundStyle(AppTheme.textSecondary)
                        .multilineTextAlignment(.leading)
                }
                .padding(14)
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .background(AppTheme.surface)
            .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
            .shadow(color: .black.opacity(0.08), radius: 8, x: 0, y: 2)
            .padding(.horizontal, 18)
        }
        // Card screen se bahar scroll ho jaye to pause — homepage
        // par peeche se awaaz na aati rahe. Wapas aane par
        // auto-resume nahi, user controls se khud play karega.
        .background(
            GeometryReader { geo in
                Color.clear
                    .onChange(of: geo.frame(in: .global).midY) { midY in
                        handleFeaturedVisibility(midY: midY)
                    }
            }
        )
        .onDisappear {
            // Featured video me PiP band hai: tab/section badalne
            // par EpisodeVideoPlayerView ka onDisappear use pause
            // kar deta hai. Embed ko yahi se pause karo.
            featuredWebController.pause()
        }
        .onChange(of: settings.featuredVideoUrl) { newUrl in
            // Admin ne URL badla: purana inline player band karke
            // thumbnail par wapas, naya video tap par chalega.
            if featuredInlinePlaying && newUrl != featuredPlayingUrl {
                featuredInlinePlaying = false
                featuredPlayer?.pause()
                featuredPlayer = nil
                featuredWebController.pause()
            }
        }
    }

    /// Inline player: direct file course episode wala hi player
    /// (EpisodeVideoPlayerView — wahi play/pause, ±10s buttons,
    /// double-tap seek, long-press 2x, seek bar/time, fullscreen
    /// controls), lekin PiP band hai (user ki requirement) aur
    /// screenshot restriction bhi OFF hai kyunki woh sirf course
    /// episode ke liye hai. Baaki sab embed
    /// WKWebView (YouTube ke apne controls — play/pause, seek bar,
    /// fullscreen).
    @ViewBuilder
    private var featuredInlinePlayer: some View {
        if StudentFormat.isDirectVideo(settings.featuredVideoUrl) {
            if let featuredPlayer {
                EpisodeVideoPlayerView(player: featuredPlayer,
                                       protectContent: false,
                                       allowsPiP: false)
            } else {
                Color.black
                    .overlay(ProgressView().tint(.white))
            }
        } else if let embed = FeaturedVideoEmbed.resolve(
            settings.featuredVideoUrl) {
            FeaturedInlineWebPlayer(embed: embed,
                                    controller: featuredWebController)
        } else {
            // URL parse hi nahi hua (startFeaturedVideo aise me
            // inline on karta hi nahi) — phir bhi khali black card
            // na rahe, play button se retry mile.
            Button {
                startFeaturedVideo()
            } label: {
                Image(systemName: "play.circle.fill")
                    .font(.system(size: 56))
                    .foregroundStyle(AppTheme.accentCoral)
            }
            .buttonStyle(.plain)
        }
    }

    /// Admin thumbnail na diya ho to YouTube video ki apni
    /// thumbnail dikhao, khali fallback icon nahi.
    private var featuredThumbnailUrl: String {
        if !settings.featuredVideoThumbnail.isEmpty {
            return settings.featuredVideoThumbnail
        }
        if let id = FeaturedVideoEmbed.youTubeId(settings.featuredVideoUrl) {
            return "https://i.ytimg.com/vi/\(id)/hqdefault.jpg"
        }
        return ""
    }

    private func startFeaturedVideo() {
        let rawUrl = settings.featuredVideoUrl
        // Sound: silent switch ON ho tab bhi awaaz aaye (.playback).
        AudioSessionManager.activatePlayback()
        featuredPausedByScroll = false
        if StudentFormat.isDirectVideo(rawUrl),
           let url = StudentFormat.url(rawUrl) {
            if featuredPlayer == nil || featuredPlayingUrl != rawUrl {
                let player = AVPlayer(url: url)
                player.isMuted = false
                player.volume = 1.0
                featuredPlayer = player
            }
            featuredPlayingUrl = rawUrl
            featuredInlinePlaying = true
            featuredPlayer?.play()
        } else if FeaturedVideoEmbed.resolve(rawUrl) != nil {
            featuredPlayingUrl = rawUrl
            featuredInlinePlaying = true
            // Embed autoplay=1 ke saath load hota hai aur tap hi
            // user gesture hai — sound ke saath wahi card me
            // chal padega, dusra tap nahi lagega.
        }
    }

    private func pauseFeaturedVideo() {
        featuredPlayer?.pause()
        featuredWebController.pause()
    }

    private func handleFeaturedVisibility(midY: CGFloat) {
        guard featuredInlinePlaying else { return }
        let offScreen = midY < 0
            || midY > UIScreen.main.bounds.height
        if offScreen && !featuredPausedByScroll {
            featuredPausedByScroll = true
            pauseFeaturedVideo()
        } else if !offScreen {
            featuredPausedByScroll = false
        }
    }

    private var coursesSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            StudentAndroidSectionHeader(
                title: "Courses",
                allDestination: AnyView(StudentCoursesListView())
            )
            .padding(.horizontal, 18)
            if homeCourses.isEmpty {
                emptyText("No courses available right now.")
            } else {
                VStack(spacing: 12) {
                    ForEach(homeCourses) { course in
                        StudentAndroidCourseCard(course: course)
                    }
                }
                .padding(.horizontal, 18)
                .padding(.vertical, 6)
            }
        }
    }

    private var softwareSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            StudentAndroidSectionHeader(
                title: "Software",
                badgeText: "PC Tools",
                badgeBg: Color(hex: 0xE0F2FE),
                badgeFg: Color(hex: 0x0284C7),
                allDestination: AnyView(StudentAppsListView(isSoftware: true))
            )
            .padding(.horizontal, 18)
            if repository.softwareApps.isEmpty {
                emptyText("No software available right now.")
            } else {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 12) {
                        ForEach(repository.softwareApps) { app in
                            NavigationLink {
                                StudentAppDetailView(app: app)
                            } label: {
                                StudentAndroidAppCard(app: app, compact: true,
                                                      width: 155)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 18)
                }
            }
        }
    }

    // Audit §2.14.
    private var footlineSection: some View {
        VStack(spacing: 5) {
            Divider()
            if !settings.homepageFootline.isEmpty {
                Text(settings.homepageFootline)
                    .font(.system(size: 15, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .multilineTextAlignment(.center)
                    .padding(.top, 26)
            }
            if !settings.homepageFootSubtitle.isEmpty {
                Text(settings.homepageFootSubtitle)
                    .font(.system(size: 12))
                    .foregroundStyle(AppTheme.textSecondary)
                    .multilineTextAlignment(.center)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.horizontal, 20)
        .padding(.bottom, 12)
    }

    // MARK: - Unified search (audit §3.1-§3.7)

    private var query: String {
        searchText.trimmingCharacters(in: .whitespaces).lowercased()
    }

    private var matchedCourses: [Course] {
        repository.courses.filter {
            $0.title.lowercased().contains(query)
                || $0.categoryName.lowercased().contains(query)
        }
    }

    private var matchedEpisodes: [(course: Course, episode: CourseEpisode)] {
        repository.courses.flatMap { course in
            course.episodes
                .filter { $0.title.lowercased().contains(query) }
                .map { (course: course, episode: $0) }
        }
    }

    private var matchedApps: [StoreApp] {
        repository.storeApps.filter {
            $0.title.lowercased().contains(query)
                || $0.category.lowercased().contains(query)
        }
    }

    private var matchedPosts: [PromptPost] {
        repository.promptPosts.filter {
            $0.title.lowercased().contains(query)
        }
    }

    private var matchedHighlights: [HighlightItem] {
        repository.highlights.filter {
            $0.title.lowercased().contains(query)
        }
    }

    @ViewBuilder
    private var searchResultsSection: some View {
        let total = matchedCourses.count + matchedEpisodes.count
            + matchedApps.count + matchedPosts.count + matchedHighlights.count
        VStack(alignment: .leading, spacing: 16) {
            HStack {
                Text("Results for '\(searchText)'")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                Spacer()
                Text("\(total) Found")
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            .padding(.horizontal, 18)

            if total == 0 {
                Text("No results matched '\(searchText)'")
                    .font(.system(size: 14))
                    .foregroundStyle(AppTheme.textSecondary)
                    .frame(maxWidth: .infinity)
                    .multilineTextAlignment(.center)
                    .padding(.vertical, 24)
            }

            if !matchedCourses.isEmpty {
                searchGroupTitle("🎓 Courses (\(matchedCourses.count))")
                VStack(spacing: 12) {
                    ForEach(matchedCourses) { course in
                        StudentAndroidCourseCard(course: course)
                    }
                }
                .padding(.horizontal, 18)
            }

            if !matchedEpisodes.isEmpty {
                searchGroupTitle("🎬 Course Episodes (\(matchedEpisodes.count))")
                VStack(spacing: 12) {
                    ForEach(Array(matchedEpisodes.prefix(20)),
                            id: \.episode.id) { match in
                        NavigationLink {
                            StudentCourseDetailView(course: match.course)
                        } label: {
                            episodeResultRow(match)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 18)
            }

            if !matchedApps.isEmpty {
                searchGroupTitle("📱 Apps & Software (\(matchedApps.count))")
                LazyVGrid(
                    columns: [GridItem(.flexible(), spacing: 14),
                              GridItem(.flexible(), spacing: 14)],
                    spacing: 14
                ) {
                    ForEach(matchedApps) { app in
                        NavigationLink {
                            StudentAppDetailView(app: app)
                        } label: {
                            StudentAndroidAppCard(app: app)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 18)
            }

            if !matchedPosts.isEmpty {
                NavigationLink {
                    StudentPromptPostsListView()
                } label: {
                    StudentAndroidPromptRow()
                }
                .buttonStyle(.plain)
                .padding(.horizontal, 18)
            }

            if !matchedHighlights.isEmpty {
                searchGroupTitle("✨ Highlights & Stories (\(matchedHighlights.count))")
                VStack(spacing: 10) {
                    ForEach(matchedHighlights) { item in
                        Button {
                            selectedHighlight = item
                        } label: {
                            highlightResultRow(item)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 18)
            }
        }
    }

    private func searchGroupTitle(_ title: String) -> some View {
        Text(title)
            .font(.system(size: 15, weight: .bold))
            .foregroundStyle(AppTheme.textPrimary)
            .padding(.horizontal, 18)
            .padding(.vertical, 8)
    }

    // Audit §3.5.
    private func episodeResultRow(
        _ match: (course: Course, episode: CourseEpisode)
    ) -> some View {
        HStack(spacing: 12) {
            ZStack {
                RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .fill(StudentAndroidUI.lavenderBg)
                    .frame(width: 44, height: 44)
                Image(systemName: "play.circle.fill")
                    .font(.system(size: 28))
                    .foregroundStyle(AppTheme.brandPrimary)
            }
            VStack(alignment: .leading, spacing: 3) {
                Text(match.episode.title)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .multilineTextAlignment(.leading)
                HStack(spacing: 5) {
                    Text(match.course.title)
                        .font(.system(size: 10))
                        .foregroundStyle(AppTheme.textSecondary)
                        .lineLimit(1)
                        .padding(.horizontal, 6)
                        .padding(.vertical, 2)
                        .background(Color(hex: 0xF1F5F9))
                        .clipShape(RoundedRectangle(cornerRadius: 4,
                                                    style: .continuous))
                    if !match.episode.duration.isEmpty {
                        Text("• \(match.episode.duration)")
                            .font(.system(size: 11))
                            .foregroundStyle(AppTheme.textSecondary)
                    }
                }
            }
            Spacer()
            Text("Watch Now")
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(.white)
                .padding(.horizontal, 12)
                .padding(.vertical, 5)
                .background(StudentAndroidUI.violet)
                .clipShape(RoundedRectangle(cornerRadius: 12,
                                            style: .continuous))
        }
        .padding(12)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .stroke(StudentAndroidUI.slateBorder, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }

    // Audit §3.7.
    private func highlightResultRow(_ item: HighlightItem) -> some View {
        HStack(spacing: 12) {
            ZStack {
                RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .fill(StudentAndroidUI.lavenderBg)
                    .frame(width: 44, height: 44)
                Image(systemName: item.isVideo ? "play.fill" : "camera.fill")
                    .font(.system(size: 18, weight: .bold))
                    .foregroundStyle(AppTheme.brandPrimary)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(item.title.isEmpty ? "Creator Highlight" : item.title)
                    .font(.system(size: 13, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .multilineTextAlignment(.leading)
                Text("\(item.isVideo ? "Video" : "Photo") Highlight • \(item.viewsCount) views")
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(StudentAndroidUI.slateMuted)
        }
        .padding(12)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .stroke(StudentAndroidUI.slateBorder, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }
}

// MARK: - Highlight portrait card (Android 96x148, ContentScale.Crop)
//
// StudentAndroidHighlightCard (CoursesView.swift) me image par fixed
// frame nahi tha — sirf bahari ZStack par frame+clipped tha. AsyncImage
// ki aspectFill image apne asli aspect ke hisaab se frame se bahar
// phailti thi, ZStack usi bade size ka ho jata tha aur badges/title
// card se bahar chale jate the, photo kata/stretched lagta tha.
// Yahan image ko khud exact card size ka frame + clipped milta hai
// (Android Crop jaisa center-crop, frame pura bharta hai, stretch
// nahi hota), aur overlay hamesha card ke andar rehta hai.

struct HomeHighlightCard: View {
    let item: HighlightItem
    var width: CGFloat? = 96
    var height: CGFloat = 148
    var cornerRadius: CGFloat = 14
    /// All Highlights grid variant: bottom pills "{n} views / {n} likes".
    var allStyle: Bool = false

    private var isLiked: Bool {
        StudentLocalStore.likedHighlightIds().contains(item.id)
    }

    var body: some View {
        // GeometryReader hata diya: uske andar image/title offset ho
        // raha tha (title left me ghusa hua lagta tha). Ab fixed frame
        // + overlay layout hai, Android card (96x148, Crop, title
        // bottom-start padding 7/6, maxLines 1) jaisa.
        ZStack {
            Color.black
            StudentRemoteImage(
                urlString: item.thumbnailUrl.isEmpty
                    ? item.mediaUrl : item.thumbnailUrl,
                systemFallback: "sparkles",
                contentMode: .fill
            )
            LinearGradient(
                colors: [.black.opacity(0.2), .clear,
                         .black.opacity(0.87)],
                startPoint: .top, endPoint: .bottom
            )
        }
        .frame(width: width, height: height)
        .frame(maxWidth: width == nil ? .infinity : nil)
        .clipped()
        .overlay(alignment: .top) {
            HStack(alignment: .top) {
                ZStack {
                    Circle()
                        .fill(Color(hex: 0x25D366))
                        .frame(width: 22, height: 22)
                    Image(systemName: item.isVideo
                          ? "play.fill" : "camera.fill")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(.white)
                }
                Spacer()
                HStack(spacing: 3) {
                    Image(systemName: "eye.fill")
                        .font(.system(size: 10))
                    Text(StudentFormat.compactCount(item.viewsCount))
                        .font(.system(size: 9, weight: .bold))
                }
                .foregroundStyle(.white)
                .padding(.horizontal, 6)
                .padding(.vertical, 3)
                .background(Color.black.opacity(0.45))
                .clipShape(Capsule())
            }
            .padding(6)
        }
        .overlay(alignment: .bottomLeading) {
            VStack(alignment: .leading, spacing: 3) {
                Text(item.title.isEmpty
                     ? "Creator Highlight" : item.title)
                    .font(.system(size: allStyle ? 12 : 11,
                                  weight: .bold))
                    .foregroundStyle(.white)
                    .lineLimit(allStyle ? 2 : 1)
                    .truncationMode(.tail)
                    .multilineTextAlignment(.leading)
                    .frame(maxWidth: .infinity, alignment: .leading)
                if allStyle {
                    HStack(spacing: 6) {
                        statPill("\(StudentFormat.compactCount(item.viewsCount)) views")
                        statPill("\(StudentFormat.compactCount(item.likesCount)) likes")
                    }
                } else {
                    HStack(spacing: 4) {
                        Image(systemName: "eye.fill")
                            .font(.system(size: 9))
                        Text(StudentFormat.compactCount(item.viewsCount))
                        Text("•")
                        Image(systemName: "heart.fill")
                            .font(.system(size: 9))
                            .foregroundStyle(isLiked
                                             ? Color(hex: 0xE1306C)
                                             : .white)
                        Text(StudentFormat.compactCount(item.likesCount))
                    }
                    .font(.system(size: 9, weight: .bold))
                    .foregroundStyle(.white)
                }
            }
            .padding(.horizontal, 7)
            .padding(.vertical, 6)
            .frame(maxWidth: .infinity, alignment: .leading)
        }
        .clipShape(RoundedRectangle(cornerRadius: cornerRadius,
                                    style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: cornerRadius,
                             style: .continuous)
                .stroke(Color(hex: 0x25D366), lineWidth: 1.8)
        )
        .contentShape(Rectangle())
    }

    private func statPill(_ text: String) -> some View {
        Text(text)
            .font(.system(size: 10, weight: .semibold))
            .foregroundStyle(.white)
            .padding(.horizontal, 7)
            .padding(.vertical, 3)
            .background(Color.black.opacity(0.45))
            .clipShape(Capsule())
    }
}

// MARK: - All Highlights (audit §3.8: filter chips + 2-col portrait grid)

struct StudentAllHighlightsView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss
    @State private var selectedHighlight: HighlightItem?
    @State private var filter = "⚡ Latest"

    private var filteredHighlights: [HighlightItem] {
        switch filter {
        case "🔥 Most Views":
            return repository.highlights.sorted { $0.viewsCount > $1.viewsCount }
        case "⏳ Oldest":
            return repository.highlights.sorted { $0.timestamp < $1.timestamp }
        default:
            return repository.highlights.sorted { $0.timestamp > $1.timestamp }
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                HStack(alignment: .top) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Highlights & Stories")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundStyle(AppTheme.textPrimary)
                        Text("\(repository.highlights.count) Updates available")
                            .font(.system(size: 11))
                            .foregroundStyle(AppTheme.textSecondary)
                    }
                    Spacer()
                    Button {
                        dismiss()
                    } label: {
                        Image(systemName: "xmark")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundStyle(AppTheme.textPrimary)
                            .frame(width: 44, height: 44)
                            .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Close")
                }
                .padding(.horizontal, 14)

                HStack(spacing: 8) {
                    ForEach(["⚡ Latest", "🔥 Most Views", "⏳ Oldest"],
                            id: \.self) { name in
                        let isSelected = filter == name
                        Button {
                            filter = name
                        } label: {
                            Text(name)
                                .font(.system(size: 13, weight: .bold))
                                .foregroundStyle(isSelected
                                                 ? .white : AppTheme.textPrimary)
                                .padding(.horizontal, 14)
                                .padding(.vertical, 8)
                                .background(isSelected
                                            ? StudentAndroidUI.violet
                                            : Color(light: 0xFFFFFF,
                                                    dark: 0x1E2238).opacity(0.85))
                                .clipShape(Capsule())
                                .overlay(
                                    Capsule().stroke(
                                        AppTheme.brandPrimary.opacity(0.15),
                                        lineWidth: 1)
                                )
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 14)

                if filteredHighlights.isEmpty {
                    VStack(spacing: 10) {
                        Image(systemName: "camera.fill")
                            .font(.system(size: 56))
                            .foregroundStyle(Color(hex: 0xCBD5E1))
                        Text("No highlights found")
                            .font(.system(size: 14, weight: .bold))
                            .foregroundStyle(AppTheme.textPrimary)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 48)
                } else {
                    LazyVGrid(
                        columns: [GridItem(.flexible(), spacing: 12),
                                  GridItem(.flexible(), spacing: 12)],
                        spacing: 12
                    ) {
                        ForEach(filteredHighlights) { item in
                            Button {
                                selectedHighlight = item
                            } label: {
                                HomeHighlightCard(
                                    item: item, width: nil, height: 230,
                                    cornerRadius: 16, allStyle: true
                                )
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(14)
                }
            }
            .padding(.top, 8)
            .padding(.bottom, 100)
        }
        .background(AppTheme.background)
        // Shell header upar float karta hai — title/X row uske
        // neeche se shuru ho, cover na ho.
        .studentShellHeaderInset()
        // Ek hi back: upar wala X (Android dialog jaisa). Pehle system
        // nav bar/back bhi dikhta tha — do-do back ho jata tha.
        .toolbar(.hidden, for: .navigationBar)
        .navigationBarBackButtonHidden(true)
        .refreshable {
            await repository.refresh()
        }
        .fullScreenCover(item: $selectedHighlight) { item in
            StudentHighlightViewer(highlights: filteredHighlights,
                                   startId: item.id)
        }
    }
}

// MARK: - Featured video inline embed (homepage card ke andar hi play)
//
// Admin featuredVideoUrl me YouTube / Stream / MP4 kuch bhi daal
// sakta hai (Android admin label bhi yahi hai: "Featured Video URL
// (YouTube / Stream / MP4)"). Direct mp4/m3u8 HomeView AVPlayer se
// chalata hai; baaki link yahan embed URL me badal kar WKWebView me
// homepage card ke andar hi autoplay hote hain — Android
// InAppCourseVideoPlayer (WebView + YouTube iframe embed) jaisa hi
// mechanism. Pehle non-direct link par sheet khulti thi jisme
// "Watch Now" dabane par external browser khulta tha; woh step
// hata diya gaya hai.

struct FeaturedVideoEmbed: Equatable {
    let url: URL
    /// YouTube ke liye iframe HTML load hota hai taaki origin
    /// youtube.com rahe (warna embed error aa sakta hai); baaki
    /// embed URL seedha load hota hai.
    let isYouTube: Bool

    static func resolve(_ raw: String) -> FeaturedVideoEmbed? {
        var trimmed = raw.trimmingCharacters(in: .whitespacesAndNewlines)
        if let r = trimmed.range(of: #"src=["']([^"']+)["']"#, options: .regularExpression) {
            trimmed = String(trimmed[r]).replacingOccurrences(of: "src=\"", with: "").replacingOccurrences(of: "src='", with: "").trimmingCharacters(in: CharacterSet(charactersIn: "\"'"))
        }
        if trimmed.hasPrefix("//") { trimmed = "https:" + trimmed }
        guard !trimmed.isEmpty, let url = StudentFormat.url(trimmed) else {
            return nil
        }
        if let id = youTubeId(trimmed),
           let embedUrl = URL(
            string: "https://www.youtube.com/embed/\(id)"
                + "?autoplay=1&playsinline=1&rel=0&modestbranding=1"
                + "&enablejsapi=1&controls=1") {
            return FeaturedVideoEmbed(url: embedUrl, isYouTube: true)
        }
        let host = (url.host ?? "").lowercased()
        let parts = url.pathComponents.filter { $0 != "/" }
        // Vimeo: vimeo.com/{id} -> player embed.
        if host.contains("vimeo.com"), !host.contains("player."),
           let id = parts.first, id.allSatisfy({ $0.isNumber }),
           let embedUrl = URL(
            string: "https://player.vimeo.com/video/\(id)"
                + "?autoplay=1&playsinline=1") {
            return FeaturedVideoEmbed(url: embedUrl, isYouTube: false)
        }
        // Google Drive: /file/d/{id}/view -> /preview.
        if host.contains("drive.google.com"),
           let dIndex = parts.firstIndex(of: "d"),
           dIndex + 1 < parts.count,
           let embedUrl = URL(
            string: "https://drive.google.com/file/d/"
                + "\(parts[dIndex + 1])/preview") {
            return FeaturedVideoEmbed(url: embedUrl, isYouTube: false)
        }
        // Archive.org: /details/{id} -> /embed/{id}
        // (Android player bhi yahi embed use karta hai).
        if host.contains("archive.org"), parts.first == "details",
           parts.count > 1,
           let embedUrl = URL(
            string: "https://archive.org/embed/\(parts[1])"
                + "?autoplay=1&playsinline=1") {
            return FeaturedVideoEmbed(url: embedUrl, isYouTube: false)
        }
        // Rumble: embed link seedha; page link embed id nahi deta,
        // isliye URL jaisa hai waisa inline webview me (external nahi).
        if host.contains("rumble.com") {
            var c = URLComponents(url: url, resolvingAgainstBaseURL: false)
            var q = c?.queryItems ?? []
            if parts.first == "embed",
               !q.contains(where: { $0.name == "autoplay" }) {
                q.append(URLQueryItem(name: "autoplay", value: "2"))
                c?.queryItems = q
            }
            return FeaturedVideoEmbed(url: c?.url ?? url, isYouTube: false)
        }
        // Dailymotion: /video/{id}, /embed/video/{id}, dai.ly/{id}
        // -> embed player.
        if host.contains("dailymotion.com") || host == "dai.ly" {
            var id: String?
            if host == "dai.ly" { id = parts.first }
            else if let i = parts.firstIndex(of: "video"), i + 1 < parts.count {
                id = parts[i + 1].split(separator: "_").first.map(String.init)
            }
            if let id, !id.isEmpty,
               let embedUrl = URL(string:
                "https://www.dailymotion.com/embed/video/\(id)?autoplay=1") {
                return FeaturedVideoEmbed(url: embedUrl, isYouTube: false)
            }
        }
        if host.contains("facebook.com"), let e = URL(string: "https://www.facebook.com/plugins/video.php?href=" + (trimmed.addingPercentEncoding(withAllowedCharacters: .alphanumerics) ?? trimmed) + "&show_text=false&autoplay=true") { return FeaturedVideoEmbed(url: e, isYouTube: false) }
        if host.contains("streamable.com"), let id = parts.last, let e = URL(string: "https://streamable.com/e/\(id)?autoplay=1") { return FeaturedVideoEmbed(url: e, isYouTube: false) }
        if host.contains("loom.com"), let id = parts.last, let e = URL(string: "https://www.loom.com/embed/\(id)?autoplay=1") { return FeaturedVideoEmbed(url: e, isYouTube: false) }
        if host.contains("instagram.com"), parts.count > 1, let e = URL(string: "https://www.instagram.com/reel/\(parts[1])/embed") { return FeaturedVideoEmbed(url: e, isYouTube: false) }
        // Bunny / pehle se embed link / koi aur stream page: URL
        // seedha inline webview me, autoplay param ke saath.
        var components = URLComponents(url: url,
                                       resolvingAgainstBaseURL: false)
        var query = components?.queryItems ?? []
        if !query.contains(where: { $0.name == "autoplay" }) {
            query.append(URLQueryItem(name: "autoplay", value: "1"))
            components?.queryItems = query
        }
        return FeaturedVideoEmbed(url: components?.url ?? url,
                                  isYouTube: false)
    }

    /// youtube.com/watch?v=, youtu.be/, /shorts/, /embed/, /live/,
    /// /v/ — sab form se video id (Android extractYouTubeVideoId
    /// wale hi pattern).
    static func youTubeId(_ raw: String) -> String? {
        guard let url = StudentFormat.url(
            raw.trimmingCharacters(in: .whitespacesAndNewlines)) else {
            return nil
        }
        let host = (url.host ?? "").lowercased()
        let parts = url.pathComponents.filter { $0 != "/" }
        var candidate: String?
        if host == "youtu.be" || host.hasSuffix(".youtu.be") {
            candidate = parts.first
        } else if host.contains("youtube") {
            if let v = URLComponents(url: url,
                                     resolvingAgainstBaseURL: false)?
                .queryItems?.first(where: { $0.name == "v" })?.value {
                candidate = v
            } else if let first = parts.first,
                      ["shorts", "embed", "live", "v"].contains(first),
                      parts.count > 1 {
                candidate = parts[1]
            }
        }
        guard let id = candidate, id.count >= 6, id.count <= 20,
              id.allSatisfy({
                  $0.isLetter || $0.isNumber || $0 == "-" || $0 == "_"
              }) else {
            return nil
        }
        return id
    }
}

/// Scroll-off / tab-change par homepage se web player pause karne
/// ke liye WKWebView ka weak reference rakhta hai.
final class FeaturedWebPlayerController: ObservableObject {
    weak var webView: WKWebView?

    func pause() {
        // YouTube iframe (enablejsapi=1) ko postMessage command,
        // Vimeo ko bhi, aur seedha <video> element ho to use bhi.
        let js = """
        (function() {
          document.querySelectorAll('video')
            .forEach(function(v) { v.pause(); });
          var f = document.querySelector('iframe');
          if (f && f.contentWindow) {
            f.contentWindow.postMessage(
              '{"event":"command","func":"pauseVideo","args":""}', '*');
            f.contentWindow.postMessage('{"method":"pause"}', '*');
          }
        })();
        """
        webView?.evaluateJavaScript(js, completionHandler: nil)
    }
}

struct FeaturedInlineWebPlayer: UIViewRepresentable {
    let embed: FeaturedVideoEmbed
    let controller: FeaturedWebPlayerController

    func makeCoordinator() -> Coordinator { Coordinator() }

    func makeUIView(context: Context) -> WKWebView {
        let config = WKWebViewConfiguration()
        // Card ke andar hi chale; fullscreen button se bada ho.
        config.allowsInlineMediaPlayback = true
        // Tap ke baad hi load hota hai — autoplay sound ke saath
        // ho, dusra tap na lage.
        config.mediaTypesRequiringUserActionForPlayback = []
        // Featured video me PiP band hai (embed par bhi).
        config.allowsPictureInPictureMediaPlayback = false
        let webView = WKWebView(frame: .zero, configuration: config)
        webView.navigationDelegate = context.coordinator
        webView.scrollView.isScrollEnabled = false
        webView.isOpaque = false
        webView.backgroundColor = .black
        webView.scrollView.backgroundColor = .black
        controller.webView = webView
        load(embed, into: webView, coordinator: context.coordinator)
        return webView
    }

    func updateUIView(_ webView: WKWebView, context: Context) {
        controller.webView = webView
        if context.coordinator.loadedUrl != embed.url.absoluteString {
            load(embed, into: webView, coordinator: context.coordinator)
        }
    }

    static func dismantleUIView(_ webView: WKWebView,
                                coordinator: Coordinator) {
        webView.stopLoading()
        webView.navigationDelegate = nil
    }

    private func load(_ embed: FeaturedVideoEmbed, into webView: WKWebView,
                      coordinator: Coordinator) {
        coordinator.loadedUrl = embed.url.absoluteString
        coordinator.allowedHost = embed.url.host?.lowercased()
        if embed.isYouTube {
            let html = """
            <!DOCTYPE html><html><head>
            <meta name="viewport" content="width=device-width, \
            initial-scale=1, maximum-scale=1">
            <style>html,body{margin:0;padding:0;background:#000;\
            height:100%;overflow:hidden}\
            iframe{border:0;width:100%;height:100%;display:block}</style>
            </head><body>
            <iframe src="\(embed.url.absoluteString)" \
            allow="accelerometer; autoplay; clipboard-write; \
            encrypted-media; gyroscope; picture-in-picture; fullscreen" \
            allowfullscreen></iframe>
            </body></html>
            """
            webView.loadHTMLString(
                html, baseURL: URL(string: "https://www.youtube.com"))
        } else {
            webView.load(URLRequest(url: embed.url))
        }
    }

    final class Coordinator: NSObject, WKNavigationDelegate {
        var loadedUrl: String?
        var allowedHost: String?

        /// Embed ke andar ke link (jaise "Watch on YouTube") card
        /// ko bahar na le jayein — main-frame navigation sirf
        /// embed host / jaane-pehchane player hosts par allowed
        /// hai. Subframe (player ke andar ke) hamesha allowed.
        func webView(
            _ webView: WKWebView,
            decidePolicyFor navigationAction: WKNavigationAction,
            decisionHandler: @escaping (WKNavigationActionPolicy) -> Void
        ) {
            guard navigationAction.targetFrame?.isMainFrame == true,
                  let host = navigationAction.request.url?.host?
                    .lowercased() else {
                decisionHandler(.allow)
                return
            }
            let allowedSuffixes = ["youtube.com",
                                   "youtube-nocookie.com",
                                   "google.com", "vimeo.com",
                                   "archive.org",
                                   "mediadelivery.net",
                                   "bunnycdn.com", "rumble.com",
                                   "dailymotion.com", "dai.ly",
                                   "dmcdn.net"]
            if host == allowedHost
                || allowedSuffixes.contains(where: {
                    host == $0 || host.hasSuffix("." + $0)
                }) {
                decisionHandler(.allow)
            } else {
                decisionHandler(.cancel)
            }
        }
    }
}
