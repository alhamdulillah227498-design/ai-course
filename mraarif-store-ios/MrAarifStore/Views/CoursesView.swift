import SwiftUI

// Course tab (Android StudentScreen COURSES) + user-side shared
// Android-exact components (course/app/highlight/prompt cards, chips,
// section header, coupon dialog). Shared components yahan hain kyunki
// StudentComponents.swift dusra editor sambhal raha hai; naam
// StudentAndroid* prefix ke saath taaki collision na ho.

// MARK: - Android exact colors (audit tokens, Theme.swift me nahi hain)

enum StudentAndroidUI {
    static let violet = Color(hex: 0x7C3AED)
    static let green16 = Color(hex: 0x16A34A)
    static let green22 = Color(hex: 0x22C55E)
    static let greenDownload = Color(hex: 0x00875A)
    static let greenStart = Color(hex: 0x10B981)
    static let amber = Color(hex: 0xF59E0B)
    static let amberDark = Color(hex: 0xD97706)
    static let slateBorder = Color(hex: 0xE2E8F0)
    static let slateText = Color(hex: 0x64748B)
    static let slateMuted = Color(hex: 0x94A3B8)
    static let strikeGrey = Color(hex: 0x9CA3AF)
    static let discountBg = Color(hex: 0xDCFCE7)
    static let lavenderBg = Color(hex: 0xEDE9FE)
    static let indigoDarkText = Color(hex: 0x1E1B4B)
}

// MARK: - Pastel section badge (audit §0.8)

struct StudentAndroidPastelBadge: View {
    let text: String
    let bg: Color
    let fg: Color
    var fontSize: CGFloat = 10

    var body: some View {
        Text(text)
            .font(.system(size: fontSize, weight: .bold))
            .foregroundStyle(fg)
            .padding(.horizontal, 6)
            .padding(.vertical, 2)
            .background(bg)
            .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
    }
}

// MARK: - Section header (audit §0.10: 18 Bold + badge + All 13 Bold)

struct StudentAndroidSectionHeader: View {
    let title: String
    var badgeText: String? = nil
    var badgeBg: Color = StudentAndroidUI.lavenderBg
    var badgeFg: Color = AppTheme.brandPrimary
    var badgeFontSize: CGFloat = 10
    var allDestination: AnyView? = nil

