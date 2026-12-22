import SwiftUI
import WebKit

// Android HomepageCustomizerSection, AppControlsSection, LiveStreamSection,
// ManageAdminsSection, PaymentSettingsSection.
// Sab settings app_settings.data (JSONB) / admin_settings / live_session me jaati hain.

// MARK: - Shared card header (title + subtitle + right control)

struct AdminCardHeader: View {
    let title: String
    var subtitle: String? = nil
    var systemImage: String? = nil
    var iconColor: Color = AppTheme.brandPrimary

    var body: some View {
        HStack(spacing: 8) {
            if let systemImage {
                Image(systemName: systemImage)
                    .font(.system(size: 18, weight: .bold))
                    .foregroundColor(iconColor)
            }
            VStack(alignment: .leading, spacing: 1) {
                Text(title)
                    .font(.system(size: 17, weight: .bold))
                    .foregroundColor(AppTheme.textPrimary)
                if let subtitle {
                    Text(subtitle)
                        .font(.system(size: 12))
                        .foregroundColor(AppTheme.textSecondary)
                }
            }
            Spacer()
        }
    }
}

// MARK: - Support links editor (Android ke do variant: Homepage bada, App Controls compact)

enum AdminSupportEditorStyle {
    case homepage
    case compact
}

struct AdminSupportLinksEditor: View {
    @Binding var links: [SupportLink]
    var style: AdminSupportEditorStyle = .homepage

    @State private var newTitle = ""
    @State private var newUrl = ""
    @State private var errorText: String? = nil

    private var presets: [(String, String)] {
        switch style {
        case .homepage:
            return [
                ("WhatsApp", "https://wa.me/"),
                ("Telegram", "https://t.me/"),
                ("Instagram", "https://instagram.com/"),
                ("YouTube", "https://youtube.com/@")
            ]
        case .compact:
            return [
                ("WhatsApp", "https://wa.me/"),
                ("Telegram", "https://t.me/"),
                ("Instagram", "https://instagram.com/"),
                ("Email", "mailto:")
            ]
        }
    }

    var body: some View {
        switch style {
        case .homepage: homepageBody
        case .compact: compactBody
        }
    }

    private var linkRows: some View {
        ForEach(links) { link in
            HStack(spacing: 10) {
                ZStack {
                    Circle()
                        .fill(AdminPalette.violetBg)
                        .frame(width: 32, height: 32)
                    Image(systemName: "link")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(AppTheme.brandPrimary)
                }
                VStack(alignment: .leading, spacing: 1) {
                    Text(link.title)
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(AppTheme.textPrimary)
                    Text(link.url)
                        .font(.system(size: 11))
                        .foregroundColor(style == .compact ? AppTheme.brandPrimary : AppTheme.textSecondary)
                        .lineLimit(1)
                }
                Spacer()
                AdminIconButton(systemImage: "trash", color: AdminPalette.redIcon) {
                    links.removeAll { $0.id == link.id }
                }
            }
            .padding(style == .compact ? 10 : 0)
            .background(style == .compact ? AppTheme.cardBackground : Color.clear)
            .clipShape(RoundedRectangle(cornerRadius: 10))
            .overlay(
                RoundedRectangle(cornerRadius: 10)
                    .stroke(style == .compact ? AdminPalette.slateBorder : Color.clear, lineWidth: 1)
            )
        }
    }

    private var presetChips: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(presets.indices, id: \.self) { presetIndex in
                    let preset = presets[presetIndex]
                    Button {
                        newTitle = "\(preset.0) Support"
                        newUrl = preset.1
                        errorText = nil
                    } label: {
                        Text("+ \(preset.0)")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(AppTheme.brandPrimary)
                            .padding(.horizontal, 12)
                            .padding(.vertical, 7)
                            .background(AdminPalette.violetBg)
                            .clipShape(Capsule())
                    }
                    .buttonStyle(.plain)
                }
            }
        }
    }

    private var addButton: some View {
        AdminSaveButton(title: "Add Channel to Profile (Me)", systemImage: "plus") {
            let title = newTitle.trimmingCharacters(in: .whitespaces)
            let url = newUrl.trimmingCharacters(in: .whitespaces)
            guard !title.isEmpty, !url.isEmpty else {
                errorText = style == .homepage
                    ? "Title and URL cannot be empty"
                    : "Please enter both Title and URL"
                return
            }
            errorText = nil
            links.append(SupportLink(
                id: StoreRepository.adminNewId("sl_"),
                title: title,
                url: url
            ))
            newTitle = ""
            newUrl = ""
        }
    }

    private var homepageBody: some View {
        VStack(alignment: .leading, spacing: 12) {
            if links.isEmpty {
                Text("No support links added yet. Add channels below to appear in the student Profile (Me) tab.")
                    .font(.system(size: 13))
                    .foregroundColor(AppTheme.textSecondary)
            }
            linkRows

            Text("Add New Support Channel")
                .font(.system(size: 15, weight: .bold))
                .foregroundColor(AppTheme.textPrimary)
            presetChips
            AdminTextField(
                label: "Channel Title (e.g. WhatsApp Support / Telegram)",
                text: $newTitle
            )
            AdminTextField(
                label: "URL / Link (e.g. https://wa.me/... or https://t.me/...)",
                text: $newUrl,
                keyboard: .URL,
                autocapitalization: .never
            )
            if let errorText {
                Text(errorText)
                    .font(.system(size: 12, weight: .bold))
                    .foregroundColor(AdminPalette.redIcon)
            }
            addButton
        }
    }

    private var compactBody: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack(spacing: 10) {
                ZStack {
                    Circle()
                        .fill(AdminPalette.violetBg)
                        .frame(width: 36, height: 36)
                    Image(systemName: "link")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundColor(AppTheme.brandPrimary)
                }
                VStack(alignment: .leading, spacing: 1) {
                    Text("Profile Support Channels")
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(AppTheme.textPrimary)
                    Text("Visible in Student Profile (Me) -> Support & Help")
                        .font(.system(size: 11))
                        .foregroundColor(AppTheme.textSecondary)
                }
                Spacer()
                AdminBadge(
                    text: "\(links.count) Links",
                    bg: AdminPalette.violetBg,
                    fg: AppTheme.brandPrimary,
                    radius: 8
                )
            }

            linkRows
            presetChips

            HStack(alignment: .top, spacing: 10) {
                AdminTextField(label: "", text: $newTitle, placeholder: "Title (e.g. WhatsApp)")
                AdminTextField(
                    label: "",
                    text: $newUrl,
                    placeholder: "URL / Link",
                    keyboard: .URL,
                    autocapitalization: .never
                )
            }
            if let errorText {
                Text(errorText)
                    .font(.system(size: 12, weight: .bold))
                    .foregroundColor(AdminPalette.redIcon)
            }
            addButton
        }
        .padding(14)
        .background(Color(light: 0xF8FAFC, dark: 0x1E2038))
        .clipShape(RoundedRectangle(cornerRadius: 14))
        .overlay(
            RoundedRectangle(cornerRadius: 14)
                .stroke(AdminPalette.slateBorder, lineWidth: 1)
        )
    }
}

