import SwiftUI
import AVKit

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
    @State private var playingFeaturedVideo = false
    @State private var featuredInlinePlaying = false
    @State private var featuredPlayer: AVPlayer?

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
            .sheet(isPresented: $playingFeaturedVideo) {
                StudentVideoPlayerView(
                    title: settings.featuredVideoTitle.isEmpty
                        ? "Creator Masterclass: Viral Content & Editing"
                        : settings.featuredVideoTitle,
                    videoUrl: settings.featuredVideoUrl,
                    // Featured video course episode nahi hai —
                    // Android me bhi capture protection sirf episode
                    // par lagta hai. PiP phir bhi milega.
                    protectContent: false
                )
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
        VStack(alignment: .leading, spacing: 10) {
            StudentAndroidSectionHeader(
                title: "Prompt & Posts",
                badgeText: "AI Prompts",
                badgeBg: Color(hex: 0xDCFCE7),
                badgeFg: Color(hex: 0x15803D),
                allDestination: AnyView(StudentPromptPostsListView())
            )
            .padding(.horizontal, 18)
            if repository.promptPosts.isEmpty {
                emptyText("No posts available right now.")
            } else {
                VStack(spacing: 10) {
                    ForEach(Array(repository.promptPosts.prefix(2))) { post in
                        NavigationLink {
                            StudentPromptPostDetailView(post: post)
                        } label: {
                            StudentAndroidPromptRow(post: post)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 18)
            }
        }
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
                    if featuredInlinePlaying,
                       StudentFormat.isDirectVideo(settings.featuredVideoUrl) {
                        VideoPlayer(player: featuredPlayer)
                    } else {
                        StudentRemoteImage(
                            urlString: settings.featuredVideoThumbnail,
                            systemFallback: "play.rectangle.fill"
                        )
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
        .onDisappear {
            featuredPlayer?.pause()
        }
    }

    private func startFeaturedVideo() {
        if StudentFormat.isDirectVideo(settings.featuredVideoUrl),
           let url = StudentFormat.url(settings.featuredVideoUrl) {
            if featuredPlayer == nil {
                featuredPlayer = AVPlayer(url: url)
            }
            featuredInlinePlaying = true
            featuredPlayer?.play()
        } else {
            playingFeaturedVideo = true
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
                searchGroupTitle("📝 Prompts & Posts (\(matchedPosts.count))")
                VStack(spacing: 10) {
                    ForEach(matchedPosts) { post in
                        NavigationLink {
                            StudentPromptPostDetailView(post: post)
                        } label: {
                            StudentAndroidPromptRow(post: post,
                                                    searchVariant: true)
                        }
                        .buttonStyle(.plain)
                    }
                }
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
        GeometryReader { geo in
            ZStack {
                Color.black
                StudentRemoteImage(
                    urlString: item.thumbnailUrl.isEmpty
                        ? item.mediaUrl : item.thumbnailUrl,
                    systemFallback: "sparkles",
                    contentMode: .fill
                )
                .frame(width: geo.size.width, height: geo.size.height)
                .clipped()
                LinearGradient(
                    colors: [.black.opacity(0.2), .clear,
                             .black.opacity(0.87)],
                    startPoint: .top, endPoint: .bottom
                )
                .frame(width: geo.size.width, height: geo.size.height)
                VStack {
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
                    Spacer()
                    VStack(alignment: .leading, spacing: 3) {
                        Text(item.title.isEmpty
                             ? "Creator Highlight" : item.title)
                            .font(.system(size: allStyle ? 12 : 11,
                                          weight: .bold))
                            .foregroundStyle(.white)
                            .lineLimit(2)
                            .multilineTextAlignment(.leading)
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
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                .padding(8)
                .frame(width: geo.size.width, height: geo.size.height)
            }
            .frame(width: geo.size.width, height: geo.size.height)
            .clipped()
            .clipShape(RoundedRectangle(cornerRadius: cornerRadius,
                                        style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: cornerRadius,
                                 style: .continuous)
                    .stroke(Color(hex: 0x25D366), lineWidth: 1.8)
            )
        }
        .frame(width: width, height: height)
        .frame(maxWidth: width == nil ? .infinity : nil)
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
