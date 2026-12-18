import SwiftUI
import UIKit

// Android ui/theme/Color.kt + Theme.kt (AppColors) se liye gaye hex colors.
extension Color {
    init(hex: UInt32, alpha: Double = 1.0) {
        let r = Double((hex >> 16) & 0xFF) / 255.0
        let g = Double((hex >> 8) & 0xFF) / 255.0
        let b = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: r, green: g, blue: b, opacity: alpha)
    }

    /// Light/dark dono mode ke liye alag hex (Android LocalDarkTheme jaisa).
    init(light: UInt32, dark: UInt32) {
        self.init(UIColor { traits in
            traits.userInterfaceStyle == .dark
                ? UIColor(rgb: dark)
                : UIColor(rgb: light)
        })
    }
}

private extension UIColor {
    convenience init(rgb: UInt32) {
        self.init(
            red: CGFloat((rgb >> 16) & 0xFF) / 255.0,
            green: CGFloat((rgb >> 8) & 0xFF) / 255.0,
            blue: CGFloat(rgb & 0xFF) / 255.0,
            alpha: 1.0
        )
    }
}

enum AppTheme {
    // Brand (Color.kt)
    static let brandPrimary = Color(hex: 0x6C63FF)
    static let brandPurple = Color(hex: 0x8A2BE2)
    static let brandDeepIndigo = Color(hex: 0x4B0082)
    static let brandDarkSidebar = Color(hex: 0x1A1A2E)

    // Accents (Color.kt)
    static let accentCoral = Color(hex: 0xFF6B6B)
    static let accentCoralDark = Color(hex: 0xEE5D5D)
    static let accentSuccess = Color(hex: 0x00B894)
    static let accentGold = Color(hex: 0xFFD166)

    // Adaptive (Theme.kt AppColors)
    static let background = Color(light: 0xF6F8FD, dark: 0x090A14)
    static let surface = Color(light: 0xFFFFFF, dark: 0x14162B)
    static let surfaceElevated = Color(light: 0xFFFFFF, dark: 0x1E2038)
    static let surfaceVariant = Color(light: 0xEFF2F8, dark: 0x232542)
    static let cardBackground = Color(light: 0xFFFFFF, dark: 0x1E1E2F)
    static let textPrimary = Color(light: 0x1E272E, dark: 0xF8F9FA)
    static let textSecondary = Color(light: 0x57606F, dark: 0xA4B0BE)
    static let textMuted = Color(light: 0x8F9BB3, dark: 0x718093)
    static let border = Color(light: 0xEFF0F6, dark: 0x2D2D44)
    static let chipBackground = Color(light: 0xF1F3F9, dark: 0x222442)

    // Dark variants (Color.kt)
    static let darkBackground = Color(hex: 0x12121E)
    static let darkSurface = Color(hex: 0x1E1E2F)
    static let darkBorder = Color(hex: 0x2D2D44)

    /// Brand gradient (primary -> purple), buttons/headers ke liye.
    static let brandGradient = LinearGradient(
        colors: [brandPrimary, brandPurple],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )
}
