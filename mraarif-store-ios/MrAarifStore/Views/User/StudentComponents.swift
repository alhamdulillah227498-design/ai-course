import SwiftUI
import AVKit
import UIKit

// User/student side ke shared UI components — Android StudentScreen ke
// liquid-glass cards, chips, badges jaisi look, Theme.swift tokens par.
// Saare naam Student* prefix ke saath (admin agent se collision na ho).
// Values ui-audit/user-ui-diff.md §0 se exact hain.

// MARK: - Shell environment (ContentView header/dock se data)
//
// Shell (ContentView) header search query aur tab-switch action
// environment se deta hai, taaki tab views ko signature change na karna pade:
//   @Environment(\.studentShellSearch) private var shellSearch: String
//   @Environment(\.studentSwitchTab) private var switchTab  // (StudentTab) -> Void
// Search band hone par query "" ho jati hai (Android jaisa).

private struct StudentShellSearchKey: EnvironmentKey {
    static let defaultValue = ""
}

private struct StudentSwitchTabKey: EnvironmentKey {
    static let defaultValue: (StudentTab) -> Void = { _ in }
}

extension EnvironmentValues {
    var studentShellSearch: String {
        get { self[StudentShellSearchKey.self] }
        set { self[StudentShellSearchKey.self] = newValue }
    }

    var studentSwitchTab: (StudentTab) -> Void {
        get { self[StudentSwitchTabKey.self] }
        set { self[StudentSwitchTabKey.self] = newValue }
    }
}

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

    /// Liquid-glass card: translucent surface + indigo border +
    /// elevation 2dp jaisa shadow. Default radius 12 (Android dominant);
    /// screen-wise alag radius chahiye to explicit pass karo
    /// (app grid 22, course 26, liquid card 22...).
    func studentCard(cornerRadius: CGFloat = AppTheme.cardRadius) -> some View {
        self
            .background(AppTheme.surface)
            .clipShape(RoundedRectangle(cornerRadius: cornerRadius, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .stroke(AppTheme.border, lineWidth: 1)
            )
            .appCardShadow()
    }
}

// MARK: - Liquid ambient background

