import SwiftUI

// Android CategoriesSection, BannersSection, Highlights (Homepage Customizer ke andar)
// aur Prompt & Posts admin editor (Android me WebView HTML, iOS me native).

// MARK: - Categories

struct AdminCategoriesView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var selectedType = "COURSE"
    @State private var newCategoryName = ""
    @State private var editingCategory: Category? = nil
    @State private var deleteCategory: Category? = nil
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    private var filtered: [Category] {
        repository.categories.filter { $0.type == selectedType }
    }

    private func count(for category: Category) -> Int {
        if category.type == "COURSE" {
            return repository.courses.filter {
                $0.categoryId == category.id || $0.categoryName == category.name
            }.count
        }
        return repository.storeApps.filter { $0.category == category.name }.count
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                Picker("Category Type", selection: $selectedType) {
                    Text("🎓 Course Category").tag("COURSE")
                    Text("📱 App Category").tag("APP")
                }
                .pickerStyle(.segmented)

                AdminCard(title: "Add Category") {
                    HStack(alignment: .bottom, spacing: 10) {
                        AdminTextField(label: "Category Name", text: $newCategoryName)
                        Button("Add") { addCategory() }
                            .buttonStyle(.borderedProminent)
                            .tint(AppTheme.brandPrimary)
                            .disabled(isSaving || newCategoryName.trimmingCharacters(in: .whitespaces).isEmpty)
                    }
                }

                if filtered.isEmpty {
                    AdminEmptyState(message: "No categories yet.", systemImage: "tag")
                }

                ForEach(filtered) { category in
                    AdminCard {
                        HStack {
                            VStack(alignment: .leading, spacing: 2) {
                                Text(category.name)
                                    .font(.subheadline.bold())
                                    .foregroundColor(AppTheme.textPrimary)
                                Text("\(count(for: category)) items • \(category.type)")
                                    .font(.caption)
                                    .foregroundColor(AppTheme.textSecondary)
                            }
                            Spacer()
                            Button {
                                editingCategory = category
                            } label: {
                                Image(systemName: "pencil")
                            }
                            .buttonStyle(.bordered)
                            Button(role: .destructive) {
                                deleteCategory = category
                            } label: {
                                Image(systemName: "trash")
                            }
                            .buttonStyle(.bordered)
                        }
                    }
                }
            }
            .padding(16)
        }
        .background(AppTheme.background)
        .refreshable { await repository.refresh() }
        .sheet(item: $editingCategory) { category in
            AdminCategoryFormView(category: category)
        }
        .confirmationDialog(
            "Delete Category",
            isPresented: Binding(get: { deleteCategory != nil }, set: { if !$0 { deleteCategory = nil } }),
            presenting: deleteCategory
        ) { category in
            Button("Delete", role: .destructive) {
                Task {
                    do {
                        try await repository.adminDeleteCategory(category.id)
                    } catch {
                        errorMessage = error.localizedDescription
                    }
                    deleteCategory = nil
                }
            }
            Button("Cancel", role: .cancel) { deleteCategory = nil }
        } message: { category in
            Text("Are you sure you want to delete '\(category.name)'?")
        }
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
}

struct AdminCategoryFormView: View {
    @EnvironmentObject private var repository: StoreRepository
    @Environment(\.dismiss) private var dismiss

    @State private var draft: Category
    @State private var isSaving = false
    @State private var errorMessage: String? = nil

    init(category: Category) {
        _draft = State(initialValue: category)
    }

    var body: some View {
        NavigationStack {
            Form {
                if let errorMessage {
                    Section { AdminErrorBanner(message: errorMessage) }
                }
                Section("Category") {
                    TextField("Category Name", text: $draft.name)
                    Picker("Type", selection: $draft.type) {
                        Text("🎓 Course Category").tag("COURSE")
                        Text("📱 App Category").tag("APP")
                    }
                }
                Section {
                    AdminSaveButton(
                        title: "Save Category",
                        isSaving: isSaving,
                        isDisabled: draft.name.trimmingCharacters(in: .whitespaces).isEmpty
                    ) {
                        isSaving = true
                        errorMessage = nil
                        Task {
                            do {
                                try await repository.adminSaveCategory(draft)
                                dismiss()
                            } catch {
                                errorMessage = error.localizedDescription
                            }
                            isSaving = false
                        }
                    }
                }
            }
            .navigationTitle("Edit Category")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
        }
    }
}

// MARK: - Banners (Promotions)

