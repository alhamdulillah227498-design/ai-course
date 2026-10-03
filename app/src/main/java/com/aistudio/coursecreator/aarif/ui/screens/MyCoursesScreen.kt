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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.aistudio.coursecreator.aarif.data.model.Course
import com.aistudio.coursecreator.aarif.ui.CourseViewModel
import com.aistudio.coursecreator.aarif.ui.components.GlossyBadge
import com.aistudio.coursecreator.aarif.ui.components.GlossyButton
import com.aistudio.coursecreator.aarif.ui.components.GlossyCard
import com.aistudio.coursecreator.aarif.ui.theme.DarkBackground
import com.aistudio.coursecreator.aarif.ui.theme.EmeraldSuccess
import com.aistudio.coursecreator.aarif.ui.theme.FrostedBorder
import com.aistudio.coursecreator.aarif.ui.theme.GlossyCyanVioletGradient
import com.aistudio.coursecreator.aarif.ui.theme.GlossyScreenGradient
import com.aistudio.coursecreator.aarif.ui.theme.NeonCyan
import com.aistudio.coursecreator.aarif.ui.theme.TextMuted
import com.aistudio.coursecreator.aarif.ui.theme.TextPrimary
import com.aistudio.coursecreator.aarif.ui.theme.TextSecondary

@Composable
fun MyCoursesScreen(
    viewModel: CourseViewModel,
    modifier: Modifier = Modifier
) {
    val allCourses by viewModel.allCourses.collectAsState()
    val unlockedIds by viewModel.unlockedCourseIds.collectAsState()

    val myUnlockedCourses = allCourses.filter { unlockedIds.contains(it.id) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlossyScreenGradient)
            .testTag("my_courses_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 90.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My Unlocked Courses",
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${myUnlockedCourses.size} Enrolled Courses",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                GlossyBadge(
                    text = "LIFETIME PASS",
                    backgroundColor = Color(0x3310B981),
                    borderColor = EmeraldSuccess,
                    textColor = EmeraldSuccess
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (myUnlockedCourses.isEmpty()) {
                // Empty State
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    GlossyCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x2200E5FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.School,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "No Unlocked Courses Yet",
                                color = TextPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "Purchase a course via UPI QR & enter your access code to start streaming.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                            )

                            GlossyButton(
                                text = "Explore Courses",
                                onClick = { viewModel.selectBottomTab(0) },
                                icon = Icons.Default.ShoppingBag
                            )
                        }
                    }
                }
            } else {
                // List of Unlocked Courses
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(myUnlockedCourses) { course ->
                        MyCourseItemCard(
                            course = course,
                            onWatchClick = { viewModel.openCourseDetail(course) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MyCourseItemCard(
    course: Course,
    onWatchClick: () -> Unit
) {
    GlossyCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = EmeraldSuccess.copy(alpha = 0.5f),
        borderWidth = 1.dp,
        onClick = onWatchClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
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

                // Dark Scrim
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xCC080C15))
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0x800F172A))
                        .border(1.5.dp, EmeraldSuccess, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Watch",
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Box(modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)) {
                    GlossyBadge(
                        text = "UNLOCKED ✓",
                        backgroundColor = Color(0x4010B981),
                        borderColor = EmeraldSuccess,
                        textColor = EmeraldSuccess
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = course.title,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${course.episodeCount} Episodes • Full High Definition Stream",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                // Progress simulation
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Course Progress", color = TextMuted, fontSize = 11.sp)
                        Text("35% Completed", color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { 0.35f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = EmeraldSuccess,
                        trackColor = Color(0x33334155)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                GlossyButton(
                    text = "Watch Your Course",
                    onClick = onWatchClick,
                    icon = Icons.Default.PlayCircle,
                    gradient = Brush.linearGradient(listOf(EmeraldSuccess, Color(0xFF047857))),
                    textColor = TextPrimary,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "my_course_watch_btn_${course.id}"
                )
            }
        }
    }
}
