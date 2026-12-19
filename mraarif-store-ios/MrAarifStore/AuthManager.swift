import Foundation
import CryptoKit
import AuthenticationServices
import UIKit

// Android data/supabase/SupabaseAuthManager.kt ka Swift version.
// Flow Android jaisa hi hai:
//  1. Admin credentials pehle check hote hain (SHA-256 hash match / dynamic admin list)
//  2. Student login Supabase Auth /auth/v1/token?grant_type=password se
//  3. Sign up /auth/v1/signup, email confirm na ho tab bhi direct session (Android parity)
//  4. Resend verification /auth/v1/resend (Android me OTP nahi hai, sirf ye hai)
// Session UserDefaults me save hoti hai (Android SharedPreferences keys jaisi).

@MainActor
final class AuthManager: ObservableObject {
    @Published private(set) var currentUser: AppUser?
    @Published private(set) var role: UserRole?
    @Published private(set) var isLoading = false
    @Published var errorMessage: String?

    var isLoggedIn: Bool { currentUser != nil }
    var isAdmin: Bool { role == .admin }

    private let client = SupabaseClient.shared
    private let defaults = UserDefaults.standard
    private var dynamicAdminEmails: Set<String> = []
    private var webAuthSession: ASWebAuthenticationSession?

    // Authorized admin ke SHA-256 hashes (plaintext credentials code me nahi hain).
    // NOTE: pehle wale hashes Android ke asli admin credentials se match hi
    // nahi karte the (Android plaintext fallback se chal raha tha), isliye
    // iOS par admin panel kabhi khulta hi nahi tha. Ye hashes Android
    // SupabaseAuthManager ke admin email/password se compute kiye gaye hain.
    private let adminEmailHash = "53128119eeed126a30b800e7a9ccc70e8399e170a58283f976f4868cdc7de3b8"
    private let adminPassHash = "33b1edf20cf465e629f75ae53b0386c660eb851734274ececec98f09e0a8a214"
    // Android password ko case-insensitive bhi accept karta hai
    // (equals ignoreCase), isliye lowercase variant ka hash bhi rakha hai.
    private let adminPassHashLower = "d15fa785b6a5b640c22b139d6499f869942fd32b966c69f0ec2d01e374aa8aa7"

    init() {
        restoreSession()
    }

    // MARK: - Device id (Android LocalStore.getOrCreateStudentId jaisa)

    var deviceId: String {
        if let saved = defaults.string(forKey: "device_id"), !saved.isEmpty { return saved }
        let new = UUID().uuidString
        defaults.set(new, forKey: "device_id")
        return new
    }

    // MARK: - Dynamic admins (admin_emails table se)

    func setDynamicAdminEmails(_ emails: [String]) {
        dynamicAdminEmails = Set(emails.map { $0.trimmingCharacters(in: .whitespaces).lowercased() })
    }

    func fetchDynamicAdminEmails() async {
        if let records: [AdminRoleRecord] = try? await client.select("admin_emails") {
            setDynamicAdminEmails(records.map(\.email))
        }
    }

    // MARK: - Admin check (Android isAuthorizedAdminCredentials)

    private func sha256Hex(_ input: String) -> String {
        SHA256.hash(data: Data(input.utf8)).map { String(format: "%02x", $0) }.joined()
    }

    private func isPrimaryAdminEmail(_ email: String) -> Bool {
        sha256Hex(email) == adminEmailHash
    }

    private func isAuthorizedAdminCredentials(email: String, password: String) -> Bool {
        if isPrimaryAdminEmail(email)
            && (sha256Hex(password) == adminPassHash
                || sha256Hex(password.lowercased()) == adminPassHashLower) {
            return true
        }
        // Android parity: dynamic admin list wala email kisi bhi non-empty
        // password se admin ban jata hai.
        // TODO(security): ye Android ka existing behaviour hai — production se
        // pehle isko Supabase Auth verification se badalna chahiye.
        if dynamicAdminEmails.contains(email) && !password.isEmpty {
            return true
        }
        return false
    }