// MARK: - Homepage Customizer

struct AdminHomepageCustomizerView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var settings = AppSettings()
    @State private var loaded = false
    @State private var isSaving = false
    @State private var errorMessage: String? = nil
    @State private var featuredLimitMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                // Dark header card
                HStack(spacing: 12) {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Homepage Live Customizer")
                            .font(.system(size: 17, weight: .bold))
                            .foregroundColor(.white)
                        Text("Customize student homepage banners, courses, quiz & video")
                            .font(.system(size: 12))
                            .foregroundColor(AdminPalette.darkHeaderSubtitle)
                    }
                    Spacer()
                    Button { save() } label: {
                        if isSaving {
                            ProgressView().tint(.white)
                                .frame(width: 64, height: 36)
                        } else {
                            Text("Save All")
                                .font(.system(size: 13, weight: .bold))
                                .foregroundColor(.white)
                                .padding(.horizontal, 16)
                                .frame(height: 36)
                        }
                    }
                    .background(AdminPalette.saveAllIndigo)
                    .clipShape(RoundedRectangle(cornerRadius: 10))
                    .buttonStyle(.plain)
                    .disabled(isSaving)
                }
                .padding(16)
                .frame(maxWidth: .infinity, alignment: .leading)
                .background(AdminPalette.darkHeader)
                .clipShape(RoundedRectangle(cornerRadius: 16))

                // Headline & Subtitle
                AdminCard {
                    HStack(alignment: .top) {
                        AdminCardHeader(
                            title: "Homepage Headline & Subtitle",
                            subtitle: "Controls the main welcome banner text on student homepage"
                        )
                        AdminEnabledControl(isOn: $settings.showHomepageHeadline)
                    }
                    AdminTextField(label: "Homepage Headline", text: $settings.homepageHeadline, placeholder: "e.g. Become a Creator")
                    AdminTextField(label: "Homepage Subtitle", text: $settings.homepageSubtitle, placeholder: "e.g. YouTube & Facebook Mastery")
                    AdminSaveButton(title: "Save Headline & Subtitle", isSaving: isSaving) { save() }
                }

                // Featured Courses
                AdminCard {
                    HStack(alignment: .top) {
                        AdminCardHeader(
                            title: "Featured Courses (Homepage)",
                            subtitle: "Choose which courses appear prominently on the homepage"
                        )
                        AdminBadge(
                            text: "\(settings.featuredCourseIds.count) Selected",
                            bg: AdminPalette.violetBg,
                            fg: AppTheme.brandPrimary,
                            radius: 8
                        )
                    }
                    if repository.courses.isEmpty {
                        Text("No courses available to select.")
                            .font(.system(size: 13))
                            .foregroundColor(AppTheme.textSecondary)
                    }
                    ForEach(repository.courses) { course in
                        let selected = settings.featuredCourseIds.contains(course.id)
                        Button {
                            toggleFeatured(course)
                        } label: {
                            HStack(spacing: 12) {
                                Image(systemName: selected ? "checkmark.circle.fill" : "circle")
                                    .font(.system(size: 22))
                                    .foregroundColor(selected ? AppTheme.brandPrimary : AppTheme.textMuted)
                                VStack(alignment: .leading, spacing: 1) {
                                    Text(course.title)
                                        .font(.system(size: 14, weight: .semibold))
                                        .foregroundColor(AppTheme.textPrimary)
                                        .multilineTextAlignment(.leading)
                                    Text("\(course.categoryName.isEmpty ? "Course" : course.categoryName) • \(AdminFormat.rupeesInt(course.price))")
                                        .font(.system(size: 12))
                                        .foregroundColor(AppTheme.textSecondary)
                                }
                                Spacer()
                            }
                            .contentShape(Rectangle())
                        }
                        .buttonStyle(.plain)
                        Divider()
                    }
                    if let featuredLimitMessage {
                        Text(featuredLimitMessage)
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(AdminPalette.amberText)
                    }
                    AdminSaveButton(
                        title: "Save Featured Courses (\(settings.featuredCourseIds.count))",
                        isSaving: isSaving
                    ) { save() }
                }

                // Daily Quiz
                AdminCard {
                    AdminCardHeader(
                        title: "Daily Quiz Banner Text",
                        subtitle: "Updates quiz area title, subtitle, and description on all users' homepages"
                    )
                    AdminTextField(label: "Quiz Title (e.g. Become a Creator)", text: $settings.quizTitle)
                    AdminTextField(label: "Quiz Subtitle (e.g. YouTube & Facebook Mastery)", text: $settings.quizSubtitle)
                    AdminTextField(label: "Badge Label (e.g. Daily Quiz)", text: $settings.quizBadge)
                    AdminTextEditor(label: "Quiz Description", text: $settings.quizDescription, minHeight: 60)
                    AdminSaveButton(title: "Save Quiz Banner Text", isSaving: isSaving) { save() }
                }

                // Featured Video
                AdminCard {
                    HStack(alignment: .top) {
                        AdminCardHeader(
                            title: "Homepage Featured Video",
                            subtitle: "Plays directly inside homepage for users"
                        )
                        Toggle("", isOn: $settings.showFeaturedVideo)
                            .labelsHidden()
                            .tint(AppTheme.brandPrimary)
                    }
                    AdminTextField(label: "Video Title", text: $settings.featuredVideoTitle)
                    AdminTextField(label: "Video URL (Direct MP4 or YouTube)", text: $settings.featuredVideoUrl, keyboard: .URL, autocapitalization: .never)
                    AdminTextField(label: "Thumbnail URL", text: $settings.featuredVideoThumbnail, keyboard: .URL, autocapitalization: .never)
                    AdminTextEditor(label: "Video Description", text: $settings.featuredVideoDesc, minHeight: 60)
                    AdminSaveButton(title: "Save Featured Video", isSaving: isSaving) { save() }
                }

                // Support Channels
                AdminCard {
                    AdminCardHeader(title: "Profile Support & Help Channels (Me Section)")
                    AdminSupportLinksEditor(links: $settings.supportLinks, style: .homepage)
                }

                // Footline
                AdminCard {
                    HStack(alignment: .top) {
                        AdminCardHeader(
                            title: "Homepage Footline & Subtitle",
                            subtitle: "Text displayed at the very bottom of the student homepage (like headline/subtitle at top)"
                        )
                        AdminEnabledControl(isOn: $settings.showHomepageFootline)
                    }
                    AdminTextField(label: "Homepage Footline", text: $settings.homepageFootline, placeholder: "e.g. Empowering Creators Worldwide")
                    AdminTextField(label: "Homepage Footline Subtitle", text: $settings.homepageFootSubtitle, placeholder: "e.g. Start your digital journey…")
                    AdminSaveButton(title: "Save Footline & Subtitle", isSaving: isSaving) { save() }
                }

                AdminHighlightsSection()

                // Publish footer
                AdminCard {
                    Text("Ready to publish changes?")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(AppTheme.textPrimary)
                    Text("Updates headline, courses, quiz & video live instantly")
                        .font(.system(size: 12))
                        .foregroundColor(AppTheme.textSecondary)
                    AdminSaveButton(title: "Save All Settings", isSaving: isSaving) { save() }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .task {
            await repository.refresh()
            if !loaded {
                settings = repository.appSettings
                loaded = true
            }
        }
        .refreshable { await repository.refresh() }
    }

    private func toggleFeatured(_ course: Course) {
        if settings.featuredCourseIds.contains(course.id) {
            settings.featuredCourseIds.removeAll { $0 == course.id }
            featuredLimitMessage = nil
        } else if settings.featuredCourseIds.count >= 6 {
            featuredLimitMessage = "Up to 6 courses can be featured on Homepage."
        } else {
            settings.featuredCourseIds.append(course.id)
            featuredLimitMessage = nil
        }
    }

    private func save() {
        isSaving = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminSaveAppSettings(settings)
                settings = repository.appSettings
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}

