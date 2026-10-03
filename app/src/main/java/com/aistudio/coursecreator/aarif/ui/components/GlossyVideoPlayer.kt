package com.aistudio.coursecreator.aarif.ui.components

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.aistudio.coursecreator.aarif.ui.theme.DarkBackground
import com.aistudio.coursecreator.aarif.ui.theme.EmeraldSuccess
import com.aistudio.coursecreator.aarif.ui.theme.FrostedBorder
import com.aistudio.coursecreator.aarif.ui.theme.GlossyCyanVioletGradient
import com.aistudio.coursecreator.aarif.ui.theme.NeonCyan
import com.aistudio.coursecreator.aarif.ui.theme.RadiantGold
import com.aistudio.coursecreator.aarif.ui.theme.TextMuted
import com.aistudio.coursecreator.aarif.ui.theme.TextPrimary
import com.aistudio.coursecreator.aarif.ui.theme.TextSecondary
import kotlinx.coroutines.delay

fun extractYouTubeId(url: String): String {
    if (url.isBlank()) return "fiz16n6W9k0"
    val trimmed = url.trim()
    if (trimmed.length == 11 && !trimmed.contains("/") && !trimmed.contains(".") && !trimmed.contains("?") && !trimmed.contains("=")) {
        return trimmed
    }
    val patterns = listOf(
        "(?:v=|/)([0-9A-Za-z_-]{11})(?:[&?#/]|$)",
        "youtu\\.be/([0-9A-Za-z_-]{11})(?:[&?#/]|$)",
        "embed/([0-9A-Za-z_-]{11})(?:[&?#/]|$)",
        "shorts/([0-9A-Za-z_-]{11})(?:[&?#/]|$)",
        "live/([0-9A-Za-z_-]{11})(?:[&?#/]|$)"
    )
    for (p in patterns) {
        val matcher = Regex(p).find(trimmed)
        if (matcher != null && matcher.groupValues.size > 1) {
            return matcher.groupValues[1]
        }
    }
    return "fiz16n6W9k0"
}

