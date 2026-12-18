import SwiftUI

// Navigation shell — Android StudentScreen jaisa:
//  - Admin login ho to seedha AdminDashboard
//  - Warna student shell: upar custom glass header (Profile par nahi),
//    neeche floating capsule dock (native TabView bar nahi),
//    content dock ke peeche scroll hota hai.
// Header search query + tab-switch action environment se tab views ko
// milte hain (StudentComponents.swift me keys defined hain):
//   @Environment(\.studentShellSearch) / @Environment(\.studentSwitchTab)

struct ContentView: View {
    @EnvironmentObject private var auth: AuthManager
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.colorScheme) private var systemColorScheme
    @AppStorage("student_theme_mode") private var themeMode = "auto"

    @State private var selectedTab: StudentTab = .home
    @State private var tabHistory: [StudentTab] = [.home]
    @State private var searchExpanded = false
    @State private var searchQuery = ""
    @State private var showNotifications = false
    @State private var notificationRefreshToken = 0

    var body: some View {
        Group {
            if auth.isAdmin {
                AdminDashboardView()
            } else {
                studentShell
            }
        }
        .task {
            // Pehle dynamic admin list, phir saara data fresh
            await auth.fetchDynamicAdminEmails()
            await repository.refresh()
            if let user = auth.currentUser {
                await repository.refreshUserData(userId: user.uid)
            }
        }
        .onChange(of: repository.adminEmails) { records in
            auth.setDynamicAdminEmails(records.map(\.email))
        }
    }

    // MARK: - Student shell (header + content + floating dock)

    private var studentShell: some View {
        ZStack(alignment: .bottom) {
            VStack(spacing: 0) {
                if selectedTab != .profile {
                    header
                }
                tabContent
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
            }
            dock
                .padding(.horizontal, 10)
                .padding(.bottom, 2)
        }
        .background {
            StudentLiquidBackground()
                .ignoresSafeArea()
        }
        .environment(\.studentShellSearch, searchExpanded ? searchQuery : "")
        .environment(\.studentSwitchTab) { tab in
            switchTab(tab)
        }
        .sheet(isPresented: $showNotifications) {
            NavigationStack {
                NotificationsView()
            }
            .presentationDetents([.large])
            .studentTheme()
        }
        .studentTheme()
    }

    /// Saare tabs zinda rehte hain (TabView jaisa state preserve),
    /// sirf selected dikhta hai — dock content ke upar float karta hai.
    private var tabContent: some View {
        ZStack {
            tabPage(.home) { HomeView() }
            tabPage(.courses) { CoursesView() }
            tabPage(.apps) { AppsView() }
            tabPage(.software) { SoftwareView() }
            tabPage(.profile) { ProfileView() }
        }
    }

    private func tabPage<Content: View>(
        _ tab: StudentTab,
        @ViewBuilder content: () -> Content
    ) -> some View {
        content()
            .opacity(selectedTab == tab ? 1 : 0)
            .allowsHitTesting(selectedTab == tab)
            .accessibilityHidden(selectedTab != tab)
    }

    private func switchTab(_ tab: StudentTab) {
        guard tab != selectedTab else { return }
        if tabHistory.last != tab {
            tabHistory.append(tab)
        }
        withAnimation(.spring(response: 0.35, dampingFraction: 0.75)) {
            selectedTab = tab
        }
    }

    /// Android back: tab history se pichla tab, warna Home.
    private func goBack() {
        withAnimation(.spring(response: 0.35, dampingFraction: 0.75)) {
            if tabHistory.count > 1 {
                tabHistory.removeLast()
                selectedTab = tabHistory.last ?? .home
            } else {
                tabHistory = [.home]
                selectedTab = .home
            }
        }
    }

    // MARK: - Header (glass gradient 80% -> 40% + sheen)

    private var header: some View {
        VStack(spacing: 0) {
            HStack(spacing: 0) {
                if selectedTab == .home {
                    homeHeaderLeft
                    Spacer()
                    themeToggleButton
                    searchToggleButton
                    notificationButton
                } else {
                    backButton
                    Spacer()
                    Text(headerTitle)
                        .font(.system(size: 24, weight: .black))
                        .foregroundStyle(AppTheme.textPrimary)
                    Spacer()
                    searchToggleButton
                }
            }
            .padding(.horizontal, 4)
            .padding(.vertical, 4)

            if searchExpanded {
                StudentSearchField(text: $searchQuery,
                                   placeholder: searchPlaceholder)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 6)
                    .transition(.opacity.combined(with: .move(edge: .top)))
            }
        }
        .padding(.horizontal, 8)
        .padding(.vertical, 6)
        .background {
            ZStack(alignment: .top) {
                AppTheme.headerGradient
                LinearGradient(
                    colors: [
                        Color(argb: 0x35FFFFFF),
                        Color(argb: 0x0AFFFFFF),
                        .clear
                    ],
                    startPoint: .top,
                    endPoint: .bottom
                )
                .frame(height: 32)
            }
            .ignoresSafeArea(edges: .top)
        }
    }

    private var headerTitle: String {
        switch selectedTab {
        case .apps: return "Apps"
        case .software: return "Software"
        case .courses: return "Course"
        case .profile: return "Me"
        case .home: return ""
        }
    }

    private var searchPlaceholder: String {
        switch selectedTab {
        case .apps: return "Search apps, tools..."
        case .software: return "Search software, PC tools..."
        case .courses: return "Search courses & lessons..."
        default: return "Search all courses & apps..."
        }
    }

    private var homeHeaderLeft: some View {
        HStack(spacing: 10) {
            Button {
                switchTab(.profile)
            } label: {
                ZStack {
                    Circle()
                        .fill(AppTheme.violetBackground)
                        .frame(width: 38, height: 38)
                    Image(systemName: "person.fill")
                        .font(.system(size: 22))
                        .foregroundStyle(AppTheme.brandPrimary)
                }
                .overlay(
                    Circle().stroke(AppTheme.brandPrimary.opacity(0.5),
                                    lineWidth: 1.5)
                )
            }
            .buttonStyle(.plain)
            .padding(.leading, 4)

            Text("Hi, \(displayName)")
                .font(.system(size: 20, weight: .black))
                .foregroundStyle(AppTheme.textPrimary)
                .lineLimit(1)
        }
    }

    private var displayName: String {
        let name = auth.currentUser?.name
            .trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        return name.isEmpty ? "User" : name
    }

    private var isDarkEffective: Bool {
        themeMode == "dark"
            || (themeMode == "auto" && systemColorScheme == .dark)
    }

    private var themeToggleButton: some View {
        Button {
            themeMode = isDarkEffective ? "light" : "dark"
        } label: {
            Image(systemName: isDarkEffective ? "sun.max.fill" : "moon.fill")
                .font(.system(size: 21))
                .foregroundStyle(
                    isDarkEffective ? AppTheme.accentGold : AppTheme.textPrimary
                )
                .frame(width: 38, height: 38)
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Toggle Theme")
    }

    private var searchToggleButton: some View {
        Button {
            withAnimation(.easeInOut(duration: 0.25)) {
                searchExpanded.toggle()
                if !searchExpanded {
                    searchQuery = ""
                }
            }
        } label: {
            Image(systemName: searchExpanded ? "xmark" : "magnifyingglass")
                .font(.system(size: 24, weight: .medium))
                .foregroundStyle(AppTheme.textPrimary)
                .frame(width: 42, height: 42)
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Search")
    }

    private var backButton: some View {
        Button {
            goBack()
        } label: {
            Image(systemName: "arrow.left")
                .font(.system(size: 24, weight: .medium))
                .foregroundStyle(AppTheme.textPrimary)
                .frame(width: 42, height: 42)
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Back")
    }

    private var unreadCount: Int {
        _ = notificationRefreshToken
        return StudentNotificationFilter.unreadCount(
            repository.notifications, user: auth.currentUser
        )
    }

    private var notificationButton: some View {
        Button {
            // Android: sheet khulte hi sab read mark ho jata hai.
            let visibleIds = StudentNotificationFilter.visible(
                repository.notifications, user: auth.currentUser
            ).map(\.id)
            StudentLocalStore.markAllNotificationsRead(visibleIds)
            notificationRefreshToken += 1
            showNotifications = true
        } label: {
            ZStack(alignment: .topTrailing) {
                Image(systemName: "bell.fill")
                    .font(.system(size: 24))
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(width: 42, height: 42)
                if unreadCount > 0 {
                    Text("\(unreadCount)")
                        .font(.system(size: 9, weight: .bold))
                        .foregroundStyle(.white)
                        .padding(.horizontal, 4)
                        .frame(minWidth: 16, minHeight: 16)
                        .background(AppTheme.accentCoral)
                        .clipShape(Capsule())
                        .offset(x: -6, y: 6)
                }
            }
        }
        .buttonStyle(.plain)
        .accessibilityLabel("Notifications")
    }

    // MARK: - Floating capsule dock (IOS27LiquidFooterDock)

    private struct DockTab: Identifiable {
        let tab: StudentTab
        let label: String
        let systemImage: String
        var id: StudentTab { tab }
    }

    private let dockTabs: [DockTab] = [
        DockTab(tab: .home, label: "Home", systemImage: "house.fill"),
        DockTab(tab: .courses, label: "Course", systemImage: "play.fill"),
        DockTab(tab: .apps, label: "App", systemImage: "square.grid.2x2.fill"),
        DockTab(tab: .software, label: "Software", systemImage: "laptopcomputer"),
        DockTab(tab: .profile, label: "Me", systemImage: "person.fill")
    ]

    private var dock: some View {
        HStack(spacing: 4) {
            ForEach(dockTabs) { item in
                dockItem(item)
            }
        }
        .padding(.horizontal, 6)
        .padding(.vertical, 5)
        .background {
            ZStack {
                Capsule()
                    .fill(AppTheme.dockFrost)
                Capsule()
                    .fill(
                        LinearGradient(
                            stops: [
                                Gradient.Stop(color: Color(argb: 0x18FFFFFF),
                                              location: 0),
                                Gradient.Stop(color: Color(argb: 0x04FFFFFF),
                                              location: 0.3),
                                Gradient.Stop(color: .clear, location: 0.55)
                            ],
                            startPoint: .top,
                            endPoint: .bottom
                        )
                    )
            }
        }
        .overlay(
            Capsule().stroke(AppTheme.dockBorder, lineWidth: 1)
        )
        // Android dock shadowElevation 0 hai — shadow nahi lagana.
    }

    private func dockItem(_ item: DockTab) -> some View {
        let isSelected = selectedTab == item.tab
        return Button {
            switchTab(item.tab)
        } label: {
            HStack(spacing: 6) {
                ZStack {
                    if isSelected {
                        Circle()
                            .fill(Color.white)
                            .frame(width: 34, height: 34)
                    }
                    Image(systemName: item.systemImage)
                        .font(.system(size: 20, weight: .semibold))
                        .foregroundStyle(
                            isSelected
                                ? AppTheme.selectedViolet
                                : AppTheme.dockUnselected
                        )
                }
                .frame(width: 34, height: 34)

                if isSelected {
                    Text(item.label)
                        .font(.system(size: 12.5, weight: .bold))
                        .tracking(-0.2)
                        .foregroundStyle(.white)
                        .lineLimit(1)
                        .transition(.opacity)
                }
            }
            .padding(
                isSelected
                    ? EdgeInsets(top: 4, leading: 5, bottom: 4, trailing: 12)
                    : EdgeInsets(top: 4, leading: 4, bottom: 4, trailing: 4)
            )
            .background {
                if isSelected {
                    ZStack {
                        Capsule()
                            .fill(AppTheme.selectedViolet)
                        Capsule()
                            .fill(AppTheme.sheenGradient(topAlpha: 0.22,
                                                          midAlpha: 0.03))
                    }
                }
            }
            .overlay {
                if isSelected {
                    Capsule().stroke(Color.white.opacity(0.38), lineWidth: 0.8)
                }
            }
        }
        .buttonStyle(LiquidPressButtonStyle(scale: 0.88))
        .accessibilityLabel(item.label)
        .accessibilityAddTraits(isSelected ? [.isSelected] : [])
    }
}
