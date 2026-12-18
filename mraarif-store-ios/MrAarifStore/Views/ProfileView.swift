import SwiftUI

// Me tab (Android Profile): guest ho to AuthScreen tab ke andar,
// login ho to profile header, stats, quiz points, watch history,
// My Courses, My Apps, payments history, support chat, settings
// (theme, support links, privacy, check for update), logout.

struct ProfileView: View {
    /// Home avatar se push hone par true (nested NavigationStack avoid).
    var pushMode: Bool = false

    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.openURL) private var openURL

    @AppStorage("student_theme_mode") private var themeMode = "auto"
    @State private var showLogoutConfirm = false
    @State private var showEditName = false
    @State private var editNameInput = ""
    @State private var showPrivacy = false
    @State private var updateMessage: String?
    @State private var watchHistory: [WatchHistoryItem] = []
    @State private var playingHistoryItem: WatchHistoryItem?

    var body: some View {
        if pushMode {
            rootContent
        } else {
            NavigationStack {
                rootContent
            }
            .studentTheme()
        }
    }

    private var rootContent: some View {
        Group {
            if let user = auth.currentUser {
                profileContent(user: user)
            } else {
                AuthView(embedded: true)
                    .navigationTitle("Me")
            }
        }
    }

    // MARK: - Logged-in profile

    private func profileContent(user: AppUser) -> some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                headerSection(user: user)
                statsSection(user: user)
                quizSection
                watchHistorySection
                myCoursesSection(user: user)
                myAppsSection(user: user)
                paymentsSection(user: user)
                settingsSection(user: user)
                Text("Create by MD Aarif")
                    .font(.caption)
                    .foregroundStyle(AppTheme.textMuted)
                    .frame(maxWidth: .infinity)
                    .padding(.top, 4)
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 28)
        }
        .background(AppTheme.background)
        .navigationTitle("Profile")
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Button("Logout") {
                    showLogoutConfirm = true
                }
                .foregroundStyle(AppTheme.accentCoral)
            }
        }
        .confirmationDialog("Logout karna hai?",
                            isPresented: $showLogoutConfirm,
                            titleVisibility: .visible) {
            Button("Logout", role: .destructive) {
                auth.logout()
            }
            Button("Cancel", role: .cancel) {}
        }
        .alert("Edit Name", isPresented: $showEditName) {
            TextField("Your name", text: $editNameInput)
            Button("Save") {
                saveName(user: user)
            }
            Button("Cancel", role: .cancel) {}
        }
        .sheet(isPresented: $showPrivacy) {
            StudentPrivacyView()
        }
        .sheet(item: $playingHistoryItem) { item in
            StudentVideoPlayerView(title: item.episodeTitle,
                                   videoUrl: item.videoUrl)
        }
        .alert("Check for Update", isPresented: Binding(
            get: { updateMessage != nil },
            set: { if !$0 { updateMessage = nil } }
        )) {
            if let url = StudentFormat.url(repository.appSettings.updateDownloadUrl) {
                Button("Update Download karo") {
                    openURL(url)
                }
            }
            Button("Later", role: .cancel) {}
        } message: {
            Text(updateMessage ?? "")
        }
        .task {
            watchHistory = StudentLocalStore.watchHistory()
            await repository.fetchPayments()
            await repository.refreshUserData(userId: user.uid)
        }
        .refreshable {
            await repository.refresh()
            await repository.fetchPayments()
            await repository.refreshUserData(userId: user.uid)
            watchHistory = StudentLocalStore.watchHistory()
        }
    }

    private func headerSection(user: AppUser) -> some View {
        let isPremium = repository.courses.contains {
            repository.studentOwnsCourse($0, user: user) && !$0.isFree
        }
        return VStack(spacing: 10) {
            ZStack {
                Circle()
                    .fill(AppTheme.brandGradient)
                    .frame(width: 84, height: 84)
                Text(String(user.name.prefix(1)).uppercased())
                    .font(.system(size: 34, weight: .bold))
                    .foregroundStyle(.white)
            }
            HStack(spacing: 8) {
                Text(user.name)
                    .font(.title3.bold())
                    .foregroundStyle(AppTheme.textPrimary)
                Button {
                    editNameInput = user.name
                    showEditName = true
                } label: {
                    Image(systemName: "pencil.circle.fill")
                        .foregroundStyle(AppTheme.brandPrimary)
                }
            }
            Text(user.email)
                .font(.subheadline)
                .foregroundStyle(AppTheme.textSecondary)
            StudentBadge(
                text: isPremium ? "⭐ PREMIUM STUDENT" : "📚 ACTIVE LEARNER",
                color: isPremium ? AppTheme.accentGold : AppTheme.brandPrimary
            )
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 20)
        .studentCard()
    }

    private func statsSection(user: AppUser) -> some View {
        let myCourses = repository.courses.filter {
            repository.studentOwnsCourse($0, user: user)
        }
        let lessonsDone = StudentLocalStore.totalWatchedCount(
            courseIds: repository.courses.map(\.id)
        )
        let myApps = repository.storeApps.filter {
            repository.studentOwnsApp($0, user: user)
        }
        return HStack(spacing: 0) {
            statItem(value: "\(myCourses.count)", label: "My Courses")
            statItem(value: "\(lessonsDone)", label: "Lessons Done")
            statItem(value: "\(myApps.count)", label: "Downloads")
        }
        .padding(.vertical, 16)
        .studentCard()
    }

    private func statItem(value: String, label: String) -> some View {
        VStack(spacing: 3) {
            Text(value)
                .font(.title3.bold())
                .foregroundStyle(AppTheme.brandPrimary)
            Text(label)
                .font(.caption)
                .foregroundStyle(AppTheme.textSecondary)
        }
        .frame(maxWidth: .infinity)
    }

    private var quizSection: some View {
        NavigationLink {
            CreatorQuizView()
        } label: {
            HStack(spacing: 14) {
                Image(systemName: "trophy.fill")
                    .font(.title2)
                    .foregroundStyle(AppTheme.accentGold)
                VStack(alignment: .leading, spacing: 2) {
                    Text("Creator Quiz Points")
                        .font(.subheadline.bold())
                        .foregroundStyle(AppTheme.textPrimary)
                    Text("\(StudentLocalStore.quizPoints) pts")
                        .font(.caption)
                        .foregroundStyle(AppTheme.textSecondary)
                }
                Spacer()
                Text("Play Quiz")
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
    }

    @ViewBuilder
    private var watchHistorySection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Watch History")
                    .font(.headline)
                    .foregroundStyle(AppTheme.textPrimary)
                Spacer()
                if !watchHistory.isEmpty {
                    NavigationLink {
                        StudentWatchHistoryView()
                    } label: {
                        Text("View All")
                            .font(.subheadline.bold())
                            .foregroundStyle(AppTheme.brandPrimary)
                    }
                }
            }
            if watchHistory.isEmpty {
                Text("No watched videos yet. Start learning to see history here.")
                    .font(.subheadline)
                    .foregroundStyle(AppTheme.textSecondary)
                    .padding(16)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .studentCard()
            } else {
                ForEach(Array(watchHistory.prefix(3))) { item in
                    historyRow(item)
                }
            }
        }
    }

    private func historyRow(_ item: WatchHistoryItem) -> some View {
        Button {
            playingHistoryItem = item
        } label: {
            HStack(spacing: 12) {
                StudentRemoteImage(urlString: item.thumbnailUrl,
                                   systemFallback: "play.rectangle.fill")
                    .frame(width: 72, height: 48)
                    .clipped()
                    .clipShape(RoundedRectangle(cornerRadius: 10, style: .continuous))
                VStack(alignment: .leading, spacing: 2) {
                    Text(item.episodeTitle)
                        .font(.subheadline.bold())
                        .foregroundStyle(AppTheme.textPrimary)
                        .lineLimit(1)
                        .multilineTextAlignment(.leading)
                    Text(item.courseTitle)
                        .font(.caption)
                        .foregroundStyle(AppTheme.textSecondary)
                        .lineLimit(1)
                    Text("Watched \(StudentFormat.timeAgo(millis: item.watchedTimestamp))")
                        .font(.caption2)
                        .foregroundStyle(AppTheme.textMuted)
                }
                Spacer()
                Image(systemName: "play.circle.fill")
                    .font(.title2)
                    .foregroundStyle(AppTheme.brandPrimary)
            }
            .padding(12)
            .studentCard(cornerRadius: 16)
        }
        .buttonStyle(.plain)
    }

    private func myCoursesSection(user: AppUser) -> some View {
        let myCourses = repository.courses.filter {
            repository.studentOwnsCourse($0, user: user)
        }
        return VStack(alignment: .leading, spacing: 12) {
            Text("My Courses")
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
            if myCourses.isEmpty {
                Text("You haven't unlocked any courses yet. Browse catalog to start watching!")
                    .font(.subheadline)
                    .foregroundStyle(AppTheme.textSecondary)
                    .padding(16)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .studentCard()
            } else {
                ForEach(myCourses) { course in
                    NavigationLink {
                        StudentCourseDetailView(course: course)
                    } label: {
                        HStack(spacing: 12) {
                            StudentRemoteImage(urlString: course.bannerUrl,
                                               systemFallback: "play.rectangle.fill")
                                .frame(width: 84, height: 56)
                                .clipped()
                                .clipShape(RoundedRectangle(cornerRadius: 12,
                                                            style: .continuous))
                            VStack(alignment: .leading, spacing: 3) {
                                Text(course.title)
                                    .font(.subheadline.bold())
                                    .foregroundStyle(AppTheme.textPrimary)
                                    .lineLimit(2)
                                    .multilineTextAlignment(.leading)
                                Text("\(course.totalEpisodes) episodes")
                                    .font(.caption)
                                    .foregroundStyle(AppTheme.textSecondary)
                            }
                            Spacer()
                            Text("Watch Now")
                                .font(.caption.bold())
                                .foregroundStyle(.white)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 7)
                                .background(AppTheme.brandGradient)
                                .clipShape(Capsule())
                        }
                        .padding(12)
                        .studentCard(cornerRadius: 16)
                    }
                    .buttonStyle(.plain)
                }
            }
        }
    }

    private func myAppsSection(user: AppUser) -> some View {
        let myApps = repository.storeApps.filter {
            repository.studentOwnsApp($0, user: user)
        }
        return VStack(alignment: .leading, spacing: 12) {
            Text("My Apps")
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
            if myApps.isEmpty {
                Text("You haven't unlocked any apps yet. Browse catalog to start exploring!")
                    .font(.subheadline)
                    .foregroundStyle(AppTheme.textSecondary)
                    .padding(16)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .studentCard()
            } else {
                ForEach(myApps) { app in
                    NavigationLink {
                        StudentAppDetailView(app: app)
                    } label: {
                        HStack(spacing: 12) {
                            StudentRemoteImage(
                                urlString: app.logo,
                                systemFallback: app.isSoftware
                                    ? "laptopcomputer" : "square.grid.2x2.fill"
                            )
                            .frame(width: 52, height: 52)
                            .clipShape(RoundedRectangle(cornerRadius: 12,
                                                        style: .continuous))
                            VStack(alignment: .leading, spacing: 3) {
                                Text(app.title)
                                    .font(.subheadline.bold())
                                    .foregroundStyle(AppTheme.textPrimary)
                                    .lineLimit(1)
                                    .multilineTextAlignment(.leading)
                                Text(app.category)
                                    .font(.caption)
                                    .foregroundStyle(AppTheme.textSecondary)
                            }
                            Spacer()
                            StudentBadge(text: app.isFree || app.price <= 0
                                         ? "FREE" : "Purchased ✓")
                        }
                        .padding(12)
                        .studentCard(cornerRadius: 16)
                    }
                    .buttonStyle(.plain)
                }
            }
        }
    }

    private func paymentsSection(user: AppUser) -> some View {
        let payments = repository.studentMyPayments(user: user)
            .sorted { $0.timestamp > $1.timestamp }
        return VStack(alignment: .leading, spacing: 12) {
            Text("Payments History")
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
            if payments.isEmpty {
                Text("Abhi koi payment nahi hai.")
                    .font(.subheadline)
                    .foregroundStyle(AppTheme.textSecondary)
                    .padding(16)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .studentCard()
            } else {
                ForEach(payments) { payment in
                    HStack(spacing: 12) {
                        VStack(alignment: .leading, spacing: 3) {
                            Text(payment.courseTitle)
                                .font(.subheadline.bold())
                                .foregroundStyle(AppTheme.textPrimary)
                                .lineLimit(1)
                            Text("UTR: \(payment.utrNumber) • \(StudentFormat.dateText(millis: payment.timestamp))")
                                .font(.caption)
                                .foregroundStyle(AppTheme.textSecondary)
                                .lineLimit(1)
                        }
                        Spacer()
                        VStack(alignment: .trailing, spacing: 4) {
                            Text(StudentFormat.price(payment.amount))
                                .font(.subheadline.bold())
                                .foregroundStyle(AppTheme.textPrimary)
                            StudentBadge(
                                text: payment.status.uppercased(),
                                color: statusColor(payment.status)
                            )
                        }
                    }
                    .padding(14)
                    .studentCard(cornerRadius: 16)
                }
            }
        }
    }

    private func statusColor(_ status: String) -> Color {
        switch status.uppercased() {
        case "APPROVED": return AppTheme.accentSuccess
        case "REJECTED": return AppTheme.accentCoral
        default: return AppTheme.accentGold
        }
    }

    private func settingsSection(user: AppUser) -> some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Account & Settings")
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)

            VStack(spacing: 0) {
                NavigationLink {
                    SupportChatView()
                } label: {
                    settingsRow(icon: "bubble.left.and.bubble.right.fill",
                                title: "Support Chat",
                                subtitle: "Chat live with admin • Instant assistance")
                }
                .buttonStyle(.plain)

                settingsDivider

                VStack(alignment: .leading, spacing: 10) {
                    Label("Theme & Appearance", systemImage: "paintbrush.fill")
                        .font(.subheadline.bold())
                        .foregroundStyle(AppTheme.textPrimary)
                    Picker("Theme", selection: $themeMode) {
                        Text("☀️ Light").tag("light")
                        Text("🌙 Dark").tag("dark")
                        Text("⚙️ Auto").tag("auto")
                    }
                    .pickerStyle(.segmented)
                }
                .padding(16)

                settingsDivider

                Button {
                    showPrivacy = true
                } label: {
                    settingsRow(icon: "hand.raised.fill",
                                title: "Privacy Policy",
                                subtitle: "Aapka data kaise handle hota hai")
                }
                .buttonStyle(.plain)

                settingsDivider

                Button {
                    checkForUpdate()
                } label: {
                    settingsRow(icon: "arrow.down.circle.fill",
                                title: "Check for Update",
                                subtitle: "Latest version: v\(repository.appSettings.latestVersionName)")
                }
                .buttonStyle(.plain)
            }
            .studentCard()

            if !repository.appSettings.supportLinks.isEmpty
                || !repository.appSettings.supportLink.isEmpty {
                Text("Support & Help")
                    .font(.headline)
                    .foregroundStyle(AppTheme.textPrimary)
                    .padding(.top, 6)
                VStack(spacing: 0) {
                    ForEach(repository.appSettings.supportLinks) { link in
                        if let url = StudentFormat.url(link.url) {
                            Link(destination: url) {
                                settingsRow(icon: "link.circle.fill",
                                            title: link.title.isEmpty
                                                ? "Official Support" : link.title,
                                            subtitle: link.url)
                            }
                            settingsDivider
                        }
                    }
                    if !repository.appSettings.supportLink.isEmpty,
                       let url = StudentFormat.url(repository.appSettings.supportLink) {
                        Link(destination: url) {
                            settingsRow(icon: "lifepreserver.fill",
                                        title: "Official Support",
                                        subtitle: repository.appSettings.supportLink)
                        }
                    }
                }
                .studentCard()
            }
        }
    }

    private var settingsDivider: some View {
        Rectangle()
            .fill(AppTheme.border)
            .frame(height: 1)
            .padding(.horizontal, 16)
    }

    private func settingsRow(icon: String, title: String, subtitle: String) -> some View {
        HStack(spacing: 14) {
            Image(systemName: icon)
                .font(.title3)
                .foregroundStyle(AppTheme.brandPrimary)
                .frame(width: 32)
            VStack(alignment: .leading, spacing: 2) {
                Text(title)
                    .font(.subheadline.bold())
                    .foregroundStyle(AppTheme.textPrimary)
                Text(subtitle)
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
                    .lineLimit(1)
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(.caption.bold())
                .foregroundStyle(AppTheme.textMuted)
        }
        .padding(16)
        .contentShape(Rectangle())
    }

    // MARK: - Actions

    private func saveName(user: AppUser) {
        let newName = editNameInput.trimmingCharacters(in: .whitespaces)
        guard !newName.isEmpty else { return }
        auth.updateCurrentUserName(newName)
        Task {
            await repository.studentUpdateUserName(user: user, newName: newName)
        }
    }

    private func checkForUpdate() {
        let settings = repository.appSettings
        let currentVersion = Bundle.main.infoDictionary?["CFBundleShortVersionString"]
            as? String ?? "1.0"
        if settings.latestVersionName.compare(currentVersion, options: .numeric)
            == .orderedDescending {
            var message = "Current: v\(currentVersion) • Latest: v\(settings.latestVersionName)"
            if !settings.updateReleaseNotes.isEmpty {
                message += "\n\nWhat's New in v\(settings.latestVersionName):\n\(settings.updateReleaseNotes)"
            }
            if settings.updateDownloadUrl.isEmpty {
                message += "\n\nUpdate link abhi available nahi hai."
            }
            updateMessage = message
        } else {
            updateMessage = "You have the latest version installed (v\(currentVersion))."
        }
    }
}

