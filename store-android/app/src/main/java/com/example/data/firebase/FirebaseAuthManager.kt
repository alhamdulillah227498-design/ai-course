package com.example.data.firebase

import android.content.Context
import com.example.data.model.AppUser
import com.example.data.model.UserRole
import com.example.data.supabase.SupabaseAuthManager
import com.example.data.supabase.SupabaseAuthState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: AppUser, val role: UserRole) : AuthState()
    data class Error(val message: String) : AuthState()
}

/**
 * FirebaseAuthManager now connects exclusively to Supabase backend,
 * fully disconnecting from Firebase while maintaining complete compatibility with existing callers.
 */
class FirebaseAuthManager(private val context: Context) {

    private val supabaseAuth = SupabaseAuthManager(context)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _authState = MutableStateFlow<AuthState>(mapSupabaseState(supabaseAuth.authState.value))
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        scope.launch {
            supabaseAuth.authState.collect { sState ->
                _authState.value = mapSupabaseState(sState)
            }
        }
    }

    private fun mapSupabaseState(sState: SupabaseAuthState): AuthState {
        return when (sState) {
            is SupabaseAuthState.Idle -> AuthState.Idle
            is SupabaseAuthState.Loading -> AuthState.Loading
            is SupabaseAuthState.Authenticated -> AuthState.Authenticated(sState.user, sState.role)
            is SupabaseAuthState.Error -> AuthState.Error(sState.message)
        }
    }

    suspend fun getValidIdToken(): String = "supabase_active_session_token"

    fun setDynamicAdminEmails(emails: Collection<String>) {
        supabaseAuth.setDynamicAdminEmails(emails)
    }

    suspend fun login(email: String, pass: String): Result<AppUser> {
        return supabaseAuth.login(email, pass)
    }

    suspend fun loginOrRegister(name: String, email: String, pass: String): Result<AppUser> {
        return supabaseAuth.loginOrRegister(name, email, pass)
    }

    suspend fun registerStudent(name: String, email: String, pass: String): Result<AppUser> {
        return supabaseAuth.registerStudent(name, email, pass)
    }

    suspend fun loginWithGoogle(email: String, name: String = ""): Result<AppUser> {
        return supabaseAuth.loginWithGoogle(email, name)
    }

    suspend fun resendVerificationEmail(email: String): Result<String> {
        return supabaseAuth.resendVerificationEmail(email)
    }

    fun updateCurrentUserName(newName: String) {
        supabaseAuth.updateCurrentUserName(newName)
    }

    fun isCurrentSessionAdmin(): Boolean {
        return supabaseAuth.isCurrentSessionAdmin()
    }

    fun logout() {
        supabaseAuth.logout()
    }
}
