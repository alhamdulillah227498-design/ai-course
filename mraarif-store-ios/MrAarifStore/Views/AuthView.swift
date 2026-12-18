import SwiftUI
import UIKit

// Android AuthScreen ka SwiftUI version: gradient logo box, "Login to
// Continue", Full Name (Optional) / Email / Password (show-hide),
// Continue / Login button, OR divider, Google button.
// Login/SignUp ek hi screen par toggle se (Android unified flow) —
// galat password par auto-signup nahi hota taaki account bypass na bane.
// embedded=true: Me tab ke andar (guest), warna sheet with close button.

struct AuthView: View {
    var embedded: Bool = false

    @EnvironmentObject private var auth: AuthManager
    @Environment(\.dismiss) private var dismiss

    @State private var isSignUp = false
    @State private var nameInput = ""
    @State private var emailInput = ""
    @State private var passwordInput = ""
    @State private var passwordVisible = false
    @State private var isSubmitting = false
    @State private var localError: String?
    @State private var infoMessage: String?
    @State private var showGooglePrompt = false
    @State private var googleEmailInput = ""

    var body: some View {
        if embedded {
            content
        } else {
            NavigationStack {
                content
                    .toolbar {
                        ToolbarItem(placement: .cancellationAction) {
                            Button("Band karo") { dismiss() }
                        }
                    }
            }
            .studentTheme()
        }
    }

    private var content: some View {
        ScrollView {
            VStack(spacing: 16) {
                logoSection
                formCard
                Text("Protected by Role-Based Access Control")
                    .font(.caption)
                    .foregroundStyle(AppTheme.textSecondary)
                    .padding(.top, 8)
            }
            .padding(.horizontal, 24)
            .padding(.vertical, 24)
            .frame(maxWidth: 560)
            .frame(maxWidth: .infinity)
        }
        .background(AppTheme.background)
        .alert("Login to Google", isPresented: $showGooglePrompt) {
            TextField("Google email", text: $googleEmailInput)
                .keyboardType(.emailAddress)
                .textInputAutocapitalization(.never)
            Button("Continue") { googleSignIn() }
            Button("Cancel", role: .cancel) {}
        } message: {
            Text("iPhone par Google account picker ke liye Google Sign-In SDK chahiye (phase-2). Abhi apna Google email daal kar continue karo.")
        }
        .onChange(of: auth.currentUser) { user in
            if user != nil && !embedded {
                dismiss()
            }
        }
    }

    private var logoSection: some View {
        VStack(spacing: 14) {
            ZStack {
                RoundedRectangle(cornerRadius: 22, style: .continuous)
                    .fill(AppTheme.brandGradient)
                    .frame(width: 76, height: 76)
                Image(systemName: "graduationcap.fill")
                    .font(.system(size: 38))
                    .foregroundStyle(.white)
            }
            Text("Login to Continue")
                .font(.system(size: 28, weight: .heavy))
                .foregroundStyle(AppTheme.textPrimary)
            Text("Enter your details to log in or create an account")
                .font(.subheadline)
                .foregroundStyle(AppTheme.textSecondary)
                .multilineTextAlignment(.center)
        }
    }

    private var formCard: some View {
        VStack(spacing: 14) {
            authField(
                label: isSignUp ? "Full Name" : "Full Name (Optional)",
                placeholder: "Enter your full name",
                text: $nameInput,
                systemImage: "person.fill"
            )
            authField(
                label: "Email Address",
                placeholder: "Enter your email",
                text: $emailInput,
                systemImage: "envelope.fill",
                keyboard: .emailAddress
            )
            passwordField

            if let error = localError ?? auth.errorMessage {
                Text(error)
                    .font(.footnote.weight(.medium))
                    .foregroundStyle(AppTheme.accentCoral)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }
            if let infoMessage {
                Text(infoMessage)
                    .font(.footnote.weight(.medium))
                    .foregroundStyle(AppTheme.accentSuccess)
                    .frame(maxWidth: .infinity, alignment: .leading)
            }

            StudentPrimaryButton(
                title: isSignUp ? "Create Account / Sign Up" : "Continue / Login",
                isLoading: isSubmitting || auth.isLoading
            ) {
                submit()
            }
            .padding(.top, 6)

            orDivider

            Button {
                googleEmailInput = emailInput
                showGooglePrompt = true
            } label: {
                HStack(spacing: 12) {
                    Text("G")
                        .font(.headline.bold())
                        .foregroundStyle(AppTheme.brandPrimary)
                    Text(isSignUp ? "Sign up to Google" : "Login to Google")
                        .font(.subheadline.bold())
                        .foregroundStyle(AppTheme.textPrimary)
                }
                .frame(maxWidth: .infinity)
                .frame(height: 52)
                .background(AppTheme.surface)
                .clipShape(RoundedRectangle(cornerRadius: 14, style: .continuous))
                .overlay(
                    RoundedRectangle(cornerRadius: 14, style: .continuous)
                        .stroke(AppTheme.border, lineWidth: 1.2)
                )
            }
            .buttonStyle(.plain)

            HStack(spacing: 4) {
                Text(isSignUp ? "Already have an account?" : "New here?")
                    .font(.footnote)
                    .foregroundStyle(AppTheme.textSecondary)
                Button(isSignUp ? "Login" : "Create account") {
                    isSignUp.toggle()
                    localError = nil
                    infoMessage = nil
                }
                .font(.footnote.bold())
                .foregroundStyle(AppTheme.brandPrimary)
            }
            .padding(.top, 2)

            Button("Resend verification email") {
                resendVerification()
            }
            .font(.footnote.bold())
            .foregroundStyle(AppTheme.brandPrimary)
        }
        .padding(24)
        .studentCard()
    }

