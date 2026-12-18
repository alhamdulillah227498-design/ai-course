import SwiftUI

// Android HomepageCustomizerSection, AppControlsSection, LiveStreamSection,
// ManageAdminsSection, PaymentSettingsSection.
// Sab settings app_settings.data (JSONB) / admin_settings / live_session me jaati hain.

// MARK: - Shared support links editor

struct AdminSupportLinksEditor: View {
    @Binding var links: [SupportLink]
    @State private var newTitle = ""
    @State private var newUrl = ""

    var body: some View {
        VStack(alignment: .leading, spacing: 10) {
            ForEach(links) { link in
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text(link.title)
                            .font(.subheadline.bold())
                            .foregroundColor(AppTheme.textPrimary)
                        Text(link.url)
                            .font(.caption)
                            .foregroundColor(AppTheme.textSecondary)
                            .lineLimit(1)
                    }
                    Spacer()
                    Button(role: .destructive) {
                        links.removeAll { $0.id == link.id }
                    } label: {
                        Image(systemName: "trash")
                    }
                    .buttonStyle(.bordered)
                }
                Divider()
            }

            AdminTextField(
                label: "Channel Title (e.g. WhatsApp Support / Telegram)",
                text: $newTitle,
                placeholder: "Title (e.g. WhatsApp)"
            )
            AdminTextField(
                label: "URL / Link (e.g. https://wa.me/... or https://t.me/...)",
                text: $newUrl,
                placeholder: "URL / Link",
                keyboard: .URL,
                autocapitalization: .never
            )
            Button {
                let title = newTitle.trimmingCharacters(in: .whitespaces)
                let url = newUrl.trimmingCharacters(in: .whitespaces)
                guard !title.isEmpty, !url.isEmpty else { return }
                links.append(SupportLink(
                    id: StoreRepository.adminNewId("sl_"),
                    title: title,
                    url: url
                ))
                newTitle = ""
                newUrl = ""
            } label: {
                Label("Add Channel to Profile (Me)", systemImage: "plus.circle.fill")
                    .font(.subheadline.bold())
            }
            .disabled(
                newTitle.trimmingCharacters(in: .whitespaces).isEmpty
                    || newUrl.trimmingCharacters(in: .whitespaces).isEmpty
            )
        }
    }
}

// MARK: - Homepage Customizer

