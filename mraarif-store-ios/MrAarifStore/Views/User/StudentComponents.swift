import SwiftUI
import AVKit
import UIKit

// User/student side ke shared UI components — Android StudentScreen ke
// liquid-glass cards, chips, badges jaisi look, Theme.swift tokens par.
// Saare naam Student* prefix ke saath (admin agent se collision na ho).

// MARK: - Formatting helpers

enum StudentFormat {
    /// Android "₹${price.toInt()}" jaisa.
    static func price(_ value: Double) -> String {
        "₹\(Int(value.rounded()))"
    }

    static func compactCount(_ value: Int64) -> String {
        if value >= 1_000_000 {
            return String(format: "%.1fM", Double(value) / 1_000_000)
        }
        if value >= 1_000 {
            return String(format: "%.1fK", Double(value) / 1_000)
        }
        return "\(value)"
    }

    static func timeAgo(millis: Int64) -> String {
        guard millis > 0 else { return "" }
        let seconds = Int(Date().timeIntervalSince1970) - Int(millis / 1000)
        if seconds < 60 { return "Just now" }
        if seconds < 3600 { return "\(seconds / 60)m ago" }
        if seconds < 86_400 { return "\(seconds / 3600)h ago" }
        if seconds < 604_800 { return "\(seconds / 86_400)d ago" }
        let formatter = DateFormatter()
        formatter.dateStyle = .medium
        return formatter.string(from: Date(timeIntervalSince1970: Double(millis) / 1000))
    }

    static func dateText(millis: Int64) -> String {
        guard millis > 0 else { return "" }
        let formatter = DateFormatter()
        formatter.dateStyle = .medium
        return formatter.string(from: Date(timeIntervalSince1970: Double(millis) / 1000))
    }

    static func url(_ string: String) -> URL? {
        let trimmed = string.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return nil }
        if let url = URL(string: trimmed), url.scheme != nil { return url }
        return URL(string: "https://" + trimmed)
    }

    /// Direct video file (mp4/mov/m3u8) hai to AVPlayer chalega,
    /// warna (YouTube/Vimeo/Drive) browser me khulega.
    static func isDirectVideo(_ string: String) -> Bool {
        let lower = string.lowercased()
        return lower.contains(".mp4") || lower.contains(".mov")
            || lower.contains(".m3u8") || lower.contains(".m4v")
    }
}

// MARK: - Theme mode (Profile setting, har tab root par apply)

struct StudentThemeModifier: ViewModifier {
    @AppStorage("student_theme_mode") private var themeMode = "auto"

    func body(content: Content) -> some View {
        content.preferredColorScheme(
            themeMode == "light" ? .light : (themeMode == "dark" ? .dark : nil)
        )
    }
}

extension View {
    func studentTheme() -> some View {
        modifier(StudentThemeModifier())
    }

    /// Liquid-glass card: surface + halka indigo border, radius 22 (Android).
    func studentCard(cornerRadius: CGFloat = 22) -> some View {
        self
            .background(AppTheme.surface)
            .clipShape(RoundedRectangle(cornerRadius: cornerRadius, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .stroke(AppTheme.brandPrimary.opacity(0.15), lineWidth: 1)
            )
    }
}

// MARK: - Remote image (AsyncImage + placeholder)

struct StudentRemoteImage: View {
    let urlString: String
    var systemFallback: String = "photo.fill"
    var contentMode: ContentMode = .fill

    var body: some View {
        if let url = StudentFormat.url(urlString) {
            AsyncImage(url: url) { phase in
                switch phase {
                case .success(let image):
                    image
                        .resizable()
                        .aspectRatio(contentMode: contentMode)
                case .failure:
                    fallback
                default:
                    ZStack {
                        AppTheme.surfaceVariant
                        ProgressView()
                    }
                }
            }
        } else {
            fallback
        }
    }

    private var fallback: some View {
        ZStack {
            AppTheme.brandGradient.opacity(0.85)
            Image(systemName: systemFallback)
                .font(.system(size: 28))
                .foregroundStyle(.white.opacity(0.9))
        }
    }
}

// MARK: - Badges / price

struct StudentBadge: View {
    let text: String
    var color: Color = AppTheme.accentSuccess

    var body: some View {
        Text(text)
            .font(.caption2.bold())
            .foregroundStyle(.white)
            .padding(.horizontal, 8)
            .padding(.vertical, 3)
            .background(color)
            .clipShape(Capsule())
    }
}

/// ₹ price + strike original + % OFF (Android price block).
struct StudentPriceRow: View {
    let price: Double
    let originalPrice: Double
    let discountPercent: Int
    var isFree: Bool = false
    var fontSize: CGFloat = 16

