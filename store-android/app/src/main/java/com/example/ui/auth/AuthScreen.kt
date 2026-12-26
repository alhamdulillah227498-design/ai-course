package com.example.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import android.accounts.AccountManager
import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.zIndex
import com.example.R
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import com.example.data.util.GoogleAccountHelper
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.firebase.AuthState
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AppColors
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppViewModel

@Composable
fun AuthScreen(
    viewModel: AppViewModel,
    onDismiss: (() -> Unit)? = null
) {
    val authState by viewModel.authState.collectAsState()

    var isSignUp by rememberSaveable { mutableStateOf(false) }
    var nameInput by rememberSaveable { mutableStateOf("") }
    var emailInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    // "Login to Google": device me login Google accounts ka system picker
    var showAccountList by remember { mutableStateOf(false) }
    var googlePickerError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val googleAccountLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val email = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)?.trim().orEmpty()
        if (result.resultCode == Activity.RESULT_OK && email.contains("@")) {
            viewModel.loginWithGoogle(email)
        } else if (result.resultCode == Activity.RESULT_OK) {
            // Picker returned without email: show device account list
            if (GoogleAccountHelper.getDeviceGoogleAccounts(context).isNotEmpty()) showAccountList = true
            else googlePickerError = "Is device me koi Google account login nahi hai. Pehle phone Settings me Google account add karo."
        }
        // RESULT_CANCELED = user ne picker band kiya, koi error nahi
    }
    var dismissedError by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    val isLoading = authState is AuthState.Loading
    val errorMessage = (authState as? AuthState.Error)?.message

    val brandGradient = Brush.linearGradient(
        colors = listOf(BrandPurple, BrandPrimary)
    )

    val isDark = AppColors.isDark
    // Dynamic high-contrast colors for textfields in both dark and light modes
    val authTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = AppColors.textPrimary,
        unfocusedTextColor = AppColors.textPrimary,
        focusedContainerColor = if (isDark) Color(0xFF1E1E34) else Color(0xFFF9FAFB),
        unfocusedContainerColor = if (isDark) Color(0xFF1E1E34) else Color(0xFFF9FAFB),
        focusedBorderColor = BrandPrimary,
        unfocusedBorderColor = if (isDark) Color(0xFF33334D) else Color(0xFFD1D5DB),
        cursorColor = BrandPrimary,
        focusedLabelColor = BrandPrimary,
        unfocusedLabelColor = if (isDark) Color(0xFFA4B0BE) else Color(0xFF4B5563),
        focusedPlaceholderColor = if (isDark) Color(0xFF64748B) else Color(0xFF9CA3AF),
        unfocusedPlaceholderColor = if (isDark) Color(0xFF64748B) else Color(0xFF9CA3AF),
        focusedLeadingIconColor = BrandPrimary,
        unfocusedLeadingIconColor = if (isDark) Color(0xFFA4B0BE) else Color(0xFF6B7280),
        focusedTrailingIconColor = BrandPrimary,
        unfocusedTrailingIconColor = if (isDark) Color(0xFFA4B0BE) else Color(0xFF6B7280)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background)
    ) {
        if (onDismiss != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        focusManager.clearFocus()
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("auth_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AppColors.textPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .then(if (onDismiss == null) Modifier.statusBarsPadding() else Modifier)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Logo
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(brandGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "Logo",
                    tint = Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Prominently display "Login & Continue"
            Text(
                text = "Login to Continue",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = AppColors.textPrimary
            )

            Text(
                text = "Enter your details to log in or create an account",
                fontSize = 14.sp,
                color = AppColors.textSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 22.dp)
            )

            // Main Auth Form Card
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    // Full Name (Optional)
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Full Name (Optional)") },
                        placeholder = { Text("Enter your full name") },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = BrandPrimary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = authTextFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("name_input")
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Email Field
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email Address") },
                        placeholder = { Text("Enter your email") },
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = BrandPrimary)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(12.dp),
                        colors = authTextFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_input")
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Password Field
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Password") },
                        placeholder = { Text("••••••••") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = BrandPrimary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            focusManager.clearFocus()
                            viewModel.handleUnifiedLogin(nameInput, emailInput, passwordInput)
                        }),
                        shape = RoundedCornerShape(12.dp),
                        colors = authTextFieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input")
                    )

                    // Error Message Display
                    val cleanDisplayError = remember(errorMessage) {
                        if (errorMessage == null) null
                        else {
                            val raw = errorMessage
                            when {
                                raw.contains("invalid format", ignoreCase = true) ||
                                raw.contains("validation_failed", ignoreCase = true) ||
                                raw.contains("Unable to validate email", ignoreCase = true) ||
                                raw.contains("invalid email", ignoreCase = true) ||
                                raw.contains("Supabase POST error", ignoreCase = true) -> "Invalid email address"
                                raw.contains("Password should be at least", ignoreCase = true) -> "Password must be at least 6 characters"
                                else -> raw
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = cleanDisplayError != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        if (cleanDisplayError != null) {
                            Text(
                                text = cleanDisplayError,
                                color = AccentCoral,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Primary Submit Button
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.handleUnifiedLogin(nameInput, emailInput, passwordInput)
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BrandPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_auth_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Continue / Login",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // OR Divider
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(if (isDark) Color(0xFF33334D) else Color(0xFFE2E8F0))
                        )
                        Text(
                            text = "OR",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(if (isDark) Color(0xFF33334D) else Color(0xFFE2E8F0))
                        )
                    }

                    // Google Sign In / Sign Up Button
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            focusManager.clearFocus()
                            val intent = GoogleAccountHelper.createChooseAccountIntent()
                            if (intent != null) {
                                try { googleAccountLauncher.launch(intent) }
                                catch (_: Exception) {
                                    if (GoogleAccountHelper.getDeviceGoogleAccounts(context).isNotEmpty()) showAccountList = true
                                    else googlePickerError = "Google account picker khul nahi paya. Phone Settings me Google account check karo."
                                }
                            } else if (GoogleAccountHelper.getDeviceGoogleAccounts(context).isNotEmpty()) {
                                showAccountList = true
                            } else {
                                googlePickerError = "Is device me koi Google account login nahi hai. Pehle phone Settings me Google account add karo."
                            }
                        },
                        enabled = !isLoading,
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.2.dp,
                            if (isDark) Color(0xFF4B5563) else Color(0xFFCBD5E1)
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isDark) Color(0xFF1E1E34) else Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("google_auth_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            GoogleLogoIcon(modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = if (isSignUp) "Sign up to Google" else "Login to Google",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.textPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Protected by Role-Based Access Control",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }

    // Galat password / login error par saaf alert (iPhone "Login Problem" jaisa)
    val alertError = (authState as? AuthState.Error)?.message
    if (alertError != null && alertError != dismissedError) {
        AlertDialog(
            onDismissRequest = { dismissedError = alertError },
            title = { Text("Login Problem", fontWeight = FontWeight.Bold) },
            text = { Text(alertError, fontSize = 14.sp) },
            confirmButton = {
                TextButton(onClick = { dismissedError = alertError }) {
                    Text("OK", fontWeight = FontWeight.Bold, color = BrandPrimary)
                }
            }
        )
    }

    if (showAccountList) {
        val accounts = remember { GoogleAccountHelper.getDeviceGoogleAccounts(context) }
        AlertDialog(
            onDismissRequest = { showAccountList = false },
            title = { Text("Choose a Google account", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    accounts.forEach { acc ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                showAccountList = false
                                viewModel.loginWithGoogle(acc.email, acc.displayName)
                            }.padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape)
                                    .background(Color(acc.avatarColorHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(acc.email.firstOrNull()?.uppercase() ?: "G", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(acc.displayName, fontWeight = FontWeight.SemiBold, color = AppColors.textPrimary)
                                Text(acc.email, fontSize = 13.sp, color = AppColors.textSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAccountList = false }) { Text("Cancel") }
            }
        )
    }

    if (googlePickerError != null) {
        AlertDialog(
            onDismissRequest = { googlePickerError = null },
            title = { Text("Google Login", fontWeight = FontWeight.Bold) },
            text = { Text(googlePickerError!!, fontSize = 14.sp) },
            confirmButton = {
                TextButton(onClick = { googlePickerError = null }) {
                    Text("OK", fontWeight = FontWeight.Bold, color = BrandPrimary)
                }
            }
        )
    }

}

@Composable
fun GoogleLogoIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_google_logo),
        contentDescription = "Google",
        modifier = modifier
    )
}