/// Android ios27LiquidBackground: base bg + do radial orbs.
/// Har tab root ke peeche lagao (plain AppTheme.background ki jagah),
/// warna translucent cards ka glass depth nahi dikhega.
struct StudentLiquidBackground: View {
    var body: some View {
        AppAmbientBackground()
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

/// Solid badge (white text). Section badge ke liye StudentPastelBadge.
struct StudentBadge: View {
    let text: String
    var color: Color = AppTheme.accentSuccess

    var body: some View {
        Text(text)
            .font(AppTheme.font(10))
            .foregroundStyle(.white)
            .padding(.horizontal, 6)
            .padding(.vertical, 2)
            .background(color)
            .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
    }
}

/// Android section badge: pastel bg + dark text, 10 Bold, radius 8, h6/v2.
/// e.g. Stories #FCE7F3/#DB2777, AI Prompts #DCFCE7/#15803D.
struct StudentPastelBadge: View {
    let text: String
    var background: Color
    var foreground: Color

    var body: some View {
        Text(text)
            .font(AppTheme.font(10))
            .foregroundStyle(foreground)
            .padding(.horizontal, 6)
            .padding(.vertical, 2)
            .background(background)
            .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
    }
}

/// ₹ price + strike original + % OFF pill (Android price block §0.7).
/// Free = "Free" #22C55E; % OFF = #DCFCE7 pill par #16A34A, radius 4.
struct StudentPriceRow: View {
    let price: Double
    let originalPrice: Double
    let discountPercent: Int
    var isFree: Bool = false
    var fontSize: CGFloat = 12

    var body: some View {
        HStack(spacing: 6) {
            if isFree || price <= 0 {
                Text("Free")
                    .font(AppTheme.font(fontSize))
                    .foregroundStyle(AppTheme.freeGreen)
            } else {
                Text(StudentFormat.price(price))
                    .font(AppTheme.font(fontSize))
                    .foregroundStyle(AppTheme.textPrimary)
                if originalPrice > price {
                    Text(StudentFormat.price(originalPrice))
                        .font(.system(size: max(9, fontSize - 3)))
                        .strikethrough()
                        .foregroundStyle(AppTheme.strikeGray)
                }
                if discountPercent > 0 {
                    Text("\(discountPercent)% OFF")
                        .font(AppTheme.font(max(9, fontSize - 3)))
                        .foregroundStyle(AppTheme.statusGreen)
                        .padding(.horizontal, 5)
                        .padding(.vertical, 2)
                        .background(AppTheme.greenBackground)
                        .clipShape(RoundedRectangle(cornerRadius: 4, style: .continuous))
                }
            }
        }
    }
}

/// "Validity : Lifetime" — price ke neeche green line (Android har card par).
struct StudentValidityText: View {
    var fontSize: CGFloat = 10
    var weight: Font.Weight = .medium

    var body: some View {
        Text("Validity : Lifetime")
            .font(.system(size: fontSize, weight: weight))
            .foregroundStyle(AppTheme.statusGreen)
    }
}

// MARK: - Section header (title + optional badge + All)

struct StudentSectionHeader: View {
    let title: String
    var allDestination: AnyView? = nil
    var badgeText: String? = nil
    var badgeBackground: Color = AppTheme.violetBackground
    var badgeForeground: Color = AppTheme.brandPrimary

    var body: some View {
        HStack(spacing: 6) {
            Text(title)
                .font(AppTheme.font(18))
                .foregroundStyle(AppTheme.textPrimary)
            if let badgeText {
                StudentPastelBadge(text: badgeText,
                                   background: badgeBackground,
                                   foreground: badgeForeground)
            }
            Spacer()
            if let allDestination {
                NavigationLink {
                    allDestination
                } label: {
                    HStack(spacing: 2) {
                        Text("All")
                            .font(AppTheme.font(13))
                        Image(systemName: "chevron.right")
                            .font(.system(size: 14, weight: .bold))
                    }
                    .foregroundStyle(AppTheme.textPrimary)
                }
            }
        }
        .padding(.horizontal, 18)
    }
}

// MARK: - Category chips bar (Recent/Free pehle, count badge ke saath)

struct StudentCategoryChips: View {
    let categories: [(name: String, count: Int)]
    @Binding var selected: String
    @Environment(\.colorScheme) private var colorScheme

    /// Display item: label Android wala ("Recent"), value caller wala
    /// (purane callers "All" use karte hain — unka filter na toote isliye
    /// "All" chip "Recent" dikhta hai lekin value "All" hi rehti hai).
    private struct ChipItem: Identifiable {
        let label: String
        let value: String
        let count: Int
        var id: String { value }
    }

    private var items: [ChipItem] {
        var mapped = categories.map { category -> ChipItem in
            if category.name == "All"
                && !categories.contains(where: { $0.name == "Recent" }) {
                return ChipItem(label: "Recent", value: "All", count: category.count)
            }
            return ChipItem(label: category.name,
                            value: category.name,
                            count: category.count)
        }
        // Recent pehle, Free doosra, baaki caller order me.
        func rank(_ item: ChipItem) -> Int {
            if item.label == "Recent" { return 0 }
            if item.label == "Free" { return 1 }
            return 2
        }
        mapped = mapped.enumerated()
            .sorted { lhs, rhs in
                let leftRank = rank(lhs.element)
                let rightRank = rank(rhs.element)
                if leftRank != rightRank { return leftRank < rightRank }
                return lhs.offset < rhs.offset
            }
            .map { $0.element }
        return mapped
    }

    private var recentValue: String? {
        items.first(where: { $0.label == "Recent" })?.value
    }

    private func isSelected(_ item: ChipItem) -> Bool {
        if selected == item.value { return true }
        // Android me "ALL" aur "Recent" ek hi state hai.
        return item.label == "Recent" && (selected == "All" || selected == "Recent")
    }

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(items) { item in
                    chip(item)
                }
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 4)
        }
    }

    private func chip(_ item: ChipItem) -> some View {
        let active = isSelected(item)
        return Button {
            if active, item.label != "Recent", let recentValue {
                // Selected category dobara tap = wapas Recent (Android).
                selected = recentValue
            } else {
                selected = item.value
            }
        } label: {
            HStack(spacing: 6) {
                if item.label == "Recent" {
                    Circle()
                        .fill(active ? Color.white : AppTheme.textSecondary)
                        .frame(width: 6, height: 6)
                }
                Text(item.label)
                    .font(AppTheme.font(13))
                    .foregroundStyle(active ? .white : AppTheme.textPrimary)
                if item.count > 0 {
                    countBadge(item.count, active: active)
                }
            }
            .padding(.horizontal, 14)
            .padding(.vertical, 8)
            .background(
                active ? AppTheme.selectedViolet : AppTheme.chipUnselectedBackground
            )
            .clipShape(Capsule())
            .overlay {
                if active {
                    Capsule()
                        .fill(AppTheme.sheenGradient(topAlpha: 0.22, midAlpha: 0.03))
                }
            }
            .overlay(
                Capsule().stroke(
                    active ? Color.white.opacity(0.38) : AppTheme.chipUnselectedBorder,
                    lineWidth: active ? 0.8 : 1
                )
            )
        }
        .buttonStyle(LiquidPressButtonStyle(scale: 0.88))
    }

    private func countBadge(_ count: Int, active: Bool) -> some View {
        let isDark = colorScheme == .dark
        return Text("\(count)")
            .font(AppTheme.font(11))
            .foregroundStyle(
                active
                    ? AppTheme.selectedViolet
                    : (isDark ? .white : Color(hex: 0x1E293B))
            )
            .padding(.horizontal, 4)
            .frame(minWidth: 20, minHeight: 20)
            .background(
                active
                    ? Color.white
                    : (isDark ? Color(hex: 0x334155) : Color(hex: 0xE2E8F0))
            )
            .clipShape(Capsule())
    }
}