    var body: some View {
        HStack(spacing: 6) {
            Text(title)
                .font(.system(size: 18, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            if let badgeText {
                StudentAndroidPastelBadge(text: badgeText, bg: badgeBg,
                                          fg: badgeFg, fontSize: badgeFontSize)
            }
            Spacer()
            if let allDestination {
                NavigationLink {
                    allDestination
                } label: {
                    HStack(spacing: 2) {
                        Text("All")
                            .font(.system(size: 13, weight: .bold))
                        Image(systemName: "chevron.right")
                            .font(.system(size: 13, weight: .bold))
                            .frame(width: 18, height: 18)
                    }
                    .foregroundStyle(AppTheme.brandPrimary)
                }
                .buttonStyle(.plain)
            }
        }
    }
}

// MARK: - Category chips (Android CategoryChipItem exact:
// selected solid #7C3AED + frost sheen, Recent par chhota dot,
// count badge sirf Recent/Free par — dynamic categories par nahi)

struct StudentAndroidChips: View {
    /// count nil = badge nahi (Android dynamic category chips).
    let categories: [(name: String, count: Int?)]
    @Binding var selected: String
    /// Selected category dobara tap = wapas "Recent"
    /// (Android Courses me hai, Apps me nahi).
    var reselectToRecent: Bool = false

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(categories, id: \.name) { category in
                    let isSelected = selected == category.name
                    Button {
                        if reselectToRecent && isSelected && category.name != "Recent" {
                            selected = "Recent"
                        } else {
                            selected = category.name
                        }
                    } label: {
                        HStack(spacing: 6) {
                            if category.name == "Recent" {
                                // Android: 6dp dot (clock icon nahi).
                                Circle()
                                    .fill(isSelected
                                          ? Color.white
                                          : AppTheme.textSecondary)
                                    .frame(width: 6, height: 6)
                            }
                            Text(category.name)
                                .font(.system(size: 13, weight: .bold))
                            if let count = category.count {
                                // Android CategoryCountBadge: 20dp gola.
                                Text("\(count)")
                                    .font(.system(size: 11, weight: .bold))
                                    .foregroundStyle(isSelected
                                                     ? StudentAndroidUI.violet
                                                     : Color(light: 0x1E293B, dark: 0xFFFFFF))
                                    .frame(minWidth: 20, minHeight: 20)
                                    .background(isSelected
                                                ? Color.white
                                                : Color(light: 0xE2E8F0, dark: 0x334155))
                                    .clipShape(Circle())
                            }
                        }
                        .foregroundStyle(isSelected ? .white : AppTheme.textPrimary)
                        .padding(.horizontal, 14)
                        .padding(.vertical, 8)
                        .background(isSelected
                                    ? StudentAndroidUI.violet
                                    : AppTheme.chipUnselectedBackground)
                        .clipShape(Capsule())
                        .overlay {
                            // Android selected chip frost sheen:
                            // upar wale hisse par safed jhalak.
                            if isSelected {
                                Capsule()
                                    .fill(LinearGradient(
                                        stops: [
                                            Gradient.Stop(
                                                color: .white.opacity(0.22),
                                                location: 0
                                            ),
                                            Gradient.Stop(
                                                color: .white.opacity(0.03),
                                                location: 0.4
                                            ),
                                            Gradient.Stop(
                                                color: .clear,
                                                location: 0.65
                                            )
                                        ],
                                        startPoint: .top,
                                        endPoint: .bottom
                                    ))
                            }
                        }
                        .overlay(
                            Capsule().stroke(
                                isSelected
                                    ? Color.white.opacity(0.38)
                                    : AppTheme.chipUnselectedBorder,
                                lineWidth: isSelected ? 0.8 : 1
                            )
                        )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.horizontal, 16)
        }
    }
}

// MARK: - Discount pill (audit §0.7)

struct StudentAndroidDiscountPill: View {
    let percent: Int
    var fontSize: CGFloat = 10

    var body: some View {
        Text("\(percent)% OFF")
            .font(.system(size: fontSize, weight: .bold))
            .foregroundStyle(StudentAndroidUI.green16)
            .padding(.horizontal, 5)
            .padding(.vertical, 2)
            .background(StudentAndroidUI.discountBg)
            .clipShape(RoundedRectangle(cornerRadius: 4, style: .continuous))
    }
}

// MARK: - Course card (audit §4.4-§4.7: full-width, 16:9 banner r20,
// category chip / progress, price+validity, views, Buy/Start button)

struct StudentAndroidCourseCard: View {
    let course: Course

    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @State private var showComingSoon = false

    private var isOwned: Bool {
        repository.studentOwnsCourse(course, user: auth.currentUser)
    }

    private var watchedCount: Int {
        StudentLocalStore.watchedEpisodeIds(courseId: course.id).count
    }

    /// Admin ke selected free episodes (episode.isFree) ki ginti.
    private var freeEpisodeCount: Int {
        course.episodes.filter(\.isFree).count
    }

    private var showProgress: Bool {
        (isOwned || watchedCount > 0) && course.totalEpisodes > 0
    }

    var body: some View {
        Group {
            if course.isComingSoon {
                Button {
                    showComingSoon = true
                } label: {
                    cardContent
                }
                .buttonStyle(.plain)
            } else {
                NavigationLink {
                    StudentCourseDetailView(course: course)
                } label: {
                    cardContent
                }
                .buttonStyle(.plain)
            }
        }
        .alert("Coming Soon", isPresented: $showComingSoon) {
            Button("OK", role: .cancel) {}
        } message: {
            Text("You will be notified as soon as this course is available.")
        }
    }

