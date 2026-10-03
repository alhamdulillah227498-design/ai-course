package com.aistudio.coursecreator.aarif.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.aistudio.coursecreator.aarif.data.model.Course
import com.aistudio.coursecreator.aarif.ui.CourseViewModel
import com.aistudio.coursecreator.aarif.ui.components.GlossyBadge
import com.aistudio.coursecreator.aarif.ui.components.GlossyButton
import com.aistudio.coursecreator.aarif.ui.components.GlossyCard
import com.aistudio.coursecreator.aarif.ui.components.GlossyQuizSection
import com.aistudio.coursecreator.aarif.ui.components.GlossyVideoPlayer
import com.aistudio.coursecreator.aarif.ui.theme.AuroraViolet
import com.aistudio.coursecreator.aarif.ui.theme.DarkBackground
import com.aistudio.coursecreator.aarif.ui.theme.EmeraldSuccess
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

@Composable
fun HomeScreen(
    viewModel: CourseViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allCourses by viewModel.allCourses.collectAsState()
    val unlockedIds by viewModel.unlockedCourseIds.collectAsState()
    val isLowBandwidth by viewModel.isLowBandwidthMode.collectAsState()

    val userName = currentUser?.name ?: "Learner"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GlossyScreenGradient)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 90.dp)
            .testTag("home_screen")
    ) {
        // --- 1. Top Welcome Header Banner ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E293B), Color(0x000F172A))
                    )
                )
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Welcome back, ",
                            color = TextSecondary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "$userName! 👋",
                            color = NeonCyan,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Unlock Masterclasses & Code Like a Pro",
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Data saver pill button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isLowBandwidth) Color(0x3310B981) else Color(0x22FFFFFF))
                            .border(1.dp, if (isLowBandwidth) EmeraldSuccess else FrostedBorder, RoundedCornerShape(20.dp))
                            .clickable { viewModel.toggleLowBandwidthMode() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = if (isLowBandwidth) EmeraldSuccess else TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isLowBandwidth) "Saver ON" else "Saver",
                                color = if (isLowBandwidth) EmeraldSuccess else TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Admin icon if admin
                    if (currentUser?.isAdmin == true) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0x33F59E0B))
                                .border(1.dp, RadiantGold, CircleShape)
                                .clickable { viewModel.openAdminPanel() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Admin",
                                tint = RadiantGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- 2. Interactive Quiz Section ---
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            GlossyQuizSection(questions = viewModel.quizQuestions)
        }

        Spacer(modifier = Modifier.height(26.dp))

        // --- 3. Course Demo Video ---
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(NeonCyan)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Course Demo Video",
                        color = TextPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                GlossyBadge(text = "LIVE PREVIEW", textColor = NeonCyan)
            }

            Text(
                text = "Experience the crystal-clear teaching style before you purchase.",
                color = TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            val demoCourse = allCourses.firstOrNull()
            GlossyVideoPlayer(
                videoUrl = demoCourse?.demoVideoUrl ?: "https://www.youtube.com/watch?v=fiz16n6W9k0",
                title = demoCourse?.title ?: "Android & AI Masterclass Demo",
                thumbnailUrl = demoCourse?.thumbnailUrl ?: "",
                videoDuration = "12:45",
                isLowBandwidthMode = isLowBandwidth
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        // --- 4. How to Buy Course Guide & Video ---
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(RadiantGold)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "How to Buy & Unlock Course",
                    color = TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Simple 4-step instant activation process via UPI QR & Coupon code.",
                color = TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            // Step-by-Step Interactive Card
            GlossyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = RadiantGold.copy(alpha = 0.4f),
                borderWidth = 1.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Step 1
                    HowToBuyStepRow(
                        stepNumber = "1",
                        icon = Icons.Default.QrCode,
                        title = "Scan UPI QR & Apply Coupon",
                        description = "Choose your course, scan the official QR screenshot, and apply your discount coupon."
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Step 2
                    HowToBuyStepRow(
                        stepNumber = "2",
                        icon = Icons.Default.Timer,
                        title = "30s Verification Loading Screen",
                        description = "After submitting payment, a 30s timer runs and Admin receives instant notification."
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Step 3
                    HowToBuyStepRow(
                        stepNumber = "3",
                        icon = Icons.Default.VpnKey,
                        title = "Enter Your Course Access Code",
                        description = "Enter the unique code provided by Admin to permanently bind the course to your ID."
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Step 4
                    HowToBuyStepRow(
                        stepNumber = "4",
                        icon = Icons.Default.PlayCircle,
                        title = "Stream All Episodes with Zero Ads",
                        description = "The button turns to 'Watch Your Course' forever! No code needed again."
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // How to Buy video player
            GlossyVideoPlayer(
                videoUrl = "https://www.youtube.com/watch?v=F_b_pXQYg0M",
                title = "Video Guide: How to Buy & Unlock",
                thumbnailUrl = "https://images.unsplash.com/photo-1554224155-8d04cb21cd6c?w=800&auto=format&fit=crop",
                videoDuration = "03:15",
                isLowBandwidthMode = isLowBandwidth
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // --- 5. All Available Courses (Course 1, Course 2, etc.) ---
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(AuroraViolet)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Available Video Courses",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${allCourses.size} Available",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // List of courses
            allCourses.forEach { course ->
                val isUnlocked = unlockedIds.contains(course.id)
                CourseCard(
                    course = course,
                    isUnlocked = isUnlocked,
                    onViewClick = { viewModel.openCourseDetail(course) },
                    onBuyClick = { viewModel.openBuyCourse(course) },
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        }
    }
}

@Composable
fun HowToBuyStepRow(
    stepNumber: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0x33F59E0B))
                .border(1.dp, RadiantGold.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stepNumber,
                color = RadiantGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = description,
                color = TextSecondary,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun CourseCard(
    course: Course,
    isUnlocked: Boolean,
    onViewClick: () -> Unit,
    onBuyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlossyCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("course_card_${course.id}"),
        borderColor = if (isUnlocked) EmeraldSuccess.copy(alpha = 0.5f) else FrostedBorder,
        borderWidth = 1.dp,
        onClick = onViewClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Thumbnail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                AsyncImage(
                    model = course.thumbnailUrl,
                    contentDescription = course.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xCC080C15))
                            )
                        )
                )

                // Badge top-left
                Box(modifier = Modifier.padding(12.dp).align(Alignment.TopStart)) {
                    GlossyBadge(
                        text = if (isUnlocked) "UNLOCKED 🌟" else course.badge,
                        backgroundColor = if (isUnlocked) Color(0x4010B981) else Color(0x4000E5FF),
                        borderColor = if (isUnlocked) EmeraldSuccess else NeonCyan,
                        textColor = if (isUnlocked) EmeraldSuccess else NeonCyan
                    )
                }

                // Category pill top-right
                Box(modifier = Modifier.padding(12.dp).align(Alignment.TopEnd)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x990F172A))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = course.category,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Play icon button overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0x800F172A))
                        .border(1.dp, Color(0x80FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Preview",
                        tint = if (isUnlocked) EmeraldSuccess else NeonCyan,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Info Section
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = course.title,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp
                )

                Text(
                    text = course.description,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = RadiantGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${course.rating}",
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "${course.episodeCount} Episodes",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    // Price
                    if (!isUnlocked) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "₹${course.originalPrice.toInt()}",
                                color = TextMuted,
                                fontSize = 12.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "₹${course.price.toInt()}",
                                color = NeonCyan,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action Button: "Watch Your Course" if unlocked, "Buy Course" if locked!
                if (isUnlocked) {
                    GlossyButton(
                        text = "Watch Your Course",
                        onClick = onViewClick,
                        icon = Icons.Default.PlayCircle,
                        gradient = Brush.linearGradient(listOf(EmeraldSuccess, Color(0xFF059669))),
                        textColor = TextPrimary,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "watch_course_btn_${course.id}"
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, FrostedBorder, RoundedCornerShape(16.dp))
                                .background(Color(0x221E293B))
                                .clickable { onViewClick() }
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Preview Episodes",
                                color = TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        GlossyButton(
                            text = "Buy Course",
                            onClick = onBuyClick,
                            icon = Icons.Default.ShoppingBag,
                            modifier = Modifier.weight(1.2f),
                            testTag = "buy_course_btn_${course.id}"
                        )
                    }
                }
            }
        }
    }
}