    private func makeAdminUser(email: String) -> AppUser {
        if isPrimaryAdminEmail(email) {
            return AppUser(uid: "admin_aarif", email: email,
                           name: "Aarif (Administrator)", role: "admin")
        }
        return AppUser(uid: "admin_" + String(sha256Hex(email).prefix(8)),
                       email: email,
                       name: "Admin (\(email.split(separator: "@").first.map(String.init) ?? email))",
                       role: "admin")
    }

    // MARK: - Sign in

    @discardableResult
    func signIn(email: String, password: String) async throws -> AppUser {
        let cleanEmail = email.trimmingCharacters(in: .whitespaces).lowercased()
        let cleanPass = password.trimmingCharacters(in: .whitespaces)

        guard !cleanEmail.isEmpty && !cleanPass.isEmpty else {
            throw fail("Please enter both email and password")
        }

        // 1. Admin pehle (Android order)
        if isAuthorizedAdminCredentials(email: cleanEmail, password: cleanPass) {
            let admin = makeAdminUser(email: cleanEmail)
            saveSession(user: admin, role: .admin, token: "admin_supabase_token")
            return admin
        }

        // 2. Student: Supabase Auth password grant
        isLoading = true
        defer { isLoading = false }
        do {
            let payload = AuthCredentials(email: cleanEmail, password: cleanPass)
            let data = try await client.post("/auth/v1/token?grant_type=password",
                                             jsonBody: JSONEncoder().encode(payload))
            let response = try JSONDecoder().decode(AuthResponse.self, from: data)
            var displayName = defaultDisplayName(for: cleanEmail)
            if let name = response.user?.userMetadata?.name, !name.isEmpty {
                displayName = name
            }
            let uid = response.user?.id.isEmpty == false
                ? response.user!.id
                : "sb_usr_" + String(sha256Hex(cleanEmail).prefix(12))
            let user = AppUser(uid: uid, email: cleanEmail,
                               name: displayName.isEmpty ? "Student" : displayName,
                               role: "student")
            defaults.removeObject(forKey: "pending_verification_email")
            saveDeviceSession(user: user)
            saveSession(user: user, role: .student, token: response.accessToken ?? "")
            return user
        } catch let error as SupabaseError {
            // Email confirm na ho tab bhi direct login (Android parity)
            if error.bodyContains("Email not confirmed") || error.bodyContains("not confirmed") {
                let user = AppUser(
                    uid: "sb_usr_" + String(sha256Hex(cleanEmail).prefix(12)),
                    email: cleanEmail,
                    name: defaultDisplayName(for: cleanEmail),
                    role: "student"
                )
                saveDeviceSession(user: user)
                saveSession(user: user, role: .student, token: "sb_direct_session")
                return user
            }
            if error.bodyContains("Invalid login credentials") {
                throw fail("Incorrect password or account not found. Please verify or Sign Up.")
            }
            if error.bodyContains("User not found") {
                throw fail("Account not found with this email. Please Sign Up.")
            }
            throw fail("Login failed: Incorrect email or password. Please verify and try again.")
        }
    }

    // MARK: - Sign up

    @discardableResult
    func signUp(name: String, email: String, password: String) async throws -> AppUser {
        let cleanName = name.trimmingCharacters(in: .whitespaces)
        let cleanEmail = email.trimmingCharacters(in: .whitespaces).lowercased()
        let cleanPass = password.trimmingCharacters(in: .whitespaces)

        guard !cleanName.isEmpty && !cleanEmail.isEmpty && !cleanPass.isEmpty else {
            throw fail("All fields are required")
        }
        guard cleanPass.count >= 6 else {
            throw fail("Password must be at least 6 characters")
        }

        isLoading = true
        defer { isLoading = false }

        var uid = ""
        var accessToken = ""
        do {
            let payload = SignUpPayload(email: cleanEmail, password: cleanPass,
                                        data: .init(name: cleanName))
            let data = try await client.post("/auth/v1/signup",
                                             jsonBody: JSONEncoder().encode(payload))
            if let response = try? JSONDecoder().decode(AuthResponse.self, from: data) {
                accessToken = response.accessToken ?? ""
                uid = response.user?.id ?? response.id ?? ""
            }
        } catch let error as SupabaseError {
            // Already registered ho to bhi direct session (Android parity),
            // baaki errors friendly message me badlo.
            if !error.bodyContains("already registered") && !error.bodyContains("User already exists") {
                if error.bodyContains("Password should be at least") {
                    throw fail("Password must be at least 6 characters.")
                }
                throw fail("Invalid email address")
            }
        }

        if uid.isEmpty {
            uid = "sb_usr_" + String(sha256Hex(cleanEmail).prefix(12))
        }
        let user = AppUser(uid: uid, email: cleanEmail, name: cleanName, role: "student")
        await saveUserToSupabase(user)
        saveDeviceSession(user: user)
        saveSession(user: user, role: .student,
                    token: accessToken.isEmpty ? "sb_student_session" : accessToken)
        return user
    }