    private var cardContent: some View {
        VStack(alignment: .leading, spacing: 6) {
            ZStack {
                Color(hex: 0x101216)
                StudentRemoteImage(urlString: course.bannerUrl,
                                   systemFallback: "play.rectangle.fill")
            }
            .frame(maxWidth: .infinity)
            .aspectRatio(16.0 / 9.0, contentMode: .fit)
            .clipped()
            .clipShape(RoundedRectangle(cornerRadius: 20, style: .continuous))

            Text(course.title)
                .font(.system(size: 16, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
                .multilineTextAlignment(.leading)

            HStack(alignment: .top, spacing: 10) {
                leftColumn
                Spacer(minLength: 0)
                rightColumn
            }
        }
        .padding(14)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 26, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 26, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1.5)
        )
        .shadow(color: .black.opacity(0.06), radius: 6, x: 0, y: 2)
        .contentShape(Rectangle())
    }

    @ViewBuilder
    private var leftColumn: some View {
        if showProgress {
            VStack(alignment: .leading, spacing: 4) {
                progressBar
                HStack {
                    Text("Course progress")
                        .font(.system(size: 11, weight: .medium))
                        .foregroundStyle(AppTheme.textSecondary)
                    Spacer()
                    Text("\(watchedCount)/\(course.totalEpisodes)")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                }
            }
            .frame(maxWidth: .infinity, alignment: .leading)
        } else {
            VStack(alignment: .leading, spacing: 4) {
                Text(course.categoryName.isEmpty ? "Video Course" : course.categoryName)
                    .font(.system(size: 10, weight: .semibold))
                    .foregroundStyle(Color(hex: 0x9333EA))
                    .padding(.horizontal, 6)
                    .padding(.vertical, 2)
                    .background(Color(hex: 0xF3E8FF))
                    .clipShape(RoundedRectangle(cornerRadius: 6, style: .continuous))
                priceRow
                Text("Validity : Lifetime")
                    .font(.system(size: 10, weight: .bold))
                    .foregroundStyle(StudentAndroidUI.green16)
                // Selected free episodes guest/non-purchased ko card par
                // hi dikhen, taaki pata chale bina buy kiye kuch free hai.
                if !isOwned && !course.isFree && freeEpisodeCount > 0 {
                    Text("▶ \(freeEpisodeCount) free episode\(freeEpisodeCount == 1 ? "" : "s") available")
                        .font(.system(size: 10, weight: .bold))
                        .foregroundStyle(StudentAndroidUI.green16)
                }
                Text("Full Course Lesson 1/\(course.totalEpisodes <= 1 ? 10 : course.totalEpisodes)")
                    .font(.system(size: 11))
                    .foregroundStyle(AppTheme.textSecondary)
            }
        }
    }

    private var progressBar: some View {
        GeometryReader { geo in
            ZStack(alignment: .leading) {
                RoundedRectangle(cornerRadius: 4, style: .continuous)
                    .fill(Color(hex: 0xD1D5DB))
                RoundedRectangle(cornerRadius: 4, style: .continuous)
                    .fill(Color(hex: 0x6B46C1))
                    .frame(width: geo.size.width
                           * CGFloat(min(watchedCount, course.totalEpisodes))
                           / CGFloat(max(course.totalEpisodes, 1)))
            }
        }
        .frame(height: 6)
    }

    @ViewBuilder
    private var priceRow: some View {
        if course.isFree {
            Text("FREE")
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(StudentAndroidUI.green16)
        } else if course.price <= 0 {
            Text("Coming Soon")
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(StudentAndroidUI.amberDark)
        } else {
            HStack(spacing: 6) {
                Text(StudentFormat.price(course.price))
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                if course.effectiveOriginalPrice > course.price {
                    Text(StudentFormat.price(course.effectiveOriginalPrice))
                        .font(.system(size: 11))
                        .strikethrough()
                        .foregroundStyle(StudentAndroidUI.strikeGrey)
                }
                if course.effectiveDiscountPercent > 0 {
                    StudentAndroidDiscountPill(percent: course.effectiveDiscountPercent)
                }
            }
        }
    }

