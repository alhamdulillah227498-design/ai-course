import SwiftUI
import UIKit

// Android ui/theme/{Color,Theme,LiquidGlass}.kt ke exact tokens.
// Android hex format 0xAARRGGBB hai (alpha pehle) — surface/border/chip/
// header/dock sab translucent hain, isliye alpha wala init zaroori hai.
// Values: ui-audit/tokens.md §2 (source se exact copy, guess nahi).
extension Color {
    init(hex: UInt32, alpha: Double = 1.0) {
        let r = Double((hex >> 16) & 0xFF) / 255.0
        let g = Double((hex >> 8) & 0xFF) / 255.0
        let b = Double(hex & 0xFF) / 255.0
        self.init(.sRGB, red: r, green: g, blue: b, opacity: alpha)
    }

    /// Android 0xAARRGGBB (alpha sahit), jaise 0xF7FFFFFF.
    init(argb: UInt32) {
        self.init(
            .sRGB,
            red: Double((argb >> 16) & 0xFF) / 255.0,
            green: Double((argb >> 8) & 0xFF) / 255.0,
            blue: Double(argb & 0xFF) / 255.0,
            opacity: Double((argb >> 24) & 0xFF) / 255.0
        )
    }

    /// Light/dark dono mode ke liye alag hex (Android LocalDarkTheme jaisa).
    init(light: UInt32, dark: UInt32) {
        self.init(UIColor { traits in
            traits.userInterfaceStyle == .dark
                ? UIColor(rgb: dark)
                : UIColor(rgb: light)
        })
    }

