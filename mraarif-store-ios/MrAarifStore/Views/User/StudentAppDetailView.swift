import SwiftUI
import UIKit

// Android AppInsideDetailScreen order: top bar -> logo+title block ->
// stats row -> CTA capsule (+ coupon link) -> Screenshots -> About ->
// Similar Apps. Sticky bottom bar / price card nahi hai (audit §6).
// Download Android parity: APPS in-app download hote hain (progress +
// cancel, Android AppDownloadHelper jaisa), SOFTWARE external browser
// me khulta hai. APK iPhone par install nahi hota, isliye download ke
// baad share/save sheet aati hai taaki file Android phone par bheji/
// save ki ja sake.

struct StudentAppDetailView: View {
    let app: StoreApp

    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.openURL) private var openURL
    @Environment(\.dismiss) private var dismiss

    @State private var showFullDescription = false
    @State private var showPayment = false
    @State private var showAuth = false
    @State private var pendingBuy = false
    @State private var pendingDiscount = 0
    @State private var showCoupon = false
    @State private var selectedScreenshot: String?
    @State private var downloadNote: String?
    @State private var showPendingToast = false
    @State private var searchExpanded = false
    @State private var searchText = ""
    @State private var selectedHighlight: HighlightItem?
    @StateObject private var downloader = AppFileDownloader()
    @State private var showDownloadedShare = false

    private var isOwned: Bool {
        repository.studentOwnsApp(app, user: auth.currentUser)
    }

    private var isPending: Bool {
        guard let user = auth.currentUser else { return false }
        return repository.studentHasPendingPayment(itemId: app.id, user: user)
    }

    private var isFreeApp: Bool { app.isFree || app.price <= 0 }

    private var similarApps: [StoreApp] {
        repository.storeApps.filter {
            $0.id != app.id && $0.isSoftware == app.isSoftware
                && $0.category == app.category
        }
    }

    private var versionText: String {
        let version = app.version.trimmingCharacters(in: .whitespaces)
        if version.isEmpty { return "v1.0.0" }
        return version.lowercased().hasPrefix("v") ? version : "v\(version)"
    }

    var body: some View {
        VStack(spacing: 0) {
            topBar
            if searchExpanded {
                inDetailSearch
            } else {
                ScrollView {
                    VStack(alignment: .leading, spacing: 18) {
                        headerSection
                        statsSection
                        ctaSection
                        screenshotsSection
                        aboutSection
                        tagPill
                        if !similarApps.isEmpty {
                            similarSection
                        }
                    }
                    .padding(.horizontal, 16)
                    .padding(.bottom, 100)
                }
            }
        }
        .background(AppTheme.background)
        // Android jaisa: app/software ke andar shell header nahi
        // dikhta — push hote hi shell header hide + inset 0 kar
        // deta hai, isliye apna top bar seedha status bar ke neeche
        // se shuru hota hai (deep-link cover me bhi inset 0 hai).
        .studentShellHeaderInset()
        .navigationBarHidden(true)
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
                initialDiscount: pendingDiscount,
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
        .sheet(isPresented: $showCoupon) {
            StudentCouponSheet(
                itemTitle: app.title,
                placeholder: "e.g. APP20, APP50, FREE100",
                invalidText: "Invalid coupon code for this app",
                coupon20: app.coupon20,
                coupon50: app.coupon50,
                coupon100: app.coupon100
            ) { discount in
                pendingDiscount = discount
                startBuy()
            }
        }
        .fullScreenCover(item: Binding(
            get: { selectedScreenshot.map { StudentScreenshotItem(url: $0) } },
            set: { selectedScreenshot = $0?.url }
        )) { item in
            StudentScreenshotViewer(screenshots: app.screenshots,
                                    startUrl: item.url)
        }
        .sheet(item: $selectedHighlight) { item in
            StudentHighlightViewer(highlights: repository.highlights,
                                   startId: item.id)
        }
        .alert("Download", isPresented: Binding(
            get: { downloadNote != nil },
            set: { if !$0 { downloadNote = nil } }
        )) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(downloadNote ?? "")
        }
        .alert("Payment under review. Admin will approve shortly!",
               isPresented: $showPendingToast) {
            Button("OK", role: .cancel) {}
        }
        .sheet(isPresented: $showDownloadedShare) {
            if let fileURL = downloader.downloadedFileURL {
                ActivityShareSheet(items: [fileURL])
            }
        }
        .onChange(of: downloader.downloadedFileURL) { fileURL in
            // Download complete hote hi share/save sheet (Android me
            // install prompt aata hai; iPhone par APK install nahi
            // hota, isliye share/save hi sahi next step hai).
            if fileURL != nil && downloader.justFinished {
                showDownloadedShare = true
            }
        }
        .onChange(of: downloader.errorMessage) { message in
            if let message {
                downloadNote = message
            }
        }
        .onChange(of: auth.currentUser) { user in
            if user != nil && pendingBuy {
                pendingBuy = false
                showAuth = false
                showPayment = true
            }
        }
        .task {
            if !app.isSoftware {
                downloader.restoreExisting(fileName: downloadFileName)
            }
            await repository.fetchPayments()
        }
        .refreshable {
            await repository.refresh()
            await repository.fetchPayments()
        }
    }

    // MARK: - Top bar (audit §6.1)

    private var topBar: some View {
        HStack(spacing: 4) {
            Button {
                if searchExpanded {
                    searchExpanded = false
                    searchText = ""
                } else {
                    dismiss()
                }
            } label: {
                Image(systemName: "arrow.left")
                    .font(.system(size: 24, weight: .semibold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .frame(width: 42, height: 42)
            }
            .buttonStyle(.plain)

            if searchExpanded {
                HStack(spacing: 8) {
                    Image(systemName: "magnifyingglass")
                        .foregroundStyle(AppTheme.brandPrimary)
                    TextField("Search apps, courses, highlights...",
                              text: $searchText)
                        .font(.system(size: 13))
                        .autocorrectionDisabled()
                        .textInputAutocapitalization(.never)
                    if !searchText.isEmpty {
                        Button {
                            searchText = ""
                        } label: {
                            Image(systemName: "xmark.circle.fill")
                                .foregroundStyle(AppTheme.textMuted)
                        }
                        .buttonStyle(.plain)
                    }
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 10)
                .background(AppTheme.surface)
                .clipShape(RoundedRectangle(cornerRadius: 20,
                                            style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 20, style: .continuous)
                        .stroke(AppTheme.border, lineWidth: 1)
                )
            } else {
                Text(app.title)
                    .font(.system(size: 17, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(1)
                Spacer()
                ShareLink(
                    item: shareText,
                    subject: Text("\(app.title) Download & Update Link")
                ) {
                    Image(systemName: "square.and.arrow.up")
                        .font(.system(size: 22))
                        .foregroundStyle(AppTheme.textPrimary)
                        .frame(width: 42, height: 42)
                }
                Button {
                    searchExpanded = true
                } label: {
                    Image(systemName: "magnifyingglass")
                        .font(.system(size: 24))
                        .foregroundStyle(AppTheme.textPrimary)
                        .frame(width: 42, height: 42)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 8)
        .padding(.vertical, 4)
    }

    private var shareText: String {
        // Paid app ka download link share se leak na ho: link
        // sirf free/owned app par, warna sirf title.
        if isOwned {
            return "Check out \(app.title): \(app.downloadUrl)"
        }
        return "Check out \(app.title) on MrAarif Store"
    }

    // MARK: - Header (audit §6.2)

    private var headerSection: some View {
        HStack(alignment: .top, spacing: 16) {
            ZStack {
                Color(hex: 0xF3F4F6)
                if app.logo.isEmpty {
                    Text(String(app.title.prefix(1)).uppercased())
                        .font(.system(size: 32, weight: .black))
                        .foregroundStyle(StudentAndroidUI.greenDownload)
                } else {
                    StudentRemoteImage(urlString: app.logo,
                                       systemFallback: app.isSoftware
                                           ? "laptopcomputer"
                                           : "square.grid.2x2.fill")
                }
            }
            .frame(width: 76, height: 76)
            .clipped()
            .clipShape(RoundedRectangle(cornerRadius: 18, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 18, style: .continuous)
                    .stroke(Color(hex: 0xE5E7EB), lineWidth: 1)
            )

            VStack(alignment: .leading, spacing: 3) {
                Text(app.title)
                    .font(.system(size: 22, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                Text(app.category.isEmpty ? "MrAarif Official" : app.category)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(StudentAndroidUI.greenDownload)
                priceLine
                Text("Validity : Lifetime")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundStyle(StudentAndroidUI.green16)
            }
            Spacer()
        }
        .padding(.top, 8)
    }

    @ViewBuilder
    private var priceLine: some View {
        if isFreeApp {
            Text("Free • \(versionText)")
                .font(.system(size: 13, weight: .bold))
                .foregroundStyle(StudentAndroidUI.green22)
        } else {
            HStack(spacing: 6) {
                Text(StudentFormat.price(app.price))
                    .font(.system(size: 15, weight: .heavy))
                    .foregroundStyle(AppTheme.textPrimary)
                Text("• \(versionText)")
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundStyle(AppTheme.textSecondary)
                if app.effectiveOriginalPrice > app.price {
                    Text(StudentFormat.price(app.effectiveOriginalPrice))
                        .font(.system(size: 11))
                        .strikethrough()
                        .foregroundStyle(StudentAndroidUI.strikeGrey)
                }
                if app.effectiveDiscountPercent > 0 {
                    StudentAndroidDiscountPill(
                        percent: app.effectiveDiscountPercent)
                }
            }
        }
    }

    // MARK: - Stats row (audit §6.3, card nahi)

    private var statsSection: some View {
        HStack(spacing: 0) {
            statColumn {
                Text("\(app.rating) ★")
                    .font(.system(size: 14, weight: .bold))
                Text("\(StudentFormat.compactCount(app.opensCount)) reviews")
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            statDivider
            statColumn {
                Image(systemName: "arrow.down.circle")
                    .font(.system(size: 15, weight: .semibold))
                Text(app.size.isEmpty ? "31 MB" : app.size)
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            statDivider
            statColumn {
                Text("3+")
                    .font(.system(size: 10, weight: .bold))
                    .padding(.horizontal, 5)
                    .padding(.vertical, 2)
                    .overlay(
                        RoundedRectangle(cornerRadius: 3, style: .continuous)
                            .stroke(AppTheme.textSecondary, lineWidth: 1)
                    )
                Text("Rated for 3+")
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            statDivider
            statColumn {
                Text(app.downloadsCount)
                    .font(.system(size: 14, weight: .bold))
                Text("Downloads")
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
            }
        }
        .foregroundStyle(AppTheme.textPrimary)
    }

    private func statColumn<Content: View>(
        @ViewBuilder content: () -> Content
    ) -> some View {
        VStack(spacing: 3) {
            content()
        }
        .frame(maxWidth: .infinity)
    }

    private var statDivider: some View {
        Rectangle()
            .fill(AppTheme.border)
            .frame(width: 1, height: 28)
    }

    // MARK: - CTA (audit §6.4: content ke andar capsule + coupon link)

    private var ctaSection: some View {
        VStack(spacing: 8) {
            Button {
                if isPending && !isOwned {
                    showPendingToast = true
                } else if isOwned {
                    startDownload()
                } else {
                    pendingDiscount = 0
                    startBuy()
                }
            } label: {
                HStack(spacing: 8) {
                    Image(systemName: ctaIcon)
                        .font(.system(size: 18, weight: .bold))
                    Text(ctaTitle)
                        .font(.system(size: 14, weight: .bold))
                        .lineLimit(1)
                }
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 48)
                .background(ctaColor)
                .clipShape(RoundedRectangle(cornerRadius: 24,
                                            style: .continuous))
            }
            .buttonStyle(.plain)

            if !isFreeApp && !isOwned {
                Button {
                    showCoupon = true
                } label: {
                    Text("🎟️ Use coupon code")
                        .font(.system(size: 12, weight: .semibold))
                        .foregroundStyle(StudentAndroidUI.greenDownload)
                }
                .buttonStyle(.plain)
            }

            if downloader.isDownloading {
                downloadProgressSection
            }

            if isOwned && !app.isSoftware {
                // Android par download ke baad install hota hai;
                // iPhone par APK install nahi hota — user ko saaf batao.
                Text(downloader.downloadedFileURL != nil
                     ? "Downloaded ✓ APK files can't be installed on iPhone — share/save the file and install it on an Android phone."
                     : "Note: APK files can't be installed on iPhone. The file downloads in-app; share/save it and install on an Android phone.")
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
                    .multilineTextAlignment(.center)
            }
        }
    }

    // Android AppDownloadHelper jaisa progress: percent + size + cancel.
    private var downloadProgressSection: some View {
        VStack(spacing: 6) {
            ProgressView(value: downloader.progress)
                .tint(StudentAndroidUI.greenDownload)
            HStack(spacing: 8) {
                Text(downloader.progressText)
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundStyle(AppTheme.textSecondary)
                Spacer()
                Button("Cancel") {
                    downloader.cancel()
                }
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(Color(hex: 0xE53935))
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 4)
    }

    private var ctaTitle: String {
        if isPending && !isOwned {
            return "Verification Pending ⏳ (Admin Will Approve)"
        }
        if isOwned && downloader.isDownloading {
            return "Downloading… \(Int(downloader.progress * 100))%"
        }
        if isOwned && !app.isSoftware && downloader.downloadedFileURL != nil {
            return "Downloaded ✓ Share / Save File"
        }
        return isOwned ? "Download" : "Pay to Download"
    }

    private var ctaIcon: String {
        if isPending && !isOwned { return "clock.fill" }
        if isOwned && downloader.isDownloading { return "arrow.down.circle" }
        if isOwned && !app.isSoftware && downloader.downloadedFileURL != nil {
            return "square.and.arrow.up"
        }
        return isOwned ? "arrow.down.circle.fill" : "creditcard.fill"
    }

    private var ctaColor: Color {
        if isPending && !isOwned { return StudentAndroidUI.amberDark }
        return isOwned
            ? StudentAndroidUI.greenDownload : StudentAndroidUI.violet
    }

    private func startBuy() {
        if auth.currentUser == nil {
            pendingBuy = true
            showAuth = true
        } else {
            showPayment = true
        }
    }

    /// Download file ka naam: URL ka last component, warna app title.
    private var downloadFileName: String {
        if let url = StudentFormat.url(app.downloadUrl) {
            let name = url.lastPathComponent
                .removingPercentEncoding ?? url.lastPathComponent
            if name.contains("."), !name.hasSuffix("/") {
                return name
            }
        }
        let safeTitle = app.title
            .components(separatedBy: CharacterSet.alphanumerics.inverted)
            .filter { !$0.isEmpty }
            .joined(separator: "-")
        return "\(safeTitle.isEmpty ? "app" : safeTitle).apk"
    }

    private func startDownload() {
        guard let url = StudentFormat.url(app.downloadUrl) else {
            downloadNote = "Download link is not available yet. Please ask admin in support chat."
            return
        }
        if app.isSoftware {
            // Software Android me bhi external browser se download
            // hota hai — waisa hi rakho.
            openURL(url)
            return
        }
        // Apps: Android parity — in-app download with progress.
        if downloader.isDownloading {
            return
        }
        if downloader.downloadedFileURL != nil {
            showDownloadedShare = true
            return
        }
        downloader.start(url: url, fileName: downloadFileName,
                         title: app.title)
    }

    // MARK: - Screenshots (audit §6.6: section hamesha, 130x220 r14)

    private var screenshotsSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("Screenshots (\(app.screenshots.count))")
                .font(.system(size: 15, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 10) {
                    ForEach(app.screenshots, id: \.self) { shot in
                        Button {
                            selectedScreenshot = shot
                        } label: {
                            StudentRemoteImage(urlString: shot,
                                               systemFallback: "photo.fill")
                                .frame(width: 130, height: 220)
                                .clipped()
                                .clipShape(RoundedRectangle(
                                    cornerRadius: 14, style: .continuous))
                                .shadow(color: .black.opacity(0.08),
                                        radius: 6, x: 0, y: 2)
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
    }

    // MARK: - About (audit §6.8-§6.9, card nahi)

    private var aboutText: String {
        app.description.isEmpty
            ? "Simple. Reliable. Private.\nEnjoy high quality features and unlimited premium tools."
            : app.description
    }

    private var aboutSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Text("About this app")
                    .font(.system(size: 17, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                Spacer()
                Button {
                    showFullDescription.toggle()
                } label: {
                    Image(systemName: showFullDescription
                          ? "chevron.up" : "arrow.right")
                        .font(.system(size: 16, weight: .semibold))
                        .foregroundStyle(AppTheme.textPrimary)
                        .frame(width: 36, height: 36)
                }
                .buttonStyle(.plain)
            }
            Text(aboutText)
                .font(.system(size: 13))
                .foregroundStyle(AppTheme.textSecondary)
                .lineLimit(showFullDescription ? nil : 3)
            Button(showFullDescription ? "Show less" : "...more") {
                showFullDescription.toggle()
            }
            .font(.system(size: 12, weight: .bold))
            .foregroundStyle(AppTheme.textPrimary)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
    }

    private var tagPill: some View {
        Text("#1 top free in \(app.category.isEmpty ? "Tools" : app.category)")
            .font(.system(size: 11, weight: .semibold))
            .foregroundStyle(AppTheme.textSecondary)
            .padding(.horizontal, 12)
            .padding(.vertical, 6)
            .overlay(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .stroke(AppTheme.border, lineWidth: 1)
            )
    }

    // MARK: - Similar Apps (audit §6.10)

    private var similarSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Similar Apps")
                .font(.system(size: 17, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            ScrollView(.horizontal, showsIndicators: false) {
                HStack(spacing: 12) {
                    ForEach(similarApps) { similar in
                        NavigationLink {
                            StudentAppDetailView(app: similar)
                        } label: {
                            similarCard(similar)
                        }
                        .buttonStyle(.plain)
                    }
                }
            }
        }
    }

    private func similarCard(_ similar: StoreApp) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            ZStack {
                Color(hex: 0xF3F4F6)
                if similar.logo.isEmpty {
                    Text(String(similar.title.prefix(1)).uppercased())
                        .font(.system(size: 32, weight: .black))
                        .foregroundStyle(StudentAndroidUI.greenDownload)
                } else {
                    StudentRemoteImage(urlString: similar.logo,
                                       systemFallback: "square.grid.2x2.fill")
                }
            }
            .frame(maxWidth: .infinity)
            .aspectRatio(1, contentMode: .fit)
            .clipped()
            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
            Text(similar.title)
                .font(.system(size: 11, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
                .lineLimit(1)
                .multilineTextAlignment(.leading)
            if similar.isFree || similar.price <= 0 {
                Text("Free")
                    .font(.system(size: 10, weight: .bold))
                    .foregroundStyle(StudentAndroidUI.green22)
            } else {
                Text(StudentFormat.price(similar.price))
                    .font(.system(size: 10, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
            }
            Spacer(minLength: 0)
        }
        .padding(8)
        .frame(width: 120)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
        .shadow(color: .black.opacity(0.06), radius: 6, x: 0, y: 2)
        .contentShape(Rectangle())
    }

    // MARK: - In-detail search (audit §6.14)

    private var searchQuery: String {
        searchText.trimmingCharacters(in: .whitespaces).lowercased()
    }

    private var searchApps: [StoreApp] {
        repository.storeApps.filter {
            $0.title.lowercased().contains(searchQuery)
                || $0.category.lowercased().contains(searchQuery)
        }
    }

    private var searchCourses: [Course] {
        repository.courses.filter {
            $0.title.lowercased().contains(searchQuery)
                || $0.categoryName.lowercased().contains(searchQuery)
        }
    }

    private var searchHighlights: [HighlightItem] {
        repository.highlights.filter {
            $0.title.lowercased().contains(searchQuery)
        }
    }

    @ViewBuilder
    private var inDetailSearch: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                if searchQuery.isEmpty {
                    Text("Type to search apps, courses, stories & highlights")
                        .font(.system(size: 14))
                        .foregroundStyle(AppTheme.textSecondary)
                        .frame(maxWidth: .infinity)
                        .multilineTextAlignment(.center)
                        .padding(.vertical, 32)
                } else if searchApps.isEmpty && searchCourses.isEmpty
                            && searchHighlights.isEmpty {
                    Text("No results found for '\(searchText)'")
                        .font(.system(size: 14))
                        .foregroundStyle(AppTheme.textSecondary)
                        .frame(maxWidth: .infinity)
                        .multilineTextAlignment(.center)
                        .padding(.vertical, 32)
                } else {
                    if !searchApps.isEmpty {
                        searchTitle("📱 Apps & Software (\(searchApps.count))")
                        ForEach(searchApps) { result in
                            NavigationLink {
                                StudentAppDetailView(app: result)
                            } label: {
                                searchAppRow(result)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    if !searchCourses.isEmpty {
                        searchTitle("🎓 Courses (\(searchCourses.count))")
                        ForEach(searchCourses) { course in
                            NavigationLink {
                                StudentCourseDetailView(course: course)
                            } label: {
                                searchCourseRow(course)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                    if !searchHighlights.isEmpty {
                        searchTitle("✨ Highlights (\(searchHighlights.count))")
                        ForEach(searchHighlights) { item in
                            Button {
                                selectedHighlight = item
                            } label: {
                                searchHighlightRow(item)
                            }
                            .buttonStyle(.plain)
                        }
                    }
                }
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 12)
            .padding(.bottom, 100)
        }
    }

    private func searchTitle(_ title: String) -> some View {
        Text(title)
            .font(.system(size: 14, weight: .bold))
            .foregroundStyle(AppTheme.textPrimary)
    }

    private func searchRowShell<Content: View>(
        @ViewBuilder content: () -> Content
    ) -> some View {
        HStack(spacing: 12) {
            content()
        }
        .padding(12)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 12, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }

    private func searchAppRow(_ result: StoreApp) -> some View {
        searchRowShell {
            StudentRemoteImage(urlString: result.logo,
                               systemFallback: "square.grid.2x2.fill")
                .frame(width: 44, height: 44)
                .clipped()
                .clipShape(RoundedRectangle(cornerRadius: 10,
                                            style: .continuous))
            VStack(alignment: .leading, spacing: 2) {
                Text(result.title)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(1)
                Text(result.isSoftware
                     ? "💻 Software • \(result.category)"
                     : "📱 App • \(result.category)")
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            Spacer()
            Text(result.isFree || result.price <= 0
                 ? "Free" : StudentFormat.price(result.price))
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(result.isFree || result.price <= 0
                                 ? StudentAndroidUI.green22
                                 : AppTheme.textPrimary)
        }
    }

    private func searchCourseRow(_ course: Course) -> some View {
        searchRowShell {
            Image(systemName: "play.circle.fill")
                .font(.system(size: 36))
                .foregroundStyle(AppTheme.brandPrimary)
            VStack(alignment: .leading, spacing: 2) {
                Text(course.title)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(1)
                Text("Course • \(course.categoryName)")
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            Spacer()
        }
    }

    private func searchHighlightRow(_ item: HighlightItem) -> some View {
        searchRowShell {
            ZStack {
                RoundedRectangle(cornerRadius: 10, style: .continuous)
                    .fill(StudentAndroidUI.lavenderBg)
                    .frame(width: 44, height: 44)
                Image(systemName: "star.fill")
                    .foregroundStyle(AppTheme.brandPrimary)
            }
            VStack(alignment: .leading, spacing: 2) {
                Text(item.title.isEmpty ? "Creator Highlight" : item.title)
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(1)
                Text("Story / Highlight • \(item.viewsCount) views • \(item.likesCount) likes")
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            Spacer()
        }
    }
}

// MARK: - Screenshot fullscreen viewer (audit §6.7)

struct StudentScreenshotItem: Identifiable {
    let url: String
    var id: String { url }
}

struct StudentScreenshotViewer: View {
    let screenshots: [String]
    let startUrl: String
    @Environment(\.dismiss) private var dismiss
    @State private var index = 0

    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()
            VStack(spacing: 12) {
                HStack {
                    Text("\(index + 1) / \(screenshots.count)")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundStyle(.white)
                    Spacer()
                    Button {
                        dismiss()
                    } label: {
                        Image(systemName: "xmark")
                            .font(.system(size: 20, weight: .bold))
                            .foregroundStyle(.white)
                            .frame(width: 36, height: 36)
                    }
                    .buttonStyle(.plain)
                }
                .padding(.horizontal, 16)

                ZStack {
                    if screenshots.indices.contains(index) {
                        StudentRemoteImage(urlString: screenshots[index],
                                           systemFallback: "photo.fill",
                                           contentMode: .fit)
                            .clipShape(RoundedRectangle(cornerRadius: 16,
                                                        style: .continuous))
                            .padding(.horizontal, 48)
                    }
                    HStack {
                        Button {
                            if index > 0 { index -= 1 }
                        } label: {
                            Image(systemName: "chevron.left")
                                .font(.system(size: 32, weight: .bold))
                                .foregroundStyle(.white)
                        }
                        .buttonStyle(.plain)
                        .disabled(index == 0)
                        .opacity(index == 0 ? 0.3 : 1)
                        Spacer()
                        Button {
                            if index < screenshots.count - 1 { index += 1 }
                        } label: {
                            Image(systemName: "chevron.right")
                                .font(.system(size: 32, weight: .bold))
                                .foregroundStyle(.white)
                        }
                        .buttonStyle(.plain)
                        .disabled(index >= screenshots.count - 1)
                        .opacity(index >= screenshots.count - 1 ? 0.3 : 1)
                    }
                    .padding(.horizontal, 8)
                }
                Spacer()
            }
            .padding(.vertical, 12)
        }
        .onAppear {
            index = screenshots.firstIndex(of: startUrl) ?? 0
        }
    }
}

// MARK: - Shared Apps / Software list (audit §5, ek hi screen)

struct StudentAppsListView: View {
    let isSoftware: Bool

    @EnvironmentObject private var repository: StoreRepository
    /// Shell header search (ContentView) — in-screen duplicate
    /// search field/navigationTitle hata diya (integration fix).
    @Environment(\.studentShellSearch) private var shellSearch: String
    @State private var selectedCategory = "Recent"
    @State private var sortMode = "Latest"

    private var allApps: [StoreApp] {
        isSoftware ? repository.softwareApps : repository.regularApps
    }

    /// Android AppsCategoryBar exact order: Recent (count),
    /// Free (count), phir dynamic categories bina count ke —
    /// pehle admin categories (Apps mode me sirf APP type,
    /// Software mode me sirf SOFTWARE type), phir apps/software
    /// ke apne category naam, distinct order me. Admin category
    /// me ek bhi item na ho tab bhi chip dikhta hai — pehle iOS
    /// sirf maujooda/count > 0 wali categories dikhata tha,
    /// isliye section gayab lagta tha. Recent/Free hamesha rehte
    /// hain, chahe count 0 ho.
    private var categoryChips: [(name: String, count: Int?)] {
        var chips: [(name: String, count: Int?)] = [
            ("Recent", allApps.count),
            ("Free", allApps.filter { $0.isFree || $0.price <= 0 }.count)
        ]
        let wantedType = isSoftware ? "SOFTWARE" : "APP"
        let adminNames = repository.categories
            .filter { $0.type.uppercased() == wantedType }
            .map(\.name)
        var seen = Set<String>()
        let ordered = (["ALL", "Free"] + adminNames + allApps.map(\.category))
            .filter { name in
                !name.trimmingCharacters(in: .whitespaces).isEmpty
                    && seen.insert(name).inserted
            }
            .filter { $0 != "Free" && $0 != "ALL" && $0 != "Recent" }
        for name in ordered {
            chips.append((name, nil))
        }
        return chips
    }

    private var filteredApps: [StoreApp] {
        var result = allApps
        if selectedCategory == "Free" {
            result = result.filter { $0.isFree || $0.price <= 0 }
        } else if selectedCategory != "Recent" {
            // Android: category equals ignoreCase.
            result = result.filter {
                $0.category.lowercased() == selectedCategory.lowercased()
            }
        }
        let query = shellSearch.trimmingCharacters(in: .whitespaces).lowercased()
        if !query.isEmpty {
            result = result.filter {
                $0.title.lowercased().contains(query)
                    || $0.category.lowercased().contains(query)
                    || $0.description.lowercased().contains(query)
            }
        }
        switch sortMode {
        case "Top":
            result.sort { (Double($0.rating) ?? 0) > (Double($1.rating) ?? 0) }
        case "A-Z":
            result.sort {
                $0.title.localizedCaseInsensitiveCompare($1.title)
                    == .orderedAscending
            }
        default:
            result.sort { $0.timestamp > $1.timestamp }
        }
        return result
    }

    var body: some View {
        VStack(spacing: 0) {
            // Sticky category bar (Android AppsCategoryBar) — hamesha
            // dikhta hai, items khaali ho tab bhi Recent/Free rehte
            // hain. Title + search shell header deta hai; filtering
            // shellSearch se hoti hai. Android Apps me selected chip
            // dobara tap karne par Recent par wapas nahi jata
            // (Courses se alag), isliye reselectToRecent false hai.
            StudentAndroidChips(categories: categoryChips,
                                selected: $selectedCategory,
                                reselectToRecent: false)
                .padding(.vertical, 8)
                .background(
                    // Android: header ke 40% rang se transparent
                    // tak fade, solid block nahi.
                    LinearGradient(
                        colors: [AppTheme.headerBottom, .clear],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )

            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    sortingRow
                    if filteredApps.isEmpty {
                        Text(shellSearch.trimmingCharacters(in: .whitespaces).isEmpty
                             ? "No apps published yet."
                             : "No apps found matching '\(shellSearch)'")
                            .font(.system(size: 14))
                            .foregroundStyle(StudentAndroidUI.slateText)
                            .frame(maxWidth: .infinity)
                            .multilineTextAlignment(.center)
                            .padding(40)
                    } else {
                        LazyVGrid(
                            columns: [GridItem(.flexible(), spacing: 14),
                                      GridItem(.flexible(), spacing: 14)],
                            spacing: 14
                        ) {
                            ForEach(filteredApps) { app in
                                NavigationLink {
                                    StudentAppDetailView(app: app)
                                } label: {
                                    StudentAndroidAppCard(app: app)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                    }
                }
                .padding(.horizontal, 16)
                .padding(.top, 8)
                .padding(.bottom, 100)
            }
        }
        .background(AppTheme.background)
        // navigationTitle nahi — tab root par shell header title
        // deta hai. Pushed (Home/Profile "All") par shell header
        // hide ho jata hai aur inset 0 milta hai; wahan
        // NavigationStack ka apna back button upar dikhta hai.
        // Root par category bar header ke neeche se shuru ho,
        // isliye inset yahin andar lagta hai (bahar wala inset
        // stack ke andar pahunchta nahi tha, chips header ke
        // peeche chhup jate the).
        .studentShellHeaderInset()
        .navigationBarTitleDisplayMode(.inline)
        .refreshable {
            await repository.refresh()
        }
    }

    // Audit §5.3: "Showing {n} apps" (software par bhi apps) + sort pills.
    private var sortingRow: some View {
        HStack(spacing: 6) {
            Text("Showing \(filteredApps.count) apps")
                .font(.system(size: 12, weight: .semibold))
                .foregroundStyle(AppTheme.textSecondary)
            Spacer()
            ForEach(["Latest", "Top", "A-Z"], id: \.self) { mode in
                let isActive = sortMode == mode
                Button {
                    sortMode = mode
                } label: {
                    Text(mode)
                        .font(.system(size: 11,
                                      weight: isActive ? .bold : .medium))
                        .foregroundStyle(isActive
                                         ? AppTheme.brandPrimary
                                         : Color(hex: 0x475569))
                        .padding(.horizontal, 10)
                        .padding(.vertical, 5)
                        .background(isActive
                                    ? StudentAndroidUI.lavenderBg
                                    : Color.white)
                        .clipShape(RoundedRectangle(cornerRadius: 8,
                                                    style: .continuous))
                        .overlay(
                            RoundedRectangle(cornerRadius: 8,
                                             style: .continuous)
                                .stroke(isActive
                                        ? AppTheme.brandPrimary
                                        : StudentAndroidUI.slateBorder,
                                        lineWidth: 1)
                        )
                }
                .buttonStyle(.plain)
            }
        }
    }
}

// MARK: - In-app app download (Android AppDownloadHelper parity)
//
// Android me apps app ke andar download hote hain (progress
// notification + cancel + phir install). iOS par APK install nahi
// hota, isliye: URLSession download + in-app progress/cancel, file
// Documents/Downloads me save, complete hone par share/save sheet.
// Software isse nahi jata — woh external browser me khulta hai.

final class AppFileDownloader: NSObject, ObservableObject,
    URLSessionDownloadDelegate {
    @Published private(set) var isDownloading = false
    @Published private(set) var progress: Double = 0
    @Published private(set) var downloadedFileURL: URL?
    @Published private(set) var errorMessage: String?
    /// true sirf jab download abhi-abhi complete hua ho (purani saved
    /// file restore hone par share sheet khud nahi khulni chahiye).
    @Published private(set) var justFinished = false

    private var session: URLSession?
    private var task: URLSessionDownloadTask?
    private var fileName = "app.apk"
    private var title = ""

    private var downloadedBytes: Int64 = 0
    private var totalBytes: Int64 = 0

    var progressText: String {
        let percent = Int(progress * 100)
        if totalBytes > 0 {
            return "Downloading… \(percent)% (\(Self.formatBytes(downloadedBytes)) / \(Self.formatBytes(totalBytes)))"
        }
        return "Downloading… \(percent)% (\(Self.formatBytes(downloadedBytes)))"
    }

    private static func formatBytes(_ bytes: Int64) -> String {
        ByteCountFormatter.string(fromByteCount: bytes, countStyle: .file)
    }

    private static var downloadsDirectory: URL {
        let documents = FileManager.default.urls(
            for: .documentDirectory, in: .userDomainMask
        )[0]
        return documents.appendingPathComponent("Downloads", isDirectory: true)
    }

    /// Pehle se download ki hui file ho to CTA "Share / Save" dikhaye.
    func restoreExisting(fileName: String) {
        let url = Self.downloadsDirectory.appendingPathComponent(fileName)
        if FileManager.default.fileExists(atPath: url.path) {
            justFinished = false
            downloadedFileURL = url
        }
    }

    func start(url: URL, fileName: String, title: String) {
        guard !isDownloading else { return }
        self.fileName = fileName
        self.title = title
        errorMessage = nil
        justFinished = false
        progress = 0
        downloadedBytes = 0
        totalBytes = 0
        isDownloading = true

        let configuration = URLSessionConfiguration.default
        configuration.allowsCellularAccess = true
        let session = URLSession(configuration: configuration,
                                 delegate: self, delegateQueue: .main)
        self.session = session
        let task = session.downloadTask(with: url)
        self.task = task
        task.resume()
    }

    func cancel() {
        task?.cancel()
        // didCompleteWithError (cancelled) state saaf kar dega.
    }

    private func finishSession() {
        session?.finishTasksAndInvalidate()
        session = nil
        task = nil
        isDownloading = false
    }

    // MARK: URLSessionDownloadDelegate (main queue par aata hai)

    func urlSession(_ session: URLSession,
                    downloadTask: URLSessionDownloadTask,
                    didWriteData bytesWritten: Int64,
                    totalBytesWritten: Int64,
                    totalBytesExpectedToWrite: Int64) {
        downloadedBytes = totalBytesWritten
        totalBytes = totalBytesExpectedToWrite
        if totalBytesExpectedToWrite > 0 {
            progress = Double(totalBytesWritten)
                / Double(totalBytesExpectedToWrite)
        }
    }

    func urlSession(_ session: URLSession,
                    downloadTask: URLSessionDownloadTask,
                    didFinishDownloadingTo location: URL) {
        if let http = downloadTask.response as? HTTPURLResponse,
           !(200...299).contains(http.statusCode) {
            errorMessage = "Download failed (server error \(http.statusCode)). Please try again or ask admin in support chat."
            finishSession()
            return
        }
        do {
            let directory = Self.downloadsDirectory
            try FileManager.default.createDirectory(
                at: directory, withIntermediateDirectories: true
            )
            let destination = directory.appendingPathComponent(fileName)
            if FileManager.default.fileExists(atPath: destination.path) {
                try FileManager.default.removeItem(at: destination)
            }
            // Temp file delegate return hote hi delete ho jati hai,
            // isliye yahi move karna zaroori hai.
            try FileManager.default.moveItem(at: location, to: destination)
            progress = 1
            justFinished = true
            downloadedFileURL = destination
            LocalNotificationCenter.post(
                identifier: "download-\(fileName)",
                title: "Download Complete ✓",
                body: "\(title) downloaded. APK files can't be installed on iPhone — share/save it for an Android phone."
            )
        } catch {
            errorMessage = "Download failed: \(error.localizedDescription)"
        }
        finishSession()
    }

    func urlSession(_ session: URLSession,
                    task: URLSessionTask,
                    didCompleteWithError error: Error?) {
        guard let error else { return }
        // Success par didFinishDownloadingTo pehle hi handle kar chuka
        // hota hai; yahan sirf error/cancel aata hai.
        if (error as NSError).code != NSURLErrorCancelled {
            errorMessage = "Download failed: \(error.localizedDescription)"
        }
        progress = 0
        finishSession()
    }
}

/// Share/save sheet (Save to Files, AirDrop, WhatsApp waghera).
struct ActivityShareSheet: UIViewControllerRepresentable {
    let items: [Any]

    func makeUIViewController(context: Context) -> UIActivityViewController {
        UIActivityViewController(activityItems: items,
                                 applicationActivities: nil)
    }

    func updateUIViewController(_ controller: UIActivityViewController,
                                context: Context) {}
}
