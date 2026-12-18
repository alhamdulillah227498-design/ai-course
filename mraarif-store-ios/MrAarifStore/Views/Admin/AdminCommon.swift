import SwiftUI
import UIKit

// Admin sections ke shared UI helpers — Android Material components ki SwiftUI parity.
// Naye exact hex colors yahin file-local palette me hain (Theme.swift alag editor ke paas hai).

enum AdminPalette {
    static let drawerBg = Color(hex: 0x1A1A2E)
    static let drawerDivider = Color(hex: 0x2A2A44)
    static let drawerUnselected = Color(hex: 0xCCCCCC)
    static let drawerSubtitle = Color(hex: 0xE0E0FF)
    static let darkHeader = Color(hex: 0x1E1B4B)
    static let darkHeaderSubtitle = Color(hex: 0xC7D2FE)
    static let kpiTitle = Color(hex: 0xDCD6FF)
    static let kpiSubtitle = Color(hex: 0xA5B4FC)
    static let revenueGreen = Color(hex: 0x10B981)
    static let downloadsBlue = Color(hex: 0x38BDF8)
    static let courseAmber = Color(hex: 0xF59E0B)
    static let promptViolet = Color(hex: 0xA78BFA)
    static let liveGreen = Color(hex: 0x34D399)
    static let saveAllIndigo = Color(hex: 0x6366F1)
    static let quickApp = Color(hex: 0x6C5CE7)
    static let quickSoftware = Color(hex: 0x0284C7)
    static let quickStory = Color(hex: 0xE1306C)
    static let greenButton = Color(hex: 0x16A34A)
    static let tealButton = Color(hex: 0x00897B)
    static let previewGreenText = Color(hex: 0x0A8F3D)
    static let textMain = Color(light: 0x1E293B, dark: 0xF1F5F9)
    static let textSlate = Color(light: 0x64748B, dark: 0x94A3B8)
    static let slateBorder = Color(hex: 0xE2E8F0)
    static let slateBg = Color(hex: 0xF1F5F9)
    static let violetBg = Color(hex: 0xEDE9FE)
    static let greenBg = Color(hex: 0xDCFCE7)
    static let greenText = Color(hex: 0x15803D)
    static let amberBg = Color(hex: 0xFEF3C7)
    static let amberText = Color(hex: 0xD97706)
    static let redIcon = Color(hex: 0xEF4444)
    static let utrBg = Color(hex: 0xF3F0FF)
    static let onlineGreen = Color(hex: 0x4CAF50)
    static let errorRed = Color(hex: 0xFF5252)
    static let sqlGreen = Color(hex: 0x81C784)
    static let cardBorder = Color(light: 0x6366F1, dark: 0x818CF8)
}

enum AdminFormat {
    /// Android "₹%.0f" — dashboard/analytics amounts, bina decimals/commas.
    static func rupeesInt(_ value: Double) -> String {
        "₹\(Int64(value.rounded()))"
    }

    static func rupees(_ value: Double) -> String {
        if value == value.rounded() {
            return "₹\(Int64(value))"
        }
        return String(format: "₹%.2f", value)
    }

    /// Android formatStatNumber: 999 / 1.5K / 2.0M
    static func compact(_ value: Int64) -> String {
        let v = Double(value)
        if value >= 1_000_000 {
            return String(format: "%.1fM", v / 1_000_000)
        }
        if value >= 1_000 {
            return String(format: "%.1fK", v / 1_000)
        }
        return "\(value)"
    }

    static func dateTime(_ millis: Int64) -> String {
        guard millis > 0 else { return "" }
        let formatter = DateFormatter()
        formatter.dateStyle = .medium
        formatter.timeStyle = .short
        return formatter.string(from: Date(timeIntervalSince1970: TimeInterval(millis) / 1000))
    }

    /// Android "hh:mm a"
    static func timeOnly(_ millis: Int64) -> String {
        guard millis > 0 else { return "" }
        let formatter = DateFormatter()
        formatter.dateFormat = "hh:mm a"
        return formatter.string(from: Date(timeIntervalSince1970: TimeInterval(millis) / 1000))
    }

    /// Android "dd MMM yyyy"
    static func fullDate(_ millis: Int64) -> String {
        guard millis > 0 else { return "" }
        let formatter = DateFormatter()
        formatter.dateFormat = "dd MMM yyyy"
        return formatter.string(from: Date(timeIntervalSince1970: TimeInterval(millis) / 1000))
    }

    /// Android "dd MMM yyyy, hh:mm a"
    static func fullDateTime(_ millis: Int64) -> String {
        guard millis > 0 else { return "" }
        let formatter = DateFormatter()
        formatter.dateFormat = "dd MMM yyyy, hh:mm a"
        return formatter.string(from: Date(timeIntervalSince1970: TimeInterval(millis) / 1000))
    }