    private var rightColumn: some View {
        VStack(alignment: .trailing, spacing: 8) {
            HStack(spacing: 4) {
                Image(systemName: "eye.fill")
                    .font(.system(size: 13))
                    .foregroundStyle(Color(hex: 0x6B7280))
                Text(StudentFormat.compactCount(course.viewsCount))
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            Text(actionTitle)
                .font(.system(size: 13.5, weight: .bold))
                .foregroundStyle(.white)
                .padding(.horizontal, 21)
                .padding(.vertical, 7)
                .background(actionColor)
                .clipShape(Capsule())
        }
    }

    private var actionTitle: String {
        if course.isComingSoon { return "Coming Soon" }
        return isOwned || course.isFree ? "Start Now" : "Buy Now"
    }

    private var actionColor: Color {
        if course.isComingSoon { return StudentAndroidUI.amber }
        return isOwned || course.isFree
            ? StudentAndroidUI.greenStart : AppTheme.brandPrimary
    }
}

// MARK: - App card (audit §5.7 compact / §5.8 grid: bada square logo,
// title, Free/Purchased/₹, Validity — category/rating/size nahi)

struct StudentAndroidAppCard: View {
    let app: StoreApp
    var compact: Bool = false
    var width: CGFloat? = nil

    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager

    private var isPurchased: Bool {
        !(app.isFree || app.price <= 0)
            && repository.studentOwnsApp(app, user: auth.currentUser)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: compact ? 10 : 8) {
            logoView
            HStack(spacing: 4) {
                Text(app.title)
                    .font(.system(size: compact ? 13 : 12, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(1)
                    .multilineTextAlignment(.leading)
                if app.isSoftware {
                    Text("💻")
                        .font(.system(size: compact ? 9 : 8))
                        .padding(.horizontal, 4)
                        .padding(.vertical, 2)
                        .background(Color(hex: 0xE0F2FE))
                        .clipShape(RoundedRectangle(cornerRadius: 4,
                                                    style: .continuous))
                }
            }
            VStack(alignment: .leading, spacing: 4) {
                priceLine
                Text("Validity : Lifetime")
                    .font(.system(size: compact ? 10 : 9, weight: .medium))
                    .foregroundStyle(StudentAndroidUI.green16)
            }
            Spacer(minLength: 0)
        }
        .padding(12)
        .frame(width: width)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: compact ? 20 : 22,
                                    style: .continuous))
        .shadow(color: .black.opacity(0.06), radius: 6, x: 0, y: 2)
        .contentShape(Rectangle())
    }

    private var logoView: some View {
        ZStack {
            Color(hex: 0xF3F4F6)
            if app.logo.isEmpty {
                Text(String(app.title.prefix(1)).uppercased())
                    .font(.system(size: 32, weight: .black))
                    .foregroundStyle(StudentAndroidUI.greenDownload)
            } else {
                StudentRemoteImage(urlString: app.logo,
                                   systemFallback: app.isSoftware
                                       ? "laptopcomputer" : "square.grid.2x2.fill")
            }
        }
        .frame(maxWidth: .infinity)
        .aspectRatio(1, contentMode: .fit)
        .clipped()
        .clipShape(RoundedRectangle(cornerRadius: compact ? 16 : 18,
                                    style: .continuous))
    }

    @ViewBuilder
    private var priceLine: some View {
        let size: CGFloat = compact ? 12 : 11
        if app.isFree || app.price <= 0 {
            Text("Free")
                .font(.system(size: size, weight: .bold))
                .foregroundStyle(StudentAndroidUI.green22)
        } else if isPurchased {
            Text("Purchased ✓")
                .font(.system(size: size, weight: .bold))
                .foregroundStyle(StudentAndroidUI.green16)
        } else {
            HStack(spacing: 6) {
                Text(StudentFormat.price(app.price))
                    .font(.system(size: size, weight: .bold))
                    .foregroundStyle(AppTheme.textPrimary)
                if app.effectiveDiscountPercent > 0 {
                    Text("\(app.effectiveDiscountPercent)% OFF")
                        .font(.system(size: compact ? 10 : 9, weight: .bold))
                        .foregroundStyle(StudentAndroidUI.green16)
                }
            }
        }
    }
}

// MARK: - Highlight portrait card (audit §2.10 / §3.8)

struct StudentAndroidHighlightCard: View {
    let item: HighlightItem
    var width: CGFloat? = 96
    var height: CGFloat = 148
    var cornerRadius: CGFloat = 14
    /// All Highlights grid variant: bottom pills "{n} views / {n} likes".
    var allStyle: Bool = false