// MARK: - Search field (pill, radius 24, header search style)

struct StudentSearchField: View {
    @Binding var text: String
    var placeholder: String
    @FocusState private var isFocused: Bool

    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(AppTheme.brandPrimary)
            TextField(placeholder, text: $text)
                .font(.system(size: 13))
                .foregroundStyle(AppTheme.textPrimary)
                .autocorrectionDisabled()
                .textInputAutocapitalization(.never)
                .focused($isFocused)
            if !text.isEmpty {
                Button {
                    text = ""
                } label: {
                    Image(systemName: "xmark")
                        .font(.system(size: 13, weight: .semibold))
                        .foregroundStyle(AppTheme.textSecondaryAlt)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 14)
        // Liquid Glass pill: header glass ke andar ek aur glass layer,
        // focus par brand ring specular kinare ke upar aa jata hai.
        .liquidGlass(
            RoundedRectangle(cornerRadius: 24, style: .continuous),
            tint: AppTheme.brandPrimary,
            tintOpacity: isFocused ? 0.16 : 0.07,
            shadowRadius: 10,
            shadowY: 4,
            shadowOpacity: 0.5
        )
        .overlay(
            RoundedRectangle(cornerRadius: 24, style: .continuous)
                .stroke(
                    isFocused
                        ? AppTheme.brandPrimary.opacity(0.65)
                        : AppTheme.border,
                    lineWidth: isFocused ? 1.2 : 1
                )
        )
        .animation(.easeInOut(duration: 0.2), value: isFocused)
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
                .font(.system(size: 40))
                .foregroundStyle(AppTheme.brandGradient)
            Text(title)
                .font(AppTheme.font(14))
                .foregroundStyle(AppTheme.textPrimary)
                .multilineTextAlignment(.center)
            if !detail.isEmpty {
                Text(detail)
                    .font(.system(size: 12))
                    .foregroundStyle(AppTheme.textSecondary)
                    .multilineTextAlignment(.center)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 40)
        .padding(.horizontal, 24)
    }
}

/// Android me loading text nahi hota — sirf spinner.
struct StudentLoadingRow: View {
    var body: some View {
        ProgressView()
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
                    .font(AppTheme.font(13))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(2)
                    .multilineTextAlignment(.leading)
                if !course.categoryName.isEmpty {
                    Text(course.categoryName)
                        .font(.system(size: 11))
                        .foregroundStyle(AppTheme.textSecondary)
                        .lineLimit(1)
                }
                HStack(spacing: 8) {
                    Label("\(course.totalEpisodes) episodes",
                          systemImage: "play.circle.fill")
                    Label(StudentFormat.compactCount(course.viewsCount),
                          systemImage: "eye.fill")
                }
                .font(.system(size: 10, weight: .semibold))
                .foregroundStyle(AppTheme.textMuted)
                StudentPriceRow(price: course.price,
                                originalPrice: course.effectiveOriginalPrice,
                                discountPercent: course.effectiveDiscountPercent,
                                isFree: course.isFree,
                                fontSize: 12)
            }
            .padding(10)
            Spacer(minLength: 0)
        }
        .frame(width: width)
        .studentCard(cornerRadius: AppTheme.liquidRadius)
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
                .font(AppTheme.font(13))
                .foregroundStyle(AppTheme.textPrimary)
                .lineLimit(2)
                .multilineTextAlignment(.leading)
            Text(app.category)
                .font(.system(size: 11))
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
            .font(.system(size: 10, weight: .semibold))
            .foregroundStyle(AppTheme.textMuted)
            .lineLimit(1)
            StudentPriceRow(price: app.price,
                            originalPrice: app.effectiveOriginalPrice,
                            discountPercent: app.effectiveDiscountPercent,
                            isFree: app.isFree,
                            fontSize: 12)
            Spacer(minLength: 0)
        }
        .padding(12)
        .frame(width: width)
        .studentCard(cornerRadius: AppTheme.liquidRadius)
    }
}

// MARK: - Primary liquid action button (IOS27LiquidActionButton)

/// Press par scale hone wala liquid button style (Android press 0.93,
/// chip/dock 0.88).
struct LiquidPressButtonStyle: ButtonStyle {
    var scale: CGFloat = 0.93

