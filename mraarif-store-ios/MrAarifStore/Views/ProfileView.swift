import SwiftUI
import PhotosUI

// Me tab (Android StudentProfileTab order): Profile header row -> header
// card -> stats card -> quiz points card -> Watch History -> My Courses
// -> My Apps -> Downloads card -> Account & Settings (alag-alag cards)
// -> "Create by MD Aarif". Payments History profile par nahi hai (§8.10).
// Guest = Auth screen, koi header nahi.

struct ProfileView: View {
    /// Home avatar se push hone par true (nested NavigationStack avoid).
    var pushMode: Bool = false

    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.openURL) private var openURL
    @Environment(\.dismiss) private var dismiss
    @Environment(\.colorScheme) private var colorScheme

    @AppStorage("student_theme_mode") private var themeMode = "auto"
    @State private var showEditName = false
    @State private var editNameInput = ""
    @State private var showPrivacy = false
    @State private var showSupportChannels = false
    @State private var showDownloads = false
    @State private var showUpdateDialog = false
    @State private var supportToast = false
    @State private var watchHistory: [WatchHistoryItem] = []
    @State private var playingHistoryItem: WatchHistoryItem?
    @State private var showHistoryLocked = false
    @State private var avatarItem: PhotosPickerItem?
    @State private var avatarData: Data? = UserDefaults.standard
        .data(forKey: "student_avatar_data")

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
            }
        }
    }

    // MARK: - Logged-in profile

    private func profileContent(user: AppUser) -> some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                profileHeaderRow
                headerSection(user: user)
                statsSection(user: user)
                quizSection
                watchHistorySection
                myCoursesSection(user: user)
                myAppsSection(user: user)
                downloadsCard
                settingsSection
                Text("Create by MD Aarif")
                    .font(.system(size: 12))
                    .foregroundStyle(AppTheme.textMuted)
                    .frame(maxWidth: .infinity)
                    .padding(.top, 4)
            }
            .padding(.horizontal, 16)
            .padding(.top, 16)
            .padding(.bottom, 100)
        }
        .background(AppTheme.background)
        // Profile ka apna in-content header hai; system nav bar hide
        // (do nav bar na banein). Pushed screens apna ek custom back
        // dikhati hain, edge swipe-back enabler se chalu rehta hai.
        .toolbar(.hidden, for: .navigationBar)
        .navigationBarBackButtonHidden(true)
        .background(StudentSwipeBackEnabler())
        .alert("Edit Name", isPresented: $showEditName) {
            TextField("Your name", text: $editNameInput)
            Button("Save") {
                saveName(user: user)
            }
            Button("Cancel", role: .cancel) {}
        }
        .alert("Support links not configured by admin yet",
               isPresented: $supportToast) {
            Button("OK", role: .cancel) {}
        }
        .sheet(isPresented: $showPrivacy) {
            StudentPrivacyView()
        }
        .sheet(isPresented: $showSupportChannels) {
            StudentSupportChannelsView()
        }
        .sheet(isPresented: $showDownloads) {
            StudentDownloadsView()
        }
        .sheet(isPresented: $showUpdateDialog) {
            StudentUpdateDialogView()
        }
        .sheet(item: $playingHistoryItem) { item in
            StudentVideoPlayerView(title: item.episodeTitle,
                                   videoUrl: item.videoUrl)
        }
        .alert("Course Locked", isPresented: $showHistoryLocked) {
            Button("OK", role: .cancel) {}
        } message: {
            Text("Ye episode sirf usi account se chalega jisne course buy kiya hai.")
        }
        .onChange(of: avatarItem) { item in
            guard let item else { return }
            Task {
                if let data = try? await item.loadTransferable(type: Data.self) {
                    avatarData = data
                    UserDefaults.standard.set(data,
                                              forKey: "student_avatar_data")
                }
            }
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

    // Audit §8.1: in-content header + red logout pill, confirm nahi.
    private var profileHeaderRow: some View {
        HStack {
            // Push hone par (pushMode) ek hi custom back; tab root par
            // back nahi (wahan dock se tab badalta hai). Pehle pushMode
            // me koi back hi nahi tha — stuck ho sakta tha.
            if pushMode {
                Button {
                    dismiss()
                } label: {
                    Image(systemName: "arrow.left")
                        .font(.system(size: 20, weight: .semibold))
                        .foregroundStyle(AppTheme.textPrimary)
                        .frame(width: 44, height: 44)
                        .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
                .accessibilityLabel("Back")
            }
            Text("Profile")
                .font(.system(size: 22, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            Spacer()
            Button {
                auth.logout()
            } label: {
                HStack(spacing: 5) {
                    Image(systemName: "rectangle.portrait.and.arrow.right")
                        .font(.system(size: 16, weight: .bold))
                    Text("Logout")
                        .font(.system(size: 13, weight: .bold))
                }
                .foregroundStyle(Color(hex: 0xDC2626))
                .padding(.horizontal, 14)
                .padding(.vertical, 7)
                .background(Color(hex: 0xFEE2E2))
                .clipShape(RoundedRectangle(cornerRadius: 20,
                                            style: .continuous))
            }
            .buttonStyle(.plain)
        }
    }

    // Audit §8.2.
    private func headerSection(user: AppUser) -> some View {
        let isPremium = repository.courses.contains {
            repository.studentOwnsCourse($0, user: user) && !$0.isFree
        }
        let displayName = user.name.trimmingCharacters(in: .whitespaces).isEmpty
            ? "Student" : user.name
        return VStack(spacing: 0) {
            ZStack(alignment: .bottomTrailing) {
                ZStack {
                    Circle()
                        .fill(AppTheme.brandGradient)
                        .frame(width: 92, height: 92)
                    if let avatarData, let uiImage = UIImage(data: avatarData) {
                        Image(uiImage: uiImage)
                            .resizable()
                            .scaledToFill()
                            .frame(width: 92, height: 92)
                            .clipShape(Circle())
                    } else if displayName == "Student" {
                        Image(systemName: "person.fill")
                            .font(.system(size: 46))
                            .foregroundStyle(.white)
                    } else {
                        Text(String(displayName.prefix(1)).uppercased())
                            .font(.system(size: 38, weight: .bold))
                            .foregroundStyle(.white)
                    }
                }
                PhotosPicker(selection: $avatarItem, matching: .images) {
                    ZStack {
                        Circle()
                            .fill(AppTheme.brandPrimary)
                            .frame(width: 30, height: 30)
                        Image(systemName: "camera.fill")
                            .font(.system(size: 15))
                            .foregroundStyle(.white)
                    }
                }
            }
            .padding(.bottom, 14)

            HStack(spacing: 6) {
                Text(displayName)
                    .font(.system(size: 20, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                Button {
                    editNameInput = user.name
                    showEditName = true
                } label: {
                    Image(systemName: "pencil")
                        .font(.system(size: 18))
                        .foregroundStyle(AppTheme.brandPrimary)
                        .frame(width: 28, height: 28)
                }
                .buttonStyle(.plain)
            }
            Text(user.email.isEmpty ? "student@example.com" : user.email)
                .font(.system(size: 13))
                .foregroundStyle(AppTheme.textSecondary)
                .padding(.top, 2)
            Text(isPremium ? "⭐ PREMIUM STUDENT" : "📚 ACTIVE LEARNER")
                .font(.system(size: 11, weight: .bold))
                .foregroundStyle(AppTheme.brandPrimary)
                .padding(.horizontal, 12)
                .padding(.vertical, 5)
                .background(StudentAndroidUI.lavenderBg)
                .clipShape(RoundedRectangle(cornerRadius: 20,
                                            style: .continuous))
                .padding(.top, 8)

            HStack(spacing: 10) {
                Button {
                    editNameInput = user.name
                    showEditName = true
                } label: {
                    HStack(spacing: 6) {
                        Image(systemName: "pencil")
                            .font(.system(size: 15, weight: .bold))
                        Text("Edit Name")
                            .font(.system(size: 12, weight: .bold))
                    }
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 11)
                    .overlay(
                        RoundedRectangle(cornerRadius: 12, style: .continuous)
                            .stroke(AppTheme.border, lineWidth: 1)
                    )
                }
                .buttonStyle(.plain)

                PhotosPicker(selection: $avatarItem, matching: .images) {
                    HStack(spacing: 6) {
                        Image(systemName: "camera.fill")
                            .font(.system(size: 15, weight: .bold))
                        Text("Set Avatar")
                            .font(.system(size: 12, weight: .bold))
                    }
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 11)
                    .background(AppTheme.brandGradient)
                    .clipShape(RoundedRectangle(cornerRadius: 12,
                                                style: .continuous))
                }
            }
            .padding(.top, 16)
        }
        .frame(maxWidth: .infinity)
        .padding(24)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    // Audit §8.3: 2 column, pehla label "Watch Now".
    private func statsSection(user: AppUser) -> some View {
        let ownedCourses = repository.courses.filter {
            repository.studentOwnsCourse($0, user: user)
        }
        let lessonsDone = StudentLocalStore.totalWatchedCount(
            courseIds: repository.courses.map(\.id)
        )
        return HStack(spacing: 0) {
            statItem(value: "\(ownedCourses.count)", label: "Watch Now")
            Rectangle()
                .fill(Color(light: 0xEFF0F6, dark: 0x2D2D44))
                .frame(width: 1, height: 30)
            statItem(value: "\(lessonsDone)", label: "Lessons Done")
        }
        .padding(.vertical, 16)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 18, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    private func statItem(value: String, label: String) -> some View {
        VStack(spacing: 3) {
            Text(value)
                .font(.system(size: 20, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            Text(label)
                .font(.system(size: 11))
                .foregroundStyle(AppTheme.textSecondary)
        }
        .frame(maxWidth: .infinity)
    }

    // Audit §8.4: amber quiz points card.
    private var quizSection: some View {
        NavigationLink {
            CreatorQuizView()
        } label: {
            HStack(spacing: 12) {
                ZStack {
                    Circle()
                        .fill(Color(hex: 0xFEF3C7))
                        .frame(width: 48, height: 48)
                    Text("⭐")
                        .font(.system(size: 22))
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text("Creator Quiz Points")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(Color(hex: 0x92400E))
                    Text("\(StudentLocalStore.quizPoints) Points")
                        .font(.system(size: 18, weight: .black))
                        .foregroundStyle(StudentAndroidUI.amberDark)
                }
                Spacer()
                Text("Play Quiz")
                    .font(.system(size: 13, weight: .bold))
                    .foregroundStyle(.white)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 7)
                    .background(StudentAndroidUI.amberDark)
                    .clipShape(Capsule())
            }
            .padding(16)
            .background(Color(hex: 0xFFFBEB))
            .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .stroke(Color(hex: 0xFDE68A), lineWidth: 1.2)
            )
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    // Audit §8.5 section header.
    private func sectionHeader(icon: String, title: String, count: Int,
                               destination: AnyView?) -> some View {
        HStack(spacing: 6) {
            Image(systemName: icon)
                .font(.system(size: 20))
                .foregroundStyle(AppTheme.brandPrimary)
            Text(title)
                .font(.system(size: 17, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            Text("(\(count))")
                .font(.system(size: 13, weight: .semibold))
                .foregroundStyle(AppTheme.textSecondary)
            Spacer()
            if let destination {
                NavigationLink {
                    destination
                } label: {
                    HStack(spacing: 2) {
                        Text("View All")
                            .font(.system(size: 13, weight: .bold))
                        Image(systemName: "chevron.right")
                            .font(.system(size: 13, weight: .bold))
                            .frame(width: 18, height: 18)
                    }
                    .foregroundStyle(AppTheme.brandPrimary)
                }
                .buttonStyle(.plain)
            }
        }
    }

    private func emptyCard(icon: String, text: String) -> some View {
        HStack(spacing: 12) {
            ZStack {
                Circle()
                    .fill(Color(hex: 0xF1F5F9))
                    .frame(width: 44, height: 44)
                Image(systemName: icon)
                    .font(.system(size: 20))
                    .foregroundStyle(AppTheme.brandPrimary)
            }
            Text(text)
                .font(.system(size: 12))
                .foregroundStyle(AppTheme.textSecondary)
                .multilineTextAlignment(.leading)
            Spacer()
        }
        .padding(14)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    // Audit §8.6: horizontal watch history cards, latest 10.
    @ViewBuilder
    private var watchHistorySection: some View {
        VStack(alignment: .leading, spacing: 12) {
            sectionHeader(icon: "clock.arrow.circlepath",
                          title: "Watch History",
                          count: watchHistory.count,
                          destination: AnyView(StudentWatchHistoryView()))
            if watchHistory.isEmpty {
                emptyCard(
                    icon: "play.fill",
                    text: "No watched videos yet. Start learning to see history here."
                )
            } else {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 10) {
                        ForEach(Array(watchHistory.prefix(10))) { item in
                            Button {
                                // Paid episode sirf usi account se
                                // chalega jisne course buy kiya hai.
                                if repository.studentCanWatchHistory(
                                    item, user: auth.currentUser) {
                                    playingHistoryItem = item
                                } else {
                                    showHistoryLocked = true
                                }
                            } label: {
                                historyCard(item)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }
        }
    }

    private func historyCard(_ item: WatchHistoryItem) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            ZStack {
                Color(hex: 0x0F172A)
                StudentRemoteImage(urlString: item.thumbnailUrl,
                                   systemFallback: "play.rectangle.fill")
                ZStack {
                    Circle()
                        .fill(Color.black.opacity(0.6))
                        .frame(width: 36, height: 36)
                    Image(systemName: "play.fill")
                        .font(.system(size: 18))
                        .foregroundStyle(.white)
                }
                if !item.durationText.isEmpty {
                    VStack {
                        Spacer()
                        HStack {
                            Spacer()
                            Text(item.durationText)
                                .font(.system(size: 9, weight: .bold))
                                .foregroundStyle(.white)
                                .padding(.horizontal, 5)
                                .padding(.vertical, 2)
                                .background(Color.black.opacity(0.8))
                                .clipShape(RoundedRectangle(
                                    cornerRadius: 4, style: .continuous))
                        }
                    }
                    .padding(6)
                }
            }
            .frame(height: 84)
            .clipped()
            VStack(alignment: .leading, spacing: 2) {
                Text(item.episodeTitle)
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(2)
                    .multilineTextAlignment(.leading)
                Text(item.courseTitle)
                    .font(.system(size: 10))
                    .foregroundStyle(AppTheme.textSecondary)
                    .lineLimit(1)
            }
            .padding(8)
            Spacer(minLength: 0)
        }
        .frame(width: 150, height: 150)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }

    // Audit §8.7.
    private func myCoursesSection(user: AppUser) -> some View {
        let myCourses = repository.courses.filter {
            repository.studentOwnsCourse($0, user: user)
        }
        return VStack(alignment: .leading, spacing: 12) {
            sectionHeader(icon: "graduationcap.fill", title: "My Courses",
                          count: myCourses.count,
                          destination: AnyView(StudentCoursesListView()))
            if myCourses.isEmpty {
                emptyCard(
                    icon: "graduationcap.fill",
                    text: "You haven't unlocked any courses yet. Browse catalog to start watching!"
                )
            } else {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 10) {
                        ForEach(myCourses) { course in
                            NavigationLink {
                                StudentCourseDetailView(course: course)
                            } label: {
                                myCourseCard(course)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }
        }
    }

    private func myCourseCard(_ course: Course) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            ZStack {
                Color(hex: 0x0F172A)
                StudentRemoteImage(urlString: course.bannerUrl,
                                   systemFallback: "play.rectangle.fill")
                ZStack {
                    Circle()
                        .fill(Color.black.opacity(0.6))
                        .frame(width: 36, height: 36)
                    Image(systemName: "play.fill")
                        .font(.system(size: 18))
                        .foregroundStyle(.white)
                }
                VStack {
                    Spacer()
                    HStack {
                        Spacer()
                        Text("\(course.totalEpisodes) eps")
                            .font(.system(size: 9, weight: .bold))
                            .foregroundStyle(.white)
                            .padding(.horizontal, 5)
                            .padding(.vertical, 2)
                            .background(Color.black.opacity(0.8))
                            .clipShape(RoundedRectangle(cornerRadius: 4,
                                                        style: .continuous))
                    }
                }
                .padding(6)
            }
            .frame(height: 84)
            .clipped()
            VStack(alignment: .leading, spacing: 2) {
                Text(course.title)
                    .font(.system(size: 11, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(2)
                    .multilineTextAlignment(.leading)
                Text(course.categoryName.isEmpty
                     ? "Master Course" : course.categoryName)
                    .font(.system(size: 10))
                    .foregroundStyle(AppTheme.textSecondary)
                    .lineLimit(1)
            }
            .padding(8)
            Spacer(minLength: 0)
        }
        .frame(width: 150, height: 150)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }

    // Audit §8.8.
    private func myAppsSection(user: AppUser) -> some View {
        let myApps = repository.storeApps.filter {
            repository.studentOwnsApp($0, user: user)
        }
        return VStack(alignment: .leading, spacing: 12) {
            sectionHeader(icon: "square.grid.2x2.fill", title: "My Apps",
                          count: myApps.count,
                          destination: AnyView(StudentAppsListView(isSoftware: false)))
            if myApps.isEmpty {
                emptyCard(
                    icon: "square.grid.2x2.fill",
                    text: "You haven't unlocked any apps yet. Browse catalog to start exploring!"
                )
            } else {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 10) {
                        ForEach(myApps) { app in
                            NavigationLink {
                                StudentAppDetailView(app: app)
                            } label: {
                                myAppCard(app)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }
        }
    }

    private func myAppCard(_ app: StoreApp) -> some View {
        VStack(alignment: .leading, spacing: 0) {
            ZStack {
                Color(hex: 0xF3F4F6)
                if app.logo.isEmpty {
                    Text(String(app.title.prefix(1)).uppercased())
                        .font(.system(size: 24, weight: .black))
                        .foregroundStyle(StudentAndroidUI.greenDownload)
                } else {
                    StudentRemoteImage(urlString: app.logo,
                                       systemFallback: "square.grid.2x2.fill")
                }
            }
            .frame(height: 84)
            .clipped()
            VStack(alignment: .leading, spacing: 2) {
                Text(app.title)
                    .font(.system(size: 11, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(1)
                    .multilineTextAlignment(.leading)
                Text(app.isFree || app.price <= 0
                     ? "Free App" : "Purchased ✓")
                    .font(.system(size: 10, weight: .semibold))
                    .foregroundStyle(StudentAndroidUI.green16)
            }
            .padding(8)
            Spacer(minLength: 0)
        }
        .frame(width: 120, height: 140)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }

    // Audit §8.9 Downloads card.
    private var downloadsCard: some View {
        Button {
            showDownloads = true
        } label: {
            HStack(spacing: 12) {
                ZStack {
                    Circle()
                        .fill(Color(hex: 0xE0F2E9))
                        .frame(width: 44, height: 44)
                    Image(systemName: "arrow.down.circle.fill")
                        .font(.system(size: 20))
                        .foregroundStyle(Color(hex: 0x0A8F3D))
                }
                VStack(alignment: .leading, spacing: 2) {
                    HStack(spacing: 6) {
                        Text("Downloads")
                            .font(.system(size: 15, weight: .bold))
                            .foregroundStyle(AppTheme.textPrimary)
                        Text("0")
                            .font(.system(size: 10, weight: .bold))
                            .foregroundStyle(Color(hex: 0x0A8F3D))
                            .padding(.horizontal, 6)
                            .padding(.vertical, 2)
                            .background(Color(hex: 0xDCFCE7))
                            .clipShape(RoundedRectangle(cornerRadius: 6,
                                                        style: .continuous))
                    }
                    Text("Saved in-app downloads")
                        .font(.system(size: 12))
                        .foregroundStyle(AppTheme.textSecondary)
                }
                Spacer()
                Image(systemName: "chevron.right")
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(AppTheme.textMuted)
            }
            .padding(16)
            .background(AppTheme.surface)
            .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .stroke(StudentAndroidUI.slateBorder, lineWidth: 1.2)
            )
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    // MARK: - Account & Settings (audit §8.11-§8.14, alag-alag cards)

    private var settingsSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Account & Settings")
                .font(.system(size: 17, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)

            themeCard

            NavigationLink {
                SupportChatView()
            } label: {
                settingsCard(
                    icon: "envelope.fill",
                    iconBg: Color(hex: 0xEEF2FF),
                    iconColor: AppTheme.brandPrimary,
                    title: "Support Chat",
                    badge: ("Direct Admin", Color(hex: 0xDCFCE7),
                            StudentAndroidUI.green16),
                    subtitle: "Chat live with admin • Instant assistance",
                    borderColor: Color(hex: 0xE0E7FF)
                )
            }
            .buttonStyle(.plain)

            Button {
                if repository.appSettings.supportLinks.isEmpty
                    && repository.appSettings.supportLink.isEmpty {
                    supportToast = true
                } else {
                    showSupportChannels = true
                }
            } label: {
                settingsCard(
                    icon: "headphones",
                    iconBg: StudentAndroidUI.lavenderBg,
                    iconColor: AppTheme.brandPrimary,
                    title: "Support & Help",
                    badge: nil,
                    subtitle: supportSubtitle,
                    borderColor: AppTheme.border
                )
            }
            .buttonStyle(.plain)

            Button {
                showPrivacy = true
            } label: {
                settingsCard(
                    icon: "shield.fill",
                    iconBg: StudentAndroidUI.lavenderBg,
                    iconColor: AppTheme.brandPrimary,
                    title: "Privacy Policy",
                    badge: nil,
                    subtitle: nil,
                    borderColor: AppTheme.border
                )
            }
            .buttonStyle(.plain)

            Button {
                showUpdateDialog = true
            } label: {
                settingsCard(
                    icon: "arrow.down.circle.fill",
                    iconBg: StudentAndroidUI.lavenderBg,
                    iconColor: AppTheme.brandPrimary,
                    title: "Check for Update",
                    badge: ("v\(repository.appSettings.latestVersionName)",
                            Color(hex: 0xDCFCE7), StudentAndroidUI.green16),
                    subtitle: "Current: v\(currentVersion) • Latest: v\(repository.appSettings.latestVersionName)",
                    borderColor: StudentAndroidUI.slateBorder
                )
            }
            .buttonStyle(.plain)
        }
    }

    private var currentVersion: String {
        Bundle.main.infoDictionary?["CFBundleShortVersionString"]
            as? String ?? "1.0"
    }

    private var supportSubtitle: String {
        let count = repository.appSettings.supportLinks.count
            + (repository.appSettings.supportLink.isEmpty ? 0 : 1)
        if count > 1 { return "\(count) Support Channels Configured" }
        if count == 1 { return "1 Support Channel Available" }
        return "Contact Admin Support"
    }

    private func settingsCard(
        icon: String, iconBg: Color, iconColor: Color, title: String,
        badge: (String, Color, Color)?, subtitle: String?,
        borderColor: Color
    ) -> some View {
        HStack(spacing: 12) {
            ZStack {
                Circle()
                    .fill(iconBg)
                    .frame(width: 40, height: 40)
                Image(systemName: icon)
                    .font(.system(size: 20))
                    .foregroundStyle(iconColor)
            }
            VStack(alignment: .leading, spacing: 2) {
                HStack(spacing: 6) {
                    Text(title)
                        .font(.system(size: 15, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                    if let badge {
                        Text(badge.0)
                            .font(.system(size: 10, weight: .bold))
                            .foregroundStyle(badge.2)
                            .padding(.horizontal, 6)
                            .padding(.vertical, 2)
                            .background(badge.1)
                            .clipShape(RoundedRectangle(cornerRadius: 6,
                                                        style: .continuous))
                    }
                }
                if let subtitle {
                    Text(subtitle)
                        .font(.system(size: 12))
                        .foregroundStyle(AppTheme.textSecondary)
                        .lineLimit(1)
                }
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(AppTheme.textMuted)
        }
        .padding(16)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(borderColor, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }

    // Audit §8.12.
    private var themeCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 12) {
                ZStack {
                    Circle()
                        .fill(colorScheme == .dark
                              ? Color(hex: 0x312E81)
                              : Color(hex: 0xFEF3C7))
                        .frame(width: 40, height: 40)
                    Image(systemName: colorScheme == .dark
                          ? "moon.fill" : "sun.max.fill")
                        .font(.system(size: 20))
                        .foregroundStyle(colorScheme == .dark
                                         ? Color(hex: 0xA5B4FC)
                                         : StudentAndroidUI.amberDark)
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text("Theme & Appearance")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                    Text(themeSubtitle)
                        .font(.system(size: 12))
                        .foregroundStyle(AppTheme.textSecondary)
                }
                Spacer()
            }
            HStack(spacing: 8) {
                themeChip("☀️ Light", value: "light")
                themeChip("🌙 Dark", value: "dark")
                themeChip("⚙️ Auto", value: "auto")
            }
        }
        .padding(16)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    private var themeSubtitle: String {
        switch themeMode {
        case "dark": return "Dark Mode Active 🌙"
        case "light": return "Light Mode Active ☀️"
        default: return "System Default ⚙️"
        }
    }

    private func themeChip(_ title: String, value: String) -> some View {
        let isSelected = themeMode == value
        return Button {
            themeMode = value
        } label: {
            Text(title)
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(isSelected ? .white : AppTheme.textPrimary)
                .padding(.horizontal, 14)
                .padding(.vertical, 8)
                .background(isSelected
                            ? StudentAndroidUI.violet
                            : AppTheme.chipBackground)
                .clipShape(Capsule())
                .overlay(
                    Capsule().stroke(AppTheme.border, lineWidth: 1)
                )
        }
        .buttonStyle(.plain)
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
}

// MARK: - My Downloads sheet (audit §8.15)

struct StudentDownloadsView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL

    var body: some View {
        VStack(alignment: .leading, spacing: 16) {
            HStack(spacing: 12) {
                ZStack {
                    Circle()
                        .fill(Color(hex: 0xE0F2E9))
                        .frame(width: 44, height: 44)
                    Image(systemName: "arrow.down.circle.fill")
                        .font(.system(size: 20))
                        .foregroundStyle(Color(hex: 0x0A8F3D))
                }
                VStack(alignment: .leading, spacing: 2) {
                    HStack(spacing: 6) {
                        Text("My Downloads")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundStyle(AppTheme.textPrimary)
                        Text("0")
                            .font(.system(size: 10, weight: .bold))
                            .foregroundStyle(AppTheme.brandPrimary)
                            .padding(.horizontal, 6)
                            .padding(.vertical, 2)
                            .background(StudentAndroidUI.lavenderBg)
                            .clipShape(RoundedRectangle(cornerRadius: 6,
                                                        style: .continuous))
                    }
                    Text("Saved in device Downloads folder")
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
                        .frame(width: 36, height: 36)
                }
                .buttonStyle(.plain)
            }

            HStack(spacing: 10) {
                Button {
                    if let url = URL(string: "shareddocuments://") {
                        openURL(url)
                    }
                } label: {
                    Text("📁 Open Device Files")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .overlay(
                            RoundedRectangle(cornerRadius: 12,
                                             style: .continuous)
                                .stroke(AppTheme.border, lineWidth: 1)
                        )
                }
                .buttonStyle(.plain)
                Button {
                    let link = repository.appSettings.supportLink.isEmpty
                        ? repository.appSettings.updateDownloadUrl
                        : repository.appSettings.supportLink
                    if let url = StudentFormat.url(link) {
                        openURL(url)
                    }
                } label: {
                    Text("Web Downloader ↗")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 12)
                        .background(Color(hex: 0x0A8F3D))
                        .clipShape(RoundedRectangle(cornerRadius: 12,
                                                    style: .continuous))
                }
                .buttonStyle(.plain)
            }

            VStack(spacing: 10) {
                ZStack {
                    Circle()
                        .fill(StudentAndroidUI.lavenderBg)
                        .frame(width: 72, height: 72)
                    Image(systemName: "arrow.down.circle.fill")
                        .font(.system(size: 36))
                        .foregroundStyle(AppTheme.brandPrimary)
                }
                Text("Koi download nahi hua abhi")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                Text("Apps section me free ya purchased apps download karne par wo yaha add honge aur directly device me save honge.")
                    .font(.system(size: 12))
                    .foregroundStyle(AppTheme.textSecondary)
                    .multilineTextAlignment(.center)
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 32)

            Spacer()
        }
        .padding(20)
        .background(AppTheme.background)
        .presentationDetents([.large])
    }
}

// MARK: - Support & Help channels dialog (audit §8.13)

struct StudentSupportChannelsView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL

    private var channels: [SupportLink] {
        var links = repository.appSettings.supportLinks
        if !repository.appSettings.supportLink.isEmpty {
            links.append(SupportLink(id: "official", title: "",
                                     url: repository.appSettings.supportLink))
        }
        return links
    }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack(spacing: 8) {
                Image(systemName: "headphones")
                    .font(.system(size: 20))
                    .foregroundStyle(AppTheme.brandPrimary)
                Text("Support & Help Channels")
                    .font(.system(size: 17, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
            }
            Text("Select an official channel to contact admin support:")
                .font(.system(size: 13))
                .foregroundStyle(AppTheme.textSecondary)
            ScrollView {
                VStack(spacing: 10) {
                    ForEach(channels) { link in
                        Button {
                            if let url = StudentFormat.url(link.url) {
                                openURL(url)
                            }
                        } label: {
                            HStack(spacing: 12) {
                                Image(systemName: channelIcon(link))
                                    .font(.system(size: 22))
                                    .foregroundStyle(channelColor(link))
                                    .frame(width: 36)
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(link.title.isEmpty
                                         ? "Support Channel" : link.title)
                                        .font(.system(size: 14, weight: .bold))
                                        .foregroundStyle(AppTheme.textPrimary)
                                    Text(link.url)
                                        .font(.system(size: 11))
                                        .foregroundStyle(AppTheme.brandPrimary)
                                        .lineLimit(1)
                                }
                                Spacer()
                            }
                            .padding(14)
                            .background(Color(hex: 0xF8FAFC))
                            .clipShape(RoundedRectangle(cornerRadius: 12,
                                                        style: .continuous))
                            .overlay(
                                RoundedRectangle(cornerRadius: 12,
                                                 style: .continuous)
                                    .stroke(StudentAndroidUI.slateBorder,
                                            lineWidth: 1)
                            )
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            Button("Close") { dismiss() }
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(AppTheme.brandPrimary)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 10)
        }
        .padding(20)
        .background(AppTheme.background)
        .presentationDetents([.medium, .large])
    }

    private func channelKey(_ link: SupportLink) -> String {
        (link.title + " " + link.url).lowercased()
    }

    private func channelIcon(_ link: SupportLink) -> String {
        let key = channelKey(link)
        if key.contains("whatsapp") || key.contains("wa.me") {
            return "message.fill"
        }
        if key.contains("telegram") || key.contains("t.me") {
            return "paperplane.fill"
        }
        if key.contains("youtube") { return "play.rectangle.fill" }
        if key.contains("instagram") { return "camera.fill" }
        if key.contains("mail") || key.contains("@") { return "envelope.fill" }
        return "link.circle.fill"
    }

    private func channelColor(_ link: SupportLink) -> Color {
        let key = channelKey(link)
        if key.contains("whatsapp") || key.contains("wa.me") {
            return Color(hex: 0x25D366)
        }
        if key.contains("telegram") || key.contains("t.me") {
            return Color(hex: 0x229ED9)
        }
        if key.contains("youtube") { return Color(hex: 0xEF4444) }
        if key.contains("instagram") { return Color(hex: 0xE1306C) }
        if key.contains("mail") || key.contains("@") {
            return Color(hex: 0xF59E0B)
        }
        return AppTheme.brandPrimary
    }
}

// MARK: - Update dialog (audit §8.16)

struct StudentUpdateDialogView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL

    private var currentVersion: String {
        Bundle.main.infoDictionary?["CFBundleShortVersionString"]
            as? String ?? "1.0"
    }

    private var latestVersion: String {
        repository.appSettings.latestVersionName
    }

    private var updateAvailable: Bool {
        latestVersion.compare(currentVersion, options: .numeric)
            == .orderedDescending
    }

    var body: some View {
        VStack(spacing: 14) {
            ZStack {
                Circle()
                    .fill(updateAvailable
                          ? Color(hex: 0xDCFCE7)
                          : StudentAndroidUI.lavenderBg)
                    .frame(width: 64, height: 64)
                Image(systemName: "arrow.down.circle.fill")
                    .font(.system(size: 32))
                    .foregroundStyle(updateAvailable
                                     ? StudentAndroidUI.green16
                                     : AppTheme.brandPrimary)
            }
            Text(updateAvailable
                 ? (repository.appSettings.isUpdateForce
                    ? "Required App Update" : "App Update Available")
                 : "App is Up to Date")
                .font(.system(size: 17, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
                .multilineTextAlignment(.center)
            Text("Current: v\(currentVersion) • Latest: v\(latestVersion)")
                .font(.system(size: 11))
                .foregroundStyle(AppTheme.textSecondary)

            if updateAvailable {
                VStack(alignment: .leading, spacing: 6) {
                    Text("What's New in v\(latestVersion):")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                    Text(repository.appSettings.updateReleaseNotes.isEmpty
                         ? "Bug fixes, direct fast APK download, and updated creator courses."
                         : repository.appSettings.updateReleaseNotes)
                        .font(.system(size: 12))
                        .foregroundStyle(AppTheme.textSecondary)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(14)
                .background(AppTheme.surface)
                .clipShape(RoundedRectangle(cornerRadius: 12,
                                            style: .continuous))
            } else {
                VStack(spacing: 6) {
                    Text("You have the latest version installed (v\(currentVersion)).")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(AppTheme.textPrimary)
                        .multilineTextAlignment(.center)
                    Text("Enjoy learning! Any upcoming creator tools and courses will appear automatically.")
                        .font(.system(size: 12))
                        .foregroundStyle(AppTheme.textSecondary)
                        .multilineTextAlignment(.center)
                }
                .padding(14)
                .background(Color(hex: 0xF0FDF4))
                .clipShape(RoundedRectangle(cornerRadius: 12,
                                            style: .continuous))
            }

            if let url = StudentFormat.url(
                repository.appSettings.updateDownloadUrl) {
                Button {
                    openURL(url)
                } label: {
                    Text(updateAvailable
                         ? "Download & Install Update"
                         : "Installed (Tap to Reinstall)")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundStyle(.white)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 13)
                        .background(StudentAndroidUI.green16)
                        .clipShape(RoundedRectangle(cornerRadius: 12,
                                                    style: .continuous))
                }
                .buttonStyle(.plain)
            }
            Button(updateAvailable ? "Later" : "Got It") { dismiss() }
                .font(.system(size: 14, weight: .semibold))
                .foregroundStyle(AppTheme.textSecondary)
            Spacer(minLength: 0)
        }
        .padding(20)
        .background(AppTheme.background)
        .presentationDetents([.medium, .large])
    }
}

// MARK: - Full Watch History (audit §8.16)

struct StudentWatchHistoryView: View {
    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.dismiss) private var dismiss
    @State private var items: [WatchHistoryItem] = []
    @State private var playingItem: WatchHistoryItem?
    @State private var showLocked = false

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 10) {
                HStack(alignment: .top) {
                    Button {
                        dismiss()
                    } label: {
                        Image(systemName: "arrow.left")
                            .font(.system(size: 20, weight: .semibold))
                            .foregroundStyle(AppTheme.textPrimary)
                            .frame(width: 44, height: 44)
                            .contentShape(Rectangle())
                    }
                    .buttonStyle(.plain)
                    .accessibilityLabel("Back")
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Full Watch History")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundStyle(AppTheme.textPrimary)
                        Text("\(items.count) videos recorded")
                            .font(.system(size: 11))
                            .foregroundStyle(AppTheme.textSecondary)
                    }
                    Spacer()
                    if !items.isEmpty {
                        Button {
                            StudentLocalStore.clearWatchHistory()
                            items = []
                        } label: {
                            HStack(spacing: 5) {
                                Image(systemName: "trash.fill")
                                    .font(.system(size: 13, weight: .bold))
                                Text("Clear All")
                                    .font(.system(size: 13, weight: .bold))
                            }
                            .foregroundStyle(Color(hex: 0xDC2626))
                            .padding(.horizontal, 12)
                            .padding(.vertical, 7)
                            .overlay(
                                RoundedRectangle(cornerRadius: 10,
                                                 style: .continuous)
                                    .stroke(Color(hex: 0xDC2626), lineWidth: 1)
                            )
                        }
                        .buttonStyle(.plain)
                    }
                }

                if items.isEmpty {
                    VStack(spacing: 10) {
                        Image(systemName: "clock.arrow.circlepath")
                            .font(.system(size: 64))
                            .foregroundStyle(Color(hex: 0xCBD5E1))
                        Text("Your Watch History is Empty")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundStyle(AppTheme.textPrimary)
                        Text("Videos and course episodes you play will appear here.")
                            .font(.system(size: 12))
                            .foregroundStyle(AppTheme.textSecondary)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 48)
                } else {
                    ForEach(items) { item in
                        Button {
                            if repository.studentCanWatchHistory(
                                item, user: auth.currentUser) {
                                playingItem = item
                            } else {
                                showLocked = true
                            }
                        } label: {
                            historyRow(item)
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
            .padding(16)
            .padding(.bottom, 100)
        }
        .background(AppTheme.background)
        // Ek hi back: upar wala custom arrow; system nav bar/back hide.
        .toolbar(.hidden, for: .navigationBar)
        .navigationBarBackButtonHidden(true)
        .sheet(item: $playingItem) { item in
            StudentVideoPlayerView(title: item.episodeTitle,
                                   videoUrl: item.videoUrl)
        }
        .alert("Course Locked", isPresented: $showLocked) {
            Button("OK", role: .cancel) {}
        } message: {
            Text("Ye episode sirf usi account se chalega jisne course buy kiya hai.")
        }
        .onAppear {
            items = StudentLocalStore.watchHistory()
        }
    }

    private func historyRow(_ item: WatchHistoryItem) -> some View {
        HStack(spacing: 12) {
            ZStack {
                Color(hex: 0x0F172A)
                StudentRemoteImage(urlString: item.thumbnailUrl,
                                   systemFallback: "play.rectangle.fill")
                ZStack {
                    Circle()
                        .fill(Color.black.opacity(0.6))
                        .frame(width: 30, height: 30)
                    Image(systemName: "play.fill")
                        .font(.system(size: 14))
                        .foregroundStyle(.white)
                }
                if !item.durationText.isEmpty {
                    VStack {
                        Spacer()
                        HStack {
                            Spacer()
                            Text(item.durationText)
                                .font(.system(size: 8, weight: .bold))
                                .foregroundStyle(.white)
                                .padding(.horizontal, 4)
                                .padding(.vertical, 1)
                                .background(Color.black.opacity(0.8))
                                .clipShape(RoundedRectangle(cornerRadius: 4,
                                                            style: .continuous))
                        }
                    }
                    .padding(4)
                }
            }
            .frame(width: 84, height: 56)
            .clipped()
            .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                Text(item.episodeTitle)
                    .font(.system(size: 13, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(2)
                    .multilineTextAlignment(.leading)
                Text(item.courseTitle)
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
                    .lineLimit(1)
                Text("Watched \(StudentFormat.timeAgo(millis: item.watchedTimestamp))")
                    .font(.system(size: 10, weight: .medium))
                    .foregroundStyle(AppTheme.textMuted)
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(.system(size: 20, weight: .semibold))
                .foregroundStyle(AppTheme.textMuted)
        }
        .padding(12)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 14, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }
}

// MARK: - Privacy policy dialog (audit §8.14)

struct StudentPrivacyView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("Privacy Policy")
                .font(.system(size: 17, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            ScrollView {
                Text(repository.appSettings.policyText.isEmpty
                     ? "Privacy policy details will be displayed here."
                     : repository.appSettings.policyText)
                    .font(.system(size: 14))
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            Button("Close") { dismiss() }
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(AppTheme.brandPrimary)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 10)
        }
        .padding(20)
        .background(AppTheme.background)
        .presentationDetents([.medium, .large])
    }
}