    private var isLiked: Bool {
        StudentLocalStore.likedHighlightIds().contains(item.id)
    }

    var body: some View {
        ZStack {
            StudentRemoteImage(
                urlString: item.thumbnailUrl.isEmpty ? item.mediaUrl : item.thumbnailUrl,
                systemFallback: "sparkles"
            )
            .frame(width: width ?? 96, height: height)
            .clipped()
            LinearGradient(
                colors: [.black.opacity(0.2), .clear, .black.opacity(0.87)],
                startPoint: .top, endPoint: .bottom
            )
            VStack {
                HStack(alignment: .top) {
                    ZStack {
                        Circle()
                            .fill(Color(hex: 0x25D366))
                            .frame(width: 22, height: 22)
                        Image(systemName: item.isVideo ? "play.fill" : "camera.fill")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundStyle(.white)
                    }
                    Spacer()
                    HStack(spacing: 3) {
                        Image(systemName: "eye.fill")
                            .font(.system(size: 10))
                        Text(StudentFormat.compactCount(item.viewsCount))
                            .font(.system(size: 9, weight: .bold))
                    }
                    .foregroundStyle(.white)
                    .padding(.horizontal, 6)
                    .padding(.vertical, 3)
                    .background(Color.black.opacity(0.45))
                    .clipShape(Capsule())
                }
                Spacer()
                VStack(alignment: .leading, spacing: 3) {
                    Text(item.title.isEmpty ? "Creator Highlight" : item.title)
                        .font(.system(size: allStyle ? 12 : 11, weight: .bold))
                        .foregroundStyle(.white)
                        .lineLimit(2)
                        .multilineTextAlignment(.leading)
                    if allStyle {
                        HStack(spacing: 6) {
                            statPill("\(StudentFormat.compactCount(item.viewsCount)) views")
                            statPill("\(StudentFormat.compactCount(item.likesCount)) likes")
                        }
                    } else {
                        HStack(spacing: 4) {
                            Image(systemName: "eye.fill")
                                .font(.system(size: 9))
                            Text(StudentFormat.compactCount(item.viewsCount))
                            Text("•")
                            Image(systemName: "heart.fill")
                                .font(.system(size: 9))
                                .foregroundStyle(isLiked
                                                 ? Color(hex: 0xE1306C) : .white)
                            Text(StudentFormat.compactCount(item.likesCount))
                        }
                        .font(.system(size: 9, weight: .bold))
                        .foregroundStyle(.white)
                    }
                }
                .frame(maxWidth: .infinity, alignment: .leading)
            }
            .padding(8)
        }
        .frame(width: width, height: height)
        .frame(maxWidth: width == nil ? .infinity : nil)
        .clipped()
        .clipShape(RoundedRectangle(cornerRadius: cornerRadius, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
                .stroke(Color(hex: 0x25D366), lineWidth: 1.8)
        )
        .contentShape(Rectangle())
    }

    private func statPill(_ text: String) -> some View {
        Text(text)
            .font(.system(size: 10, weight: .semibold))
            .foregroundStyle(.white)
            .padding(.horizontal, 7)
            .padding(.vertical, 3)
            .background(Color.black.opacity(0.45))
            .clipShape(Capsule())
    }
}

// MARK: - Prompt post row (audit §2.8 home / §3.6 search variant)

struct StudentAndroidPromptRow: View {
    let post: PromptPost
    /// Search result subtitle variant (§3.6).
    var searchVariant: Bool = false