    /// Light/dark alag ARGB — alpha bhi mode ke hisaab se (AppColors jaisa).
    init(lightARGB: UInt32, darkARGB: UInt32) {
        self.init(UIColor { traits in
            traits.userInterfaceStyle == .dark
                ? UIColor(argb: darkARGB)
                : UIColor(argb: lightARGB)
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

    convenience init(argb: UInt32) {
        self.init(
            red: CGFloat((argb >> 16) & 0xFF) / 255.0,
            green: CGFloat((argb >> 8) & 0xFF) / 255.0,
            blue: CGFloat(argb & 0xFF) / 255.0,
            alpha: CGFloat((argb >> 24) & 0xFF) / 255.0
        )
    }
}

enum AppTheme {
    // MARK: Brand (Color.kt, mode-independent)
    static let brandPrimary = Color(hex: 0x6C63FF)
    static let brandPurple = Color(hex: 0x8A2BE2)
    static let brandDeepIndigo = Color(hex: 0x4B0082)
    static let brandDarkSidebar = Color(hex: 0x1A1A2E)

    // MARK: Accents (Color.kt)
    static let accentCoral = Color(hex: 0xFF6B6B)
    static let accentCoralDark = Color(hex: 0xEE5D5D)
    static let accentSuccess = Color(hex: 0x00B894)
    static let accentGold = Color(hex: 0xFFD166)

    // MARK: Liquid palette (LiquidGlass.kt IOS27LiquidTokens)
    /// Dock pill / primary liquid button / selected chip ka asal rang.
    static let selectedViolet = Color(hex: 0x7C3AED)
    static let liquidPrimary = Color(hex: 0x6366F1)
    static let liquidViolet = Color(hex: 0x7C3AED)
    static let liquidMagenta = Color(hex: 0xD946EF)
    static let liquidRose = Color(hex: 0xF43F5E)
    static let liquidCyan = Color(hex: 0x06B6D4)
    static let liquidGreen = Color(hex: 0x10B981)
    static let liquidAmber = Color(hex: 0xF59E0B)

    // MARK: Adaptive (Theme.kt AppColors, alpha sahit)
    static let background = Color(light: 0xF6F8FD, dark: 0x090A14)
    static let surface = Color(lightARGB: 0xF7FFFFFF, darkARGB: 0xD014162B)
    static let surfaceElevated = Color(lightARGB: 0xFFFFFFFF, darkARGB: 0xE01E2038)
    static let surfaceVariant = Color(light: 0xEFF2F8, dark: 0x232542)
    static let cardBackground = Color(light: 0xFFFFFF, dark: 0x1E1E2F)
    static let textPrimary = Color(light: 0x1E272E, dark: 0xF8F9FA)
    static let textSecondary = Color(light: 0x57606F, dark: 0xA4B0BE)
    static let textMuted = Color(light: 0x8F9BB3, dark: 0x718093)
    /// Translucent indigo border (grey nahi) — Android AppColors.border.
    static let border = Color(lightARGB: 0x256366F1, darkARGB: 0x35818CF8)
    static let chipBackground = Color(lightARGB: 0x90F1F3F9, darkARGB: 0x80222442)
    static let divider = Color(lightARGB: 0x206366F1, darkARGB: 0x25818CF8)
    static let headerBackground = Color(lightARGB: 0xF0FFFFFF, darkARGB: 0xE0101222)
    static let bottomNavBackground = Color(lightARGB: 0xEBFFFFFF, darkARGB: 0xD40C0E1A)
    static let liquidGlassSurface = Color(lightARGB: 0xEEFFFFFF, darkARGB: 0xC014162B)
    static let liquidGlassBorder = Color(lightARGB: 0x306366F1, darkARGB: 0x40818CF8)
    /// ios27LiquidCard fill (radius 22, border glass gradient neeche).
    static let liquidCardSurface = Color(lightARGB: 0xEEFFFFFF, darkARGB: 0xB814162B)

    // MARK: Color.kt doosra text set (screens dono mix karti hain)
    static let textMain = Color(light: 0x1E293B, dark: 0xF1F5F9)
    static let textSecondaryAlt = Color(light: 0x64748B, dark: 0x94A3B8)
    static let textMutedAlt = Color(light: 0x94A3B8, dark: 0x64748B)
    static let borderLight = Color(light: 0xEFF0F6, dark: 0x2D2D44)
    static let backgroundAlt = Color(light: 0xF4F7FC, dark: 0x0F0F1A)

    // MARK: Shell tokens (header glass + floating dock + search)
    /// StudentScreen header gradient: 80% upar, 40% neeche.
    static let headerTop = Color(lightARGB: 0xCCFFFFFF, darkARGB: 0xCC0E1022)
    static let headerBottom = Color(lightARGB: 0x66FFFFFF, darkARGB: 0x660E1022)
    /// Dock frost 60% (DockFrostLight/Dark), border slate translucent.
    static let dockFrost = Color(lightARGB: 0x99FFFFFF, darkARGB: 0x99121528)
    static let dockBorder = Color(lightARGB: 0x22475569, darkARGB: 0x55475569)
    /// Dock unselected icon tint (= Color.kt TextSecondary).
    static let dockUnselected = Color(light: 0x64748B, dark: 0x94A3B8)
    /// Header search field container.
    static let searchFieldBackground = Color(lightARGB: 0xF2FFFFFF, darkARGB: 0xD016182E)
    /// Category chip unselected bg/border (selected = selectedViolet).
    static let chipUnselectedBackground = Color(lightARGB: 0xB8FFFFFF, darkARGB: 0x351E2238)
    static let chipUnselectedBorder = Color(lightARGB: 0x206366F1, darkARGB: 0x25818CF8)

    // MARK: Liquid Glass (iOS 16-safe approximation, native glass API nahi)
    /// Glass ke upar halka brand tint — material blur ke saath milta hai.
    static let glassBrandTint = Color(lightARGB: 0x146366F1, darkARGB: 0x1F818CF8)
    /// Glass ki patli bright border (specular gradient ke neeche wali layer).
    static let glassBorder = Color(lightARGB: 0x59FFFFFF, darkARGB: 0x33818CF8)
    /// Dock/header ke neeche soft shadow rang — neutral kala, violet
    /// tint nahi (purple footer wali feeling yahin se bhi aati thi).
    static let glassShadow = Color(lightARGB: 0x24000000, darkARGB: 0x66000000)

    // MARK: Material3 scheme (Theme.kt Light/DarkColorScheme)
    static let materialPrimary = Color(light: 0x6C63FF, dark: 0x8178FF)
    static let materialPrimaryContainer = Color(light: 0xECEBFF, dark: 0x2D235C)
    static let materialOnPrimaryContainer = Color(light: 0x4B0082, dark: 0xE4E1FF)
    static let materialSecondary = Color(light: 0x8A2BE2, dark: 0xA755F7)
    static let materialOutline = Color(light: 0xE5E7EB, dark: 0x2D2D46)
    static let materialOutlineVariant = Color(light: 0xEFF2F6, dark: 0x222238)

    // MARK: Hardcoded status palette (Android me bhi adaptive nahi hai)
    static let statusGreen = Color(hex: 0x16A34A)
    static let statusGreenDark = Color(hex: 0x00875A)
    static let freeGreen = Color(hex: 0x22C55E)
    static let greenBackground = Color(hex: 0xDCFCE7)
    static let violetBackground = Color(hex: 0xEDE9FE)
    static let slateBackground = Color(hex: 0xF1F5F9)
    static let slateBorder = Color(hex: 0xE2E8F0)
    static let amberText = Color(hex: 0xD97706)
    static let amberBackground = Color(hex: 0xFEF3C7)
    static let redText = Color(hex: 0xDC2626)
    static let redBackground = Color(hex: 0xFEE2E2)
    static let strikeGray = Color(hex: 0x9CA3AF)
    /// Theme toggle moon fill (Theme.kt).
    static let moonFill = Color(hex: 0xA5B4FC)

    // MARK: Dark variants (Color.kt consts)
    static let darkBackground = Color(hex: 0x12121E)
    static let darkSurface = Color(hex: 0x1E1E2F)
    static let darkBorder = Color(hex: 0x2D2D44)

    // MARK: Gradients
    /// Brand gradient: BrandPurple -> BrandPrimary, TL->BR
    /// (Android Auth/Admin/MainActivity order; ulta mat karo).
    static let brandGradient = LinearGradient(
        colors: [brandPurple, brandPrimary],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )

    /// Sirf ek Admin card ke liye Android me ulta order hai.
    static let brandGradientReversed = LinearGradient(
        colors: [brandPrimary, brandPurple],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )

    /// LiquidPillGradient (horizontal).
    static let liquidPillGradient = LinearGradient(
        colors: [
            Color(hex: 0x6366F1), Color(hex: 0x8B5CF6),
            Color(hex: 0xD946EF), Color(hex: 0xEC4899)
        ],
        startPoint: .leading,
        endPoint: .trailing
    )

    /// Avatar violet gradient (StudentScreen).
    static let avatarGradient = LinearGradient(
        colors: [Color(hex: 0x7C3AED), Color(hex: 0x9333EA)],
        startPoint: .topLeading,
        endPoint: .bottomTrailing
    )

    /// Header glass vertical gradient (80% -> 40%).
    static let headerGradient = LinearGradient(
        colors: [headerTop, headerBottom],
        startPoint: .top,
        endPoint: .bottom
    )

    /// Liquid card border gradient (GlassBorderLight/Dark, (0,0)->(300,300)).
    static func glassBorderGradient(isDark: Bool) -> LinearGradient {
        if isDark {
            return LinearGradient(
                colors: [
                    Color(argb: 0xA5FFFFFF), Color(argb: 0x60818CF8),
                    Color(argb: 0x4038BDF8), Color(argb: 0x55D946EF),
                    Color(argb: 0x80FFFFFF)
                ],
                startPoint: .topLeading,
                endPoint: .bottomTrailing
            )
        }
        return LinearGradient(
            colors: [
                Color(argb: 0xD8FFFFFF), Color(argb: 0x65818CF8),
                Color(argb: 0x4506B6D4), Color(argb: 0xA5FFFFFF)
            ],
            startPoint: .topLeading,
            endPoint: .bottomTrailing
        )
    }

    /// White sheen overlay (liquid glass): upar halki safed chamak,
    /// height ke diye hue hisse tak fade. Android me blur nahi hai —
    /// translucent fill + ye sheen hi asal effect hai.
    static func sheenGradient(topAlpha: Double, midAlpha: Double) -> LinearGradient {
        LinearGradient(
            stops: [
                Gradient.Stop(color: .white.opacity(topAlpha), location: 0),
                Gradient.Stop(color: .white.opacity(midAlpha), location: 0.35),
                Gradient.Stop(color: .clear, location: 0.65)
            ],
            startPoint: .top,
            endPoint: .bottom
        )
    }

    // MARK: Radius / spacing / type scale
    /// Android dominant card radius 12, phir 10; liquid/sheet 22.
    static let cardRadius: CGFloat = 12
    static let innerRadius: CGFloat = 10
    static let smallRadius: CGFloat = 8
    static let mediumRadius: CGFloat = 16
    static let largeRadius: CGFloat = 20
    static let liquidRadius: CGFloat = 22

    /// Padding scale (16 dominant, phir 14/12/20/18).
    static let spacing4: CGFloat = 4
    static let spacing6: CGFloat = 6
    static let spacing8: CGFloat = 8
    static let spacing10: CGFloat = 10
    static let spacing12: CGFloat = 12
    static let spacing14: CGFloat = 14
    static let spacing16: CGFloat = 16
    static let spacing18: CGFloat = 18
    static let spacing20: CGFloat = 20
    static let spacing24: CGFloat = 24

    /// Android UI 11-13sp Bold dominant hai — SwiftUI text styles
    /// (headline/subheadline) usse bade hain, ye sizes use karo.
    static func font(_ size: CGFloat, _ weight: Font.Weight = .bold) -> Font {
        .system(size: size, weight: weight)
    }
}

// MARK: - Liquid Glass (iOS 16-safe: material + specular + inner glow)
//
// Native iOS 26/27 Liquid Glass API deployment target (iOS 16) par
// available nahi hai, isliye wahi transparent frosted look in layers
// se banta hai (koi solid purple fill nahi, tint sirf halki jhalak):
//   1. .ultraThinMaterial — peeche ka content blur hokar dikhta hai
//   2. white frost gradient — upar halka zyada, neeche saaf (depth)
//   3. diagonal sheen — top-leading se aati roshni ki jhalak
//   4. tint gradient — caller ka halka rang glass ke andar
//   5. inner glow — top edge ke andar soft safed roshni (blurred stroke)
//   6. specular stroke — top edge par bright highlight, bottom par halki
//      reflection, beech me lagbhag gayab (asli glass kinara aisa hi hota hai)
//   7. neutral soft shadow — sirf background shape par, text par nahi
// Sab API iOS 15/16 ke hain (Material fill, gradient stroke, mask).

/// Kisi bhi shape ke peeche liquid-glass background.
/// Header (Rectangle), dock/pill/chip (Capsule), icon button (Circle)
/// sab isi ko use karte hain taaki look ek jaisa rahe.
struct LiquidGlassBackground<S: Shape>: View {
    var shape: S
    /// Glass ke andar ka rang (halki jhalak ke liye, solid fill nahi).
    var tint: Color = .clear
    /// Tint kitna gehra: dock/header ~0.03, selected tab pill ~0.16.
    var tintOpacity: Double = 0.12
    var shadowRadius: CGFloat = 18
    var shadowY: CGFloat = 8
    var shadowOpacity: Double = 1.0

    @Environment(\.colorScheme) private var colorScheme
    private var isDark: Bool { colorScheme == .dark }

    var body: some View {
        shape
            .fill(.ultraThinMaterial)
            .overlay {
                // Frosted white depth: upar halka roshan, neeche
                // saaf taaki peeche ka content dikhe (milky nahi).
                shape.fill(
                    LinearGradient(
                        stops: [
                            Gradient.Stop(
                                color: .white.opacity(isDark ? 0.10 : 0.24),
                                location: 0
                            ),
                            Gradient.Stop(
                                color: .white.opacity(isDark ? 0.03 : 0.08),
                                location: 0.45
                            ),
                            Gradient.Stop(color: .clear, location: 0.8),
                            // Neeche halki gehrai — glass ki motai
                            // ka ehsaas (refraction jaisa).
                            Gradient.Stop(
                                color: .black.opacity(isDark ? 0.10 : 0.04),
                                location: 1
                            )
                        ],
                        startPoint: .top,
                        endPoint: .bottom
                    )
                )
            }
            .overlay {
                // Diagonal sheen: upar-left se padti roshni.
                shape.fill(
                    LinearGradient(
                        stops: [
                            Gradient.Stop(
                                color: .white.opacity(isDark ? 0.10 : 0.16),
                                location: 0
                            ),
                            Gradient.Stop(color: .clear, location: 0.45)
                        ],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
            }
            .overlay {
                // Tint diagonal — glass ke andar halki jhalak.
                shape.fill(
                    LinearGradient(
                        colors: [
                            tint.opacity(tintOpacity),
                            tint.opacity(tintOpacity * 0.6)
                        ],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing
                    )
                )
            }
            .overlay {
                // Inner glow: top kinare ke andar soft roshni.
                // Blurred stroke ko shape se mask kiya hai taaki glow
                // bahar na nikle; offset se roshni upar ki taraf rehti hai.
                shape
                    .stroke(Color.white.opacity(isDark ? 0.40 : 0.70),
                            lineWidth: 10)
                    .blur(radius: 8)
                    .offset(y: 5)
                    .mask { shape }
            }
            .overlay {
                // Specular highlight border: upar bright, beech me halka,
                // neeche halki reflection.
                shape.stroke(
                    LinearGradient(
                        stops: [
                            Gradient.Stop(
                                color: .white.opacity(isDark ? 0.65 : 0.95),
                                location: 0
                            ),
                            Gradient.Stop(
                                color: .white.opacity(isDark ? 0.12 : 0.22),
                                location: 0.35
                            ),
                            Gradient.Stop(
                                color: AppTheme.glassBorder,
                                location: 0.7
                            ),
                            Gradient.Stop(
                                color: .white.opacity(isDark ? 0.28 : 0.50),
                                location: 1
                            )
                        ],
                        startPoint: .top,
                        endPoint: .bottom
                    ),
                    lineWidth: 1
                )
            }
            .shadow(
                color: AppTheme.glassShadow.opacity(shadowOpacity),
                radius: shadowRadius,
                x: 0,
                y: shadowY
            )
    }
}

extension View {
    /// Content ke peeche liquid-glass shape (header bar, dock, pill...).
    func liquidGlass<S: Shape>(
        _ shape: S,
        tint: Color = AppTheme.brandPrimary,
        tintOpacity: Double = 0.10,
        shadowRadius: CGFloat = 18,
        shadowY: CGFloat = 8,
        shadowOpacity: Double = 1.0
    ) -> some View {
        background {
            LiquidGlassBackground(
                shape: shape,
                tint: tint,
                tintOpacity: tintOpacity,
                shadowRadius: shadowRadius,
                shadowY: shadowY,
                shadowOpacity: shadowOpacity
            )
        }
    }

    /// Floating capsule dock / selected pill / chip ke liye.
    func liquidGlassCapsule(
        tint: Color = AppTheme.brandPrimary,
        tintOpacity: Double = 0.10,
        shadowRadius: CGFloat = 18,
        shadowY: CGFloat = 8,
        shadowOpacity: Double = 1.0
    ) -> some View {
        liquidGlass(
            Capsule(style: .continuous),
            tint: tint,
            tintOpacity: tintOpacity,
            shadowRadius: shadowRadius,
            shadowY: shadowY,
            shadowOpacity: shadowOpacity
        )
    }

    /// Header ke gol icon buttons (search/bell/theme/back) ke liye.
    func liquidGlassCircle(
        tint: Color = AppTheme.brandPrimary,
        tintOpacity: Double = 0.08
    ) -> some View {
        liquidGlass(
            Circle(),
            tint: tint,
            tintOpacity: tintOpacity,
            shadowRadius: 8,
            shadowY: 3,
            shadowOpacity: 0.55
        )
    }
}

// MARK: - Ambient orbs background (ios27LiquidBackground)

/// Base background + do radial ambient orbs (light: indigo/pink,
/// dark: indigo/violet). Translucent surface ka depth isi se banta hai.
struct AppAmbientBackground: View {
    @Environment(\.colorScheme) private var colorScheme

    var body: some View {
        GeometryReader { geo in
            let w = geo.size.width
            let h = geo.size.height
            let isDark = colorScheme == .dark
            ZStack {
                AppTheme.background
                RadialGradient(
                    colors: [
                        Color(argb: isDark ? 0x184F46E5 : 0x0F6366F1),
                        .clear
                    ],
                    center: UnitPoint(x: 0.85, y: isDark ? 0.15 : 0.12),
                    startRadius: 0,
                    endRadius: (isDark ? 0.75 : 0.7) * w
                )
                RadialGradient(
                    colors: [
                        Color(argb: isDark ? 0x147C3AED : 0x0DEC4899),
                        .clear
                    ],
                    center: UnitPoint(x: 0.15, y: 0.65),
                    startRadius: 0,
                    endRadius: (isDark ? 0.8 : 0.75) * w
                )
            }
            .frame(width: w, height: h)
        }
    }
}

// MARK: - Card shadow (Android elevation 2dp jaisa)

extension View {
    /// Card elevation 2dp ka SwiftUI approximation
    /// (exact Compose->SwiftUI conversion nahi hota).
    func appCardShadow() -> some View {
        shadow(color: .black.opacity(0.08), radius: 4, x: 0, y: 2)
    }
}

// MARK: - Keyboard dismiss
//
// Back navigation / tab change / sheet dismiss par keyboard open reh
// jata tha. Ye helper har jagah se first responder resign karta hai;
// scroll par band karne ke liye root par scrollDismissesKeyboard lagta
// hai (ContentView/AdminDashboard), jo andar ke saare ScrollViews par
// environment se apply hota hai.
enum KeyboardDismisser {
    static func dismiss() {
        UIApplication.shared.sendAction(
            #selector(UIResponder.resignFirstResponder),
            to: nil, from: nil, for: nil)
    }
}

extension View {
    /// Screen/sheet band hote hi keyboard bhi band.
    func dismissKeyboardOnDisappear() -> some View {
        onDisappear { KeyboardDismisser.dismiss() }
    }
}
