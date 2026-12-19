import Foundation
import CryptoKit
import AuthenticationServices
import SafariServices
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
    private var googleContinuation: CheckedContinuation<URL, Error>?
    private weak var googleSafariVC: SFSafariViewController?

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
        // Purana (expired) session token auth request ke saath gaya to
        // GoTrue 401 de sakta hai — fresh login se pehle saaf karo.
        client.accessToken = nil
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
            saveSession(user: user, role: .student, token: response.accessToken ?? "",
                        refreshToken: response.refreshToken)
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
        } catch let error as URLError {
            throw fail(networkMessage(error))
        } catch {
            // Decode waghera ka raw error user ko mat dikhao
            if (error as NSError).domain == "AuthManager" { throw error }
            throw fail("Login failed. Please try again.")
        }
    }

    // MARK: - Unified login (Android handleUnifiedLogin jaisa)
    //
    // Pehle naam bhara hone par seedha signUp chalta tha: admin ID +
    // naam bharne par admin check bypass ho jata tha (admin panel
    // khulta hi nahi tha) aur existing user ko fake uid wala session
    // mil jata tha. Ab pehle login try hota hai (admin check samet);
    // account na mile aur naam bhara ho tabhi naya account banta hai.
    @discardableResult
    func signInOrSignUp(name: String, email: String,
                        password: String) async throws -> AppUser {
        let cleanName = name.trimmingCharacters(in: .whitespaces)
        if cleanName.isEmpty {
            return try await signIn(email: email, password: password)
        }
        do {
            return try await signIn(email: email, password: password)
        } catch {
            // Sirf "account nahi mila / galat password" par signup try
            // karo; network waghera error par wahi error dikhao.
            let msg = (error as NSError).localizedDescription
            guard msg.contains("Incorrect password or account not found")
                    || msg.contains("Account not found") else {
                throw error
            }
            return try await signUp(name: cleanName, email: email,
                                    password: password)
        }
    }

    private func networkMessage(_ error: URLError) -> String {
        switch error.code {
        case .notConnectedToInternet, .networkConnectionLost,
             .cannotConnectToHost, .cannotFindHost, .dnsLookupFailed:
            return "Please connect to internet"
        case .timedOut:
            return "Connection timed out. Please try again."
        default:
            return "Login failed. Please check your internet and try again."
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

        // Admin credentials naam ke saath bhi admin panel hi kholein
        if isAuthorizedAdminCredentials(email: cleanEmail, password: cleanPass) {
            let admin = makeAdminUser(email: cleanEmail)
            saveSession(user: admin, role: .admin, token: "admin_supabase_token")
            return admin
        }

        client.accessToken = nil
        isLoading = true
        defer { isLoading = false }

        var uid = ""
        var accessToken = ""
        var refreshToken: String?
        do {
            let payload = SignUpPayload(email: cleanEmail, password: cleanPass,
                                        data: .init(name: cleanName))
            let data = try await client.post("/auth/v1/signup",
                                             jsonBody: JSONEncoder().encode(payload))
            if let response = try? JSONDecoder().decode(AuthResponse.self, from: data) {
                accessToken = response.accessToken ?? ""
                refreshToken = response.refreshToken
                uid = response.user?.id ?? response.id ?? ""
            }
        } catch let error as SupabaseError {
            if error.bodyContains("already registered")
                || error.bodyContains("User already exists") {
                // Account pehle se hai: bina password verify kiye session
                // mat do (pehle fake uid wala session ban jata tha, isse
                // buy kiye course bhi nahi dikhte the). Asli login try
                // karo — password sahi ho to asli uid ke saath login,
                // galat ho to saaf error.
                do {
                    return try await signIn(email: cleanEmail,
                                            password: cleanPass)
                } catch {
                    throw fail("Incorrect password or account not found. Please verify or Sign Up.")
                }
            }
            if error.bodyContains("Password should be at least") {
                throw fail("Password must be at least 6 characters.")
            }
            throw fail("Invalid email address")
        } catch let error as URLError {
            throw fail(networkMessage(error))
        }

        if uid.isEmpty {
            uid = "sb_usr_" + String(sha256Hex(cleanEmail).prefix(12))
        }
        let user = AppUser(uid: uid, email: cleanEmail, name: cleanName, role: "student")
        await saveUserToSupabase(user)
        saveDeviceSession(user: user)
        saveSession(user: user, role: .student,
                    token: accessToken.isEmpty ? "sb_student_session" : accessToken,
                    refreshToken: refreshToken)
        return user
    }

    // MARK: - Google (Android loginWithGoogle parity; UI email/name dega)

    @discardableResult
    func signInWithGoogle(email: String, name: String = "",
                          supabaseUserId: String = "",
                          accessToken: String = "",
                          refreshToken: String? = nil) async throws -> AppUser {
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
                    token: accessToken.isEmpty ? "google_session_\(user.uid)" : accessToken,
                    refreshToken: refreshToken)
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
            // Har baar account chooser dikhe, auto-select na ho.
            // NOTE: prompt seedha query item hai — pehle
            // query_params=prompt=select_account bheja ja raha tha jo
            // Google tak as-is pahunchta tha aur chooser force nahi
            // hota tha (live redirect se verify kiya).
            URLQueryItem(name: "prompt", value: "select_account")
        ]
        guard let authURL = components?.url else {
            throw fail("Google login start nahi ho paya")
        }

        isLoading = true
        defer { isLoading = false }

        // In-app sheet hi khulegi, external Safari kabhi nahi:
        // ASWebAuthenticationSession app ke andar system sheet hai.
        // Keyboard band karke thoda ruk kar start karo, warna sheet
        // presentation fail ho sakti hai (login atka hua lagta tha).
        UIApplication.shared.sendAction(
            #selector(UIResponder.resignFirstResponder),
            to: nil, from: nil, for: nil)
        try? await Task.sleep(nanoseconds: 350_000_000)

        let callbackURL: URL = try await withCheckedThrowingContinuation { continuation in
            googleContinuation = continuation
            let session = ASWebAuthenticationSession(
                url: authURL, callbackURLScheme: "mraarifstore"
            ) { [weak self] url, error in
                guard let self else { return }
                self.webAuthSession = nil
                if let url {
                    self.resumeGoogleLogin(.success(url))
                } else if let error = error as? ASWebAuthenticationSessionError,
                          error.code == .canceledLogin {
                    self.resumeGoogleLogin(.failure(NSError(
                        domain: "AuthManager", code: 2,
                        userInfo: [NSLocalizedDescriptionKey: "Google login cancel ho gaya"])))
                } else {
                    self.resumeGoogleLogin(.failure(error ?? NSError(
                        domain: "AuthManager", code: 3,
                        userInfo: [NSLocalizedDescriptionKey: "Google login fail ho gaya. Dobara try karo."])))
                }
            }
            // false = Safari ke login Gmail accounts chooser me dikhenge
            session.prefersEphemeralWebBrowserSession = false
            session.presentationContextProvider = GoogleAuthPresentationAnchor.shared
            webAuthSession = session
            if !session.start() {
                // Fallback bhi in-app hi: SFSafariViewController app
                // ke andar khulta hai, external browser nahi. Callback
                // mraarifstore:// par onOpenURL se yahi continuation
                // resume hoga (handleGoogleCallback).
                webAuthSession = nil
                let safari = SFSafariViewController(url: authURL)
                safari.modalPresentationStyle = .pageSheet
                googleSafariVC = safari
                if let top = Self.topViewController() {
                    top.present(safari, animated: true)
                } else {
                    googleSafariVC = nil
                    resumeGoogleLogin(.failure(NSError(
                        domain: "AuthManager", code: 4,
                        userInfo: [NSLocalizedDescriptionKey: "Google login sheet khul nahi payi. Dobara try karo."])))
                }
            }
        }

        return try await completeGoogleLogin(callbackURL: callbackURL)
    }

    private func resumeGoogleLogin(_ result: Result<URL, Error>) {
        guard let continuation = googleContinuation else { return }
        googleContinuation = nil
        continuation.resume(with: result)
    }

    /// App entry onOpenURL se: SFSafari fallback ka callback yahan
    /// aata hai. Pending picker ho to use resume karo, warna (cold
    /// start) seedha login complete karo.
    func handleGoogleCallback(_ url: URL) {
        guard url.scheme == "mraarifstore" else { return }
        googleSafariVC?.dismiss(animated: true)
        googleSafariVC = nil
        if googleContinuation != nil {
            resumeGoogleLogin(.success(url))
        } else {
            Task {
                do { _ = try await completeGoogleLogin(callbackURL: url) }
                catch { errorMessage = error.localizedDescription }
            }
        }
    }

    static func topViewController() -> UIViewController? {
        let scenes = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
        let scene = scenes.first { $0.activationState == .foregroundActive }
            ?? scenes.first
        var top = scene?.windows.first { $0.isKeyWindow }?.rootViewController
            ?? scene?.windows.first?.rootViewController
        while let presented = top?.presentedViewController {
            top = presented
        }
        return top
    }

    private func completeGoogleLogin(callbackURL: URL) async throws -> AppUser {
        // Callback fragment me access_token aata hai (implicit flow);
        // error kabhi query me bhi aata hai, dono parse karo.
        var params: [String: String] = [:]
        if let queryItems = URLComponents(url: callbackURL,
                                          resolvingAgainstBaseURL: false)?.queryItems {
            for item in queryItems {
                params[item.name] = item.value ?? ""
            }
        }
        let fragment = callbackURL.fragment ?? ""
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
            supabaseUserId: profile.id, accessToken: accessToken,
            refreshToken: params["refresh_token"])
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
        for key in ["user_uid", "user_email", "user_name", "user_role", "access_token", "refresh_token"] {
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
        // Access token ~1 ghante me expire ho jata hai; refresh token
        // se naya le lo, warna login dikhta rehta tha par saari data
        // requests 401 dene lagti thin.
        Task { await refreshSessionIfNeeded() }
    }

    /// JWT ka exp claim padho (base64url payload).
    private func tokenExpiry(_ token: String?) -> Date? {
        guard let token else { return nil }
        let parts = token.split(separator: ".")
        guard parts.count == 3 else { return nil }
        var base64 = String(parts[1])
            .replacingOccurrences(of: "-", with: "+")
            .replacingOccurrences(of: "_", with: "/")
        while base64.count % 4 != 0 { base64 += "=" }
        guard let data = Data(base64Encoded: base64),
              let json = try? JSONSerialization.jsonObject(with: data)
                as? [String: Any],
              let exp = json["exp"] as? TimeInterval else { return nil }
        return Date(timeIntervalSince1970: exp)
    }

    func refreshSessionIfNeeded() async {
        guard currentUser != nil, role != .admin else { return }
        let savedToken = defaults.string(forKey: "access_token")
        if let expiry = tokenExpiry(savedToken),
           expiry.timeIntervalSinceNow > 300 {
            return // token abhi valid hai
        }
        guard let refreshToken = defaults.string(forKey: "refresh_token"),
              !refreshToken.isEmpty else {
            // Refresh token hi nahi (purana session): expired JWT
            // header me mat bhejo, anon key se data chalega aur
            // local login bana rahega (Android parity).
            if tokenExpiry(savedToken) != nil {
                client.accessToken = nil
            }
            return
        }
        do {
            let payload = RefreshPayload(refreshToken: refreshToken)
            // Auth endpoint par purana expired token mat bhejo
            client.accessToken = nil
            let data = try await client.post(
                "/auth/v1/token?grant_type=refresh_token",
                jsonBody: JSONEncoder().encode(payload))
            let response = try JSONDecoder().decode(AuthResponse.self, from: data)
            if let newToken = response.accessToken, !newToken.isEmpty {
                defaults.set(newToken, forKey: "access_token")
                if let newRefresh = response.refreshToken, !newRefresh.isEmpty {
                    defaults.set(newRefresh, forKey: "refresh_token")
                }
                applyAccessToken(newToken)
            }
        } catch {
            // Refresh fail: anon fallback, local session rehne do
            client.accessToken = nil
        }
    }

    private func saveSession(user: AppUser, role: UserRole, token: String,
                             refreshToken: String? = nil) {
        defaults.set(user.uid, forKey: "user_uid")
        defaults.set(user.email, forKey: "user_email")
        defaults.set(user.name, forKey: "user_name")
        defaults.set(role.rawValue, forKey: "user_role")
        defaults.set(token, forKey: "access_token")
        if let refreshToken, !refreshToken.isEmpty {
            defaults.set(refreshToken, forKey: "refresh_token")
        } else {
            defaults.removeObject(forKey: "refresh_token")
        }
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

private struct RefreshPayload: Encodable {
    var refreshToken: String
    enum CodingKeys: String, CodingKey {
        case refreshToken = "refresh_token"
    }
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
    var refreshToken: String?
    var user: AuthUser?
    /// Signup response kabhi seedha user object hota hai (Android bhi aise padhta hai)
    var id: String?
    enum CodingKeys: String, CodingKey {
        case user, id
        case accessToken = "access_token"
        case refreshToken = "refresh_token"
    }
}

// ASWebAuthenticationSession ke liye presentation anchor (key window).
final class GoogleAuthPresentationAnchor: NSObject,
    ASWebAuthenticationPresentationContextProviding {
    static let shared = GoogleAuthPresentationAnchor()
    func presentationAnchor(for session: ASWebAuthenticationSession)
        -> ASPresentationAnchor {
        let scenes = UIApplication.shared.connectedScenes
            .compactMap { $0 as? UIWindowScene }
        let scene = scenes.first { $0.activationState == .foregroundActive }
            ?? scenes.first
        return scene?.windows.first { $0.isKeyWindow }
            ?? scene?.windows.first
            ?? ASPresentationAnchor()
    }
}