    private var copyCount: Int {
        post.blocks.filter { $0.type == "cctext" }.count
    }

    private var subtitle: String {
        if searchVariant {
            return copyCount > 0
                ? "\(copyCount) copy prompt\(copyCount == 1 ? "" : "s") • Tap to view"
                : "Tap to view post"
        }
        return "\(copyCount) copy prompt\(copyCount == 1 ? "" : "s")"
    }

    var body: some View {
        HStack(spacing: 12) {
            ZStack {
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .fill(Color.black)
                    .frame(width: 42, height: 42)
                Text(">_" )
                    .font(.system(size: 16, weight: .heavy))
                    .foregroundStyle(Color(hex: 0x34D399))
            }
            VStack(alignment: .leading, spacing: 3) {
                Text(post.title.isEmpty ? "UNTITLED POST" : post.title.uppercased())
                    .font(.system(size: 14, weight: .heavy))
                    .foregroundStyle(AppTheme.textPrimary)
                    .lineLimit(1)
                    .multilineTextAlignment(.leading)
                HStack(spacing: 5) {
                    Circle()
                        .fill(Color(hex: 0x10B981))
                        .frame(width: 6, height: 6)
                    Text(subtitle)
                        .font(.system(size: 11, weight: .semibold))
                        .foregroundStyle(Color(hex: 0x10B981))
                    if !searchVariant {
                        Text("• Tap to view post")
                            .font(.system(size: 11))
                            .foregroundStyle(AppTheme.textSecondary)
                    }
                }
                .lineLimit(1)
            }
            Spacer()
            Image(systemName: "chevron.right")
                .font(.system(size: 20, weight: .semibold))
                .foregroundStyle(StudentAndroidUI.slateMuted)
        }
        .padding(14)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .stroke(StudentAndroidUI.slateBorder, lineWidth: 1)
        )
        .contentShape(Rectangle())
    }
}

// MARK: - Coupon dialog (audit §6.13 app / §7.14 course)

struct StudentCouponSheet: View {
    let itemTitle: String
    let placeholder: String
    let invalidText: String
    let coupon20: String
    let coupon50: String
    let coupon100: String
    let onApply: (Int) -> Void

    @Environment(\.dismiss) private var dismiss
    @State private var code = ""
    @State private var errorText: String?

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            Text("🎟️ Use Coupon Code")
                .font(.system(size: 16, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            Text("Enter coupon code for '\(itemTitle)':")
                .font(.system(size: 13))
                .foregroundStyle(AppTheme.textSecondary)
            TextField(placeholder, text: $code)
                .font(.system(size: 14))
                .textInputAutocapitalization(.characters)
                .autocorrectionDisabled()
                .padding(.horizontal, 12)
                .padding(.vertical, 12)
                .background(AppTheme.surface)
                .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                        .stroke(AppTheme.border, lineWidth: 1)
                )
            if let errorText {
                Text(errorText)
                    .font(.system(size: 12))
                    .foregroundStyle(Color(hex: 0xDC2626))
            }
            HStack(spacing: 12) {
                Spacer()
                Button("Cancel") { dismiss() }
                    .font(.system(size: 14, weight: .semibold))
                    .foregroundStyle(AppTheme.textSecondary)
                Button("Apply Coupon") { apply() }
                    .font(.system(size: 14, weight: .bold))
                    .foregroundStyle(.white)
                    .padding(.horizontal, 18)
                    .padding(.vertical, 10)
                    .background(StudentAndroidUI.greenDownload)
                    .clipShape(RoundedRectangle(cornerRadius: 12,
                                                style: .continuous))
            }
            Spacer(minLength: 0)
        }
        .padding(20)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(AppTheme.background)
        .presentationDetents([.medium])
    }