    private var orDivider: some View {
        HStack(spacing: 12) {
            Rectangle()
                .fill(AppTheme.border)
                .frame(height: 1)
            Text("OR")
                .font(.caption.bold())
                .foregroundStyle(AppTheme.textSecondary)
            Rectangle()
                .fill(AppTheme.border)
                .frame(height: 1)
        }
        .padding(.vertical, 4)
    }

    private func authField(label: String,
                           placeholder: String,
                           text: Binding<String>,
                           systemImage: String,
                           keyboard: UIKeyboardType = .default) -> some View {
        VStack(alignment: .leading, spacing: 6) {
            Text(label)
                .font(.caption.bold())
                .foregroundStyle(AppTheme.textSecondary)
            HStack(spacing: 10) {
                Image(systemName: systemImage)
                    .foregroundStyle(AppTheme.brandPrimary)
                TextField(placeholder, text: text)
                    .keyboardType(keyboard)
                    .textInputAutocapitalization(keyboard == .emailAddress ? .never : .words)
                    .autocorrectionDisabled(keyboard == .emailAddress)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 13)
            .background(AppTheme.surfaceVariant.opacity(0.6))
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .stroke(AppTheme.border, lineWidth: 1)
            )
        }
    }

    private var passwordField: some View {
        VStack(alignment: .leading, spacing: 6) {
            Text("Password")
                .font(.caption.bold())
                .foregroundStyle(AppTheme.textSecondary)
            HStack(spacing: 10) {
                Image(systemName: "lock.fill")
                    .foregroundStyle(AppTheme.brandPrimary)
                Group {
                    if passwordVisible {
                        TextField("••••••••", text: $passwordInput)
                    } else {
                        SecureField("••••••••", text: $passwordInput)
                    }
                }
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
            .padding(.horizontal, 12)
            .padding(.vertical, 13)
            .background(AppTheme.surfaceVariant.opacity(0.6))
            .clipShape(RoundedRectangle(cornerRadius: 12, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 12, style: .continuous)
                    .stroke(AppTheme.border, lineWidth: 1)
            )
        }
    }

    // MARK: - Actions (Android validation messages)

    private func submit() {
        let email = emailInput.trimmingCharacters(in: .whitespaces).lowercased()
        let name = nameInput.trimmingCharacters(in: .whitespaces)
        localError = nil
        infoMessage = nil

        guard isValidEmail(email) else {
            localError = "Invalid email address"
            return
        }
        guard passwordInput.count >= 6 else {
            localError = "Password must be at least 6 characters"
            return
        }
        if isSignUp && name.isEmpty {
            localError = "All fields are required"
            return
        }

        isSubmitting = true
        Task {
            do {
                if isSignUp {
                    _ = try await auth.signUp(name: name,
                                              email: email,
                                              password: passwordInput)
                } else {
                    _ = try await auth.signIn(email: email,
                                              password: passwordInput)
                }
                if !embedded {
                    dismiss()
                }
            } catch {
                localError = error.localizedDescription
            }
            isSubmitting = false
        }
    }

    private func googleSignIn() {
        let email = googleEmailInput.trimmingCharacters(in: .whitespaces).lowercased()
        guard isValidEmail(email) else {
            localError = "Invalid email address"
            return
        }
        isSubmitting = true
        localError = nil
        Task {
            do {
                _ = try await auth.signInWithGoogle(
                    email: email,
                    name: nameInput.trimmingCharacters(in: .whitespaces)
                )
                if !embedded {
                    dismiss()
                }
            } catch {
                localError = error.localizedDescription
            }
            isSubmitting = false
        }
    }

    private func resendVerification() {
        let email = emailInput.trimmingCharacters(in: .whitespaces).lowercased()
        guard isValidEmail(email) else {
            localError = "Please enter your email address"
            return
        }
        isSubmitting = true
        localError = nil
        infoMessage = nil
        Task {
            do {
                infoMessage = try await auth.resendVerificationEmail(email: email)
            } catch {
                localError = error.localizedDescription
            }
            isSubmitting = false
        }
    }

    private func isValidEmail(_ email: String) -> Bool {
        let pattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
        return email.range(of: pattern, options: .regularExpression) != nil
    }
}