    static func dayLabel(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "dd MMM"
        return formatter.string(from: date)
    }

    static func fullDayLabel(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "dd MMM yyyy"
        return formatter.string(from: date)
    }

    /// Android downloadsCount text ("10K+", "1.5M") ko number me badlo (analytics ke liye).
    static func parseCount(_ text: String) -> Int64 {
        let cleaned = text.trimmingCharacters(in: .whitespaces)
            .replacingOccurrences(of: "+", with: "")
            .replacingOccurrences(of: ",", with: "")
        let upper = cleaned.uppercased()
        var multiplier: Double = 1
        var numberPart = upper
        if upper.hasSuffix("K") { multiplier = 1_000; numberPart = String(upper.dropLast()) }
        if upper.hasSuffix("M") { multiplier = 1_000_000; numberPart = String(upper.dropLast()) }
        guard let value = Double(numberPart) else { return 0 }
        return Int64(value * multiplier)
    }

    static func copyToClipboard(_ text: String) {
        UIPasteboard.general.string = text
    }
}

// MARK: - Card / stat / empty state

struct AdminCard<Content: View>: View {
    var title: String? = nil
    var subtitle: String? = nil
    var radius: CGFloat = 16
    var padding: CGFloat = 16
    @ViewBuilder var content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            if let title {
                VStack(alignment: .leading, spacing: 2) {
                    Text(title)
                        .font(.system(size: 17, weight: .bold))
                        .foregroundColor(AppTheme.textPrimary)
                    if let subtitle {
                        Text(subtitle)
                            .font(.system(size: 12))
                            .foregroundColor(AppTheme.textSecondary)
                    }
                }
            }
            content
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(padding)
        .background(AppTheme.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: radius))
        .overlay(
            RoundedRectangle(cornerRadius: radius)
                .stroke(AdminPalette.cardBorder.opacity(0.18), lineWidth: 1)
        )
        .shadow(color: Color.black.opacity(0.06), radius: 4, x: 0, y: 2)
    }
}

/// Android dashboard stat card: center-aligned, 44dp circle icon, 24sp value, 12sp label.
struct AdminStatCard: View {
    let title: String
    let value: String
    var subtitle: String = ""
    let systemImage: String
    var color: Color = AppTheme.brandPrimary
    var iconBg: Color = AdminPalette.violetBg
    var valueColor: Color? = nil

    var body: some View {
        VStack(spacing: 6) {
            ZStack {
                Circle()
                    .fill(iconBg)
                    .frame(width: 44, height: 44)
                Image(systemName: systemImage)
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundColor(color)
            }
            Text(value)
                .font(.system(size: 24, weight: .bold))
                .foregroundColor(valueColor ?? AdminPalette.textMain)
                .lineLimit(1)
                .minimumScaleFactor(0.6)
            Text(title)
                .font(.system(size: 12))
                .foregroundColor(AdminPalette.textSlate)
            if !subtitle.isEmpty {
                Text(subtitle)
                    .font(.system(size: 11))
                    .foregroundColor(AppTheme.textMuted)
                    .lineLimit(1)
            }
        }
        .frame(maxWidth: .infinity)
        .padding(18)
        .background(AppTheme.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: 18))
        .overlay(
            RoundedRectangle(cornerRadius: 18)
                .stroke(AdminPalette.cardBorder.opacity(0.18), lineWidth: 1)
        )
        .shadow(color: Color.black.opacity(0.06), radius: 4, x: 0, y: 2)
    }
}

struct AdminEmptyState: View {
    let message: String
    var systemImage: String? = nil

    var body: some View {
        VStack(spacing: 10) {
            if let systemImage {
                Image(systemName: systemImage)
                    .font(.system(size: 36))
                    .foregroundColor(AppTheme.textMuted)
            }
            Text(message)
                .font(.system(size: 14))
                .foregroundColor(AppTheme.textSecondary)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 32)
    }
}

// MARK: - Badges / chips / icon buttons

/// Android chhota badge: radius 6, padding 6x2, 11 bold (capsule nahi).
struct AdminBadge: View {
    let text: String
    let bg: Color
    let fg: Color
    var radius: CGFloat = 6
    var fontSize: CGFloat = 11

    var body: some View {
        Text(text)
            .font(.system(size: fontSize, weight: .bold))
            .foregroundColor(fg)
            .padding(.horizontal, 6)
            .padding(.vertical, 2)
            .background(bg)
            .clipShape(RoundedRectangle(cornerRadius: radius))
    }
}

