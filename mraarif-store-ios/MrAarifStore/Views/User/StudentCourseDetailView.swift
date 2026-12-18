import SwiftUI

// Android course detail: banner, price block, description expand,
// progress, episodes list (search + Load More +40), Free Preview/Locked/
// Watched, Mark Done, Buy / Verification In Review / coupon payment sheet.
// Guest buy kare to pehle AuthView, login ke baad payment auto-resume.

struct StudentCourseDetailView: View {
    let course: Course

    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.openURL) private var openURL

    @State private var showFullDescription = false
    @State private var episodeSearch = ""
    @State private var episodeLimit = 40
    @State private var watchedIds: Set<String> = []
    @State private var showPayment = false
    @State private var showAuth = false
    @State private var pendingBuy = false
    @State private var playingEpisode: CourseEpisode?
    @State private var lockedMessage: String?

    private var isOwned: Bool {
        repository.studentOwnsCourse(course, user: auth.currentUser)
    }

    private var isPending: Bool {
        guard let user = auth.currentUser else { return false }
        return repository.studentHasPendingPayment(itemId: course.id, user: user)
    }

    private var filteredEpisodes: [CourseEpisode] {
        let query = episodeSearch.trimmingCharacters(in: .whitespaces).lowercased()
        guard !query.isEmpty else { return course.episodes }
        return course.episodes.filter {
            $0.title.lowercased().contains(query)
                || "\($0.episodeNumber)" == query
        }
    }

    private var progressPercent: Int {
        guard course.totalEpisodes > 0 else { return 0 }
        return Int(Double(watchedIds.count) / Double(course.totalEpisodes) * 100)
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                bannerSection
                titleSection
                priceSection
                if !course.description.isEmpty {
                    descriptionSection
                }
                if course.totalEpisodes > 0 {
                    progressSection
                    episodesSection
                }
                if !course.notesUrl.isEmpty, let notesUrl = StudentFormat.url(course.notesUrl) {
                    Link(destination: notesUrl) {
                        Label("Notes / Materials Download", systemImage: "arrow.down.doc.fill")
                            .font(.subheadline.bold())
                            .foregroundStyle(AppTheme.brandPrimary)
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 110)
        }
        .background(AppTheme.background)
        .navigationTitle(course.title)
        .navigationBarTitleDisplayMode(.inline)
        .safeAreaInset(edge: .bottom) {
            bottomBar
        }
        .sheet(isPresented: $showPayment) {
            StudentPaymentSheetView(
                itemId: course.id,
                itemTitle: course.title,
                isApp: false,
                price: course.price,
                qrUrl: course.qrUrl,
                upiId: course.upiId,
                coupon20: course.coupon20,
                coupon50: course.coupon50,
                coupon100: course.coupon100,
                coupon20Qr: course.coupon20Qr,
                coupon50Qr: course.coupon50Qr,
                coupon100Qr: course.coupon100Qr,
                onCoupon100Unlock: {
                    guard let user = auth.currentUser else { return }
                    try await repository.studentUnlockCourseWithCoupon100(
                        user: user, course: course
                    )
                }
            )
        }
        .sheet(isPresented: $showAuth) {
            AuthView()
        }
        .sheet(item: $playingEpisode) { episode in
            StudentVideoPlayerView(
                title: "Ep. \(episode.episodeNumber): \(episode.title)",
                videoUrl: episode.videoUrl
            )
        }
        .alert("Locked Episode", isPresented: Binding(
            get: { lockedMessage != nil },
            set: { if !$0 { lockedMessage = nil } }
        )) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(lockedMessage ?? "")
        }
        .onChange(of: auth.currentUser) { user in
            // Login ke baad pending purchase auto-resume (Android parity)
            if user != nil && pendingBuy {
                pendingBuy = false
                showAuth = false
                showPayment = true
            }
        }
        .task {
            watchedIds = StudentLocalStore.watchedEpisodeIds(courseId: course.id)
            await repository.fetchPayments()
            if let user = auth.currentUser {
                await repository.refreshUserData(userId: user.uid)
            }
            await repository.studentIncrementCourseViews(course)
        }
        .refreshable {
            await repository.refresh()
            await repository.fetchPayments()
            if let user = auth.currentUser {
                await repository.refreshUserData(userId: user.uid)
            }
        }
    }

    // MARK: - Sections

    private var bannerSection: some View {
        ZStack(alignment: .bottomLeading) {
            StudentRemoteImage(urlString: course.bannerUrl,
                               systemFallback: "play.rectangle.fill")
                .frame(height: 200)
                .frame(maxWidth: .infinity)
                .clipped()
            if course.isComingSoon {
                StudentBadge(text: "COMING SOON", color: AppTheme.accentGold)
                    .padding(12)
            } else if course.isFree {
                StudentBadge(text: "FREE")
                    .padding(12)
            }
        }
        .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
        .padding(.top, 8)
    }

    private var titleSection: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(course.title)
                .font(.title2.bold())
                .foregroundStyle(AppTheme.textPrimary)
            HStack(spacing: 12) {
                if !course.categoryName.isEmpty {
                    Label(course.categoryName, systemImage: "folder.fill")
                }
                Label("\(StudentFormat.compactCount(course.viewsCount)) views",
                      systemImage: "eye.fill")
                Label("\(course.totalEpisodes) episodes",
                      systemImage: "play.circle.fill")
            }
            .font(.caption)
            .foregroundStyle(AppTheme.textSecondary)
        }
    }

    private var priceSection: some View {
        HStack {
            VStack(alignment: .leading, spacing: 4) {
                StudentPriceRow(price: course.price,
                                originalPrice: course.effectiveOriginalPrice,
                                discountPercent: course.effectiveDiscountPercent,
                                isFree: course.isFree,
                                fontSize: 22)
                Text("Validity : Lifetime")
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
            }
            Spacer()
            if isOwned && !course.isFree {
                StudentBadge(text: "Purchased ✓")
            } else if isPending {
                StudentBadge(text: "Verification In Review",
                             color: AppTheme.accentGold)
            }
        }
        .padding(16)
        .studentCard()
    }

    private var descriptionSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("About this course")
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
            Text(course.description)
                .font(.subheadline)
                .foregroundStyle(AppTheme.textSecondary)
                .lineLimit(showFullDescription ? nil : 4)
            Button(showFullDescription ? "Show less" : "Read more") {
                showFullDescription.toggle()
            }
            .font(.subheadline.bold())
            .foregroundStyle(AppTheme.brandPrimary)
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .studentCard()
    }

    private var progressSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Text("Course progress")
                    .font(.subheadline.bold())
                    .foregroundStyle(AppTheme.textPrimary)
                Spacer()
                Text("\(watchedIds.count)/\(course.totalEpisodes) • \(progressPercent)%")
                    .font(.caption.bold())
                    .foregroundStyle(AppTheme.brandPrimary)
            }
            ProgressView(value: Double(progressPercent), total: 100)
                .tint(AppTheme.brandPrimary)
        }
        .padding(16)
        .studentCard()
    }

    private var episodesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Course Episodes (\(course.totalEpisodes))")
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)

            StudentSearchField(text: $episodeSearch,
                               placeholder: "Search episode number or title…")

            if filteredEpisodes.isEmpty {
                StudentEmptyState(systemImage: "magnifyingglass",
                                  title: "No results found for '\(episodeSearch)'")
            } else {
                ForEach(Array(filteredEpisodes.prefix(episodeLimit))) { episode in
                    episodeRow(episode)
                }
                if filteredEpisodes.count > episodeLimit {
                    VStack(spacing: 8) {
                        Text("Showing \(episodeLimit) of \(filteredEpisodes.count)")
                            .font(.caption)
                            .foregroundStyle(AppTheme.textSecondary)
                        HStack(spacing: 12) {
                            Button("Load More Episodes (+40)") {
                                episodeLimit += 40
                            }
                            .font(.subheadline.bold())
                            .foregroundStyle(AppTheme.brandPrimary)
                            Button("Show All") {
                                episodeLimit = filteredEpisodes.count
                            }
                            .font(.subheadline.bold())
                            .foregroundStyle(AppTheme.brandPrimary)
                        }
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 8)
                }
            }
        }
    }

    private func episodeRow(_ episode: CourseEpisode) -> some View {
        let canWatch = isOwned || episode.isFree
        let isWatched = watchedIds.contains(episode.id)
        return HStack(spacing: 12) {
            ZStack {
                Circle()
                    .fill(canWatch
                          ? AnyShapeStyle(AppTheme.brandGradient)
                          : AnyShapeStyle(AppTheme.surfaceVariant))
                    .frame(width: 44, height: 44)
                Image(systemName: canWatch ? "play.fill" : "lock.fill")
                    .foregroundStyle(canWatch ? .white : AppTheme.textMuted)
            }
            VStack(alignment: .leading, spacing: 3) {
                Text("Ep. \(episode.episodeNumber): \(episode.title)")
                    .font(.subheadline.bold())
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(2)
                HStack(spacing: 6) {
                    if !episode.duration.isEmpty {
                        Text("• \(episode.duration)")
                    }
                    if episode.isFree && !isOwned {
                        Text("FREE PREVIEW EPISODE")
                            .foregroundStyle(AppTheme.accentSuccess)
                    } else if !canWatch {
                        Text("Locked")
                            .foregroundStyle(AppTheme.accentCoral)
                    }
                    if isWatched {
                        Text("Watched ✓")
                            .foregroundStyle(AppTheme.accentSuccess)
                    }
                }
                .font(.caption)
                .foregroundStyle(AppTheme.textSecondary)
            }
            Spacer()
            Button {
                watchedIds = StudentLocalStore.toggleWatched(
                    courseId: course.id, episodeId: episode.id
                )
            } label: {
                VStack(spacing: 2) {
                    Image(systemName: isWatched
                          ? "checkmark.circle.fill" : "circle")
                        .font(.title3)
                        .foregroundStyle(isWatched
                                         ? AppTheme.accentSuccess
                                         : AppTheme.textMuted)
                    Text("Mark Done")
                        .font(.caption2)
                        .foregroundStyle(AppTheme.textSecondary)
                }
            }
            .buttonStyle(.plain)
        }
        .padding(12)
        .studentCard(cornerRadius: 16)
        .contentShape(Rectangle())
        .onTapGesture {
            if canWatch {
                play(episode)
            } else {
                lockedMessage = "Ye episode locked hai. Full course buy karo ya verification approve hone ka wait karo."
            }
        }
    }

    private var bottomBar: some View {
        VStack(spacing: 6) {
            if course.isComingSoon {
                StudentPrimaryButton(title: "Coming Soon",
                                     systemImage: "clock.fill",
                                     isEnabled: false) {}
                Text("You will be notified as soon as this course is available.")
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
            } else if isOwned {
                StudentPrimaryButton(title: "Watch Now", systemImage: "play.fill") {
                    if let first = course.episodes.first {
                        play(first)
                    } else if !course.effectiveVideoUrl.isEmpty {
                        playingEpisode = CourseEpisode(
                            id: course.id + "_main",
                            episodeNumber: 1,
                            title: course.title,
                            videoUrl: course.effectiveVideoUrl,
                            isFree: true
                        )
                    }
                }
            } else if isPending {
                StudentPrimaryButton(
                    title: "Verification Pending ⏳ (Admin Will Approve)",
                    systemImage: "clock.badge.checkmark.fill",
                    isEnabled: false
                ) {}
                Text("wait for payment confirmation")
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
            } else {
                StudentPrimaryButton(
                    title: buyButtonTitle,
                    systemImage: "cart.fill"
                ) {
                    if auth.currentUser == nil {
                        pendingBuy = true
                        showAuth = true
                    } else {
                        showPayment = true
                    }
                }
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(.ultraThinMaterial)
    }

    private var buyButtonTitle: String {
        var title = "Buy Full Course: \(StudentFormat.price(course.price))"
        if course.effectiveDiscountPercent > 0 {
            title += " (\(course.effectiveDiscountPercent)% OFF)"
        }
        return title
    }

    private func play(_ episode: CourseEpisode) {
        StudentLocalStore.markWatched(courseId: course.id, episodeId: episode.id)
        watchedIds = StudentLocalStore.watchedEpisodeIds(courseId: course.id)
        StudentLocalStore.addWatchHistory(WatchHistoryItem(
            id: episode.id,
            courseId: course.id,
            courseTitle: course.title,
            episodeId: episode.id,
            episodeTitle: episode.title,
            thumbnailUrl: course.bannerUrl,
            videoUrl: episode.videoUrl,
            durationText: episode.duration,
            watchedTimestamp: Int64(Date().timeIntervalSince1970 * 1000)
        ))
        playingEpisode = episode
    }
}
