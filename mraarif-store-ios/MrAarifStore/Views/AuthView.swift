import SwiftUI
import UIKit

// Android AuthScreen (audit §9): back arrow, gradient logo box 76,
// "Login to Continue" 28 ExtraBold, form card r22 p24 floating-label
// fields, ek hi "Continue / Login" button (unified flow — naam bhara ho
// to account create, warna login), OR divider, Google button.
// embedded=true: Me tab ke andar (guest), warna sheet.

struct AuthView: View {
    var embedded: Bool = false

    @EnvironmentObject private var auth: AuthManager
    @Environment(\.dismiss) private var dismiss

    @State private var nameInput = ""
    @State private var emailInput = ""
    @State private var passwordInput = ""
    @State private var passwordVisible = false
    @State private var isSubmitting = false
    @State private var localError: String?
    @State private var showErrorAlert = false
    @State private var showGoogleForm = false

    var body: some View {
        if embedded {
            content
        } else {
            NavigationStack {
                content
                    .navigationBarHidden(true)
            }
            .studentTheme()
        }
    }

    private var content: some View {
        ScrollView {
            VStack(spacing: 16) {
                if !embedded {
                    HStack {
                        Button {
                            dismiss()
                        } label: {
                            Image(systemName: "arrow.left")
                                .font(.system(size: 26, weight: .semibold))
                                .foregroundStyle(AppTheme.textPrimary)
                                .frame(width: 42, height: 42)
                        }
                        .buttonStyle(.plain)
                        Spacer()
                    }
                }
                logoSection
                formCard
                Text("Protected by Role-Based Access Control")
                    .font(.system(size: 12))
                    .foregroundStyle(AppTheme.textSecondary)
                    .padding(.top, 8)
            }
            .padding(.horizontal, 24)
            .padding(.top, 4)
            .padding(.bottom, 22)
            .frame(maxWidth: 560)
            .frame(maxWidth: .infinity)
        }
        .background(AppTheme.background)
        .scrollDismissesKeyboard(.interactively)
        .dismissKeyboardOnDisappear()
        .onChange(of: localError) { error in
            if error != nil { showErrorAlert = true }
        }
        .alert("Login Problem", isPresented: $showErrorAlert) {
            Button("OK", role: .cancel) { }
        } message: {
            Text(localError ?? "")
        }
        .onChange(of: auth.currentUser) { user in
            if user != nil && !embedded {
                dismiss()
            }
        }
        .sheet(isPresented: $showGoogleForm) {
            GoogleLoginFormSheet {
                showGoogleForm = false
                if !embedded { dismiss() }
            }
            .environmentObject(auth)
            .studentTheme()
        }
    }

    private var logoSection: some View {
        VStack(spacing: 16) {
            ZStack {
                RoundedRectangle(cornerRadius: 22, style: .continuous)
                    .fill(LinearGradient(
                        colors: [AppTheme.brandPurple, AppTheme.brandPrimary],
                        startPoint: .topLeading, endPoint: .bottomTrailing))
                    .frame(width: 76, height: 76)
                Image(systemName: "graduationcap.fill")
                    .font(.system(size: 40))
                    .foregroundStyle(.white)
            }
            VStack(spacing: 6) {
                Text("Login to Continue")
                    .font(.system(size: 28, weight: .heavy))
                    .foregroundStyle(AppTheme.textPrimary)
                Text("Enter your details to log in or create an account")
                    .font(.system(size: 14))
                    .foregroundStyle(AppTheme.textSecondary)
                    .multilineTextAlignment(.center)
            }
        }
    }