struct AdminStatusChip: View {
    let text: String
    let color: Color

    var body: some View {
        Text(text)
            .font(.system(size: 11, weight: .bold))
            .foregroundColor(color)
            .padding(.horizontal, 10)
            .padding(.vertical, 4)
            .background(color.opacity(0.15))
            .clipShape(RoundedRectangle(cornerRadius: 8))
    }

    /// Android payment badge exact colors.
    static func payment(_ status: String) -> some View {
        switch status.uppercased() {
        case "APPROVED":
            return AdminBadge(text: status, bg: Color(hex: 0xE8F5E9), fg: AppTheme.accentSuccess, radius: 8)
        case "REJECTED":
            return AdminBadge(text: status, bg: Color(hex: 0xFFEBEE), fg: AppTheme.accentCoral, radius: 8)
        default:
            return AdminBadge(text: status, bg: Color(hex: 0xFFF8E1), fg: Color(hex: 0xF57F17), radius: 8)
        }
    }
}

/// Android icon-only action (edit/delete) — koi border/label nahi.
struct AdminIconButton: View {
    let systemImage: String
    var color: Color = AppTheme.brandPrimary
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            Image(systemName: systemImage)
                .font(.system(size: 18))
                .foregroundColor(color)
                .frame(width: 36, height: 36)
                .contentShape(Rectangle())
        }
        .buttonStyle(.plain)
    }
}

/// Android Enabled/Disabled pill + Switch combo.
struct AdminEnabledControl: View {
    @Binding var isOn: Bool
    var tint: Color = AppTheme.brandPrimary

    var body: some View {
        HStack(spacing: 8) {
            Button {
                isOn.toggle()
            } label: {
                HStack(spacing: 5) {
                    Circle()
                        .fill(isOn ? AdminPalette.greenButton : AdminPalette.textSlate)
                        .frame(width: 7, height: 7)
                    Text(isOn ? "Enabled" : "Disabled")
                        .font(.system(size: 11, weight: .bold))
                        .foregroundColor(isOn ? AdminPalette.greenButton : AdminPalette.textSlate)
                }
                .padding(.horizontal, 10)
                .padding(.vertical, 5)
                .background(isOn ? AdminPalette.greenBg : AdminPalette.slateBg)
                .clipShape(Capsule())
            }
            .buttonStyle(.plain)
            Toggle("", isOn: $isOn)
                .labelsHidden()
                .tint(tint)
        }
    }
}

/// Android horizontal pill filter row (selected BrandPrimary, unselected slate).
struct AdminFilterPills: View {
    let options: [String]
    @Binding var selection: String

    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(spacing: 8) {
                ForEach(options, id: \.self) { option in
                    let selected = selection == option
                    Button {
                        selection = option
                    } label: {
                        Text(option)
                            .font(.system(size: 12, weight: .bold))
                            .foregroundColor(selected ? .white : AdminPalette.textSlate)
                            .padding(.horizontal, 14)
                            .padding(.vertical, 8)
                            .background(selected ? AppTheme.brandPrimary : AppTheme.cardBackground)
                            .clipShape(RoundedRectangle(cornerRadius: 20))
                            .overlay(
                                RoundedRectangle(cornerRadius: 20)
                                    .stroke(selected ? Color.clear : AdminPalette.slateBorder, lineWidth: 1)
                            )
                    }
                    .buttonStyle(.plain)
                }
            }
            .padding(.vertical, 2)
        }
    }
}

// MARK: - Form fields (Android OutlinedTextField: radius 12 outline box)

struct AdminTextField: View {
    let label: String
    @Binding var text: String
    var placeholder: String = ""
    var keyboard: UIKeyboardType = .default
    var autocapitalization: TextInputAutocapitalization = .sentences