// MARK: - Watch history full list

struct StudentWatchHistoryView: View {
    @State private var items: [WatchHistoryItem] = []
    @State private var playingItem: WatchHistoryItem?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if items.isEmpty {
                    StudentEmptyState(
                        systemImage: "clock.arrow.circlepath",
                        title: "Your Watch History is Empty",
                        detail: "Videos and course episodes you play will appear here."
                    )
                    .padding(.top, 40)
                } else {
                    ForEach(items) { item in
                        Button {
                            playingItem = item
                        } label: {
                            HStack(spacing: 12) {
                                StudentRemoteImage(urlString: item.thumbnailUrl,
                                                   systemFallback: "play.rectangle.fill")
                                    .frame(width: 84, height: 56)
                                    .clipped()
                                    .clipShape(RoundedRectangle(cornerRadius: 12,
                                                                style: .continuous))
                                VStack(alignment: .leading, spacing: 3) {
                                    Text(item.episodeTitle)
                                        .font(.subheadline.bold())
                                        .foregroundStyle(AppTheme.textPrimary)
                                        .lineLimit(2)
                                        .multilineTextAlignment(.leading)
                                    Text(item.courseTitle)
                                        .font(.caption)
                                        .foregroundStyle(AppTheme.textSecondary)
                                    Text("Watched \(StudentFormat.timeAgo(millis: item.watchedTimestamp))")
                                        .font(.caption2)
                                        .foregroundStyle(AppTheme.textMuted)
                                }
                                Spacer()
                                Image(systemName: "play.circle.fill")
                                    .font(.title2)
                                    .foregroundStyle(AppTheme.brandPrimary)
                            }
                            .padding(12)
                            .studentCard(cornerRadius: 16)
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .navigationTitle("Full Watch History")
        .toolbar {
            if !items.isEmpty {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("Clear", role: .destructive) {
                        StudentLocalStore.clearWatchHistory()
                        items = []
                    }
                }
            }
        }
        .sheet(item: $playingItem) { item in
            StudentVideoPlayerView(title: item.episodeTitle,
                                   videoUrl: item.videoUrl)
        }
        .onAppear {
            items = StudentLocalStore.watchHistory()
        }
    }
}

// MARK: - Privacy policy

struct StudentPrivacyView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        NavigationStack {
            ScrollView {
                Text(repository.appSettings.policyText.isEmpty
                     ? "Welcome to our learning platform. We protect your privacy and ensure your personal data is handled securely."
                     : repository.appSettings.policyText)
                    .font(.body)
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(20)
            }
            .background(AppTheme.background)
            .navigationTitle("Privacy Policy")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Band karo") { dismiss() }
                }
            }
        }
    }
}