    var body: some View {
        HStack(spacing: 6) {
            if isFree || price <= 0 {
                Text("FREE")
                    .font(.system(size: fontSize, weight: .heavy))
                    .foregroundStyle(AppTheme.accentSuccess)
            } else {
                Text(StudentFormat.price(price))
                    .font(.system(size: fontSize, weight: .heavy))
                    .foregroundStyle(AppTheme.textPrimary)
                if originalPrice > price {
                    Text(StudentFormat.price(originalPrice))
                        .font(.system(size: fontSize - 3))
                        .strikethrough()
                        .foregroundStyle(AppTheme.textMuted)
                }
                if discountPercent > 0 {
                    Text("\(discountPercent)% OFF")
                        .font(.system(size: fontSize - 4, weight: .bold))
                        .foregroundStyle(AppTheme.accentSuccess)
                }
            }
        }
    }
}

// MARK: - Section header (title + All)

struct StudentSectionHeader: View {
    let title: String
    var allDestination: AnyView? = nil

    var body: some View {
        HStack {
            Text(title)
                .font(.title3.bold())
                .foregroundStyle(AppTheme.textPrimary)
            Spacer()
            if let allDestination {
                NavigationLink {
                    allDestination
                } label: {
                    HStack(spacing: 2) {
                        Text("All")
                            .font(.subheadline.bold())
                        Image(systemName: "chevron.right")
                            .font(.caption.bold())
                    }
                    .foregroundStyle(AppTheme.brandPrimary)
                }
            }
        }
    }
}

// MARK: - Category chips bar (counts ke saath, Android jaisa)

struct StudentCategoryChips: View {
    let categories: [(name: String, count: Int)]
    @Binding var selected: String

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(categories, id: \.name) { category in
                    let isSelected = selected == category.name
                    Button {
                        selected = category.name
                    } label: {
                        Text(category.count > 0
                             ? "\(category.name) (\(category.count))"
                             : category.name)
                            .font(.subheadline.bold())
                            .foregroundStyle(isSelected ? .white : AppTheme.textPrimary)
                            .padding(.horizontal, 14)
                            .padding(.vertical, 8)
                            .background(
                                isSelected
                                    ? AnyShapeStyle(AppTheme.brandGradient)
                                    : AnyShapeStyle(AppTheme.chipBackground)
                            )
                            .clipShape(Capsule())
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 4)
        }
    }
}

// MARK: - Search field (pill, radius 24)

struct StudentSearchField: View {
    @Binding var text: String
    var placeholder: String

    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(AppTheme.textMuted)
            TextField(placeholder, text: $text)
                .font(.subheadline)
                .autocorrectionDisabled()
                .textInputAutocapitalization(.never)
            if !text.isEmpty {
                Button {
                    text = ""
                } label: {
                    Image(systemName: "xmark.circle.fill")
                        .foregroundStyle(AppTheme.textMuted)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 11)
        .background(AppTheme.chipBackground)
        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
    }
}

// MARK: - Empty / loading states

struct StudentEmptyState: View {
    let systemImage: String
    let title: String
    var detail: String = ""

    var body: some View {
        VStack(spacing: 10) {
            Image(systemName: systemImage)
                .font(.system(size: 44))
                .foregroundStyle(AppTheme.brandGradient)
            Text(title)
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
                .multilineTextAlignment(.center)
            if !detail.isEmpty {
                Text(detail)
                    .font(.subheadline)
                    .foregroundStyle(AppTheme.textSecondary)
                    .multilineTextAlignment(.center)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 40)
        .padding(.horizontal, 24)
    }
}

struct StudentLoadingRow: View {
    var body: some View {
        HStack(spacing: 10) {
            ProgressView()
            Text("Data load ho raha hai…")
                .font(.subheadline)
                .foregroundStyle(AppTheme.textSecondary)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 24)
    }
}

// MARK: - Course card (grid + horizontal dono me)

struct StudentCourseCard: View {
    let course: Course
    var width: CGFloat? = nil

