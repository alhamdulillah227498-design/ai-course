package com.aistudio.coursecreator.aarif.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.coursecreator.aarif.ui.CourseViewModel
import com.aistudio.coursecreator.aarif.ui.components.GlossyButton
import com.aistudio.coursecreator.aarif.ui.components.GlossyCard
import com.aistudio.coursecreator.aarif.ui.components.GlossyTextField
import com.aistudio.coursecreator.aarif.ui.theme.AuroraViolet
import com.aistudio.coursecreator.aarif.ui.theme.CoralHot
import com.aistudio.coursecreator.aarif.ui.theme.DarkBackground
import com.aistudio.coursecreator.aarif.ui.theme.FrostedBorder
import com.aistudio.coursecreator.aarif.ui.theme.GlossyBluePurpleGradient
import com.aistudio.coursecreator.aarif.ui.theme.GlossyCardGradient
import com.aistudio.coursecreator.aarif.ui.theme.GlossyCyanVioletGradient
import com.aistudio.coursecreator.aarif.ui.theme.GlossyScreenGradient
import com.aistudio.coursecreator.aarif.ui.theme.NeonCyan
import com.aistudio.coursecreator.aarif.ui.theme.RadiantGold
import com.aistudio.coursecreator.aarif.ui.theme.TextMuted
import com.aistudio.coursecreator.aarif.ui.theme.TextPrimary
import com.aistudio.coursecreator.aarif.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    viewModel: CourseViewModel,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var isSignUp by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlossyScreenGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Branding Icon & Title
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(GlossyCyanVioletGradient)
                    .border(1.5.dp, Color(0x80FFFFFF), RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircle,
                    contentDescription = null,
                    tint = DarkBackground,
                    modifier = Modifier.size(42.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Glossy Courses",
                color = TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )

            Text(
                text = "Stream High-Definition Tech & AI Courses",
                color = TextSecondary,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Main Auth Card
            GlossyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonCyan.copy(alpha = 0.4f),
                borderWidth = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp)
                ) {
                    // Tab Selector: Login vs Sign Up
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x330F172A))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (!isSignUp) NeonCyan else Color.Transparent)
                                .clickable {
                                    isSignUp = false
                                    errorMessage = null
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Sign In",
                                color = if (!isSignUp) DarkBackground else TextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSignUp) NeonCyan else Color.Transparent)
                                .clickable {
                                    isSignUp = true
                                    errorMessage = null
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Register",
                                color = if (isSignUp) DarkBackground else TextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Name input (for Sign Up)
                    AnimatedVisibility(visible = isSignUp) {
                        Column {
                            GlossyTextField(
                                value = name,
                                onValueChange = { name = it },
                                placeholder = "Full Name",
                                leadingIcon = Icons.Default.Person,
                                testTag = "auth_name_input"
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                    }

                    // Email input
                    GlossyTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "Email Address",
                        leadingIcon = Icons.Default.Email,
                        testTag = "auth_email_input"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Password input
                    GlossyTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Password (min 6 characters)",
                        leadingIcon = Icons.Default.Lock,
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle Password",
                                    tint = TextMuted
                                )
                            }
                        },
                        isPassword = !isPasswordVisible,
                        testTag = "auth_password_input"
                    )

                    // Error message
                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = errorMessage ?: "",
                            color = CoralHot,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Submit Button
                    GlossyButton(
                        text = if (isSignUp) "Create Free Account" else "Sign In",
                        onClick = {
                            if (email.isBlank() || password.isBlank()) {
                                errorMessage = "Please enter both email and password"
                                return@GlossyButton
                            }
                            if (isSignUp && name.isBlank()) {
                                errorMessage = "Please enter your name"
                                return@GlossyButton
                            }
                            isLoading = true
                            errorMessage = null
                            scope.launch {
                                val result = if (isSignUp) {
                                    viewModel.repository.signUp(name, email, password)
                                } else {
                                    viewModel.repository.login(email, password)
                                }
                                isLoading = false
                                if (result.isFailure) {
                                    errorMessage = result.exceptionOrNull()?.localizedMessage
                                        ?: "Authentication failed. Please check credentials."
                                }
                            }
                        },
                        isLoading = isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "auth_submit_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Quick Demo / Fast Access Shortcuts
            Text(
                text = "— QUICK TESTING ACCESS —",
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Quick Admin Login
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, RadiantGold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .background(Color(0x22F59E0B))
                        .clickable {
                            email = "alhamdulillah227498@gmail.com"
                            password = "admin123"
                            name = "Admin Aarif"
                            isLoading = true
                            scope.launch {
                                viewModel.repository.login(email, password)
                                isLoading = false
                            }
                        }
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = RadiantGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Admin Access",
                            color = RadiantGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Quick Student Login
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                        .background(Color(0x2200E5FF))
                        .clickable {
                            email = "student@course.com"
                            password = "student123"
                            name = "Aarif Explorer"
                            isLoading = true
                            scope.launch {
                                viewModel.repository.login(email, password)
                                isLoading = false
                            }
                        }
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Student Demo",
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