    var body: some View {
        VStack(alignment: .leading, spacing: 3) {
            if !label.isEmpty {
                Text(label)
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(AppTheme.textSecondary)
            }
            TextField(placeholder, text: $text)
                .font(.system(size: 14))
                .foregroundColor(AppTheme.textPrimary)
                .keyboardType(keyboard)
                .textInputAutocapitalization(autocapitalization)
                .autocorrectionDisabled(keyboard == .URL || keyboard == .emailAddress)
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

struct AdminTextEditor: View {
    let label: String
    @Binding var text: String
    var placeholder: String = ""
    var minHeight: CGFloat = 80

    var body: some View {
        VStack(alignment: .leading, spacing: 3) {
            if !label.isEmpty {
                Text(label)
                    .font(.system(size: 11, weight: .bold))
                    .foregroundColor(AppTheme.textSecondary)
            }
            ZStack(alignment: .topLeading) {
                if text.isEmpty && !placeholder.isEmpty {
                    Text(placeholder)
                        .font(.system(size: 14))
                        .foregroundColor(AppTheme.textMuted)
                        .padding(.horizontal, 12)
                        .padding(.vertical, 12)
                }
                TextEditor(text: $text)
                    .font(.system(size: 14))
                    .foregroundColor(AppTheme.textPrimary)
                    .frame(minHeight: minHeight)
                    .padding(.horizontal, 8)
                    .padding(.vertical, 4)
                    .scrollContentBackground(.hidden)
            }
            .background(AppTheme.cardBackground)
            .clipShape(RoundedRectangle(cornerRadius: 12))
            .overlay(
                RoundedRectangle(cornerRadius: 12)
                    .stroke(AppTheme.border, lineWidth: 1)
            )
        }
    }
}

/// Android search field: leading search icon, trailing clear, radius 12.
struct AdminSearchField: View {
    let placeholder: String
    @Binding var text: String
    var iconColor: Color = AppTheme.textMuted

    var body: some View {
        HStack(spacing: 8) {
            Image(systemName: "magnifyingglass")
                .font(.system(size: 15))
                .foregroundColor(iconColor)
            TextField(placeholder, text: $text)
                .font(.system(size: 14))
                .foregroundColor(AppTheme.textPrimary)
                .autocorrectionDisabled()
            if !text.isEmpty {
                Button {
                    text = ""
                } label: {
                    Image(systemName: "xmark.circle.fill")
                        .font(.system(size: 15))
                        .foregroundColor(AppTheme.textMuted)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 12)
        .padding(.vertical, 12)
        .background(AppTheme.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: 12))
        .overlay(
            RoundedRectangle(cornerRadius: 12)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }
}

/// Android primary button: height 48, radius 12, bold.
struct AdminSaveButton: View {
    let title: String
    var isSaving: Bool = false
    var isDisabled: Bool = false
    var color: Color = AppTheme.brandPrimary
    var systemImage: String? = nil
    var height: CGFloat = 48
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack(spacing: 8) {
                if isSaving {
                    ProgressView().tint(.white)
                } else if let systemImage {
                    Image(systemName: systemImage)
                        .font(.system(size: 15, weight: .bold))
                }
                Text(title)
                    .font(.system(size: 15, weight: .bold))
            }
            .foregroundColor(.white)
            .frame(maxWidth: .infinity)
            .frame(height: height)
            .background(color.opacity(isDisabled ? 0.45 : 1))
            .clipShape(RoundedRectangle(cornerRadius: 12))
        }
        .buttonStyle(.plain)
        .disabled(isSaving || isDisabled)
    }
}

struct AdminErrorBanner: View {
    let message: String

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            Image(systemName: "exclamationmark.triangle.fill")
                .foregroundColor(AppTheme.accentCoral)
            Text(message)
                .font(.caption)
                .foregroundColor(AppTheme.textPrimary)
            Spacer()
        }
        .padding(12)
        .background(AppTheme.accentCoral.opacity(0.12))
        .clipShape(RoundedRectangle(cornerRadius: 12))
    }
}

struct AdminSuccessBanner: View {
    let message: String

    var body: some View {
        HStack(alignment: .top, spacing: 8) {
            Image(systemName: "checkmark.circle.fill")
                .foregroundColor(AppTheme.accentSuccess)
            Text(message)
                .font(.caption)
                .foregroundColor(AppTheme.textPrimary)
            Spacer()
        }
        .padding(12)
        .background(AppTheme.accentSuccess.opacity(0.12))
        .clipShape(RoundedRectangle(cornerRadius: 12))
    }
}

// MARK: - Remote image thumb

struct AdminThumb: View {
    let urlString: String
    var width: CGFloat = 64
    var height: CGFloat = 48
    var systemImage: String = "photo"
    var cornerRadius: CGFloat = 10
    var placeholderBg: Color = AppTheme.surfaceVariant
    var placeholderColor: Color = AppTheme.textMuted

    var body: some View {
        Group {
            if let url = URL(string: urlString), !urlString.isEmpty {
                AsyncImage(url: url) { phase in
                    switch phase {
                    case .success(let image):
                        image.resizable().scaledToFill()
                    default:
                        placeholder
                    }
                }
            } else {
                placeholder
            }
        }
        .frame(width: width, height: height)
        .clipShape(RoundedRectangle(cornerRadius: cornerRadius))
    }

    private var placeholder: some View {
        ZStack {
            placeholderBg
            Image(systemName: systemImage)
                .foregroundColor(placeholderColor)
        }
    }
}
