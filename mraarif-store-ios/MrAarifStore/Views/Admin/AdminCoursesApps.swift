import SwiftUI

// Android CoursesSection + AppsSection aur unke Add/Edit dialogs.
// Dialogs iOS me sheet hain, lekin titles/confirm text/field order Android exact,
// bottom me Cancel text-button + confirm button (AlertDialog jaisa).

// MARK: - Dialog bottom bar (Cancel + confirm)

struct AdminDialogButtons: View {
    let confirmTitle: String
    var isSaving: Bool = false
    var isDisabled: Bool = false
    let onCancel: () -> Void
    let onConfirm: () -> Void

    var body: some View {
        HStack(spacing: 12) {
            Spacer()
            Button("Cancel", action: onCancel)
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(AppTheme.brandPrimary)
                .disabled(isSaving)
            Button(action: onConfirm) {
                HStack(spacing: 6) {
                    if isSaving { ProgressView().tint(.white) }
                    Text(confirmTitle)
                        .font(.system(size: 14, weight: .bold))
                        .foregroundColor(.white)
                }
                .padding(.horizontal, 18)
                .frame(height: 44)
                .background(AppTheme.brandPrimary.opacity(isDisabled ? 0.45 : 1))
                .clipShape(RoundedRectangle(cornerRadius: 12))
            }
            .buttonStyle(.plain)
            .disabled(isSaving || isDisabled)
        }
    }
}

// MARK: - Courses list

