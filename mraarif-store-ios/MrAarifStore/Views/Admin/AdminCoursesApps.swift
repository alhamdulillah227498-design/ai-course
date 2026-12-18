import SwiftUI

// Android CoursesSection + AppsSection aur unke Add/Edit dialogs.
// Field labels Android wale hi rakhe hain.

// MARK: - Courses list

struct AdminCoursesView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var search = ""
    @State private var editingCourse: Course? = nil
    @State private var showAddCourse = false
    @State private var deleteCourse: Course? = nil
    @State private var errorMessage: String? = nil

    private var filtered: [Course] {
        repository.courses.filter {
            search.isEmpty
                || $0.title.localizedCaseInsensitiveContains(search)
                || $0.categoryName.localizedCaseInsensitiveContains(search)
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                HStack {
                    TextField("Search course by title or category...", text: $search)
                        .textFieldStyle(.roundedBorder)
                    Button {
                        showAddCourse = true
                    } label: {
                        Label("Add Course", systemImage: "plus")
                            .font(.subheadline.bold())
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(AppTheme.brandPrimary)
                }

                if filtered.isEmpty {
                    AdminEmptyState(message: "No courses yet. Tap 'Add Course' to add one.", systemImage: "book")
                }

                ForEach(filtered) { course in
                    AdminCard {
                        HStack(spacing: 12) {
                            AdminThumb(urlString: course.bannerUrl, width: 72, height: 54, systemImage: "book")
                            VStack(alignment: .leading, spacing: 3) {
                                Text(course.title)
                                    .font(.subheadline.bold())
                                    .foregroundColor(AppTheme.textPrimary)
                                Text("\(course.categoryName) • \(course.episodes.count) episodes • \(course.viewsCount) views")
                                    .font(.caption)
                                    .foregroundColor(AppTheme.textSecondary)
                                HStack(spacing: 6) {
                                    if course.isComingSoon {
                                        AdminStatusChip(text: "COMING SOON", color: AppTheme.accentGold)
                                    } else if course.isFree {
                                        AdminStatusChip(text: "FREE", color: AppTheme.accentSuccess)
                                    } else {
                                        Text(AdminFormat.rupees(course.price))
                                            .font(.subheadline.bold())
                                            .foregroundColor(AppTheme.brandPrimary)
                                        if course.effectiveDiscountPercent > 0 {
                                            AdminStatusChip(text: "\(course.effectiveDiscountPercent)% OFF", color: AppTheme.accentSuccess)
                                        }
                                    }
                                }
                            }
                            Spacer()
                        }
                        HStack {
                            Button {
                                editingCourse = course
                            } label: {
                                Label("Edit", systemImage: "pencil")
                            }
                            .buttonStyle(.bordered)
                            Button(role: .destructive) {
                                deleteCourse = course
                            } label: {
                                Label("Delete", systemImage: "trash")
                            }
                            .buttonStyle(.bordered)
                            Spacer()
                        }
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .refreshable { await repository.refresh() }
        .sheet(isPresented: $showAddCourse) {
            AdminCourseFormView(course: Course())
        }
        .sheet(item: $editingCourse) { course in
            AdminCourseFormView(course: course)
        }
        .confirmationDialog(
            "Delete Course",
            isPresented: Binding(get: { deleteCourse != nil }, set: { if !$0 { deleteCourse = nil } }),
            presenting: deleteCourse
        ) { course in
            Button("Delete", role: .destructive) {
                Task {
                    do {
                        try await repository.adminDeleteCourse(course.id)
                    } catch {
                        errorMessage = error.localizedDescription
                    }
                    deleteCourse = nil
                }
            }
            Button("Cancel", role: .cancel) { deleteCourse = nil }
        } message: { course in
            Text("Are you sure you want to delete '\(course.title)'? This action cannot be undone.")
        }
    }
}

// MARK: - Course add/edit form (episodes ke saath)

struct AdminCourseFormView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss

    @State private var draft: Course
    @State private var courseType: String
    @State private var priceText: String
    @State private var originalPriceText: String
    @State private var discountText: String
    @State private var notifyUsers = false
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    init(course: Course) {
        _draft = State(initialValue: course)
        _courseType = State(initialValue: course.isComingSoon ? "Coming Soon" : (course.price <= 0 && !course.id.isEmpty ? "Free" : "Paid"))
        _priceText = State(initialValue: course.price > 0 ? Self.numberText(course.price) : "")
        _originalPriceText = State(initialValue: course.originalPrice > 0 ? Self.numberText(course.originalPrice) : "")
        _discountText = State(initialValue: course.discountPercent > 0 ? "\(course.discountPercent)" : "")
    }

    private static func numberText(_ value: Double) -> String {
        value == value.rounded() ? "\(Int64(value))" : "\(value)"
    }

    private var isNew: Bool { draft.id.isEmpty }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if let errorMessage { AdminErrorBanner(message: errorMessage) }

                    AdminCard(title: isNew ? "Add New Course" : "Edit Course") {
                        AdminTextField(label: "Course Title", text: $draft.title)

                        Text("Course Type & Pricing *")
                            .font(.caption.bold())
                            .foregroundColor(AppTheme.textSecondary)
                        Picker("Course Type", selection: $courseType) {
                            Text("Free").tag("Free")
                            Text("Paid").tag("Paid")
                            Text("Coming Soon").tag("Coming Soon")
                        }
                        .pickerStyle(.segmented)

                        AdminTextField(label: "Category", text: $draft.categoryName)
                        if !repository.courseCategories.isEmpty {
                            ScrollView(.horizontal, showsIndicators: false) {
                                HStack(spacing: 8) {
                                    ForEach(repository.courseCategories) { category in
                                        Button(category.name) {
                                            draft.categoryName = category.name
                                            draft.categoryId = category.id
                                        }
                                        .font(.caption.bold())
                                        .padding(.horizontal, 10)
                                        .padding(.vertical, 6)
                                        .background(
                                            draft.categoryName == category.name
                                                ? AppTheme.brandPrimary.opacity(0.2)
                                                : AppTheme.chipBackground
                                        )
                                        .clipShape(Capsule())
                                    }
                                }
                            }
                        }

                        if courseType != "Free" {
                            HStack(alignment: .top, spacing: 10) {
                                AdminTextField(label: "Selling Price (₹) *", text: $priceText, placeholder: "e.g. 499", keyboard: .decimalPad)
                                AdminTextField(label: "% Off (Discount)", text: $discountText, placeholder: "e.g. 50", keyboard: .numberPad)
                            }
                            AdminTextField(label: "Original Price / MRP (₹)", text: $originalPriceText, placeholder: "e.g. 999", keyboard: .decimalPad)
                        }

                        AdminTextEditor(label: "Description", text: $draft.description)
                        AdminTextField(label: "Cover Image URL", text: $draft.bannerUrl, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "Course Video / Ep. 1 Link (YouTube or MP4)", text: $draft.videoUrl, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "Notes Link (PDF / Drive)", text: $draft.notesUrl, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "Course-Specific QR Code URL (Optional)", text: $draft.qrUrl, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "Course-Specific UPI ID (Optional)", text: $draft.upiId, autocapitalization: .never)
                    }

                    AdminCard(title: "Coupon Codes") {
                        AdminTextField(label: "20% Off Coupon Code", text: $draft.coupon20, autocapitalization: .characters)
                        AdminTextField(label: "20% Off Dedicated QR Code URL (Optional)", text: $draft.coupon20Qr, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "50% Off Coupon Code", text: $draft.coupon50, autocapitalization: .characters)
                        AdminTextField(label: "50% Off Dedicated QR Code URL (Optional)", text: $draft.coupon50Qr, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "100% Free Unlock Coupon Code", text: $draft.coupon100, autocapitalization: .characters)
                        AdminTextField(label: "100% Free / Special QR Code URL (Optional)", text: $draft.coupon100Qr, keyboard: .URL, autocapitalization: .never)
                    }

                    episodesCard

                    if !isNew {
                        Toggle("Notify users about this update", isOn: $notifyUsers)
                            .font(.subheadline)
                    }

                    AdminSaveButton(
                        title: isNew ? "Add Course" : "Save Course",
                        isSaving: isSaving,
                        isDisabled: draft.title.trimmingCharacters(in: .whitespaces).isEmpty
                    ) {
                        save()
                    }
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle(isNew ? "Add Course" : "Edit Course")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
        }
    }

    private var episodesCard: some View {
        AdminCard(title: "Episodes (\(draft.episodes.count))") {
            ForEach(draft.episodes.indices, id: \.self) { index in
                VStack(alignment: .leading, spacing: 10) {
                    HStack {
                        Text("Episode \(draft.episodes[index].episodeNumber)")
                            .font(.subheadline.bold())
                            .foregroundColor(AppTheme.textPrimary)
                        Spacer()
                        Button(role: .destructive) {
                            draft.episodes.remove(at: index)
                            renumberEpisodes()
                        } label: {
                            Image(systemName: "trash")
                        }
                    }
                    HStack(alignment: .top, spacing: 10) {
                        AdminTextField(
                            label: "Episode Number",
                            text: Binding(
                                get: {
                                    draft.episodes.indices.contains(index)
                                        ? "\(draft.episodes[index].episodeNumber)"
                                        : ""
                                },
                                set: { newValue in
                                    if draft.episodes.indices.contains(index),
                                       let number = Int(newValue) {
                                        draft.episodes[index].episodeNumber = number
                                    }
                                }
                            ),
                            keyboard: .numberPad
                        )
                        .frame(width: 110)
                        AdminTextField(label: "Episode Title", text: $draft.episodes[index].title)
                    }
                    AdminTextField(label: "Video Link (YouTube or MP4 URL)", text: $draft.episodes[index].videoUrl, keyboard: .URL, autocapitalization: .never)
                    HStack(alignment: .top, spacing: 10) {
                        AdminTextField(label: "Duration", text: $draft.episodes[index].duration, placeholder: "e.g. 12:30")
                        AdminTextField(label: "Notes URL", text: $draft.episodes[index].notesUrl, keyboard: .URL, autocapitalization: .never)
                    }
                    AdminTextEditor(label: "Description", text: $draft.episodes[index].description, minHeight: 50)
                    Toggle("Free Preview", isOn: $draft.episodes[index].isFree)
                        .font(.subheadline)
                }
                .padding(12)
                .background(AppTheme.surfaceVariant.opacity(0.5))
                .clipShape(RoundedRectangle(cornerRadius: 12))
            }

            Button {
                var episode = CourseEpisode()
                episode.id = StoreRepository.adminNewId("ep_")
                episode.episodeNumber = draft.episodes.count + 1
                draft.episodes.append(episode)
            } label: {
                Label("Add Episode", systemImage: "plus.circle.fill")
                    .font(.subheadline.bold())
            }
        }
    }

    private func renumberEpisodes() {
        for index in draft.episodes.indices {
            draft.episodes[index].episodeNumber = index + 1
        }
    }

    private func save() {
        var course = draft
        course.title = course.title.trimmingCharacters(in: .whitespaces)
        course.isComingSoon = courseType == "Coming Soon"
        if courseType == "Free" {
            course.price = 0
            course.originalPrice = 0
            course.discountPercent = 0
        } else {
            course.price = Double(priceText) ?? 0
            course.originalPrice = Double(originalPriceText) ?? 0
            course.discountPercent = Int(discountText) ?? 0
        }
        if let match = repository.courseCategories.first(where: { $0.name == course.categoryName }) {
            course.categoryId = match.id
        }
        isSaving = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminSaveCourse(course, notifyUsers: notifyUsers)
                dismiss()
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}

// MARK: - Apps & Software list

struct AdminAppsView: View {
    @EnvironmentObject private var repository: StoreRepository

    private enum Filter: String, CaseIterable {
        case all = "ALL"
        case app = "APP"
        case software = "SOFTWARE"
    }

    @State private var filter: Filter = .all
    @State private var search = ""
    @State private var editingApp: StoreApp? = nil
    @State private var addAsSoftware: Bool? = nil
    @State private var deleteApp: StoreApp? = nil
    @State private var errorMessage: String? = nil

    private var newAppDraft: StoreApp {
        var app = StoreApp()
        app.isSoftware = addAsSoftware ?? false
        return app
    }

    private var filtered: [StoreApp] {
        repository.storeApps.filter { app in
            let matchesFilter: Bool
            switch filter {
            case .all: matchesFilter = true
            case .app: matchesFilter = !app.isSoftware
            case .software: matchesFilter = app.isSoftware
            }
            return matchesFilter
                && (search.isEmpty || app.title.localizedCaseInsensitiveContains(search))
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                Picker("Filter", selection: $filter) {
                    ForEach(Filter.allCases, id: \.self) { item in
                        Text(item.rawValue).tag(item)
                    }
                }
                .pickerStyle(.segmented)

                TextField("Search app or software by title...", text: $search)
                    .textFieldStyle(.roundedBorder)

                HStack(spacing: 10) {
                    Button {
                        addAsSoftware = false
                    } label: {
                        Label("+ App", systemImage: "plus")
                            .font(.subheadline.bold())
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(AppTheme.brandPrimary)
                    Button {
                        addAsSoftware = true
                    } label: {
                        Label("+ Software", systemImage: "plus")
                            .font(.subheadline.bold())
                            .frame(maxWidth: .infinity)
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(AppTheme.brandPurple)
                }

                if filtered.isEmpty {
                    AdminEmptyState(message: "No apps or software yet.", systemImage: "square.grid.2x2")
                }

                ForEach(filtered) { app in
                    AdminCard {
                        HStack(spacing: 12) {
                            AdminThumb(urlString: app.logo, width: 56, height: 56, systemImage: "app")
                            VStack(alignment: .leading, spacing: 3) {
                                Text(app.title)
                                    .font(.subheadline.bold())
                                    .foregroundColor(AppTheme.textPrimary)
                                Text("\(app.category) • v\(app.version) • \(app.size) • \(app.downloadsCount) downloads")
                                    .font(.caption)
                                    .foregroundColor(AppTheme.textSecondary)
                                HStack(spacing: 6) {
                                    AdminStatusChip(
                                        text: app.isSoftware ? "SOFTWARE" : "APP",
                                        color: app.isSoftware ? AppTheme.brandPurple : AppTheme.brandPrimary
                                    )
                                    if app.isFree || app.price <= 0 {
                                        AdminStatusChip(text: "FREE", color: AppTheme.accentSuccess)
                                    } else {
                                        Text(AdminFormat.rupees(app.price))
                                            .font(.subheadline.bold())
                                            .foregroundColor(AppTheme.brandPrimary)
                                        if app.effectiveDiscountPercent > 0 {
                                            AdminStatusChip(text: "\(app.effectiveDiscountPercent)% OFF", color: AppTheme.accentSuccess)
                                        }
                                    }
                                }
                            }
                            Spacer()
                        }
                        HStack {
                            Button {
                                editingApp = app
                            } label: {
                                Label("Edit", systemImage: "pencil")
                            }
                            .buttonStyle(.bordered)
                            Button(role: .destructive) {
                                deleteApp = app
                            } label: {
                                Label("Delete", systemImage: "trash")
                            }
                            .buttonStyle(.bordered)
                            Spacer()
                        }
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .refreshable { await repository.refresh() }
        .sheet(item: $editingApp) { app in
            AdminAppFormView(app: app)
        }
        .sheet(isPresented: Binding(
            get: { addAsSoftware != nil },
            set: { if !$0 { addAsSoftware = nil } }
        )) {
            AdminAppFormView(app: newAppDraft)
        }
        .confirmationDialog(
            "Delete App",
            isPresented: Binding(get: { deleteApp != nil }, set: { if !$0 { deleteApp = nil } }),
            presenting: deleteApp
        ) { app in
            Button("Delete", role: .destructive) {
                Task {
                    do {
                        try await repository.adminDeleteStoreApp(app.id)
                    } catch {
                        errorMessage = error.localizedDescription
                    }
                    deleteApp = nil
                }
            }
            Button("Cancel", role: .cancel) { deleteApp = nil }
        } message: { app in
            Text("Are you sure you want to delete '\(app.title)'? This action cannot be undone.")
        }
    }
}

// MARK: - App/Software add/edit form

struct AdminAppFormView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss

    @State private var draft: StoreApp
    @State private var priceText: String
    @State private var originalPriceText: String
    @State private var discountText: String
    @State private var screenshots: [String]
    @State private var notifyUsers = false
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    init(app: StoreApp) {
        _draft = State(initialValue: app)
        _priceText = State(initialValue: app.price > 0 ? Self.numberText(app.price) : "")
        _originalPriceText = State(initialValue: app.originalPrice > 0 ? Self.numberText(app.originalPrice) : "")
        _discountText = State(initialValue: app.discountPercent > 0 ? "\(app.discountPercent)" : "")
        _screenshots = State(initialValue: app.screenshots.isEmpty ? [""] : app.screenshots)
    }

    private static func numberText(_ value: Double) -> String {
        value == value.rounded() ? "\(Int64(value))" : "\(value)"
    }

    private var isNew: Bool { draft.id.isEmpty }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if let errorMessage { AdminErrorBanner(message: errorMessage) }

                    AdminCard(title: isNew ? (draft.isSoftware ? "Add Software" : "Add App") : "Edit App / Software") {
                        AdminTextField(label: "App Title *", text: $draft.title)
                        AdminTextField(label: "App Version (e.g. 1.0.0, 2.1.0)", text: $draft.version, autocapitalization: .never)
                        AdminTextField(label: "Category *", text: $draft.category)
                        if !repository.appCategories.isEmpty {
                            ScrollView(.horizontal, showsIndicators: false) {
                                HStack(spacing: 8) {
                                    ForEach(repository.appCategories) { category in
                                        Button(category.name) {
                                            draft.category = category.name
                                        }
                                        .font(.caption.bold())
                                        .padding(.horizontal, 10)
                                        .padding(.vertical, 6)
                                        .background(
                                            draft.category == category.name
                                                ? AppTheme.brandPrimary.opacity(0.2)
                                                : AppTheme.chipBackground
                                        )
                                        .clipShape(Capsule())
                                    }
                                }
                            }
                        }
                        AdminTextField(label: "App Logo URL", text: $draft.logo, keyboard: .URL, autocapitalization: .never)

                        Picker("Type", selection: $draft.isSoftware) {
                            Text("📱 Mobile App (In-App DL)").tag(false)
                            Text("💻 Software (External Browser)").tag(true)
                        }
                        .pickerStyle(.segmented)

                        Picker("Pricing", selection: $draft.isFree) {
                            Text("Free Download").tag(true)
                            Text("Buy / Paid").tag(false)
                        }
                        .pickerStyle(.segmented)

                        if !draft.isFree {
                            HStack(alignment: .top, spacing: 10) {
                                AdminTextField(label: "Selling Price (₹) *", text: $priceText, keyboard: .decimalPad)
                                AdminTextField(label: "% Off (Discount) *", text: $discountText, keyboard: .numberPad)
                            }
                            AdminTextField(label: "Original Price / MRP (₹)", text: $originalPriceText, keyboard: .decimalPad)
                            AdminTextField(label: "Payment QR Code URL *", text: $draft.qrCodeUrl, keyboard: .URL, autocapitalization: .never)
                            AdminTextField(label: "App UPI ID for Payment *", text: $draft.upiId, autocapitalization: .never)
                        }

                        AdminTextField(
                            label: draft.isSoftware
                                ? "Software Download URL (External Browser Link) *"
                                : "Download URL (APK / Direct Link) *",
                            text: $draft.downloadUrl,
                            keyboard: .URL,
                            autocapitalization: .never
                        )
                        AdminTextField(label: "App Size (e.g. 24 MB, 35 MB) *", text: $draft.size)
                        HStack(alignment: .top, spacing: 10) {
                            AdminTextField(label: "Rating", text: $draft.rating, placeholder: "e.g. 4.9", keyboard: .decimalPad)
                            AdminTextField(label: "Downloads Count", text: $draft.downloadsCount, placeholder: "e.g. 10K+")
                        }
                        AdminTextEditor(label: "Description", text: $draft.description)
                    }

                    AdminCard(title: "Screenshots (max 5)") {
                        ForEach(screenshots.indices, id: \.self) { index in
                            HStack {
                                AdminTextField(
                                    label: "Screenshot \(index + 1) URL",
                                    text: $screenshots[index],
                                    keyboard: .URL,
                                    autocapitalization: .never
                                )
                                if screenshots.count > 1 {
                                    Button(role: .destructive) {
                                        screenshots.remove(at: index)
                                    } label: {
                                        Image(systemName: "minus.circle.fill")
                                    }
                                    .padding(.top, 18)
                                }
                            }
                        }
                        if screenshots.count < 5 {
                            Button {
                                screenshots.append("")
                            } label: {
                                Label("Add Screenshot", systemImage: "plus.circle.fill")
                                    .font(.subheadline.bold())
                            }
                        }
                    }

                    AdminCard(title: "Coupon Codes") {
                        AdminTextField(label: "20% Off Coupon Code", text: $draft.coupon20, autocapitalization: .characters)
                        AdminTextField(label: "20% Off Dedicated QR Code URL (Optional)", text: $draft.coupon20Qr, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "50% Off Coupon Code", text: $draft.coupon50, autocapitalization: .characters)
                        AdminTextField(label: "50% Off Dedicated QR Code URL (Optional)", text: $draft.coupon50Qr, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "100% Free Unlock Coupon Code", text: $draft.coupon100, autocapitalization: .characters)
                        AdminTextField(label: "100% Free / Special QR Code URL (Optional)", text: $draft.coupon100Qr, keyboard: .URL, autocapitalization: .never)
                    }

                    if !isNew {
                        Toggle("Notify users about this update", isOn: $notifyUsers)
                            .font(.subheadline)
                    }

                    AdminSaveButton(
                        title: isNew ? "Add" : "Save",
                        isSaving: isSaving,
                        isDisabled: draft.title.trimmingCharacters(in: .whitespaces).isEmpty
                    ) {
                        save()
                    }
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle(isNew ? (draft.isSoftware ? "Add Software" : "Add App") : "Edit")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
        }
    }

    private func save() {
        var app = draft
        app.title = app.title.trimmingCharacters(in: .whitespaces)
        if app.isFree {
            app.price = 0
            app.originalPrice = 0
            app.discountPercent = 0
        } else {
            app.price = Double(priceText) ?? 0
            app.originalPrice = Double(originalPriceText) ?? 0
            app.discountPercent = Int(discountText) ?? 0
        }
        app.screenshots = screenshots
            .map { $0.trimmingCharacters(in: .whitespaces) }
            .filter { !$0.isEmpty }
            .prefix(5)
            .map { $0 }
        isSaving = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminSaveStoreApp(app, notifyUsers: notifyUsers)
                dismiss()
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}
