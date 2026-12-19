import SwiftUI
import Network
import Photos
import UIKit
import UniformTypeIdentifiers

// Android payment bottom sheet (course + app, audit §11): "Secure
// Payment", coupon dialog se pehle apply hota hai (sheet ke andar coupon
// input nahi), QR + Save QR, Pay UPI ID copy, Proceed to Pay (teal),
// UTR submit -> payments PENDING, phir sheet band (success screen nahi).
// Coupon 100% = bina payment direct unlock (onCoupon100Unlock callback).
//
// iOS par Android jaisa system UPI chooser nahi hota: generic upi://
// scheme contested hai (jo app pehle claim kare, aksar WhatsApp Pay,
// wahi khul jata hai). Isliye yahan installed payment apps ki apni
// list dikhti hai aur har app apne khaas URL scheme se khulta hai.
// canOpenURL tabhi sahi jawab deta hai jab scheme project.yml ke
// LSApplicationQueriesSchemes me declared ho.

/// Ek UPI payment app option (chooser ki ek row).
private struct StudentUpiAppOption: Identifiable {
    let id: String
    let name: String
    let detail: String
    let systemImage: String
    /// (probe scheme, payment URL prefix) candidates, preference order me.
    /// Google Pay ke do scheme hain (tez / gpay), isliye list hai.
    let candidates: [(scheme: String, urlPrefix: String)]
    /// Generic UPI hamesha dikhta hai (installed check ke bina try hota hai).
    let alwaysShow: Bool

    /// Installed candidate ka payment URL prefix, warna nil.
    var installedUrlPrefix: String? {
        for candidate in candidates {
            if let probe = URL(string: "\(candidate.scheme)://"),
               UIApplication.shared.canOpenURL(probe) {
                return candidate.urlPrefix
            }
        }
        return nil
    }

    var isInstalled: Bool {
        alwaysShow || installedUrlPrefix != nil
    }

    static let all: [StudentUpiAppOption] = [
        StudentUpiAppOption(
            id: "phonepe",
            name: "PhonePe",
            detail: "Pay via PhonePe",
            systemImage: "wallet.pass.fill",
            candidates: [("phonepe", "phonepe://pay")],
            alwaysShow: false
        ),
        StudentUpiAppOption(
            id: "googlepay",
            name: "Google Pay",
            detail: "Pay via Google Pay",
            systemImage: "g.circle.fill",
            candidates: [("tez", "tez://upi/pay"),
                         ("gpay", "gpay://upi/pay")],
            alwaysShow: false
        ),
        StudentUpiAppOption(
            id: "paytm",
            name: "Paytm",
            detail: "Pay via Paytm",
            systemImage: "p.circle.fill",
            candidates: [("paytmmp", "paytmmp://pay")],
            alwaysShow: false
        ),
        StudentUpiAppOption(
            id: "bhim",
            name: "BHIM UPI",
            detail: "Pay via BHIM UPI",
            systemImage: "b.circle.fill",
            candidates: [("bhim", "bhim://upi/pay")],
            alwaysShow: false
        ),
        StudentUpiAppOption(
            id: "generic",
            name: "Other UPI App",
            detail: "Phone ka default UPI app khulega",
            systemImage: "creditcard.fill",
            candidates: [("upi", "upi://pay")],
            alwaysShow: true
        )
    ]
}

/// Offline state ke liye chhota network monitor (audit §11.10).
final class StudentNetworkMonitor: ObservableObject {
    @Published var isOnline = true
    private let monitor = NWPathMonitor()
    private let queue = DispatchQueue(label: "student.network.monitor")

    init() {
        monitor.pathUpdateHandler = { [weak self] path in
            DispatchQueue.main.async {
                self?.isOnline = path.status == .satisfied
            }
        }
        monitor.start(queue: queue)
    }

    deinit {
        monitor.cancel()
    }
}

