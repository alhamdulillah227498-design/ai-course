package com.aistudio.coursecreator.aarif.ui.screens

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
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.coursecreator.aarif.ui.CourseViewModel
import com.aistudio.coursecreator.aarif.ui.components.GlossyBadge
import com.aistudio.coursecreator.aarif.ui.components.GlossyButton
import com.aistudio.coursecreator.aarif.ui.components.GlossyCard
import com.aistudio.coursecreator.aarif.ui.theme.AuroraViolet
import com.aistudio.coursecreator.aarif.ui.theme.CoralHot
import com.aistudio.coursecreator.aarif.ui.theme.DarkBackground
import com.aistudio.coursecreator.aarif.ui.theme.EmeraldSuccess
import com.aistudio.coursecreator.aarif.ui.theme.FrostedBorder
import com.aistudio.coursecreator.aarif.ui.theme.GlossyBluePurpleGradient
import com.aistudio.coursecreator.aarif.ui.theme.GlossyCyanVioletGradient
import com.aistudio.coursecreator.aarif.ui.theme.GlossyScreenGradient
import com.aistudio.coursecreator.aarif.ui.theme.NeonCyan
import com.aistudio.coursecreator.aarif.ui.theme.RadiantGold
import com.aistudio.coursecreator.aarif.ui.theme.TextMuted
import com.aistudio.coursecreator.aarif.ui.theme.TextPrimary
import com.aistudio.coursecreator.aarif.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProfileScreen(
    viewModel: CourseViewModel,
    modifier: Modifier = Modifier
) {
    val user by viewModel.currentUser.collectAsState()
    val isLowBandwidth by viewModel.isLowBandwidthMode.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    val isAdmin = user?.isAdmin == true

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlossyScreenGradient)
            .testTag("profile_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 24.dp, bottom = 90.dp)
        ) {
            // Profile Card Header
            GlossyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (isAdmin) RadiantGold.copy(alpha = 0.5f) else NeonCyan.copy(alpha = 0.4f),
                borderWidth = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(if (isAdmin) GlossyBluePurpleGradient else GlossyCyanVioletGradient)
                            .border(2.dp, Color(0x80FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Person,
                            contentDescription = null,
                            tint = if (isAdmin) TextPrimary else DarkBackground,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user?.name ?: "Student",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = user?.email ?: "user@course.com",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)
                        )

                        GlossyBadge(
                            text = if (isAdmin) "ADMINISTRATOR 👑" else "STUDENT 🎓",
                            backgroundColor = if (isAdmin) Color(0x33F59E0B) else Color(0x3300E5FF),
                            borderColor = if (isAdmin) RadiantGold else NeonCyan,
                            textColor = if (isAdmin) RadiantGold else NeonCyan
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Admin Panel Quick Launcher Button
            if (isAdmin) {
                GlossyButton(
                    text = "Open Admin Control Panel",
                    onClick = { viewModel.openAdminPanel() },
                    icon = Icons.Default.AdminPanelSettings,
                    gradient = GlossyBluePurpleGradient,
                    textColor = TextPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "open_admin_panel_btn"
                )
                Spacer(modifier = Modifier.height(18.dp))
            }

            // Low-Bandwidth Mode Setting
            GlossyCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x3310B981)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Low-Bandwidth Mobile Mode",
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Optimizes video streams (360p) and caches data for low network latency.",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Switch(
                        checked = isLowBandwidth,
                        onCheckedChange = { viewModel.toggleLowBandwidthMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = EmeraldSuccess,
                            checkedTrackColor = Color(0x4010B981),
                            uncheckedThumbColor = TextMuted,
                            uncheckedTrackColor = Color(0x33334155)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // In-App Notifications Section (Shows updates when admin adds episodes!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Course Alerts & Announcements",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${notifications.size} Alerts",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (notifications.isEmpty()) {
                GlossyCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No alerts yet. When new episodes are uploaded by Admin, they will appear here.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                notifications.take(5).forEach { notif ->
                    val dateStr = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
                        .format(Date(notif.timestamp))

                    GlossyCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        borderColor = FrostedBorder,
                        borderWidth = 1.dp
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = notif.title,
                                    color = NeonCyan,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = dateStr,
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                            Text(
                                text = notif.message,
                                color = TextSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Role toggle for quick testing
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, FrostedBorder, RoundedCornerShape(14.dp))
                    .clickable { viewModel.repository.switchUserRole(!isAdmin) }
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isAdmin) "Switch to Student View" else "Switch to Admin Mode",
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Logout Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, CoralHot.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .background(Color(0x22F43F5E))
                    .clickable { viewModel.logout() }
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Logout",
                        tint = CoralHot,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign Out",
                        color = CoralHot,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
