import SwiftUI

// Android payment bottom sheet ka SwiftUI version (course + app dono):
// coupon apply (20/50/100%), QR code, UPI ID copy, Pay via UPI App
// (iOS par best-effort deep link), UTR submit -> payments PENDING.
// Coupon 100% = bina payment direct unlock (onCoupon100Unlock callback).

struct StudentPaymentSheetView: View {
    let itemId: String
    let itemTitle: String
    let isApp: Bool
    let price: Double
    let qrUrl: String
    let upiId: String
    let coupon20: String
    let coupon50: String
    let coupon100: String
    let coupon20Qr: String
    let coupon50Qr: String
    let coupon100Qr: String
    /// Coupon 100% par caller unlock karega (course: user_courses, app: local).
    var onCoupon100Unlock: (() async throws -> Void)? = nil
    var onSubmitted: (() -> Void)? = nil

    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.dismiss) private var dismiss
    @Environment(\.openURL) private var openURL

    @State private var couponInput = ""
    @State private var appliedDiscount = 0
    @State private var couponMessage: String?
    @State private var utrInput = ""
    @State private var isSubmitting = false
    @State private var submitError: String?
    @State private var submitted = false
    @State private var unlocked = false
    @State private var upiCopied = false
    @State private var showUpiAlert = false

    private var finalPrice: Double {
        price * Double(100 - appliedDiscount) / 100.0
    }

    private var effectiveUpi: String {
        if !upiId.isEmpty { return upiId }
        return repository.adminSettings.upi
    }

    private var effectiveQrUrl: String {
        switch appliedDiscount {
        case 20 where !coupon20Qr.isEmpty: return coupon20Qr
        case 50 where !coupon50Qr.isEmpty: return coupon50Qr
        case 100 where !coupon100Qr.isEmpty: return coupon100Qr
        default: break
        }
        if !qrUrl.isEmpty { return qrUrl }
        if !repository.adminSettings.qr.isEmpty { return repository.adminSettings.qr }
        // Android app-payment fallback: UPI data se QR generate
        guard !effectiveUpi.isEmpty else { return "" }
        let data = "upi://pay?pa=\(effectiveUpi)&pn=MrAarifStore&am=\(Int(finalPrice.rounded()))&cu=INR"
        let encoded = data.addingPercentEncoding(withAllowedCharacters: .alphanumerics) ?? data
        return "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=\(encoded)"
    }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 18) {
                    headerSection
                    if submitted {
                        successSection(
                            icon: "clock.badge.checkmark.fill",
                            title: "Verification Pending ⏳ (Admin Will Approve)",
                            detail: "Aapka UTR submit ho gaya hai. Admin approve karte hi access unlock ho jayega."
                        )
                    } else if unlocked {
                        successSection(
                            icon: "checkmark.seal.fill",
                            title: "Unlocked Successfully 🎉",
                            detail: "Coupon 100% applied — ab aap isse use kar sakte hain."
                        )
                    } else {
                        couponSection
                        if appliedDiscount == 100 {
                            StudentPrimaryButton(
                                title: "Unlock Free (100% OFF)",
                                systemImage: "lock.open.fill",
                                isLoading: isSubmitting
                            ) {
                                unlockWithCoupon100()
                            }
                        } else {
                            qrSection
                            upiSection
                            utrSection
                        }
                        if let submitError {
                            Text(submitError)
                                .font(.footnote)
                                .foregroundStyle(AppTheme.accentCoral)
                                .multilineTextAlignment(.center)
                        }
                    }
                }
                .padding(20)
            }
            .background(AppTheme.background)
            .navigationTitle(isApp ? "Pay to Download" : "Buy Course")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button("Band karo") { dismiss() }
                }
            }
            .alert("UPI App nahi khula", isPresented: $showUpiAlert) {
                Button("UPI ID Copy karo") {
                    StudentClipboard.copy(effectiveUpi)
                    upiCopied = true
                }
                Button("OK", role: .cancel) {}
            } message: {
                Text("iPhone par UPI deep link har app me kaam nahi karta. QR scan karo ya UPI ID copy karke apne UPI app (Google Pay / PhonePe / Paytm) se pay karo.")
            }
        }
    }

    // MARK: - Sections

    private var headerSection: some View {
        VStack(spacing: 6) {
            Text(itemTitle)
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
                .multilineTextAlignment(.center)
            HStack(spacing: 8) {
                if appliedDiscount > 0 {
                    Text(StudentFormat.price(price))
                        .strikethrough()
                        .foregroundStyle(AppTheme.textMuted)
                }
                Text("Pay \(StudentFormat.price(finalPrice))")
                    .font(.title2.bold())
                    .foregroundStyle(AppTheme.brandPrimary)
                if appliedDiscount > 0 {
                    StudentBadge(text: "\(appliedDiscount)% OFF",
                                 color: AppTheme.accentSuccess)
                }
            }
            Text("Validity : Lifetime")
                .font(.caption)
                .foregroundStyle(AppTheme.textSecondary)
        }
    }

    private var couponSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text(appliedDiscount > 0
                 ? "🎟️ Coupon Applied! \(appliedDiscount)% OFF"
                 : "🎟️ Use coupon code")
                .font(.subheadline.bold())
                .foregroundStyle(AppTheme.textPrimary)
            HStack(spacing: 10) {
                TextField("Coupon code", text: $couponInput)
                    .textInputAutocapitalization(.characters)
                    .autocorrectionDisabled()
                    .padding(.horizontal, 12)
                    .padding(.vertical, 11)
                    .background(AppTheme.chipBackground)
                    .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
                Button("Apply") { applyCoupon() }
                    .font(.subheadline.bold())
                    .foregroundStyle(.white)
                    .padding(.horizontal, 18)
                    .padding(.vertical, 11)
                    .background(AppTheme.brandPrimary)
                    .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
            }
            if let couponMessage {
                Text(couponMessage)
                    .font(.caption)
                    .foregroundStyle(appliedDiscount > 0
                                     ? AppTheme.accentSuccess
                                     : AppTheme.accentCoral)
            }
        }
        .padding(16)
        .studentCard()
    }

    private var qrSection: some View {
        VStack(spacing: 12) {
            Text("Scan QR to Pay \(StudentFormat.price(finalPrice))")
                .font(.subheadline.bold())
                .foregroundStyle(AppTheme.textPrimary)
            if effectiveQrUrl.isEmpty {
                StudentEmptyState(
                    systemImage: "qrcode",
                    title: "QR available nahi hai",
                    detail: "Neeche diye UPI ID par pay karke UTR submit karo."
                )
            } else {
                StudentRemoteImage(urlString: effectiveQrUrl,
                                   systemFallback: "qrcode",
                                   contentMode: .fit)
                    .frame(width: 230, height: 230)
                    .background(Color.white)
                    .clipShape(RoundedRectangle(cornerRadius: 16, style: .continuous))
                if let qrLink = StudentFormat.url(effectiveQrUrl) {
                    Link(destination: qrLink) {
                        Label("Save QR Code", systemImage: "arrow.down.circle.fill")
                            .font(.subheadline.bold())
                            .foregroundStyle(AppTheme.brandPrimary)
                    }
                }
                Text("QR image browser me khulegi — wahan se save kar sakte ho.")
                    .font(.caption2)
                    .foregroundStyle(AppTheme.textMuted)
            }
        }
        .padding(16)
        .frame(maxWidth: .infinity)
        .studentCard()
    }

    private var upiSection: some View {
        VStack(spacing: 12) {
            if !effectiveUpi.isEmpty {
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("UPI ID")
                            .font(.caption)
                            .foregroundStyle(AppTheme.textSecondary)
                        Text(effectiveUpi)
                            .font(.subheadline.bold())
                            .foregroundStyle(AppTheme.textPrimary)
                            .lineLimit(1)
                    }
                    Spacer()
                    Button {
                        StudentClipboard.copy(effectiveUpi)
                        upiCopied = true
                    } label: {
                        Label(upiCopied ? "Copied ✓" : "Copy",
                              systemImage: "doc.on.doc.fill")
                            .font(.subheadline.bold())
                            .foregroundStyle(AppTheme.brandPrimary)
                    }
                }
                StudentPrimaryButton(
                    title: "( Pay \(Int(finalPrice.rounded())) ₹ Now on UPI )",
                    systemImage: "indianrupeesign.circle.fill"
                ) {
                    payViaUpiApp()
                }
            }
        }
        .padding(16)
        .studentCard()
    }

    private var utrSection: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Fill Payment Detail After Pay")
                .font(.subheadline.bold())
                .foregroundStyle(AppTheme.textPrimary)
            TextField("UTR or UPI Transaction ID", text: $utrInput)
                .keyboardType(.numbersAndPunctuation)
                .autocorrectionDisabled()
                .padding(.horizontal, 12)
                .padding(.vertical, 12)
                .background(AppTheme.chipBackground)
                .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
            Text("Enter 12-digit UTR or Transaction Ref ID from your payment app (Google Pay, PhonePe, Paytm, etc.)")
                .font(.caption)
                .foregroundStyle(AppTheme.textSecondary)
            StudentPrimaryButton(
                title: "Submit for Verification",
                systemImage: "checkmark.shield.fill",
                isLoading: isSubmitting,
                isEnabled: !utrInput.trimmingCharacters(in: .whitespaces).isEmpty
            ) {
                submitUtr()
            }
        }
        .padding(16)
        .studentCard()
    }

    private func successSection(icon: String, title: String, detail: String) -> some View {
        VStack(spacing: 12) {
            Image(systemName: icon)
                .font(.system(size: 52))
                .foregroundStyle(AppTheme.accentSuccess)
            Text(title)
                .font(.headline)
                .foregroundStyle(AppTheme.textPrimary)
                .multilineTextAlignment(.center)
            Text(detail)
                .font(.subheadline)
                .foregroundStyle(AppTheme.textSecondary)
                .multilineTextAlignment(.center)
            StudentPrimaryButton(title: "Done") { dismiss() }
                .padding(.top, 8)
        }
        .padding(20)
        .studentCard()
    }

    // MARK: - Actions

    private func applyCoupon() {
        let code = couponInput.trimmingCharacters(in: .whitespaces)
        guard !code.isEmpty else {
            couponMessage = "Coupon code enter karo"
            return
        }
        if !coupon100.isEmpty && code == coupon100 {
            appliedDiscount = 100
        } else if !coupon50.isEmpty && code == coupon50 {
            appliedDiscount = 50
        } else if !coupon20.isEmpty && code == coupon20 {
            appliedDiscount = 20
        } else {
            appliedDiscount = 0
            couponMessage = "Invalid coupon code"
            return
        }
        couponMessage = "🎟️ Coupon Applied! \(appliedDiscount)% OFF"
    }

    private func payViaUpiApp() {
        let name = itemTitle.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? "MrAarifStore"
        let link = "upi://pay?pa=\(effectiveUpi)&pn=\(name)&am=\(Int(finalPrice.rounded()))&cu=INR"
        guard let url = URL(string: link) else {
            showUpiAlert = true
            return
        }
        // iOS par UPI scheme best-effort hai; na khule to alert + copy option.
        openURL(url) { accepted in
            if !accepted {
                showUpiAlert = true
            }
        }
    }

    private func submitUtr() {
        let utr = utrInput.trimmingCharacters(in: .whitespaces)
        guard !utr.isEmpty else {
            submitError = "Please enter transaction ID / UTR"
            return
        }
        guard let user = auth.currentUser else {
            submitError = "Payment submit karne ke liye pehle login karo."
            return
        }
        isSubmitting = true
        submitError = nil
        Task {
            do {
                try await repository.studentSubmitPayment(
                    user: user,
                    itemId: itemId,
                    itemTitle: itemTitle,
                    amount: finalPrice,
                    utr: utr,
                    isApp: isApp
                )
                submitted = true
                onSubmitted?()
            } catch {
                submitError = "Submit nahi hua: \(error.localizedDescription). Internet check karke dobara try karo."
            }
            isSubmitting = false
        }
    }

    private func unlockWithCoupon100() {
        isSubmitting = true
        submitError = nil
        Task {
            do {
                try await onCoupon100Unlock?()
                unlocked = true
                onSubmitted?()
            } catch {
                submitError = "Unlock nahi hua: \(error.localizedDescription)"
            }
            isSubmitting = false
        }
    }
}