// MARK: - App Controls

struct AdminAppControlsView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var settings = AppSettings()
    @State private var loaded = false
    @State private var isSaving = false
    @State private var errorMessage: String? = nil
    @State private var successMessage: String? = nil
    @State private var showDownloadsPreview = false

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }
                if let successMessage { AdminSuccessBanner(message: successMessage) }

                // 1. Homepage Headline & Hero (headline + featured video ek card)
                AdminCard(radius: 20, padding: 20) {
                    HStack(alignment: .top) {
                        AdminCardHeader(
                            title: "Homepage Headline & Hero",
                            subtitle: "Controls welcome banner text on student homepage",
                            systemImage: "video.fill"
                        )
                        AdminEnabledControl(isOn: $settings.showHomepageHeadline)
                    }
                    AdminTextField(label: "Homepage Headline", text: $settings.homepageHeadline, placeholder: "e.g. Become a Creator")
                    AdminTextField(label: "Homepage Subtitle", text: $settings.homepageSubtitle, placeholder: "e.g. YouTube & Facebook Mastery")
                    AdminSaveButton(title: "Save Headline & Subtitle", isSaving: isSaving) {
                        save(success: nil)
                    }

                    Divider()

                    HStack(alignment: .top) {
                        VStack(alignment: .leading, spacing: 1) {
                            Text("Show Featured Video on Home")
                                .font(.system(size: 14, weight: .bold))
                                .foregroundColor(AppTheme.textPrimary)
                            Text("Display a highlighted video with custom thumbnail")
                                .font(.system(size: 11))
                                .foregroundColor(AppTheme.textSecondary)
                        }
                        Spacer()
                        Toggle("", isOn: $settings.showFeaturedVideo)
                            .labelsHidden()
                            .tint(AppTheme.brandPrimary)
                    }
                    AdminTextField(label: "Featured Video Title *", text: $settings.featuredVideoTitle, placeholder: "e.g. Creator Masterclass: Viral Content & Editing")
                    AdminTextField(label: "Featured Video URL (YouTube / Stream / MP4) *", text: $settings.featuredVideoUrl, placeholder: "https://www.youtube.com/watch?v=...", keyboard: .URL, autocapitalization: .never)
                    AdminTextField(label: "Featured Video Thumbnail Image URL", text: $settings.featuredVideoThumbnail, placeholder: "https://example.com/thumbnail.jpg", keyboard: .URL, autocapitalization: .never)
                    if !settings.featuredVideoThumbnail.isEmpty {
                        AdminThumb(
                            urlString: settings.featuredVideoThumbnail,
                            width: 300,
                            height: 140,
                            systemImage: "play.rectangle",
                            cornerRadius: 12
                        )
                        .frame(maxWidth: .infinity)
                    }
                    AdminTextEditor(
                        label: "Featured Video Short Description",
                        text: $settings.featuredVideoDesc,
                        placeholder: "Official featured masterclass selected by admin.",
                        minHeight: 60
                    )
                }

                // 2. Homepage Footline & Subtitle
                AdminCard(radius: 20, padding: 20) {
                    HStack(alignment: .top) {
                        AdminCardHeader(
                            title: "Homepage Footline & Subtitle",
                            subtitle: "Text displayed at the very bottom of student homepage"
                        )
                        AdminEnabledControl(isOn: $settings.showHomepageFootline)
                    }
                    AdminTextField(label: "Homepage Footline", text: $settings.homepageFootline, placeholder: "e.g. Empowering Creators Worldwide")
                    AdminTextField(label: "Homepage Footline Subtitle", text: $settings.homepageFootSubtitle, placeholder: "e.g. Start your digital journey…")
                    AdminSaveButton(title: "Save Footline & Subtitle", isSaving: isSaving) {
                        save(success: nil)
                    }
                }

                // 3. App Update & Download Link
                AdminCard(radius: 20, padding: 20) {
                    AdminCardHeader(
                        title: "App Update & Download Link",
                        subtitle: "Admin update link for 'Check for Update' button in profile",
                        systemImage: "iphone",
                        iconColor: AdminPalette.greenButton
                    )
                    AdminTextField(label: "Latest App Version (e.g. 2.1, 2.2) *", text: $settings.latestVersionName, placeholder: "2.1", autocapitalization: .never)
                    AdminTextField(label: "App Update Download URL (Direct APK / Drive / Web Link) *", text: $settings.updateDownloadUrl, placeholder: "https://example.com/app-update.apk", keyboard: .URL, autocapitalization: .never)
                    AdminTextEditor(
                        label: "Release Notes / What's New",
                        text: $settings.updateReleaseNotes,
                        placeholder: "Bug fixes, fast APK download, new creator courses.",
                        minHeight: 70
                    )
                    Toggle(isOn: $settings.isUpdateForce) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Force Update")
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundColor(AppTheme.textPrimary)
                            Text("Require students to update before continuing")
                                .font(.system(size: 11))
                                .foregroundColor(AppTheme.textSecondary)
                        }
                    }
                    .tint(AppTheme.brandPrimary)

                    AdminSaveButton(
                        title: "Save App Version & Broadcast to Users",
                        isSaving: isSaving,
                        color: AdminPalette.greenButton,
                        systemImage: "iphone"
                    ) {
                        save(success: "App Version v\(settings.latestVersionName) saved & broadcasted to users!")
                    }

                    Button { showDownloadsPreview = true } label: {
                        Text("Preview In-App Downloads Portal (WebView)")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(AdminPalette.previewGreenText)
                            .frame(maxWidth: .infinity)
                            .frame(height: 48)
                            .background(AppTheme.cardBackground)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                            .overlay(
                                RoundedRectangle(cornerRadius: 12)
                                    .stroke(AdminPalette.greenButton, lineWidth: 1)
                            )
                    }
                    .buttonStyle(.plain)
                }

                // 4. App Branding & Support (+ support channels + privacy + final save)
                AdminCard(radius: 20, padding: 20) {
                    AdminCardHeader(title: "App Branding & Support")
                    AdminTextField(label: "App Name", text: $settings.appName)
                    AdminTextField(label: "Logo Image URL", text: $settings.appLogo, placeholder: "https://example.com/logo.png", keyboard: .URL, autocapitalization: .never)
                    AdminTextField(label: "Primary Support Link (Telegram / WhatsApp)", text: $settings.supportLink, keyboard: .URL, autocapitalization: .never)
                    AdminTextField(label: "Prompt & Posts Link (opens inside app)", text: $settings.promptPostsUrl, placeholder: "https://mraarifxv.github.io/mraarif-prompts/", keyboard: .URL, autocapitalization: .never)

                    AdminSupportLinksEditor(links: $settings.supportLinks, style: .compact)

                    AdminTextEditor(label: "Privacy Policy Text", text: $settings.policyText, minHeight: 90)

                    AdminSaveButton(
                        title: "Save All Settings & Update App Link",
                        isSaving: isSaving,
                        height: 50
                    ) {
                        save(success: nil)
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .task {
            await repository.refresh()
            if !loaded {
                settings = repository.appSettings
                loaded = true
            }
        }
        .refreshable { await repository.refresh() }
        .sheet(isPresented: $showDownloadsPreview) {
            AdminDownloadsPreviewView(urlString: settings.updateDownloadUrl)
        }
    }

    private func save(success: String?) {
        isSaving = true
        errorMessage = nil
        successMessage = nil
        Task {
            do {
                try await repository.adminSaveAppSettings(settings)
                settings = repository.appSettings
                successMessage = success
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}

/// Downloads portal preview (Android WebView jaisa in-app preview).
struct AdminDownloadsPreviewView: View {
    @Environment(\.dismiss) private var dismiss
    let urlString: String

    var body: some View {
        NavigationStack {
            Group {
                if let url = URL(string: urlString),
                   urlString.hasPrefix("http://") || urlString.hasPrefix("https://") {
                    AdminWebView(url: url)
                } else {
                    AdminEmptyState(message: "No download URL set yet.")
                }
            }
            .navigationTitle("Downloads Portal")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .confirmationAction) {
                    Button("Close") { dismiss() }
                }
            }
        }
    }
}

struct AdminWebView: UIViewRepresentable {
    let url: URL

    func makeUIView(context: Context) -> WKWebView {
        let webView = WKWebView()
        webView.load(URLRequest(url: url))
        return webView
    }

    func updateUIView(_ uiView: WKWebView, context: Context) {}
}

// MARK: - Live Stream (Live Session Control)

struct AdminLiveStreamView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var description = ""
    @State private var link = ""
    @State private var priceText = "0"
    @State private var isLive = false
    @State private var loaded = false
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                AdminCard(radius: 20, padding: 20) {
                    HStack {
                        Text("Live Broadcast Controls")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(AppTheme.textPrimary)
                        Spacer()
                        Text(isLive ? "LIVE NOW" : "OFFLINE")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(isLive ? AppTheme.accentCoral : AppTheme.textSecondary)
                        Toggle("", isOn: $isLive)
                            .labelsHidden()
                            .tint(AppTheme.accentCoral)
                    }
                    AdminTextField(label: "Session Title / Topic", text: $description)
                    AdminTextField(label: "Meeting Link (Google Meet / Zoom / YouTube)", text: $link, keyboard: .URL, autocapitalization: .never)
                    AdminTextField(label: "Price (₹0 for Free)", text: $priceText, placeholder: "0", keyboard: .decimalPad)
                    AdminSaveButton(title: "Update Live Broadcast", isSaving: isSaving) {
                        save()
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .task {
            await repository.refresh()
            if !loaded {
                loadFromRepository()
                loaded = true
            }
        }
        .refreshable { await repository.refresh() }
    }

    private func loadFromRepository() {
        let live = repository.liveSession
        description = live.description
        link = live.link
        priceText = live.price == live.price.rounded()
            ? "\(Int64(live.price))"
            : "\(live.price)"
        isLive = live.isLive
    }

    private func save() {
        let live = LiveSession(
            description: description.trimmingCharacters(in: .whitespaces),
            link: link.trimmingCharacters(in: .whitespaces),
            price: Double(priceText) ?? 0,
            status: isLive ? "ON" : "OFF"
        )
        isSaving = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminSaveLiveSession(live)
                loadFromRepository()
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}

// MARK: - Admin Roles (Manage Administrators)

struct AdminRolesView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var newEmail = ""
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                AdminCard(radius: 20, padding: 20) {
                    HStack(spacing: 8) {
                        Image(systemName: "person.2.badge.gearshape.fill")
                            .font(.system(size: 20))
                            .foregroundColor(AppTheme.brandPrimary)
                        Text("Grant Admin Access")
                            .font(.system(size: 18, weight: .bold))
                            .foregroundColor(AppTheme.textPrimary)
                    }
                    Text("Add email IDs that should have administrator rights to manage courses, live streams, and verify payments.")
                        .font(.system(size: 13))
                        .foregroundColor(AppTheme.textSecondary)

                    VStack(alignment: .leading, spacing: 3) {
                        Text("Admin Email Address")
                            .font(.system(size: 11, weight: .bold))
                            .foregroundColor(AppTheme.textSecondary)
                        HStack(spacing: 8) {
                            Image(systemName: "person.2.fill")
                                .font(.system(size: 15))
                                .foregroundColor(AppTheme.brandPrimary)
                            TextField("e.g. partner@gmail.com", text: $newEmail)
                                .font(.system(size: 14))
                                .foregroundColor(AppTheme.textPrimary)
                                .keyboardType(.emailAddress)
                                .textInputAutocapitalization(.never)
                                .autocorrectionDisabled()
                        }
                        .padding(.horizontal, 12)
                        .padding(.vertical, 13)
                        .background(AppTheme.cardBackground)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                        .overlay(
                            RoundedRectangle(cornerRadius: 12)
                                .stroke(AppTheme.border, lineWidth: 1)
                        )
                    }

                    AdminSaveButton(
                        title: "Make Admin",
                        isSaving: isSaving,
                        isDisabled: !newEmail.contains("@"),
                        systemImage: "plus"
                    ) {
                        addAdmin()
                    }
                }

                Text("Active Administrators (\(repository.adminEmails.count))")
                    .font(.system(size: 16, weight: .bold))
                    .foregroundColor(AppTheme.textPrimary)

                ForEach(repository.adminEmails) { record in
                    AdminCard(radius: 14) {
                        HStack {
                            VStack(alignment: .leading, spacing: 3) {
                                HStack(spacing: 6) {
                                    Text(record.email)
                                        .font(.system(size: 15, weight: .bold))
                                        .foregroundColor(AppTheme.textPrimary)
                                        .lineLimit(1)
                                    if record.isPrimary {
                                        AdminBadge(
                                            text: "Super Admin",
                                            bg: Color(hex: 0xE8F5E9),
                                            fg: AppTheme.accentSuccess,
                                            radius: 6,
                                            fontSize: 10
                                        )
                                    }
                                }
                                Text(record.isPrimary ? "Primary Owner" : "Full Admin Access")
                                    .font(.system(size: 12))
                                    .foregroundColor(AppTheme.textSecondary)
                            }
                            Spacer()
                            if !record.isPrimary {
                                AdminIconButton(systemImage: "trash", color: AppTheme.accentCoral) {
                                    removeAdmin(record)
                                }
                            }
                        }
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .refreshable { await repository.refresh() }
    }

    private func addAdmin() {
        let email = newEmail.trimmingCharacters(in: .whitespaces).lowercased()
        guard email.contains("@") else { return }
        isSaving = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminAddAdminEmail(email)
                newEmail = ""
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }

    private func removeAdmin(_ record: AdminRoleRecord) {
        errorMessage = nil
        Task {
            do {
                try await repository.adminRemoveAdminEmail(record.email)
            } catch {
                errorMessage = error.localizedDescription
            }
        }
    }
}

// MARK: - Pay Settings (Payment Settings)

struct AdminPaySettingsView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var upi = ""
    @State private var qr = ""
    @State private var loaded = false
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    // Supabase card state
    @State private var supabaseUrl = Config.supabaseURL
    @State private var supabaseKey = Config.supabaseAnonKey
    @State private var isTesting = false
    @State private var isPushing = false
    @State private var testMessage: String? = nil
    @State private var testSucceeded: Bool? = nil
    @State private var syncStatus = "Live synced with Supabase"
    @State private var showSqlSheet = false
    @State private var sqlCopied = false

    private var isOnline: Bool { testSucceeded != false && !isTesting }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 20) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                AdminCard(radius: 20, padding: 20) {
                    Text("Payment Methods & QR")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(AppTheme.textPrimary)
                    AdminTextField(label: "UPI ID (e.g. name@bank)", text: $upi, autocapitalization: .never)
                    AdminTextField(label: "QR Code Image URL", text: $qr, keyboard: .URL, autocapitalization: .never)
                    if !qr.isEmpty {
                        VStack(alignment: .leading, spacing: 6) {
                            Text("QR Preview:")
                                .font(.system(size: 12))
                                .foregroundColor(AppTheme.textSecondary)
                            AdminThumb(urlString: qr, width: 140, height: 140, systemImage: "qrcode", cornerRadius: 12)
                        }
                    }
                    AdminSaveButton(title: "Save Payment Info", isSaving: isSaving) {
                        save()
                    }
                }

                supabaseCard
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .task {
            await repository.refresh()
            if !loaded {
                upi = repository.adminSettings.upi
                qr = repository.adminSettings.qr
                loaded = true
            }
        }
        .refreshable { await repository.refresh() }
        .sheet(isPresented: $showSqlSheet) {
            sqlSheet
        }
    }

    private var supabaseCard: some View {
        AdminCard(radius: 20, padding: 20) {
            HStack(alignment: .top) {
                VStack(alignment: .leading, spacing: 2) {
                    Text("⚡ Supabase Backend Connection")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(AppTheme.textPrimary)
                    Text("Firebase Disconnected • Live Supabase Powered")
                        .font(.system(size: 12))
                        .foregroundColor(AppTheme.textSecondary)
                }
                Spacer()
                Text(isOnline ? "ONLINE" : "SYNCING")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(isOnline ? AdminPalette.onlineGreen : Color(hex: 0xFF9800))
                    .padding(.horizontal, 10)
                    .padding(.vertical, 6)
                    .background(
                        (isOnline ? Color(hex: 0x2E7D32) : Color(hex: 0xE65100)).opacity(0.2)
                    )
                    .clipShape(RoundedRectangle(cornerRadius: 12))
            }

            Text("Status: \(syncStatus)")
                .font(.system(size: 12))
                .foregroundColor(AppTheme.brandPrimary)

            AdminTextField(
                label: "Supabase Project URL (e.g. https://xyz.supabase.co)",
                text: $supabaseUrl,
                keyboard: .URL,
                autocapitalization: .never
            )
            AdminTextField(
                label: "Supabase Public Anon Key",
                text: $supabaseKey,
                autocapitalization: .never
            )

            if let testMessage {
                Text(testMessage)
                    .font(.system(size: 13, weight: .semibold))
                    .foregroundColor(
                        testSucceeded == true
                            ? AdminPalette.onlineGreen
                            : (testSucceeded == false ? AdminPalette.errorRed : AppTheme.textSecondary)
                    )
            }

            HStack(spacing: 10) {
                Button { testConnection() } label: {
                    Text(isTesting ? "Testing..." : "Test Connection")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(AppTheme.brandPrimary)
                        .frame(maxWidth: .infinity)
                        .frame(height: 46)
                        .background(AppTheme.cardBackground)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                        .overlay(
                            RoundedRectangle(cornerRadius: 12)
                                .stroke(AppTheme.brandPrimary, lineWidth: 1)
                        )
                }
                .buttonStyle(.plain)
                .disabled(isTesting)

                Button { saveAndReconnect() } label: {
                    Text("Save & Reconnect")
                        .font(.system(size: 13, weight: .bold))
                        .foregroundColor(.white)
                        .frame(maxWidth: .infinity)
                        .frame(height: 46)
                        .background(AppTheme.brandPrimary)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                }
                .buttonStyle(.plain)
                .disabled(isTesting)
            }

            AdminSaveButton(
                title: "⚡ Push All Catalog to Supabase Now",
                isSaving: isPushing,
                color: AdminPalette.tealButton,
                height: 46
            ) {
                pushAllCatalog()
            }

            Button { showSqlSheet = true } label: {
                Text("📋 View / Copy Supabase SQL Schema Script")
                    .font(.system(size: 12, weight: .bold))
                    .foregroundColor(AppTheme.textPrimary)
                    .frame(maxWidth: .infinity)
                    .frame(height: 44)
                    .background(AppTheme.cardBackground)
                    .clipShape(RoundedRectangle(cornerRadius: 12))
                    .overlay(
                        RoundedRectangle(cornerRadius: 12)
                            .stroke(AppTheme.border, lineWidth: 1)
                    )
            }
            .buttonStyle(.plain)
        }
    }

    private var sqlSheet: some View {
        NavigationStack {
            VStack(alignment: .leading, spacing: 12) {
                Text("Copy and run this script in your Supabase SQL Editor to automatically create all tables and policies:")
                    .font(.system(size: 13))
                    .foregroundColor(AppTheme.textSecondary)

                ScrollView {
                    Text(Self.sqlSchemaScript)
                        .font(.system(size: 10, design: .monospaced))
                        .foregroundColor(AdminPalette.sqlGreen)
                        .frame(maxWidth: .infinity, alignment: .leading)
                        .padding(12)
                        .textSelection(.enabled)
                }
                .background(Color.black.opacity(0.4))
                .clipShape(RoundedRectangle(cornerRadius: 12))

                if sqlCopied {
                    Text("SQL Script copied to clipboard!")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundColor(AdminPalette.onlineGreen)
                }

                HStack(spacing: 10) {
                    Button {
                        AdminFormat.copyToClipboard(Self.sqlSchemaScript)
                        sqlCopied = true
                    } label: {
                        Text("Copy SQL Script")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(.white)
                            .frame(maxWidth: .infinity)
                            .frame(height: 46)
                            .background(AppTheme.brandPrimary)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    .buttonStyle(.plain)

                    Button { showSqlSheet = false } label: {
                        Text("Close")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(AppTheme.textPrimary)
                            .frame(maxWidth: .infinity)
                            .frame(height: 46)
                            .background(AppTheme.cardBackground)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                            .overlay(
                                RoundedRectangle(cornerRadius: 12)
                                    .stroke(AppTheme.border, lineWidth: 1)
                            )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(16)
            .background(AppTheme.background)
            .navigationTitle("Supabase SQL Schema Script")
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private func testConnection() {
        isTesting = true
        testSucceeded = nil
        testMessage = "Testing live connection..."
        syncStatus = "Testing connection..."
        Task {
            let (ok, message) = await SupabaseClient.shared.testConnection()
            testSucceeded = ok
            testMessage = ok ? "✅ \(message)" : "❌ \(message)"
            syncStatus = ok ? "Connected to Supabase" : "Connection failed"
            isTesting = false
        }
    }

    private func saveAndReconnect() {
        // iOS client Config ke URL/key se bandha hai; alag project par asli
        // reconnect is build me supported nahi — jhootha success nahi dikhayenge.
        let urlChanged = supabaseUrl.trimmingCharacters(in: .whitespaces) != Config.supabaseURL
        let keyChanged = supabaseKey.trimmingCharacters(in: .whitespaces) != Config.supabaseAnonKey
        if urlChanged || keyChanged {
            testSucceeded = false
            testMessage = "❌ Changing the Supabase project is not supported in this build. The app stays connected to the configured project."
            syncStatus = "Reconnect not applied"
            return
        }
        isTesting = true
        testSucceeded = nil
        testMessage = "Configuration saved! Reconnecting..."
        syncStatus = "Reconnecting..."
        Task {
            let (ok, message) = await SupabaseClient.shared.testConnection()
            if ok {
                await repository.refreshAdminData()
            }
            testSucceeded = ok
            testMessage = ok ? "✅ \(message)" : "❌ \(message)"
            syncStatus = ok ? "Connected to Supabase" : "Connection failed"
            isTesting = false
        }
    }

    /// Existing catalog ko existing upsert methods se dobara push karo.
    private func pushAllCatalog() {
        isPushing = true
        testMessage = nil
        testSucceeded = nil
        syncStatus = "Pushing catalog to Supabase..."
        let courses = repository.courses
        let apps = repository.storeApps
        let categories = repository.categories
        let promotions = repository.promotions
        let highlights = repository.highlights
        Task {
            do {
                for course in courses {
                    try await repository.adminSaveCourse(course, notifyUsers: false)
                }
                for app in apps {
                    try await repository.adminSaveStoreApp(app, notifyUsers: false)
                }
                for category in categories {
                    try await repository.adminSaveCategory(category)
                }
                for promotion in promotions {
                    try await repository.adminSavePromotion(promotion)
                }
                for highlight in highlights {
                    try await repository.adminSaveHighlight(highlight)
                }
                testSucceeded = true
                testMessage = "✅ Catalog pushed to Supabase (\(courses.count) courses, \(apps.count) apps & software)."
                syncStatus = "Catalog synced with Supabase"
            } catch {
                testSucceeded = false
                testMessage = "❌ \(error.localizedDescription)"
                syncStatus = "Catalog push failed"
            }
            isPushing = false
        }
    }

    private func save() {
        isSaving = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminSaveAdminSettings(
                    upi: upi.trimmingCharacters(in: .whitespaces),
                    qr: qr.trimmingCharacters(in: .whitespaces)
                )
                upi = repository.adminSettings.upi
                qr = repository.adminSettings.qr
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }

    /// Android SupabaseConfig.SQL_SCHEMA_SCRIPT exact copy.
    private static let sqlSchemaScript = """
-- ============================================================
-- Supabase Setup Script for MrAarif Store Learning & App Platform
-- ============================================================

-- 1. COURSES TABLE
CREATE TABLE IF NOT EXISTS public.courses (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    category_id TEXT,
    category_name TEXT,
    description TEXT,
    price NUMERIC DEFAULT 0,
    original_price NUMERIC DEFAULT 0,
    discount_percent INTEGER DEFAULT 0,
    banner_url TEXT,
    video_url TEXT,
    notes_url TEXT,
    qr_url TEXT,
    upi_id TEXT,
    episodes JSONB DEFAULT '[]'::jsonb,
    views_count BIGINT DEFAULT 0,
    coupon20 TEXT DEFAULT '',
    coupon50 TEXT DEFAULT '',
    coupon100 TEXT DEFAULT '',
    coupon20_qr TEXT DEFAULT '',
    coupon50_qr TEXT DEFAULT '',
    coupon100_qr TEXT DEFAULT '',
    is_coming_soon BOOLEAN DEFAULT false,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 2. STORE APPS TABLE
CREATE TABLE IF NOT EXISTS public.store_apps (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    category TEXT DEFAULT 'Tools',
    logo TEXT,
    screenshots JSONB DEFAULT '[]'::jsonb,
    description TEXT,
    is_free BOOLEAN DEFAULT true,
    price NUMERIC DEFAULT 0,
    original_price NUMERIC DEFAULT 0,
    discount_percent INTEGER DEFAULT 0,
    qr_code_url TEXT,
    download_url TEXT,
    rating TEXT DEFAULT '4.9',
    downloads_count TEXT DEFAULT '10K+',
    timestamp BIGINT,
    upi_id TEXT,
    size TEXT DEFAULT '25 MB',
    opens_count BIGINT DEFAULT 0,
    coupon20 TEXT DEFAULT '',
    coupon50 TEXT DEFAULT '',
    coupon100 TEXT DEFAULT '',
    coupon20_qr TEXT DEFAULT '',
    coupon50_qr TEXT DEFAULT '',
    coupon100_qr TEXT DEFAULT '',
    version TEXT DEFAULT '1.0.0',
    is_software BOOLEAN DEFAULT false,
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 3. CATEGORIES TABLE
CREATE TABLE IF NOT EXISTS public.categories (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    type TEXT DEFAULT 'COURSE'
);

-- 4. PROMOTIONS TABLE
CREATE TABLE IF NOT EXISTS public.promotions (
    id TEXT PRIMARY KEY,
    img TEXT NOT NULL,
    link TEXT DEFAULT ''
);

-- 5. NOTIFICATIONS TABLE
CREATE TABLE IF NOT EXISTS public.notifications (
    id TEXT PRIMARY KEY,
    target_type TEXT DEFAULT 'ALL',
    target_email TEXT DEFAULT '',
    target_user_id TEXT DEFAULT '',
    message TEXT NOT NULL,
    link TEXT DEFAULT '',
    timestamp BIGINT,
    icon TEXT DEFAULT 'fa-bell',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 6. PAYMENTS TABLE
CREATE TABLE IF NOT EXISTS public.payments (
    id TEXT PRIMARY KEY,
    user_id TEXT NOT NULL,
    user_email TEXT NOT NULL,
    course_id TEXT NOT NULL,
    course_title TEXT NOT NULL,
    amount NUMERIC DEFAULT 0,
    screenshot TEXT,
    transaction_id TEXT,
    status TEXT DEFAULT 'PENDING',
    timestamp BIGINT,
    user_upi_id TEXT DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 7. SUPPORT CHATS TABLE
CREATE TABLE IF NOT EXISTS public.support_chats (
    id TEXT PRIMARY KEY,
    sender_uid TEXT NOT NULL,
    sender_name TEXT,
    sender_email TEXT,
    recipient_uid TEXT,
    message TEXT NOT NULL,
    is_from_admin BOOLEAN DEFAULT false,
    is_user_premium BOOLEAN DEFAULT false,
    timestamp BIGINT
);

-- 8. USER OWNED COURSES TABLE
CREATE TABLE IF NOT EXISTS public.user_courses (
    user_id TEXT NOT NULL,
    course_id TEXT NOT NULL,
    unlocked_at TIMESTAMPTZ DEFAULT NOW(),
    PRIMARY KEY (user_id, course_id)
);

-- 9. APP SETTINGS & ADMIN SETTINGS
CREATE TABLE IF NOT EXISTS public.app_settings (
    id TEXT PRIMARY KEY DEFAULT 'global',
    data JSONB NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS public.admin_settings (
    id TEXT PRIMARY KEY DEFAULT 'global',
    upi TEXT DEFAULT '',
    qr TEXT DEFAULT '',
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 10. HIGHLIGHTS & LIVE SESSIONS
CREATE TABLE IF NOT EXISTS public.highlights (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    media_url TEXT,
    thumbnail_url TEXT,
    is_video BOOLEAN DEFAULT false,
    views_count BIGINT DEFAULT 0,
    likes_count BIGINT DEFAULT 0,
    timestamp BIGINT
);

CREATE TABLE IF NOT EXISTS public.live_session (
    id TEXT PRIMARY KEY DEFAULT 'global',
    description TEXT,
    link TEXT,
    price NUMERIC DEFAULT 0,
    status TEXT DEFAULT 'OFF'
);

CREATE TABLE IF NOT EXISTS public.prompt_posts (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    created_at BIGINT,
    updated_at BIGINT,
    blocks JSONB DEFAULT '[]'::jsonb
);

CREATE TABLE IF NOT EXISTS public.admin_emails (
    email TEXT PRIMARY KEY,
    added_at BIGINT,
    is_primary BOOLEAN DEFAULT false
);

-- UNIVERSAL KV / DOCUMENT SYNC TABLE (Provides instant fallback compatibility)
CREATE TABLE IF NOT EXISTS public.app_sync_data (
    key TEXT PRIMARY KEY,
    value JSONB NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Enable RLS and create public access policies
ALTER TABLE public.courses ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.store_apps ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.categories ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.promotions ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.notifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.payments ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.support_chats ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.user_courses ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.app_settings ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.admin_settings ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.highlights ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.live_session ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.prompt_posts ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.admin_emails ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.app_sync_data ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow public all access on courses" ON public.courses FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on store_apps" ON public.store_apps FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on categories" ON public.categories FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on promotions" ON public.promotions FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on notifications" ON public.notifications FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on payments" ON public.payments FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on support_chats" ON public.support_chats FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on user_courses" ON public.user_courses FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on app_settings" ON public.app_settings FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on admin_settings" ON public.admin_settings FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on highlights" ON public.highlights FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on live_session" ON public.live_session FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on prompt_posts" ON public.prompt_posts FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on admin_emails" ON public.admin_emails FOR ALL USING (true) WITH CHECK (true);
CREATE POLICY "Allow public all access on app_sync_data" ON public.app_sync_data FOR ALL USING (true) WITH CHECK (true);
"""
}
