import SwiftUI

// Android CategoriesSection, BannersSection, Highlights (Homepage Customizer ke andar)
// aur Prompt & Posts admin editor (Android me WebView HTML, iOS me native editor).

// MARK: - Categories

struct AdminCategoriesView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var selectedType = "COURSE"
    @State private var listFilter = "All"
    @State private var newCategoryName = ""
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    private var filtered: [Category] {
        repository.categories.filter { category in
            switch listFilter {
            case "Courses": return category.type == "COURSE"
            case "Apps": return category.type == "APP"
            default: return true
            }
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                AdminCard(radius: 18, padding: 18) {
                    Text("Create New Category")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                    Text("Choose Category Target:")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundColor(AdminPalette.textSlate)
                    HStack(spacing: 10) {
                        targetPill(
                            "🎓 Course Category",
                            type: "COURSE",
                            selectedBg: AdminPalette.violetBg,
                            selectedFg: Color(hex: 0x7C3AED)
                        )
                        targetPill(
                            "📱 App Category",
                            type: "APP",
                            selectedBg: AdminPalette.greenBg,
                            selectedFg: AdminPalette.greenButton
                        )
                    }
                    HStack(alignment: .center, spacing: 10) {
                        AdminTextField(
                            label: "",
                            text: $newCategoryName,
                            placeholder: selectedType == "COURSE"
                                ? "e.g. Editing, YouTube, Monetization"
                                : "e.g. Video Tools, Photo, Utilities"
                        )
                        Button("Add") { addCategory() }
                            .font(.system(size: 14, weight: .bold))
                            .foregroundColor(.white)
                            .frame(width: 72, height: 52)
                            .background(
                                AppTheme.brandPrimary.opacity(
                                    newCategoryName.trimmingCharacters(in: .whitespaces).isEmpty ? 0.45 : 1
                                )
                            )
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                            .buttonStyle(.plain)
                            .disabled(isSaving || newCategoryName.trimmingCharacters(in: .whitespaces).isEmpty)
                    }
                }

                HStack {
                    Text("Categories (\(filtered.count))")
                        .font(.system(size: 16, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                    Spacer()
                }
                AdminFilterPills(options: ["All", "Courses", "Apps"], selection: $listFilter)

                ForEach(filtered) { category in
                    AdminCard(radius: 14, padding: 12) {
                        HStack(spacing: 12) {
                            AdminBadge(
                                text: category.type == "APP" ? "📱 APP" : "🎓 COURSE",
                                bg: category.type == "APP" ? AdminPalette.greenBg : AdminPalette.violetBg,
                                fg: category.type == "APP" ? AdminPalette.greenButton : Color(hex: 0x6D28D9),
                                radius: 8,
                                fontSize: 10
                            )
                            Text(category.name)
                                .font(.system(size: 15, weight: .semibold))
                                .foregroundColor(AdminPalette.textMain)
                            Spacer()
                            AdminIconButton(systemImage: "trash", color: AppTheme.accentCoral) {
                                deleteCategory(category)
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

    private func targetPill(_ title: String, type: String, selectedBg: Color, selectedFg: Color) -> some View {
        let selected = selectedType == type
        return Button { selectedType = type } label: {
            Text(title)
                .font(.system(size: 13, weight: .bold))
                .foregroundColor(selected ? selectedFg : AdminPalette.textSlate)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 12)
                .background(selected ? selectedBg : Color(hex: 0xF3F4F6))
                .clipShape(RoundedRectangle(cornerRadius: 12))
                .overlay(
                    RoundedRectangle(cornerRadius: 12)
                        .stroke(selected ? selectedFg : Color.clear, lineWidth: 1)
                )
        }
        .buttonStyle(.plain)
    }

    private func addCategory() {
        let name = newCategoryName.trimmingCharacters(in: .whitespaces)
        guard !name.isEmpty else { return }
        isSaving = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminSaveCategory(Category(name: name, type: selectedType))
                newCategoryName = ""
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }

    private func deleteCategory(_ category: Category) {
        errorMessage = nil
        Task {
            do {
                try await repository.adminDeleteCategory(category.id)
            } catch {
                errorMessage = error.localizedDescription
            }
        }
    }
}

// MARK: - Banners (Promotions)

struct AdminBannersView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var showAddBanner = false
    @State private var errorMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                HStack {
                    Text("Home Banner Slides (\(repository.promotions.count))")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                    Spacer()
                    Button { showAddBanner = true } label: {
                        HStack(spacing: 4) {
                            Image(systemName: "plus")
                                .font(.system(size: 13, weight: .bold))
                            Text("Add Banner")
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

                ForEach(repository.promotions) { banner in
                    AdminCard(padding: 12) {
                        HStack(spacing: 12) {
                            AdminThumb(
                                urlString: banner.img,
                                width: 90,
                                height: 60,
                                systemImage: "photo.on.rectangle",
                                cornerRadius: 10
                            )
                            Text(banner.link.isEmpty ? "No action link" : banner.link)
                                .font(.system(size: 12))
                                .foregroundColor(AppTheme.textSecondary)
                                .lineLimit(2)
                            Spacer()
                            AdminIconButton(systemImage: "trash", color: AppTheme.accentCoral) {
                                deleteBanner(banner)
                            }
                        }
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .refreshable { await repository.refresh() }
        .sheet(isPresented: $showAddBanner) {
            AdminBannerFormView(banner: Promotion())
        }
    }

    private func deleteBanner(_ banner: Promotion) {
        errorMessage = nil
        Task {
            do {
                try await repository.adminDeletePromotion(banner.id)
            } catch {
                errorMessage = error.localizedDescription
            }
        }
    }
}

struct AdminBannerFormView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss

    @State private var draft: Promotion
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    init(banner: Promotion) {
        _draft = State(initialValue: banner)
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if let errorMessage { AdminErrorBanner(message: errorMessage) }
                    AdminCard {
                        AdminTextField(label: "Image URL", text: $draft.img, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "Action Tap Link (Optional)", text: $draft.link, keyboard: .URL, autocapitalization: .never)
                    }
                    AdminDialogButtons(
                        confirmTitle: "Add Banner",
                        isSaving: isSaving,
                        isDisabled: draft.img.trimmingCharacters(in: .whitespaces).isEmpty,
                        onCancel: { dismiss() },
                        onConfirm: { save() }
                    )
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle("Add Promotional Banner")
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private func save() {
        isSaving = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminSavePromotion(draft)
                dismiss()
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}

// MARK: - Highlights / Stories (Homepage Customizer ke andar use hota hai)

struct AdminHighlightsSection: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var showAddHighlight = false
    @State private var errorMessage: String? = nil

    var body: some View {
        AdminCard {
            HStack(alignment: .top) {
                VStack(alignment: .leading, spacing: 2) {
                    Text("Highlights & Stories (\(repository.highlights.count))")
                        .font(.system(size: 17, weight: .bold))
                        .foregroundColor(AppTheme.textPrimary)
                    Text("Single-line story circles on homepage. Admin can add unlimited photo & video highlights.")
                        .font(.system(size: 12))
                        .foregroundColor(AppTheme.textSecondary)
                }
                Spacer()
                Button { showAddHighlight = true } label: {
                    HStack(spacing: 3) {
                        Image(systemName: "plus")
                            .font(.system(size: 11, weight: .bold))
                        Text("Add Story")
                            .font(.system(size: 12, weight: .bold))
                    }
                    .foregroundColor(.white)
                    .padding(.horizontal, 12)
                    .padding(.vertical, 8)
                    .background(AppTheme.brandPrimary)
                    .clipShape(RoundedRectangle(cornerRadius: 10))
                }
                .buttonStyle(.plain)
            }

            if let errorMessage { AdminErrorBanner(message: errorMessage) }

            if repository.highlights.isEmpty {
                Text("No highlight stories added yet. Tap '+ Add Story' to add one.")
                    .font(.system(size: 13))
                    .foregroundColor(AppTheme.textSecondary)
            }

            ForEach(repository.highlights) { highlight in
                HStack(spacing: 12) {
                    AdminThumb(
                        urlString: highlight.thumbnailUrl.isEmpty ? highlight.mediaUrl : highlight.thumbnailUrl,
                        width: 36,
                        height: 36,
                        systemImage: highlight.isVideo ? "play.rectangle" : "photo",
                        cornerRadius: 18
                    )
                    VStack(alignment: .leading, spacing: 1) {
                        Text(highlight.title)
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(AppTheme.textPrimary)
                            .lineLimit(1)
                        Text("\(highlight.isVideo ? "🎬 Video" : "📸 Photo") • \(highlight.viewsCount) views • \(highlight.likesCount) likes")
                            .font(.system(size: 11))
                            .foregroundColor(AppTheme.textSecondary)
                    }
                    Spacer()
                    AdminIconButton(systemImage: "trash", color: AdminPalette.redIcon) {
                        deleteHighlight(highlight)
                    }
                }
                Divider()
            }
        }
        .sheet(isPresented: $showAddHighlight) {
            AdminHighlightFormView(highlight: HighlightItem())
        }
    }

    private func deleteHighlight(_ highlight: HighlightItem) {
        errorMessage = nil
        Task {
            do {
                try await repository.adminDeleteHighlight(highlight.id)
            } catch {
                errorMessage = error.localizedDescription
            }
        }
    }
}

struct AdminHighlightFormView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss

    @State private var draft: HighlightItem
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    init(highlight: HighlightItem) {
        _draft = State(initialValue: highlight)
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if let errorMessage { AdminErrorBanner(message: errorMessage) }
                    AdminCard {
                        Text("Add photos or videos to show in the single-line highlight section like Facebook / Instagram stories.")
                            .font(.system(size: 13))
                            .foregroundColor(AppTheme.textSecondary)

                        Text("Media Type:")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundColor(AppTheme.textPrimary)
                        HStack(spacing: 8) {
                            mediaPill("📸 Photo Story", isVideo: false)
                            mediaPill("🎬 Video Reel", isVideo: true)
                        }

                        AdminTextField(
                            label: "Highlight Title *",
                            text: $draft.title,
                            placeholder: "e.g. Viral Hook Strategy 🚀"
                        )
                        AdminTextField(
                            label: draft.isVideo ? "Video URL (Direct MP4 / YouTube) *" : "Photo Image URL *",
                            text: $draft.mediaUrl,
                            keyboard: .URL,
                            autocapitalization: .never
                        )
                        AdminTextField(
                            label: "Thumbnail Cover URL (Optional)",
                            text: $draft.thumbnailUrl,
                            placeholder: "Leave empty to use media URL",
                            keyboard: .URL,
                            autocapitalization: .never
                        )
                    }
                    AdminDialogButtons(
                        confirmTitle: "Add Highlight",
                        isSaving: isSaving,
                        isDisabled: draft.title.trimmingCharacters(in: .whitespaces).isEmpty
                            || draft.mediaUrl.trimmingCharacters(in: .whitespaces).isEmpty,
                        onCancel: { dismiss() },
                        onConfirm: { save() }
                    )
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle("Add Highlight / Story")
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private func mediaPill(_ title: String, isVideo: Bool) -> some View {
        let selected = draft.isVideo == isVideo
        return Button { draft.isVideo = isVideo } label: {
            Text(title)
                .font(.system(size: 13, weight: .bold))
                .foregroundColor(selected ? .white : AdminPalette.textSlate)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 11)
                .background(selected ? AppTheme.brandPrimary : AdminPalette.slateBg)
                .clipShape(RoundedRectangle(cornerRadius: 12))
        }
        .buttonStyle(.plain)
    }

    private func save() {
        isSaving = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminSaveHighlight(draft)
                dismiss()
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}

// MARK: - Prompt & Posts

struct AdminPromptPostsView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var search = ""
    @State private var editingPost: PromptPost? = nil
    @State private var showAddPost = false
    @State private var deletePost: PromptPost? = nil
    @State private var errorMessage: String? = nil

    private var filtered: [PromptPost] {
        repository.promptPosts.filter {
            search.isEmpty || $0.title.localizedCaseInsensitiveContains(search)
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                HStack {
                    Text("\(repository.promptPosts.count) posts published")
                        .font(.system(size: 18, weight: .bold))
                        .foregroundColor(AdminPalette.textMain)
                    Spacer()
                    Button { showAddPost = true } label: {
                        HStack(spacing: 4) {
                            Image(systemName: "plus")
                                .font(.system(size: 12, weight: .bold))
                                .foregroundColor(AdminPalette.liveGreen)
                            Text("New Post")
                                .font(.system(size: 13, weight: .bold))
                                .foregroundColor(.white)
                        }
                        .padding(.horizontal, 14)
                        .padding(.vertical, 10)
                        .background(Color.black)
                        .clipShape(RoundedRectangle(cornerRadius: 12))
                    }
                    .buttonStyle(.plain)
                }

                AdminSearchField(placeholder: "Search prompt posts...", text: $search)

                if filtered.isEmpty {
                    AdminEmptyState(message: "No prompt posts created yet")
                }

                ForEach(filtered) { post in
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
                            AdminIconButton(systemImage: "pencil", color: AppTheme.brandPrimary) {
                                editingPost = post
                            }
                            AdminIconButton(systemImage: "trash", color: AdminPalette.redIcon) {
                                deletePost = post
                            }
                        }
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .refreshable { await repository.refresh() }
        .sheet(isPresented: $showAddPost) {
            AdminPromptPostFormView(post: PromptPost())
        }
        .sheet(item: $editingPost) { post in
            AdminPromptPostFormView(post: post)
        }
        .confirmationDialog(
            "Delete Prompt Post",
            isPresented: Binding(get: { deletePost != nil }, set: { if !$0 { deletePost = nil } }),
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
}

struct AdminPromptPostFormView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss

    @State private var draft: PromptPost
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    init(post: PromptPost) {
        var initial = post
        // Block IDs unique rakho taaki editor bindings sahi chalein.
        initial.blocks = initial.blocks.map { block in
            var b = block
            if b.id.isEmpty { b.id = StoreRepository.adminNewId("block_") }
            return b
        }
        _draft = State(initialValue: initial)
    }

    private var isNew: Bool { draft.id.isEmpty }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if let errorMessage { AdminErrorBanner(message: errorMessage) }

                    AdminCard(title: isNew ? "New Prompt Post" : "Edit Prompt Post") {
                        AdminTextField(label: "Post Title", text: $draft.title)
                    }

                    AdminCard(title: "Blocks (\(draft.blocks.count))") {
                        if draft.blocks.isEmpty {
                            Text("No blocks yet. Add header, text, copy-text (prompt) or image blocks below.")
                                .font(.system(size: 13))
                                .foregroundColor(AppTheme.textSecondary)
                        }

                        ForEach(draft.blocks.indices, id: \.self) { index in
                            VStack(alignment: .leading, spacing: 10) {
                                HStack {
                                    Picker("Block Type", selection: $draft.blocks[index].type) {
                                        Text("Header").tag("header")
                                        Text("Text").tag("text")
                                        Text("Copy Text (Prompt)").tag("cctext")
                                        Text("Image").tag("image")
                                    }
                                    .pickerStyle(.menu)
                                    Spacer()
                                    Button {
                                        moveBlock(from: index, by: -1)
                                    } label: {
                                        Image(systemName: "chevron.up")
                                    }
                                    .disabled(index == 0)
                                    Button {
                                        moveBlock(from: index, by: 1)
                                    } label: {
                                        Image(systemName: "chevron.down")
                                    }
                                    .disabled(index == draft.blocks.count - 1)
                                    Button(role: .destructive) {
                                        draft.blocks.remove(at: index)
                                    } label: {
                                        Image(systemName: "trash")
                                    }
                                }

                                if draft.blocks[index].type == "image" {
                                    AdminTextField(
                                        label: "Image URL",
                                        text: $draft.blocks[index].content,
                                        keyboard: .URL,
                                        autocapitalization: .never
                                    )
                                    AdminThumb(urlString: draft.blocks[index].content, width: 320, height: 160)
                                        .frame(maxWidth: .infinity)
                                } else {
                                    AdminTextEditor(
                                        label: blockContentLabel(draft.blocks[index].type),
                                        text: $draft.blocks[index].content,
                                        minHeight: draft.blocks[index].type == "header" ? 44 : 90
                                    )
                                }
                            }
                            .padding(12)
                            .background(AppTheme.surfaceVariant.opacity(0.5))
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                        }

                        HStack(spacing: 8) {
                            addBlockButton("Header", type: "header")
                            addBlockButton("Text", type: "text")
                            addBlockButton("Copy Text", type: "cctext")
                            addBlockButton("Image", type: "image")
                        }
                    }

                    AdminDialogButtons(
                        confirmTitle: isNew ? "Publish Post" : "Save Post",
                        isSaving: isSaving,
                        isDisabled: draft.title.trimmingCharacters(in: .whitespaces).isEmpty,
                        onCancel: { dismiss() },
                        onConfirm: { save() }
                    )
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle(isNew ? "New Post" : "Edit Post")
            .navigationBarTitleDisplayMode(.inline)
        }
    }

    private func blockContentLabel(_ type: String) -> String {
        switch type {
        case "header": return "Header Text"
        case "cctext": return "Copy Text (Prompt)"
        default: return "Text"
        }
    }

    private func addBlockButton(_ title: String, type: String) -> some View {
        Button {
            var block = PromptPostBlock()
            block.id = StoreRepository.adminNewId("block_")
            block.type = type
            draft.blocks.append(block)
        } label: {
            Label(title, systemImage: "plus")
                .font(.system(size: 12, weight: .bold))
                .frame(maxWidth: .infinity)
        }
        .buttonStyle(.bordered)
    }

    private func moveBlock(from index: Int, by offset: Int) {
        let target = index + offset
        guard draft.blocks.indices.contains(index), draft.blocks.indices.contains(target) else { return }
        draft.blocks.swapAt(index, target)
    }

    private func save() {
        var post = draft
        post.title = post.title.trimmingCharacters(in: .whitespaces)
        post.blocks = post.blocks.filter {
            !$0.content.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty
        }
        isSaving = true
        errorMessage = nil
        Task {
            do {
                try await repository.adminSavePromptPost(post)
                dismiss()
            } catch {
                errorMessage = error.localizedDescription
            }
            isSaving = false
        }
    }
}
