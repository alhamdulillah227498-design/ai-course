package com.aistudio.coursecreator.aarif.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.coursecreator.aarif.ui.screens.AdminPanelScreen
import com.aistudio.coursecreator.aarif.ui.screens.AuthScreen
import com.aistudio.coursecreator.aarif.ui.screens.BuyCourseScreen
import com.aistudio.coursecreator.aarif.ui.screens.CourseDetailScreen
import com.aistudio.coursecreator.aarif.ui.screens.HomeScreen
import com.aistudio.coursecreator.aarif.ui.screens.MyCoursesScreen
import com.aistudio.coursecreator.aarif.ui.screens.ProfileScreen
import com.aistudio.coursecreator.aarif.ui.theme.DarkBackground
import com.aistudio.coursecreator.aarif.ui.theme.FrostedBorder
import com.aistudio.coursecreator.aarif.ui.theme.GlossyCyanVioletGradient
import com.aistudio.coursecreator.aarif.ui.theme.NeonCyan
import com.aistudio.coursecreator.aarif.ui.theme.TextMuted
import com.aistudio.coursecreator.aarif.ui.theme.TextPrimary
import com.aistudio.coursecreator.aarif.ui.theme.TextSecondary

@Composable
fun MainAppContainer(
    viewModel: CourseViewModel
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val selectedTab by viewModel.selectedBottomTab.collectAsState()
    val currentModal by viewModel.currentModalScreen.collectAsState()
    val selectedCourse by viewModel.selectedCourse.collectAsState()

    // If user is not authenticated -> show AuthScreen
    if (currentUser == null) {
        AuthScreen(viewModel = viewModel)
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            containerColor = Color.Transparent,
            bottomBar = {
                // Show bottom bar only when no full modal screen is open
                if (currentModal == null) {
                    GlossyBottomNavigationBar(
                        selectedTab = selectedTab,
                        onTabSelected = { viewModel.selectBottomTab(it) }
                    )
                }
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Bottom Tab Screens
                when (selectedTab) {
                    0 -> HomeScreen(viewModel = viewModel)
                    1 -> MyCoursesScreen(viewModel = viewModel)
                    2 -> ProfileScreen(viewModel = viewModel)
                }

                // Modal Overlays
                when (currentModal) {
                    "detail" -> {
                        selectedCourse?.let { course ->
                            CourseDetailScreen(
                                course = course,
                                viewModel = viewModel,
                                onBack = { viewModel.closeCurrentModal() }
                            )
                        }
                    }
                    "buy" -> {
                        selectedCourse?.let { course ->
                            BuyCourseScreen(
                                course = course,
                                viewModel = viewModel,
                                onBack = { viewModel.closeCurrentModal() }
                            )
                        }
                    }
                    "admin" -> {
                        AdminPanelScreen(
                            viewModel = viewModel,
                            onClose = { viewModel.closeCurrentModal() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlossyBottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 12.dp)
    ) {
        // Floating Glossy Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, FrostedBorder, RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xEE1E293B),
                            Color(0xFA0F172A)
                        )
                    )
                )
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavItem(
                    label = "Home",
                    selected = selectedTab == 0,
                    iconSelected = Icons.Filled.Home,
                    iconUnselected = Icons.Outlined.Home,
                    onClick = { onTabSelected(0) },
                    testTag = "nav_home"
                )

                BottomNavItem(
                    label = "My Courses",
                    selected = selectedTab == 1,
                    iconSelected = Icons.Filled.School,
                    iconUnselected = Icons.Outlined.School,
                    onClick = { onTabSelected(1) },
                    testTag = "nav_my_courses"
                )

                BottomNavItem(
                    label = "Profile",
                    selected = selectedTab == 2,
                    iconSelected = Icons.Filled.Person,
                    iconUnselected = Icons.Outlined.Person,
                    onClick = { onTabSelected(2) },
                    testTag = "nav_profile"
                )
            }
        }
    }
}

@Composable
fun BottomNavItem(
    label: String,
    selected: Boolean,
    iconSelected: ImageVector,
    iconUnselected: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    val contentColor = if (selected) NeonCyan else TextMuted

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (selected) Color(0x3300E5FF) else Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (selected) iconSelected else iconUnselected,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Text(
                text = label,
                color = contentColor,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