    private var formCard: some View {
        VStack(spacing: 14) {
            authField(
                label: "Full Name (Optional)",
                placeholder: "Enter your full name",
                text: $nameInput,
                systemImage: "person.fill",
                contentType: .name
            )
            authField(
                label: "Email Address",
                placeholder: "Enter your email",
                text: $emailInput,
                systemImage: "envelope.fill",
                keyboard: .emailAddress,
                contentType: .emailAddress
            )
            passwordField

            if let error = localError ?? auth.errorMessage {
                Text(error)
                    .font(.system(size: 13, weight: .medium))
                    .foregroundStyle(Color(hex: 0xDC2626))
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.top, 10)
            }

            Button {
                submit()
            } label: {
                HStack(spacing: 8) {
                    if isSubmitting || auth.isLoading {
                        ProgressView()
                            .tint(.white)
                            .frame(width: 22, height: 22)
                    }
                    Text("Continue / Login")
                        .font(.system(size: 16, weight: .bold))
                }
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background(LinearGradient(
                    colors: [AppTheme.brandPurple, AppTheme.brandPrimary],
                    startPoint: .topLeading, endPoint: .bottomTrailing))
                .clipShape(RoundedRectangle(cornerRadius: 14,
                                            style: .continuous))
            }
            .buttonStyle(.plain)
            .disabled(isSubmitting || auth.isLoading)
            .padding(.top, 6)

            orDivider

            Button {
                googleSignIn()
            } label: {
                HStack(spacing: 12) {
                    Text("G")
                        .font(.system(size: 22, weight: .bold))
                        .foregroundStyle(LinearGradient(
                            colors: [Color(hex: 0x4285F4),
                                     Color(hex: 0xEA4335),
                                     Color(hex: 0xFBBC05),
                                     Color(hex: 0x34A853)],
                            startPoint: .topLeading,
                            endPoint: .bottomTrailing))
                    Text("Login to Google")
                        .font(.system(size: 15, weight: .bold))
                        .foregroundStyle(AppTheme.textPrimary)
                }
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background(Color(light: 0xFFFFFF, dark: 0x1E1E34))
                .clipShape(RoundedRectangle(cornerRadius: 14,
                                            style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .stroke(Color(light: 0xCBD5E1, dark: 0x4B5563),
                                lineWidth: 1)
                )
            }
            .buttonStyle(.plain)
            .disabled(isSubmitting || auth.isLoading)
            .opacity(isSubmitting || auth.isLoading ? 0.6 : 1)
        }
        .padding(24)
        .background(AppTheme.surface)
        .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    private var orDivider: some View {
        HStack(spacing: 12) {
            Rectangle()
                .fill(AppTheme.border)
                .frame(height: 1)
            Text("OR")
                .font(.system(size: 12, weight: .bold))
                .foregroundStyle(AppTheme.textSecondary)
                .padding(.horizontal, 12)
            Rectangle()
                .fill(AppTheme.border)
                .frame(height: 1)
        }
        .padding(.top, 8)
    }

    // Floating-label outlined field (audit §9.3).
    private func fieldShell<Content: View>(
        label: String,
        @ViewBuilder content: () -> Content
    ) -> some View {
        ZStack(alignment: .topLeading) {
            HStack(spacing: 10) {
                content()
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 15)
            .background(Color(light: 0xF9FAFB, dark: 0x1E1E34))
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .stroke(Color(light: 0xD1D5DB, dark: 0x33334D),
                            lineWidth: 1)
            )
            Text(label)
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(AppTheme.textSecondary)
                .padding(.horizontal, 5)
                .background(Color(light: 0xF9FAFB, dark: 0x1E1E34))
                .offset(x: 14, y: -7)
        }
        .padding(.top, 7)
    }

    private func authField(label: String,
                           placeholder: String,
                           text: Binding<String>,
                           systemImage: String,
                           keyboard: UIKeyboardType = .default,
                           contentType: UITextContentType? = nil) -> some View {
        fieldShell(label: label) {
            Image(systemName: systemImage)
                .foregroundStyle(AppTheme.brandPrimary)
            TextField(placeholder, text: text)
                .font(.system(size: 14))
                .keyboardType(keyboard)
                .textContentType(contentType)
                .submitLabel(.next)
                .textInputAutocapitalization(keyboard == .emailAddress ? .never : .words)
                .autocorrectionDisabled(keyboard == .emailAddress)
        }
    }

    private var passwordField: some View {
        fieldShell(label: "Password") {
            Image(systemName: "lock.fill")
                .foregroundStyle(AppTheme.brandPrimary)
            Group {
                if passwordVisible {
                    TextField("••••••••", text: $passwordInput)
                } else {
                    SecureField("••••••••", text: $passwordInput)
                }
            }
            .font(.system(size: 14))
            .textContentType(.password)
            .submitLabel(.go)
            .onSubmit { submit() }
            .textInputAutocapitalization(.never)
            .autocorrectionDisabled()
            Button {
                passwordVisible.toggle()
            } label: {
                Image(systemName: passwordVisible ? "eye.slash.fill" : "eye.fill")
                    .foregroundStyle(AppTheme.textSecondary)
            }
            .buttonStyle(.plain)
        }
    }

    // MARK: - Actions

    private func submit() {
        let email = emailInput.trimmingCharacters(in: .whitespaces).lowercased()
        let name = nameInput.trimmingCharacters(in: .whitespaces)
        localError = nil

        guard isValidEmail(email) else {
            localError = "Invalid email address"
            return
        }
        // 6-char check yahan mat lagao: admin password chhota ho to
        // login yahi ruk jata tha. Signup par AuthManager check karta hai.
        guard !passwordInput.isEmpty else {
            localError = "Please enter your password"
            return
        }

        isSubmitting = true
        Task {
            do {
                // Unified flow (Android jaisa): pehle login (admin
                // check samet), account na ho aur naam bhara ho tab
                // naya account. Naam bhara hone se admin login ab
                // bypass nahi hoga.
                _ = try await auth.signInOrSignUp(name: name,
                                                  email: email,
                                                  password: passwordInput)
                if !embedded {
                    dismiss()
                }
            } catch {
                localError = error.localizedDescription
            }
            isSubmitting = false
        }
    }

