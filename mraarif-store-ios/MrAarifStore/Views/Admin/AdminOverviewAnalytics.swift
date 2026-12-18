import SwiftUI

// Android DashboardSection (overview stats + quick actions)
// aur AnalyticsSection.kt (4 sub-tabs: General / Courses / Apps / Prompts).

// MARK: - Dashboard Overview

struct AdminOverviewView: View {
    @EnvironmentObject private var repository: StoreRepository
    var navigate: (AdminSection) -> Void

    @State private var totalUsers: Int? = nil

    private var pendingPayments: [PaymentRecord] {
        repository.payments.filter { $0.status.uppercased() == "PENDING" }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                    AdminStatCard(
                        title: "Active Courses",
                        value: "\(repository.courses.count)",
                        subtitle: "\(repository.courses.reduce(0) { $0 + $1.episodes.count }) episodes",
                        systemImage: "book.fill"
                    )
                    AdminStatCard(
                        title: "Store Apps",
                        value: "\(repository.storeApps.count)",
                        subtitle: "\(repository.regularApps.count) apps • \(repository.softwareApps.count) software",
                        systemImage: "square.grid.2x2.fill",
                        color: AppTheme.brandPurple
                    )
                    AdminStatCard(
                        title: "Total Users",
                        value: totalUsers.map(String.init) ?? "…",
                        subtitle: "users table",
                        systemImage: "person.2.fill",
                        color: AppTheme.accentSuccess
                    )
                    AdminStatCard(
                        title: "Verifications",
                        value: "\(pendingPayments.count)",
                        subtitle: "pending payments",
                        systemImage: "creditcard.fill",
                        color: AppTheme.accentGold
                    )
                }

                AdminCard(title: "Quick Actions") {
                    LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible()), GridItem(.flexible())], spacing: 10) {
                        quickAction("+ Course", "book") { navigate(.courses) }
                        quickAction("+ App", "app.badge") { navigate(.apps) }
                        quickAction("+ Software", "laptopcomputer") { navigate(.apps) }
                        quickAction("+ Story", "sparkles.rectangle.stack") { navigate(.homepageCustomizer) }
                        quickAction("+ New Post", "doc.text") { navigate(.promptPosts) }
                        quickAction("Analytics", "chart.line.uptrend.xyaxis") { navigate(.analytics) }
                    }
                }

                AdminCard(title: "Recent Payments") {
                    if repository.payments.isEmpty {
                        Text("No payment submissions yet.")
                            .font(.subheadline)
                            .foregroundColor(AppTheme.textSecondary)
                    } else {
                        ForEach(repository.payments.prefix(5)) { payment in
                            HStack {
                                VStack(alignment: .leading, spacing: 2) {
                                    Text(payment.courseTitle)
                                        .font(.subheadline.bold())
                                        .foregroundColor(AppTheme.textPrimary)
                                        .lineLimit(1)
                                    Text(payment.userEmail)
                                        .font(.caption)
                                        .foregroundColor(AppTheme.textSecondary)
                                        .lineLimit(1)
                                }
                                Spacer()
                                VStack(alignment: .trailing, spacing: 2) {
                                    Text(AdminFormat.rupees(payment.amount))
                                        .font(.subheadline.bold())
                                        .foregroundColor(AppTheme.textPrimary)
                                    AdminStatusChip.payment(payment.status)
                                }
                            }
                            if payment.id != repository.payments.prefix(5).last?.id {
                                Divider()
                            }
                        }
                        Button("Manage All") { navigate(.payments) }
                            .font(.subheadline.bold())
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .task {
            await repository.fetchPayments()
            totalUsers = (try? await repository.adminFetchUsers())?.count
        }
        .refreshable {
            await repository.refreshAdminData()
            totalUsers = (try? await repository.adminFetchUsers())?.count
        }
    }

    private func quickAction(_ title: String, _ icon: String, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            VStack(spacing: 6) {
                Image(systemName: icon)
                    .font(.title3)
                Text(title)
                    .font(.caption.bold())
                    .lineLimit(1)
                    .minimumScaleFactor(0.7)
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 12)
            .foregroundColor(AppTheme.brandPrimary)
            .background(AppTheme.brandPrimary.opacity(0.1))
            .clipShape(RoundedRectangle(cornerRadius: 12))
        }
    }
}

// MARK: - Analytics & Revenue

struct AdminAnalyticsView: View {
    @EnvironmentObject private var repository: StoreRepository

    private enum SubTab: String, CaseIterable {
        case general = "General"
        case courses = "Courses"
        case apps = "Apps"
        case prompts = "Prompts"
    }

    @State private var subTab: SubTab = .general
    @State private var rangeDays = 7
    @State private var search = ""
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

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage {
                    AdminErrorBanner(message: errorMessage)
                }

                LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: 12) {
                    AdminStatCard(
                        title: "TOTAL REVENUE",
                        value: AdminFormat.rupees(totalRevenue),
                        subtitle: "\(approvedPayments.count) active orders",
                        systemImage: "indianrupeesign.circle.fill",
                        color: AppTheme.accentSuccess
                    )
                    AdminStatCard(
                        title: "APP DOWNLOADS",
                        value: "\(totalDownloads)",
                        subtitle: "\(repository.storeApps.count) apps & software",
                        systemImage: "arrow.down.circle.fill"
                    )
                    AdminStatCard(
                        title: "COURSE REVENUE",
                        value: AdminFormat.rupees(courseRevenue),
                        subtitle: "\(coursePayments.count) course enrollments",
                        systemImage: "book.fill",
                        color: AppTheme.brandPurple
                    )
                    AdminStatCard(
                        title: "PROMPT POSTS",
                        value: "\(repository.promptPosts.count)",
                        subtitle: "posts published (views Android local counter hai)",
                        systemImage: "terminal.fill",
                        color: AppTheme.accentGold
                    )
                }

                Picker("Analytics", selection: $subTab) {
                    ForEach(SubTab.allCases, id: \.self) { tab in
                        Text(tab.rawValue).tag(tab)
                    }
                }
                .pickerStyle(.segmented)

                switch subTab {
                case .general: generalTab
                case .courses: coursesTab
                case .apps: appsTab
                case .prompts: promptsTab
                }
            }
            .padding(16)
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

    // MARK: General (daily trends)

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

    private var generalTab: some View {
        VStack(alignment: .leading, spacing: 16) {
            Picker("Range", selection: $rangeDays) {
                Text("7 Days").tag(7)
                Text("14 Days").tag(14)
                Text("30 Days").tag(30)
            }
            .pickerStyle(.segmented)

            AdminCard(title: "Daily Revenue") {
                let stats = dailyStats
                let maxRevenue = max(stats.map(\.revenue).max() ?? 0, 1)
                HStack(alignment: .bottom, spacing: 4) {
                    ForEach(stats) { stat in
                        VStack(spacing: 4) {
                            RoundedRectangle(cornerRadius: 3)
                                .fill(AppTheme.brandGradient)
                                .frame(height: max(4, 90 * stat.revenue / maxRevenue))
                            if rangeDays <= 7 {
                                Text(AdminFormat.dayLabel(stat.date))
                                    .font(.system(size: 8))
                                    .foregroundColor(AppTheme.textMuted)
                                    .lineLimit(1)
                                    .minimumScaleFactor(0.5)
                            }
                        }
                        .frame(maxWidth: .infinity)
                    }
                }
                .frame(height: rangeDays <= 7 ? 115 : 100, alignment: .bottom)
            }

            AdminCard(title: "Daily Sells") {
                let stats = dailyStats
                let maxSells = max(stats.map(\.sellsCount).max() ?? 0, 1)
                HStack(alignment: .bottom, spacing: 4) {
                    ForEach(stats) { stat in
                        RoundedRectangle(cornerRadius: 3)
                            .fill(AppTheme.accentSuccess)
                            .frame(height: max(4, 70 * Double(stat.sellsCount) / Double(maxSells)))
                            .frame(maxWidth: .infinity)
                    }
                }
                .frame(height: 80, alignment: .bottom)
            }

            AdminCard(title: "Day-wise Breakdown") {
                ForEach(dailyStats.reversed()) { stat in
                    HStack {
                        Text(AdminFormat.dayLabel(stat.date))
                            .font(.subheadline)
                            .foregroundColor(AppTheme.textPrimary)
                        Spacer()
                        Text("\(stat.sellsCount) sells")
                            .font(.caption)
                            .foregroundColor(AppTheme.textSecondary)
                        Text(AdminFormat.rupees(stat.revenue))
                            .font(.subheadline.bold())
                            .foregroundColor(AppTheme.textPrimary)
                            .frame(width: 90, alignment: .trailing)
                    }
                    Divider()
                }
            }

            AdminCard(title: "Recent Payments") {
                if repository.payments.isEmpty {
                    Text("No payment submissions yet.")
                        .font(.subheadline)
                        .foregroundColor(AppTheme.textSecondary)
                } else {
                    ForEach(repository.payments.prefix(10)) { payment in
                        HStack {
                            VStack(alignment: .leading, spacing: 2) {
                                Text(payment.courseTitle)
                                    .font(.subheadline.bold())
                                    .foregroundColor(AppTheme.textPrimary)
                                    .lineLimit(1)
                                Text("\(payment.userEmail) • \(AdminFormat.dateTime(payment.timestamp))")
                                    .font(.caption)
                                    .foregroundColor(AppTheme.textSecondary)
                                    .lineLimit(1)
                            }
                            Spacer()
                            VStack(alignment: .trailing, spacing: 2) {
                                Text(AdminFormat.rupees(payment.amount))
                                    .font(.subheadline.bold())
                                AdminStatusChip.payment(payment.status)
                            }
                        }
                        Divider()
                    }
                }
            }
        }
    }

    // MARK: Courses / Apps tabs

    private func buyers(for itemId: String) -> [PaymentRecord] {
        approvedPayments.filter { $0.courseId == itemId }
    }

    private var coursesTab: some View {
        VStack(alignment: .leading, spacing: 12) {
            TextField("Search course by title or category...", text: $search)
                .textFieldStyle(.roundedBorder)
            let filtered = repository.courses.filter {
                search.isEmpty
                    || $0.title.localizedCaseInsensitiveContains(search)
                    || $0.categoryName.localizedCaseInsensitiveContains(search)
            }
            if filtered.isEmpty {
                AdminEmptyState(message: "No active courses found", systemImage: "book")
            }
            ForEach(filtered) { course in
                let itemBuyers = buyers(for: course.id)
                AdminCard {
                    HStack(spacing: 12) {
                        AdminThumb(urlString: course.bannerUrl, systemImage: "book")
                        VStack(alignment: .leading, spacing: 2) {
                            Text(course.title)
                                .font(.subheadline.bold())
                                .foregroundColor(AppTheme.textPrimary)
                            Text(course.categoryName)
                                .font(.caption)
                                .foregroundColor(AppTheme.textSecondary)
                        }
                        Spacer()
                    }
                    HStack {
                        metric("Buyers", "\(itemBuyers.count)")
                        metric("Revenue", AdminFormat.rupees(itemBuyers.reduce(0) { $0 + $1.amount }))
                        metric("Views", "\(course.viewsCount)")
                    }
                    buyersToggle(id: course.id, buyers: itemBuyers)
                }
            }
        }
    }

    private var appsTab: some View {
        VStack(alignment: .leading, spacing: 12) {
            TextField("Search app or software by title...", text: $search)
                .textFieldStyle(.roundedBorder)
            let filtered = repository.storeApps.filter {
                search.isEmpty || $0.title.localizedCaseInsensitiveContains(search)
            }
            if filtered.isEmpty {
                AdminEmptyState(message: "No matching apps or software found", systemImage: "square.grid.2x2")
            }
            ForEach(filtered) { app in
                let itemBuyers = buyers(for: app.id)
                AdminCard {
                    HStack(spacing: 12) {
                        AdminThumb(urlString: app.logo, width: 48, height: 48, systemImage: "app")
                        VStack(alignment: .leading, spacing: 2) {
                            Text(app.title)
                                .font(.subheadline.bold())
                                .foregroundColor(AppTheme.textPrimary)
                            Text(app.isSoftware ? "Software" : "App")
                                .font(.caption)
                                .foregroundColor(AppTheme.textSecondary)
                        }
                        Spacer()
                    }
                    HStack {
                        metric("Downloads", app.downloadsCount)
                        metric("Revenue", AdminFormat.rupees(itemBuyers.reduce(0) { $0 + $1.amount }))
                        metric("Buyers", "\(itemBuyers.count)")
                    }
                    buyersToggle(id: app.id, buyers: itemBuyers)
                }
            }
        }
    }

    private func metric(_ label: String, _ value: String) -> some View {
        VStack(alignment: .leading, spacing: 2) {
            Text(value)
                .font(.subheadline.bold())
                .foregroundColor(AppTheme.textPrimary)
            Text(label)
                .font(.caption2)
                .foregroundColor(AppTheme.textSecondary)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    @ViewBuilder
    private func buyersToggle(id: String, buyers: [PaymentRecord]) -> some View {
        if !buyers.isEmpty {
            Button(expandedId == id ? "Hide Buyers" : "Show Buyers (\(buyers.count))") {
                expandedId = expandedId == id ? nil : id
            }
            .font(.caption.bold())
            if expandedId == id {
                ForEach(buyers) { buyer in
                    HStack {
                        VStack(alignment: .leading, spacing: 2) {
                            Text(buyer.userEmail)
                                .font(.caption)
                                .foregroundColor(AppTheme.textPrimary)
                            Text("UTR: \(buyer.utrNumber)")
                                .font(.caption2)
                                .foregroundColor(AppTheme.textSecondary)
                        }
                        Spacer()
                        Button("Copy") {
                            AdminFormat.copyToClipboard(buyer.userEmail)
                        }
                        .font(.caption.bold())
                    }
                    Divider()
                }
            }
        }
    }

    // MARK: Prompts tab

    private var promptsTab: some View {
        VStack(alignment: .leading, spacing: 12) {
            TextField("Search prompt posts...", text: $search)
                .textFieldStyle(.roundedBorder)
            let filtered = repository.promptPosts.filter {
                search.isEmpty || $0.title.localizedCaseInsensitiveContains(search)
            }
            if filtered.isEmpty {
                AdminEmptyState(message: "No prompt posts created yet", systemImage: "terminal")
            }
            ForEach(filtered) { post in
                AdminCard {
                    HStack(spacing: 12) {
                        Text(">_")
                            .font(.headline.bold())
                            .foregroundColor(AppTheme.accentSuccess)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(post.title)
                                .font(.subheadline.bold())
                                .foregroundColor(AppTheme.textPrimary)
                            Text("\(post.blocks.count) blocks • \(AdminFormat.dateTime(post.updatedAt))")
                                .font(.caption)
                                .foregroundColor(AppTheme.textSecondary)
                        }
                        Spacer()
                        Button(role: .destructive) {
                            deletePost = post
                        } label: {
                            Image(systemName: "trash")
                        }
                    }
                }
            }
        }
    }
}