    private func apply() {
        let entered = code.trimmingCharacters(in: .whitespaces)
        guard !entered.isEmpty else {
            errorText = "Please enter a coupon code"
            return
        }
        let discount: Int
        if !coupon100.isEmpty && entered == coupon100 {
            discount = 100
        } else if !coupon50.isEmpty && entered == coupon50 {
            discount = 50
        } else if !coupon20.isEmpty && entered == coupon20 {
            discount = 20
        } else {
            errorText = invalidText
            return
        }
        dismiss()
        // Sheet dismiss hone ke baad payment sheet present ho.
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.4) {
            onApply(discount)
        }
    }
}

// MARK: - Course tab

struct CoursesView: View {
    var body: some View {
        NavigationStack {
            StudentCoursesListView()
                .toolbar(.hidden, for: .navigationBar)
                .background(StudentSwipeBackEnabler())
        }
        .studentTheme()
    }
}

struct StudentCoursesListView: View {
    @EnvironmentObject private var repository: StoreRepository
    /// Shell header search (ContentView) — in-screen duplicate
    /// search field/navigationTitle hata diya (integration fix).
    @Environment(\.studentShellSearch) private var shellSearch: String
    @State private var selectedCategory = "Recent"

    /// Android StudentScreen Free filter: course free hai YA uske kuch
    /// selected episodes free hain —
    /// `(price == 0 || episodes.any { it.isFree }) && !isComingSoon`.
    /// Pehle iOS sirf course.isFree (price <= 0) dekhta tha, isliye
    /// free-episode wale paid courses Free chip me dikhte hi nahi the.
    /// Android playable rule: selected free episode ya episode 1.
    private func isFreeEpisode(_ episode: CourseEpisode) -> Bool {
        episode.isFree || episode.episodeNumber == 1
    }

    private func hasFreeContent(_ course: Course) -> Bool {
        !course.isComingSoon
            && (course.isFree || course.episodes.contains { $0.isFree })
    }

    /// Android CoursesCategoryBar exact order: Recent (count),
    /// Free (count), phir admin categories (COURSE/BOTH/khaali type,
    /// naam se distinct) bina count ke. Category me ek bhi course
    /// na ho tab bhi chip dikhta hai — pehle iOS count > 0 wale hi
    /// dikhata tha, isliye data khaali/loading me category section
    /// gayab lagta tha. Recent/Free bhi hamesha rehte hain, chahe
    /// count 0 ho.
    private var categoryChips: [(name: String, count: Int?)] {
        var chips: [(name: String, count: Int?)] = [
            ("Recent", repository.courses.count),
            ("Free", repository.courses.filter { hasFreeContent($0) }.count)
        ]
        var seen = Set<String>()
        for category in repository.categories {
            let type = category.type.uppercased()
            guard type == "COURSE" || type == "BOTH" || type.isEmpty
            else { continue }
            let key = category.name
                .trimmingCharacters(in: .whitespaces)
                .lowercased()
            guard !key.isEmpty, seen.insert(key).inserted else { continue }
            chips.append((category.name, nil))
        }
        return chips
    }

    private func matchesCategory(_ course: Course, _ name: String) -> Bool {
        // Android: categoryName equals ignoreCase. Category id wala
        // match extra rakha hai taaki admin rename par bhi course
        // apni category me dikhe.
        if course.categoryName.lowercased() == name.lowercased() {
            return true
        }
        if let category = repository.categories.first(where: {
            $0.name.lowercased() == name.lowercased()
        }) {
            return course.categoryId == category.id
        }
        return false
    }

    private var query: String {
        shellSearch.trimmingCharacters(in: .whitespaces).lowercased()
    }

    private var filteredCourses: [Course] {
        var result = repository.courses
        if selectedCategory == "Free" {
            result = result.filter { hasFreeContent($0) }
        } else if selectedCategory != "Recent" {
            result = result.filter { matchesCategory($0, selectedCategory) }
        }
        if !query.isEmpty {
            result = result.filter {
                $0.title.lowercased().contains(query)
                    || $0.categoryName.lowercased().contains(query)
                    || $0.description.lowercased().contains(query)
            }
        }
        return result
    }