    // "Login to Google" button: user ke kehne par ab koi web sheet /
    // external browser nahi khulta. App ke andar hi native email +
    // password form sheet khulti hai, wahi se login ya account create
    // ho jata hai (unified signInOrSignUp flow).
    private func googleSignIn() {
        guard !isSubmitting else { return }
        localError = nil
        KeyboardDismisser.dismiss()
        showGoogleForm = true
    }

    private func isValidEmail(_ email: String) -> Bool {
        let pattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
        return email.range(of: pattern, options: .regularExpression) != nil
    }
}

// MARK: - "Login to Google" in-app form sheet
// User instruction: button dabane par app ke andar hi email/password
// form khule, wahi se account create ho jaye. Koi web sheet ya
// external browser nahi. Wahi unified AuthManager flow use hota hai
// jo main login form use karta hai (admin check samet).

private struct GoogleLoginFormSheet: View {
    var onSuccess: () -> Void

    @EnvironmentObject private var auth: AuthManager
    @Environment(\.dismiss) private var dismiss

    @State private var nameInput = ""
    @State private var emailInput = ""
    @State private var passwordInput = ""
    @State private var passwordVisible = false
    @State private var isSubmitting = false
    @State private var localError: String?
    @State private var showErrorAlert = false
    @FocusState private var focusedField: Field?

