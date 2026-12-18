import SwiftUI

// Android AdminDashboard ka SwiftUI version:
// drawer ke 15 sections (wahi order, wahi naam) ek menu list me,
// har section apni screen par. Payments par pending count badge.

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
    case users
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
        case .users: return "Users"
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
        case .users: return "Users"
        case .pushNotify: return "Broadcast Alerts"
        case .adminRoles: return "Manage Administrators"
        case .paySettings: return "Payment Settings"
        }
    }

    /// Android Material icon ka SF Symbol equivalent
    var systemImage: String {
        switch self {
        case .dashboard: return "shield.lefthalf.filled"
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
        case .users: return "person.2.fill"
        case .pushNotify: return "bell.fill"
        case .adminRoles: return "person.badge.shield.checkmark.fill"
        case .paySettings: return "gearshape.fill"
        }
    }
}

struct AdminDashboardView: View {
    @EnvironmentObject private var auth: AuthManager
    @EnvironmentObject private var repository: StoreRepository

    @State private var path: [AdminSection] = []

    private var pendingPaymentsCount: Int {
        repository.payments.filter { $0.status.uppercased() == "PENDING" }.count
    }

    var body: some View {
        NavigationStack(path: $path) {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    headerCard

                    AdminCard(title: "Admin Menu") {
                        ForEach(AdminSection.allCases, id: \.self) { section in
                            NavigationLink(value: section) {
                                HStack(spacing: 12) {
                                    Image(systemName: section.systemImage)
                                        .font(.body)
                                        .foregroundColor(AppTheme.brandPrimary)
                                        .frame(width: 28)
                                    Text(menuLabel(section))
                                        .font(.subheadline.bold())
                                        .foregroundColor(AppTheme.textPrimary)
                                    Spacer()
                                    if section == .live && repository.liveSession.isLive {
                                        AdminStatusChip(text: "LIVE NOW", color: AppTheme.accentCoral)
                                    }
                                    if section == .payments && pendingPaymentsCount > 0 {
                                        Text("\(pendingPaymentsCount)")
                                            .font(.caption2.bold())
                                            .foregroundColor(.white)
                                            .padding(.horizontal, 7)
                                            .padding(.vertical, 2)
                                            .background(AppTheme.accentCoral)
                                            .clipShape(Capsule())
                                    }
                                    Image(systemName: "chevron.right")
                                        .font(.caption)
                                        .foregroundColor(AppTheme.textMuted)
                                }
                                .padding(.vertical, 8)
                                .contentShape(Rectangle())
                            }
                            .buttonStyle(.plain)
                            if section != AdminSection.allCases.last {
                                Divider()
                            }
                        }
                    }

                    Button(role: .destructive) {
                        auth.logout()
                    } label: {
                        Label("Logout", systemImage: "rectangle.portrait.and.arrow.right")
                            .font(.headline)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 6)
                    }
                    .buttonStyle(.bordered)
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle("Admin Master")
            .navigationDestination(for: AdminSection.self) { section in
                destination(for: section)
                    .navigationTitle(section.screenTitle)
                    .navigationBarTitleDisplayMode(.inline)
            }
            .task {
                await repository.refreshAdminData()
            }
            .refreshable {
                await repository.refreshAdminData()
            }
        }
    }

    private func menuLabel(_ section: AdminSection) -> String {
        // Android drawer: "Payments (3)" pending count ke saath
        if section == .payments {
            return "Payments (\(pendingPaymentsCount))"
        }
        return section.menuTitle
    }

    private var headerCard: some View {
        HStack(spacing: 14) {
            ZStack {
                RoundedRectangle(cornerRadius: 16)
                    .fill(AppTheme.brandGradient)
                    .frame(width: 56, height: 56)
                Image(systemName: "graduationcap.fill")
                    .font(.title2)
                    .foregroundColor(.white)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text("Admin Master")
                    .font(.title3.bold())
                    .foregroundColor(AppTheme.textPrimary)
                Text("Control Center • Master Admin")
                    .font(.caption)
                    .foregroundColor(AppTheme.textSecondary)
                Text(auth.currentUser?.email ?? "")
                    .font(.caption2)
                    .foregroundColor(AppTheme.textMuted)
            }
            Spacer()
            if repository.isRefreshing {
                ProgressView()
            }
        }
        .padding(16)
        .background(AppTheme.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    @ViewBuilder
    private func destination(for section: AdminSection) -> some View {
        switch section {
        case .dashboard:
            AdminOverviewView { target in
                path.append(target)
            }
        case .analytics:
            AdminAnalyticsView()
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
        case .users:
            AdminUsersView()
        case .pushNotify:
            AdminPushNotifyView()
        case .adminRoles:
            AdminRolesView()
        case .paySettings:
            AdminPaySettingsView()
        }
    }
}
