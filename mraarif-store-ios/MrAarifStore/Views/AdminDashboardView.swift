import SwiftUI

// Android AdminDashboard ka SwiftUI version:
// ModalNavigationDrawer (300dp, #1A1A2E) overlay + custom top bar
// (hamburger + logo + title + theme toggle + logout), 15 sections exact order.
// Section switch = content replace (Android tab jaisa), stack nahi banta.

enum AdminSection: String, CaseIterable, Hashable {
    case dashboard
    case analytics
    case homepageCustomizer
    case messenger
    case appControls
    case courses
    case apps
    case promptPosts
    case categories
    case banners
    case live
    case payments
    case pushNotify
    case adminRoles
    case paySettings

    /// Android drawer label
    var menuTitle: String {
        switch self {
        case .dashboard: return "Dashboard"
        case .analytics: return "Analytics & Revenue"
        case .homepageCustomizer: return "Homepage Customizer"
        case .messenger: return "Messenger"
        case .appControls: return "App Controls"
        case .courses: return "Courses"
        case .apps: return "Apps & Software"
        case .promptPosts: return "Prompt & Posts"
        case .categories: return "Categories"
        case .banners: return "Banners"
        case .live: return "Live Stream"
        case .payments: return "Payments"
        case .pushNotify: return "Push Notify"
        case .adminRoles: return "Admin Roles"
        case .paySettings: return "Pay Settings"
        }
    }

    /// Android top-bar section title
    var screenTitle: String {
        switch self {
        case .dashboard: return "Dashboard Overview"
        case .analytics: return "Sales & Revenue Analytics"
        case .homepageCustomizer: return "Homepage Customizer"
        case .messenger: return "Messenger Support"
        case .appControls: return "App Controls"
        case .courses: return "Course Catalog"
        case .apps: return "Apps & Software Catalog"
        case .promptPosts: return "Prompt & Posts (Admin)"
        case .categories: return "Categories"
        case .banners: return "Promotional Banners"
        case .live: return "Live Session Control"
        case .payments: return "Payment Verifications"
        case .pushNotify: return "Broadcast Alerts"
        case .adminRoles: return "Manage Administrators"
        case .paySettings: return "Payment Settings"
        }
    }

    /// Android Material icon ka SF Symbol equivalent
    var systemImage: String {
        switch self {
        case .dashboard: return "person.badge.shield.checkmark.fill"
        case .analytics: return "chart.line.uptrend.xyaxis"
        case .homepageCustomizer: return "rectangle.3.group.fill"
        case .messenger: return "envelope.fill"
        case .appControls: return "iphone"
        case .courses: return "book.fill"
        case .apps: return "square.grid.2x2.fill"
        case .promptPosts: return "doc.text.fill"
        case .categories: return "tag.fill"
        case .banners: return "photo.fill"
        case .live: return "video.fill"
        case .payments: return "creditcard.fill"
        case .pushNotify: return "bell.fill"
        case .adminRoles: return "person.2.badge.gearshape.fill"
        case .paySettings: return "gearshape.fill"
        }
    }
}