@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Composable
fun GlossyVideoPlayer(
    videoUrl: String,
    title: String,
    thumbnailUrl: String,
    videoDuration: String = "15:30",
    isLowBandwidthMode: Boolean = false,
    onPrevClick: (() -> Unit)? = null,
    onNextClick: (() -> Unit)? = null,
    hasPrev: Boolean = false,
    hasNext: Boolean = false,
    modifier: Modifier = Modifier,
    onFullScreenClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val videoId = remember(videoUrl) { extractYouTubeId(videoUrl) }

    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var currentProgress by remember { mutableFloatStateOf(0.0f) }
    var showControls by remember { mutableStateOf(true) }
    var selectedSpeed by remember { mutableStateOf("1.0x") }
    var durationSeconds by remember { mutableFloatStateOf(900f) }

    var webViewInstance by remember { mutableStateOf<WebView?>(null) }

    // Auto-hide controls after 4 seconds of inactivity
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(4000)
            showControls = false
        }
    }

    // Progress timer
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000)
            if (currentProgress < 1.0f) {
                currentProgress += 1f / durationSeconds
            } else {
                isPlaying = false
                currentProgress = 0f
            }
        }
    }

    // Call JavaScript helper
    fun executeJs(js: String) {
        webViewInstance?.post {
            webViewInstance?.evaluateJavascript(js, null)
        }
    }

    // Switch video when videoId changes
    LaunchedEffect(videoId) {
        currentProgress = 0f
        isPlaying = true
        webViewInstance?.post {
            webViewInstance?.evaluateJavascript("if(typeof player !== 'undefined' && player && player.loadVideoById) { player.loadVideoById('$videoId'); }", null)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, FrostedBorder, RoundedCornerShape(20.dp))
            .background(Color.Black)
            .clickable { showControls = !showControls }
            .testTag("glossy_video_player")
    ) {
        // Embedded YouTube Player in completely shielded container (NO YouTube UI, NO Share, NO Redirects!)
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.mediaPlaybackRequiresUserGesture = false
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    setBackgroundColor(android.graphics.Color.BLACK)

                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            if (isPlaying) {
                                executeJs("play();")
                            }
                        }
                    }

                    class AndroidBridge {
                        @JavascriptInterface
                        fun onPlayerReady(duration: Float) {
                            Handler(Looper.getMainLooper()).post {
                                if (duration > 0) durationSeconds = duration
                            }
                        }

                        @JavascriptInterface
                        fun onStateChange(state: Int) {
                            Handler(Looper.getMainLooper()).post {
                                when (state) {
                                    1 -> isPlaying = true
                                    2 -> isPlaying = false
                                    0 -> {
                                        isPlaying = false
                                        onNextClick?.invoke()
                                    }
                                }
                            }
                        }
                    }

                    addJavascriptInterface(AndroidBridge(), "AndroidBridge")

                    val html = """
                        <!DOCTYPE html>
                        <html>
                        <head>
                        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                        <style>
                          * { margin:0; padding:0; box-sizing:border-box; background:#000; overflow:hidden; }
                          html, body { width:100%; height:100%; position:relative; }
                          #player { width:100%; height:100%; pointer-events:none; }
                          .click-shield { position:absolute; top:0; left:0; width:100%; height:100%; z-index:9999; }
                        </style>
                        </head>
                        <body>
                        <div id="player"></div>
                        <div class="click-shield"></div>
                        <script>
                          var tag = document.createElement('script');
                          tag.src = "https://www.youtube.com/iframe_api";
                          var firstScriptTag = document.getElementsByTagName('script')[0];
                          firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

                          var player;
                          function onYouTubeIframeAPIReady() {
                            player = new YT.Player('player', {
                              videoId: '$videoId',
                              playerVars: {
                                'autoplay': 1,
                                'playsinline': 1,
                                'controls': 0,
                                'rel': 0,
                                'modestbranding': 1,
                                'iv_load_policy': 3,
                                'disablekb': 1,
                                'fs': 0,
                                'showinfo': 0,
                                'origin': 'https://localhost'
                              },
                              events: {
                                'onReady': function(e) {
                                  if (window.AndroidBridge && player.getDuration) {
                                    window.AndroidBridge.onPlayerReady(player.getDuration());
                                  }
                                  player.playVideo();
                                },
                                'onStateChange': function(e) {
                                  if (window.AndroidBridge) {
                                    window.AndroidBridge.onStateChange(e.data);
                                  }
                                }
                              }
                            });
                          }

                          function play() { if(player && player.playVideo) player.playVideo(); }
                          function pause() { if(player && player.pauseVideo) player.pauseVideo(); }
                          function seekTo(sec) { if(player && player.seekTo) player.seekTo(sec, true); }
                          function forward(sec) { if(player && player.getCurrentTime) { var cur = player.getCurrentTime(); player.seekTo(cur + sec, true); } }
                          function rewind(sec) { if(player && player.getCurrentTime) { var cur = player.getCurrentTime(); player.seekTo(Math.max(0, cur - sec), true); } }
                          function mute() { if(player && player.mute) player.mute(); }
                          function unMute() { if(player && player.unMute) player.unMute(); }
                          function setPlaybackRate(rate) { if(player && player.setPlaybackRate) player.setPlaybackRate(rate); }
                        </script>
                        </body>
                        </html>
                    """.trimIndent()

                    loadDataWithBaseURL("https://localhost", html, "text/html", "UTF-8", null)
                    webViewInstance = this
                }
            },
            update = { view ->
                webViewInstance = view
            },
            modifier = Modifier.fillMaxSize()
        )

        // Clean Glass Gradient Overlay Scrim
        val scrimBrush = if (showControls) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xCC080C15),
                    Color(0x40000000),
                    Color(0xEE080C15)
                )
            )
        } else {
            Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(scrimBrush)
        )

        // Top Status Bar (DRM badge & resolution)
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Video title & DRM badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC0F172A))
                            .border(1.dp, FrostedBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "DRM SECURE",
                                color = EmeraldSuccess,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = title,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }

                // Data Saver / Quality badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xCC0F172A))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isLowBandwidthMode) "⚡ 360p" else "✦ 1080p HD",
                        color = NeonCyan,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Center Controls: Prev Episode, Rewind 10s, Play/Pause, Forward 10s, Next Episode
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Previous Episode Button
                IconButton(
                    onClick = { onPrevClick?.invoke() },
                    enabled = hasPrev,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (hasPrev) Color(0x990F172A) else Color(0x400F172A))
                        .border(1.dp, if (hasPrev) FrostedBorder else Color.Transparent, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous Episode",
                        tint = if (hasPrev) TextPrimary else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // 10s Rewind Button
                IconButton(
                    onClick = {
                        executeJs("rewind(10);")
                        currentProgress = (currentProgress - 10f / durationSeconds).coerceAtLeast(0f)
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0x990F172A))
                        .border(1.dp, FrostedBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Replay10,
                        contentDescription = "10s Backward",
                        tint = TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Main Play / Pause Button
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(GlossyCyanVioletGradient)
                        .border(1.5.dp, Color(0x80FFFFFF), CircleShape)
                        .clickable {
                            isPlaying = !isPlaying
                            if (isPlaying) executeJs("play();") else executeJs("pause();")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = DarkBackground,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // 10s Forward Button
                IconButton(
                    onClick = {
                        executeJs("forward(10);")
                        currentProgress = (currentProgress + 10f / durationSeconds).coerceAtMost(1f)
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0x990F172A))
                        .border(1.dp, FrostedBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Forward10,
                        contentDescription = "10s Forward",
                        tint = TextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Next Episode Button
                IconButton(
                    onClick = { onNextClick?.invoke() },
                    enabled = hasNext,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (hasNext) Color(0x990F172A) else Color(0x400F172A))
                        .border(1.dp, if (hasNext) FrostedBorder else Color.Transparent, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next Episode",
                        tint = if (hasNext) TextPrimary else TextMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Bottom Controls Bar: Seekbar, Time, Mute/Unmute, Speed, Fullscreen
        AnimatedVisibility(
            visible = showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xF5080C15))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                // Seekbar
                Slider(
                    value = currentProgress,
                    onValueChange = {
                        currentProgress = it
                        val targetSeconds = it * durationSeconds
                        executeJs("seekTo($targetSeconds);")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = Color(0x35FFFFFF)
                    )
                )

                // Controls row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Time code
                    val currentSec = (currentProgress * durationSeconds).toInt()
                    val totalSec = durationSeconds.toInt()
                    val timeString = String.format(
                        "%02d:%02d / %02d:%02d",
                        currentSec / 60, currentSec % 60,
                        totalSec / 60, totalSec % 60
                    )

                    Text(
                        text = timeString,
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Mute / Unmute Button
                        IconButton(
                            onClick = {
                                isMuted = !isMuted
                                if (isMuted) executeJs("mute();") else executeJs("unMute();")
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
                                contentDescription = if (isMuted) "Unmute" else "Mute",
                                tint = if (isMuted) RadiantGold else TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Speed selector
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    val nextRate = when (selectedSpeed) {
                                        "1.0x" -> 1.25f to "1.25x"
                                        "1.25x" -> 1.5f to "1.5x"
                                        "1.5x" -> 2.0f to "2.0x"
                                        else -> 1.0f to "1.0x"
                                    }
                                    selectedSpeed = nextRate.second
                                    executeJs("setPlaybackRate(${nextRate.first});")
                                }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = selectedSpeed,
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Fullscreen
                        IconButton(
                            onClick = { onFullScreenClick?.invoke() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fullscreen,
                                contentDescription = "Fullscreen",
                                tint = TextPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewInstance?.destroy()
        }
    }
}
