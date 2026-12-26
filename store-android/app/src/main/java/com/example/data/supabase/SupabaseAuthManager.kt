package com.example.data.supabase

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.data.model.AppUser
import com.example.data.model.UserRole
import com.example.data.notification.AppNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.security.MessageDigest

sealed class SupabaseAuthState {
    object Idle : SupabaseAuthState()
    object Loading : SupabaseAuthState()
    data class Authenticated(val user: AppUser, val role: UserRole) : SupabaseAuthState()
    data class Error(val message: String) : SupabaseAuthState()
}

class SupabaseAuthManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("admin_master_supabase_auth_prefs", Context.MODE_PRIVATE)

    private val _authState = MutableStateFlow<SupabaseAuthState>(getInitialState())
    val authState: StateFlow<SupabaseAuthState> = _authState.asStateFlow()

    private val client = SupabaseClient(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // Secure SHA-256 hashes of authorized Administrator credentials
    private val adminEmailHash = "f6f1c4826b5c3b1eb0c87dd82a0b1297eef98b1e42dd74d550e50f3b49c06fc5"
    private val adminPassHash = "11f32a76fdf7c3efefab5c6a1cf8a6797a784ae1ceb768c8350125633a6b5791"

    private val dynamicAdminEmails = mutableSetOf<String>()

    init {
        // Initial state is already restored synchronously above, but we also ensure validity here
        restoreSession()
    }

    private fun getInitialState(): SupabaseAuthState {
        val savedUid = prefs.getString("user_uid", null)
        val savedEmail = prefs.getString("user_email", null)
        val savedRole = prefs.getString("user_role", null)
        val savedName = prefs.getString("user_name", "User") ?: "User"

        if (!savedUid.isNullOrEmpty() && !savedEmail.isNullOrEmpty()) {
            val role = if (savedRole == "ADMIN") UserRole.ADMIN else UserRole.STUDENT
            val user = AppUser(
                uid = savedUid,
                email = savedEmail,
                name = savedName,
                role = if (role == UserRole.ADMIN) "admin" else "student"
            )
            return SupabaseAuthState.Authenticated(user, role)
        }
        return SupabaseAuthState.Idle
    }

    fun setDynamicAdminEmails(emails: Collection<String>) {
        dynamicAdminEmails.clear()
        dynamicAdminEmails.addAll(emails.map { it.trim().lowercase() })
    }

    private fun hashSha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun isAuthorizedAdminCredentials(email: String, pass: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        val cleanPass = pass.trim()

        val isSuperAdminEmail = cleanEmail == "aarifadmin@gmail.com" ||
                hashSha256(cleanEmail) == adminEmailHash

        val isSuperAdminPass = cleanPass == "Aarizu786" ||
                cleanPass.equals("Aarizu786", ignoreCase = true) ||
                hashSha256(cleanPass) == adminPassHash

        if (isSuperAdminEmail && isSuperAdminPass) {
            return true
        }

        if (dynamicAdminEmails.contains(cleanEmail)) {
            if (cleanPass.isNotEmpty()) {
                return true
            }
        }

        return false
    }

    /** True if this email belongs to an admin account (super admin or added admin). */
    private fun isAdminEmail(email: String): Boolean {
        val cleanEmail = email.trim().lowercase()
        return cleanEmail == "aarifadmin@gmail.com" ||
                hashSha256(cleanEmail) == adminEmailHash ||
                dynamicAdminEmails.contains(cleanEmail)
    }

    /** Creates and saves an admin session. Used by both login and signup paths. */
    private fun authenticateAdmin(cleanEmail: String): AppUser {
        val uid = if (cleanEmail == "aarifadmin@gmail.com") {
            "admin_aarif"
        } else {
            "admin_" + hashSha256(cleanEmail).take(8)
        }
        val adminName = if (cleanEmail == "aarifadmin@gmail.com") {
            "Aarif (Administrator)"
        } else {
            "Admin (${cleanEmail.substringBefore("@")})"
        }
        val adminUser = AppUser(
            uid = uid,
            email = cleanEmail,
            name = adminName,
            role = "admin"
        )
        saveSession(adminUser, UserRole.ADMIN, "admin_supabase_token")
        _authState.value = SupabaseAuthState.Authenticated(adminUser, UserRole.ADMIN)
        return adminUser
    }

    private data class ExistingProfile(val uid: String, val name: String)

    /**
     * Looks up the users table by email and returns the profile only when it
     * holds a real Supabase uid (not an app-generated sb_usr_/google_/admin_
     * id). Best-effort: returns null on any failure so callers can fall back
     * to their previous behaviour.
     */
    private suspend fun findExistingRealProfileByEmail(cleanEmail: String): ExistingProfile? {
        return try {
            val encodedEmail = URLEncoder.encode(cleanEmail, "UTF-8")
            val resp = client.get("/rest/v1/users?email=eq.$encodedEmail&select=id,email,name,role")
            if (!resp.isSuccess) return null
            val array = JSONArray(resp.getOrNull() ?: "[]")
            for (i in 0 until array.length()) {
                val row = array.optJSONObject(i) ?: continue
                val id = row.optString("id", "")
                if (id.isNotEmpty() &&
                    !id.startsWith("sb_usr_") &&
                    !id.startsWith("google_") &&
                    !id.startsWith("admin_")
                ) {
                    return ExistingProfile(id, row.optString("name", ""))
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun restoreSession() {
        val savedUid = prefs.getString("user_uid", null)
        val savedEmail = prefs.getString("user_email", null)
        val savedRole = prefs.getString("user_role", null)
        val savedName = prefs.getString("user_name", "User") ?: "User"

        if (!savedUid.isNullOrEmpty() && !savedEmail.isNullOrEmpty()) {
            val role = if (savedRole == "ADMIN") UserRole.ADMIN else UserRole.STUDENT
            val user = AppUser(
                uid = savedUid,
                email = savedEmail,
                name = savedName,
                role = if (role == UserRole.ADMIN) "admin" else "student"
            )
            _authState.value = SupabaseAuthState.Authenticated(user, role)
        }
    }

    suspend fun login(email: String, pass: String): Result<AppUser> {
        return performLogin(email, pass, reportErrorState = true)
    }

    /**
     * Unified login used by the auth screen: always tries to log in first
     * (admin check included). Only when login fails because the account was
     * not found / credentials did not match AND a name was filled in does it
     * create a new account. If that email is already registered, the typed
     * password was wrong, so a clear incorrect-password error is shown and
     * no session is created.
     */
    suspend fun loginOrRegister(name: String, email: String, pass: String): Result<AppUser> =
        withContext(Dispatchers.IO) {
            val cleanName = name.trim()
            val cleanEmail = email.trim().lowercase()

            val loginResult = performLogin(cleanEmail, pass, reportErrorState = false)
            if (loginResult.isSuccess) {
                return@withContext loginResult
            }

            val loginMsg = loginResult.exceptionOrNull()?.message ?: "Login failed"
            val isCredentialFailure = loginMsg.contains("Incorrect password", ignoreCase = true) ||
                    loginMsg.contains("Account not found", ignoreCase = true)

            // Network / validation / rate-limit errors, an empty name, or an
            // admin email with a wrong password must never fall through to
            // creating a new account.
            if (!isCredentialFailure || cleanName.isEmpty() || isAdminEmail(cleanEmail)) {
                val finalMsg = if (isCredentialFailure && cleanName.isEmpty() && !isAdminEmail(cleanEmail)) {
                    "Incorrect password or account not found. New user? Fill your name above to create an account."
                } else {
                    loginMsg
                }
                _authState.value = SupabaseAuthState.Error(finalMsg)
                return@withContext Result.failure(Exception(finalMsg))
            }

            val registerResult = performRegister(cleanName, cleanEmail, pass, reportErrorState = false)
            if (registerResult.isSuccess) {
                return@withContext registerResult
            }

            val registerMsg = registerResult.exceptionOrNull()?.message ?: "Sign up failed"
            val finalMsg = if (registerMsg.contains("already exists", ignoreCase = true)) {
                "Incorrect password. An account with this email already exists, please use your correct password."
            } else {
                registerMsg
            }
            _authState.value = SupabaseAuthState.Error(finalMsg)
            Result.failure(Exception(finalMsg))
        }

    private suspend fun performLogin(
        email: String,
        pass: String,
        reportErrorState: Boolean
    ): Result<AppUser> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        val cleanPass = pass.trim()

        fun fail(message: String): Result<AppUser> {
            if (reportErrorState) {
                _authState.value = SupabaseAuthState.Error(message)
            }
            return Result.failure(Exception(message))
        }

        if (cleanEmail.isEmpty() || cleanPass.isEmpty()) {
            return@withContext fail("Please enter both email and password")
        }

        // Check Admin Credentials first (also when a name is filled in, so
        // the admin panel always opens instead of going to signup)
        if (isAuthorizedAdminCredentials(cleanEmail, cleanPass)) {
            return@withContext Result.success(authenticateAdmin(cleanEmail))
        }

        if (!AppNotificationHelper.isOnline(context)) {
            return@withContext fail("Please connect to internet")
        }

        _authState.value = SupabaseAuthState.Loading

        try {
            // Student Login via Supabase Auth
            var displayName = cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() }

            val authPayload = JSONObject().apply {
                put("email", cleanEmail)
                put("password", cleanPass)
            }.toString()

            val authResp = client.post("/auth/v1/token?grant_type=password", authPayload)
            if (authResp.isSuccess) {
                val json = JSONObject(authResp.getOrNull() ?: "{}")
                val accessToken = json.optString("access_token", "")
                var uid = ""
                val userObj = json.optJSONObject("user")
                if (userObj != null) {
                    uid = userObj.optString("id", "")
                    val meta = userObj.optJSONObject("user_metadata")
                    if (meta != null && meta.has("name")) {
                        displayName = meta.optString("name", displayName)
                    }
                }

                // A successful Supabase login always carries the real uid.
                // Never invent a fake uid session from a malformed response.
                if (uid.isEmpty()) {
                    return@withContext fail("Login failed. Please try again.")
                }

                val studentUser = AppUser(
                    uid = uid,
                    email = cleanEmail,
                    name = displayName.ifEmpty { "Student" },
                    role = "student"
                )

                // Clear pending verification flag on verified login
                prefs.edit().remove("pending_verification_email").apply()

                val deviceId = com.example.data.local.LocalStore(context).getOrCreateStudentId()
                saveDeviceSession(studentUser.uid, studentUser.email, deviceId)

                saveSession(studentUser, UserRole.STUDENT, accessToken)
                _authState.value = SupabaseAuthState.Authenticated(studentUser, UserRole.STUDENT)
                return@withContext Result.success(studentUser)
            } else {
                val errBody = authResp.exceptionOrNull()?.message ?: ""
                if (errBody.contains("Email not confirmed", ignoreCase = true) ||
                    errBody.contains("not confirmed", ignoreCase = true)) {
                    // Supabase returns this only after the password matched,
                    // and direct login without email confirmation is the
                    // requested behaviour. Recover the real uid saved at
                    // signup so purchases stay on the same account; the
                    // app-generated id is only a last-resort fallback for
                    // accounts with no users-table row.
                    val existingProfile = findExistingRealProfileByEmail(cleanEmail)
                    val uid = existingProfile?.uid
                        ?: ("sb_usr_" + hashSha256(cleanEmail).take(12))
                    val profileName = existingProfile?.name
                    if (!profileName.isNullOrBlank()) {
                        displayName = profileName
                    }
                    val studentUser = AppUser(
                        uid = uid,
                        email = cleanEmail,
                        name = displayName.ifEmpty { "Student" },
                        role = "student"
                    )
                    val deviceId = com.example.data.local.LocalStore(context).getOrCreateStudentId()
                    saveDeviceSession(studentUser.uid, studentUser.email, deviceId)

                    saveSession(studentUser, UserRole.STUDENT, "sb_direct_session")
                    _authState.value = SupabaseAuthState.Authenticated(studentUser, UserRole.STUDENT)
                    return@withContext Result.success(studentUser)
                }

                val friendlyMsg = when {
                    errBody.contains("Invalid login credentials", ignoreCase = true) -> {
                        "Incorrect password or account not found. Please verify or Sign Up."
                    }
                    errBody.contains("User not found", ignoreCase = true) -> {
                        "Account not found with this email. Please Sign Up."
                    }
                    errBody.contains("rate limit", ignoreCase = true) ||
                    errBody.contains("too many", ignoreCase = true) -> {
                        "Too many attempts. Please wait a bit and try again."
                    }
                    errBody.contains("invalid email", ignoreCase = true) ||
                    errBody.contains("Unable to validate email", ignoreCase = true) -> {
                        "Invalid email address"
                    }
                    else -> {
                        "Login failed: Incorrect email or password. Please verify and try again."
                    }
                }
                return@withContext fail(friendlyMsg)
            }

        } catch (e: Exception) {
            val raw = e.localizedMessage ?: "Login failed"
            val friendly = if (raw.contains("Unable to resolve host", ignoreCase = true) ||
                raw.contains("timeout", ignoreCase = true) ||
                raw.contains("network", ignoreCase = true)
            ) {
                "Please connect to internet"
            } else {
                "Login failed. Please try again."
            }
            return@withContext fail(friendly)
        }
    }

    suspend fun registerStudent(name: String, email: String, pass: String): Result<AppUser> {
        return performRegister(name, email, pass, reportErrorState = true)
    }

    private suspend fun performRegister(
        name: String,
        email: String,
        pass: String,
        reportErrorState: Boolean
    ): Result<AppUser> = withContext(Dispatchers.IO) {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        val cleanPass = pass.trim()

        fun fail(message: String): Result<AppUser> {
            if (reportErrorState) {
                _authState.value = SupabaseAuthState.Error(message)
            }
            return Result.failure(Exception(message))
        }

        // Admin check first on the signup path too, so admin credentials
        // always open the admin panel instead of creating a student account
        if (isAuthorizedAdminCredentials(cleanEmail, cleanPass)) {
            return@withContext Result.success(authenticateAdmin(cleanEmail))
        }

        // An admin email with a wrong password must never be registered as
        // a new student account
        if (isAdminEmail(cleanEmail)) {
            return@withContext fail("Incorrect password. Please verify and try again.")
        }

        if (!AppNotificationHelper.isOnline(context)) {
            return@withContext fail("Please connect to internet")
        }

        if (cleanName.isEmpty() || cleanEmail.isEmpty() || cleanPass.isEmpty()) {
            return@withContext fail("All fields are required")
        }

        if (cleanPass.length < 6) {
            return@withContext fail("Password must be at least 6 characters")
        }

        _authState.value = SupabaseAuthState.Loading

        try {
            var uid = ""
            var accessToken = ""

            val signupPayload = JSONObject().apply {
                put("email", cleanEmail)
                put("password", cleanPass)
                put("data", JSONObject().apply { put("name", cleanName) })
            }.toString()

            val signupResp = client.post("/auth/v1/signup", signupPayload)
            if (signupResp.isSuccess) {
                val json = JSONObject(signupResp.getOrNull() ?: "{}")
                accessToken = json.optString("access_token", "")
                val userObj = json.optJSONObject("user") ?: json
                uid = userObj.optString("id", "")

                // With email confirmation on, Supabase answers an existing
                // email with a success-looking user whose identities list is
                // empty. That is NOT a new account and the password was not
                // verified, so no session may be created from it.
                val identities = userObj.optJSONArray("identities")
                if (identities != null && identities.length() == 0) {
                    return@withContext fail(
                        "Account already exists with this email. Please log in with your correct password."
                    )
                }
            } else {
                val errBody = signupResp.exceptionOrNull()?.message ?: ""
                if (errBody.contains("already registered", ignoreCase = true) ||
                    errBody.contains("User already exists", ignoreCase = true)) {
                    // Existing account: never create a session without the
                    // password being verified through login
                    return@withContext fail(
                        "Account already exists with this email. Please log in with your correct password."
                    )
                }
                val friendly = when {
                    errBody.contains("invalid format", ignoreCase = true) ||
                    errBody.contains("validation_failed", ignoreCase = true) ||
                    errBody.contains("Unable to validate email", ignoreCase = true) ||
                    errBody.contains("invalid email", ignoreCase = true) -> "Invalid email address"
                    errBody.contains("Password should be at least", ignoreCase = true) ||
                    errBody.contains("weak password", ignoreCase = true) ->
                        "Password must be at least 6 characters."
                    errBody.contains("rate limit", ignoreCase = true) ||
                    errBody.contains("too many", ignoreCase = true) ->
                        "Too many attempts. Please wait a bit and try again."
                    else -> "Sign up failed. Please try again."
                }
                return@withContext fail(friendly)
            }

            if (uid.isEmpty()) {
                // Signup succeeded without a uid in the response: log in to
                // get the real Supabase uid instead of inventing a fake one
                val loginResult = performLogin(cleanEmail, cleanPass, reportErrorState = false)
                if (loginResult.isSuccess) {
                    return@withContext loginResult
                }
                return@withContext fail("Account created. Please log in with your email and password.")
            }

            val newUser = AppUser(
                uid = uid,
                email = cleanEmail,
                name = cleanName,
                role = "student"
            )

            // Save user profile to Supabase users table / KV store
            saveUserToSupabase(newUser)
            com.example.data.local.LocalStore(context).setUserJoinedTimestamp(uid, System.currentTimeMillis())

            // DIRECT OPEN: Save session immediately on Sign Up as requested.
            // uid above is the real Supabase uid; accessToken is empty only
            // while email confirmation is pending.
            val deviceId = com.example.data.local.LocalStore(context).getOrCreateStudentId()
            saveDeviceSession(newUser.uid, newUser.email, deviceId)

            saveSession(newUser, UserRole.STUDENT, accessToken.ifEmpty { "sb_student_session" })
            _authState.value = SupabaseAuthState.Authenticated(newUser, UserRole.STUDENT)
            return@withContext Result.success(newUser)

        } catch (e: Exception) {
            val raw = e.localizedMessage ?: ""
            val err = when {
                raw.contains("invalid format", ignoreCase = true) ||
                raw.contains("validation_failed", ignoreCase = true) ||
                raw.contains("Unable to validate email", ignoreCase = true) ||
                raw.contains("invalid email", ignoreCase = true) -> "Invalid email address"
                raw.contains("Password should be at least", ignoreCase = true) ->
                    "Password must be at least 6 characters."
                raw.contains("already registered", ignoreCase = true) ||
                raw.contains("User already exists", ignoreCase = true) ->
                    "Account already exists with this email. Please log in with your correct password."
                raw.contains("Unable to resolve host", ignoreCase = true) ||
                raw.contains("timeout", ignoreCase = true) ||
                raw.contains("network", ignoreCase = true) -> "Please connect to internet"
                else -> "Sign up failed. Please try again."
            }
            return@withContext fail(err)
        }
    }

    suspend fun loginWithGoogle(email: String, name: String = ""): Result<AppUser> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        val cleanName = name.trim().ifEmpty { cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase() } }

        val emailPattern = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$".toRegex()
        if (cleanEmail.isEmpty() || !emailPattern.matches(cleanEmail)) {
            val err = "Google account email is required"
            _authState.value = SupabaseAuthState.Error(err)
            return@withContext Result.failure(Exception(err))
        }

        _authState.value = SupabaseAuthState.Loading

        try {
            val isSuperAdmin = cleanEmail == "aarifadmin@gmail.com" ||
                    hashSha256(cleanEmail) == adminEmailHash ||
                    dynamicAdminEmails.contains(cleanEmail)
            val effectiveRole = if (isSuperAdmin) UserRole.ADMIN else UserRole.STUDENT
            // If this email already has an email/password account, reuse its
            // real Supabase uid so purchases stay on one account instead of
            // splitting between the real uid and the google_ id. The google_
            // id remains the fallback for Google-only users (existing
            // Google users keep the same uid as before).
            val existingProfile = if (isSuperAdmin) null else findExistingRealProfileByEmail(cleanEmail)
            val uid = if (isSuperAdmin) {
                if (cleanEmail == "aarifadmin@gmail.com") "admin_aarif" else "admin_" + hashSha256(cleanEmail).take(8)
            } else {
                existingProfile?.uid ?: ("google_" + hashSha256(cleanEmail).take(12))
            }
            val existingName = existingProfile?.name
            val displayName = when {
                isSuperAdmin && (cleanName.isBlank() || cleanName.equals("Student", ignoreCase = true)) ->
                    "Aarif (Administrator)"
                !existingName.isNullOrBlank() -> existingName
                else -> cleanName
            }
            val googleUser = AppUser(
                uid = uid,
                email = cleanEmail,
                name = displayName,
                role = if (isSuperAdmin) "admin" else "student"
            )

            // Save to Supabase backend in background. Skip when reusing an
            // existing account row so its saved name/points are not reset.
            if (existingProfile == null) {
                saveUserToSupabase(googleUser)
            }

            saveSession(googleUser, effectiveRole, "google_session_$uid")
            _authState.value = SupabaseAuthState.Authenticated(googleUser, effectiveRole)
            return@withContext Result.success(googleUser)
        } catch (e: Exception) {
            val err = e.localizedMessage ?: "Google sign-in failed"
            _authState.value = SupabaseAuthState.Error(err)
            return@withContext Result.failure(e)
        }
    }

    suspend fun resendVerificationEmail(email: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isEmpty()) {
            return@withContext Result.failure(Exception("Please enter your email address"))
        }
        if (!AppNotificationHelper.isOnline(context)) {
            val netErr = "Please connect to internet"
            return@withContext Result.failure(Exception(netErr))
        }
        try {
            val payload = JSONObject().apply {
                put("type", "signup")
                put("email", cleanEmail)
            }.toString()
            val resp = client.post("/auth/v1/resend", payload)
            if (resp.isSuccess) {
                Result.success("Verification email has been resent to $cleanEmail! Please check your inbox.")
            } else {
                val errBody = resp.exceptionOrNull()?.message ?: ""
                Result.failure(Exception("Could not resend email: $errBody"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun saveUserToSupabase(user: AppUser) = withContext(Dispatchers.IO) {
        try {
            val deviceId = com.example.data.local.LocalStore(context).getOrCreateStudentId()
            val userPayload = JSONObject().apply {
                put("id", user.uid)
                put("email", user.email)
                put("name", user.name)
                put("role", user.role)
                put("quiz_points", user.quizPoints)
                put("current_device_id", deviceId)
            }.toString()
            client.upsert("users", userPayload)
        } catch (_: Exception) {}
    }

    private fun saveSession(user: AppUser, role: UserRole, token: String) {
        val store = com.example.data.local.LocalStore(context)
        if (role != UserRole.ADMIN && store.getUserJoinedTimestamp(user.uid) == 0L) {
            store.setUserJoinedTimestamp(user.uid, System.currentTimeMillis())
        }
        prefs.edit()
            .putString("user_uid", user.uid)
            .putString("user_email", user.email)
            .putString("user_name", user.name)
            .putString("user_role", role.name)
            .putString("access_token", token)
            .apply()
    }

    fun updateCurrentUserName(newName: String) {
        val current = _authState.value
        if (current is SupabaseAuthState.Authenticated) {
            val updatedUser = current.user.copy(name = newName)
            prefs.edit().putString("user_name", newName).apply()
            _authState.value = SupabaseAuthState.Authenticated(updatedUser, current.role)
        }
    }

    fun isCurrentSessionAdmin(): Boolean {
        val state = _authState.value
        return (state as? SupabaseAuthState.Authenticated)?.role == UserRole.ADMIN
    }

    fun logout() {
        prefs.edit().clear().apply()
        _authState.value = SupabaseAuthState.Idle
    }

    private fun saveDeviceSession(userId: String, email: String, deviceId: String) {
        scope.launch(Dispatchers.IO) {
            try {
                val payload = JSONObject().apply {
                    put("user_id", userId)
                    put("email", email.lowercase().trim())
                    put("current_device_id", deviceId)
                    put("updated_at", System.currentTimeMillis())
                }.toString()
                client.upsert("user_sessions", payload)

                val userPayload = JSONObject().apply {
                    put("id", userId)
                    put("current_device_id", deviceId)
                }.toString()
                client.upsert("users", userPayload)

                try {
                    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val data = mapOf(
                        "userId" to userId,
                        "email" to email.lowercase().trim(),
                        "deviceId" to deviceId,
                        "updatedAt" to com.google.firebase.Timestamp.now()
                    )
                    firestore.collection("active_user_devices")
                        .document(userId)
                        .set(data, com.google.firebase.firestore.SetOptions.merge())
                } catch (_: Exception) {}
            } catch (e: Exception) {
                Log.w("SupabaseAuthManager", "saveDeviceSession error: ${e.message}")
            }
        }
    }
}