struct AdminBannersView: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var editingBanner: Promotion? = nil
    @State private var showAddBanner = false
    @State private var deleteBanner: Promotion? = nil
    @State private var errorMessage: String? = nil

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 12) {
                if let errorMessage { AdminErrorBanner(message: errorMessage) }

                Button {
                    showAddBanner = true
                } label: {
                    Label("Add Banner", systemImage: "plus")
                        .font(.subheadline.bold())
                        .frame(maxWidth: .infinity)
                }
                .buttonStyle(.borderedProminent)
                .tint(AppTheme.brandPrimary)

                if repository.promotions.isEmpty {
                    AdminEmptyState(message: "No banners yet. Tap 'Add Banner' to add one.", systemImage: "photo.on.rectangle")
                }

                ForEach(repository.promotions) { banner in
                    AdminCard {
                        AdminThumb(urlString: banner.img, width: 320, height: 140, systemImage: "photo.on.rectangle")
                            .frame(maxWidth: .infinity)
                        Text(banner.img)
                            .font(.caption2)
                            .foregroundColor(AppTheme.textMuted)
                            .lineLimit(1)
                        if !banner.link.isEmpty {
                            Text("Link: \(banner.link)")
                                .font(.caption)
                                .foregroundColor(AppTheme.textSecondary)
                                .lineLimit(1)
                        }
                        HStack {
                            Button {
                                editingBanner = banner
                            } label: {
                                Label("Edit", systemImage: "pencil")
                            }
                            .buttonStyle(.bordered)
                            Button(role: .destructive) {
                                deleteBanner = banner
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
        .sheet(isPresented: $showAddBanner) {
            AdminBannerFormView(banner: Promotion())
        }
        .sheet(item: $editingBanner) { banner in
            AdminBannerFormView(banner: banner)
        }
        .confirmationDialog(
            "Delete Banner",
            isPresented: Binding(get: { deleteBanner != nil }, set: { if !$0 { deleteBanner = nil } }),
            presenting: deleteBanner
        ) { banner in
            Button("Delete", role: .destructive) {
                Task {
                    do {
                        try await repository.adminDeletePromotion(banner.id)
                    } catch {
                        errorMessage = error.localizedDescription
                    }
                    deleteBanner = nil
                }
            }
            Button("Cancel", role: .cancel) { deleteBanner = nil }
        } message: { _ in
            Text("Are you sure you want to delete this banner?")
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
                    AdminCard(title: draft.id.isEmpty ? "Add Banner" : "Edit Banner") {
                        AdminThumb(urlString: draft.img, width: 320, height: 140, systemImage: "photo.on.rectangle")
                            .frame(maxWidth: .infinity)
                        AdminTextField(label: "Image URL", text: $draft.img, keyboard: .URL, autocapitalization: .never)
                        AdminTextField(label: "Action Tap Link (Optional)", text: $draft.link, keyboard: .URL, autocapitalization: .never)
                    }
                    AdminSaveButton(
                        title: draft.id.isEmpty ? "Add Banner" : "Save Banner",
                        isSaving: isSaving,
                        isDisabled: draft.img.trimmingCharacters(in: .whitespaces).isEmpty
                    ) {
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
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle(draft.id.isEmpty ? "Add Banner" : "Edit Banner")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
        }
    }
}

// MARK: - Highlights / Stories (Homepage Customizer ke andar use hota hai)

struct AdminHighlightsSection: View {
    @EnvironmentObject private var repository: StoreRepository

    @State private var editingHighlight: HighlightItem? = nil
    @State private var showAddHighlight = false
    @State private var deleteHighlight: HighlightItem? = nil
    @State private var errorMessage: String? = nil

    var body: some View {
        AdminCard(title: "Highlights / Stories") {
            if let errorMessage { AdminErrorBanner(message: errorMessage) }

            Button {
                showAddHighlight = true
            } label: {
                Label("Add Story", systemImage: "plus")
                    .font(.subheadline.bold())
            }
            .buttonStyle(.borderedProminent)
            .tint(AppTheme.brandPrimary)

            if repository.highlights.isEmpty {
                Text("No highlight stories added yet. Tap '+ Add Story' to add one.")
                    .font(.subheadline)
                    .foregroundColor(AppTheme.textSecondary)
            }

            ForEach(repository.highlights) { highlight in
                HStack(spacing: 12) {
                    AdminThumb(
                        urlString: highlight.thumbnailUrl.isEmpty ? highlight.mediaUrl : highlight.thumbnailUrl,
                        width: 52,
                        height: 52,
                        systemImage: highlight.isVideo ? "play.rectangle" : "photo"
                    )
                    VStack(alignment: .leading, spacing: 2) {
                        Text(highlight.title)
                            .font(.subheadline.bold())
                            .foregroundColor(AppTheme.textPrimary)
                            .lineLimit(1)
                        Text("\(highlight.isVideo ? "Video" : "Photo") • \(highlight.viewsCount) views • \(highlight.likesCount) likes")
                            .font(.caption)
                            .foregroundColor(AppTheme.textSecondary)
                    }
                    Spacer()
                    Button {
                        editingHighlight = highlight
                    } label: {
                        Image(systemName: "pencil")
                    }
                    .buttonStyle(.bordered)
                    Button(role: .destructive) {
                        deleteHighlight = highlight
                    } label: {
                        Image(systemName: "trash")
                    }
                    .buttonStyle(.bordered)
                }
                Divider()
            }
        }
        .sheet(isPresented: $showAddHighlight) {
            AdminHighlightFormView(highlight: HighlightItem())
        }
        .sheet(item: $editingHighlight) { highlight in
            AdminHighlightFormView(highlight: highlight)
        }
        .confirmationDialog(
            "Delete Highlight",
            isPresented: Binding(get: { deleteHighlight != nil }, set: { if !$0 { deleteHighlight = nil } }),
            presenting: deleteHighlight
        ) { highlight in
            Button("Delete", role: .destructive) {
                Task {
                    do {
                        try await repository.adminDeleteHighlight(highlight.id)
                    } catch {
                        errorMessage = error.localizedDescription
                    }
                    deleteHighlight = nil
                }
            }
            Button("Cancel", role: .cancel) { deleteHighlight = nil }
        } message: { highlight in
            Text("Are you sure you want to delete '\(highlight.title)'?")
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
                    AdminCard(title: draft.id.isEmpty ? "Add Story" : "Edit Story") {
                        AdminTextField(label: "Highlight Title *", text: $draft.title)
                        Toggle("Video Highlight", isOn: $draft.isVideo)
                            .font(.subheadline)
                        AdminTextField(
                            label: draft.isVideo ? "Video URL (Direct MP4 / YouTube) *" : "Photo Image URL *",
                            text: $draft.mediaUrl,
                            keyboard: .URL,
                            autocapitalization: .never
                        )
                        AdminTextField(label: "Thumbnail Cover URL (Optional)", text: $draft.thumbnailUrl, keyboard: .URL, autocapitalization: .never)
                        AdminThumb(
                            urlString: draft.thumbnailUrl.isEmpty ? draft.mediaUrl : draft.thumbnailUrl,
                            width: 120,
                            height: 120,
                            systemImage: draft.isVideo ? "play.rectangle" : "photo"
                        )
                    }
                    AdminSaveButton(
                        title: draft.id.isEmpty ? "Add Story" : "Save Story",
                        isSaving: isSaving,
                        isDisabled: draft.title.trimmingCharacters(in: .whitespaces).isEmpty
                            || draft.mediaUrl.trimmingCharacters(in: .whitespaces).isEmpty
                    ) {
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
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle(draft.id.isEmpty ? "Add Story" : "Edit Story")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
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
                    TextField("Search prompt posts...", text: $search)
                        .textFieldStyle(.roundedBorder)
                    Button {
                        showAddPost = true
                    } label: {
                        Label("+ New Post", systemImage: "plus")
                            .font(.subheadline.bold())
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(AppTheme.brandPrimary)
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
                                Text("\(post.blocks.count) blocks • Updated \(AdminFormat.dateTime(post.updatedAt))")
                                    .font(.caption)
                                    .foregroundColor(AppTheme.textSecondary)
                            }
                            Spacer()
                        }
                        HStack {
                            Button {
                                editingPost = post
                            } label: {
                                Label("Edit", systemImage: "pencil")
                            }
                            .buttonStyle(.bordered)
                            Button(role: .destructive) {
                                deletePost = post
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
                                .font(.subheadline)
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

                    AdminSaveButton(
                        title: isNew ? "Publish Post" : "Save Post",
                        isSaving: isSaving,
                        isDisabled: draft.title.trimmingCharacters(in: .whitespaces).isEmpty
                    ) {
                        save()
                    }
                }
                .padding(16)
            }
            .background(AppTheme.background)
            .navigationTitle(isNew ? "New Post" : "Edit Post")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Cancel") { dismiss() }
                }
            }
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
                .font(.caption.bold())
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
