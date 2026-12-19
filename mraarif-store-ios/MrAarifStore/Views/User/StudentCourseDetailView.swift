import SwiftUI
import AVKit
import AVFoundation

// Android CourseDetailContent order: top row (Back/close) -> title ->
// category/price row -> description -> views row -> video player/locked
// box -> prev/next -> materials -> free-preview card -> progress card ->
// wait/verification/buy block -> episodes header+search+list (audit §7).
// Sticky bottom bar / banner+price card nahi hai.

struct StudentCourseDetailView: View {
    let course: Course

    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.openURL) private var openURL
    @Environment(\.dismiss) private var dismiss

    @State private var showFullDescription = false
    @State private var episodeSearch = ""
    @State private var episodeLimit = 40
    @State private var watchedIds: Set<String> = []
    @State private var showPayment = false
    @State private var showAuth = false
    @State private var pendingBuy = false
    @State private var pendingDiscount = 0
    @State private var showCoupon = false
    @State private var playingEpisode: CourseEpisode?
    @State private var selectedEpisodeId: String?
    @State private var inlinePlayer: AVPlayer?
    @State private var lockedMessage: String?

    /// Views hamesha repository ke fresh count se — increment ke
    /// baad aur refresh par server wala count hi dikhega.
    private var liveViewsCount: Int64 {
        repository.courses.first { $0.id == course.id }?.viewsCount
            ?? course.viewsCount
    }

    private var isOwned: Bool {
        repository.studentOwnsCourse(course, user: auth.currentUser)
    }

    private var pendingPayment: PaymentRecord? {
        guard let user = auth.currentUser else { return nil }
        let payment = repository.studentPayment(itemId: course.id, user: user)
        return payment?.status.uppercased() == "PENDING" ? payment : nil
    }

    private var isPending: Bool { pendingPayment != nil }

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

    private var selectedEpisode: CourseEpisode? {
        if let selectedEpisodeId,
           let episode = course.episodes.first(where: { $0.id == selectedEpisodeId }) {
            return episode
        }
        return course.episodes.first { isFreeEpisode($0) } ?? course.episodes.first
    }

    private var selectedIndex: Int {
        guard let selectedEpisode else { return 0 }
        return course.episodes.firstIndex(where: { $0.id == selectedEpisode.id }) ?? 0
    }

    /// Android StudentScreen playable rule:
    /// `isOwned || ep.isFree || ep.episodeNumber == 1` — pehla episode
    /// hamesha free preview hai, admin ke selected free episodes bhi
    /// sabko (guest/non-purchased) dikhte aur chalte hain. Android
    /// decode me bhi `isFree` key missing ho to pehla episode free
    /// default hota hai (SupabaseDbManager optBoolean("isFree", j==0));
    /// iOS Models decode default false hai, isliye episodeNumber == 1
    /// wala rule yahan zaroori hai warna free episode locked dikhta tha.
    private func isFreeEpisode(_ episode: CourseEpisode) -> Bool {
        episode.isFree || episode.episodeNumber == 1
    }

    private func canWatch(_ episode: CourseEpisode) -> Bool {
        isOwned || isFreeEpisode(episode)
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                topRow
                Text(course.title)
                    .font(.system(size: 20, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                categoryPriceRow
                if !course.description.isEmpty {
                    descriptionSection
                }
                viewsRow
                playerSection
                if course.totalEpisodes > 0 {
                    prevNextRow
                }
                // Materials bhi paid course ka hissa hain: sirf
                // usi account ko jisne buy kiya (free course me
                // studentOwnsCourse true deta hai).
                if isOwned, !course.notesUrl.isEmpty,
                   let notesUrl = StudentFormat.url(course.notesUrl) {
                    materialsButton(notesUrl)
                }
                if !isOwned,
                   let preview = course.episodes.first(where: { isFreeEpisode($0) }) {
                    freePreviewCard(preview)
                }
                if course.totalEpisodes > 0 {
                    progressCard
                }
                buyBlock
                episodesSection
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 100)
        }
        .background(AppTheme.background)
        // Android jaisa: course ke andar shell header nahi dikhta —
        // push hote hi shell header hide + inset 0 kar deta hai,
        // isliye top row seedha status bar ke neeche se shuru hota
        // hai (deep-link cover me bhi inset 0 hai).
        .studentShellHeaderInset()
        .navigationBarHidden(true)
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
                initialDiscount: pendingDiscount,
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
        .sheet(isPresented: $showCoupon) {
            StudentCouponSheet(
                itemTitle: course.title,
                placeholder: "e.g. SAVE20, HALF50, FREE100",
                invalidText: "Invalid coupon code for this course",
                coupon20: course.coupon20,
                coupon50: course.coupon50,
                coupon100: course.coupon100
            ) { discount in
                pendingDiscount = discount
                startBuy()
            }
        }
        .sheet(item: $playingEpisode) { episode in
            StudentVideoPlayerView(
                title: "Ep. \(episode.episodeNumber): \(episode.title)",
                videoUrl: episode.videoUrl
            )
        }
        .alert("Course Locked", isPresented: Binding(
            get: { lockedMessage != nil },
            set: { if !$0 { lockedMessage = nil } }
        )) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(lockedMessage ?? "")
        }
        .onChange(of: auth.currentUser) { user in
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
            await repository.incrementCourseViews(id: course.id)
        }
        .refreshable {
            await repository.refresh()
            await repository.fetchPayments()
            if let user = auth.currentUser {
                await repository.refreshUserData(userId: user.uid)
            }
        }
        .onAppear {
            // Silent switch par bhi video sound aaye (.playback session).
            AudioSessionManager.activatePlayback()
        }
        .onDisappear {
            // Pause yahan mat karo: EpisodeVideoPlayerView ka
            // onDisappear playing episode ko PiP me bhejta hai, warna
            // pause karta hai. Yahan pause karne se PiP trigger miss
            // ho jata (parent ka onDisappear pehle chal sakta hai).
        }
    }

    // MARK: - Top row + category/price (audit §7.1-§7.2)

    private var topRow: some View {
        HStack {
            Button {
                backOrClose()
            } label: {
                HStack(spacing: 4) {
                    Image(systemName: "arrow.left")
                        .font(.system(size: 22, weight: .semibold))
                    Text("Back")
                        .font(.system(size: 14, weight: .semibold))
                }
                .foregroundStyle(AppTheme.textPrimary)
                .padding(.horizontal, 6)
                .padding(.vertical, 6)
            }
            .buttonStyle(.plain)
            Spacer()
            Button {
                backOrClose()
            } label: {
                Image(systemName: "xmark")
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(width: 34, height: 34)
            }
            .buttonStyle(.plain)
        }
        .padding(.top, 4)
    }

    private var categoryPriceRow: some View {
        HStack(alignment: .top) {
            Text("Category: \(course.categoryName.isEmpty ? "General" : course.categoryName)")
                .font(.system(size: 12, weight: .semibold))
                .foregroundStyle(AppTheme.textSecondary)
            Spacer()
            VStack(alignment: .trailing, spacing: 2) {
                HStack(spacing: 6) {
                    Text("Price: \(StudentFormat.price(course.price))")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                    if course.effectiveOriginalPrice > course.price {
                        Text(StudentFormat.price(course.effectiveOriginalPrice))
                            .font(.system(size: 11))
                            .strikethrough()
                            .foregroundStyle(StudentAndroidUI.strikeGrey)
                    }
                    if course.effectiveDiscountPercent > 0 {
                        StudentAndroidDiscountPill(
                            percent: course.effectiveDiscountPercent)
                    }
                }
                Text("Validity : Lifetime")
                    .font(.system(size: 10, weight: .bold))
                    .foregroundStyle(StudentAndroidUI.green16)
            }
        }
    }

    // MARK: - Description + views (audit §7.7, heading/card nahi)

    private var descriptionSection: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(course.description)
                .font(.system(size: 13))
                .foregroundStyle(AppTheme.textSecondary)
                .lineLimit(showFullDescription ? nil : 3)
            Button(showFullDescription ? "Show less" : "...more") {
                showFullDescription.toggle()
            }
            .font(.system(size: 12, weight: .bold))
            .foregroundStyle(AppTheme.textPrimary)
        }
    }

    private var viewsRow: some View {
        HStack(spacing: 5) {
            Image(systemName: "eye.fill")
                .font(.system(size: 15))
            Text(StudentFormat.compactCount(liveViewsCount))
                .font(.system(size: 12, weight: .semibold))
            Text("• \(course.totalEpisodes) episodes")
                .font(.system(size: 11))
        }
        .foregroundStyle(AppTheme.textSecondary)
    }

    // MARK: - Player / locked box (audit §7.4)

    private var playerSection: some View {
        ZStack {
            Color(hex: 0x101216)
            StudentRemoteImage(urlString: course.bannerUrl,
                               systemFallback: "play.rectangle.fill")
            if let episode = selectedEpisode, canWatch(episode),
               StudentFormat.isDirectVideo(episode.videoUrl),
               let inlinePlayer {
                // AVPlayerLayer + PiP + capture protection wala player
                // (EpisodeVideoPlayerView.swift). Back karne par
                // playing episode PiP me chalta rehta hai.
                EpisodeVideoPlayerView(player: inlinePlayer)
            } else if let episode = selectedEpisode, !canWatch(episode) {
                Color.black.opacity(0.53)
                VStack(spacing: 6) {
                    Image(systemName: "lock.fill")
                        .font(.system(size: 40))
                        .foregroundStyle(.white)
                    Text("Course Locked")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundStyle(.white)
                    Text("\(course.totalEpisodes) Episodes Included")
                        .font(.system(size: 12))
                        .foregroundStyle(Color(hex: 0xDDDDDD))
                }
            } else {
                Button {
                    if let episode = selectedEpisode {
                        play(episode)
                    } else if !course.effectiveVideoUrl.isEmpty {
                        play(CourseEpisode(
                            id: course.id + "_main",
                            episodeNumber: 1,
                            title: course.title,
                            videoUrl: course.effectiveVideoUrl,
                            isFree: true
                        ))
                    }
                } label: {
                    ZStack {
                        Circle()
                            .fill(AppTheme.accentCoral)
                            .frame(width: 56, height: 56)
                        Image(systemName: "play.fill")
                            .font(.system(size: 28))
                            .foregroundStyle(.white)
                    }
                }
                .buttonStyle(.plain)
            }
        }
        .frame(maxWidth: .infinity)
        .aspectRatio(16.0 / 9.0, contentMode: .fit)
        .clipped()
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
    }

    // MARK: - Prev/next + materials (audit §7.5-§7.6)

    private var prevNextRow: some View {
        HStack(spacing: 10) {
            Button {
                moveEpisode(by: -1)
            } label: {
                Text("← Prev Episode")
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 10)
                    .overlay(
                        RoundedRectangle(cornerRadius: 10, style: .continuous)
                            .stroke(AppTheme.border, lineWidth: 1)
                    )
            }
            .buttonStyle(.plain)
            .disabled(selectedIndex == 0)
            .opacity(selectedIndex == 0 ? 0.4 : 1)

            Text("Ep. \(selectedIndex + 1) / \(course.totalEpisodes)")
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)

            Button {
                moveEpisode(by: 1)
            } label: {
                Text("Next Episode →")
                    .font(.system(size: 12, weight: .bold))
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 10)
                    .background(AppTheme.brandPrimary)
                    .clipShape(RoundedRectangle(cornerRadius: 10,
                                                style: .continuous))
            }
            .buttonStyle(.plain)
            .disabled(selectedIndex >= course.totalEpisodes - 1)
            .opacity(selectedIndex >= course.totalEpisodes - 1 ? 0.4 : 1)
        }
    }

    private func moveEpisode(by delta: Int) {
        let target = selectedIndex + delta
        guard course.episodes.indices.contains(target) else { return }
        let episode = course.episodes[target]
        selectedEpisodeId = episode.id
        inlinePlayer?.pause()
        inlinePlayer = nil
        if canWatch(episode) {
            play(episode)
        }
    }

    private func materialsButton(_ url: URL) -> some View {
        Link(destination: url) {
            HStack(spacing: 8) {
                Image(systemName: "arrow.down.circle.fill")
                    .font(.system(size: 16))
                Text("Download Episode Materials")
                    .font(.system(size: 13, weight: .semibold))
            }
            .foregroundStyle(AppTheme.textPrimary)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 12)
            .overlay(
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .stroke(AppTheme.border, lineWidth: 1)
            )
        }
    }

    // MARK: - Free preview + progress cards (audit §7.8-§7.9)

    private func freePreviewCard(_ preview: CourseEpisode) -> some View {
        Button {
            play(preview)
        } label: {
            HStack(alignment: .top, spacing: 10) {
                Image(systemName: "play.circle.fill")
                    .font(.system(size: 24))
                    .foregroundStyle(StudentAndroidUI.green16)
                VStack(alignment: .leading, spacing: 3) {
                    Text("FREE PREVIEW EPISODE")
                        .font(.system(size: 11, weight: .heavy))
                        .foregroundStyle(StudentAndroidUI.green16)
                    Text("Ep. \(preview.episodeNumber): \(preview.title)")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                        .multilineTextAlignment(.leading)
                    Text("Enjoying this preview? Buy the full course to unlock all \(course.totalEpisodes) episodes & materials.")
                        .font(.system(size: 11))
                        .foregroundStyle(AppTheme.textSecondary)
                        .multilineTextAlignment(.leading)
                }
                Spacer()
            }
            .padding(14)
            .background(Color(light: 0xE8F5E9, dark: 0x1E2A22))
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    private var progressCard: some View {
        let complete = progressPercent >= 100
        return VStack(alignment: .leading, spacing: 10) {
            HStack(spacing: 8) {
                Image(systemName: complete
                      ? "checkmark.circle.fill" : "graduationcap.fill")
                    .font(.system(size: 20))
                    .foregroundStyle(complete
                                     ? StudentAndroidUI.green16
                                     : AppTheme.brandPrimary)
                Text(complete
                     ? "Course 100% Completed! 🎉" : "Course Watch Progress")
                    .font(.system(size: 13, weight: .bold))
                    .foregroundStyle(complete
                                     ? StudentAndroidUI.green16
                                     : AppTheme.brandPrimary)
                Spacer()
                Text("\(watchedIds.count) / \(course.totalEpisodes) Episodes (\(progressPercent)%)")
                    .font(.system(size: 12, weight: .heavy))
                    .foregroundStyle(AppTheme.textPrimary)
            }
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    RoundedRectangle(cornerRadius: 4, style: .continuous)
                        .fill(Color(hex: 0xD1D5DB))
                    RoundedRectangle(cornerRadius: 4, style: .continuous)
                        .fill(complete
                              ? StudentAndroidUI.green16
                              : AppTheme.brandPrimary)
                        .frame(width: geo.size.width
                               * CGFloat(progressPercent) / 100)
                }
            }
            .frame(height: 6)
        }
        .padding(14)
        .background(complete
                    ? Color(light: 0xE8F5E9, dark: 0x1E2A22)
                    : Color(light: 0xF6F5FF, dark: 0x1E1C38))
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(complete
                        ? Color(hex: 0xA5D6A7)
                        : Color(light: 0xDDD6FE, dark: 0x3B2F75),
                        lineWidth: 1)
        )
    }

    // MARK: - Buy / wait / review block (audit §7.3, §7.10)

    @ViewBuilder
    private var buyBlock: some View {
        if course.isComingSoon {
            HStack(spacing: 8) {
                Image(systemName: "clock.fill")
                    .font(.system(size: 18, weight: .bold))
                Text("Coming Soon")
                    .font(.system(size: 14, weight: .bold))
            }
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 13)
            .background(StudentAndroidUI.amber)
            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        } else if isOwned {
            EmptyView()
        } else if let payment = pendingPayment {
            pendingCard(payment)
        } else {
            VStack(spacing: 8) {
                Button {
                    pendingDiscount = 0
                    startBuy()
                } label: {
                    Text(buyButtonTitle)
                        .font(.system(size: 14, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .padding(.horizontal, 24)
                        .padding(.vertical, 13)
                        .background(StudentAndroidUI.violet)
                        .clipShape(RoundedRectangle(cornerRadius: 26,
                                                    style: .continuous))
                }
                .buttonStyle(.plain)
                Button {
                    showCoupon = true
                } label: {
                    Text("🎟️ Use coupon code")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(StudentAndroidUI.greenDownload)
                }
                .buttonStyle(.plain)
            }
        }
    }

    private var buyButtonTitle: String {
        var title = "Buy Full Course: \(StudentFormat.price(course.price))"
        if course.effectiveDiscountPercent > 0 {
            title += " (\(course.effectiveDiscountPercent)% OFF)"
        }
        return title
    }

    private func startBuy() {
        if auth.currentUser == nil {
            pendingBuy = true
            showAuth = true
        } else {
            showPayment = true
        }
    }

    /// Payment ke ~2 minute tak wait card + countdown, uske baad review card.
    private func pendingCard(_ payment: PaymentRecord) -> some View {
        TimelineView(.periodic(from: .now, by: 1)) { context in
            let elapsed = Int(context.date.timeIntervalSince1970)
                - Int(payment.timestamp / 1000)
            let remaining = 120 - elapsed
            if remaining > 0 {
                VStack(spacing: 8) {
                    HStack(spacing: 8) {
                        Image(systemName: "hourglass")
                            .font(.system(size: 24))
                            .foregroundStyle(Color(hex: 0xE65100))
                        Text("wait for payment confirmation")
                            .font(.system(size: 15, weight: .heavy))
                            .foregroundStyle(Color(hex: 0xE65100))
                    }
                    Text(String(format: "%02d:%02d",
                                remaining / 60, remaining % 60))
                        .font(.system(size: 32, weight: .heavy))
                        .foregroundStyle(Color(hex: 0xBF360C))
                    Text("Admin has been notified. Verification takes ~2 minutes.\nOnce approved, this course unlocks automatically!")
                        .font(.system(size: 12))
                        .foregroundStyle(AppTheme.textSecondary)
                        .multilineTextAlignment(.center)
                }
                .frame(maxWidth: .infinity)
                .padding(16)
                .background(Color(light: 0xFFF8E1, dark: 0x2A2311))
                .clipShape(RoundedRectangle(cornerRadius: 16,
                                            style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                        .stroke(Color(hex: 0xFFB300), lineWidth: 1.5)
                )
            } else {
                VStack(alignment: .leading, spacing: 10) {
                    Text("Verification In Review")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundStyle(Color(hex: 0xE65100))
                    Text("Verification is taking a little longer than expected. Admin is reviewing your payment. You can wait or resubmit verification with your UTR.")
                        .font(.system(size: 12))
                        .foregroundStyle(AppTheme.textSecondary)
                    Button {
                        pendingDiscount = 0
                        showPayment = true
                    } label: {
                        HStack(spacing: 8) {
                            Image(systemName: "arrow.clockwise")
                                .font(.system(size: 14, weight: .bold))
                            Text("Submit for Verification")
                                .font(.system(size: 14, weight: .bold))
                        }
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(StudentAndroidUI.amberDark)
                        .clipShape(RoundedRectangle(cornerRadius: 12,
                                                    style: .continuous))
                    }
                    .buttonStyle(.plain)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(16)
                .background(Color(hex: 0xFFF3E0))
                .clipShape(RoundedRectangle(cornerRadius: 16,
                                            style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 16, style: .continuous)
                        .stroke(Color(hex: 0xFF9800), lineWidth: 1)
                )
            }
        }
    }

    // MARK: - Episodes (audit §7.11-§7.15)

    private var episodesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Course Episodes (\(course.totalEpisodes))")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                Spacer()
                Text("Showing \(min(episodeLimit, filteredEpisodes.count)) of \(filteredEpisodes.count)")
                    .font(.system(size: 12))
                    .foregroundStyle(AppTheme.textSecondary)
            }

            HStack(spacing: 8) {
                Image(systemName: "magnifyingglass")
                    .font(.system(size: 18))
                    .foregroundStyle(AppTheme.textMuted)
                TextField("Search episode (e.g. 5 or Title)...",
                          text: $episodeSearch)
                    .font(.system(size: 12))
                    .autocorrectionDisabled()
                    .textInputAutocapitalization(.never)
                if !episodeSearch.isEmpty {
                    Button {
                        episodeSearch = ""
                    } label: {
                        Image(systemName: "xmark.circle.fill")
                            .font(.system(size: 16))
                            .foregroundStyle(AppTheme.textMuted)
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 12)
            .frame(height: 48)
            .background(AppTheme.surface)
            .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .stroke(AppTheme.border, lineWidth: 1)
            )

            if filteredEpisodes.isEmpty {
                episodeEmptyCard
            } else {
                ForEach(Array(filteredEpisodes.prefix(episodeLimit))) { episode in
                    episodeRow(episode)
                }
                if filteredEpisodes.count > episodeLimit {
                    HStack(spacing: 8) {
                        Button {
                            episodeLimit += 40
                        } label: {
                            HStack(spacing: 6) {
                                Text("Load More Episodes (+40)")
                                    .font(.system(size: 12, weight: .bold))
                                Image(systemName: "arrow.down")
                                    .font(.system(size: 12, weight: .bold))
                            }
                            .foregroundStyle(.white)
                            .frame(maxWidth: .infinity)
                            .frame(height: 44)
                            .background(AppTheme.brandPrimary)
                            .clipShape(RoundedRectangle(cornerRadius: 10,
                                                        style: .continuous))
                        }
                        .buttonStyle(.plain)
                        Button {
                            episodeLimit = filteredEpisodes.count
                        } label: {
                            Text("Show All (\(filteredEpisodes.count))")
                                .font(.system(size: 12, weight: .semibold))
                                .foregroundStyle(AppTheme.textPrimary)
                                .frame(maxWidth: .infinity)
                                .frame(height: 44)
                                .overlay(
                                    RoundedRectangle(cornerRadius: 10,
                                                     style: .continuous)
                                        .stroke(AppTheme.border, lineWidth: 1)
                                )
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
    }

    private var episodeEmptyCard: some View {
        let searching = !episodeSearch
            .trimmingCharacters(in: .whitespaces).isEmpty
        return HStack(spacing: 12) {
            Image(systemName: isOwned ? "play.circle.fill" : "lock.fill")
                .font(.system(size: 24))
                .foregroundStyle(AppTheme.brandPrimary)
            VStack(alignment: .leading, spacing: 2) {
                Text(searching
                     ? "No episodes match '\(episodeSearch)'"
                     : "Full Video Lesson")
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                Text(searching
                     ? "Try searching by episode number or topic keyword"
                     : (isOwned
                        ? "Unlocked & ready to watch"
                        : "Unlock all episodes by purchasing full course"))
                    .font(.system(size: 12))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            Spacer()
        }
        .padding(14)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    private func episodeRow(_ episode: CourseEpisode) -> some View {
        let watchable = canWatch(episode)
        let isWatched = watchedIds.contains(episode.id)
        let isPlaying = selectedEpisode?.id == episode.id && inlinePlayer != nil
        return HStack(spacing: 12) {
            ZStack {
                RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .fill(isPlaying
                          ? AppTheme.brandPrimary
                          : StudentAndroidUI.lavenderBg)
                    .frame(width: 44, height: 44)
                Image(systemName: watchable ? "play.circle.fill" : "lock.fill")
                    .font(.system(size: 22))
                    .foregroundStyle(isPlaying ? .white : AppTheme.brandPrimary)
            }
            VStack(alignment: .leading, spacing: 5) {
                HStack(spacing: 6) {
                    Text("Ep. \(episode.episodeNumber): \(episode.title)")
                        .font(.system(size: 14,
                                      weight: isPlaying ? .bold : .semibold))
                        .foregroundStyle(watchable
                                         ? AppTheme.textPrimary
                                         : AppTheme.textSecondary)
                        .lineLimit(2)
                        .multilineTextAlignment(.leading)
                    // Free episode sabko saaf dikhe (guest bhi) — Android
                    // me play icon vs lock se pata chalta tha, iOS par
                    // FREE pill se visibility pakki.
                    if !isOwned && isFreeEpisode(episode) {
                        Text("FREE")
                            .font(.system(size: 10, weight: .heavy))
                            .foregroundStyle(StudentAndroidUI.green16)
                            .padding(.horizontal, 6)
                            .padding(.vertical, 2)
                            .background(Color(light: 0xE8F5E9, dark: 0x1E2A22))
                            .clipShape(RoundedRectangle(cornerRadius: 4,
                                                        style: .continuous))
                    }
                }
                // Android locked row: sirf lock icon + title, Mark Done nahi.
                if watchable {
                Button {
                    watchedIds = StudentLocalStore.toggleWatched(
                        courseId: course.id, episodeId: episode.id
                    )
                } label: {
                    HStack(spacing: 4) {
                        Image(systemName: "checkmark")
                            .font(.system(size: 13, weight: .bold))
                        Text(isWatched ? "Watched" : "Mark Done")
                            .font(.system(size: 11, weight: .bold))
                    }
                    .foregroundStyle(isWatched
                                     ? Color(hex: 0x2E7D32)
                                     : AppTheme.textSecondary)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .background(isWatched
                                ? Color(hex: 0xE8F5E9)
                                : Color(hex: 0xF1F5F9))
                    .clipShape(RoundedRectangle(cornerRadius: 6,
                                                style: .continuous))
                }
                .buttonStyle(.plain)
                }
            }
            Spacer()
        }
        .padding(12)
        .background(isPlaying
                    ? Color(light: 0xF0EFFF, dark: 0x251E4F)
                    : AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
        .contentShape(Rectangle())
        .onTapGesture {
            if watchable {
                play(episode)
            } else {
                selectedEpisodeId = episode.id
                lockedMessage = "Unlock all episodes by purchasing full course"
            }
        }
    }

    /// Android handleBackOrClose jaisa: episode play ho raha hai to
    /// Back/Close par floating (iOS: Picture-in-Picture) me chalta
    /// rahe. Dismiss se PEHLE PiP start karo, jab player layer abhi
    /// screen par hai — baad me layer hat jane se PiP possible nahi
    /// rehta. Paused hai to kuch nahi hoga, video band ho jayega.
    private func backOrClose() {
        EpisodePiPManager.shared.startPiPIfPlaying()
        dismiss()
    }

    private func play(_ episode: CourseEpisode) {
        selectedEpisodeId = episode.id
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
        // Play se pehle audio session pakka active karo — warna silent
        // switch ON par video bina sound ke chalta tha.
        AudioSessionManager.activatePlayback()
        if StudentFormat.isDirectVideo(episode.videoUrl),
           let url = StudentFormat.url(episode.videoUrl) {
            inlinePlayer?.pause()
            let player = AVPlayer(url: url)
            player.isMuted = false
            player.volume = 1.0
            inlinePlayer = player
            player.play()
        } else {
            playingEpisode = episode
        }
    }
}