struct AdminDashboardView: View {
    @EnvironmentObject private var auth: AuthManager
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.colorScheme) private var colorScheme
    // Student side ke saath shared theme storage (Android app-wide theme jaisa).
    @AppStorage("student_theme_mode") private var themeMode = "auto"

    @State private var selectedSection: AdminSection = .dashboard
    @State private var drawerOpen = false

    private var pendingPaymentsCount: Int {
        repository.payments.filter { $0.status.uppercased() == "PENDING" }.count
    }

    var body: some View {
        NavigationStack {
            GeometryReader { geo in
                ZStack(alignment: .leading) {
                    VStack(spacing: 0) {
                        topBar
                        destination(for: selectedSection)
                            .frame(maxWidth: .infinity, maxHeight: .infinity)
                    }
                    .background(AppTheme.background)

                    if drawerOpen {
                        Color.black.opacity(0.45)
                            .ignoresSafeArea()
                            .onTapGesture { closeDrawer() }
                            .transition(.opacity)

                        drawer(width: min(300, geo.size.width * 0.85))
                            .transition(.move(edge: .leading))
                    }
                }
            }
            .toolbar(.hidden, for: .navigationBar)
            .scrollDismissesKeyboard(.interactively)
            .onChange(of: selectedSection) { _ in KeyboardDismisser.dismiss() }
            .onChange(of: drawerOpen) { _ in KeyboardDismisser.dismiss() }
            .dismissKeyboardOnDisappear()
            .task {
                await repository.refreshAdminData()
            }
        }
        .preferredColorScheme(
            themeMode == "light" ? .light : (themeMode == "dark" ? .dark : nil)
        )
    }

    // MARK: - Top bar (Android TopAppBar)

    private var topBar: some View {
        HStack(spacing: 10) {
            Button {
                withAnimation(.easeInOut(duration: 0.25)) { drawerOpen = true }
            } label: {
                Image(systemName: "line.3.horizontal")
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundColor(AppTheme.textPrimary)
                    .frame(width: 40, height: 40)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)

            if !repository.appSettings.appLogo.isEmpty {
                AdminThumb(
                    urlString: repository.appSettings.appLogo,
                    width: 32,
                    height: 32,
                    systemImage: "app",
                    cornerRadius: 8
                )
            }

            Text(selectedSection.screenTitle)
                .font(.system(size: 18, weight: .bold))
                .foregroundColor(AppTheme.textPrimary)
                .lineLimit(1)
                .minimumScaleFactor(0.8)

            Spacer()

            if repository.isRefreshing {
                ProgressView()
            }

            Button {
                themeMode = colorScheme == .dark ? "light" : "dark"
            } label: {
                Image(systemName: colorScheme == .dark ? "sun.max.fill" : "moon.fill")
                    .font(.system(size: 18))
                    .foregroundColor(
                        colorScheme == .dark
                            ? AppTheme.accentGold
                            : Color(hex: 0xA5B4FC)
                    )
                    .frame(width: 40, height: 40)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)

            Button {
                auth.logout()
            } label: {
                Image(systemName: "rectangle.portrait.and.arrow.right")
                    .font(.system(size: 18, weight: .semibold))
                    .foregroundColor(AppTheme.accentCoral)
                    .frame(width: 40, height: 40)
                    .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
        }
        .padding(.horizontal, 8)
        .padding(.vertical, 6)
        .background(AppTheme.surface)
        .overlay(alignment: .bottom) {
            Rectangle()
                .fill(AppTheme.border)
                .frame(height: 1)
        }
    }

    // MARK: - Drawer (Android ModalNavigationDrawer)

    private func drawer(width: CGFloat) -> some View {
        VStack(spacing: 0) {
            // Gradient header, 170 height, content bottom-start
            VStack(alignment: .leading, spacing: 6) {
                Spacer()
                Image(systemName: "shield.lefthalf.filled")
                    .font(.system(size: 36))
                    .foregroundColor(.white)
                Text(
                    repository.appSettings.appName.isEmpty
                        ? "Admin Master"
                        : repository.appSettings.appName
                )
                .font(.system(size: 20, weight: .heavy))
                .foregroundColor(.white)
                .lineLimit(1)
                Text("Control Center • Master Admin")
                    .font(.system(size: 12))
                    .foregroundColor(Color(hex: 0xE0E0FF))
            }
            .frame(maxWidth: .infinity, alignment: .leading)
            .frame(height: 170)
            .padding(16)
            .background(
                LinearGradient(
                    colors: [AppTheme.brandPurple, AppTheme.brandPrimary],
                    startPoint: .topLeading,
                    endPoint: .bottomTrailing
                )
            )

            ScrollView {
                VStack(spacing: 4) {
                    ForEach(AdminSection.allCases, id: \.self) { section in
                        drawerRow(section)
                    }
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 10)
            }

            Rectangle()
                .fill(Color(hex: 0x2A2A44))
                .frame(height: 1)
                .padding(.horizontal, 10)

            Button {
                closeDrawer()
                auth.logout()
            } label: {
                HStack(spacing: 14) {
                    Image(systemName: "rectangle.portrait.and.arrow.right")
                        .font(.system(size: 18))
                        .foregroundColor(AppTheme.accentCoral)
                        .frame(width: 24)
                    Text("Logout")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(AppTheme.accentCoral)
                    Spacer()
                }
                .padding(.horizontal, 20)
                .padding(.vertical, 16)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
        }
        .frame(width: width)
        .frame(maxHeight: .infinity)
        .background(Color(hex: 0x1A1A2E))
        .ignoresSafeArea(edges: .vertical)
        .shadow(color: Color.black.opacity(0.35), radius: 16, x: 4, y: 0)
        .gesture(
            DragGesture(minimumDistance: 40)
                .onEnded { value in
                    if value.translation.width < -50 {
                        closeDrawer()
                    }
                }
        )
    }

    private func drawerRow(_ section: AdminSection) -> some View {
        let selected = section == selectedSection
        return Button {
            selectedSection = section
            closeDrawer()
        } label: {
            HStack(spacing: 14) {
                Image(systemName: section.systemImage)
                    .font(.system(size: 18))
                    .foregroundColor(selected ? .white : Color(hex: 0xCCCCCC))
                    .frame(width: 24)
                Text(menuLabel(section))
                    .font(.system(size: 15, weight: selected ? .bold : .regular))
                    .foregroundColor(selected ? .white : Color(hex: 0xCCCCCC))
                    .lineLimit(1)
                Spacer()
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 11)
            .background(selected ? AppTheme.brandPrimary : Color.clear)
            .clipShape(RoundedRectangle(cornerRadius: 12))
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }

    private func closeDrawer() {
        withAnimation(.easeInOut(duration: 0.25)) { drawerOpen = false }
    }

    private func menuLabel(_ section: AdminSection) -> String {
        // Android drawer: "Payments (3)" — 0 ho tab bhi count dikhta hai.
        if section == .payments {
            return "Payments (\(pendingPaymentsCount))"
        }
        return section.menuTitle
    }

    @ViewBuilder
    private func destination(for section: AdminSection) -> some View {
        switch section {
        case .dashboard:
            AdminOverviewView { target in
                selectedSection = target
            }
        case .analytics:
            AdminAnalyticsView { selectedSection = .dashboard }
        case .homepageCustomizer:
            AdminHomepageCustomizerView()
        case .messenger:
            AdminMessengerView()
        case .appControls:
            AdminAppControlsView()
        case .courses:
            AdminCoursesView()
        case .apps:
            AdminAppsView()
        case .promptPosts:
            AdminPromptPostsView()
        case .categories:
            AdminCategoriesView()
        case .banners:
            AdminBannersView()
        case .live:
            AdminLiveStreamView()
        case .payments:
            AdminPaymentsView()
        case .pushNotify:
            AdminPushNotifyView()
        case .adminRoles:
            AdminRolesView()
        case .paySettings:
            AdminPaySettingsView()
        }
    }
}
