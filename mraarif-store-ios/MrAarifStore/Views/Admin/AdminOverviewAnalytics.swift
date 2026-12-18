import SwiftUI

// Android DashboardSection (Welcome + quick buttons + Prompt card + revenue hero
// + stat grid) aur AnalyticsSection.kt (dark KPI header + 4 sub-tabs).

// MARK: - Dashboard Overview

struct AdminOverviewView: View {
    @EnvironmentObject private var repository: StoreRepository
    var navigate: (AdminSection) -> Void

    @State private var totalUsers = 0
    @State private var revenueFilter = "Lifetime"
    @State private var addSheet: AddSheet? = nil

    private enum AddSheet: String, Identifiable {
        case course, app, software, story, post
        var id: String { rawValue }
    }

    private var pendingPaymentsCount: Int {
        repository.payments.filter { $0.status.uppercased() == "PENDING" }.count
    }

    /// Android filteredRevenue: APPROVED + active course/app match, phir date cutoff.
    private var filteredRevenue: Double {
        let now = Int64(Date().timeIntervalSince1970 * 1000)
        let dayMs: Int64 = 24 * 60 * 60 * 1000
        let cutoff: Int64
        switch revenueFilter {
        case "28D": cutoff = now - 28 * dayMs
        case "90D": cutoff = now - 90 * dayMs
        case "365D": cutoff = now - 365 * dayMs
        default: cutoff = 0
        }
        let courseIds = Set(repository.courses.map(\.id))
        let appIds = Set(repository.storeApps.map(\.id))
        let courseTitles = Set(repository.courses.map { $0.title.trimmingCharacters(in: .whitespaces).lowercased() })
        let appTitles = Set(repository.storeApps.map { $0.title.trimmingCharacters(in: .whitespaces).lowercased() })
        let approved = repository.payments.filter { payment in
            let cleanTitle = payment.courseTitle
                .replacingOccurrences(of: "[APP]", with: "")
                .trimmingCharacters(in: .whitespaces)
                .lowercased()
            return payment.status.uppercased() == "APPROVED" && (
                courseIds.contains(payment.courseId)
                    || appIds.contains(payment.courseId)
                    || courseTitles.contains(cleanTitle)
                    || appTitles.contains(cleanTitle)
            )
        }
        let sum = approved
            .filter { cutoff == 0 || $0.timestamp >= cutoff }
            .reduce(0) { $0 + $1.amount }
        if revenueFilter == "Lifetime" && sum == 0 {
            return repository.payments
                .filter { $0.status.uppercased() == "APPROVED" }
                .reduce(0) { $0 + $1.amount }
        }
        return sum
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Welcome back, Admin!")
                        .font(.system(size: 20, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                    Text("Real-time status of your courses, apps, and learners")
                        .font(.system(size: 13))
                        .foregroundColor(AdminPalette.textSlate)
                }
                .padding(.bottom, 2)

                // 4 quick buttons (Android exact colors)
                HStack(spacing: 6) {
                    quickButton("Course", color: AppTheme.brandPrimary) { addSheet = .course }
                    quickButton("App", color: AdminPalette.quickApp) { addSheet = .app }
                    quickButton("Software", color: AdminPalette.quickSoftware) { addSheet = .software }
                    quickButton("Story", color: AdminPalette.quickStory) { addSheet = .story }
                }
                .padding(.bottom, 2)

                promptPostsCard
                revenueHero

                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                    Button { navigate(.courses) } label: {
                        AdminStatCard(
                            title: "Active Courses",
                            value: "\(repository.courses.count)",
                            systemImage: "graduationcap.fill",
                            color: AppTheme.accentSuccess,
                            iconBg: Color(hex: 0xE0F2F1)
                        )
                    }
                    .buttonStyle(.plain)

                    Button { navigate(.apps) } label: {
                        AdminStatCard(
                            title: "Store Apps",
                            value: "\(repository.storeApps.count)",
                            systemImage: "square.grid.2x2.fill",
                            color: AppTheme.brandPrimary,
                            iconBg: AdminPalette.violetBg
                        )
                    }
                    .buttonStyle(.plain)

                    AdminStatCard(
                        title: "Total Users",
                        value: "\(totalUsers)",
                        systemImage: "person.2.fill",
                        color: AppTheme.brandPrimary,
                        iconBg: Color(hex: 0xEDE7F6)
                    )

                    Button { navigate(.payments) } label: {
                        AdminStatCard(
                            title: "Verifications",
                            value: "\(pendingPaymentsCount)",
                            systemImage: "creditcard.fill",
                            color: pendingPaymentsCount > 0 ? AppTheme.accentCoral : AdminPalette.textSlate,
                            iconBg: pendingPaymentsCount > 0 ? Color(hex: 0xFFEBEE) : Color(hex: 0xF0F4F8),
                            valueColor: pendingPaymentsCount > 0 ? AppTheme.accentCoral : nil
                        )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .task {
            await repository.fetchPayments()
            totalUsers = (try? await repository.adminFetchUsers())?.count ?? 0
        }
        .refreshable {
            await repository.refreshAdminData()
            totalUsers = (try? await repository.adminFetchUsers())?.count ?? 0
        }
        .sheet(item: $addSheet) { sheet in
            switch sheet {
            case .course:
                AdminCourseFormView(course: Course())
            case .app:
                AdminAppFormView(app: StoreApp())
            case .software:
                AdminAppFormView(app: softwareDraft)
            case .story:
                AdminHighlightFormView(highlight: HighlightItem())
            case .post:
                AdminPromptPostFormView(post: PromptPost())
            }
        }
    }

    private var softwareDraft: StoreApp {
        var app = StoreApp()
        app.isSoftware = true
        app.category = "Software"
        return app
    }

    private func quickButton(_ title: String, color: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 3) {
                Image(systemName: "plus")
                    .font(.system(size: 11, weight: .bold))
                Text(title)
                    .font(.system(size: 11, weight: .bold))
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
            }
            .foregroundColor(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 10)
            .background(color)
            .clipShape(RoundedRectangle(cornerRadius: 12))
        }
        .buttonStyle(.plain)
    }