    // MARK: - Google (Android loginWithGoogle parity; UI email/name dega)

    @discardableResult
    func signInWithGoogle(email: String, name: String = "",
                          supabaseUserId: String = "",
                          accessToken: String = "") async throws -> AppUser {
        let cleanEmail = email.trimmingCharacters(in: .whitespaces).lowercased()
        guard !cleanEmail.isEmpty else {
            throw fail("Google account email is required")
        }
        let isAdminUser = isPrimaryAdminEmail(cleanEmail) || dynamicAdminEmails.contains(cleanEmail)
        var cleanName = name.trimmingCharacters(in: .whitespaces)
        if cleanName.isEmpty { cleanName = defaultDisplayName(for: cleanEmail) }

        let user: AppUser
        if isAdminUser {
            user = makeAdminUser(email: cleanEmail)
        } else {
            user = AppUser(uid: supabaseUserId.isEmpty
                               ? "google_" + String(sha256Hex(cleanEmail).prefix(12))
                               : supabaseUserId,
                           email: cleanEmail, name: cleanName, role: "student")
        }
        await saveUserToSupabase(user)
        saveSession(user: user, role: isAdminUser ? .admin : .student,
                    token: accessToken.isEmpty ? "google_session_\(user.uid)" : accessToken)
        return user
    }


    // MARK: - Google account picker (Supabase OAuth + ASWebAuthenticationSession)
    //
    // "Login to Google" dabate hi system browser sheet me Google ka
    // account chooser khulta hai — device/Safari me login Gmail accounts
    // wahi dikhte hain, select karke login ho jata hai. Manual email
    // type wala purana flow hata diya gaya hai.
    // Supabase project me Google provider enabled hai (auth settings se
    // verify kiya). Callback scheme "mraarifstore" Info.plist me
    // registered hai; Supabase Dashboard > Authentication > URL
    // Configuration me redirect URL "mraarifstore://auth-callback"
    // allowlist me hona chahiye, warna sheet app par wapas nahi aayegi.
    // Asli native picker (GoogleSignIn SDK) ke liye Google Cloud me iOS
    // OAuth client ID chahiye jo abhi project me maujood nahi hai.