    private enum Field { case name, email, password }

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(spacing: 16) {
                    header
                    formCard
                    Text("Protected by Role-Based Access Control")
                        .font(.system(size: 12))
                        .foregroundStyle(AppTheme.textSecondary)
                        .padding(.top, 8)
                }
                .padding(.horizontal, 24)
                .padding(.top, 12)
                .padding(.bottom, 22)
                .frame(maxWidth: 560)
                .frame(maxWidth: .infinity)
            }
            .background(AppTheme.background)
            .scrollDismissesKeyboard(.interactively)
            .dismissKeyboardOnDisappear()
            .navigationBarHidden(true)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button {
                        KeyboardDismisser.dismiss()
                        dismiss()
                    } label: {
                        Image(systemName: "xmark.circle.fill")
                            .font(.system(size: 24))
                            .foregroundStyle(AppTheme.textSecondary)
                    }
                }
            }
        }
        .presentationDetents([.large])
        .presentationDragIndicator(.visible)
        .onChange(of: localError) { error in
            if error != nil { showErrorAlert = true }
        }
        .alert("Login Problem", isPresented: $showErrorAlert) {
            Button("OK", role: .cancel) { }
        } message: {
            Text(localError ?? "")
        }
    }

    private var header: some View {
        VStack(spacing: 14) {
            HStack {
                Button {
                    KeyboardDismisser.dismiss()
                    dismiss()
                } label: {
                    Image(systemName: "arrow.left")
                        .font(.system(size: 24, weight: .semibold))
                        .foregroundStyle(AppTheme.textPrimary)
                        .frame(width: 42, height: 42)
                }
                .buttonStyle(.plain)
                Spacer()
            }
            ZStack {
                Circle()
                    .fill(Color(light: 0xFFFFFF, dark: 0x1E1E34))
                    .frame(width: 76, height: 76)
                    .overlay(Circle().stroke(AppTheme.border, lineWidth: 1))
                Text("G")
                    .font(.system(size: 40, weight: .bold))
                    .foregroundStyle(LinearGradient(
                        colors: [Color(hex: 0x4285F4),
                                 Color(hex: 0xEA4335),
                                 Color(hex: 0xFBBC05),
                                 Color(hex: 0x34A853)],
                        startPoint: .topLeading,
                        endPoint: .bottomTrailing))
            }
            VStack(spacing: 6) {
                Text("Login to Google")
                    .font(.system(size: 28, weight: .heavy))
                    .foregroundStyle(AppTheme.textPrimary)
                Text("Enter your email and password to log in or create an account")
                    .font(.system(size: 14))
                    .foregroundStyle(AppTheme.textSecondary)
                    .multilineTextAlignment(.center)
            }
        }
    }

    private var formCard: some View {
        VStack(spacing: 14) {
            sheetField(label: "Full Name (Optional)",
                       placeholder: "Enter your full name",
                       text: $nameInput,
                       systemImage: "person.fill",
                       contentType: .name,
                       field: .name)
            sheetField(label: "Email Address",
                       placeholder: "Enter your email",
                       text: $emailInput,
                       systemImage: "envelope.fill",
                       keyboard: .emailAddress,
                       contentType: .emailAddress,
                       field: .email)
            passwordField

            if let error = localError {
                Text(error)
                    .font(.system(size: 13, weight: .medium))
                    .foregroundStyle(Color(hex: 0xDC2626))
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(.top, 10)
            }

            Button {
                submit()
            } label: {
                HStack(spacing: 8) {
                    if isSubmitting || auth.isLoading {
                        ProgressView()
                            .tint(.white)
                            .frame(width: 22, height: 22)
                    }
                    Text("Login / Create Account")
                        .font(.system(size: 16, weight: .bold))
                }
                .foregroundStyle(.white)
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background(LinearGradient(
                    colors: [AppTheme.brandPurple, AppTheme.brandPrimary],
                    startPoint: .topLeading, endPoint: .bottomTrailing))
                .clipShape(RoundedRectangle(cornerRadius: 14,
                                            style: .continuous))
            }
            .buttonStyle(.plain)
            .disabled(isSubmitting || auth.isLoading)
            .opacity(isSubmitting || auth.isLoading ? 0.6 : 1)
            .padding(.top, 6)

            Text("New user? Fill your name above and your account will be created.")
                .font(.system(size: 12))
                .foregroundStyle(AppTheme.textSecondary)
                .multilineTextAlignment(.center)
        }
        .padding(24)
        .background(.ultraThinMaterial)
        .background(AppTheme.surface.opacity(0.85))
        .clipShape(RoundedRectangle(cornerRadius: 22, style: .continuous))
        .overlay(
            RoundedRectangle(cornerRadius: 22, style: .continuous)
                .stroke(AppTheme.border, lineWidth: 1)
        )
    }

    private func fieldShell<Content: View>(
        label: String,
        @ViewBuilder content: () -> Content
    ) -> some View {
        ZStack(alignment: .topLeading) {
            HStack(spacing: 10) {
                content()
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 15)
            .background(Color(light: 0xF9FAFB, dark: 0x1E1E34))
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .stroke(Color(light: 0xD1D5DB, dark: 0x33334D),
                            lineWidth: 1)
            )
            Text(label)
                .font(.system(size: 11, weight: .semibold))
                .foregroundStyle(AppTheme.textSecondary)
                .padding(.horizontal, 5)
                .background(Color(light: 0xF9FAFB, dark: 0x1E1E34))
                .offset(x: 14, y: -7)
        }
        .padding(.top, 7)
    }

    private func sheetField(label: String,
                            placeholder: String,
                            text: Binding<String>,
                            systemImage: String,
                            keyboard: UIKeyboardType = .default,
                            contentType: UITextContentType? = nil,
                            field: Field) -> some View {
        fieldShell(label: label) {
            Image(systemName: systemImage)
                .foregroundStyle(AppTheme.brandPrimary)
            TextField(placeholder, text: text)
                .font(.system(size: 14))
                .keyboardType(keyboard)
                .textContentType(contentType)
                .submitLabel(.next)
                .focused($focusedField, equals: field)
                .onSubmit {
                    focusedField = field == .name ? .email : .password
                }
                .textInputAutocapitalization(keyboard == .emailAddress ? .never : .words)
                .autocorrectionDisabled(keyboard == .emailAddress)
        }
    }

    private var passwordField: some View {
        fieldShell(label: "Password") {
            Image(systemName: "lock.fill")
                .foregroundStyle(AppTheme.brandPrimary)
            Group {
                if passwordVisible {
                    TextField("••••••••", text: $passwordInput)
                } else {
                    SecureField("••••••••", text: $passwordInput)
                }
            }
            .font(.system(size: 14))
            .textContentType(.password)
            .submitLabel(.go)
            .focused($focusedField, equals: .password)
            .onSubmit { submit() }
            .textInputAutocapitalization(.never)
            .autocorrectionDisabled()
            Button {
                passwordVisible.toggle()
            } label: {
                Image(systemName: passwordVisible ? "eye.slash.fill" : "eye.fill")
                    .foregroundStyle(AppTheme.textSecondary)
            }
            .buttonStyle(.plain)
        }
    }

    private func submit() {
        let email = emailInput.trimmingCharacters(in: .whitespaces).lowercased()
        let name = nameInput.trimmingCharacters(in: .whitespaces)
        localError = nil

        let pattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
        guard email.range(of: pattern, options: .regularExpression) != nil else {
            localError = "Invalid email address"
            return
        }
        guard !passwordInput.isEmpty else {
            localError = "Please enter your password"
            return
        }

        KeyboardDismisser.dismiss()
        isSubmitting = true
        Task {
            do {
                // Unified flow: pehle login (admin check samet),
                // account na ho aur naam bhara ho tab naya account
                // create. Session asli uid ke saath banta hai.
                _ = try await auth.signInOrSignUp(name: name,
                                                  email: email,
                                                  password: passwordInput)
                isSubmitting = false
                onSuccess()
            } catch {
                localError = error.localizedDescription
                isSubmitting = false
            }
        }
    }
}
