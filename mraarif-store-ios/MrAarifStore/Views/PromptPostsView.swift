import SwiftUI

// Prompt & Posts (Android fullscreen WebView ka native SwiftUI version):
// post list + detail, blocks render — header / text / cctext (copy prompt
// button) / image.

struct PromptPostsView: View {
    var body: some View {
        NavigationStack {
            StudentPromptPostsListView()
        }
        .studentTheme()
    }
}

struct StudentPromptPostsListView: View {
    @EnvironmentObject private var repository: StoreRepository
    @State private var searchText = ""

    private var filteredPosts: [PromptPost] {
        let query = searchText.trimmingCharacters(in: .whitespaces).lowercased()
        guard !query.isEmpty else { return repository.promptPosts }
        return repository.promptPosts.filter {
            $0.title.lowercased().contains(query)
                || $0.blocks.contains { $0.content.lowercased().contains(query) }
        }
    }

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 14) {
                StudentSearchField(text: $searchText,
                                   placeholder: "Search prompts & posts…")
                    .padding(.horizontal, 16)
                    .padding(.top, 8)

                if repository.isRefreshing && repository.promptPosts.isEmpty {
                    StudentLoadingRow()
                } else if filteredPosts.isEmpty {
                    StudentEmptyState(
                        systemImage: "text.bubble.fill",
                        title: searchText.isEmpty
                            ? "No posts available right now."
                            : "No results found for '\(searchText)'",
                        detail: "Neeche kheench kar refresh karo."
                    )
                } else {
                    LazyVStack(spacing: 12) {
                        ForEach(filteredPosts) { post in
                            NavigationLink {
                                StudentPromptPostDetailView(post: post)
                            } label: {
                                StudentPromptPostCard(post: post)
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
        .navigationTitle("Prompt & Posts")
        .refreshable {
            await repository.refresh()
        }
    }
}

struct StudentPromptPostCard: View {
    let post: PromptPost

    private var copyCount: Int {
        post.blocks.filter { $0.type == "cctext" }.count
    }

    private var previewText: String {
        post.blocks.first { $0.type == "text" || $0.type == "header" }?.content ?? ""
    }

    var body: some View {
        HStack(spacing: 14) {
            ZStack {
                RoundedRectangle(cornerRadius: 14, style: .continuous)
                    .fill(AppTheme.brandGradient)
                    .frame(width: 52, height: 52)
                Text(">_" )
                    .font(.headline.bold())
                    .foregroundStyle(.white)
            }
            VStack(alignment: .leading, spacing: 4) {
                Text(post.title.isEmpty ? "Prompt Post" : post.title)
                    .font(.subheadline.bold())
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(2)
                    .multilineTextAlignment(.leading)
                if !previewText.isEmpty {
                    Text(previewText)
                        .font(.caption)
                        .foregroundStyle(AppTheme.textSecondary)
                        .lineLimit(2)
                        .multilineTextAlignment(.leading)
                }
                HStack(spacing: 10) {
                    if copyCount > 0 {
                        Label("\(copyCount) copy prompt\(copyCount == 1 ? "" : "s")",
                              systemImage: "doc.on.doc.fill")
                    }
                    if post.createdAt > 0 {
                        Text(StudentFormat.dateText(millis: post.createdAt))
                    }
                }
                .font(.caption2)
                .foregroundStyle(AppTheme.textMuted)
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(.caption.bold())
                .foregroundStyle(AppTheme.textMuted)
        }
        .padding(14)
        .studentCard()
    }
}

// MARK: - Post detail (blocks)

struct StudentPromptPostDetailView: View {
    let post: PromptPost
    @State private var copiedBlockId: String?

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 16) {
                VStack(alignment: .leading, spacing: 6) {
                    Text(post.title.isEmpty ? "Prompt Post" : post.title)
                        .font(.title2.bold())
                        .foregroundStyle(AppTheme.textPrimary)
                    if post.createdAt > 0 {
                        Text(StudentFormat.dateText(millis: post.createdAt))
                            .font(.caption)
                            .foregroundStyle(AppTheme.textSecondary)
                    }
                }

                if post.blocks.isEmpty {
                    StudentEmptyState(systemImage: "text.bubble.fill",
                                      title: "Is post me abhi content nahi hai")
                } else {
                    ForEach(post.blocks) { block in
                        blockView(block)
                    }
                }
            }
            .padding(16)
            .padding(.bottom, 24)
        }
        .background(AppTheme.background)
        .navigationTitle("Prompt & Posts")
        .navigationBarTitleDisplayMode(.inline)
    }

    @ViewBuilder
    private func blockView(_ block: PromptPostBlock) -> some View {
        switch block.type {
        case "header":
            Text(block.content)
                .font(.title3.bold())
                .foregroundStyle(AppTheme.textPrimary)
                .frame(maxWidth: .infinity, alignment: .leading)
        case "image":
            StudentRemoteImage(urlString: block.content,
                               systemFallback: "photo.fill")
                .frame(maxWidth: .infinity)
                .frame(height: 240)
                .clipped()
                .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        case "cctext":
            VStack(alignment: .leading, spacing: 10) {
                HStack {
                    Label("Copy Prompt", systemImage: "terminal.fill")
                        .font(.caption.bold())
                        .foregroundStyle(AppTheme.brandPrimary)
                    Spacer()
                    Button {
                        StudentClipboard.copy(block.content)
                        copiedBlockId = block.id
                    } label: {
                        Label(copiedBlockId == block.id ? "Copied ✓" : "Copy",
                              systemImage: "doc.on.doc.fill")
                            .font(.caption.bold())
                            .foregroundStyle(.white)
                            .padding(.horizontal, 12)
                            .padding(.vertical, 6)
                            .background(copiedBlockId == block.id
                                        ? AppTheme.accentSuccess
                                        : AppTheme.brandPrimary)
                            .clipShape(Capsule())
                    }
                    .buttonStyle(.plain)
                }
                Text(block.content)
                    .font(.system(.subheadline, design: .monospaced))
                    .foregroundStyle(AppTheme.textPrimary)
                    .textSelection(.enabled)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(14)
            .background(AppTheme.surfaceVariant)
            .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 16, style: .continuous)
                    .stroke(AppTheme.brandPrimary.opacity(0.2), lineWidth: 1)
            )
        default:
            Text(block.content)
                .font(.body)
                .foregroundStyle(AppTheme.textPrimary)
                .textSelection(.enabled)
                .frame(maxWidth: .infinity, alignment: .leading)
        }
    }
}