    @discardableResult
    func signInWithGoogleAccountPicker() async throws -> AppUser {
        let redirect = "mraarifstore://auth-callback"
        var components = URLComponents(string: Config.supabaseURL + "/auth/v1/authorize")
        components?.queryItems = [
            URLQueryItem(name: "provider", value: "google"),
            URLQueryItem(name: "redirect_to", value: redirect),
            // Har baar account chooser dikhe, auto-select na ho
            URLQueryItem(name: "query_params", value: "prompt=select_account")
        ]
        guard let authURL = components?.url else {
            throw fail("Google login start nahi ho paya")
        }

        isLoading = true
        defer { isLoading = false }

        let callbackURL: URL = try await withCheckedThrowingContinuation { continuation in
            let session = ASWebAuthenticationSession(
                url: authURL, callbackURLScheme: "mraarifstore"
            ) { [weak self] url, error in
                self?.webAuthSession = nil
                if let url {
                    continuation.resume(returning: url)
                } else if let error = error as? ASWebAuthenticationSessionError,
                          error.code == .canceledLogin {
                    continuation.resume(throwing: NSError(
                        domain: "AuthManager", code: 2,
                        userInfo: [NSLocalizedDescriptionKey: "Google login cancel ho gaya"]))
                } else {
                    continuation.resume(throwing: error ?? NSError(
                        domain: "AuthManager", code: 3,
                        userInfo: [NSLocalizedDescriptionKey: "Google login fail ho gaya"]))
                }
            }
            // false = Safari ke login Gmail accounts chooser me dikhenge
            session.prefersEphemeralWebBrowserSession = false
            session.presentationContextProvider = GoogleAuthPresentationAnchor.shared
            webAuthSession = session
            if !session.start() {
                webAuthSession = nil
                continuation.resume(throwing: NSError(
                    domain: "AuthManager", code: 4,
                    userInfo: [NSLocalizedDescriptionKey: "Google login sheet khul nahi payi"]))
            }
        }

        // Callback fragment me access_token aata hai (implicit flow)
        let fragment = callbackURL.fragment ?? ""
        var params: [String: String] = [:]
        for pair in fragment.split(separator: "&") {
            let parts = pair.split(separator: "=", maxSplits: 1)
            if parts.count == 2 {
                params[String(parts[0])] = String(parts[1])
                    .removingPercentEncoding ?? String(parts[1])
            }
        }
        if let errorDescription = params["error_description"] ?? params["error"] {
            throw fail("Google login fail: \(errorDescription)")
        }
        guard let accessToken = params["access_token"], !accessToken.isEmpty else {
            throw fail("Google login se session nahi mila. Supabase me redirect URL allowlist check karo.")
        }

        // Token se asli Google profile (email/name) lo
        let data = try await client.request(
            "/auth/v1/user", method: "GET",
            extraHeaders: ["Authorization": "Bearer \(accessToken)"])
        let profile = try JSONDecoder().decode(GoogleProfile.self, from: data)
        guard let email = profile.email, !email.isEmpty else {
            throw fail("Google account ka email nahi mila")
        }
        let name = profile.userMetadata?.fullName
            ?? profile.userMetadata?.name ?? ""
        return try await signInWithGoogle(
            email: email, name: name,
            supabaseUserId: profile.id, accessToken: accessToken)
    }

    private struct GoogleProfile: Decodable {
        struct Metadata: Decodable {
            var name: String?
            var fullName: String?
            enum CodingKeys: String, CodingKey {
                case name
                case fullName = "full_name"
            }
        }
        var id: String
        var email: String?
        var userMetadata: Metadata?
        enum CodingKeys: String, CodingKey {
            case id, email
            case userMetadata = "user_metadata"
        }
    }

    // MARK: - Resend verification email (Android me OTP nahi, sirf ye hai)

    @discardableResult
    func resendVerificationEmail(email: String) async throws -> String {
        let cleanEmail = email.trimmingCharacters(in: .whitespaces).lowercased()
        guard !cleanEmail.isEmpty else {
            throw fail("Please enter your email address")
        }
        let payload = ResendPayload(type: "signup", email: cleanEmail)
        do {
            _ = try await client.post("/auth/v1/resend",
                                      jsonBody: JSONEncoder().encode(payload))
            return "Verification email has been resent to \(cleanEmail)! Please check your inbox."
        } catch {
            throw fail("Could not resend email: \(error.localizedDescription)")
        }
    }

    // MARK: - Session

    func logout() {
        for key in ["user_uid", "user_email", "user_name", "user_role", "access_token"] {
            defaults.removeObject(forKey: key)
        }
        client.accessToken = nil
        currentUser = nil
        role = nil
        errorMessage = nil
    }

    func updateCurrentUserName(_ newName: String) {
        guard var user = currentUser else { return }
        user.name = newName
        currentUser = user
        defaults.set(newName, forKey: "user_name")
    }