    private var promptPostsCard: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 12) {
                ZStack {
                    RoundedRectangle(cornerRadius: 12)
                        .fill(Color.black)
                        .frame(width: 40, height: 40)
                    Text(">_")
                        .font(.system(size: 16, weight: .heavy))
                        .foregroundColor(AdminPalette.liveGreen)
                }
                VStack(alignment: .leading, spacing: 2) {
                    Text("Prompt & Posts")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                    Text("\(repository.promptPosts.count) posts published • Live synced")
                        .font(.system(size: 11))
                        .foregroundColor(AdminPalette.textSlate)
                }
                Spacer()
                AdminBadge(text: "Admin Mode", bg: AdminPalette.greenBg, fg: AdminPalette.greenText, radius: 8, fontSize: 10)
            }

            HStack(spacing: 10) {
                Button { addSheet = .post } label: {
                    HStack(spacing: 4) {
                        Image(systemName: "plus")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(AdminPalette.liveGreen)
                        Text("New Post")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(.white)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 11)
                    .background(Color.black)
                    .clipShape(RoundedRectangle(cornerRadius: 12))
                }
                .buttonStyle(.plain)

                Button { navigate(.promptPosts) } label: {
                    Text("Manage All")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                        .frame(maxWidth: .infinity)
                        .padding(.vertical, 11)
                        .background(AppTheme.cardBackground)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                        .overlay(
                            RoundedRectangle(cornerRadius: 12)
                                .stroke(AdminPalette.slateBorder, lineWidth: 1)
                        )
                }
                .buttonStyle(.plain)
            }
        }
        .padding(16)
        .background(AppTheme.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: 18))
        .overlay(
            RoundedRectangle(cornerRadius: 18)
                .stroke(AdminPalette.slateBorder, lineWidth: 1)
        )
        .shadow(color: Color.black.opacity(0.06), radius: 4, x: 0, y: 2)
    }

    private var revenueHero: some View {
        VStack(alignment: .leading, spacing: 10) {
            Button { navigate(.analytics) } label: {
                VStack(alignment: .leading, spacing: 4) {
                    HStack {
                        Text("TOTAL REVENUE")
                            .font(.system(size: 12, weight: .bold))
                            .tracking(1)
                            .foregroundColor(Color(hex: 0xE0E0FF))
                        Spacer()
                        HStack(spacing: 4) {
                            Image(systemName: "chart.line.uptrend.xyaxis")
                                .font(.system(size: 11, weight: .bold))
                            Text("Analytics →")
                                .font(.system(size: 11, weight: .bold))
                        }
                        .foregroundColor(.white)
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(Color.white.opacity(0.2))
                        .clipShape(Capsule())
                    }
                    Text(AdminFormat.rupeesInt(filteredRevenue))
                        .font(.system(size: 34, weight: .heavy))
                        .foregroundColor(.white)
                    Text("From verified enrollments (\(revenueFilter)) • Tap for details")
                        .font(.system(size: 12))
                        .foregroundColor(Color(hex: 0xDCD6FF))
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)

            HStack(spacing: 8) {
                ForEach(["28D", "90D", "365D", "Lifetime"], id: \.self) { filter in
                    let selected = revenueFilter == filter
                    Button { revenueFilter = filter } label: {
                        Text(filter)
                            .font(.system(size: 12, weight: selected ? .heavy : .bold))
                            .foregroundColor(selected ? AppTheme.brandPurple : .white)
                            .frame(maxWidth: .infinity)
                            .padding(.vertical, 7)
                            .background(selected ? Color.white : Color.white.opacity(0.2))
                            .clipShape(RoundedRectangle(cornerRadius: 10))
                    }
                    .buttonStyle(.plain)
                }
            }

            Button { navigate(.analytics) } label: {
                HStack(spacing: 10) {
                    ZStack {
                        Circle()
                            .fill(Color.white.opacity(0.2))
                            .frame(width: 34, height: 34)
                        Image(systemName: "chart.bar.fill")
                            .font(.system(size: 15))
                            .foregroundColor(.white)
                    }
                    VStack(alignment: .leading, spacing: 1) {
                        Text("Detailed Analytics & Graphs")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(.white)
                        Text("Course & App sales breakdown, daily charts")
                            .font(.system(size: 10))
                            .foregroundColor(Color(hex: 0xE0E0FF))
                    }
                    Spacer()
                    Image(systemName: "arrow.right")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(.white)
                }
                .padding(12)
                .background(Color.white.opacity(0.18))
                .clipShape(RoundedRectangle(cornerRadius: 12))
                .overlay(
                    RoundedRectangle(cornerRadius: 12)
                        .stroke(Color.white.opacity(0.3), lineWidth: 1)
                )
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
        }
        .padding(20)
        .background(
            LinearGradient(
                colors: [AppTheme.brandPrimary, AppTheme.brandPurple],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        )
        .clipShape(RoundedRectangle(cornerRadius: 20))
        .shadow(color: Color.black.opacity(0.12), radius: 6, x: 0, y: 3)
    }
}

// MARK: - Analytics & Revenue

struct AdminAnalyticsView: View {
    @EnvironmentObject private var repository: StoreRepository
    var onBack: () -> Void = {}

    private enum SubTab: String, CaseIterable {
        case trends = "Trends"
        case courses = "Courses"
        case apps = "Apps & Software"
        case prompts = "Prompt Posts"

        var systemImage: String {
            switch self {
            case .trends: return "chart.line.uptrend.xyaxis"
            case .courses: return "graduationcap.fill"
            case .apps: return "square.grid.2x2.fill"
            case .prompts: return "doc.text.fill"
            }
        }
    }

    @State private var subTab: SubTab = .trends
    @State private var rangeDays = 7
    @State private var search = ""
    @State private var sortOption = "Revenue"
    @State private var appFilter = "All"
    @State private var expandedId: String? = nil
    @State private var deletePost: PromptPost? = nil
    @State private var errorMessage: String? = nil

    // Android AnalyticsSection: revenue sirf APPROVED payments se.
    private var approvedPayments: [PaymentRecord] {
        repository.payments.filter { $0.status.uppercased() == "APPROVED" }
    }

    private var coursePayments: [PaymentRecord] {
        let courseIds = Set(repository.courses.map(\.id))
        return approvedPayments.filter { payment in
            courseIds.contains(payment.courseId)
                || (!payment.courseTitle.hasPrefix("[APP]")
                    && !payment.courseTitle.hasPrefix("[SOFTWARE]")
                    && !repository.storeApps.contains { $0.id == payment.courseId })
        }
    }

    private var appPayments: [PaymentRecord] {
        let appIds = Set(repository.storeApps.map(\.id))
        return approvedPayments.filter { payment in
            appIds.contains(payment.courseId)
                || payment.courseTitle.hasPrefix("[APP]")
                || payment.courseTitle.hasPrefix("[SOFTWARE]")
        }
    }

    private var totalRevenue: Double { approvedPayments.reduce(0) { $0 + $1.amount } }
    private var courseRevenue: Double { coursePayments.reduce(0) { $0 + $1.amount } }
    private var totalDownloads: Int64 {
        repository.storeApps.reduce(0) { $0 + AdminFormat.parseCount($1.downloadsCount) }
    }
    // Android prompt views local counter se aata hai; iOS me uska data source nahi hai.
    private var totalPromptViews: Int64 { 0 }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                darkHeader

                VStack(alignment: .leading, spacing: 16) {
                    if let errorMessage {
                        AdminErrorBanner(message: errorMessage)
                    }

                    subTabRow

                    switch subTab {
                    case .trends: trendsTab
                    case .courses: coursesTab
                    case .apps: appsTab
                    case .prompts: promptsTab
                    }
                }
                .padding(16)
            }
        }
        .background(AppTheme.background)
        .task { await repository.fetchPayments() }
        .refreshable { await repository.refreshAdminData() }
        .confirmationDialog(
            "Delete Prompt Post",
            isPresented: Binding(
                get: { deletePost != nil },
                set: { if !$0 { deletePost = nil } }
            ),
            presenting: deletePost
        ) { post in
            Button("Delete", role: .destructive) {
                Task {
                    do {
                        try await repository.adminDeletePromptPost(post.id)
                    } catch {
                        errorMessage = error.localizedDescription
                    }
                    deletePost = nil
                }
            }
            Button("Cancel", role: .cancel) { deletePost = nil }
        } message: { post in
            Text("Are you sure you want to delete '\(post.title)'? This action cannot be undone.")
        }
    }

    // MARK: Dark KPI header

    private var darkHeader: some View {
        VStack(alignment: .leading, spacing: 14) {
            HStack(spacing: 12) {
                Button(action: onBack) {
                    ZStack {
                        Circle()
                            .fill(Color.white.opacity(0.2))
                            .frame(width: 36, height: 36)
                        Image(systemName: "arrow.left")
                            .font(.system(size: 15, weight: .bold))
                            .foregroundColor(.white)
                    }
                }
                .buttonStyle(.plain)

                VStack(alignment: .leading, spacing: 1) {
                    Text("Admin Business Analytics")
                        .font(.system(size: 17, weight: .bold))
                        .foregroundColor(.white)
                    Text("Live synced revenue, downloads & prompt views")
                        .font(.system(size: 11))
                        .foregroundColor(AdminPalette.darkHeaderSubtitle)
                }

                Spacer()

                HStack(spacing: 5) {
                    Circle()
                        .fill(AdminPalette.liveGreen)
                        .frame(width: 6, height: 6)
                    Text("LIVE DATA")
                        .font(.system(size: 9, weight: .heavy))
                        .foregroundColor(AdminPalette.liveGreen)
                }
                .padding(.horizontal, 9)
                .padding(.vertical, 5)
                .background(AdminPalette.revenueGreen.opacity(0.2))
                .clipShape(RoundedRectangle(cornerRadius: 12))
                .overlay(
                    RoundedRectangle(cornerRadius: 12)
                        .stroke(AdminPalette.revenueGreen, lineWidth: 1)
                )
            }

            HStack(spacing: 10) {
                kpiBadge(
                    title: "TOTAL REVENUE",
                    value: AdminFormat.rupeesInt(totalRevenue),
                    subtitle: "\(approvedPayments.count) active orders",
                    color: AdminPalette.revenueGreen
                )
                kpiBadge(
                    title: "APP DOWNLOADS",
                    value: AdminFormat.compact(totalDownloads),
                    subtitle: "\(repository.storeApps.count) apps & software",
                    color: AdminPalette.downloadsBlue
                )
            }
            HStack(spacing: 10) {
                kpiBadge(
                    title: "COURSE REVENUE",
                    value: AdminFormat.rupeesInt(courseRevenue),
                    subtitle: "\(coursePayments.count) course enrollments",
                    color: AdminPalette.courseAmber
                )
                kpiBadge(
                    title: "PROMPT VIEWS",
                    value: AdminFormat.compact(totalPromptViews),
                    subtitle: "\(repository.promptPosts.count) posts published",
                    color: AdminPalette.promptViolet
                )
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(AdminPalette.darkHeader)
        .clipShape(
            UnevenRoundedRectangle(
                topLeadingRadius: 0,
                bottomLeadingRadius: 24,
                bottomTrailingRadius: 24,
                topTrailingRadius: 0
            )
        )
    }

    private func kpiBadge(title: String, value: String, subtitle: String, color: Color) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(title)
                .font(.system(size: 9, weight: .bold))
                .tracking(0.5)
                .foregroundColor(AdminPalette.kpiTitle)
            Text(value)
                .font(.system(size: 17, weight: .heavy))
                .foregroundColor(color)
                .lineLimit(1)
                .minimumScaleFactor(0.7)
            Text(subtitle)
                .font(.system(size: 10))
                .foregroundColor(AdminPalette.kpiSubtitle)
                .lineLimit(1)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(10)
        .background(Color.white.opacity(0.1))
        .clipShape(RoundedRectangle(cornerRadius: 14))
        .overlay(
            RoundedRectangle(cornerRadius: 14)
                .stroke(color.opacity(0.4), lineWidth: 1)
        )
    }

    private var subTabRow: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(SubTab.allCases, id: \.self) { tab in
                    let selected = subTab == tab
                    Button {
                        subTab = tab
                        search = ""
                        sortOption = tab == .prompts ? "Views" : (tab == .apps ? "Downloads" : "Revenue")
                    } label: {
                        HStack(spacing: 6) {
                            Image(systemName: tab.systemImage)
                                .font(.system(size: 13, weight: .bold))
                            Text(tab.rawValue)
                                .font(.system(size: 12, weight: .bold))
                        }
                        .foregroundColor(selected ? .white : AdminPalette.textSlate)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 9)
                        .background(selected ? AppTheme.brandPrimary : AdminPalette.slateBg)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                        .overlay(
                            RoundedRectangle(cornerRadius: 12)
                                .stroke(selected ? Color.clear : AdminPalette.slateBorder, lineWidth: 1)
                        )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.vertical, 2)
        }
    }

    // MARK: Trends (daily graphs)

    private struct DailyStat: Identifiable {
        var id: Date { date }
        let date: Date
        let sellsCount: Int
        let revenue: Double
    }

    private var dailyStats: [DailyStat] {
        let calendar = Calendar.current
        let today = calendar.startOfDay(for: Date())
        return (0..<rangeDays).reversed().map { offset in
            let day = calendar.date(byAdding: .day, value: -offset, to: today) ?? today
            let next = calendar.date(byAdding: .day, value: 1, to: day) ?? day
            let dayPayments = approvedPayments.filter { payment in
                let date = Date(timeIntervalSince1970: TimeInterval(payment.timestamp) / 1000)
                return date >= day && date < next
            }
            return DailyStat(
                date: day,
                sellsCount: dayPayments.count,
                revenue: dayPayments.reduce(0) { $0 + $1.amount }
            )
        }
    }

    private func chartDateLabel(_ date: Date) -> String {
        let calendar = Calendar.current
        if calendar.isDateInToday(date) { return "Today" }
        if calendar.isDateInYesterday(date) { return "Y'day" }
        return AdminFormat.dayLabel(date)
    }

    private var trendsTab: some View {
        let stats = dailyStats
        return VStack(alignment: .leading, spacing: 16) {
            HStack(alignment: .top) {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Daily Real-time Trends")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                    Text("Showing performance for \(rangeDays)D")
                        .font(.system(size: 12))
                        .foregroundColor(AdminPalette.textSlate)
                }
                Spacer()
                HStack(spacing: 6) {
                    ForEach([7, 14, 30], id: \.self) { days in
                        let selected = rangeDays == days
                        Button { rangeDays = days } label: {
                            Text("\(days)D")
                                .font(.system(size: 12, weight: .bold))
                                .foregroundColor(selected ? .white : AdminPalette.textSlate)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 7)
                                .background(selected ? AppTheme.brandPrimary : AdminPalette.slateBg)
                                .clipShape(RoundedRectangle(cornerRadius: 10))
                                .overlay(
                                    RoundedRectangle(cornerRadius: 10)
                                        .stroke(selected ? Color.clear : AdminPalette.slateBorder, lineWidth: 1)
                                )
                        }
                        .buttonStyle(.plain)
                    }
                }
            }

            sellsChart(stats)
            revenueChart(stats)
            breakdownCard(stats)
        }
    }

    private func chartHeader(
        icon: String,
        iconBg: Color,
        iconColor: Color,
        title: String,
        subtitle: String,
        totalChip: String
    ) -> some View {
        HStack(spacing: 10) {
            ZStack {
                RoundedRectangle(cornerRadius: 10)
                    .fill(iconBg)
                    .frame(width: 36, height: 36)
                Image(systemName: icon)
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(iconColor)
            }
            VStack(alignment: .leading, spacing: 1) {
                Text(title)
                    .font(.system(size: 15, weight: .bold))
                    .foregroundColor(AdminPalette.textMain)
                Text(subtitle)
                    .font(.system(size: 11))
                    .foregroundColor(AdminPalette.textSlate)
            }
            Spacer()
            AdminBadge(text: totalChip, bg: iconBg, fg: iconColor, radius: 8)
        }
    }

    private func sellsChart(_ stats: [DailyStat]) -> some View {
        let maxSells = max(stats.map(\.sellsCount).max() ?? 0, 1)
        let total = stats.reduce(0) { $0 + $1.sellsCount }
        let peak = stats.max { $0.sellsCount < $1.sellsCount }
        let avg = stats.isEmpty ? 0 : Double(total) / Double(stats.count)
        return AdminCard {
            chartHeader(
                icon: "cart.fill",
                iconBg: AdminPalette.violetBg,
                iconColor: AppTheme.brandPrimary,
                title: "1. Daily Sells Graph",
                subtitle: "Verified purchases per day",
                totalChip: "\(total) Total Sells"
            )
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(alignment: .bottom, spacing: 6) {
                    ForEach(stats) { stat in
                        VStack(spacing: 4) {
                            Text("\(stat.sellsCount) sells")
                                .font(.system(size: 9, weight: .bold))
                                .foregroundColor(AdminPalette.textSlate)
                                .lineLimit(1)
                            ZStack(alignment: .bottom) {
                                RoundedRectangle(cornerRadius: 6)
                                    .fill(Color(light: 0xF1F5F9, dark: 0x222442))
                                    .frame(width: 26, height: 110)
                                RoundedRectangle(cornerRadius: 6)
                                    .fill(
                                        stat.sellsCount == 0
                                            ? AnyShapeStyle(Color(hex: 0xE2E8F0))
                                            : AnyShapeStyle(LinearGradient(
                                                colors: [Color(hex: 0x818CF8), AppTheme.brandPrimary],
                                                startPoint: .top,
                                                endPoint: .bottom
                                            ))
                                    )
                                    .frame(
                                        width: 26,
                                        height: max(4, 110 * Double(stat.sellsCount) / Double(maxSells))
                                    )
                            }
                            chartDatePill(stat.date, todayBg: AdminPalette.violetBg, todayFg: AppTheme.brandPrimary)
                        }
                        .frame(width: 58)
                    }
                }
                .padding(.vertical, 4)
            }
            Divider()
            HStack {
                Text("Peak: \(peak.map { chartDateLabel($0.date) } ?? "-") (\(peak?.sellsCount ?? 0) sells)")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(AdminPalette.textSlate)
                Spacer()
                Text(String(format: "Avg: %.1f sells/day", avg))
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(AdminPalette.textSlate)
            }
        }
    }

    private func revenueChart(_ stats: [DailyStat]) -> some View {
        let maxRevenue = max(stats.map(\.revenue).max() ?? 0, 1)
        let total = stats.reduce(0) { $0 + $1.revenue }
        let peak = stats.max { $0.revenue < $1.revenue }
        let avg = stats.isEmpty ? 0 : total / Double(stats.count)
        return AdminCard {
            chartHeader(
                icon: "indianrupeesign",
                iconBg: AdminPalette.greenBg,
                iconColor: AdminPalette.revenueGreen,
                title: "2. Daily Revenue Graph",
                subtitle: "Verified active revenue generated day-by-day",
                totalChip: "\(AdminFormat.rupeesInt(total)) Earned"
            )
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(alignment: .bottom, spacing: 6) {
                    ForEach(stats) { stat in
                        VStack(spacing: 4) {
                            Text(stat.revenue >= 1000
                                ? "₹\(AdminFormat.compact(Int64(stat.revenue)).lowercased())"
                                : AdminFormat.rupeesInt(stat.revenue))
                                .font(.system(size: 9, weight: .bold))
                                .foregroundColor(AdminPalette.textSlate)
                                .lineLimit(1)
                            ZStack(alignment: .bottom) {
                                RoundedRectangle(cornerRadius: 6)
                                    .fill(Color(light: 0xF1F5F9, dark: 0x222442))
                                    .frame(width: 28, height: 110)
                                RoundedRectangle(cornerRadius: 6)
                                    .fill(
                                        stat.revenue == 0
                                            ? AnyShapeStyle(Color(hex: 0xE2E8F0))
                                            : AnyShapeStyle(LinearGradient(
                                                colors: [AdminPalette.liveGreen, Color(hex: 0x059669)],
                                                startPoint: .top,
                                                endPoint: .bottom
                                            ))
                                    )
                                    .frame(width: 28, height: max(4, 110 * stat.revenue / maxRevenue))
                            }
                            chartDatePill(stat.date, todayBg: AdminPalette.greenBg, todayFg: AdminPalette.greenText)
                        }
                        .frame(width: 62)
                    }
                }
                .padding(.vertical, 4)
            }
            Divider()
            HStack {
                Text("Peak: \(peak.map { chartDateLabel($0.date) } ?? "-") (\(AdminFormat.rupeesInt(peak?.revenue ?? 0)))")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(AdminPalette.textSlate)
                Spacer()
                Text("Daily Avg: \(AdminFormat.rupeesInt(avg))/day")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(AdminPalette.textSlate)
            }
        }
    }

    @ViewBuilder
    private func chartDatePill(_ date: Date, todayBg: Color, todayFg: Color) -> some View {
        if Calendar.current.isDateInToday(date) {
            Text("Today")
                .font(.system(size: 9, weight: .bold))
                .foregroundColor(todayFg)
                .padding(.horizontal, 7)
                .padding(.vertical, 2)
                .background(todayBg)
                .clipShape(Capsule())
        } else {
            Text(chartDateLabel(date))
                .font(.system(size: 9))
                .foregroundColor(AdminPalette.textSlate)
                .padding(.vertical, 2)
        }
    }

    private func breakdownCard(_ stats: [DailyStat]) -> some View {
        AdminCard(
            title: "Daily Breakdown Summary",
            subtitle: "Verified active purchases & revenue day-wise"
        ) {
            ForEach(stats.reversed()) { stat in
                HStack(spacing: 10) {
                    Circle()
                        .fill(stat.sellsCount > 0 ? AdminPalette.revenueGreen : Color(hex: 0xCBD5E1))
                        .frame(width: 9, height: 9)
                    Text(AdminFormat.fullDayLabel(stat.date))
                        .font(.system(size: 13))
                        .foregroundColor(AdminPalette.textMain)
                    Spacer()
                    Text("\(stat.sellsCount) sells")
                        .font(.system(size: 12))
                        .foregroundColor(AdminPalette.textSlate)
                    Text(AdminFormat.rupeesInt(stat.revenue))
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(stat.revenue > 0 ? AdminPalette.greenText : AdminPalette.textMain)
                        .frame(width: 80, alignment: .trailing)
                }
                Divider()
            }
        }
    }

    // MARK: Courses / Apps / Prompts tabs

    private func buyers(for itemId: String) -> [PaymentRecord] {
        approvedPayments.filter { $0.courseId == itemId }
    }

    private func sortPills(_ options: [String]) -> some View {
        AdminFilterPills(options: options, selection: $sortOption)
    }

    private var coursesTab: some View {
        let filtered = repository.courses.filter {
            search.isEmpty
                || $0.title.localizedCaseInsensitiveContains(search)
                || $0.categoryName.localizedCaseInsensitiveContains(search)
        }
        let sorted = filtered.sorted { a, b in
            switch sortOption {
            case "Buyers": return buyers(for: a.id).count > buyers(for: b.id).count
            case "Views": return a.viewsCount > b.viewsCount
            case "Name": return a.title.lowercased() < b.title.lowercased()
            default:
                return buyers(for: a.id).reduce(0) { $0 + $1.amount }
                    > buyers(for: b.id).reduce(0) { $0 + $1.amount }
            }
        }
        return VStack(alignment: .leading, spacing: 12) {
            AdminSearchField(
                placeholder: "Search course by title or category...",
                text: $search,
                iconColor: AppTheme.brandPrimary
            )
            HStack {
                Text("Active Courses (\(sorted.count))")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(AdminPalette.textMain)
                Spacer()
            }
            sortPills(["Revenue", "Buyers", "Views", "Name"])

            if sorted.isEmpty {
                AdminEmptyState(message: "No active courses found")
            }
            ForEach(sorted) { course in
                let itemBuyers = buyers(for: course.id)
                AdminCard {
                    HStack(spacing: 12) {
                        AdminThumb(
                            urlString: course.bannerUrl,
                            width: 54,
                            height: 54,
                            systemImage: "graduationcap.fill",
                            cornerRadius: 12,
                            placeholderBg: AdminPalette.violetBg,
                            placeholderColor: AppTheme.brandPrimary
                        )
                        VStack(alignment: .leading, spacing: 2) {
                            Text(course.title)
                                .font(.system(size: 15, weight: .bold))
                                .foregroundColor(AdminPalette.textMain)
                                .lineLimit(1)
                            Text("\(course.categoryName.isEmpty ? "General" : course.categoryName) • Price: \(AdminFormat.rupeesInt(course.price))")
                                .font(.system(size: 12))
                                .foregroundColor(AdminPalette.textSlate)
                        }
                        Spacer()
                    }
                    HStack {
                        metric("person.fill", "Buyers", "\(itemBuyers.count)", AppTheme.brandPrimary)
                        metric("indianrupeesign", "Revenue", AdminFormat.rupeesInt(itemBuyers.reduce(0) { $0 + $1.amount }), AdminPalette.revenueGreen)
                        metric("eye.fill", "Views", AdminFormat.compact(course.viewsCount), Color(hex: 0xD97706))
                    }
                    buyersToggle(
                        id: course.id,
                        buyers: itemBuyers,
                        emptyText: "No verified buyers yet."
                    )
                }
            }
        }
    }

    private var appsTab: some View {
        let filtered = repository.storeApps.filter { app in
            let matchesFilter: Bool
            switch appFilter {
            case "Mobile Apps": matchesFilter = !app.isSoftware
            case "PC Software": matchesFilter = app.isSoftware
            case "Free": matchesFilter = app.isFree || app.price <= 0
            case "Paid": matchesFilter = !app.isFree && app.price > 0
            default: matchesFilter = true
            }
            return matchesFilter
                && (search.isEmpty || app.title.localizedCaseInsensitiveContains(search))
        }
        let sorted = filtered.sorted { a, b in
            switch sortOption {
            case "Revenue":
                return buyers(for: a.id).reduce(0) { $0 + $1.amount }
                    > buyers(for: b.id).reduce(0) { $0 + $1.amount }
            case "Buyers": return buyers(for: a.id).count > buyers(for: b.id).count
            case "Name": return a.title.lowercased() < b.title.lowercased()
            default:
                return AdminFormat.parseCount(a.downloadsCount)
                    > AdminFormat.parseCount(b.downloadsCount)
            }
        }
        return VStack(alignment: .leading, spacing: 12) {
            AdminSearchField(
                placeholder: "Search app or software by title...",
                text: $search,
                iconColor: AppTheme.brandPrimary
            )
            AdminFilterPills(
                options: ["All", "Mobile Apps", "PC Software", "Free", "Paid"],
                selection: $appFilter
            )
            Text("Catalog (\(sorted.count))")
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(AdminPalette.textMain)
            sortPills(["Downloads", "Revenue", "Buyers", "Name"])

            if sorted.isEmpty {
                AdminEmptyState(message: "No matching apps or software found")
            }
            ForEach(sorted) { app in
                let itemBuyers = buyers(for: app.id)
                let downloads = AdminFormat.parseCount(app.downloadsCount)
                AdminCard {
                    HStack(spacing: 12) {
                        AdminThumb(
                            urlString: app.logo,
                            width: 54,
                            height: 54,
                            systemImage: "square.grid.2x2.fill",
                            cornerRadius: 14,
                            placeholderBg: AdminPalette.violetBg,
                            placeholderColor: AppTheme.brandPrimary
                        )
                        VStack(alignment: .leading, spacing: 3) {
                            HStack(spacing: 6) {
                                Text(app.title)
                                    .font(.system(size: 15, weight: .bold))
                                    .foregroundColor(AdminPalette.textMain)
                                    .lineLimit(1)
                                AdminBadge(
                                    text: app.isSoftware ? "PC" : "APP",
                                    bg: app.isSoftware ? Color(hex: 0xE0F2FE) : AdminPalette.violetBg,
                                    fg: app.isSoftware ? Color(hex: 0x0369A1) : AppTheme.brandPrimary,
                                    radius: 6,
                                    fontSize: 10
                                )
                            }
                            Text("\(app.category) • Price: \(app.isFree || app.price <= 0 ? "FREE" : AdminFormat.rupeesInt(app.price))")
                                .font(.system(size: 12))
                                .foregroundColor(AdminPalette.textSlate)
                        }
                        Spacer()
                    }
                    HStack {
                        metric("arrow.down.circle.fill", "Downloads", "\(AdminFormat.compact(downloads)) (\(downloads))", AdminPalette.quickSoftware)
                        metric("indianrupeesign", "Revenue", AdminFormat.rupeesInt(itemBuyers.reduce(0) { $0 + $1.amount }), AdminPalette.revenueGreen)
                        metric("person.fill", "Buyers", "\(itemBuyers.count)", AppTheme.brandPrimary)
                    }
                    buyersToggle(
                        id: app.id,
                        buyers: itemBuyers,
                        emptyText: app.isFree || app.price <= 0
                            ? "This is a free app/software (No paid orders required)."
                            : "No buyers have purchased this app yet."
                    )
                }
            }
        }
    }

    private func metric(_ icon: String, _ label: String, _ value: String, _ color: Color) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            HStack(spacing: 4) {
                Image(systemName: icon)
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(color)
                Text(label)
                    .font(.system(size: 9, weight: .bold))
                    .foregroundColor(AdminPalette.textSlate)
            }
            Text(value)
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(AdminPalette.textMain)
                .lineLimit(1)
                .minimumScaleFactor(0.7)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    @ViewBuilder
    private func buyersToggle(id: String, buyers: [PaymentRecord], emptyText: String) -> some View {
        Button {
            expandedId = expandedId == id ? nil : id
        } label: {
            HStack(spacing: 4) {
                Text(expandedId == id ? "Hide Buyers List" : "View Buyers List (\(buyers.count))")
                    .font(.system(size: 12, weight: .bold))
                    .foregroundColor(AppTheme.brandPrimary)
                Image(systemName: expandedId == id ? "chevron.up" : "chevron.down")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(AppTheme.brandPrimary)
                Spacer()
            }
            .contentShape(Rectangle())
        }
        .buttonStyle(.plain)

        if expandedId == id {
            if buyers.isEmpty {
                Text(emptyText)
                    .font(.system(size: 12))
                    .foregroundColor(AdminPalette.textSlate)
            }
            ForEach(buyers) { buyer in
                HStack(spacing: 10) {
                    ZStack {
                        Circle()
                            .fill(AdminPalette.violetBg)
                            .frame(width: 36, height: 36)
                        Text(String((buyer.userEmail.isEmpty ? "U" : buyer.userEmail).prefix(1)).uppercased())
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(AppTheme.brandPrimary)
                    }
                    VStack(alignment: .leading, spacing: 1) {
                        Text(buyer.userEmail.isEmpty ? "User: \(String(buyer.userId.prefix(8)))" : buyer.userEmail)
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(AdminPalette.textMain)
                            .lineLimit(1)
                        Text(AdminFormat.fullDateTime(buyer.timestamp))
                            .font(.system(size: 11))
                            .foregroundColor(AdminPalette.textSlate)
                        if !buyer.utrNumber.isEmpty {
                            HStack(spacing: 4) {
                                Text("UTR: \(buyer.utrNumber)")
                                    .font(.system(size: 11))
                                    .foregroundColor(AdminPalette.textSlate)
                                    .lineLimit(1)
                                Button {
                                    AdminFormat.copyToClipboard(buyer.utrNumber)
                                } label: {
                                    Image(systemName: "doc.on.doc")
                                        .font(.system(size: 11))
                                        .foregroundColor(AppTheme.brandPrimary)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                    Spacer()
                    VStack(alignment: .trailing, spacing: 3) {
                        Text(AdminFormat.rupeesInt(buyer.amount))
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(AdminPalette.textMain)
                        AdminStatusChip.payment(buyer.status)
                    }
                }
                Divider()
            }
        }
    }

    private var promptsTab: some View {
        let filtered = repository.promptPosts.filter {
            search.isEmpty || $0.title.localizedCaseInsensitiveContains(search)
        }
        let sorted = filtered.sorted { a, b in
            switch sortOption {
            case "Date": return a.createdAt > b.createdAt
            case "Title": return a.title.lowercased() < b.title.lowercased()
            default: return a.createdAt > b.createdAt
            }
        }
        let avgViews = repository.promptPosts.isEmpty
            ? 0
            : Int(totalPromptViews) / repository.promptPosts.count
        return VStack(alignment: .leading, spacing: 12) {
            AdminCard {
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Prompt & Posts Engagement")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(AdminPalette.textMain)
                        Text("Total \(AdminFormat.compact(totalPromptViews)) views across \(repository.promptPosts.count) published prompts")
                            .font(.system(size: 12))
                            .foregroundColor(AdminPalette.textSlate)
                    }
                    Spacer()
                    AdminBadge(
                        text: "Avg: \(avgViews) / post",
                        bg: AdminPalette.violetBg,
                        fg: AppTheme.brandPrimary,
                        radius: 8
                    )
                }
            }

            AdminSearchField(placeholder: "Search prompt posts...", text: $search)
            Text("Published Posts (\(sorted.count))")
                .font(.system(size: 16, weight: .bold))
                .foregroundColor(AdminPalette.textMain)
            sortPills(["Views", "Date", "Title"])

            if sorted.isEmpty {
                AdminEmptyState(message: "No prompt posts created yet")
            }
            ForEach(sorted) { post in
                AdminCard {
                    HStack(spacing: 12) {
                        ZStack {
                            RoundedRectangle(cornerRadius: 12)
                                .fill(Color.black)
                                .frame(width: 42, height: 42)
                            Text(">_")
                                .font(.system(size: 15, weight: .heavy))
                                .foregroundColor(AdminPalette.liveGreen)
                        }
                        VStack(alignment: .leading, spacing: 2) {
                            Text(post.title.isEmpty ? "Untitled Prompt" : post.title)
                                .font(.system(size: 15, weight: .bold))
                                .foregroundColor(AdminPalette.textMain)
                                .lineLimit(1)
                            Text("\(AdminFormat.fullDate(post.createdAt)) • \(post.blocks.count) content blocks")
                                .font(.system(size: 12))
                                .foregroundColor(AdminPalette.textSlate)
                            HStack(spacing: 4) {
                                Image(systemName: "eye.fill")
                                    .font(.system(size: 11))
                                    .foregroundColor(AdminPalette.textSlate)
                                Text("\(AdminFormat.compact(0)) views")
                                    .font(.system(size: 11, weight: .bold))
                                    .foregroundColor(AdminPalette.textSlate)
                            }
                        }
                        Spacer()
                        AdminIconButton(systemImage: "trash", color: AdminPalette.redIcon) {
                            deletePost = post
                        }
                    }
                }
            }
        }
    }
}
