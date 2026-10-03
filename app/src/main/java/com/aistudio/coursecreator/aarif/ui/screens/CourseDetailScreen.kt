package com.aistudio.coursecreator.aarif.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.coursecreator.aarif.data.model.Course
import com.aistudio.coursecreator.aarif.data.model.Episode
import com.aistudio.coursecreator.aarif.ui.CourseViewModel
import com.aistudio.coursecreator.aarif.ui.components.GlossyBadge
import com.aistudio.coursecreator.aarif.ui.components.GlossyButton
import com.aistudio.coursecreator.aarif.ui.components.GlossyCard
import com.aistudio.coursecreator.aarif.ui.components.GlossyVideoPlayer
import com.aistudio.coursecreator.aarif.ui.theme.DarkBackground
import com.aistudio.coursecreator.aarif.ui.theme.EmeraldSuccess
import com.aistudio.coursecreator.aarif.ui.theme.FrostedBorder
import com.aistudio.coursecreator.aarif.ui.theme.GlossyScreenGradient
import com.aistudio.coursecreator.aarif.ui.theme.NeonCyan
import com.aistudio.coursecreator.aarif.ui.theme.RadiantGold
import com.aistudio.coursecreator.aarif.ui.theme.TextMuted
import com.aistudio.coursecreator.aarif.ui.theme.TextPrimary
import com.aistudio.coursecreator.aarif.ui.theme.TextSecondary

@Composable
fun CourseDetailScreen(
    course: Course,
    viewModel: CourseViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val unlockedIds by viewModel.unlockedCourseIds.collectAsState()
    val episodes by viewModel.selectedCourseEpisodes.collectAsState()
    val currentPlayingEp by viewModel.currentPlayingEpisode.collectAsState()
    val isLowBandwidth by viewModel.isLowBandwidthMode.collectAsState()

    val isCourseUnlocked = unlockedIds.contains(course.id)

    val activeVideoTitle = if (isCourseUnlocked) {
        currentPlayingEp?.let { "Ep ${it.episodeNumber}: ${it.title}" } ?: course.title
    } else {
        if (currentPlayingEp?.isFreePreview == true) {
            "Free Preview: ${currentPlayingEp?.title}"
        } else {
            "Course Demo: ${course.title}"
        }
    }

    val activeVideoUrl = if (isCourseUnlocked) {
        currentPlayingEp?.videoUrl?.ifBlank { course.demoVideoUrl } ?: course.demoVideoUrl
    } else {
        if (currentPlayingEp?.isFreePreview == true) {
            currentPlayingEp?.videoUrl?.ifBlank { course.demoVideoUrl } ?: course.demoVideoUrl
        } else {
            course.demoVideoUrl
        }
    }

    val currentEpIndex = episodes.indexOfFirst { it.id == currentPlayingEp?.id }
    val hasPrev = isCourseUnlocked && (currentEpIndex > 0)
    val hasNext = isCourseUnlocked && (currentEpIndex != -1 && currentEpIndex < episodes.size - 1)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlossyScreenGradient)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top App Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                }

                Text(
                    text = course.title,
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )

                if (isCourseUnlocked) {
                    GlossyBadge(
                        text = "ALL EPISODES UNLOCKED",
                        backgroundColor = Color(0x3310B981),
                        borderColor = EmeraldSuccess,
                        textColor = EmeraldSuccess,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }

            // Top Video Streaming Canvas
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                GlossyVideoPlayer(
                    videoUrl = activeVideoUrl,
                    title = activeVideoTitle,
                    thumbnailUrl = course.thumbnailUrl,
                    videoDuration = currentPlayingEp?.duration ?: "20:00",
                    isLowBandwidthMode = isLowBandwidth,
                    onPrevClick = { viewModel.playPrevEpisode() },
                    onNextClick = { viewModel.playNextEpisode() },
                    hasPrev = hasPrev,
                    hasNext = hasNext
                )
            }

            // DRM Protection Status Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "DRM Protected: Screen recording & screenshots are strictly disabled.",
                    color = TextSecondary,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Episodes List & Details
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                // Course Summary Header Item
                item {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Course Episodes (${episodes.size})",
                                color = TextPrimary,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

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
                            }
                        }

                        Text(
                            text = course.description,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
                        )
                    }
                }

                if (episodes.isEmpty()) {
                    item {
                        GlossyCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "🎬 Course Demo Preview Active",
                                    color = NeonCyan,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Full episodes are being uploaded. Watch the official trailer demo above in the player!",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Episode Items
                itemsIndexed(episodes) { index, ep ->
                    val isPlayingThis = currentPlayingEp?.id == ep.id
                    val canPlay = isCourseUnlocked || ep.isFreePreview

                    EpisodeItemCard(
                        episode = ep,
                        isPlaying = isPlayingThis,
                        canPlay = canPlay,
                        onClick = {
                            if (canPlay) {
                                viewModel.selectEpisodeToPlay(ep)
                            } else {
                                viewModel.openBuyCourse(course)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }

        // --- Bottom Floating Action Bar ---
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color(0xF0080C15), DarkBackground)
                    )
                )
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            if (isCourseUnlocked) {
                // If Already Unlocked -> "Watch Your Course"
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x3310B981))
                        .border(1.dp, EmeraldSuccess, RoundedCornerShape(16.dp))
                        .padding(vertical = 14.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldSuccess,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Watch Your Course • Lifetime Access",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                // If Locked -> Show Price & "Buy Course" Button!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Course Access Price",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "₹${course.originalPrice.toInt()}",
                                color = TextMuted,
                                fontSize = 13.sp,
                                textDecoration = TextDecoration.LineThrough
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "₹${course.price.toInt()}",
                                color = NeonCyan,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    GlossyButton(
                        text = "Buy Course",
                        onClick = { viewModel.openBuyCourse(course) },
                        icon = Icons.Default.ShoppingBag,
                        modifier = Modifier.width(170.dp),
                        testTag = "detail_buy_course_btn"
                    )
                }
            }
        }
    }
}

@Composable
fun EpisodeItemCard(
    episode: Episode,
    isPlaying: Boolean,
    canPlay: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isPlaying -> NeonCyan
        canPlay -> FrostedBorder
        else -> Color(0x20FFFFFF)
    }

    val backgroundColor = when {
        isPlaying -> Color(0x3300E5FF)
        canPlay -> Color(0x221E293B)
        else -> Color(0x101E293B)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Episode Number Pill or Play Icon
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isPlaying) NeonCyan else Color(0x20FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                if (isPlaying) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Playing",
                        tint = DarkBackground,
                        modifier = Modifier.size(20.dp)
                    )
                } else if (canPlay) {
                    Text(
                        text = "${episode.episodeNumber}",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Title & Duration
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Episode ${episode.episodeNumber}: ${episode.title}",
                    color = if (canPlay) TextPrimary else TextMuted,
                    fontSize = 13.sp,
                    fontWeight = if (isPlaying) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
                Text(
                    text = "${episode.duration} min • ${if (episode.isFreePreview) "Free Preview" else if (canPlay) "Unlocked" else "Course Locked"}",
                    color = if (episode.isFreePreview) NeonCyan else TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Status Tag
            if (episode.isFreePreview && !canPlay) {
                GlossyBadge(text = "FREE", textColor = NeonCyan)
            } else if (!canPlay) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
