import SwiftUI
import UIKit

// Admin sections ke shared UI helpers (Android Material cards/fields ki SwiftUI parity).

enum AdminFormat {
    static func rupees(_ value: Double) -> String {
        if value == value.rounded() {
            return "₹\(Int64(value))"
        }
        return String(format: "₹%.2f", value)
    }

    static func dateTime(_ millis: Int64) -> String {
        guard millis > 0 else { return "" }
        let date = Date(timeIntervalSince1970: TimeInterval(millis) / 1000)
        let formatter = DateFormatter()
        formatter.dateStyle = .medium
        formatter.timeStyle = .short
        return formatter.string(from: date)
    }

    static func dayLabel(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "dd MMM"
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
    @ViewBuilder var content: Content

    var body: some View {
        VStack(alignment: .leading, spacing: 12) {
            if let title {
                Text(title)
                    .font(.headline)
                    .foregroundColor(AppTheme.textPrimary)
            }
            content
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(16)
        .background(AppTheme.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }
}

struct AdminStatCard: View {
    let title: String
    let value: String
    let subtitle: String
    let systemImage: String
    var color: Color = AppTheme.brandPrimary

    var body: some View {
        VStack(alignment: .leading, spacing: 6) {
            HStack {
                Image(systemName: systemImage)
                    .foregroundColor(color)
                Spacer()
            }
            Text(value)
                .font(.title2.bold())
                .foregroundColor(AppTheme.textPrimary)
                .lineLimit(1)
                .minimumScaleFactor(0.6)
            Text(title)
                .font(.caption.bold())
                .foregroundColor(AppTheme.textSecondary)
            Text(subtitle)
                .font(.caption2)
                .foregroundColor(AppTheme.textMuted)
                .lineLimit(2)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(14)
        .background(AppTheme.cardBackground)
        .clipShape(RoundedRectangle(cornerRadius: 16))
        .overlay(
            RoundedRectangle(cornerRadius: 16)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }
}

struct AdminEmptyState: View {
    let message: String
    var systemImage: String = "tray"

    var body: some View {
        VStack(spacing: 10) {
            Image(systemName: systemImage)
                .font(.system(size: 36))
                .foregroundColor(AppTheme.textMuted)
            Text(message)
                .font(.subheadline)
                .foregroundColor(AppTheme.textSecondary)
                .multilineTextAlignment(.center)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 32)
    }
}

struct AdminComingSoonCard: View {
    let title: String
    let message: String

    var body: some View {
        AdminCard(title: title) {
            HStack(spacing: 10) {
                Image(systemName: "clock.badge.exclamationmark")
                    .foregroundColor(AppTheme.accentGold)
                VStack(alignment: .leading, spacing: 2) {
                    Text("Coming soon")
                        .font(.subheadline.bold())
                        .foregroundColor(AppTheme.textPrimary)
                    Text(message)
                        .font(.caption)
                        .foregroundColor(AppTheme.textSecondary)
                }
            }
        }
    }
}

// MARK: - Form fields (Android OutlinedTextField labels)

struct AdminTextField: View {
    let label: String
    @Binding var text: String
    var placeholder: String = ""
    var keyboard: UIKeyboardType = .default
    var autocapitalization: TextInputAutocapitalization = .sentences

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(label)
                .font(.caption.bold())
                .foregroundColor(AppTheme.textSecondary)
            TextField(placeholder.isEmpty ? label : placeholder, text: $text)
                .textFieldStyle(.roundedBorder)
                .keyboardType(keyboard)
                .textInputAutocapitalization(autocapitalization)
                .autocorrectionDisabled(keyboard == .URL || keyboard == .emailAddress)
        }
    }
}

struct AdminTextEditor: View {
    let label: String
    @Binding var text: String
    var minHeight: CGFloat = 80

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text(label)
                .font(.caption.bold())
                .foregroundColor(AppTheme.textSecondary)
            TextEditor(text: $text)
                .frame(minHeight: minHeight)
                .padding(4)
                .background(AppTheme.surfaceVariant.opacity(0.5))
                .clipShape(RoundedRectangle(cornerRadius: 8))
                .overlay(
                    RoundedRectangle(cornerRadius: 8)
                        .stroke(AppTheme.border, lineWidth: 1)
                )
        }
    }
}

struct AdminSaveButton: View {
    let title: String
    var isSaving: Bool = false
    var isDisabled: Bool = false
    let action: () -> Void

    var body: some View {
        Button(action: action) {
            HStack {
                if isSaving { ProgressView().tint(.white) }
                Text(title).font(.headline)
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 6)
        }
        .buttonStyle(.borderedProminent)
        .tint(AppTheme.brandPrimary)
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
        .clipShape(RoundedRectangle(cornerRadius: 10))
    }

    private var placeholder: some View {
        ZStack {
            AppTheme.surfaceVariant
            Image(systemName: systemImage)
                .foregroundColor(AppTheme.textMuted)
        }
    }
}

// MARK: - Status chip

struct AdminStatusChip: View {
    let text: String
    let color: Color

    var body: some View {
        Text(text)
            .font(.caption2.bold())
            .foregroundColor(color)
            .padding(.horizontal, 8)
            .padding(.vertical, 3)
            .background(color.opacity(0.15))
            .clipShape(Capsule())
    }

    static func payment(_ status: String) -> AdminStatusChip {
        switch status.uppercased() {
        case "APPROVED": return AdminStatusChip(text: "APPROVED", color: AppTheme.accentSuccess)
        case "REJECTED": return AdminStatusChip(text: "REJECTED", color: AppTheme.accentCoral)
        default: return AdminStatusChip(text: "PENDING", color: AppTheme.accentGold)
        }
    }
}
