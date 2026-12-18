import SwiftUI

// Android app detail (Play Store jaisa): logo, developer, rating/downloads/
// size/version, screenshots carousel, About expand, Similar Apps, share.
// Download: iOS par APK install nahi hota — link browser me khulta hai,
// Android note ke saath. Paid: Pay to Download -> payment sheet (UTR).

struct StudentAppDetailView: View {
    let app: StoreApp

    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.openURL) private var openURL

    @State private var showFullDescription = false
    @State private var showPayment = false
    @State private var showAuth = false
    @State private var pendingBuy = false
    @State private var selectedScreenshot: String?
    @State private var downloadNote: String?

    private var isOwned: Bool {
        repository.studentOwnsApp(app, user: auth.currentUser)
    }

    private var isPending: Bool {
        guard let user = auth.currentUser else { return false }
        return repository.studentHasPendingPayment(itemId: app.id, user: user)
    }

    private var similarApps: [StoreApp] {
        repository.storeApps.filter {
            $0.id != app.id && $0.isSoftware == app.isSoftware
                && $0.category == app.category
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 18) {
                headerSection
                statsSection
                priceSection
                if !app.screenshots.isEmpty {
                    screenshotsSection
                }
                if !app.description.isEmpty {
                    aboutSection
                }
                if !similarApps.isEmpty {
                    similarSection
                }
            }
            .padding(.horizontal, 16)
            .padding(.bottom, 120)
        }
        .background(AppTheme.background)
        .navigationTitle(app.title)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                if let shareUrl = StudentFormat.url(app.downloadUrl) {
                    ShareLink(item: shareUrl) {
                        Image(systemName: "square.and.arrow.up")
                    }
                }
            }
        }
        .safeAreaInset(edge: .bottom) {
            bottomBar
        }
        .sheet(isPresented: $showPayment) {
            StudentPaymentSheetView(
                itemId: app.id,
                itemTitle: app.title,
                isApp: true,
                price: app.price,
                qrUrl: app.qrCodeUrl,
                upiId: app.upiId,
                coupon20: app.coupon20,
                coupon50: app.coupon50,
                coupon100: app.coupon100,
                coupon20Qr: app.coupon20Qr,
                coupon50Qr: app.coupon50Qr,
                coupon100Qr: app.coupon100Qr,
                onCoupon100Unlock: {
                    guard let user = auth.currentUser else { return }
                    StudentLocalStore.unlockAppWithCoupon100(
                        userId: user.uid, appId: app.id
                    )
                }
            )
        }
        .sheet(isPresented: $showAuth) {
            AuthView()
        }
        .sheet(item: Binding(
            get: { selectedScreenshot.map { StudentScreenshotItem(url: $0) } },
            set: { selectedScreenshot = $0?.url }
        )) { item in
            StudentScreenshotViewer(screenshots: app.screenshots,
                                    startUrl: item.url)
        }
        .alert("Download", isPresented: Binding(
            get: { downloadNote != nil },
            set: { if !$0 { downloadNote = nil } }
        )) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(downloadNote ?? "")
        }
        .onChange(of: auth.currentUser) { user in
            if user != nil && pendingBuy {
                pendingBuy = false
                showAuth = false
                showPayment = true
            }
        }
        .task {
            await repository.fetchPayments()
        }
        .refreshable {
            await repository.refresh()
            await repository.fetchPayments()
        }
    }

    // MARK: - Sections

    private var headerSection: some View {
        HStack(alignment: .top, spacing: 14) {
            StudentRemoteImage(
                urlString: app.logo,
                systemFallback: app.isSoftware ? "laptopcomputer" : "square.grid.2x2.fill"
            )
            .frame(width: 84, height: 84)
            .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))

            VStack(alignment: .leading, spacing: 4) {
                Text(app.title)
                    .font(.title3.bold())
                    .foregroundStyle(AppTheme.textPrimary)
                Text("MrAarif Official")
                    .font(.subheadline.bold())
                    .foregroundStyle(AppTheme.brandPrimary)
                Text(app.category)
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
                if isOwned && !(app.isFree || app.price <= 0) {
                    StudentBadge(text: "Purchased ✓")
                } else if isPending {
                    StudentBadge(text: "Verification Pending",
                                 color: AppTheme.accentGold)
                }
            }
            Spacer()
        }
        .padding(.top, 8)
    }

    private var statsSection: some View {
        HStack(spacing: 0) {
            statItem(value: app.rating, label: "★ Rating")
            divider
            statItem(value: app.downloadsCount, label: "Downloads")
            divider
            statItem(value: app.size, label: "Size")
            divider
            statItem(value: app.version, label: "Version")
        }
        .padding(.vertical, 14)
        .studentCard()
    }

    private var divider: some View {
        Rectangle()
            .fill(AppTheme.border)
            .frame(width: 1, height: 36)
    }

    private func statItem(value: String, label: String) -> some View {
        VStack(spacing: 2) {
            Text(value)
                .font(.subheadline.bold())
                .foregroundStyle(AppTheme.textPrimary)
                .lineLimit(1)
            Text(label)
                .font(.caption2)
                .foregroundStyle(AppTheme.textSecondary)
        }
        .frame(maxWidth: .infinity)
    }

    private var priceSection: some View {
        HStack {
            VStack(alignment: .leading, spacing: 4) {
                StudentPriceRow(price: app.price,
                                originalPrice: app.effectiveOriginalPrice,
                                discountPercent: app.effectiveDiscountPercent,
                                isFree: app.isFree,
                                fontSize: 22)
                Text("Validity : Lifetime")
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
            }
            Spacer()
            Text(app.isSoftware ? "PC Tools" : "Android App")
                .font(.caption.bold())
                .foregroundStyle(AppTheme.textSecondary)
        }
        .padding(16)
        .studentCard()
    }

    private var screenshotsSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Screenshots (\(app.screenshots.count))")
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    ForEach(app.screenshots, id: \.self) { shot in
                        Button {
                            selectedScreenshot = shot
                        } label: {
                            StudentRemoteImage(urlString: shot,
                                               systemFallback: "photo.fill")
                                .frame(width: 150, height: 270)
                                .clipped()
                                .clipShape(RoundedRectangle(cornerRadius: 16,
                                                            style: .continuous))
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
    }

    private var aboutSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("About this \(app.isSoftware ? "software" : "app")")
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
            Text(app.description)
                .font(.subheadline)
                .foregroundStyle(AppTheme.textSecondary)
                .lineLimit(showFullDescription ? nil : 5)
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

    private var similarSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Similar Apps")
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    ForEach(similarApps) { similar in
                        NavigationLink {
                            StudentAppDetailView(app: similar)
                        } label: {
                            StudentAppCard(app: similar, width: 160)
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
    }

    private var bottomBar: some View {
        VStack(spacing: 6) {
            if isPending {
                StudentPrimaryButton(
                    title: "Verification Pending ⏳ (Admin Will Approve)",
                    systemImage: "clock.badge.checkmark.fill",
                    isEnabled: false
                ) {}
            } else if isOwned {
                StudentPrimaryButton(title: "Download",
                                     systemImage: "arrow.down.circle.fill") {
                    startDownload()
                }
            } else {
                StudentPrimaryButton(
                    title: "Pay to Download: \(StudentFormat.price(app.price))",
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
            Text("iPhone par APK install nahi hota — download link browser me khulega, file Android phone / PC par use karo.")
                .font(.caption2)
                .foregroundStyle(AppTheme.textMuted)
                .multilineTextAlignment(.center)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 10)
        .background(.ultraThinMaterial)
    }

    private func startDownload() {
        guard let url = StudentFormat.url(app.downloadUrl) else {
            downloadNote = "Download link abhi available nahi hai. Admin se support chat me poochho."
            return
        }
        openURL(url)
    }
}

// MARK: - Screenshot fullscreen viewer

struct StudentScreenshotItem: Identifiable {
    let url: String
    var id: String { url }
}

struct StudentScreenshotViewer: View {
    let screenshots: [String]
    let startUrl: String
    @Environment(\.dismiss) private var dismiss
    @State private var selection: String = ""

    var body: some View {
        NavigationStack {
            TabView(selection: $selection) {
                ForEach(screenshots, id: \.self) { shot in
                    StudentRemoteImage(urlString: shot,
                                       systemFallback: "photo.fill",
                                       contentMode: .fit)
                        .tag(shot)
                        .padding()
                }
            }
            .tabViewStyle(.page)
            .background(Color.black)
            .navigationTitle("Screenshots")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Band karo") { dismiss() }
                }
            }
            .onAppear {
                selection = startUrl
            }
        }
    }
}

// MARK: - Shared Apps / Software list (Android ek hi screen, isSoftware filter)

struct StudentAppsListView: View {
    let isSoftware: Bool

    @EnvironmentObject private var repository: StoreRepository
    @State private var searchText = ""
    @State private var selectedCategory = "All"

    private var allApps: [StoreApp] {
        isSoftware ? repository.softwareApps : repository.regularApps
    }

    private var categoryChips: [(name: String, count: Int)] {
        var chips: [(name: String, count: Int)] = [("All", allApps.count)]
        let dbNames = repository.appCategories.map(\.name)
        let presentNames = Set(allApps.map(\.category)).filter { !$0.isEmpty }
        let ordered = dbNames.filter { presentNames.contains($0) }
            + presentNames.subtracting(dbNames).sorted()
        for name in ordered {
            let count = allApps.filter { $0.category == name }.count
            if count > 0 {
                chips.append((name, count))
            }
        }
        return chips
    }

    private var filteredApps: [StoreApp] {
        var result = allApps
        if selectedCategory != "All" {
            result = result.filter { $0.category == selectedCategory }
        }
        let query = searchText.trimmingCharacters(in: .whitespaces).lowercased()
        if !query.isEmpty {
            result = result.filter {
                $0.title.lowercased().contains(query)
                    || $0.category.lowercased().contains(query)
                    || $0.description.lowercased().contains(query)
            }
        }
        return result
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                StudentSearchField(
                    text: $searchText,
                    placeholder: isSoftware
                        ? "Search software, PC tools…"
                        : "Search apps, tools…"
                )
                .padding(.horizontal, 16)
                .padding(.top, 8)

                StudentCategoryChips(categories: categoryChips,
                                     selected: $selectedCategory)

                Text("Showing \(filteredApps.count) \(isSoftware ? "software" : "apps")")
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
                    .padding(.horizontal, 16)

                if repository.isRefreshing && allApps.isEmpty {
                    StudentLoadingRow()
                } else if filteredApps.isEmpty {
                    StudentEmptyState(
                        systemImage: isSoftware ? "laptopcomputer" : "square.grid.2x2.fill",
                        title: searchText.isEmpty
                            ? "Abhi kuch available nahi hai"
                            : "No results found for '\(searchText)'",
                        detail: "Neeche kheench kar refresh karo."
                    )
                } else {
                    LazyVGrid(
                        columns: [GridItem(.flexible(), spacing: 12),
                                  GridItem(.flexible(), spacing: 12)],
                        spacing: 12
                    ) {
                        ForEach(filteredApps) { app in
                            NavigationLink {
                                StudentAppDetailView(app: app)
                            } label: {
                                StudentAppCard(app: app)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    .padding(.horizontal, 16)
                }
            }
            .padding(.bottom, 24)
        }
        .background(AppTheme.background)
        .navigationTitle(isSoftware ? "Software" : "App")
        .refreshable {
            await repository.refresh()
        }
    }
}