    var body: some View {
        VStack(alignment: .leading, spacing: 0) {
            ZStack(alignment: .topLeading) {
                StudentRemoteImage(urlString: course.bannerUrl,
                                   systemFallback: "play.rectangle.fill")
                    .frame(height: 104)
                    .frame(maxWidth: .infinity)
                    .clipped()
                if course.isComingSoon {
                    StudentBadge(text: "COMING SOON", color: AppTheme.accentGold)
                        .padding(8)
                } else if course.isFree {
                    StudentBadge(text: "FREE")
                        .padding(8)
                } else if course.effectiveDiscountPercent > 0 {
                    StudentBadge(text: "\(course.effectiveDiscountPercent)% OFF",
                                 color: AppTheme.accentCoral)
                        .padding(8)
                }
            }
            VStack(alignment: .leading, spacing: 4) {
                Text(course.title)
                    .font(.subheadline.bold())
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(2)
                    .multilineTextAlignment(.leading)
                if !course.categoryName.isEmpty {
                    Text(course.categoryName)
                        .font(.caption)
                        .foregroundStyle(AppTheme.textSecondary)
                        .lineLimit(1)
                }
                HStack(spacing: 8) {
                    Label("\(course.totalEpisodes) episodes",
                          systemImage: "play.circle.fill")
                    Label(StudentFormat.compactCount(course.viewsCount),
                          systemImage: "eye.fill")
                }
                .font(.caption2)
                .foregroundStyle(AppTheme.textMuted)
                StudentPriceRow(price: course.price,
                                originalPrice: course.effectiveOriginalPrice,
                                discountPercent: course.effectiveDiscountPercent,
                                isFree: course.isFree,
                                fontSize: 15)
            }
            .padding(10)
            Spacer(minLength: 0)
        }
        .frame(width: width)
        .studentCard()
    }
}

// MARK: - App / software card

struct StudentAppCard: View {
    let app: StoreApp
    var width: CGFloat? = nil

    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack(alignment: .top) {
                StudentRemoteImage(urlString: app.logo,
                                   systemFallback: app.isSoftware ? "laptopcomputer" : "square.grid.2x2.fill")
                    .frame(width: 56, height: 56)
                    .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                Spacer()
                if app.isFree || app.price <= 0 {
                    StudentBadge(text: "FREE")
                } else if app.effectiveDiscountPercent > 0 {
                    StudentBadge(text: "\(app.effectiveDiscountPercent)% OFF",
                                 color: AppTheme.accentCoral)
                }
            }
            Text(app.title)
                .font(.subheadline.bold())
                .foregroundStyle(AppTheme.textPrimary)
                .lineLimit(2)
                .multilineTextAlignment(.leading)
            Text(app.category)
                .font(.caption)
                .foregroundStyle(AppTheme.textSecondary)
                .lineLimit(1)
            HStack(spacing: 6) {
                Label(app.rating, systemImage: "star.fill")
                    .foregroundStyle(AppTheme.accentGold)
                Text("•")
                Text(app.downloadsCount)
                Text("•")
                Text(app.size)
            }
            .font(.caption2)
            .foregroundStyle(AppTheme.textMuted)
            .lineLimit(1)
            StudentPriceRow(price: app.price,
                            originalPrice: app.effectiveOriginalPrice,
                            discountPercent: app.effectiveDiscountPercent,
                            isFree: app.isFree,
                            fontSize: 15)
            Spacer(minLength: 0)
        }
        .padding(12)
        .frame(width: width)
        .studentCard()
    }
}

// MARK: - Primary gradient button

struct StudentPrimaryButton: View {
    let title: String
    var systemImage: String? = nil
    var isLoading: Bool = false
    var isEnabled: Bool = true
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 8) {
                if isLoading {
                    ProgressView()
                        .tint(.white)
                } else if let systemImage {
                    Image(systemName: systemImage)
                }
                Text(title)
                    .font(.headline)
            }
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .frame(height: 52)
            .background(
                isEnabled
                    ? AnyShapeStyle(AppTheme.brandGradient)
                    : AnyShapeStyle(Color.gray.opacity(0.5))
            )
            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        }
        .buttonStyle(.plain)
        .disabled(!isEnabled || isLoading)
    }
}

// MARK: - Video player sheet (direct mp4/hls AVPlayer, warna browser)

struct StudentVideoPlayerView: View {
    let title: String
    let videoUrl: String
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL
    @State private var player: AVPlayer?

    var body: some View {
        NavigationStack {
            VStack(spacing: 16) {
                if StudentFormat.isDirectVideo(videoUrl),
                   let url = StudentFormat.url(videoUrl) {
                    VideoPlayer(player: player)
                        .frame(height: 240)
                        .background(Color.black)
                        .onAppear {
                            if player == nil {
                                player = AVPlayer(url: url)
                                player?.play()
                            }
                        }
                        .onDisappear {
                            player?.pause()
                        }
                } else {
                    StudentEmptyState(
                        systemImage: "play.rectangle.fill",
                        title: title,
                        detail: "Ye video external player me khulega (YouTube / Vimeo / Drive link)."
                    )
                    StudentPrimaryButton(title: "Watch Now", systemImage: "play.fill") {
                        if let url = StudentFormat.url(videoUrl) {
                            openURL(url)
                        }
                    }
                    .padding(.horizontal, 24)
                }
                Spacer()
            }
            .background(AppTheme.background)
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Band karo") { dismiss() }
                }
            }
        }
    }
}

// MARK: - Clipboard helper

enum StudentClipboard {
    static func copy(_ text: String) {
        UIPasteboard.general.string = text
    }
}