    private var matchedEpisodes: [(course: Course, episode: CourseEpisode)] {
        guard !query.isEmpty else { return [] }
        return repository.courses.flatMap { course in
            course.episodes
                .filter { $0.title.lowercased().contains(query) }
                .map { (course: course, episode: $0) }
        }
    }

    var body: some View {
        VStack(spacing: 0) {
            // Sticky category bar (Android CoursesCategoryBar).
            // Title + search shell header deta hai; filtering
            // shellSearch se hoti hai. Bar hamesha dikhta hai —
            // courses khaali ho tab bhi Recent/Free chips rehte hain.
            StudentAndroidChips(categories: categoryChips,
                                selected: $selectedCategory,
                                reselectToRecent: true)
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
                VStack(alignment: .leading, spacing: 16) {
                    if !matchedEpisodes.isEmpty {
                        matchingEpisodesSection
                    }
                    if filteredCourses.isEmpty {
                        Text("No courses found.")
                            .font(.system(size: 14))
                            .foregroundStyle(StudentAndroidUI.slateText)
                            .frame(maxWidth: .infinity)
                            .padding(40)
                    } else {
                        ForEach(filteredCourses) { course in
                            StudentAndroidCourseCard(course: course)
                        }
                    }
                }
                .padding(.horizontal, 16)
                .padding(.top, 10)
                .padding(.bottom, 100)
            }
        }
        .background(AppTheme.background)
        // navigationTitle nahi — tab root par shell header "Course"
        // title deta hai. Pushed (Home/Profile "All") par shell
        // header hide ho jata hai aur inset 0 milta hai; wahan
        // NavigationStack ka apna back button upar dikhta hai aur
        // category bar uske neeche se shuru hoti hai. Root par
        // category bar header ke neeche se shuru ho, isliye inset
        // yahin andar lagta hai (bahar wala inset stack ke andar
        // pahunchta nahi tha, chips header ke peeche chhup jate the).
        .studentShellHeaderInset()
        .navigationBarTitleDisplayMode(.inline)
        .refreshable {
            await repository.refresh()
        }
    }

    // Audit §4.3: search par matching episodes upar.
    private var matchingEpisodesSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("🎬 Matching Episodes (\(matchedEpisodes.count))")
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            ForEach(Array(matchedEpisodes.prefix(20)), id: \.episode.id) { match in
                NavigationLink {
                    StudentCourseDetailView(course: match.course)
                } label: {
                    HStack(spacing: 12) {
                        Image(systemName: "play.circle.fill")
                            .font(.system(size: 24))
                            .foregroundStyle(AppTheme.brandPrimary)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(match.episode.title)
                                .font(.system(size: 13, weight: .bold))
                                .foregroundStyle(AppTheme.textPrimary)
                                .multilineTextAlignment(.leading)
                            Text("Course: \(match.course.title)")
                                .font(.system(size: 11))
                                .foregroundStyle(AppTheme.textSecondary)
                                .lineLimit(1)
                        }
                        Spacer()
                        // Free episode (selected free ya episode 1, Android
                        // playable rule) par FREE label, warna Watch Now.
                        Text(isFreeEpisode(match.episode) ? "FREE" : "Watch Now")
                            .font(.system(size: 11, weight: .bold))
                            .foregroundStyle(.white)
                            .padding(.horizontal, 10)
                            .padding(.vertical, 4)
                            .background(isFreeEpisode(match.episode)
                                        ? StudentAndroidUI.green16
                                        : StudentAndroidUI.violet)
                            .clipShape(RoundedRectangle(cornerRadius: 8,
                                                        style: .continuous))
                    }
                    .padding(12)
                    .background(AppTheme.surface)
                    .clipShape(RoundedRectangle(cornerRadius: 14,
                                                style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .stroke(Color(light: 0xEFF0F6, dark: 0x2D2D44),
                                    lineWidth: 1)
                    )
                    .contentShape(Rectangle())
                }
                .buttonStyle(.plain)
            }
        }
    }
}