struct AdminHomepageCustomizerView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var settings = AppSettings()
    @State private var loaded = false
    @State private var isSaving = false
    @State private var errorMessage: String? = nil
    @State private var successMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }
                if let successMessage { AdminSuccessBanner(message: successMessage) }

                AdminCard(title: "Homepage Headline") {
                    Toggle("Show Homepage Headline", isOn: $settings.showHomepageHeadline)
                        .font(.subheadline)
                    AdminTextField(label: "Homepage Headline", text: $settings.homepageHeadline, placeholder: "e.g. Become a Creator")
                    AdminTextField(label: "Homepage Subtitle", text: $settings.homepageSubtitle, placeholder: "e.g. YouTube & Facebook Mastery")
                }

                AdminCard(title: "Featured Courses") {
                    if repository.courses.isEmpty {
                        Text("No courses available to select.")
                            .font(.subheadline)
                            .foregroundColor(AppTheme.textSecondary)
                    }
                    ForEach(repository.courses) { course in
                        Toggle(isOn: Binding(
                            get: { settings.featuredCourseIds.contains(course.id) },
                            set: { isOn in
                                if isOn {
                                    if !settings.featuredCourseIds.contains(course.id) {
                                        settings.featuredCourseIds.append(course.id)
                                    }
                                } else {
                                    settings.featuredCourseIds.removeAll { $0 == course.id }
                                }
                            }
                        )) {
                            VStack(alignment: .leading, spacing: 2) {
                                Text(course.title)
                                    .font(.subheadline)
                                    .foregroundColor(AppTheme.textPrimary)
                                Text(course.categoryName)
                                    .font(.caption)
                                    .foregroundColor(AppTheme.textSecondary)
                            }
                        }
                        Divider()
                    }
                    Text("Save Featured Courses (\(settings.featuredCourseIds.count)) — neeche 'Save All Settings' dabao.")
                        .font(.caption)
                        .foregroundColor(AppTheme.textMuted)
                }

                AdminCard(title: "Daily Quiz Banner") {
                    AdminTextField(label: "Quiz Title (e.g. Become a Creator)", text: $settings.quizTitle)
                    AdminTextField(label: "Quiz Subtitle (e.g. YouTube & Facebook Mastery)", text: $settings.quizSubtitle)
                    AdminTextField(label: "Badge Label (e.g. Daily Quiz)", text: $settings.quizBadge)
                    AdminTextEditor(label: "Quiz Description", text: $settings.quizDescription, minHeight: 60)
                }

                AdminCard(title: "Featured Video") {
                    Toggle("Show Featured Video on Home", isOn: $settings.showFeaturedVideo)
                        .font(.subheadline)
                    Text("Display a highlighted video with custom thumbnail")
                        .font(.caption)
                        .foregroundColor(AppTheme.textSecondary)
                    AdminTextField(label: "Video Title", text: $settings.featuredVideoTitle)
                    AdminTextField(label: "Video URL (Direct MP4 or YouTube)", text: $settings.featuredVideoUrl, keyboard: .URL, autocapitalization: .never)
                    AdminTextField(label: "Thumbnail URL", text: $settings.featuredVideoThumbnail, keyboard: .URL, autocapitalization: .never)
                    AdminThumb(urlString: settings.featuredVideoThumbnail, width: 320, height: 160, systemImage: "play.rectangle")
                        .frame(maxWidth: .infinity)
                    AdminTextEditor(label: "Video Description", text: $settings.featuredVideoDesc, minHeight: 60)
                }

                AdminCard(title: "Support Channels") {
                    AdminSupportLinksEditor(links: $settings.supportLinks)
                }

                AdminCard(title: "Homepage Footline") {
                    Toggle("Show Homepage Footline", isOn: $settings.showHomepageFootline)
                        .font(.subheadline)
                    AdminTextField(label: "Homepage Footline", text: $settings.homepageFootline, placeholder: "e.g. Empowering Creators Worldwide")
                    AdminTextField(label: "Homepage Footline Subtitle", text: $settings.homepageFootSubtitle, placeholder: "e.g. Start your digital journey with proven courses and premium tools")
                }

                AdminHighlightsSection()

                AdminSaveButton(title: "Save All Settings", isSaving: isSaving) {
                    save()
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

    private func save() {
        isSaving = true
        errorMessage = nil
        successMessage = nil
        Task {
            do {
                try await repository.adminSaveAppSettings(settings)
                settings = repository.appSettings
                successMessage = "Homepage & App settings updated!"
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
    @State private var versionCodeText = ""
    @State private var loaded = false
    @State private var isSaving = false
    @State private var errorMessage: String? = nil
    @State private var successMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }
                if let successMessage { AdminSuccessBanner(message: successMessage) }

                AdminCard(title: "App Update Control") {
                    AdminTextField(label: "Latest App Version (e.g. 2.1, 2.2) *", text: $settings.latestVersionName, placeholder: "2.1", autocapitalization: .never)
                    AdminTextField(label: "Latest Version Code", text: $versionCodeText, placeholder: "e.g. 22", keyboard: .numberPad)
                    AdminTextField(label: "App Update Download URL (Direct APK / Drive / Web Link) *", text: $settings.updateDownloadUrl, placeholder: "https://example.com/app-update.apk", keyboard: .URL, autocapitalization: .never)
                    AdminTextEditor(label: "Release Notes / What's New", text: $settings.updateReleaseNotes, minHeight: 70)
                    Toggle(isOn: $settings.isUpdateForce) {
                        VStack(alignment: .leading, spacing: 2) {
                            Text("Force Update")
                                .font(.subheadline.bold())
                                .foregroundColor(AppTheme.textPrimary)
                            Text("Require students to update before continuing")
                                .font(.caption)
                                .foregroundColor(AppTheme.textSecondary)
                        }
                    }
                    AdminSaveButton(title: "Save App Version & Broadcast to Users", isSaving: isSaving) {
                        save(success: "App Version v\(settings.latestVersionName) saved & broadcasted to users!")
                    }
                    Text("Note: iOS par update link App Store/TestFlight ka hona chahiye; APK install iOS par nahi hota.")
                        .font(.caption2)
                        .foregroundColor(AppTheme.textMuted)
                }

                AdminComingSoonCard(
                    title: "Downloads Portal",
                    message: "Preview In-App Downloads Portal (WebView) iOS par abhi nahi hai — Android WebView bridge phase-2 me aayega."
                )

                AdminCard(title: "Branding") {
                    AdminTextField(label: "App Name", text: $settings.appName)
                    AdminTextField(label: "Logo Image URL", text: $settings.appLogo, placeholder: "https://example.com/logo.png", keyboard: .URL, autocapitalization: .never)
                    AdminThumb(urlString: settings.appLogo, width: 80, height: 80, systemImage: "app")
                    AdminTextField(label: "Primary Support Link (Telegram / WhatsApp)", text: $settings.supportLink, keyboard: .URL, autocapitalization: .never)
                }

                AdminCard(title: "Homepage Headline & Footline") {
                    Toggle("Show Homepage Headline", isOn: $settings.showHomepageHeadline)
                        .font(.subheadline)
                    AdminTextField(label: "Homepage Headline", text: $settings.homepageHeadline, placeholder: "e.g. Become a Creator")
                    AdminTextField(label: "Homepage Subtitle", text: $settings.homepageSubtitle, placeholder: "e.g. YouTube & Facebook Mastery")
                    Toggle("Show Homepage Footline", isOn: $settings.showHomepageFootline)
                        .font(.subheadline)
                    AdminTextField(label: "Homepage Footline", text: $settings.homepageFootline, placeholder: "e.g. Empowering Creators Worldwide")
                    AdminTextField(label: "Homepage Footline Subtitle", text: $settings.homepageFootSubtitle)
                }

                AdminCard(title: "Featured Video") {
                    Toggle("Show Featured Video on Home", isOn: $settings.showFeaturedVideo)
                        .font(.subheadline)
                    AdminTextField(label: "Featured Video Title *", text: $settings.featuredVideoTitle, placeholder: "e.g. Creator Masterclass: Viral Content & Editing")
                    AdminTextField(label: "Featured Video URL (YouTube / Stream / MP4) *", text: $settings.featuredVideoUrl, placeholder: "https://www.youtube.com/watch?v=...", keyboard: .URL, autocapitalization: .never)
                    AdminTextField(label: "Featured Video Thumbnail Image URL", text: $settings.featuredVideoThumbnail, placeholder: "https://example.com/thumbnail.jpg", keyboard: .URL, autocapitalization: .never)
                    AdminTextEditor(label: "Featured Video Short Description", text: $settings.featuredVideoDesc, minHeight: 60)
                }

                AdminCard(title: "Support Channels") {
                    AdminSupportLinksEditor(links: $settings.supportLinks)
                }

                AdminCard(title: "Privacy Policy") {
                    AdminTextEditor(label: "Privacy Policy Text", text: $settings.policyText, minHeight: 110)
                }

                AdminSaveButton(title: "Save All Settings & Update App Link", isSaving: isSaving) {
                    save(success: "App settings & homepage updated!")
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .task {
            await repository.refresh()
            if !loaded {
                settings = repository.appSettings
                versionCodeText = "\(settings.latestVersionCode)"
                loaded = true
            }
        }
        .refreshable { await repository.refresh() }
    }

    private func save(success: String) {
        var toSave = settings
        toSave.latestVersionCode = Int(versionCodeText) ?? toSave.latestVersionCode
        isSaving = true
        errorMessage = nil
        successMessage = nil
        Task {
            do {
                try await repository.adminSaveAppSettings(toSave)
                settings = repository.appSettings
                versionCodeText = "\(settings.latestVersionCode)"
                successMessage = success
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}

// MARK: - Live Stream (Live Session Control)

struct AdminLiveStreamView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var description = ""
    @State private var link = ""
    @State private var priceText = ""
    @State private var isLive = false
    @State private var loaded = false
    @State private var isSaving = false
    @State private var errorMessage: String? = nil
    @State private var successMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }
                if let successMessage { AdminSuccessBanner(message: successMessage) }

                AdminCard {
                    HStack(spacing: 10) {
                        Circle()
                            .fill(isLive ? AppTheme.accentCoral : AppTheme.textMuted)
                            .frame(width: 14, height: 14)
                        Text(isLive ? "LIVE NOW" : "OFFLINE")
                            .font(.headline)
                            .foregroundColor(isLive ? AppTheme.accentCoral : AppTheme.textSecondary)
                        Spacer()
                        Toggle("", isOn: $isLive)
                            .labelsHidden()
                    }
                    Text(isLive
                        ? "Live workshop banner users ko Home par dikhega, aur broadcast notification jayega."
                        : "Live session band hai. ON karke Update dabao to sab users ko notification jayega.")
                        .font(.caption)
                        .foregroundColor(AppTheme.textSecondary)
                }

                AdminCard(title: "Live Session") {
                    AdminTextField(label: "Session Title / Topic", text: $description)
                    AdminTextField(label: "Meeting Link (Google Meet / Zoom / YouTube)", text: $link, keyboard: .URL, autocapitalization: .never)
                    AdminTextField(label: "Price (₹0 for Free)", text: $priceText, placeholder: "0", keyboard: .decimalPad)
                }

                AdminSaveButton(title: "Update Live Broadcast", isSaving: isSaving) {
                    save()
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
        priceText = live.price > 0
            ? (live.price == live.price.rounded() ? "\(Int64(live.price))" : "\(live.price)")
            : ""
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
        successMessage = nil
        Task {
            do {
                try await repository.adminSaveLiveSession(live)
                loadFromRepository()
                successMessage = isLive ? "Live session ON ho gaya — users ko notification bhej diya." : "Live session OFF ho gaya."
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
    @State private var removeRecord: AdminRoleRecord? = nil
    @State private var isSaving = false
    @State private var errorMessage: String? = nil
    @State private var successMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }
                if let successMessage { AdminSuccessBanner(message: successMessage) }

                AdminCard(title: "Add Admin") {
                    AdminTextField(label: "Admin Email Address", text: $newEmail, keyboard: .emailAddress, autocapitalization: .never)
                    AdminSaveButton(
                        title: "Add Admin Email",
                        isSaving: isSaving,
                        isDisabled: !newEmail.contains("@")
                    ) {
                        addAdmin()
                    }
                    Text("Is email se login karne wale ko Admin panel milega (admin_emails table).")
                        .font(.caption2)
                        .foregroundColor(AppTheme.textMuted)
                }

                AdminCard(title: "Admin Emails (\(repository.adminEmails.count))") {
                    if repository.adminEmails.isEmpty {
                        Text("No admin emails yet.")
                            .font(.subheadline)
                            .foregroundColor(AppTheme.textSecondary)
                    }
                    ForEach(repository.adminEmails) { record in
                        HStack {
                            VStack(alignment: .leading, spacing: 2) {
                                HStack(spacing: 6) {
                                    Text(record.email)
                                        .font(.subheadline.bold())
                                        .foregroundColor(AppTheme.textPrimary)
                                    if record.isPrimary {
                                        AdminStatusChip(text: "PRIMARY", color: AppTheme.brandPurple)
                                    }
                                }
                                if record.addedAt > 0 {
                                    Text("Added \(AdminFormat.dateTime(record.addedAt))")
                                        .font(.caption2)
                                        .foregroundColor(AppTheme.textMuted)
                                }
                            }
                            Spacer()
                            if !record.isPrimary {
                                Button(role: .destructive) {
                                    removeRecord = record
                                } label: {
                                    Image(systemName: "trash")
                                }
                                .buttonStyle(.bordered)
                            }
                        }
                        Divider()
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .refreshable { await repository.refresh() }
        .confirmationDialog(
            "Remove Admin",
            isPresented: Binding(get: { removeRecord != nil }, set: { if !$0 { removeRecord = nil } }),
            presenting: removeRecord
        ) { record in
            Button("Remove", role: .destructive) {
                Task {
                    do {
                        try await repository.adminRemoveAdminEmail(record.email)
                        successMessage = "\(record.email) admin list se hata diya."
                    } catch {
                        errorMessage = error.localizedDescription
                    }
                    removeRecord = nil
                }
            }
            Button("Cancel", role: .cancel) { removeRecord = nil }
        } message: { record in
            Text("Kya \(record.email) ko admin access se hatana hai?")
        }
    }

    private func addAdmin() {
        let email = newEmail.trimmingCharacters(in: .whitespaces).lowercased()
        guard email.contains("@") else { return }
        isSaving = true
        errorMessage = nil
        successMessage = nil
        Task {
            do {
                try await repository.adminAddAdminEmail(email)
                successMessage = "\(email) admin ban gaya."
                newEmail = ""
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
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
    @State private var successMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }
                if let successMessage { AdminSuccessBanner(message: successMessage) }

                AdminCard(title: "Global Payment Info") {
                    AdminTextField(label: "UPI ID (e.g. name@bank)", text: $upi, autocapitalization: .never)
                    AdminTextField(label: "QR Code Image URL", text: $qr, keyboard: .URL, autocapitalization: .never)
                    AdminThumb(urlString: qr, width: 200, height: 200, systemImage: "qrcode")
                        .frame(maxWidth: .infinity)
                    AdminSaveButton(title: "Save Payment Info", isSaving: isSaving) {
                        save()
                    }
                    Text("Ye global UPI/QR un courses/apps par use hota hai jinka apna QR/UPI nahi hai.")
                        .font(.caption2)
                        .foregroundColor(AppTheme.textMuted)
                }

                AdminComingSoonCard(
                    title: "Supabase Connection",
                    message: "Android wala Supabase URL/anon key edit, Test Connection, Push All Catalog aur SQL schema script iOS par abhi nahi hai (ANALYSIS ke hisaab se phase-1 me skip). App wahi Supabase DB use kar raha hai jo Config me hai."
                )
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
    }

    private func save() {
        isSaving = true
        errorMessage = nil
        successMessage = nil
        Task {
            do {
                try await repository.adminSaveAdminSettings(
                    upi: upi.trimmingCharacters(in: .whitespaces),
                    qr: qr.trimmingCharacters(in: .whitespaces)
                )
                upi = repository.adminSettings.upi
                qr = repository.adminSettings.qr
                successMessage = "Payment settings saved"
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}