/// Save QR ke failure cases (download / permission / save).
private enum StudentQrSaveError: Error {
    case downloadFailed
    case invalidImage
    case permissionDenied
    case saveFailed
}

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
    /// Coupon dialog se apply hua discount (0/20/50/100).
    var initialDiscount: Int = 0
    /// Coupon 100% par caller unlock karega (course: user_courses, app: local).
    var onCoupon100Unlock: (() async throws -> Void)? = nil
    var onSubmitted: (() -> Void)? = nil

    @EnvironmentObject private var repository: StoreRepository
    @EnvironmentObject private var auth: AuthManager
    @Environment(\.dismiss) private var dismiss
    @StateObject private var network = StudentNetworkMonitor()

    @State private var appliedDiscount = 0
    @State private var utrInput = ""
    @State private var isSubmitting = false
    @State private var submitError: String?
    @State private var upiCopied = false
    @State private var showUpiAlert = false
    @State private var isSavingQr = false
    @State private var qrSaveMessage: String?
    @State private var qrSaveSucceeded = false
    @State private var showQrPermissionAlert = false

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

    private var qrLabel: String {
        if appliedDiscount > 0
            && ((appliedDiscount == 20 && !coupon20Qr.isEmpty)
                || (appliedDiscount == 50 && !coupon50Qr.isEmpty)
                || (appliedDiscount == 100 && !coupon100Qr.isEmpty)) {
            return "Coupon Discount QR Code"
        }
        return isApp ? "App-Dedicated QR Code & UPI" : "Course-Dedicated QR Code"
    }

    var body: some View {
        ScrollView {
            VStack(spacing: 16) {
                backButtonRow
                headerSection
                if appliedDiscount == 100 {
                    unlockButton
                } else {
                    qrSection
                    upiSection
                    utrSection
                }
                if let submitError {
                    Text(submitError)
                        .font(.system(size: 12))
                        .foregroundStyle(Color(hex: 0xDC2626))
                        .multilineTextAlignment(.center)
                }
            }
            .padding(20)
        }
        .background(AppTheme.background)
        .dismissKeyboardOnDisappear()
        .presentationDetents([.large])
        .onAppear {
            appliedDiscount = initialDiscount
        }
        .alert("Payment app nahi khul paya. Please copy Pay UPI ID ya upar wala QR code scan karke pay karo.",
               isPresented: $showUpiAlert) {
            Button("Copy Pay UPI ID") {
                StudentClipboard.copy(effectiveUpi)
                upiCopied = true
            }
            Button("OK", role: .cancel) {}
        }
        .alert("Photo Permission Chahiye",
               isPresented: $showQrPermissionAlert) {
            Button("Open Settings") {
                if let settingsUrl = URL(
                    string: UIApplication.openSettingsURLString) {
                    UIApplication.shared.open(settingsUrl)
                }
            }
            Button("Cancel", role: .cancel) {}
        } message: {
            Text("QR code gallery me save karne ke liye Settings me MrAarif Store ki Photos permission on karo (Add Photos Only).")
        }
    }

    // MARK: - Header (audit §11.1-§11.2)

    /// Top-left back button, detail screens ke custom back button
    /// jaisa style (chevron + "Back", plain, textPrimary). Shell
    /// header payment screen par nahi aata, isliye yeh apna button
    /// hai. Kaam Cancel wala hi hai: dismiss karke pichli screen.
    /// Layout flow ke andar hai (overlay nahi), isliye "Secure
    /// Payment" title se overlap nahi hota aur safe area ke andar
    /// rehta hai.
    private var backButtonRow: some View {
        HStack {
            Button {
                dismiss()
            } label: {
                HStack(spacing: 4) {
                    Image(systemName: "chevron.left")
                        .font(.system(size: 20, weight: .semibold))
                    Text("Back")
                        .font(.system(size: 14, weight: .semibold))
                }
                .foregroundStyle(AppTheme.textPrimary)
                .padding(.horizontal, 6)
                .padding(.vertical, 6)
                .contentShape(Rectangle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Back")
            Spacer()
        }
    }

    private var headerSection: some View {
        VStack(spacing: 6) {
            Text("Secure Payment")
                .font(.system(size: 20, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            if appliedDiscount > 0 {
                Text("🎟️ Coupon Applied! \(appliedDiscount)% OFF")
                    .font(.system(size: 13, weight: .bold))
                    .foregroundStyle(StudentAndroidUI.green16)
                Text("( Pay \(Int(finalPrice.rounded())) ₹ Now on UPI )")
                    .font(.system(size: 16, weight: .heavy))
                    .foregroundStyle(AppTheme.textPrimary)
            } else {
                Text("Pay \(StudentFormat.price(price)) for '\(itemTitle)'")
                    .font(.system(size: 13))
                    .foregroundStyle(AppTheme.textSecondary)
                    .multilineTextAlignment(.center)
            }
            Text("Validity : Lifetime")
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(StudentAndroidUI.green16)
        }
        .frame(maxWidth: .infinity)
    }

    private var unlockButton: some View {
        Button {
            unlockWithCoupon100()
        } label: {
            HStack(spacing: 8) {
                if isSubmitting {
                    ProgressView().tint(.white)
                } else {
                    Image(systemName: "lock.open.fill")
                }
                Text("Unlock Free (100% OFF)")
                    .font(.system(size: 13.5, weight: .bold))
            }
            .foregroundStyle(.white)
            .frame(maxWidth: .infinity)
            .frame(height: 50)
            .background(AppTheme.brandPrimary)
            .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
        }
        .buttonStyle(.plain)
        .disabled(isSubmitting)
    }

    // MARK: - QR (audit §11.4-§11.5)

    private var qrSection: some View {
        VStack(spacing: 12) {
            Text(qrLabel)
                .font(.system(size: 11, weight: .bold))
                .foregroundStyle(StudentAndroidUI.green16)
                .padding(.horizontal, 10)
                .padding(.vertical, 5)
                .background(Color(hex: 0xE8F5E9))
                .clipShape(RoundedRectangle(cornerRadius: 8, style: .continuous))
            if effectiveQrUrl.isEmpty {
                Text("QR code is not available. Please pay on the Pay UPI ID below and submit your UTR.")
                    .font(.system(size: 13))
                    .foregroundStyle(AppTheme.textSecondary)
                    .multilineTextAlignment(.center)
            } else {
                StudentRemoteImage(urlString: effectiveQrUrl,
                                   systemFallback: "qrcode",
                                   contentMode: .fit)
                    .frame(width: 220, height: 220)
                    .background(Color.white)
                    .clipShape(RoundedRectangle(cornerRadius: 18,
                                                style: .continuous))
                    .padding(8)
                    .background(AppTheme.surface)
                    .clipShape(RoundedRectangle(cornerRadius: 18,
                                                style: .continuous))
                Button {
                    saveQrToGallery()
                } label: {
                    HStack(spacing: 6) {
                        if isSavingQr {
                            ProgressView()
                                .controlSize(.small)
                        } else {
                            Image(systemName: "arrow.down.circle.fill")
                                .font(.system(size: 16))
                        }
                        Text(isSavingQr ? "Saving..." : "Save QR Code")
                            .font(.system(size: 12, weight: .bold))
                    }
                    .foregroundStyle(AppTheme.brandPrimary)
                    .padding(.horizontal, 14)
                    .padding(.vertical, 6)
                    .overlay(
                        RoundedRectangle(cornerRadius: 12,
                                         style: .continuous)
                            .stroke(AppTheme.brandPrimary, lineWidth: 1)
                    )
                }
                .buttonStyle(.plain)
                .disabled(isSavingQr)
                if let qrSaveMessage {
                    Text(qrSaveMessage)
                        .font(.system(size: 12))
                        .foregroundStyle(qrSaveSucceeded
                                         ? AppTheme.accentSuccess
                                         : Color(hex: 0xDC2626))
                        .multilineTextAlignment(.center)
                }
            }
        }
        .frame(maxWidth: .infinity)
    }

    // MARK: - UPI (audit §11.6-§11.7)

    private var upiSection: some View {
        VStack(spacing: 12) {
            if !effectiveUpi.isEmpty {
                HStack {
                    VStack(alignment: .leading, spacing: 2) {
                        Text("Pay UPI ID")
                            .font(.system(size: 11))
                            .foregroundStyle(AppTheme.textSecondary)
                        Text(effectiveUpi)
                            .font(.system(size: 14, weight: .bold))
                            .foregroundStyle(AppTheme.textPrimary)
                            .lineLimit(1)
                    }
                    Spacer()
                    Button {
                        StudentClipboard.copy(effectiveUpi)
                        upiCopied = true
                    } label: {
                        Image(systemName: "doc.on.doc.fill")
                            .font(.system(size: 18))
                            .foregroundStyle(AppTheme.brandPrimary)
                            .frame(width: 40, height: 40)
                    }
                    .buttonStyle(.plain)
                }
                .padding(14)
                .background(Color(hex: 0xF0EFFF))
                .clipShape(RoundedRectangle(cornerRadius: 12,
                                            style: .continuous))
                if upiCopied {
                    Text("Pay UPI ID Copied to clipboard!")
                        .font(.system(size: 12))
                        .foregroundStyle(AppTheme.accentSuccess)
                }
                upiAppChooser
            }
        }
    }

    // MARK: - UPI app chooser

    /// Sirf installed payment apps (+ generic "Other UPI App" hamesha).
    private var installedUpiApps: [StudentUpiAppOption] {
        StudentUpiAppOption.all.filter { $0.isInstalled }
    }

    private var hasSpecificUpiApp: Bool {
        installedUpiApps.contains { !$0.alwaysShow }
    }

    private var upiAppChooser: some View {
        VStack(alignment: .leading, spacing: 10) {
            Text("Proceed to Pay — Choose Payment App")
                .font(.system(size: 13, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
            if !hasSpecificUpiApp {
                // Koi known payment app installed nahi: QR (upar) +
                // UPI ID copy fallback, generic UPI phir bhi try hoga.
                Text("PhonePe / Google Pay / Paytm / BHIM installed nahi mila. Upar wala QR code scan karo, ya Pay UPI ID copy karke apne payment app se pay karo.")
                    .font(.system(size: 12))
                    .foregroundStyle(AppTheme.textSecondary)
            }
            ForEach(installedUpiApps) { app in
                Button {
                    payViaUpiApp(app)
                } label: {
                    HStack(spacing: 12) {
                        Image(systemName: app.systemImage)
                            .font(.system(size: 22))
                            .foregroundStyle(Color(hex: 0x0D9488))
                            .frame(width: 36, height: 36)
                        VStack(alignment: .leading, spacing: 2) {
                            Text(app.name)
                                .font(.system(size: 14, weight: .bold))
                                .foregroundStyle(AppTheme.textPrimary)
                            Text(app.detail)
                                .font(.system(size: 11))
                                .foregroundStyle(AppTheme.textSecondary)
                        }
                        Spacer()
                        Text("₹\(Int(finalPrice.rounded()))")
                            .font(.system(size: 13, weight: .bold))
                            .foregroundStyle(Color(hex: 0x0D9488))
                        Image(systemName: "chevron.right")
                            .font(.system(size: 12, weight: .bold))
                            .foregroundStyle(AppTheme.textSecondary)
                    }
                    .padding(.horizontal, 14)
                    .padding(.vertical, 10)
                    .background(AppTheme.surface)
                    .clipShape(RoundedRectangle(cornerRadius: 12,
                                                style: .continuous))
                    .overlay(
                        RoundedRectangle(cornerRadius: 12,
                                         style: .continuous)
                            .stroke(Color(hex: 0x0D9488).opacity(0.45),
                                    lineWidth: 1)
                    )
                }
                .buttonStyle(.plain)
            }
            if !hasSpecificUpiApp {
                Button {
                    StudentClipboard.copy(effectiveUpi)
                    upiCopied = true
                } label: {
                    HStack(spacing: 8) {
                        Image(systemName: "doc.on.doc.fill")
                            .font(.system(size: 15))
                        Text("Copy Pay UPI ID")
                            .font(.system(size: 13, weight: .bold))
                    }
                    .foregroundStyle(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 13)
                    .background(Color(hex: 0x0D9488))
                    .clipShape(RoundedRectangle(cornerRadius: 12,
                                                style: .continuous))
                }
                .buttonStyle(.plain)
            }
        }
    }

    // MARK: - UTR (audit §11.8-§11.11)

    private var utrSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            Text("Fill Payment Detail After Pay")
                .font(.system(size: 14, weight: .bold))
                .foregroundStyle(AppTheme.textPrimary)
                .padding(.horizontal, 14)
                .padding(.vertical, 7)
                .background(StudentAndroidUI.lavenderBg)
                .clipShape(RoundedRectangle(cornerRadius: 10,
                                            style: .continuous))
                .frame(maxWidth: .infinity)

            VStack(alignment: .leading, spacing: 4) {
                Text(isApp
                     ? "UTR or UPI Transaction ID *"
                     : "UTR or UPI Transaction ID")
                    .font(.system(size: 11, weight: .semibold))
                    .foregroundStyle(AppTheme.brandPrimary)
                HStack(spacing: 10) {
                    Image(systemName: "creditcard.fill")
                        .foregroundStyle(AppTheme.brandPrimary)
                    TextField("e.g. 402812345678 or UPI Ref No",
                              text: $utrInput)
                        .font(.system(size: 14))
                        .keyboardType(.numbersAndPunctuation)
                        .autocorrectionDisabled()
                }
                .padding(.horizontal, 12)
                .padding(.vertical, 13)
                .background(AppTheme.surface)
                .clipShape(RoundedRectangle(cornerRadius: 14,
                                            style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .stroke(AppTheme.border, lineWidth: 1)
                )
            }

            Text("Enter 12-digit UTR or Transaction Ref ID from your payment app (Google Pay, PhonePe, Paytm, etc.)")
                .font(.system(size: 12))
                .foregroundStyle(AppTheme.textSecondary)

            if !network.isOnline {
                HStack(spacing: 10) {
                    Image(systemName: "wifi.slash")
                        .font(.system(size: 20))
                        .foregroundStyle(Color(hex: 0xDC2626))
                    Text("You're offline. Connect to internet to submit verification.")
                        .font(.system(size: 12, weight: .bold))
                        .foregroundStyle(Color(hex: 0x991B1B))
                    Spacer()
                }
                .padding(12)
                .background(Color(hex: 0xFEE2E2))
                .clipShape(RoundedRectangle(cornerRadius: 12,
                                            style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 12, style: .continuous)
                        .stroke(Color(hex: 0xFCA5A5), lineWidth: 1)
                )
            }

            Button {
                submitUtr()
            } label: {
                HStack(spacing: 8) {
                    if isSubmitting {
                        ProgressView().tint(.white)
                    }
                    Text(network.isOnline
                         ? "Submit for Verification"
                         : "Offline - Connect to Submit")
                        .font(.system(size: 13.5, weight: .bold))
                }
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 50)
                .background(network.isOnline
                            ? AppTheme.brandPrimary
                            : Color(hex: 0x94A3B8))
                .clipShape(RoundedRectangle(cornerRadius: 14,
                                            style: .continuous))
            }
            .buttonStyle(.plain)
            .disabled(isSubmitting || !network.isOnline
                      || utrInput.trimmingCharacters(in: .whitespaces).isEmpty)

            Button {
                dismiss()
            } label: {
                Text("Cancel")
                    .font(.system(size: 13.5, weight: .semibold))
                    .foregroundStyle(AppTheme.textSecondary)
                    .frame(maxWidth: .infinity)
                    .frame(height: 50)
                    .overlay(
                        RoundedRectangle(cornerRadius: 14, style: .continuous)
                            .stroke(AppTheme.border, lineWidth: 1)
                    )
            }
            .buttonStyle(.plain)
        }
    }

    // MARK: - Actions

    /// Save QR: QR image (remote URL) download karke direct photo
    /// gallery me save karo. Pehle yeh sirf ek Link tha jo QR URL
    /// browser me khol deta tha — gallery me kuch save nahi hota tha.
    /// Permission sirf addOnly (iOS 14+) maangte hain, poori library
    /// access nahi; iske liye project.yml me
    /// NSPhotoLibraryAddUsageDescription declared hai.
    private func saveQrToGallery() {
        guard !isSavingQr else { return }
        guard let qrUrl = StudentFormat.url(effectiveQrUrl) else {
            qrSaveSucceeded = false
            qrSaveMessage = "QR code available nahi hai."
            return
        }
        isSavingQr = true
        qrSaveMessage = nil
        Task {
            do {
                let (data, response) = try await URLSession.shared
                    .data(from: qrUrl)
                if let http = response as? HTTPURLResponse,
                   !(200..<300).contains(http.statusCode) {
                    throw StudentQrSaveError.downloadFailed
                }
                guard let image = UIImage(data: data),
                      let pngData = Self.qrPngData(from: image) else {
                    throw StudentQrSaveError.invalidImage
                }
                try await Self.savePngToPhotoLibrary(pngData)
                await MainActor.run {
                    isSavingQr = false
                    qrSaveSucceeded = true
                    qrSaveMessage = "QR saved to gallery ✓"
                }
            } catch StudentQrSaveError.permissionDenied {
                await MainActor.run {
                    isSavingQr = false
                    qrSaveSucceeded = false
                    qrSaveMessage = nil
                    showQrPermissionAlert = true
                }
            } catch StudentQrSaveError.downloadFailed,
                    StudentQrSaveError.invalidImage {
                await MainActor.run {
                    isSavingQr = false
                    qrSaveSucceeded = false
                    qrSaveMessage = "QR download nahi ho paya. Internet check karke phir try karo."
                }
            } catch {
                await MainActor.run {
                    isSavingQr = false
                    qrSaveSucceeded = false
                    qrSaveMessage = "QR save nahi ho paya. Phir try karo."
                }
            }
        }
    }

    /// QR ko white background par original pixel size me PNG banao:
    /// transparent QR gallery me kaale background par unscannable ho
    /// sakta hai, aur PNG se quality/size bilkul original rehta hai.
    private static func qrPngData(from image: UIImage) -> Data? {
        let format = UIGraphicsImageRendererFormat()
        format.scale = image.scale
        format.opaque = true
        let renderer = UIGraphicsImageRenderer(size: image.size,
                                               format: format)
        let rendered = renderer.image { _ in
            UIColor.white.setFill()
            UIRectFill(CGRect(origin: .zero, size: image.size))
            image.draw(in: CGRect(origin: .zero, size: image.size))
        }
        return rendered.pngData()
    }

    /// addOnly permission check/request karke PNG photo library me
    /// add karo. Deny/restricted par permissionDenied throw hota hai.
    private static func savePngToPhotoLibrary(
        _ pngData: Data
    ) async throws {
        var status = PHPhotoLibrary.authorizationStatus(for: .addOnly)
        if status == .notDetermined {
            status = await withCheckedContinuation { continuation in
                PHPhotoLibrary.requestAuthorization(for: .addOnly) {
                    continuation.resume(returning: $0)
                }
            }
        }
        guard status == .authorized || status == .limited else {
            throw StudentQrSaveError.permissionDenied
        }
        try await withCheckedThrowingContinuation {
            (continuation: CheckedContinuation<Void, Error>) in
            PHPhotoLibrary.shared().performChanges({
                let options = PHAssetResourceCreationOptions()
                options.uniformTypeIdentifier = UTType.png.identifier
                let request = PHAssetCreationRequest.forAsset()
                request.addResource(with: .photo,
                                    data: pngData,
                                    options: options)
            }, completionHandler: { success, error in
                if success {
                    continuation.resume()
                } else {
                    continuation.resume(
                        throwing: error
                            ?? StudentQrSaveError.saveFailed)
                }
            })
        }
    }

    /// Chooser me chuna gaya app uske khaas scheme se kholo.
    /// Pehle generic upi:// khulta tha, jise iOS par jo app pehle
    /// claim kare (aksar WhatsApp) wahi le leta tha — ab sirf
    /// "Other UPI App" row hi generic scheme use karti hai.
    private func payViaUpiApp(_ app: StudentUpiAppOption) {
        let urlPrefix = app.installedUrlPrefix
            ?? app.candidates.first?.urlPrefix
        guard let urlPrefix,
              var components = URLComponents(string: urlPrefix) else {
            showUpiAlert = true
            return
        }
        components.queryItems = [
            URLQueryItem(name: "pa", value: effectiveUpi),
            URLQueryItem(name: "pn", value: itemTitle),
            URLQueryItem(name: "am",
                         value: "\(Int(finalPrice.rounded()))"),
            URLQueryItem(name: "cu", value: "INR"),
            URLQueryItem(name: "tn", value: itemTitle)
        ]
        guard let url = components.url else {
            showUpiAlert = true
            return
        }
        UIApplication.shared.open(url, options: [:]) { opened in
            if !opened {
                DispatchQueue.main.async {
                    showUpiAlert = true
                }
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
            submitError = "Please login first to submit payment."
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
                onSubmitted?()
                dismiss()
            } catch {
                submitError = "Submit failed: \(error.localizedDescription). Please check your internet and try again."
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
                onSubmitted?()
                dismiss()
            } catch {
                submitError = "Unlock failed: \(error.localizedDescription)"
            }
            isSubmitting = false
        }
    }
}