    func makeBody(configuration: Configuration) -> some View {
        configuration.label
            .scaleEffect(configuration.isPressed ? scale : 1)
            .animation(.spring(response: 0.3, dampingFraction: 0.7),
                       value: configuration.isPressed)
    }
}

/// Solid violet pill (default #7C3AED), sheen + border gradient,
/// height 46, text 13.5 Bold white, icon 18 + gap 6.
/// Alag rang chahiye (green Download, coral Join...) to color pass karo;
/// radius 24/14 jaisa chahiye to cornerRadius pass karo.
struct StudentPrimaryButton: View {
    let title: String
    var systemImage: String? = nil
    var isLoading: Bool = false
    var isEnabled: Bool = true
    var color: Color = AppTheme.selectedViolet
    var cornerRadius: CGFloat = 50
    /// Auth button Android me brand gradient hai, solid violet nahi.
    var useBrandGradient: Bool = false
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 6) {
                if isLoading {
                    ProgressView()
                        .tint(.white)
                } else if let systemImage {
                    Image(systemName: systemImage)
                        .font(.system(size: 18, weight: .semibold))
                }
                Text(title)
                    .font(.system(size: 13.5, weight: .bold))
                    .tracking(-0.1)
            }
            .foregroundStyle(.white)
            .padding(.horizontal, 20)
            .padding(.vertical, 8)
            .frame(maxWidth: .infinity)
            .frame(minHeight: 46)
            .background(
                isEnabled
                    ? (useBrandGradient
                        ? AnyShapeStyle(AppTheme.brandGradient)
                        : AnyShapeStyle(color))
                    : AnyShapeStyle(Color.gray.opacity(0.5))
            )
            .clipShape(RoundedRectangle(cornerRadius: cornerRadius, style: .continuous))
            .overlay {
                if isEnabled {
                    RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                        .fill(AppTheme.sheenGradient(topAlpha: 0.25, midAlpha: 0.06))
                }
            }
            .overlay(
                RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                    .stroke(
                        LinearGradient(
                            colors: [
                                .white.opacity(0.5), .white.opacity(0.19),
                                .white.opacity(0.46)
                            ],
                            startPoint: .leading,
                            endPoint: .trailing
                        ),
                        lineWidth: 1
                    )
            )
        }
        .buttonStyle(LiquidPressButtonStyle())
        .disabled(!isEnabled || isLoading)
    }
}

// MARK: - Video player sheet (direct mp4/hls AVPlayer, warna browser)

struct StudentVideoPlayerView: View {
    let title: String
    let videoUrl: String
    /// Course episode par capture protection ON (default); featured
    /// video jaise non-episode content par caller false bhejta hai.
    var protectContent: Bool = true
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL
    @State private var player: AVPlayer?
    @StateObject private var embedController =
        FeaturedWebPlayerController()

    var body: some View {
        NavigationStack {
            VStack(spacing: 16) {
                if StudentFormat.isDirectVideo(videoUrl),
                   let url = StudentFormat.url(videoUrl) {
                    Group {
                        if let player {
                            // PiP + capture protection wala player:
                            // Close/back par playing video PiP me
                            // chalta rehta hai (Android floating
                            // player jaisa).
                            EpisodeVideoPlayerView(
                                player: player,
                                protectContent: protectContent)
                        } else {
                            Color.black
                                .overlay(ProgressView().tint(.white))
                        }
                    }
                    .frame(height: 240)
                    .background(Color.black)
                    .onAppear {
                        AudioSessionManager.activatePlayback()
                        if player == nil {
                            let newPlayer = AVPlayer(url: url)
                            newPlayer.isMuted = false
                            newPlayer.volume = 1.0
                            player = newPlayer
                            newPlayer.play()
                        }
                    }
                    // onDisappear par pause nahi: EpisodeVideoPlayerView
                    // playing video ko PiP me bhejta hai, warna pause
                    // karta hai.
                } else if let embed = FeaturedVideoEmbed.resolve(videoUrl) {
                    // YouTube/Vimeo/Drive/Rumble/Dailymotion embed:
                    // app ke andar hi WKWebView me play, external nahi.
                    FeaturedInlineWebPlayer(
                        embed: embed,
                        controller: embedController)
                        .frame(height: 240)
                        .background(Color.black)
                } else {
                    StudentEmptyState(
                        systemImage: "play.rectangle.fill",
                        title: title,
                        detail: "This video link could not be played in the app."
                    )
                }
                Spacer()
            }
            .background(AppTheme.background)
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Close") {
                        // Dismiss se pehle PiP start (layer abhi
                        // screen par hai), playing video PiP me
                        // chalta rahega.
                        EpisodePiPManager.shared.startPiPIfPlaying()
                        dismiss()
                    }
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