struct AdminCoursesView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var search = ""
    @State private var editingCourse: Course? = nil
    @State private var showAddCourse = false
    @State private var episodesCourse: Course? = nil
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
                    Text("All Courses (\(repository.courses.count))")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                    Spacer()
                    Button { showAddCourse = true } label: {
                        HStack(spacing: 4) {
                            Image(systemName: "plus")
                                .font(.system(size: 13, weight: .bold))
                            Text("Add Course")
                                .font(.system(size: 13, weight: .bold))
                        }
                        .foregroundColor(.white)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 10)
                        .background(AppTheme.brandPrimary)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    .buttonStyle(.plain)
                }

                if repository.courses.count > 2 {
                    AdminSearchField(
                        placeholder: "Search course by title or category...",
                        text: $search
                    )
                }

                if filtered.isEmpty {
                    AdminEmptyState(
                        message: search.isEmpty
                            ? "No courses created yet. Tap '+ Add Course' to publish one."
                            : "No courses matching '\(search)'"
                    )
                }

                ForEach(filtered) { course in
                    AdminCard(padding: 12) {
                        HStack(spacing: 12) {
                            AdminThumb(
                                urlString: course.bannerUrl,
                                width: 60,
                                height: 60,
                                systemImage: "graduationcap.fill",
                                cornerRadius: 12
                            )
                            VStack(alignment: .leading, spacing: 3) {
                                Text(course.title)
                                    .font(.system(size: 15, weight: .bold))
                                    .foregroundColor(AdminPalette.textMain)
                                    .lineLimit(1)
                                Text(course.categoryName.isEmpty ? "General" : course.categoryName)
                                    .font(.system(size: 12, weight: .medium))
                                    .foregroundColor(Color(hex: 0x6B7280))
                                HStack(spacing: 6) {
                                    if course.isComingSoon {
                                        AdminBadge(text: "COMING SOON", bg: AdminPalette.amberBg, fg: AdminPalette.amberText)
                                    } else if course.isFree {
                                        AdminBadge(text: "FREE COURSE", bg: AdminPalette.greenBg, fg: AdminPalette.greenButton)
                                    } else {
                                        Text(AdminFormat.rupeesInt(course.price))
                                            .font(.system(size: 13, weight: .bold))
                                            .foregroundColor(AppTheme.brandPrimary)
                                        if course.effectiveDiscountPercent > 0 {
                                            AdminBadge(
                                                text: "\(course.effectiveDiscountPercent)% OFF",
                                                bg: AdminPalette.greenBg,
                                                fg: AdminPalette.greenButton,
                                                radius: 4,
                                                fontSize: 10
                                            )
                                        }
                                    }
                                }
                                Button { episodesCourse = course } label: {
                                    HStack(spacing: 4) {
                                        Image(systemName: "play.rectangle.fill")
                                            .font(.system(size: 11, weight: .bold))
                                        Text("Episode (\(course.episodes.count)) +")
                                            .font(.system(size: 11, weight: .bold))
                                    }
                                    .foregroundColor(AppTheme.brandPrimary)
                                    .padding(.horizontal, 10)
                                    .padding(.vertical, 5)
                                    .background(Color(hex: 0xECEBFF))
                                    .clipShape(Capsule())
                                }
                                .buttonStyle(.plain)
                            }
                            Spacer()
                            VStack(spacing: 2) {
                                AdminIconButton(systemImage: "pencil", color: AppTheme.brandPrimary) {
                                    editingCourse = course
                                }
                                AdminIconButton(systemImage: "trash", color: AppTheme.accentCoral) {
                                    deleteCourse(course)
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
        .sheet(isPresented: $showAddCourse) {
            AdminCourseFormView(course: Course())
        }
        .sheet(item: $editingCourse) { course in
            AdminCourseFormView(course: course)
        }
        .sheet(item: $episodesCourse) { course in
            AdminManageEpisodesView(course: course)
        }
    }

    private func deleteCourse(_ course: Course) {
        errorMessage = nil
        Task {
            do {
                try await repository.adminDeleteCourse(course.id)
            } catch {
                errorMessage = error.localizedDescription
            }
        }
    }
}

// MARK: - Course add/edit form

struct AdminCourseFormView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss

    @State private var draft: Course
    @State private var courseType: String
    @State private var priceText: String
    @State private var originalPriceText: String
    @State private var discountText: String
    @State private var notifyUsers: Bool
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    init(course: Course) {
        _draft = State(initialValue: course)
        let isNew = course.id.isEmpty
        _courseType = State(initialValue: course.isComingSoon ? "Coming Soon" : (course.price <= 0 && !isNew ? "Free" : "Paid"))
        // Android defaults (naya course): price 499, MRP 999, discount 50
        _priceText = State(initialValue: course.price > 0 ? Self.numberText(course.price) : (isNew ? "499" : ""))
        _originalPriceText = State(initialValue: course.originalPrice > 0 ? Self.numberText(course.originalPrice) : (isNew ? "999" : ""))
        _discountText = State(initialValue: course.discountPercent > 0 ? "\(course.discountPercent)" : (isNew ? "50" : ""))
        _notifyUsers = State(initialValue: isNew)
    }

    private static func numberText(_ value: Double) -> String {
        value == value.rounded() ? "\(Int64(value))" : "\(value)"
    }

    private var isNew: Bool { draft.id.isEmpty }

    private var confirmTitle: String {
        if !isNew { return "Save Changes" }
        switch courseType {
        case "Free": return "Publish Free Course"
        case "Coming Soon": return "Publish (Coming Soon)"
        default: return "Publish Course"
        }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if let errorMessage { AdminErrorBanner(message: errorMessage) }

                    AdminCard {
                        AdminTextField(label: "Course Title", text: $draft.title)

                        Text("Course Type & Pricing *")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(AppTheme.textSecondary)
                        HStack(spacing: 8) {
                            typeBox("Free", icon: "gift.fill", color: AdminPalette.revenueGreen)
                            typeBox("Paid", icon: "indianrupeesign.circle.fill", color: AppTheme.brandPrimary)
                            typeBox("Coming Soon", icon: "clock.fill", color: AdminPalette.courseAmber)
                        }

                        categoryField

                        if courseType != "Free" {
                            HStack(alignment: .top, spacing: 10) {
                                AdminTextField(label: "Selling Price (₹) *", text: $priceText, placeholder: "e.g. 499", keyboard: .decimalPad)
                                AdminTextField(label: "% Off (Discount)", text: $discountText, placeholder: "e.g. 50", keyboard: .numberPad)
                            }
                            AdminTextField(label: "Original Price / MRP (₹)", text: $originalPriceText, placeholder: "e.g. 999", keyboard: .decimalPad)
                            pricePreview
                        }

                        AdminTextEditor(label: "Description", text: $draft.description)
                        AdminTextField(label: "Cover Image URL", text: $draft.bannerUrl, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(
                            label: isNew ? "Course Video / Ep. 1 Link (YouTube or MP4)" : "Course Video / Intro URL",
                            text: $draft.videoUrl,
                            placeholder: "Plays directly inside app without external redirect",
                            keyboard: .URL,
                            autocapitalization: .never
                        )
                        Text("💡 You can add unlimited episodes (Episode 1 to 10+) to this course anytime from the Episodes button.")
                            .font(.system(size: 11))
                            .foregroundColor(AppTheme.textSecondary)
                        AdminTextField(label: "Notes Link (PDF / Drive)", text: $draft.notesUrl, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(
                            label: isNew ? "Course-Specific QR Code URL (Optional)" : "Course QR Code URL (Optional)",
                            text: $draft.qrUrl,
                            placeholder: "Leave empty to use global QR",
                            keyboard: .URL,
                            autocapitalization: .never
                        )
                        AdminTextField(
                            label: isNew ? "Course-Specific UPI ID (Optional)" : "Course UPI ID (Optional)",
                            text: $draft.upiId,
                            placeholder: "Leave empty to use global UPI",
                            autocapitalization: .never
                        )

                        Divider()

                        VStack(alignment: .leading, spacing: 2) {
                            Text("🎟️ Discount Coupon Codes (Optional)")
                                .font(.system(size: 13, weight: .bold))
                                .foregroundColor(AppTheme.brandPrimary)
                            Text("Create 3 specific coupons: 20% off, 50% off, and 100% free unlock")
                                .font(.system(size: 11))
                                .foregroundColor(AppTheme.textSecondary)
                        }
                        AdminTextField(label: "20% Off Coupon Code", text: $draft.coupon20, placeholder: "e.g. SAVE20", autocapitalization: .characters)
                        AdminTextField(label: "20% Off Dedicated QR Code URL (Optional)", text: $draft.coupon20Qr, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "50% Off Coupon Code", text: $draft.coupon50, placeholder: "e.g. HALF50", autocapitalization: .characters)
                        AdminTextField(label: "50% Off Dedicated QR Code URL (Optional)", text: $draft.coupon50Qr, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "100% Free Unlock Coupon Code", text: $draft.coupon100, placeholder: "e.g. FREE100", autocapitalization: .characters)
                        AdminTextField(label: "100% Free / Special QR Code URL (Optional)", text: $draft.coupon100Qr, keyboard: .URL, autocapitalization: .never)

                        Divider()

                        Toggle(isOn: $notifyUsers) {
                            VStack(alignment: .leading, spacing: 1) {
                                Text("Notify All Users")
                                    .font(.system(size: 13, weight: .bold))
                                    .foregroundColor(AppTheme.textPrimary)
                                Text(isNew
                                    ? "Send push notification to all users about this course"
                                    : "Send push notification to all users about this update")
                                    .font(.system(size: 11))
                                    .foregroundColor(AppTheme.textSecondary)
                            }
                        }
                        .tint(AppTheme.brandPrimary)
                    }

                    AdminDialogButtons(
                        confirmTitle: confirmTitle,
                        isSaving: isSaving,
                        isDisabled: draft.title.trimmingCharacters(in: .whitespaces).isEmpty,
                        onCancel: { dismiss() },
                        onConfirm: { save() }
                    )
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle(isNew ? "Add New Course" : "Edit Course Details")
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private func typeBox(_ type: String, icon: String, color: Color) -> some View {
        let selected = courseType == type
        return Button { courseType = type } label: {
            VStack(spacing: 5) {
                Image(systemName: icon)
                    .font(.system(size: 18, weight: .bold))
                Text(type)
                    .font(.system(size: 12, weight: .bold))
                    .lineLimit(1)
                    .minimumScaleFactor(0.8)
            }
            .foregroundColor(selected ? .white : AdminPalette.textSlate)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 12)
            .background(selected ? color : AdminPalette.slateBg)
            .clipShape(RoundedRectangle(cornerRadius: 12))
        }
        .buttonStyle(.plain)
    }

    @ViewBuilder
    private var categoryField: some View {
        if repository.courseCategories.isEmpty {
            AdminTextField(label: "Category", text: $draft.categoryName)
        } else {
            VStack(alignment: .leading, spacing: 3) {
                Text("Category")
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(AppTheme.textSecondary)
                Menu {
                    ForEach(repository.courseCategories) { category in
                        Button(category.name) {
                            draft.categoryName = category.name
                            draft.categoryId = category.id
                        }
                    }
                } label: {
                    HStack {
                        Text(draft.categoryName.isEmpty ? "Select Category" : draft.categoryName)
                            .font(.system(size: 14))
                            .foregroundColor(draft.categoryName.isEmpty ? AppTheme.textMuted : AppTheme.textPrimary)
                        Spacer()
                        Image(systemName: "chevron.up.chevron.down")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(AppTheme.textMuted)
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
            }
        }
    }

    private var pricePreview: some View {
        let selling = Double(priceText) ?? 0
        let original = Double(originalPriceText) ?? 0
        let discount = Int(discountText) ?? 0
        return VStack(alignment: .leading, spacing: 3) {
            Text("Student will see:")
                .font(.system(size: 11))
                .foregroundColor(Color(hex: 0x166534))
            HStack(spacing: 8) {
                Text(AdminFormat.rupeesInt(selling))
                    .font(.system(size: 14, weight: .bold))
                    .foregroundColor(Color(hex: 0x14532D))
                if original > selling {
                    Text(AdminFormat.rupeesInt(original))
                        .font(.system(size: 13))
                        .foregroundColor(AdminPalette.textSlate)
                        .strikethrough()
                }
                if discount > 0 {
                    AdminBadge(text: "\(discount)% OFF", bg: AdminPalette.greenButton, fg: .white, radius: 4, fontSize: 10)
                }
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(12)
        .background(Color(hex: 0xF0FDF4))
        .clipShape(RoundedRectangle(cornerRadius: 12))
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

// MARK: - Manage Episodes (Android alag dialog)

struct AdminManageEpisodesView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss

    @State private var course: Course
    @State private var showAddForm = false
    @State private var search = ""
    @State private var editingEpisode: CourseEpisode? = nil
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    // New episode form
    @State private var newTitle = ""
    @State private var newVideoUrl = ""
    @State private var newDuration = ""
    @State private var newNotesUrl = ""
    @State private var newIsFree = false

    init(course: Course) {
        _course = State(initialValue: course)
    }

    private var filteredEpisodes: [CourseEpisode] {
        course.episodes.filter {
            search.isEmpty
                || $0.title.localizedCaseInsensitiveContains(search)
                || "\($0.episodeNumber)".contains(search)
        }
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 14) {
                    if let errorMessage { AdminErrorBanner(message: errorMessage) }

                    HStack {
                        Text("Episodes (\(course.episodes.count))")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(AdminPalette.textMain)
                        Spacer()
                        Button { showAddForm.toggle() } label: {
                            HStack(spacing: 4) {
                                Image(systemName: showAddForm ? "xmark" : "plus")
                                    .font(.system(size: 12, weight: .bold))
                                Text(showAddForm ? "Close Form" : "Add Episode")
                                    .font(.system(size: 13, weight: .bold))
                            }
                            .foregroundColor(.white)
                            .padding(.horizontal, 14)
                            .padding(.vertical, 9)
                            .background(AppTheme.brandPrimary)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                        }
                        .buttonStyle(.plain)
                    }

                    if showAddForm {
                        AdminCard(title: "New Episode Details") {
                            AdminTextField(
                                label: "Episode Title",
                                text: $newTitle,
                                placeholder: "e.g. Episode \(course.episodes.count + 1): Foundations"
                            )
                            AdminTextField(
                                label: "Video Link (YouTube or Video URL)",
                                text: $newVideoUrl,
                                placeholder: "e.g. https://www.youtube.com/watch?v=...",
                                keyboard: .URL,
                                autocapitalization: .never
                            )
                            HStack(alignment: .top, spacing: 10) {
                                AdminTextField(label: "Duration", text: $newDuration, placeholder: "15:30")
                                AdminTextField(label: "Notes URL", text: $newNotesUrl, placeholder: "PDF / Drive Link", keyboard: .URL, autocapitalization: .never)
                            }
                            Toggle(isOn: $newIsFree) {
                                VStack(alignment: .leading, spacing: 1) {
                                    Text(newIsFree ? "Free Preview Episode" : "Paid Episode (Course Purchase Required)")
                                        .font(.system(size: 13, weight: .bold))
                                        .foregroundColor(AppTheme.textPrimary)
                                    Text(newIsFree
                                        ? "Any student can watch without buying course"
                                        : "Students must purchase course to unlock")
                                        .font(.system(size: 11))
                                        .foregroundColor(AppTheme.textSecondary)
                                }
                            }
                            .tint(AppTheme.brandPrimary)
                            AdminSaveButton(
                                title: "Publish Episode to Course",
                                isSaving: isSaving,
                                isDisabled: newTitle.trimmingCharacters(in: .whitespaces).isEmpty
                            ) {
                                publishEpisode()
                            }
                        }
                    }

                    AdminSearchField(
                        placeholder: "Search episode (e.g. 10 or Title)...",
                        text: $search
                    )

                    if filteredEpisodes.isEmpty {
                        AdminEmptyState(
                            message: search.isEmpty
                                ? "No episodes added yet. Tap '+ Add Episode' above."
                                : "No episodes found matching '\(search)'"
                        )
                    }

                    ForEach(filteredEpisodes) { episode in
                        AdminCard(padding: 12) {
                            HStack(spacing: 10) {
                                VStack(alignment: .leading, spacing: 3) {
                                    Text("Ep. \(episode.episodeNumber): \(episode.title)")
                                        .font(.system(size: 14, weight: .bold))
                                        .foregroundColor(AdminPalette.textMain)
                                        .lineLimit(1)
                                    HStack(spacing: 6) {
                                        AdminBadge(
                                            text: episode.isFree ? "FREE" : "PAID",
                                            bg: episode.isFree ? AdminPalette.greenBg : AdminPalette.amberBg,
                                            fg: episode.isFree ? AdminPalette.greenButton : AdminPalette.amberText,
                                            radius: 4,
                                            fontSize: 10
                                        )
                                        Text(episode.duration.isEmpty ? "Video attached" : "Duration: \(episode.duration)")
                                            .font(.system(size: 11))
                                            .foregroundColor(AdminPalette.textSlate)
                                    }
                                }
                                Spacer()
                                AdminIconButton(systemImage: "pencil", color: AppTheme.brandPrimary) {
                                    editingEpisode = episode
                                }
                                AdminIconButton(systemImage: "trash", color: AppTheme.accentCoral) {
                                    deleteEpisode(episode)
                                }
                            }
                        }
                    }

                    HStack {
                        Spacer()
                        Button("Done") { dismiss() }
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(.white)
                            .padding(.horizontal, 22)
                            .frame(height: 44)
                            .background(AppTheme.brandPrimary)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                            .buttonStyle(.plain)
                    }
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle("Manage Episodes")
            .navigationBarTitleDisplayMode(.inline)
            .sheet(item: $editingEpisode) { episode in
                AdminEditEpisodeView(episode: episode) { updated in
                    if let index = course.episodes.firstIndex(where: { $0.id == updated.id }) {
                        course.episodes[index] = updated
                        course.episodes.sort { $0.episodeNumber < $1.episodeNumber }
                        persist()
                    }
                }
            }
        }
    }

    private func publishEpisode() {
        var episode = CourseEpisode()
        episode.id = StoreRepository.adminNewId("ep_")
        episode.episodeNumber = (course.episodes.map(\.episodeNumber).max() ?? 0) + 1
        episode.title = newTitle.trimmingCharacters(in: .whitespaces)
        episode.videoUrl = newVideoUrl.trimmingCharacters(in: .whitespaces)
        episode.duration = newDuration.trimmingCharacters(in: .whitespaces)
        episode.notesUrl = newNotesUrl.trimmingCharacters(in: .whitespaces)
        episode.isFree = newIsFree
        course.episodes.append(episode)
        newTitle = ""
        newVideoUrl = ""
        newDuration = ""
        newNotesUrl = ""
        newIsFree = false
        showAddForm = false
        persist()
    }

    private func deleteEpisode(_ episode: CourseEpisode) {
        course.episodes.removeAll { $0.id == episode.id }
        persist()
    }

    private func persist() {
        isSaving = true
        errorMessage = nil
        let toSave = course
        Task {
            do {
                try await repository.adminSaveCourse(toSave, notifyUsers: false)
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}

struct AdminEditEpisodeView: View {
    @Environment(\.dismiss) private var dismiss

    @State private var draft: CourseEpisode
    @State private var numberText: String
    let onSave: (CourseEpisode) -> Void

    init(episode: CourseEpisode, onSave: @escaping (CourseEpisode) -> Void) {
        _draft = State(initialValue: episode)
        _numberText = State(initialValue: "\(episode.episodeNumber)")
        self.onSave = onSave
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    AdminCard {
                        AdminTextField(label: "Episode Number", text: $numberText, keyboard: .numberPad)
                        AdminTextField(label: "Episode Title", text: $draft.title)
                        AdminTextField(label: "Video Link (YouTube or MP4 URL)", text: $draft.videoUrl, keyboard: .URL, autocapitalization: .never)
                        HStack(alignment: .top, spacing: 10) {
                            AdminTextField(label: "Duration", text: $draft.duration, placeholder: "15:30")
                            AdminTextField(label: "Notes URL", text: $draft.notesUrl, keyboard: .URL, autocapitalization: .never)
                        }
                        Toggle(isOn: $draft.isFree) {
                            VStack(alignment: .leading, spacing: 1) {
                                Text(draft.isFree ? "Free Preview Episode" : "Paid Episode (Locked)")
                                    .font(.system(size: 13, weight: .bold))
                                    .foregroundColor(AppTheme.textPrimary)
                                Text(draft.isFree
                                    ? "Any student can watch without buying course"
                                    : "Students must purchase course to unlock")
                                    .font(.system(size: 11))
                                    .foregroundColor(AppTheme.textSecondary)
                            }
                        }
                        .tint(AppTheme.brandPrimary)
                    }

                    AdminDialogButtons(
                        confirmTitle: "Save Episode",
                        onCancel: { dismiss() },
                        onConfirm: {
                            var updated = draft
                            updated.episodeNumber = Int(numberText) ?? draft.episodeNumber
                            onSave(updated)
                            dismiss()
                        }
                    )
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle("Edit Episode")
            .navigationBarTitleDisplayMode(.inline)
        }
    }
}

// MARK: - Apps & Software list

struct AdminAppsView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var categoryFilter = "ALL"
    @State private var search = ""
    @State private var editingApp: StoreApp? = nil
    @State private var addAsSoftware: Bool? = nil
    @State private var errorMessage: String? = nil

    private var categoryOptions: [String] {
        var names = repository.appCategories.map(\.name)
        for app in repository.storeApps where !names.contains(app.category) {
            names.append(app.category)
        }
        return ["ALL"] + names
    }

    private var filtered: [StoreApp] {
        repository.storeApps.filter { app in
            (categoryFilter == "ALL" || app.category == categoryFilter)
                && (search.isEmpty
                    || app.title.localizedCaseInsensitiveContains(search)
                    || app.description.localizedCaseInsensitiveContains(search))
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                AdminCard {
                    Text("Apps & Software (\(repository.storeApps.count))")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                    Text("Manage APKs, software tools & links")
                        .font(.system(size: 12))
                        .foregroundColor(AdminPalette.textSlate)
                    HStack(spacing: 10) {
                        addButton("+ App", color: AppTheme.brandPrimary) { addAsSoftware = false }
                        addButton("+ Software", color: AdminPalette.quickSoftware) { addAsSoftware = true }
                    }
                }

                AdminSearchField(
                    placeholder: "Search apps by name, tech or description...",
                    text: $search
                )

                AdminFilterPills(options: categoryOptions, selection: $categoryFilter)

                if filtered.isEmpty {
                    VStack(spacing: 8) {
                        Image(systemName: "square.grid.2x2.fill")
                            .font(.system(size: 54))
                            .foregroundColor(Color(hex: 0xAAAAAA))
                        Text(repository.storeApps.isEmpty ? "No apps in catalog yet" : "No matching apps found")
                            .font(.system(size: 16, weight: .bold))
                            .foregroundColor(AdminPalette.textMain)
                        Text("Tap 'Add App' above to add your first app or APK package.")
                            .font(.system(size: 12))
                            .foregroundColor(AdminPalette.textSlate)
                            .multilineTextAlignment(.center)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 32)
                }

                ForEach(filtered) { app in
                    AdminCard {
                        HStack(alignment: .top, spacing: 12) {
                            AdminThumb(
                                urlString: app.logo,
                                width: 60,
                                height: 60,
                                systemImage: "square.grid.2x2.fill",
                                cornerRadius: 14,
                                placeholderBg: AppTheme.brandPrimary,
                                placeholderColor: .white
                            )
                            VStack(alignment: .leading, spacing: 4) {
                                HStack(spacing: 6) {
                                    Text(app.title)
                                        .font(.system(size: 16, weight: .bold))
                                        .foregroundColor(AdminPalette.textMain)
                                        .lineLimit(1)
                                    if app.isFree || app.price <= 0 {
                                        AdminBadge(text: "FREE", bg: Color(hex: 0xE8F5E9), fg: Color(hex: 0x2E7D32), radius: 8)
                                    } else {
                                        AdminBadge(text: AdminFormat.rupeesInt(app.price), bg: AdminPalette.violetBg, fg: AppTheme.brandPrimary, radius: 8)
                                    }
                                    if app.isSoftware {
                                        AdminBadge(text: "💻 Software", bg: Color(hex: 0xE0F2FE), fg: Color(hex: 0x0369A1), radius: 8)
                                    }
                                }
                                HStack(spacing: 4) {
                                    Text(app.category)
                                        .font(.system(size: 12, weight: .semibold))
                                        .foregroundColor(AdminPalette.textSlate)
                                    Text("•")
                                        .foregroundColor(AdminPalette.textSlate)
                                    Text("★ \(app.rating)")
                                        .font(.system(size: 12, weight: .bold))
                                        .foregroundColor(AdminPalette.courseAmber)
                                    Text("•")
                                        .foregroundColor(AdminPalette.textSlate)
                                    Text("\(app.screenshots.count) Screenshots")
                                        .font(.system(size: 12, weight: .semibold))
                                        .foregroundColor(AppTheme.brandPrimary)
                                }
                                if !app.description.isEmpty {
                                    Text(app.description)
                                        .font(.system(size: 13))
                                        .foregroundColor(AppTheme.textSecondary)
                                        .lineLimit(2)
                                }
                            }
                            Spacer()
                        }

                        Divider()

                        HStack {
                            Text(app.downloadUrl.isEmpty ? "No download URL" : "Download URL ready")
                                .font(.system(size: 11, weight: .semibold))
                                .foregroundColor(app.downloadUrl.isEmpty ? Color(hex: 0xD32F2F) : Color(hex: 0x2E7D32))
                            Spacer()
                            Button { editingApp = app } label: {
                                HStack(spacing: 4) {
                                    Image(systemName: "pencil")
                                        .font(.system(size: 12, weight: .bold))
                                    Text("Edit")
                                        .font(.system(size: 13, weight: .bold))
                                }
                                .foregroundColor(AppTheme.brandPrimary)
                                .padding(.horizontal, 14)
                                .padding(.vertical, 8)
                                .background(AppTheme.cardBackground)
                                .clipShape(RoundedRectangle(cornerRadius: 10))
                                .overlay(
                                    RoundedRectangle(cornerRadius: 10)
                                        .stroke(AppTheme.brandPrimary, lineWidth: 1)
                                )
                            }
                            .buttonStyle(.plain)

                            Button { deleteApp(app) } label: {
                                Image(systemName: "trash")
                                    .font(.system(size: 14, weight: .bold))
                                    .foregroundColor(.white)
                                    .frame(width: 38, height: 34)
                                    .background(AppTheme.accentCoral)
                                    .clipShape(RoundedRectangle(cornerRadius: 10))
                            }
                            .buttonStyle(.plain)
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
    }

    private var newAppDraft: StoreApp {
        var app = StoreApp()
        app.isSoftware = addAsSoftware ?? false
        if app.isSoftware { app.category = "Software" }
        return app
    }

    private func addButton(_ title: String, color: Color, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            HStack(spacing: 4) {
                Image(systemName: "plus")
                    .font(.system(size: 13, weight: .bold))
                Text(title)
                    .font(.system(size: 13, weight: .bold))
            }
            .foregroundColor(.white)
            .frame(maxWidth: .infinity)
            .padding(.vertical, 10)
            .background(color)
            .clipShape(RoundedRectangle(cornerRadius: 12))
        }
        .buttonStyle(.plain)
    }

    private func deleteApp(_ app: StoreApp) {
        errorMessage = nil
        Task {
            do {
                try await repository.adminDeleteStoreApp(app.id)
            } catch {
                errorMessage = error.localizedDescription
            }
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
        var initial = app
        let isNew = app.id.isEmpty
        if isNew {
            // Android defaults: size 31 MB, version 1.0.0, category Tools/Software
            initial.size = "31 MB"
            initial.version = "1.0.0"
            if initial.category.isEmpty || initial.category == "Tools" {
                initial.category = initial.isSoftware ? "Software" : "Tools"
            }
        }
        _draft = State(initialValue: initial)
        _priceText = State(initialValue: app.price > 0 ? Self.numberText(app.price) : (isNew ? "99" : ""))
        _originalPriceText = State(initialValue: app.originalPrice > 0 ? Self.numberText(app.originalPrice) : (isNew ? "199" : ""))
        _discountText = State(initialValue: app.discountPercent > 0 ? "\(app.discountPercent)" : (isNew ? "50" : ""))
        _screenshots = State(initialValue: app.screenshots.isEmpty ? [""] : app.screenshots)
    }

    private static func numberText(_ value: Double) -> String {
        value == value.rounded() ? "\(Int64(value))" : "\(value)"
    }

    private var isNew: Bool { draft.id.isEmpty }

    private var dialogTitle: String {
        if isNew {
            return draft.isSoftware ? "Add New Software" : "Add New App"
        }
        return draft.isSoftware ? "Edit Software" : "Edit App"
    }

    private var categoryChips: [String] {
        var names = repository.appCategories.map(\.name)
        for extra in ["Editing Tools", "Photo & Video", "Social Media", "Productivity", "Utilities", "Tools"]
        where !names.contains(extra) {
            names.append(extra)
        }
        return names
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if let errorMessage { AdminErrorBanner(message: errorMessage) }

                    AdminCard {
                        AdminTextField(label: "App Title *", text: $draft.title, placeholder: "e.g. MrAarif Dev Studio")
                        AdminTextField(label: "App Version (e.g. 1.0.0, 2.1.0)", text: $draft.version, placeholder: "1.0.0", autocapitalization: .never)

                        Text("Tap to Pick App Category (or type below):")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(AppTheme.textSecondary)
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 8) {
                                ForEach(categoryChips, id: \.self) { name in
                                    let selected = draft.category == name
                                    Button { draft.category = name } label: {
                                        Text(name)
                                            .font(.system(size: 12, weight: .bold))
                                            .foregroundColor(selected ? .white : AdminPalette.textSlate)
                                            .padding(.horizontal, 12)
                                            .padding(.vertical, 7)
                                            .background(selected ? AppTheme.brandPrimary : AdminPalette.slateBg)
                                            .clipShape(Capsule())
                                    }
                                    .buttonStyle(.plain)
                                }
                            }
                        }
                        AdminTextField(label: "Category *", text: $draft.category, placeholder: "e.g. Dev Tools, Android Apps, Utilities")

                        AdminTextField(label: "App Logo URL", text: $draft.logo, keyboard: .URL, autocapitalization: .never)
                        if !draft.logo.isEmpty {
                            AdminThumb(urlString: draft.logo, width: 60, height: 60, systemImage: "app", cornerRadius: 14)
                        }

                        Text("Type / Classification *")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(AppTheme.textPrimary)
                        HStack(spacing: 8) {
                            choiceChip("📱 Mobile App (In-App DL)", selected: !draft.isSoftware) {
                                draft.isSoftware = false
                            }
                            choiceChip("💻 Software (External Browser)", selected: draft.isSoftware) {
                                draft.isSoftware = true
                            }
                        }

                        Text("Pricing Type *")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(AppTheme.textPrimary)
                        HStack(spacing: 8) {
                            choiceChip("Free Download", selected: draft.isFree) {
                                draft.isFree = true
                            }
                            choiceChip("Buy / Paid", selected: !draft.isFree) {
                                draft.isFree = false
                            }
                        }

                        if !draft.isFree {
                            HStack(alignment: .top, spacing: 10) {
                                AdminTextField(label: "Selling Price (₹) *", text: $priceText, placeholder: "e.g. 199", keyboard: .decimalPad)
                                AdminTextField(label: "% Off (Discount) *", text: $discountText, placeholder: "e.g. 50", keyboard: .numberPad)
                            }
                            AdminTextField(label: "Original Price / MRP (₹)", text: $originalPriceText, placeholder: "e.g. 399", keyboard: .decimalPad)
                            pricePreview
                            AdminTextField(label: "Payment QR Code URL *", text: $draft.qrCodeUrl, keyboard: .URL, autocapitalization: .never)
                            AdminTextField(label: "App UPI ID for Payment *", text: $draft.upiId, placeholder: "e.g. aarifadmin@okaxis or your-upi@upi", autocapitalization: .never)
                        }

                        Divider()

                        VStack(alignment: .leading, spacing: 2) {
                            Text("🎟️ Discount Coupon Codes (Optional)")
                                .font(.system(size: 13, weight: .bold))
                                .foregroundColor(AppTheme.brandPrimary)
                            Text("Create 3 specific coupons: 20% off, 50% off, and 100% free unlock")
                                .font(.system(size: 11))
                                .foregroundColor(AppTheme.textSecondary)
                        }
                        AdminTextField(label: "20% Off Coupon Code", text: $draft.coupon20, placeholder: "e.g. APP20", autocapitalization: .characters)
                        AdminTextField(label: "20% Off Dedicated QR Code URL (Optional)", text: $draft.coupon20Qr, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "50% Off Coupon Code", text: $draft.coupon50, placeholder: "e.g. APP50", autocapitalization: .characters)
                        AdminTextField(label: "50% Off Dedicated QR Code URL (Optional)", text: $draft.coupon50Qr, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "100% Free Unlock Coupon Code", text: $draft.coupon100, placeholder: "e.g. FREE100", autocapitalization: .characters)
                        AdminTextField(label: "100% Free / Special QR Code URL (Optional)", text: $draft.coupon100Qr, keyboard: .URL, autocapitalization: .never)

                        if !draft.qrCodeUrl.isEmpty {
                            AdminThumb(urlString: draft.qrCodeUrl, width: 140, height: 140, systemImage: "qrcode", cornerRadius: 12)
                        }

                        Divider()

                        AdminTextField(
                            label: draft.isSoftware
                                ? "Software Download URL (External Browser Link) *"
                                : "Download URL (APK / Direct Link) *",
                            text: $draft.downloadUrl,
                            keyboard: .URL,
                            autocapitalization: .never
                        )
                        AdminTextField(label: "App Size (e.g. 24 MB, 35 MB) *", text: $draft.size, placeholder: "e.g. 31 MB")
                        AdminTextEditor(
                            label: "Description",
                            text: $draft.description,
                            placeholder: "Explain features, changelog, tools included..."
                        )

                        Text("Screenshots (URLs) *")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(AppTheme.textPrimary)
                        Text("Provide screenshot URLs showing the app interface:")
                            .font(.system(size: 11))
                            .foregroundColor(AppTheme.textSecondary)
                        ForEach(screenshots.indices, id: \.self) { index in
                            HStack(alignment: .top) {
                                AdminTextField(
                                    label: "Screenshot \(index + 1) URL",
                                    text: $screenshots[index],
                                    keyboard: .URL,
                                    autocapitalization: .never
                                )
                                if screenshots.count > 1 {
                                    AdminIconButton(systemImage: "minus.circle.fill", color: AdminPalette.redIcon) {
                                        screenshots.remove(at: index)
                                    }
                                    .padding(.top, 18)
                                }
                            }
                        }
                        Button { screenshots.append("") } label: {
                            Text("Add + Screenshot")
                                .font(.system(size: 13, weight: .bold))
                                .foregroundColor(AppTheme.brandPrimary)
                        }
                        .buttonStyle(.plain)

                        Divider()

                        Toggle(isOn: $notifyUsers) {
                            VStack(alignment: .leading, spacing: 1) {
                                Text("Notify All Users")
                                    .font(.system(size: 13, weight: .bold))
                                    .foregroundColor(AppTheme.textPrimary)
                                Text("Send push notification to all users about this update")
                                    .font(.system(size: 11))
                                    .foregroundColor(AppTheme.textSecondary)
                            }
                        }
                        .tint(AppTheme.brandPrimary)
                    }

                    AdminDialogButtons(
                        confirmTitle: isNew ? "Add App" : "Update App",
                        isSaving: isSaving,
                        isDisabled: draft.title.trimmingCharacters(in: .whitespaces).isEmpty,
                        onCancel: { dismiss() },
                        onConfirm: { save() }
                    )
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle(dialogTitle)
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private func choiceChip(_ title: String, selected: Bool, action: @escaping () -> Void) -> some View {
        Button(action: action) {
            Text(title)
                .font(.system(size: 12, weight: .bold))
                .foregroundColor(selected ? .white : AdminPalette.textSlate)
                .lineLimit(1)
                .minimumScaleFactor(0.75)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 10)
                .padding(.horizontal, 6)
                .background(selected ? AppTheme.brandPrimary : AdminPalette.slateBg)
                .clipShape(RoundedRectangle(cornerRadius: 12))
        }
        .buttonStyle(.plain)
    }

    private var pricePreview: some View {
        let selling = Double(priceText) ?? 0
        let original = Double(originalPriceText) ?? 0
        let discount = Int(discountText) ?? 0
        return HStack(spacing: 8) {
            Text("Preview: \(AdminFormat.rupeesInt(selling))")
                .font(.system(size: 13, weight: .bold))
                .foregroundColor(Color(hex: 0x14532D))
            if original > selling {
                Text(AdminFormat.rupeesInt(original))
                    .font(.system(size: 13))
                    .foregroundColor(AdminPalette.textSlate)
                    .strikethrough()
            }
            if discount > 0 {
                AdminBadge(text: "\(discount)% OFF", bg: AdminPalette.greenButton, fg: .white, radius: 4, fontSize: 10)
            }
            Spacer()
        }
        .padding(12)
        .background(Color(hex: 0xF0FDF4))
        .clipShape(RoundedRectangle(cornerRadius: 12))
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
