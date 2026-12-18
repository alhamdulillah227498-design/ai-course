import SwiftUI

// Home tab (Android StudentScreen HOME, order wahi):
// headline banner, Daily Quiz banner, Live Workshop banner (ON ho to),
// Highlights/Stories, Prompt & Posts, Apps, Featured Video, Courses,
// Software, promotions slider, footline. Header: avatar + greeting,
// search (unified grouped results), notification bell with unread badge.

struct HomeView: View {
    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager

    @State private var searchText = ""
    @State private var searchExpanded = false
    @State private var selectedHighlight: HighlightItem?
    @State private var playingFeaturedVideo = false

    private var settings: AppSettings { repository.appSettings }

    private var unreadCount: Int {
        StudentNotificationFilter.unreadCount(
            repository.notifications, user: auth.currentUser
        )
    }

    private var isSearching: Bool {
        searchExpanded && !searchText.trimmingCharacters(in: .whitespaces).isEmpty
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 22) {
                    headerSection
                    if searchExpanded {
                        StudentSearchField(
                            text: $searchText,
                            placeholder: "Search apps, courses, highlights..."
                        )
                        .padding(.horizontal, 16)
                    }
                    if isSearching {
                        searchResultsSection
                    } else {
                        homeSections
                    }
                }
                .padding(.bottom, 28)
            }
            .background(AppTheme.background)
            .navigationBarHidden(true)
            .refreshable {
                await repository.refresh()
            }
            .sheet(item: $selectedHighlight) { item in
                StudentHighlightViewer(highlights: repository.highlights,
                                       startId: item.id)
            }
            .sheet(isPresented: $playingFeaturedVideo) {
                StudentVideoPlayerView(title: settings.featuredVideoTitle,
                                       videoUrl: settings.featuredVideoUrl)
            }
        }
        .studentTheme()
    }

    // MARK: - Header

    private var headerSection: some View {
        HStack(spacing: 12) {
            NavigationLink {
                ProfileView(pushMode: true)
            } label: {
                ZStack {
                    Circle()
                        .fill(AppTheme.brandGradient)
                        .frame(width: 42, height: 42)
                    Text(avatarInitial)
                        .font(.headline.bold())
                        .foregroundStyle(.white)
                }
            }
            .buttonStyle(.plain)

            VStack(alignment: .leading, spacing: 1) {
                Text("Hi, \(auth.currentUser?.name ?? "Guest")")
                    .font(.system(size: 20, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(1)
                Text(settings.appName.isEmpty ? "MrAarif Store" : settings.appName)
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
            }
            Spacer()
            Button {
                withAnimation {
                    searchExpanded.toggle()
                    if !searchExpanded { searchText = "" }
                }
            } label: {
                Image(systemName: searchExpanded ? "xmark" : "magnifyingglass")
                    .font(.headline)
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(width: 42, height: 42)
                    .background(AppTheme.surface)
                    .clipShape(Circle())
            }
            .buttonStyle(.plain)

            NavigationLink {
                NotificationsView()
            } label: {
                ZStack(alignment: .topTrailing) {
                    Image(systemName: "bell.fill")
                        .font(.headline)
                        .foregroundStyle(AppTheme.textPrimary)
                        .frame(width: 42, height: 42)
                        .background(AppTheme.surface)
                        .clipShape(Circle())
                    if unreadCount > 0 {
                        Text(unreadCount > 99 ? "99+" : "\(unreadCount)")
                            .font(.system(size: 9, weight: .bold))
                            .foregroundStyle(.white)
                            .padding(.horizontal, 5)
                            .padding(.vertical, 2)
                            .background(AppTheme.accentCoral)
                            .clipShape(Capsule())
                            .offset(x: 4, y: -4)
                    }
                }
            }
            .buttonStyle(.plain)
        }
        .padding(.horizontal, 16)
        .padding(.top, 10)
    }

    private var avatarInitial: String {
        let name = auth.currentUser?.name ?? "G"
        return String(name.prefix(1)).uppercased()
    }

    // MARK: - Home sections (Android order)

    @ViewBuilder
    private var homeSections: some View {
        if settings.showHomepageHeadline && !settings.homepageHeadline.isEmpty {
            headlineBanner
        }
        quizBanner
        if repository.liveSession.isLive {
            liveBanner
        }
        if !repository.promotions.isEmpty {
            promotionsSection
        }
        if !repository.highlights.isEmpty {
            highlightsSection
        }
        if !repository.promptPosts.isEmpty {
            promptPostsSection
        }
        if !repository.regularApps.isEmpty {
            appsSection
        }
        if settings.showFeaturedVideo && !settings.featuredVideoUrl.isEmpty {
            featuredVideoSection
        }
        if !repository.courses.isEmpty {
            coursesSection
        }
        if !repository.softwareApps.isEmpty {
            softwareSection
        }
        if repository.isRefreshing
            && repository.courses.isEmpty
            && repository.storeApps.isEmpty {
            StudentLoadingRow()
        }
        if settings.showHomepageFootline && !settings.homepageFootline.isEmpty {
            footlineSection
        }
    }

    private var headlineBanner: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(settings.homepageHeadline)
                .font(.title2.bold())
                .foregroundStyle(.white)
            if !settings.homepageSubtitle.isEmpty {
                Text(settings.homepageSubtitle)
                    .font(.subheadline)
                    .foregroundStyle(.white.opacity(0.9))
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(20)
        .background(AppTheme.brandGradient)
        .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
        .padding(.horizontal, 16)
    }

    private var quizBanner: some View {
        NavigationLink {
            CreatorQuizView()
        } label: {
            HStack(spacing: 14) {
                ZStack {
                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                        .fill(AppTheme.accentGold)
                        .frame(width: 56, height: 56)
                    Image(systemName: "trophy.fill")
                        .font(.title2)
                        .foregroundStyle(.white)
                }
                VStack(alignment: .leading, spacing: 3) {
                    HStack(spacing: 8) {
                        Text(settings.quizTitle.isEmpty
                             ? "Become a Creator" : settings.quizTitle)
                            .font(.headline)
                            .foregroundStyle(AppTheme.textPrimary)
                        if !settings.quizBadge.isEmpty {
                            StudentBadge(text: settings.quizBadge,
                                         color: AppTheme.accentGold)
                        }
                    }
                    Text(settings.quizSubtitle.isEmpty
                         ? "YouTube & Facebook Mastery" : settings.quizSubtitle)
                        .font(.caption.bold())
                        .foregroundStyle(AppTheme.brandPrimary)
                    Text(settings.quizDescription.isEmpty
                         ? "Play interactive bilingual creator quizzes, master viral algorithms, and earn points on your profile!"
                         : settings.quizDescription)
                        .font(.caption)
                        .foregroundStyle(AppTheme.textSecondary)
                        .lineLimit(2)
                        .multilineTextAlignment(.leading)
                }
                Spacer()
                Text("Play")
                    .font(.subheadline.bold())
                    .foregroundStyle(.white)
                    .padding(.horizontal, 16)
                    .padding(.vertical, 9)
                    .background(AppTheme.brandGradient)
                    .clipShape(Capsule())
            }
            .padding(16)
            .studentCard()
        }
        .buttonStyle(.plain)
        .padding(.horizontal, 16)
    }

    private var liveBanner: some View {
        let live = repository.liveSession
        return VStack(alignment: .leading, spacing: 8) {
            HStack(spacing: 8) {
                Circle()
                    .fill(Color.red)
                    .frame(width: 10, height: 10)
                Text("🔴 LIVE WORKSHOP NOW")
                    .font(.headline.bold())
                    .foregroundStyle(.white)
                Spacer()
                if live.price > 0 {
                    Text(StudentFormat.price(live.price))
                        .font(.headline.bold())
                        .foregroundStyle(.white)
                }
            }
            if !live.description.isEmpty {
                Text(live.description)
                    .font(.subheadline)
                    .foregroundStyle(.white.opacity(0.92))
            }
            if let url = StudentFormat.url(live.link) {
                Link(destination: url) {
                    Text("Join")
                        .font(.subheadline.bold())
                        .foregroundStyle(AppTheme.accentCoral)
                        .padding(.horizontal, 22)
                        .padding(.vertical, 10)
                        .background(Color.white)
                        .clipShape(Capsule())
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(18)
        .background(
            LinearGradient(colors: [AppTheme.accentCoral, Color.red],
                           startPoint: .topLeading, endPoint: .bottomTrailing)
        )
        .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
        .padding(.horizontal, 16)
    }

    private var promotionsSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            StudentSectionHeader(title: "Promotions")
                .padding(.horizontal, 16)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    ForEach(repository.promotions) { promotion in
                        promotionCard(promotion)
                    }
                }
                .padding(.horizontal, 16)
            }
        }
    }

    @ViewBuilder
    private func promotionCard(_ promotion: Promotion) -> some View {
        let image = StudentRemoteImage(urlString: promotion.img,
                                       systemFallback: "megaphone.fill")
            .frame(width: 300, height: 150)
            .clipped()
            .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
        if let url = StudentFormat.url(promotion.link) {
            Link(destination: url) { image }
        } else {
            image
        }
    }

    private var highlightsSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            StudentSectionHeader(
                title: "Highlights & Stories",
                allDestination: AnyView(StudentAllHighlightsView())
            )
            .padding(.horizontal, 16)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 14) {
                    ForEach(repository.highlights) { item in
                        Button {
                            selectedHighlight = item
                        } label: {
                            VStack(spacing: 6) {
                                ZStack(alignment: .bottomTrailing) {
                                    StudentRemoteImage(
                                        urlString: item.thumbnailUrl.isEmpty
                                            ? item.mediaUrl : item.thumbnailUrl,
                                        systemFallback: "sparkles"
                                    )
                                    .frame(width: 76, height: 76)
                                    .clipShape(Circle())
                                    .overlay(
                                        Circle().stroke(AppTheme.brandGradient,
                                                        lineWidth: 2.5)
                                    )
                                    if item.isVideo {
                                        Image(systemName: "play.circle.fill")
                                            .foregroundStyle(.white)
                                            .background(Circle().fill(AppTheme.brandPrimary))
                                    }
                                }
                                Text(item.title.isEmpty ? "Story" : item.title)
                                    .font(.caption2)
                                    .foregroundStyle(AppTheme.textPrimary)
                                    .lineLimit(1)
                                    .frame(width: 80)
                                Text("\(StudentFormat.compactCount(item.viewsCount)) views")
                                    .font(.caption2)
                                    .foregroundStyle(AppTheme.textMuted)
                            }
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
            }
        }
    }

    private var promptPostsSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            StudentSectionHeader(
                title: "Prompt & Posts",
                allDestination: AnyView(StudentPromptPostsListView())
            )
            .padding(.horizontal, 16)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    ForEach(repository.promptPosts) { post in
                        NavigationLink {
                            StudentPromptPostDetailView(post: post)
                        } label: {
                            StudentPromptPostCard(post: post)
                                .frame(width: 290)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
            }
        }
    }

    private var appsSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            StudentSectionHeader(
                title: "Apps",
                allDestination: AnyView(StudentAppsListView(isSoftware: false))
            )
            .padding(.horizontal, 16)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    ForEach(repository.regularApps) { app in
                        NavigationLink {
                            StudentAppDetailView(app: app)
                        } label: {
                            StudentAppCard(app: app, width: 165)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
            }
        }
    }

    private var featuredVideoSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            StudentSectionHeader(title: "Featured Video")
                .padding(.horizontal, 16)
            Button {
                playingFeaturedVideo = true
            } label: {
                VStack(alignment: .leading, spacing: 0) {
                    ZStack {
                        StudentRemoteImage(urlString: settings.featuredVideoThumbnail,
                                           systemFallback: "play.rectangle.fill")
                            .frame(height: 190)
                            .frame(maxWidth: .infinity)
                            .clipped()
                        Circle()
                            .fill(AppTheme.brandPrimary.opacity(0.92))
                            .frame(width: 58, height: 58)
                        Image(systemName: "play.fill")
                            .font(.title2)
                            .foregroundStyle(.white)
                    }
                    VStack(alignment: .leading, spacing: 4) {
                        Text(settings.featuredVideoTitle)
                            .font(.headline)
                            .foregroundStyle(AppTheme.textPrimary)
                            .multilineTextAlignment(.leading)
                        if !settings.featuredVideoDesc.isEmpty {
                            Text(settings.featuredVideoDesc)
                                .font(.caption)
                                .foregroundStyle(AppTheme.textSecondary)
                                .lineLimit(2)
                                .multilineTextAlignment(.leading)
                        }
                    }
                    .padding(14)
                    .frame(maxWidth: .infinity, alignment: .leading)
                }
                .studentCard()
            }
            .buttonStyle(.plain)
            .padding(.horizontal, 16)
        }
    }

    private var coursesSection: some View {
        let featured = Array(repository.featuredCourses.prefix(
            settings.featuredCourseIds.isEmpty ? 4 : 2
        ))
        return VStack(alignment: .leading, spacing: 12) {
            StudentSectionHeader(
                title: "Courses",
                allDestination: AnyView(StudentCoursesListView())
            )
            .padding(.horizontal, 16)
            LazyVGrid(
                columns: [GridItem(.flexible(), spacing: 12),
                          GridItem(.flexible(), spacing: 12)],
                spacing: 12
            ) {
                ForEach(featured) { course in
                    NavigationLink {
                        StudentCourseDetailView(course: course)
                    } label: {
                        StudentCourseCard(course: course)
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 16)
        }
    }

    private var softwareSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            StudentSectionHeader(
                title: "Software",
                allDestination: AnyView(StudentAppsListView(isSoftware: true))
            )
            .padding(.horizontal, 16)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    ForEach(repository.softwareApps) { app in
                        NavigationLink {
                            StudentAppDetailView(app: app)
                        } label: {
                            StudentAppCard(app: app, width: 165)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
            }
        }
    }

    private var footlineSection: some View {
        VStack(spacing: 6) {
            Text(settings.homepageFootline)
                .font(.headline.bold())
                .foregroundStyle(AppTheme.textPrimary)
                .multilineTextAlignment(.center)
            if !settings.homepageFootSubtitle.isEmpty {
                Text(settings.homepageFootSubtitle)
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
                    .multilineTextAlignment(.center)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.horizontal, 24)
        .padding(.top, 8)
    }

    // MARK: - Unified search (Android grouped results with counts)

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
        VStack(alignment: .leading, spacing: 20) {
            Text("Results for '\(searchText)'")
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
                .padding(.horizontal, 16)

            if total == 0 {
                StudentEmptyState(
                    systemImage: "magnifyingglass",
                    title: "No results matched '\(searchText)'",
                    detail: "Type to search apps, courses, stories & highlights"
                )
            }

            if !matchedCourses.isEmpty {
                searchGroup(title: "🎓 Courses (\(matchedCourses.count))") {
                    ForEach(matchedCourses) { course in
                        NavigationLink {
                            StudentCourseDetailView(course: course)
                        } label: {
                            StudentCourseCard(course: course)
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            if !matchedEpisodes.isEmpty {
                VStack(alignment: .leading, spacing: 10) {
                    Text("🎬 Course Episodes (\(matchedEpisodes.count))")
                        .font(.headline)
                        .foregroundStyle(AppTheme.textPrimary)
                    ForEach(Array(matchedEpisodes.prefix(20)),
                            id: \.episode.id) { match in
                        NavigationLink {
                            StudentCourseDetailView(course: match.course)
                        } label: {
                            HStack(spacing: 12) {
                                Image(systemName: "play.circle.fill")
                                    .font(.title2)
                                    .foregroundStyle(AppTheme.brandPrimary)
                                VStack(alignment: .leading, spacing: 2) {
                                    Text("Ep. \(match.episode.episodeNumber): \(match.episode.title)")
                                        .font(.subheadline.bold())
                                        .foregroundStyle(AppTheme.textPrimary)
                                        .multilineTextAlignment(.leading)
                                    Text(match.course.title)
                                        .font(.caption)
                                        .foregroundStyle(AppTheme.textSecondary)
                                }
                                Spacer()
                                Text("Watch Now")
                                    .font(.caption.bold())
                                    .foregroundStyle(AppTheme.brandPrimary)
                            }
                            .padding(12)
                            .studentCard(cornerRadius: 16)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
            }
            if !matchedApps.isEmpty {
                searchGroup(title: "📱 Apps & Software (\(matchedApps.count))") {
                    ForEach(matchedApps) { app in
                        NavigationLink {
                            StudentAppDetailView(app: app)
                        } label: {
                            StudentAppCard(app: app)
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            if !matchedPosts.isEmpty {
                VStack(alignment: .leading, spacing: 10) {
                    Text("📝 Prompts & Posts (\(matchedPosts.count))")
                        .font(.headline)
                        .foregroundStyle(AppTheme.textPrimary)
                    ForEach(matchedPosts) { post in
                        NavigationLink {
                            StudentPromptPostDetailView(post: post)
                        } label: {
                            StudentPromptPostCard(post: post)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
            }
            if !matchedHighlights.isEmpty {
                VStack(alignment: .leading, spacing: 10) {
                    Text("✨ Highlights (\(matchedHighlights.count))")
                        .font(.headline)
                        .foregroundStyle(AppTheme.textPrimary)
                    ForEach(matchedHighlights) { item in
                        Button {
                            selectedHighlight = item
                        } label: {
                            HStack(spacing: 12) {
                                StudentRemoteImage(
                                    urlString: item.thumbnailUrl.isEmpty
                                        ? item.mediaUrl : item.thumbnailUrl,
                                    systemFallback: "sparkles"
                                )
                                .frame(width: 52, height: 52)
                                .clipShape(RoundedRectangle(cornerRadius: 12,
                                                            style: .continuous))
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(item.title.isEmpty ? "Story" : item.title)
                                        .font(.subheadline.bold())
                                        .foregroundStyle(AppTheme.textPrimary)
                                    Text("Story / Highlight • \(item.viewsCount) views • \(item.likesCount) likes")
                                        .font(.caption)
                                        .foregroundStyle(AppTheme.textSecondary)
                                }
                                Spacer()
                            }
                            .padding(12)
                            .studentCard(cornerRadius: 16)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 16)
            }
        }
    }

    private func searchGroup<Content: View>(
        title: String,
        @ViewBuilder content: () -> Content
    ) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            Text(title)
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
                .padding(.horizontal, 16)
            LazyVGrid(
                columns: [GridItem(.flexible(), spacing: 12),
                          GridItem(.flexible(), spacing: 12)],
                spacing: 12
            ) {
                content()
            }
            .padding(.horizontal, 16)
        }
    }
}

// MARK: - All highlights grid ("All" destination)

struct StudentAllHighlightsView: View {
    @EnvironmentObject private var repository: StoreRepository
    @State private var selectedHighlight: HighlightItem?

    var body: some View {
        ScrollView {
            if repository.highlights.isEmpty {
                StudentEmptyState(systemImage: "sparkles",
                                  title: "Abhi koi highlight nahi hai")
            } else {
                LazyVGrid(
                    columns: [GridItem(.flexible(), spacing: 12),
                              GridItem(.flexible(), spacing: 12),
                              GridItem(.flexible(), spacing: 12)],
                    spacing: 12
                ) {
                    ForEach(repository.highlights) { item in
                        Button {
                            selectedHighlight = item
                        } label: {
                            VStack(spacing: 6) {
                                StudentRemoteImage(
                                    urlString: item.thumbnailUrl.isEmpty
                                        ? item.mediaUrl : item.thumbnailUrl,
                                    systemFallback: "sparkles"
                                )
                                .frame(height: 110)
                                .frame(maxWidth: .infinity)
                                .clipped()
                                .clipShape(RoundedRectangle(cornerRadius: 16,
                                                            style: .continuous))
                                Text(item.title.isEmpty ? "Story" : item.title)
                                    .font(.caption)
                                    .foregroundStyle(AppTheme.textPrimary)
                                    .lineLimit(1)
                                Text("\(StudentFormat.compactCount(item.viewsCount)) views • \(StudentFormat.compactCount(item.likesCount)) likes")
                                    .font(.caption2)
                                    .foregroundStyle(AppTheme.textMuted)
                            }
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(16)
            }
        }
        .background(AppTheme.background)
        .navigationTitle("Highlights & Stories")
        .refreshable {
            await repository.refresh()
        }
        .sheet(item: $selectedHighlight) { item in
            StudentHighlightViewer(highlights: repository.highlights,
                                   startId: item.id)
        }
    }
}