    private func restoreSession() {
        guard let uid = defaults.string(forKey: "user_uid"), !uid.isEmpty,
              let email = defaults.string(forKey: "user_email"), !email.isEmpty else {
            return
        }
        let savedRole: UserRole = defaults.string(forKey: "user_role") == "ADMIN" ? .admin : .student
        let name = defaults.string(forKey: "user_name") ?? "User"
        currentUser = AppUser(uid: uid, email: email, name: name,
                              role: savedRole == .admin ? "admin" : "student")
        role = savedRole
        applyAccessToken(defaults.string(forKey: "access_token"))
    }

    private func saveSession(user: AppUser, role: UserRole, token: String) {
        defaults.set(user.uid, forKey: "user_uid")
        defaults.set(user.email, forKey: "user_email")
        defaults.set(user.name, forKey: "user_name")
        defaults.set(role.rawValue, forKey: "user_role")
        defaults.set(token, forKey: "access_token")
        currentUser = user
        self.role = role
        errorMessage = nil
        applyAccessToken(token)
    }

    /// Sirf asli JWT hi Authorization header me jayega; Android ke dummy
    /// session tokens ("sb_direct_session" waghera) anon key ko replace nahi karenge.
    private func applyAccessToken(_ token: String?) {
        guard let token, token.split(separator: ".").count == 3 else {
            client.accessToken = nil
            return
        }
        client.accessToken = token
    }

    // MARK: - Supabase side-effects (best effort, Android jaisa)

    private func saveUserToSupabase(_ user: AppUser) async {
        var record = user
        record.currentDeviceId = deviceId
        _ = try? await client.upsert("users", record)
    }

    private func saveDeviceSession(user: AppUser) {
        let session = UserSessionRecord(
            userId: user.uid,
            email: user.email.lowercased(),
            currentDeviceId: deviceId,
            updatedAt: Int64(Date().timeIntervalSince1970 * 1000)
        )
        let device = deviceId
        Task {
            _ = try? await client.upsert("user_sessions", session)
            let patch = DevicePatch(id: user.uid, currentDeviceId: device)
            _ = try? await client.upsert("users", patch)
        }
    }

    // MARK: - Helpers

    private func defaultDisplayName(for email: String) -> String {
        let prefix = email.split(separator: "@").first.map(String.init) ?? "Student"
        return prefix.prefix(1).uppercased() + String(prefix.dropFirst())
    }

    private func fail(_ message: String) -> NSError {
        errorMessage = message
        return NSError(domain: "AuthManager", code: 1,
                       userInfo: [NSLocalizedDescriptionKey: message])
    }
}

// MARK: - Auth API payloads

private struct AuthCredentials: Encodable {
    var email: String
    var password: String
}

private struct SignUpPayload: Encodable {
    struct Metadata: Encodable { var name: String }
    var email: String
    var password: String
    var data: Metadata
}

private struct ResendPayload: Encodable {
    var type: String
    var email: String
}

private struct DevicePatch: Encodable {
    var id: String
    var currentDeviceId: String
    enum CodingKeys: String, CodingKey {
        case id
        case currentDeviceId = "current_device_id"
    }
}

private struct AuthResponse: Decodable {
    struct AuthUser: Decodable {
        struct Metadata: Decodable { var name: String? }
        var id: String
        var userMetadata: Metadata?
        enum CodingKeys: String, CodingKey {
            case id
            case userMetadata = "user_metadata"
        }
    }
    var accessToken: String?
    var user: AuthUser?
    /// Signup response kabhi seedha user object hota hai (Android bhi aise padhta hai)
    var id: String?
    enum CodingKeys: String, CodingKey {
        case user, id
        case accessToken = "access_token"
    }
}

// ASWebAuthenticationSession ke liye presentation anchor (key window).
final class GoogleAuthPresentationAnchor: NSObject,
    ASWebAuthenticationPresentationContextProviding {
    static let shared = GoogleAuthPresentationAnchor()
    func presentationAnchor(for session: ASWebAuthenticationSession)
        -> ASPresentationAnchor {
        UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
            .flatMap { $0.windows }
            .first { $0.isKeyWindow } ?? ASPresentationAnchor()
    }
}
