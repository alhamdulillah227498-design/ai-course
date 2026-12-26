package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.drawable.ColorDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.telephony.TelephonyManager
import android.view.View
import android.view.ViewGroup
import android.view.ViewParent
import android.view.Window
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.Check
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.Surface
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AppColors
import com.example.ui.theme.BrandPrimary
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private fun Context.findActivity(): Activity? {
    var cur = this
    while (cur is ContextWrapper) {
        if (cur is Activity) return cur
        cur = cur.baseContext
    }
    return null
}

data class VideoQualityOption(
    val code: String,
    val displayName: String,
    val size: String = ""
)

fun getNetworkSpeedType(context: Context): String {
    return try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val net = cm?.activeNetwork
        val caps = if (net != null) cm.getNetworkCapabilities(net) else null
        if (caps != null && (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))) {
            "wifi"
        } else if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
            "4g"
        } else {
            "wifi"
        }
    } catch (_: Exception) {
        "4g"
    }
}

private fun mapQualityCodeToName(code: String): String {
    return when (code.lowercase(Locale.ROOT)) {
        "highres" -> "4K (2160p)"
        "hd2160" -> "2160p (4K)"
        "hd1440" -> "1440p (2K)"
        "hd1080", "1080p" -> "1080p (HD)"
        "hd720", "720p" -> "720p"
        "large", "480p" -> "480p"
        "medium", "360p" -> "360p"
        "small", "240p" -> "240p"
        "tiny", "144p" -> "144p"
        "auto", "default" -> "Auto"
        else -> code
    }
}

private val DEFAULT_FALLBACK_QUALITIES = listOf(
    VideoQualityOption("auto", "Auto"),
    VideoQualityOption("1080p", "1080p"),
    VideoQualityOption("720p", "720p"),
    VideoQualityOption("480p", "480p"),
    VideoQualityOption("360p", "360p"),
    VideoQualityOption("240p", "240p"),
    VideoQualityOption("144p", "144p")
)

/**
 * Android JavaScript Bridge for two-way communication between WebView player and Jetpack Compose.
 */
private class UniversalPlayerJsBridge(
    var onPlayStateCallback: (Boolean) -> Unit,
    var onReadyCallback: () -> Unit,
    var onTimeUpdateCallback: (Float, Float) -> Unit,
    var onBufferingCallback: (Boolean) -> Unit,
    var onVideoCompletedCallback: (() -> Unit)? = null,
    var onPositionSnapshotCallback: ((Float) -> Unit)? = null,
    var onAvailableQualitiesCallback: ((String) -> Unit)? = null,
    var onQualityChangeCallback: ((String) -> Unit)? = null
) {
    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())

    @JavascriptInterface
    fun onPlayState(playing: Boolean) {
        mainHandler.post {
            onPlayStateCallback(playing)
        }
    }

    @JavascriptInterface
    fun onStateChange(state: Int) {
        mainHandler.post {
            when (state) {
                1 -> { // Playing
                    onPlayStateCallback(true)
                    onBufferingCallback(false)
                    onReadyCallback()
                }
                0 -> { // Ended
                    onPlayStateCallback(false)
                    onVideoCompletedCallback?.invoke()
                }
                2 -> { // Paused
                    onPlayStateCallback(false)
                    onBufferingCallback(false)
                    onReadyCallback()
                }
                3 -> { // Buffering
                    onBufferingCallback(true)
                }
            }
        }
    }

    @JavascriptInterface
    fun onPositionSnapshot(currentSec: Float) {
        mainHandler.post {
            onPositionSnapshotCallback?.invoke(currentSec)
        }
    }

    @JavascriptInterface
    fun onReady() {
        mainHandler.post {
            onReadyCallback()
            onBufferingCallback(false)
        }
    }

    @JavascriptInterface
    fun onTimeUpdate(current: Float, total: Float) {
        mainHandler.post {
            onTimeUpdateCallback(current, total)
            if (total > 0f && current >= total * 0.88f) {
                onVideoCompletedCallback?.invoke()
            }
        }
    }

    @JavascriptInterface
    fun onBuffering(buffering: Boolean) {
        mainHandler.post {
            onBufferingCallback(buffering)
        }
    }

    @JavascriptInterface
    fun onVideoCompleted() {
        mainHandler.post {
            onVideoCompletedCallback?.invoke()
        }
    }

    @JavascriptInterface
    fun onAvailableQualities(qualitiesJson: String) {
        mainHandler.post {
            onAvailableQualitiesCallback?.invoke(qualitiesJson)
        }
    }

    // Rumble/Dailymotion metadata CORS-blocked hai, native fetch se stream nikalo
    @JavascriptInterface
    fun fetchJson(url: String): String {
        return try {
            val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 10000; conn.readTimeout = 10000
            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36")
            conn.setRequestProperty("Accept", "*/*")
            conn.instanceFollowRedirects = true
            conn.inputStream.bufferedReader().readText()
        } catch (e: Exception) { "" }
    }

    @JavascriptInterface
    fun onQualityChange(quality: String) {
        mainHandler.post {
            onQualityChangeCallback?.invoke(quality)
        }
    }
}

private class AndroidFullscreenBridge(
    private val onEnter: () -> Unit,
    private val onExit: () -> Unit
) {
    @JavascriptInterface
    fun enter() {
        onEnter()
    }

    @JavascriptInterface
    fun exit() {
        onExit()
    }
}

fun formatSeconds(sec: Int): String {
    if (sec <= 0) return "0:00"
    val m = sec / 60
    val s = sec % 60
    val h = m / 60
    return if (h > 0) {
        String.format(Locale.getDefault(), "%d:%02d:%02d", h, m % 60, s)
    } else {
        String.format(Locale.getDefault(), "%d:%02d", m, s)
    }
}

enum class DetectedVideoType {
    YOUTUBE,
    ARCHIVE_ORG,
    VIMEO,
    BUNNY_EMBED,
    HLS_STREAM,
    GOOGLE_DRIVE,
    RUMBLE,
    DAILYMOTION,
    TELEGRAM,
    DIRECT_HTML5
}

fun detectVideoType(url: String): DetectedVideoType {
    val clean = url.trim()
    if (extractYouTubeVideoId(clean) != null) return DetectedVideoType.YOUTUBE
    if (isArchiveOrgUrl(clean)) return DetectedVideoType.ARCHIVE_ORG
    if (extractVimeoVideoId(clean) != null) return DetectedVideoType.VIMEO
    if (isBunnyEmbedUrl(clean)) return DetectedVideoType.BUNNY_EMBED
    if (extractGoogleDriveFileId(clean) != null) return DetectedVideoType.GOOGLE_DRIVE
    if (clean.contains("rumble.com", true)) return DetectedVideoType.RUMBLE
    if (clean.contains("dailymotion.com", true) || clean.contains("dai.ly", true)) return DetectedVideoType.DAILYMOTION
    if (isTelegramVideoUrl(clean)) return DetectedVideoType.TELEGRAM
    if (isHlsStreamUrl(clean)) return DetectedVideoType.HLS_STREAM
    return DetectedVideoType.DIRECT_HTML5
}



/**
 * Applies immersive sticky fullscreen mode to a Window.
 * Guarantees pure edge-to-edge playback across cutouts (notches / punch-holes),
 * hides status/notification bar and navigation bar with TRANSIENT_BARS_BY_SWIPE behavior.
 */
fun applyImmersiveSticky(window: Window?) {
    window?.let { win ->
        win.setWindowAnimations(0)
        win.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        win.setDimAmount(0f)
        win.addFlags(
            WindowManager.LayoutParams.FLAG_FULLSCREEN or
            WindowManager.LayoutParams.FLAG_SECURE or
            WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            win.attributes = win.attributes.apply {
                width = ViewGroup.LayoutParams.MATCH_PARENT
                height = ViewGroup.LayoutParams.MATCH_PARENT
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        } else {
            win.attributes = win.attributes.apply {
                width = ViewGroup.LayoutParams.MATCH_PARENT
                height = ViewGroup.LayoutParams.MATCH_PARENT
            }
        }
        win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        win.setBackgroundDrawable(ColorDrawable(android.graphics.Color.BLACK))
        win.statusBarColor = android.graphics.Color.TRANSPARENT
        win.navigationBarColor = android.graphics.Color.TRANSPARENT

        WindowCompat.setDecorFitsSystemWindows(win, false)

        val insets = WindowCompat.getInsetsController(win, win.decorView)
        insets.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insets.hide(WindowInsetsCompat.Type.systemBars())
    }
}

enum class VideoAspectMode(val displayName: String) {
    FIT("Fit (16:9)"),
    CROP("Crop / Zoom Fill"),
    STRETCH("Stretch / Fill")
}

fun applyAspectModeToWebView(webView: WebView?, mode: VideoAspectMode) {
    val jsMode = when (mode) {
        VideoAspectMode.CROP -> "CROP"
        VideoAspectMode.STRETCH -> "STRETCH"
        else -> "FIT"
    }
    val script = """
        (function() {
            var mode = '$jsMode';
            var elems = document.querySelectorAll('video, iframe, embed, object, .player-wrap video');
            elems.forEach(function(v) {
                if (mode === 'CROP') {
                    v.style.setProperty('object-fit', 'cover', 'important');
                    v.style.setProperty('width', '100%', 'important');
                    v.style.setProperty('height', '100%', 'important');
                    v.style.setProperty('transform', 'scale(1.02)', 'important');
                } else if (mode === 'STRETCH') {
                    v.style.setProperty('object-fit', 'fill', 'important');
                    v.style.setProperty('width', '100vw', 'important');
                    v.style.setProperty('height', '100vh', 'important');
                    v.style.setProperty('transform', 'none', 'important');
                } else {
                    v.style.setProperty('object-fit', 'contain', 'important');
                    v.style.setProperty('width', '100%', 'important');
                    v.style.setProperty('height', '100%', 'important');
                    v.style.setProperty('transform', 'none', 'important');
                }
            });
        })();
    """.trimIndent()
    webView?.evaluateJavascript(script, null)
}

/**
 * Universal In-App Course Episode Video Player
 * Supports: YouTube, Vimeo, Bunny CDN/Stream, HLS (.m3u8), MP4, Direct Videos, Google Drive, Telegram.
 * Guarantees in-app playback without opening external browsers, properly destroys previous player on episode change,
 * provides custom in-app overlay controls, fullscreen landscape, autoplay, and WebChromeClient integration.
 */
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppCourseVideoPlayer(
    videoUrl: String,
    episodeTitle: String = "",
    hasPrevEpisode: Boolean = false,
    hasNextEpisode: Boolean = false,
    onPrevEpisode: (() -> Unit)? = null,
    onNextEpisode: (() -> Unit)? = null,
    onEpisodeCompleted: (() -> Unit)? = null,
    episodeIndexText: String = "",
    initialPositionSec: Long = 0L,
    onPlaybackPositionUpdate: ((Long) -> Unit)? = null,
    onIsPlayingChanged: ((Boolean) -> Unit)? = null,
    onWebViewCreated: ((WebView) -> Unit)? = null,
    existingWebView: WebView? = null,
    isPreservedForFloating: () -> Boolean = { false },
    fillMaxContainer: Boolean = false,
    // false = homepage featured video: episode wale hi controls (play/pause, 10s seek,
    // long-press 2x, seek bar) lekin PiP bilkul nahi — na JS bridge, na floating preserve,
    // na background/resume par auto-play. Default true par episode behavior unchanged hai.
    allowPictureInPicture: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cleanUrl = remember(videoUrl) { videoUrl.trim() }
    // Rumble / Dailymotion / Vimeo / Bunny / Drive jaise iframe players ke apne
    // native controls hote hain. In par custom Compose overlay lagane se saare
    // tap overlay kha jata hai aur play/pause kaam nahi karta, isliye inke liye
    // overlay bypass karke tap seedha WebView/player tak jane dete hain.
    val isNativeIframePlayer = remember(cleanUrl) {
        val t = detectVideoType(cleanUrl)
        t == DetectedVideoType.VIMEO || t == DetectedVideoType.BUNNY_EMBED ||
        cleanUrl.contains("streamable.com", true) ||
        cleanUrl.contains("facebook.com", true) || cleanUrl.contains("fb.watch", true) ||
        cleanUrl.contains("twitch.tv", true) || cleanUrl.contains("loom.com", true) ||
        cleanUrl.contains("wistia.com", true) || cleanUrl.contains("wistia.net", true) ||
        ((cleanUrl.startsWith("http://", true) || cleanUrl.startsWith("https://", true) ||
          cleanUrl.contains("<iframe", true)) &&
         t == DetectedVideoType.DIRECT_HTML5 &&
         !cleanUrl.contains(Regex("\\.(mp4|webm|mov|m4v)(\\?|$)", RegexOption.IGNORE_CASE)))
    }

    var isLoading by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(false) }

    var isPlaying by remember { mutableStateOf(true) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }

    // Dynamic qualities fetched from video player
    var availableQualities by remember { mutableStateOf<List<VideoQualityOption>>(DEFAULT_FALLBACK_QUALITIES) }
    var selectedQualityCode by remember { mutableStateOf("auto") }
    var selectedQualityLabel by remember { mutableStateOf("Auto") }



    // Settings Bottom Sheets
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showQualitySheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }

    // Progress Bar and Scrubber states
    var currentPositionSec by remember { mutableFloatStateOf(initialPositionSec.toFloat()) }
    var totalDurationSec by remember { mutableFloatStateOf(0f) }
    var isUserDraggingSlider by remember { mutableStateOf(false) }
    var sliderTempPosition by remember { mutableFloatStateOf(0f) }

    // Fullscreen State
    var isFullscreen by remember { mutableStateOf(false) }
    var is2xBoosting by remember { mutableStateOf(false) }

    // Video Aspect Ratio Mode (FIT = 16:9 default, CROP = Zoom Fill, STRETCH = Force Fill)
    var currentAspectMode by remember { mutableStateOf(VideoAspectMode.FIT) }
    var aspectToastText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(aspectToastText) {
        if (aspectToastText != null) {
            kotlinx.coroutines.delay(1400)
            aspectToastText = null
        }
    }

    // Custom view for WebChromeClient video fullscreen
    var customView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    // Controls visibility & auto-fade timer
    var showControls by remember { mutableStateOf(true) }
    var userActivityKey by remember { mutableIntStateOf(0) }

    // Double Tap Rewind/Forward states (Left = -10s, Right = +10s)
    var doubleTapSide by remember { mutableStateOf<String?>(null) }
    var doubleTapSeconds by remember { mutableIntStateOf(10) }
    var lastDoubleTapTime by remember { mutableStateOf(0L) }
    var doubleTapAnimKey by remember { mutableIntStateOf(0) }

    var lastSavedPositionSec by remember { mutableFloatStateOf(0f) }

    // Maintain sticky immersive mode during fullscreen whenever controls show or fade
    LaunchedEffect(isFullscreen, showControls) {
        if (isFullscreen) {
            val activity = context.findActivity()
            applyImmersiveSticky(activity?.window)
        }
    }

    // Fullscreen toggle handler: only rotate when entering fullscreen, lock to portrait when exiting
    fun toggleFullscreen() {
        val willBeFullscreen = !isFullscreen
        isFullscreen = willBeFullscreen
        showControls = true
        userActivityKey++

        val activity = context.findActivity()
        if (activity != null) {
            if (willBeFullscreen) {
                (activity as? com.example.MainActivity)?.hideSystemBars()
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                (activity as? com.example.MainActivity)?.showSystemBars()
            }
        }
    }

    var isHtmlLoaded by remember { mutableStateOf(existingWebView != null) }
    var activeLoadedUrl by remember { mutableStateOf(if (existingWebView != null) cleanUrl else "") }

    val webView = remember {
        (existingWebView ?: WebView(context)).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            // Enable Cookies & Third-Party Cookies required for video embeds
            try {
                val cookieManager = android.webkit.CookieManager.getInstance()
                cookieManager.setAcceptCookie(true)
                cookieManager.setAcceptThirdPartyCookies(this, true)
            } catch (_: Exception) {}

            // WebView settings as requested
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                allowFileAccess = false
                allowContentAccess = false
                loadWithOverviewMode = true
                useWideViewPort = true
                setSupportMultipleWindows(false)
                javaScriptCanOpenWindowsAutomatically = false
                databaseEnabled = true
                cacheMode = WebSettings.LOAD_DEFAULT

                // Fix video user agent
                val defaultUa = userAgentString ?: ""
                userAgentString = if (defaultUa.isNotEmpty()) {
                    defaultUa.replace("; wv", "").replace("Version/4.0 ", "")
                } else {
                    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
                }
            }
            setBackgroundColor(android.graphics.Color.BLACK)

            isLongClickable = false
            setOnLongClickListener { true }
            isHapticFeedbackEnabled = false

            val mainActivity = context.findActivity() as? com.example.MainActivity
            val compActivity = context.findActivity() as? androidx.activity.ComponentActivity
            if (compActivity != null) {
                addJavascriptInterface(com.example.AndroidBackBridge(compActivity), "AndroidBack")
                if (allowPictureInPicture) {
                    addJavascriptInterface(com.example.AndroidPiPBridge(compActivity), "AndroidPiP")
                } else {
                    // Featured video: PiP bridge hi nahi, page/embed JS se bhi PiP trigger nahi hoga
                    try { removeJavascriptInterface("AndroidPiP") } catch (_: Exception) {}
                }
            }

            // WebChromeClient configured for native fullscreen, autoplay, and progress callbacks
            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                    if (customView != null) { onHideCustomView(); return }
                    customView = view
                    customViewCallback = callback
                    val decor = mainActivity?.window?.decorView as? android.widget.FrameLayout
                    decor?.addView(view, android.widget.FrameLayout.LayoutParams(android.widget.FrameLayout.LayoutParams.MATCH_PARENT, android.widget.FrameLayout.LayoutParams.MATCH_PARENT))
                    mainActivity?.hideSystemBars()
                    mainActivity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    visibility = View.GONE
                    isFullscreen = true
                }

                override fun onHideCustomView() {
                    if (customView == null) return
                    val decor = mainActivity?.window?.decorView as? android.widget.FrameLayout
                    decor?.removeView(customView)
                    customView = null
                    visibility = View.VISIBLE
                    customViewCallback?.onCustomViewHidden()
                    customViewCallback = null
                    mainActivity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    mainActivity?.showSystemBars()
                    isFullscreen = false
                }

                override fun onPermissionRequest(request: PermissionRequest?) {
                    request?.grant(request.resources)
                }

                override fun getDefaultVideoPoster(): Bitmap? {
                    val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(android.graphics.Color.BLACK)
                    return bitmap
                }
            }

            // WebViewClient: NEVER open video links in external browser; stream 100% inside app!
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    isLoading = true
                }
                override fun onPageFinished(view: WebView?, url: String?) {
                    isLoading = false
                    isHtmlLoaded = true
                }
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    // Platform page/browse/share par kabhi mat jao — sirf embed/stream andar
                    val u = request?.url?.toString()?.lowercase() ?: return true
                    // Iframe/stream/CDN (subframe) hamesha allow - pehle wali
                    // allowlist Catbox/Rumble-CDN/DM-CDN/Drive ko block karke
                    // playback tod sakti thi. Sirf main-frame par platform
                    // browse/share page block karo, taaki user app se bahar
                    // platform me ghus na sake.
                    if (request?.isForMainFrame != true) return false
                    if (u.startsWith("about:") || u.startsWith("data:")) return false
                    val browsePage =
                        (u.contains("rumble.com") && !u.contains("/embed") && !u.contains("hls-vod")) ||
                        u.contains("dailymotion.com/video/") ||
                        u.contains("youtube.com/watch") || u.contains("youtu.be/") ||
                        u.contains("facebook.com") || u.contains("instagram.com") ||
                        u.contains("twitter.com") || u.contains("x.com/")
                    return browsePage
                }
                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                    return false
                }
                override fun onRenderProcessGone(view: WebView?, detail: android.webkit.RenderProcessGoneDetail?): Boolean {
                    val crashed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) detail?.didCrash() == true else false
                    android.util.Log.w("InAppPlayer", "WebView renderer process gone (crashed=$crashed)")
                    return true
                }
            }

            try {
                resumeTimers()
            } catch (_: Exception) {}
        }
    }

    // Reuse or create UniversalPlayerJsBridge attached directly to webView tag so recycling across PiP/Floating preserves bridge bindings in JS!
    val playerJsBridge = remember(webView) {
        val existingBridge = webView.getTag(0x7F020001) as? UniversalPlayerJsBridge
        existingBridge ?: UniversalPlayerJsBridge(
            onPlayStateCallback = {},
            onReadyCallback = {},
            onTimeUpdateCallback = { _, _ -> },
            onBufferingCallback = {}
        ).also { newBridge ->
            webView.setTag(0x7F020001, newBridge)
            webView.addJavascriptInterface(newBridge, "AndroidBridge")
        }
    }

    LaunchedEffect(playerJsBridge, onIsPlayingChanged, onEpisodeCompleted, onPlaybackPositionUpdate) {
        playerJsBridge.onPlayStateCallback = { playing ->
            isPlaying = playing
            onIsPlayingChanged?.invoke(playing)
        }
        playerJsBridge.onReadyCallback = {
            isLoading = false
            isBuffering = false
        }
        playerJsBridge.onTimeUpdateCallback = { current, total ->
            if (!isUserDraggingSlider) {
                currentPositionSec = current
                if (total > 0f) totalDurationSec = total
            }
            onPlaybackPositionUpdate?.invoke(current.toLong())
        }
        playerJsBridge.onBufferingCallback = { buffering ->
            isBuffering = buffering
        }
        playerJsBridge.onVideoCompletedCallback = {
            isPlaying = false
            onEpisodeCompleted?.invoke()
        }
        playerJsBridge.onPositionSnapshotCallback = { current ->
            if (!isUserDraggingSlider) {
                currentPositionSec = current
            }
            onPlaybackPositionUpdate?.invoke(current.toLong())
        }
        playerJsBridge.onAvailableQualitiesCallback = { qualitiesJson ->
            try {
                val arr = org.json.JSONArray(qualitiesJson)
                val list = mutableListOf<VideoQualityOption>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val code = obj.optString("code", "")
                    val name = obj.optString("displayName", code)
                    val sz = obj.optString("size", "")
                    list.add(VideoQualityOption(code, name, sz))
                }
                if (list.isNotEmpty()) {
                    availableQualities = list
                }
            } catch (_: Exception) {}
        }
        playerJsBridge.onQualityChangeCallback = { quality ->
            selectedQualityLabel = quality
        }
    }

    LaunchedEffect(webView) {
        webView.addJavascriptInterface(
            AndroidFullscreenBridge(
                onEnter = {
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        if (!isFullscreen) toggleFullscreen()
                    }
                },
                onExit = {
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        if (isFullscreen) toggleFullscreen()
                    }
                }
            ),
            "AndroidFullscreen"
        )
        onWebViewCreated?.invoke(webView)
    }

    // Dynamic initialPositionSec sync if non-zero
    LaunchedEffect(initialPositionSec) {
        if (initialPositionSec > 0 && (currentPositionSec == 0f || currentPositionSec < initialPositionSec)) {
            currentPositionSec = initialPositionSec.toFloat()
        }
    }

    // Lifecycle ON_RESUME sync: when returning from PiP mode or bringing app back,
    // instantly resume WebView timers and synchronize current position with the video element!
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, webView) {
        val observer = LifecycleEventObserver { _, event ->
            if (!allowPictureInPicture &&
                (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP)
            ) {
                // Featured video (no PiP): app background / dusri jagah jaane par pause ho jaye,
                // PiP ya background audio me na chale.
                try {
                    webView.evaluateJavascript(
                        "if (typeof pauseVideo === 'function') pauseVideo(); var v = document.querySelector('video'); if (v) v.pause();",
                        null
                    )
                } catch (_: Exception) {}
                if (isPlaying) {
                    isPlaying = false
                    onIsPlayingChanged?.invoke(false)
                }
            }
            if (event == Lifecycle.Event.ON_RESUME) {
                try {
                    webView.resumeTimers()
                    webView.onResume()
                    webView.evaluateJavascript(
                        """
                        (function() {
                            try {
                                if (typeof window.exitMiniPlayer === 'function') window.exitMiniPlayer();
                                ${if (allowPictureInPicture) "if (typeof window.playVideo === 'function') window.playVideo(); else { var v = document.querySelector('video'); if (v && v.paused) v.play().catch(function(){}); }" else "/* Featured (no-PiP): resume par auto-play nahi, sirf position/state sync hoga */"}
                                if (typeof window.getPlaybackInfo === 'function') return window.getPlaybackInfo();
                                var v = (typeof currentVideoEl !== 'undefined' && currentVideoEl) ? currentVideoEl : document.querySelector('video');
                                if (v) return (v.currentTime || 0) + ',' + (v.duration || 0) + ',' + (v.paused ? 1 : 0) + ',' + (v.ended ? 1 : 0);
                                if (typeof window.lastYtCurrentTime !== 'undefined' && window.lastYtCurrentTime >= 0) {
                                    return (window.lastYtCurrentTime || 0) + ',' + (window.lastYtDuration || 0) + ',' + (window.lastYtPaused ? 1 : 0) + ',0';
                                }
                                return '-1,0,1,0';
                            } catch(e) { return '-1,0,1,0'; }
                        })();
                        """.trimIndent()
                    ) { res ->
                        if (res != null && res != "null") {
                            try {
                                val cleanStr = res.trim('"', ' ', '\'')
                                val parts = cleanStr.split(",")
                                if (parts.size >= 3) {
                                    val cur = parts[0].toFloatOrNull() ?: -1f
                                    val dur = parts[1].toFloatOrNull() ?: 0f
                                    val paused = parts[2] == "1"
                                    if (cur >= 0f) {
                                        currentPositionSec = cur
                                        onPlaybackPositionUpdate?.invoke(cur.toLong())
                                    }
                                    if (dur > 0f) totalDurationSec = dur
                                    if (!paused) isPlaying = true
                                }
                            } catch (_: Exception) {}
                        }
                    }
                } catch (_: Exception) {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Continuous Real-Time Timeline Scrubber Synchronization:
    // Periodically polls current playback time from HTML5 video element every 350ms.
    // Guarantees that whether in PiP, returning from PiP, backgrounding, or normal playback,
    // the progress slider timeline NEVER gets stuck and stays 100% in sync with the video!
    LaunchedEffect(webView, isUserDraggingSlider) {
        while (true) {
            delay(350)
            if (!isUserDraggingSlider) {
                webView.evaluateJavascript(
                    """
                    (function() {
                        try {
                            if (typeof window.getPlaybackInfo === 'function') return window.getPlaybackInfo();
                            var v = (typeof currentVideoEl !== 'undefined' && currentVideoEl) ? currentVideoEl : document.querySelector('video');
                            if (v) {
                                return (v.currentTime || 0) + ',' + (v.duration || 0) + ',' + (v.paused ? 1 : 0) + ',' + (v.ended ? 1 : 0);
                            }
                            if (typeof window.lastYtCurrentTime !== 'undefined' && window.lastYtCurrentTime >= 0) {
                                return (window.lastYtCurrentTime || 0) + ',' + (window.lastYtDuration || 0) + ',' + (window.lastYtPaused ? 1 : 0) + ',0';
                            }
                            return '-1,0,1,0';
                        } catch(e) { return '-1,0,1,0'; }
                    })();
                    """.trimIndent()
                ) { res ->
                    if (res != null && res != "null" && !isUserDraggingSlider) {
                        try {
                            val cleanStr = res.trim('"', ' ', '\'')
                            val parts = cleanStr.split(",")
                            if (parts.size >= 3) {
                                val cur = parts[0].toFloatOrNull() ?: -1f
                                val dur = parts[1].toFloatOrNull() ?: 0f
                                val paused = parts[2] == "1"
                                val ended = parts.getOrNull(3) == "1"

                                if (cur >= 0f) {
                                    currentPositionSec = cur
                                    onPlaybackPositionUpdate?.invoke(cur.toLong())
                                }
                                if (dur > 0f) {
                                    totalDurationSec = dur
                                }
                                if (ended) {
                                    isPlaying = false
                                    onEpisodeCompleted?.invoke()
                                } else {
                                    val actuallyPlaying = !paused
                                    if (isPlaying != actuallyPlaying) {
                                        isPlaying = actuallyPlaying
                                        onIsPlayingChanged?.invoke(actuallyPlaying)
                                    }
                                }
                            }
                        } catch (_: Exception) {}
                    }
                }
            }
        }
    }

    // Back handler: if in fullscreen, back exits fullscreen
    BackHandler(enabled = isFullscreen) {
        if (customView != null) {
            val activity = context.findActivity() as? com.example.MainActivity
            val decor = activity?.window?.decorView as? android.widget.FrameLayout
            decor?.removeView(customView)
            customView = null
            webView.visibility = View.VISIBLE
            customViewCallback?.onCustomViewHidden()
            customViewCallback = null
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            activity?.showSystemBars()
            isFullscreen = false
        } else {
            toggleFullscreen()
        }
    }

    // Auto-hide controls when playing
    LaunchedEffect(showControls, isPlaying, userActivityKey) {
        if (showControls && isPlaying) {
            delay(3500)
            showControls = false
        }
    }

    // Auto-hide double tap visual ripple after 750ms
    LaunchedEffect(doubleTapAnimKey) {
        if (doubleTapSide != null) {
            delay(750)
            doubleTapSide = null
            doubleTapSeconds = 10
        }
    }

    // Stop and properly destroy WebView on disposal unless preserved for PiP
    DisposableEffect(Unit) {
        onDispose {
            if (currentPositionSec > 0f) {
                onPlaybackPositionUpdate?.invoke(currentPositionSec.toLong())
            }
            // Featured (allowPictureInPicture=false) kabhi preserve nahi hota: dusre section
            // par jaane / scroll-out par neeche wala pause+destroy path hi chalega.
            val isPreserved = allowPictureInPicture && (isPreservedForFloating() || (webView.parent == null))
            if (isPreserved) {
                // DO NOT destroy webView! Just remove from parent so it can attach to Floating Mini Player seamlessly!
                (webView.parent as? ViewGroup)?.removeView(webView)
                try {
                    webView.post {
                        webView.resumeTimers()
                        webView.onResume()
                        webView.evaluateJavascript("if (typeof window.playVideo === 'function') window.playVideo(); else { var v = document.querySelector('video'); if (v) v.play().catch(function(){}); }", null)
                    }
                } catch (_: Exception) {}
            } else {
                try {
                    webView.evaluateJavascript("if (typeof cleanupCurrentPlayer === 'function') cleanupCurrentPlayer(); else if (typeof pauseVideo === 'function') pauseVideo();", null)
                    webView.stopLoading()
                    webView.loadUrl("about:blank")
                    webView.onPause()
                    webView.pauseTimers()
                    (webView.parent as? ViewGroup)?.removeView(webView)
                    webView.destroy()
                } catch (_: Exception) {}
            }

            val activity = context.findActivity()
            if (activity != null && isFullscreen) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                val win = activity.window
                if (win != null) {
                    val insets = WindowCompat.getInsetsController(win, win.decorView)
                    insets.show(WindowInsetsCompat.Type.systemBars())
                }
            }
        }
    }

    // Load initial Universal HTML or switch episode via window.playEpisode(url)
    LaunchedEffect(cleanUrl) {
        if (cleanUrl.isNotEmpty()) {
            if (isHtmlLoaded && activeLoadedUrl == cleanUrl) {
                // Returning from PiP mode: Video is already loaded and running seamlessly in this WebView!
                // Do NOT reload or restart to 0:00! Just resume timers and query exact playback time for timeline sync!
                try {
                    webView.resumeTimers()
                    webView.onResume()
                    webView.evaluateJavascript(
                        """
                        (function() {
                            try {
                                if (typeof window.exitMiniPlayer === 'function') window.exitMiniPlayer();
                                if (typeof window.playVideo === 'function') window.playVideo();
                                else { var v = document.querySelector('video'); if (v && v.paused) v.play().catch(function(){}); }
                                if (typeof window.getPlaybackInfo === 'function') return window.getPlaybackInfo();
                                var v = (typeof currentVideoEl !== 'undefined' && currentVideoEl) ? currentVideoEl : document.querySelector('video');
                                if (v) return (v.currentTime || 0) + ',' + (v.duration || 0);
                                if (typeof window.lastYtCurrentTime !== 'undefined') return (window.lastYtCurrentTime || 0) + ',' + (window.lastYtDuration || 0);
                                return '0,0';
                            } catch(e) { return '0,0'; }
                        })();
                        """.trimIndent()
                    ) { res ->
                        try {
                            val cleanStr = res?.trim('"', ' ', '\'') ?: ""
                            val parts = cleanStr.split(",")
                            val cur = parts.getOrNull(0)?.toFloatOrNull() ?: 0f
                            val dur = parts.getOrNull(1)?.toFloatOrNull() ?: 0f
                            if (cur > 0f) currentPositionSec = cur
                            if (dur > 0f) totalDurationSec = dur
                        } catch (_: Exception) {}
                    }
                } catch (_: Exception) {}
                isLoading = false
                isBuffering = false
                return@LaunchedEffect
            }

            isLoading = true
            isBuffering = false
            isPlaying = true
            currentPositionSec = initialPositionSec.toFloat()
            totalDurationSec = 0f

            try {
                webView.resumeTimers()
                webView.onResume()
            } catch (_: Exception) {}

            val escapedUrl = cleanUrl.replace("\\", "\\\\").replace("'", "\\'")
            if (isHtmlLoaded && activeLoadedUrl.isNotEmpty() && activeLoadedUrl != cleanUrl) {
                // Instant Episode Switch: window.playEpisode(url) cleanly terminates previous media and starts new episode
                activeLoadedUrl = cleanUrl
                webView.evaluateJavascript(
                    "if (typeof window.playEpisode === 'function') { window.playEpisode('$escapedUrl', ${initialPositionSec.toInt()}); 'OK'; } else { 'RELOAD'; }"
                ) { result ->
                    if (result == null || !result.contains("OK")) {
                        val netSpeed = getNetworkSpeedType(context)
                        val html = buildUniversalPlayerHtml(cleanUrl, initialPositionSec.toInt(), netSpeed)
                        webView.loadDataWithBaseURL("https://archive.org", html, "text/html", "UTF-8", null)
                    }
                }
            } else {
                // Initial load of Universal HTML Player
                activeLoadedUrl = cleanUrl
                val netSpeed = getNetworkSpeedType(context)
                val html = buildUniversalPlayerHtml(cleanUrl, initialPositionSec.toInt(), netSpeed)
                webView.loadDataWithBaseURL("https://archive.org", html, "text/html", "UTF-8", null)
            }

            // Safety timeout: dismiss loading spinner after 2.5s so user is never stuck loading
            delay(2500)
            isLoading = false
            isBuffering = false
        }
    }

    // Video Controls Overlay Composable
    @Composable
    fun VideoControlsOverlay(
        isLandscapeFullscreen: Boolean,
        onToggleFullscreenClick: () -> Unit
    ) {
        val maxDur = if (totalDurationSec > 0f) totalDurationSec else 100f
        val displayPos = if (isUserDraggingSlider) sliderTempPosition else currentPositionSec.coerceIn(0f, maxDur)

        if (isNativeIframePlayer) {
            // Sirf chhota fullscreen button corner me; baki poori screen ke tap
            // native player (Rumble/Dailymotion/Vimeo) ke controls ko milenge.
            Box(modifier = Modifier.fillMaxSize()) {
                if (isLoading || isBuffering) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .align(Alignment.TopCenter)
                            .padding(top = 6.dp)
                            .background(Color(0x99000000), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFFFF0000),
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
                IconButton(
                    onClick = { onToggleFullscreenClick() },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .testTag("video_fullscreen_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isLandscapeFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                        contentDescription = if (isLandscapeFullscreen) "Exit Fullscreen" else "Enter Fullscreen",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            return
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(cleanUrl, isLandscapeFullscreen) {
                    detectTapGestures(
                        onDoubleTap = { offset ->
                            val now = System.currentTimeMillis()
                            val isLeft = offset.x < size.width * 0.5f
                            val currentSide = if (isLeft) "LEFT" else "RIGHT"

                            if (doubleTapSide == currentSide && now - lastDoubleTapTime < 950L) {
                                doubleTapSeconds += 10
                            } else {
                                doubleTapSeconds = 10
                            }
                            doubleTapSide = currentSide
                            lastDoubleTapTime = now
                            doubleTapAnimKey++

                            if (isLeft) {
                                webView.evaluateJavascript("seekBy(-10);", null)
                            } else {
                                webView.evaluateJavascript("seekBy(10);", null)
                            }
                            userActivityKey++
                        },
                        onTap = {
                            showControls = !showControls
                            userActivityKey++
                            if (isFullscreen) {
                                val activity = context.findActivity()
                                applyImmersiveSticky(activity?.window)
                            }
                        },
                        onLongPress = {
                            is2xBoosting = true
                            webView.evaluateJavascript("if (typeof window.setSpeed === 'function') window.setSpeed(2.0); else if (typeof setPlaybackRate === 'function') setPlaybackRate(2.0); var v = document.querySelector('video'); if (v) { v.playbackRate = 2.0; v.defaultPlaybackRate = 2.0; }", null)
                        }
                    )
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        do {
                            val event = awaitPointerEvent()
                        } while (event.changes.any { it.pressed })
                        if (is2xBoosting) {
                            is2xBoosting = false
                            webView.evaluateJavascript("if (typeof window.setSpeed === 'function') window.setSpeed($playbackSpeed); else if (typeof setPlaybackRate === 'function') setPlaybackRate($playbackSpeed); var v = document.querySelector('video'); if (v) { v.playbackRate = $playbackSpeed; v.defaultPlaybackRate = $playbackSpeed; }", null)
                        }
                    }
                }
        ) {
            // 2.0X SPEEDING UP BOOST BADGE
            if (is2xBoosting) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, Color(0xFF38BDF8)),
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 28.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FastForward, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "2.0x Speeding Up",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            // DOUBLE-TAP ANIMATED VISUAL RIPPLE (LEFT SIDE - 10s Rewind)
            if (doubleTapSide == "LEFT") {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.42f)
                        .align(Alignment.CenterStart)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.32f), Color.Transparent)
                            ),
                            shape = RoundedCornerShape(topEndPercent = 50, bottomEndPercent = 50)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FastRewind,
                            contentDescription = "-10s",
                            tint = Color.White,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$doubleTapSeconds seconds",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // DOUBLE-TAP ANIMATED VISUAL RIPPLE (RIGHT SIDE - 10s Forward)
            if (doubleTapSide == "RIGHT") {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.42f)
                        .align(Alignment.CenterEnd)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.32f))
                            ),
                            shape = RoundedCornerShape(topStartPercent = 50, bottomStartPercent = 50)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FastForward,
                            contentDescription = "+10s",
                            tint = Color.White,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$doubleTapSeconds seconds",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // LOADING / BUFFERING SPINNER
            if (isLoading || isBuffering) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .align(Alignment.Center)
                        .background(Color(0x99000000), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFFFF0000),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            // CONTROLS OVERLAY (Fade In / Out)
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.42f))
                ) {
                    // TOP BAR: Collapse Arrow, Episode Title, Cast, CC, Settings Gear
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xCC000000), Color.Transparent)
                                )
                            )
                            .padding(
                                horizontal = if (isLandscapeFullscreen) 20.dp else 12.dp,
                                vertical = if (isLandscapeFullscreen) 12.dp else 8.dp
                            ),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (isLandscapeFullscreen) {
                                    onToggleFullscreenClick()
                                } else {
                                    showControls = false
                                }
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = if (isLandscapeFullscreen) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isLandscapeFullscreen) "Exit Fullscreen" else "Collapse",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        if (episodeTitle.isNotEmpty()) {
                            Text(
                                text = if (isLandscapeFullscreen && episodeIndexText.isNotEmpty()) "$episodeIndexText • $episodeTitle" else episodeTitle,
                                color = Color.White,
                                fontSize = if (isLandscapeFullscreen) 15.sp else 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isLandscapeFullscreen && selectedQualityLabel.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color.White.copy(alpha = 0.2f),
                                    modifier = Modifier
                                        .clickable {
                                            userActivityKey++
                                            webView.evaluateJavascript("if (typeof updateQualities === 'function') updateQualities();", null)
                                            showSettingsSheet = true
                                        }
                                        .padding(end = 8.dp)
                                ) {
                                    Text(
                                        text = selectedQualityLabel,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    userActivityKey++
                                    webView.evaluateJavascript("if (typeof updateQualities === 'function') updateQualities();", null)
                                    showSettingsSheet = true
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("video_settings_button")
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                        }
                    }

                    // CENTER PLAYBACK CONTROLS (Previous / Play-Pause / Next)
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (isLandscapeFullscreen) 64.dp else 28.dp)
                    ) {
                        IconButton(
                            onClick = {
                                userActivityKey++
                                if (onPrevEpisode != null && hasPrevEpisode) {
                                    onPrevEpisode()
                                } else {
                                    webView.evaluateJavascript("seekBy(-10);", null)
                                }
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                        ) {
                            Icon(
                                imageVector = if (onPrevEpisode != null) Icons.Default.SkipPrevious else Icons.Default.FastRewind,
                                contentDescription = "Previous",
                                tint = if (onPrevEpisode == null || hasPrevEpisode) Color.White else Color(0x66FFFFFF),
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.58f))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    userActivityKey++
                                    if (isPlaying) {
                                        isPlaying = false
                                        webView.evaluateJavascript("if (typeof pauseVideo === 'function') pauseVideo(); else togglePlayPause();", null)
                                    } else {
                                        isPlaying = true
                                        webView.evaluateJavascript("if (typeof playVideo === 'function') playVideo(); else togglePlayPause();", null)
                                    }
                                }
                                .testTag("universal_center_play_pause_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = Color.White,
                                modifier = Modifier.size(if (isPlaying) 34.dp else 40.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                userActivityKey++
                                if (onNextEpisode != null && hasNextEpisode) {
                                    onNextEpisode()
                                } else {
                                    webView.evaluateJavascript("seekBy(10);", null)
                                }
                            },
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                        ) {
                            Icon(
                                imageVector = if (onNextEpisode != null) Icons.Default.SkipNext else Icons.Default.FastForward,
                                contentDescription = "Next",
                                tint = if (onNextEpisode == null || hasNextEpisode) Color.White else Color(0x66FFFFFF),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    // BOTTOM BAR: Time Badge (Left), Fullscreen Toggle Button (Right), Scrub Slider
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xCC000000))
                                )
                            )
                            .padding(horizontal = if (isLandscapeFullscreen) 12.dp else 0.dp)
                            .padding(bottom = if (isLandscapeFullscreen) 8.dp else 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${formatSeconds(displayPos.toInt())} / ${formatSeconds(totalDurationSec.toInt())}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        userActivityKey++
                                        currentAspectMode = when (currentAspectMode) {
                                            VideoAspectMode.FIT -> VideoAspectMode.CROP
                                            VideoAspectMode.CROP -> VideoAspectMode.STRETCH
                                            VideoAspectMode.STRETCH -> VideoAspectMode.FIT
                                        }
                                        aspectToastText = currentAspectMode.displayName
                                        applyAspectModeToWebView(webView, currentAspectMode)
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("video_aspect_ratio_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AspectRatio,
                                        contentDescription = "Aspect Ratio: ${currentAspectMode.displayName}",
                                        tint = if (currentAspectMode == VideoAspectMode.FIT) Color.White else Color(0xFF38BDF8),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                IconButton(
                                    onClick = { onToggleFullscreenClick() },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("video_fullscreen_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (isLandscapeFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                                        contentDescription = if (isLandscapeFullscreen) "Exit Fullscreen" else "Enter Fullscreen",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        Slider(
                            value = displayPos,
                            onValueChange = {
                                isUserDraggingSlider = true
                                sliderTempPosition = it
                                userActivityKey++
                            },
                            onValueChangeFinished = {
                                isUserDraggingSlider = false
                                currentPositionSec = sliderTempPosition
                                webView.evaluateJavascript("seekTo(${sliderTempPosition.toInt()});", null)
                                onPlaybackPositionUpdate?.invoke(sliderTempPosition.toLong())
                                userActivityKey++
                            },
                            valueRange = 0f..maxDur,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFF0000),
                                activeTrackColor = Color(0xFFFF0000),
                                inactiveTrackColor = Color.White.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .padding(horizontal = 6.dp)
                                .testTag("universal_red_scrubber_slider")
                        )
                    }
                }
            }
        }
    }

    // 1. CONTAINER (16:9 for Courses, Full container centered for Highlights/Reels)
    if (fillMaxContainer) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (cleanUrl.isEmpty()) {
                Text("No Video URL Available", color = Color(0xFFAAAAAA), fontSize = 13.sp)
            } else if (!isFullscreen) {
                if (customView != null) {
                    AndroidView(
                        factory = {
                            (customView?.parent as? ViewGroup)?.removeView(customView)
                            customView ?: webView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AndroidView(
                        factory = {
                            (webView.parent as? ViewGroup)?.removeView(webView)
                            webView
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Render In-App Overlay Controls
                    VideoControlsOverlay(
                        isLandscapeFullscreen = false,
                        onToggleFullscreenClick = { toggleFullscreen() }
                    )
                }
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                if (cleanUrl.isEmpty()) {
                    Text("No Video URL Available", color = Color(0xFFAAAAAA), fontSize = 13.sp)
                } else if (!isFullscreen) {
                    if (customView != null) {
                        AndroidView(
                            factory = {
                                (customView?.parent as? ViewGroup)?.removeView(customView)
                                customView ?: webView
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        AndroidView(
                            factory = {
                                (webView.parent as? ViewGroup)?.removeView(webView)
                                webView
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Render In-App Overlay Controls
                        VideoControlsOverlay(
                            isLandscapeFullscreen = false,
                            onToggleFullscreenClick = { toggleFullscreen() }
                        )
                    }
                }
            }
        }
    }

    // 2. FULLSCREEN HORIZONTAL LANDSCAPE OVERLAY (100% Edge-to-Edge Physical Fullscreen)
    val activity = context.findActivity()
    val decorView = activity?.window?.decorView as? ViewGroup

    DisposableEffect(isFullscreen) {
        if (isFullscreen && activity != null && decorView != null) {
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            (activity as? com.example.MainActivity)?.hideSystemBars()
            applyImmersiveSticky(activity.window)

            val fullscreenView = androidx.compose.ui.platform.ComposeView(activity).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setContent {
                    com.example.ui.theme.MyApplicationTheme {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black)
                        ) {
                            BackHandler(enabled = true) {
                                toggleFullscreen()
                            }

                            if (customView != null) {
                                AndroidView(
                                    factory = {
                                        (customView?.parent as? ViewGroup)?.removeView(customView)
                                        customView ?: webView
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                AndroidView(
                                    factory = {
                                        (webView.parent as? ViewGroup)?.removeView(webView)
                                        webView
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )

                                // Render In-App Overlay Controls
                                VideoControlsOverlay(
                                    isLandscapeFullscreen = true,
                                    onToggleFullscreenClick = { toggleFullscreen() }
                                )
                            }

                            // In-Fullscreen Settings / Quality / Speed Overlay
                            if (showSettingsSheet || showQualitySheet || showSpeedSheet) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.7f))
                                        .clickable {
                                            showSettingsSheet = false
                                            showQualitySheet = false
                                            showSpeedSheet = false
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(0xFF1E293B),
                                        tonalElevation = 8.dp,
                                        modifier = Modifier
                                            .width(340.dp)
                                            .clickable(enabled = false) {}
                                    ) {
                                        Column(modifier = Modifier.padding(20.dp)) {
                                            if (showQualitySheet) {
                                                Text("Select Video Quality", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                                Spacer(modifier = Modifier.height(12.dp))
                                                LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                                                    items(availableQualities) { qOpt ->
                                                        val isSelected = selectedQualityCode.equals(qOpt.code, ignoreCase = true)
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(if (isSelected) Color(0xFF334155) else Color.Transparent)
                                                                .clickable {
                                                                    selectedQualityCode = qOpt.code
                                                                    selectedQualityLabel = qOpt.displayName
                                                                    webView.evaluateJavascript("setQuality('${qOpt.code}');", null)
                                                                    showQualitySheet = false
                                                                }
                                                                .padding(vertical = 10.dp, horizontal = 12.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(qOpt.displayName, color = if (isSelected) Color(0xFF38BDF8) else Color.White, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                                            if (isSelected) {
                                                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            } else if (showSpeedSheet) {
                                                Text("Playback Speed", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                                Spacer(modifier = Modifier.height(12.dp))
                                                val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
                                                speeds.forEach { spd ->
                                                    val isSelected = kotlin.math.abs(playbackSpeed - spd) < 0.05f
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (isSelected) Color(0xFF334155) else Color.Transparent)
                                                            .clickable {
                                                                playbackSpeed = spd
                                                                webView.evaluateJavascript("setSpeed($spd);", null)
                                                                showSpeedSheet = false
                                                            }
                                                            .padding(vertical = 10.dp, horizontal = 12.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(if (spd == 1.0f) "Normal" else "${spd}x", color = if (isSelected) Color(0xFF38BDF8) else Color.White, fontSize = 14.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                                        if (isSelected) {
                                                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(18.dp))
                                                        }
                                                    }
                                                }
                                            } else {
                                                Text("Video Settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                                Spacer(modifier = Modifier.height(14.dp))
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { showSettingsSheet = false; showQualitySheet = true }
                                                        .padding(vertical = 12.dp, horizontal = 8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("Quality", color = Color.White, fontSize = 14.sp)
                                                    Text(selectedQualityLabel, color = Color(0xFF94A3B8), fontSize = 13.sp)
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .clickable { showSettingsSheet = false; showSpeedSheet = true }
                                                        .padding(vertical = 12.dp, horizontal = 8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text("Playback Speed", color = Color.White, fontSize = 14.sp)
                                                    Text(if (playbackSpeed == 1.0f) "Normal" else "${playbackSpeed}x", color = Color(0xFF94A3B8), fontSize = 13.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            decorView.addView(fullscreenView)

            onDispose {
                decorView.removeView(fullscreenView)
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                (activity as? com.example.MainActivity)?.showSystemBars()
            }
        } else {
            onDispose { }
        }
    }

    // 3. SETTINGS BOTTOM SHEET (Portrait mode only)
    if (!isFullscreen && showSettingsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = sheetState,
            containerColor = AppColors.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 12.dp)
                        .width(42.dp)
                        .height(4.dp)
                        .background(if (AppColors.isDark) Color(0xFF475569) else Color(0xFFCBD5E1), RoundedCornerShape(2.dp))
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                // Row 1: Quality
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showSettingsSheet = false
                            showQualitySheet = true
                        }
                        .padding(vertical = 14.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = null,
                        tint = AppColors.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Quality",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = selectedQualityLabel,
                        fontSize = 13.sp,
                        color = AppColors.textSecondary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = AppColors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Row 2: Playback speed
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showSettingsSheet = false
                            showSpeedSheet = true
                        }
                        .padding(vertical = 14.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = AppColors.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Playback speed",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (playbackSpeed == 1.0f) "1x" else "${playbackSpeed}x",
                        fontSize = 13.sp,
                        color = AppColors.textSecondary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = AppColors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // 4. QUALITY OPTIONS BOTTOM SHEET (Portrait mode only)
    if (!isFullscreen && showQualitySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { showQualitySheet = false },
            sheetState = sheetState,
            containerColor = AppColors.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 12.dp)
                        .width(42.dp)
                        .height(4.dp)
                        .background(if (AppColors.isDark) Color(0xFF475569) else Color(0xFFCBD5E1), RoundedCornerShape(2.dp))
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Quality for current video  •  $selectedQualityLabel",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.textPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))

                availableQualities.forEach { qOpt ->
                    val isSelected = selectedQualityCode.equals(qOpt.code, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                selectedQualityCode = qOpt.code
                                selectedQualityLabel = qOpt.displayName
                                showQualitySheet = false
                                webView.evaluateJavascript("setQuality('${qOpt.code}');", null)
                            }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (qOpt.size.isNotBlank()) "${qOpt.displayName} (${qOpt.size})" else qOpt.displayName,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) BrandPrimary else AppColors.textPrimary
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = BrandPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // 5. PLAYBACK SPEED BOTTOM SHEET (Portrait mode only)
    if (!isFullscreen && showSpeedSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val presetSpeeds = listOf(
            0.5f to "0.5x",
            0.75f to "0.75x",
            1.0f to "Normal",
            1.25f to "1.25x",
            1.5f to "1.5x",
            2.0f to "2x"
        )

        ModalBottomSheet(
            onDismissRequest = { showSpeedSheet = false },
            sheetState = sheetState,
            containerColor = AppColors.surface,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 12.dp)
                        .width(42.dp)
                        .height(4.dp)
                        .background(if (AppColors.isDark) Color(0xFF475569) else Color(0xFFCBD5E1), RoundedCornerShape(2.dp))
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Playback speed  •  ${if (playbackSpeed == 1.0f) "Normal" else "${playbackSpeed}x"}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.textPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))

                presetSpeeds.forEach { (speedVal, label) ->
                    val isSel = kotlin.math.abs(playbackSpeed - speedVal) < 0.05f
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                playbackSpeed = speedVal
                                showSpeedSheet = false
                                webView.evaluateJavascript("setSpeed($speedVal);", null)
                            }
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            fontSize = 15.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSel) BrandPrimary else AppColors.textPrimary
                        )
                        if (isSel) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = BrandPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Generates the clean HTML player corresponding to the detected video type.
 */
fun generateUniversalPlayerHtml(cleanUrl: String, type: DetectedVideoType = DetectedVideoType.DIRECT_HTML5, startSeconds: Int = 0, networkSpeedHint: String = "4g"): String {
    return buildUniversalPlayerHtml(cleanUrl, startSeconds, networkSpeedHint)
}

/**
 * Universal Multi-Format Video Player HTML
 * Handles:
 * 1. YouTube (youtube.com, youtu.be, shorts)
 * 2. Archive.org (details, download, embed, metadata) - real resolution (height), quality selector, network auto-select
 * 3. Direct MP4/WebM/OGV
 * 4. HLS streams (.m3u8 with hls.js)
 * 5. Vimeo
 * Also supports dynamic episode switching via window.playEpisode(url), clean resource disposal,
 * and seamless bidirectional communication with Android Compose controls.
 */
fun buildUniversalPlayerHtml(
    initialUrl: String,
    startSeconds: Int = 0,
    networkSpeedHint: String = "4g"
): String {
    val cleanInitial = initialUrl.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"")
    return """
    <!DOCTYPE html>
    <html lang="hi">
    <head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <title>Universal Video Player</title>
    <!-- HLS support for m3u8 streams -->
    <script src="https://cdn.jsdelivr.net/npm/hls.js@1.5.13/dist/hls.min.js"></script>
    <style>
      * { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
      html, body {
        width: 100%; height: 100%; margin: 0; padding: 0;
        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
        background: #000; color: #fff;
        overflow: hidden;
      }

      .player-wrap {
        position: relative; width: 100%; height: 100%; background: #000;
        overflow: hidden;
      }
      .player-wrap video,
      .player-wrap iframe {
        width: 100%; height: 100%; display: block; border: 0; background: #000;
        object-fit: contain;
      }

      .loading-bar {
        position: absolute; top: 12px; left: 50%; transform: translateX(-50%); z-index: 20;
        display: none; padding: 6px 16px; border-radius: 20px;
        background: rgba(30, 41, 59, 0.9); color: #94a3b8;
        font-size: 12px; text-align: center; pointer-events: none;
      }
      .loading-bar.show { display: block; }

      .error-box {
        position: absolute; bottom: 12px; left: 16px; right: 16px; z-index: 30;
        display: none; background: rgba(69, 10, 10, 0.95); color: #fca5a5;
        padding: 10px 14px; font-size: 12px; border-radius: 10px;
      }
      .error-box.show { display: block; }

      /* Issue 7: Hide Cast and Caption buttons completely from playback controls */
      video::-internal-media-controls-cast-button,
      video::-webkit-media-controls-remote-playback-button,
      video::-webkit-media-controls-closed-captions-button,
      video::-webkit-media-controls-subtitles-button,
      video::cue {
        display: none !important;
        opacity: 0 !important;
        visibility: hidden !important;
      }

      @media (orientation: landscape) {
        .player-wrap video,
        .player-wrap iframe {
          width: 100vw;
          height: 100vh;
          object-fit: cover;
        }
      }

      video:fullscreen,
      video:-webkit-full-screen {
        width: 100vw !important;
        height: 100vh !important;
        object-fit: cover !important;
        background: #000 !important;
      }

      /* Issue 6: Floating Mini Player Overlay */
      .mini-player-overlay {
        position: fixed;
        width: 170px;
        height: 96px;
        border-radius: 12px;
        box-shadow: 0 10px 28px rgba(0, 0, 0, 0.85);
        z-index: 99999;
        overflow: hidden;
        background: #000;
        cursor: grab;
        touch-action: none;
        display: none;
        border: 1.5px solid rgba(255, 255, 255, 0.2);
      }
      .mini-player-overlay.active {
        display: block;
      }
      .mini-controls {
        position: absolute;
        top: 0; left: 0; right: 0;
        display: flex; justify-content: space-between;
        padding: 5px 6px;
        background: linear-gradient(to bottom, rgba(0,0,0,0.75), transparent);
        z-index: 100000;
        pointer-events: auto;
      }
      .mini-btn {
        width: 26px; height: 26px; border-radius: 50%;
        background: rgba(0, 0, 0, 0.65); color: #fff;
        border: 1px solid rgba(255, 255, 255, 0.25);
        display: flex; align-items: center; justify-content: center;
        cursor: pointer; font-size: 13px; font-weight: bold;
      }
    </style>
    </head>
    <body>

    <div class="player-wrap" id="playerWrap">
      <div style="display:flex;align-items:center;justify-content:center;height:100%;color:#888;font-size:13px;">
        Loading...
      </div>
    </div>

    <div class="mini-player-overlay" id="miniOverlay">
      <div class="mini-controls">
        <div class="mini-btn" id="miniPlayBtn" onclick="togglePlayPause(event)">⏸</div>
        <div class="mini-btn" id="miniCloseBtn" onclick="closeMiniPlayer(event)">✕</div>
      </div>
    </div>

    <div class="loading-bar" id="loadingBar">⚙️ Loading...</div>
    <div class="error-box" id="errBox"></div>

    <script>
    // Universal Player State
    var currentVideoEl = null;
    var currentHls = null;
    var currentIframe = null;
    var ytPlayer = null;
    var qualities = [];
    var currentQualityIndex = 0;
    var savedCurrentTime = 0;
    var activeVideoType = "unknown";
    var networkSpeedHint = "$networkSpeedHint";

    /* ==========================================================
       1. URL TYPE DETECTOR
       ========================================================== */
    function detectVideoType(url) {
      if (!url) return "unknown";
      var u = String(url).toLowerCase().trim();

      // YouTube
      if (
        u.includes("youtube.com") ||
        u.includes("youtu.be") ||
        /^[A-Za-z0-9_-]{11}${'$'}/.test(url.trim())
      ) {
        return "youtube";
      }

      // Archive.org
      if (
        u.includes("archive.org/details/") ||
        u.includes("archive.org/download/") ||
        u.includes("archive.org/embed/") ||
        u.includes("archive.org/metadata/") ||
        u.includes(".us.archive.org/")
      ) {
        return "archive";
      }

      // HLS
      if (u.includes(".m3u8")) return "hls";

      // Direct video (Catbox direct file bhi app player me)
      if (u.includes("catbox.moe")) return "mp4";
      if (u.match(/\.(mp4|webm|ogg|ogv|mov|m4v|mkv)(\?|${'$'})/)) return "mp4";

      // Vimeo
      if (u.includes("vimeo.com")) return "vimeo";

      // Generic iframe embeds (Bunny, Drive, etc.)
      if (
        u.includes("iframe.mediadelivery.net") ||
        u.includes("player.twitch.tv") ||
        u.includes("streamable.com/e/") ||
        u.includes("drive.google.com") ||
        u.includes("rumble.com") ||
        u.includes("dailymotion.com") ||
        u.includes("dai.ly/")
      ) {
        return "iframe";
      }

      // Koi bhi platform/page/embed link: external browser ki jagah in-app iframe fallback
      if (u.startsWith("http://") || u.startsWith("https://") || u.includes("<iframe")) return "iframe";
      return "mp4";
    }

    /* ==========================================================
       2. YouTube ID EXTRACT
       ========================================================== */
    function getYouTubeId(url) {
      if (!url) return null;
      var patterns = [
        /(?:youtube\.com\/watch\?v=|youtube\.com\/watch\?.+&v=)([A-Za-z0-9_-]{11})/,
        /youtu\.be\/([A-Za-z0-9_-]{11})/,
        /youtube\.com\/embed\/([A-Za-z0-9_-]{11})/,
        /youtube\.com\/shorts\/([A-Za-z0-9_-]{11})/,
        /youtube\.com\/v\/([A-Za-z0-9_-]{11})/,
        /^([A-Za-z0-9_-]{11})${'$'}/
      ];
      for (var i = 0; i < patterns.length; i++) {
        var m = String(url).match(patterns[i]);
        if (m) return m[1];
      }
      return null;
    }

    /* ==========================================================
       3. ARCHIVE.ORG — Item ID extract
       ========================================================== */
    function extractArchiveId(url) {
      if (!url) return null;
      var str = String(url).trim();
      var m = str.match(/archive\.org\/(?:details|download|embed|metadata)\/([^\/\?\s#]+)/);
      if (m) return m[1];
      m = str.match(/(?:ia[0-9]+\.us\.archive\.org\/(?:\d+\/)?items\/|\/items\/)([^\/\?\s#]+)/);
      if (m) return m[1];
      if (/^[A-Za-z0-9._-]+${'$'}/.test(str)) return str;
      return null;
    }

    /* ==========================================================
       4. ARCHIVE.ORG — Real quality from height (metadata)
       ========================================================== */
    function getArchiveQuality(file) {
      var h = parseInt(file.height) || 0;
      if (h > 0) {
        if (h >= 2000) return { label: "4K",    rank: 1 };
        if (h >= 1400) return { label: "1440p", rank: 2 };
        if (h >= 1000) return { label: "1080p", rank: 3 };
        if (h >= 700)  return { label: "720p",  rank: 4 };
        if (h >= 460)  return { label: "480p",  rank: 5 };
        if (h >= 340)  return { label: "360p",  rank: 6 };
        if (h >= 220)  return { label: "240p",  rank: 7 };
        return { label: h + "p", rank: 8 };
      }

      // Fallback
      var fmt = (file.format || "").toLowerCase();
      var name = (file.name || "").toLowerCase();
      if (fmt.includes("h.264") || name.includes("h264")) return { label: "720p", rank: 4 };
      if (fmt.includes("mpeg4")) return { label: "480p", rank: 5 };
      if (fmt.includes("512kb")) return { label: "360p", rank: 6 };
      if (fmt.includes("256kb")) return { label: "240p", rank: 7 };
      return { label: "Video", rank: 9 };
    }

    /* ==========================================================
       5. ARCHIVE.ORG — Fetch all qualities from metadata with 3.5s timeout
       ========================================================== */
    async function getArchiveQualities(itemId) {
      var controller = new AbortController();
      var timer = setTimeout(function() { controller.abort(); }, 3500);
      try {
        var res = await fetch("https://archive.org/metadata/" + encodeURIComponent(itemId), {
          signal: controller.signal
        });
        clearTimeout(timer);
        if (!res.ok) throw new Error("Archive metadata status " + res.status);
        var data = await res.json();

        if (!data.files || !Array.isArray(data.files)) {
          return [];
        }

        // Filter playable MP4 & WebM video files ONLY (never OGV / MKV which break WebView)
        var videoFiles = data.files.filter(function(f) {
          var name = (f.name || "").toLowerCase();
          var fmt = (f.format || "").toLowerCase();

          // Exclude non-video & audio
          if (name.endsWith(".jpg") || name.endsWith(".png") ||
              name.endsWith(".gif") || name.endsWith(".xml") ||
              name.endsWith(".json") || name.endsWith(".txt") ||
              name.endsWith(".torrent") || name.endsWith(".sqlite") ||
              name.endsWith(".gz") || name.endsWith(".zip") ||
              name.endsWith(".mp3") || name.endsWith(".ogg") ||
              name.endsWith(".wav") || name.endsWith(".ogv") ||
              name.endsWith(".mkv")) {
            return false;
          }
          if (fmt.includes("thumb") || fmt.includes("metadata") ||
              fmt.includes("image") || fmt.includes("text") ||
              fmt.includes("audio") || fmt.includes("ogg") ||
              fmt.includes("matroska")) {
            return false;
          }

          return (
            name.endsWith(".mp4") || name.endsWith(".webm") ||
            fmt.includes("mpeg4") || fmt.includes("h.264")
          );
        });

        var parsed = videoFiles.map(function(f) {
          var q = getArchiveQuality(f);
          var sizeBytes = parseInt(f.size) || 0;
          return {
            name: f.name,
            label: q.label,
            rank: q.rank,
            sizeBytes: sizeBytes,
            size: sizeBytes ? formatSize(sizeBytes) : "",
            url: "https://archive.org/download/" + itemId + "/" + encodeURIComponent(f.name)
          };
        });

        parsed.sort(function(a, b) { return a.rank - b.rank; });

        // Dedupe same label — keep best file
        var byLabel = {};
        parsed.forEach(function(q) {
          if (!byLabel[q.label] || q.sizeBytes < byLabel[q.label].sizeBytes) {
            byLabel[q.label] = q;
          }
        });

        return Object.values(byLabel).sort(function(a, b) { return a.rank - b.rank; });
      } catch(err) {
        clearTimeout(timer);
        throw err;
      }
    }

    function formatSize(bytes) {
      if (!bytes) return "";
      if (bytes < 1048576) return (bytes / 1024).toFixed(0) + " KB";
      if (bytes < 1073741824) return (bytes / 1048576).toFixed(0) + " MB";
      return (bytes / 1073741824).toFixed(1) + " GB";
    }

    /* ==========================================================
       6. CLEANUP CURRENT PLAYER
       ========================================================== */
    var currentEpisodeLoadSeq = 0;

    function cleanupCurrentPlayer() {
      currentEpisodeLoadSeq++;

      if (currentHls) {
        try {
          currentHls.stopLoad();
          currentHls.detachMedia();
          currentHls.destroy();
        } catch(e){}
        currentHls = null;
      }
      if (currentVideoEl) {
        try {
          currentVideoEl.pause();
          currentVideoEl.onplay = null;
          currentVideoEl.onpause = null;
          currentVideoEl.ontimeupdate = null;
          currentVideoEl.onwaiting = null;
          currentVideoEl.onplaying = null;
          currentVideoEl.onended = null;
          currentVideoEl.onerror = null;
          currentVideoEl.onloadedmetadata = null;
          currentVideoEl.onloadeddata = null;
          currentVideoEl.removeAttribute("src");
          currentVideoEl.src = "";
          currentVideoEl.load();
          currentVideoEl.remove();
        } catch(e){}
        currentVideoEl = null;
      }
      if (currentIframe) {
        try {
          currentIframe.src = "about:blank";
          currentIframe.remove();
        } catch(e){}
        currentIframe = null;
      }
      if (ytPlayer) {
        try { ytPlayer.stopVideo(); ytPlayer.destroy(); } catch(e){}
        ytPlayer = null;
      }
      window.onmessage = null;
      qualities = [];

      try {
        var videos = document.querySelectorAll("video");
        for (var i = 0; i < videos.length; i++) {
          try {
            var v = videos[i];
            v.pause();
            v.onplay = null; v.onpause = null; v.ontimeupdate = null;
            v.removeAttribute("src");
            v.src = "";
            v.load();
            v.remove();
          } catch(e){}
        }
        var iframes = document.querySelectorAll("iframe");
        for (var j = 0; j < iframes.length; j++) {
          try {
            iframes[j].src = "about:blank";
            iframes[j].remove();
          } catch(e){}
        }
      } catch(e){}

      var wrap = document.getElementById("playerWrap");
      if (wrap) {
        wrap.innerHTML = "";
        wrap.style.backgroundColor = "#000000";
      }

      var qBar = document.getElementById("qualityBar");
      if (qBar) { qBar.classList.remove("show"); qBar.innerHTML = ""; }

      var lBar = document.getElementById("loadingBar");
      if (lBar) lBar.classList.remove("show");

      var err = document.getElementById("errBox");
      if (err) { err.classList.remove("show"); err.textContent = ""; }

      qualities = [];
      savedCurrentTime = 0;
    }

    /* ==========================================================
       7. WIRE HTML5 VIDEO EVENTS
       ========================================================== */
    function wireVideoElementEvents(video) {
      video.onplay = function() {
        if (window.AndroidBridge && window.AndroidBridge.onPlayState) window.AndroidBridge.onPlayState(true);
        if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(false);
      };
      video.onpause = function() {
        if (window.AndroidBridge && window.AndroidBridge.onPlayState) window.AndroidBridge.onPlayState(false);
        if (window.AndroidBridge && window.AndroidBridge.onPositionSnapshot) window.AndroidBridge.onPositionSnapshot(video.currentTime);
      };
      video.ontimeupdate = function() {
        if (window.AndroidBridge && window.AndroidBridge.onTimeUpdate) {
          window.AndroidBridge.onTimeUpdate(video.currentTime, video.duration || 0);
        }
      };
      video.onwaiting = function() {
        if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(true);
      };
      video.onplaying = function() {
        if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(false);
      };
      video.onended = function() {
        if (window.AndroidBridge && window.AndroidBridge.onVideoCompleted) window.AndroidBridge.onVideoCompleted();
      };
    }

    /* ==========================================================
       8. SPECIFIC PLAYER LOADERS
       ========================================================== */
    // A. YouTube
    function loadYouTubePlayer(url, startSec) {
      var ytId = getYouTubeId(url);
      if (!ytId) {
        showError("Invalid YouTube URL: " + url);
        return;
      }
      setInfoBar("YouTube: <b>" + ytId + "</b>", "youtube");

      var wrap = document.getElementById("playerWrap");
      wrap.innerHTML = '<div id="ytPlayerDiv" style="width:100%;height:100%;"></div>';

      if (ytPlayer && typeof ytPlayer.destroy === 'function') {
        try { ytPlayer.destroy(); } catch(e){}
        ytPlayer = null;
      }

      window.onmessage = function(e) {
        try {
          var data = typeof e.data === "string" ? JSON.parse(e.data) : e.data;
          if (data && data.event === "infoDelivery" && data.info) {
            if (data.info.currentTime !== undefined) {
              window.lastYtCurrentTime = data.info.currentTime;
              var cur = data.info.currentTime;
              var dur = data.info.duration || window.lastYtDuration || 0;
              if (data.info.duration !== undefined) {
                window.lastYtDuration = data.info.duration;
              }
              if (window.AndroidBridge && window.AndroidBridge.onTimeUpdate) {
                window.AndroidBridge.onTimeUpdate(cur, dur);
              }
            }
            if (data.info.playerState !== undefined) {
              var state = data.info.playerState;
              window.lastYtPaused = state !== 1;
              if (state === 1) { // Playing
                if (window.AndroidBridge && window.AndroidBridge.onPlayState) window.AndroidBridge.onPlayState(true);
                if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(false);
                if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
              } else if (state === 2) { // Paused
                if (window.AndroidBridge && window.AndroidBridge.onPlayState) window.AndroidBridge.onPlayState(false);
              } else if (state === 0) { // Ended
                if (window.AndroidBridge && window.AndroidBridge.onVideoCompleted) window.AndroidBridge.onVideoCompleted();
              } else if (state === 3) { // Buffering
                if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(true);
              }
            }
          }
        } catch(err){}
      };

      function createYtApiPlayer() {
        try {
          ytPlayer = new YT.Player('ytPlayerDiv', {
            height: '100%',
            width: '100%',
            videoId: ytId,
            playerVars: {
              'autoplay': 1,
              'controls': 0,
              'rel': 0,
              'playsinline': 1,
              'modestbranding': 1,
              'fs': 0,
              'disablekb': 1,
              'iv_load_policy': 3,
              'enablejsapi': 1,
              'start': startSec || 0,
              'origin': window.location.origin || 'https://archive.org'
            },
            events: {
              'onReady': function(evt) {
                hideLoading();
                if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
                if (startSec > 0 && typeof evt.target.seekTo === 'function') evt.target.seekTo(startSec, true);
                if (typeof evt.target.playVideo === 'function') evt.target.playVideo();
              },
              'onStateChange': function(evt) {
                var state = evt.data;
                var isPlaying = (state === 1);
                window.lastYtPaused = !isPlaying;
                if (window.AndroidBridge && window.AndroidBridge.onPlayState) window.AndroidBridge.onPlayState(isPlaying);
                if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(state === 3);
                if (state === 0 && window.AndroidBridge && window.AndroidBridge.onVideoCompleted) window.AndroidBridge.onVideoCompleted();
              }
            }
          });
        } catch(e) {
          fallbackYtIframe(ytId, startSec);
        }
      }

      if (!window.ytApiScriptAdded) {
        window.ytApiScriptAdded = true;
        var tag = document.createElement('script');
        tag.src = "https://www.youtube.com/iframe_api";
        var firstScriptTag = document.getElementsByTagName('script')[0];
        if (firstScriptTag) firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);
        else document.head.appendChild(tag);
      }

      window.onYouTubeIframeAPIReady = function() {
        window.ytApiReady = true;
        if (typeof window.pendingYtLoad === 'function') {
          window.pendingYtLoad();
          window.pendingYtLoad = null;
        }
      };

      if (window.YT && window.YT.Player) {
        createYtApiPlayer();
      } else {
        window.pendingYtLoad = createYtApiPlayer;
        setTimeout(function() {
          if (!ytPlayer && window.pendingYtLoad) {
            window.pendingYtLoad = null;
            fallbackYtIframe(ytId, startSec);
          }
        }, 2000);
      }
    }

    function fallbackYtIframe(ytId, startSec) {
      var wrap = document.getElementById("playerWrap");
      wrap.innerHTML = "";
      var iframe = document.createElement("iframe");
      iframe.id = "ytPlayerIframe";
      iframe.allow = "accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share";
      iframe.allowFullscreen = true;
      iframe.src = "https://www.youtube-nocookie.com/embed/" + ytId + "?autoplay=1&enablejsapi=1&playsinline=1&controls=0&rel=0&iv_load_policy=3&modestbranding=1&start=" + (startSec || 0) + "&origin=" + encodeURIComponent(window.location.origin || "https://archive.org");
      wrap.appendChild(iframe);
      currentIframe = iframe;
      hideLoading();
      setTimeout(function() {
        sendYtCommand("listening");
        if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
      }, 500);
    }

    function sendYtCommand(func, args) {
      if (ytPlayer && typeof ytPlayer[func] === 'function') {
        try {
          if (args !== undefined) {
            if (Array.isArray(args)) ytPlayer[func].apply(ytPlayer, args);
            else ytPlayer[func](args);
          } else {
            ytPlayer[func]();
          }
          return;
        } catch(e){}
      }
      if (currentIframe && currentIframe.contentWindow) {
        try {
          var argList = Array.isArray(args) ? args : (args !== undefined ? [args] : []);
          currentIframe.contentWindow.postMessage(JSON.stringify({ event: "command", func: func, args: argList, id: 1 }), "*");
          currentIframe.contentWindow.postMessage(JSON.stringify({ event: "command", func: func, args: argList }), "*");
        } catch(e){}
      }
    }

    // B. Archive.org Multi-Quality Player
    async function loadArchivePlayer(url, startSec, seq) {
      seq = seq || currentEpisodeLoadSeq;
      var itemId = extractArchiveId(url);
      var isDirectMedia = /\.(mp4|webm|m4v)(\?|#|$)/i.test(url) || /archive\.org\/download\/[^\/\?\s]+\/[^\/\?\s]+/i.test(url);

      if (isDirectMedia) {
        // Direct media URL from Archive.org: Play IMMEDIATELY without waiting or blocking!
        loadDirectVideoPlayer(url, startSec);
        if (itemId) {
          fetchArchiveQualitiesBackground(itemId, url);
        }
        return;
      }

      if (!itemId) {
        loadDirectVideoPlayer(url, startSec);
        return;
      }
      setInfoBar("Archive.org: <b>" + itemId + "</b>", "archive");

      try {
        var fetchedQualities = await getArchiveQualities(itemId);
        if (seq !== currentEpisodeLoadSeq) return;
        qualities = fetchedQualities;
        hideLoading();

        if (qualities.length === 0) {
          // Fallback to official Archive.org iframe embed
          loadArchiveIframeEmbed(itemId, startSec);
          return;
        }

        var wrap = document.getElementById("playerWrap");
        if (!wrap || seq !== currentEpisodeLoadSeq) return;
        wrap.innerHTML = "";

        currentVideoEl = document.createElement("video");
        currentVideoEl.controls = false;
        currentVideoEl.playsInline = true;
        currentVideoEl.setAttribute("playsinline", "");
        currentVideoEl.setAttribute("webkit-playsinline", "");
        currentVideoEl.preload = "auto";
        currentVideoEl.autoplay = true;
        wireVideoElementEvents(currentVideoEl);
        wrap.appendChild(currentVideoEl);

        renderQualityChips();

        if (window.AndroidBridge && window.AndroidBridge.onAvailableQualities) {
          var payload = qualities.map(function(q) {
            return { code: q.label, displayName: q.label, size: q.size };
          });
          window.AndroidBridge.onAvailableQualities(JSON.stringify(payload));
        }

        // Prefer 720p or 480p or the first working MP4
        var preferredIdx = qualities.findIndex(function(q){ return q.label === "720p"; });
        if (preferredIdx === -1) {
          preferredIdx = qualities.findIndex(function(q){ return q.label === "480p"; });
        }
        if (preferredIdx === -1) {
          preferredIdx = qualities.findIndex(function(q){ return q.label === "1080p"; });
        }
        if (preferredIdx === -1) {
          preferredIdx = 0;
        }

        if (startSec > 0) savedCurrentTime = startSec;
        switchArchiveQuality(preferredIdx);

        if (window.AndroidBridge && window.AndroidBridge.onReady) {
          window.AndroidBridge.onReady();
        }

      } catch(err) {
        console.warn("Archive fetch error, using embed fallback:", err);
        if (seq !== currentEpisodeLoadSeq) return;
        hideLoading();
        loadArchiveIframeEmbed(itemId, startSec);
      }
    }

    function loadArchiveIframeEmbed(itemId, startSec) {
      setInfoBar("Archive Player: <b>" + itemId + "</b>", "archive");
      hideLoading();
      var wrap = document.getElementById("playerWrap");
      if (!wrap) return;
      wrap.innerHTML = "";
      var iframe = document.createElement("iframe");
      var startParam = startSec > 0 ? "&start=" + Math.floor(startSec) : "";
      iframe.src = "https://archive.org/embed/" + encodeURIComponent(itemId) + "?autoplay=1&playsinline=1" + startParam;
      iframe.allow = "autoplay; fullscreen; picture-in-picture";
      iframe.setAttribute("allowfullscreen", "");
      iframe.style.width = "100%";
      iframe.style.height = "100%";
      iframe.style.border = "none";
      wrap.appendChild(iframe);
      currentIframe = iframe;
      if (window.AndroidBridge && window.AndroidBridge.onReady) {
        window.AndroidBridge.onReady();
      }
      if (window.AndroidBridge && window.AndroidBridge.onPlayState) {
        window.AndroidBridge.onPlayState(true);
      }
    }

    async function fetchArchiveQualitiesBackground(itemId, currentUrl) {
      try {
        var fetched = await getArchiveQualities(itemId);
        if (fetched && fetched.length > 0) {
          qualities = fetched;
          if (window.AndroidBridge && window.AndroidBridge.onAvailableQualities) {
            var payload = qualities.map(function(q) {
              return { code: q.label, displayName: q.label, size: q.size };
            });
            window.AndroidBridge.onAvailableQualities(JSON.stringify(payload));
          }
        }
      } catch(e){}
    }

    function renderQualityChips() {
      // Quality switching is available via the native in-app top settings gear icon
    }

    function switchArchiveQuality(index) {
      if (!currentVideoEl || !qualities[index]) return;
      var q = qualities[index];
      currentQualityIndex = index;

      if (currentVideoEl.currentTime > 0) {
        savedCurrentTime = currentVideoEl.currentTime;
      }

      currentVideoEl.src = q.url;
      currentVideoEl.load();

      var hasSeeked = false;
      function onMetaReady() {
        if (!hasSeeked && savedCurrentTime > 0 && currentVideoEl.duration > 0) {
          try { currentVideoEl.currentTime = savedCurrentTime; } catch(e){}
          hasSeeked = true;
        }
        currentVideoEl.play().catch(function(){});
        if (window.AndroidBridge && window.AndroidBridge.onReady) {
          window.AndroidBridge.onReady();
        }
      }

      currentVideoEl.onloadedmetadata = onMetaReady;
      currentVideoEl.oncanplay = function() {
        currentVideoEl.play().catch(function(){});
      };

      currentVideoEl.onerror = function() {
        console.warn("Quality failed to play, switching to next or embed");
        if (index + 1 < qualities.length) {
          switchArchiveQuality(index + 1);
        } else {
          var itemId = extractArchiveId(q.url);
          if (itemId) loadArchiveIframeEmbed(itemId, savedCurrentTime);
        }
      };

      var chips = document.querySelectorAll(".quality-chip");
      chips.forEach(function(el, i) {
        el.classList.toggle("active", i === index);
      });

      if (window.AndroidBridge && window.AndroidBridge.onQualityChange) {
        window.AndroidBridge.onQualityChange(q.label);
      }
    }

    // C. HLS (.m3u8) Player
    function loadHlsPlayer(url, startSec) {
      setInfoBar("HLS Stream: <b>" + url.split("/").pop() + "</b>", "hls");

      var wrap = document.getElementById("playerWrap");
      if (wrap) wrap.innerHTML = "";
      currentVideoEl = document.createElement("video");
      currentVideoEl.controls = false;
      currentVideoEl.playsInline = true;
      currentVideoEl.setAttribute("playsinline", "");
      currentVideoEl.setAttribute("webkit-playsinline", "");
      currentVideoEl.autoplay = true;
      wireVideoElementEvents(currentVideoEl);
      wrap.appendChild(currentVideoEl);

      if (startSec > 0) currentVideoEl.currentTime = startSec;

      if (window.Hls && Hls.isSupported()) {
        currentHls = new Hls({ enableWorker: true, autoStartLoad: true });
        currentHls.loadSource(url);
        currentHls.attachMedia(currentVideoEl);

        currentHls.on(Hls.Events.MANIFEST_PARSED, function(event, data) {
          if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
          if (data && data.levels && data.levels.length > 0) {
            var targetLvl = -1;
            for (var i = 0; i < data.levels.length; i++) {
              var h = data.levels[i].height;
              if (h === 360) { targetLvl = i; break; }
              if (h === 480 && targetLvl === -1) targetLvl = i;
            }
            if (targetLvl !== -1) {
              currentHls.currentLevel = targetLvl;
            } else {
              currentHls.currentLevel = 0;
            }
            var list = [{ code: "auto", displayName: "Auto", size: "" }];
            var seenH = {};
            data.levels.forEach(function(l, idx) {
              if (l.height && !seenH[l.height]) {
                seenH[l.height] = true;
                list.push({ code: String(l.height) + "p", displayName: String(l.height) + "p", size: "" });
              }
            });
            if (window.AndroidBridge && window.AndroidBridge.onAvailableQualities) {
              window.AndroidBridge.onAvailableQualities(JSON.stringify(list));
            }
          }
          currentVideoEl.play().catch(function(){});
        });

        currentHls.on(Hls.Events.ERROR, function(event, data) {
          if (data.fatal) {
            if (data.type === Hls.ErrorTypes.NETWORK_ERROR) {
              currentHls.startLoad();
            } else if (data.type === Hls.ErrorTypes.MEDIA_ERROR) {
              currentHls.recoverMediaError();
            } else {
              showError("HLS error");
              currentHls.destroy();
            }
          }
        });
      } else if (currentVideoEl.canPlayType("application/vnd.apple.mpegurl")) {
        currentVideoEl.src = url;
        currentVideoEl.onloadedmetadata = function() {
          if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
          currentVideoEl.play().catch(function(){});
        };
      } else {
        currentVideoEl.src = url;
      }
    }

    // D. Direct Video (MP4 / WebM / OGG)
    function loadDirectVideoPlayer(url, startSec) {
      var ext = url.split(".").pop().split("?")[0].toUpperCase();
      setInfoBar("Direct Video: <b>" + ext + "</b>", "mp4");

      var wrap = document.getElementById("playerWrap");
      if (!wrap) return;
      wrap.innerHTML = "";
      wrap.style.backgroundColor = "#000000";

      currentVideoEl = document.createElement("video");
      currentVideoEl.controls = false;
      currentVideoEl.playsInline = true;
      currentVideoEl.setAttribute("playsinline", "");
      currentVideoEl.setAttribute("webkit-playsinline", "");
      currentVideoEl.preload = "auto";
      currentVideoEl.autoplay = true;
      wireVideoElementEvents(currentVideoEl);
      wrap.appendChild(currentVideoEl);

      currentVideoEl.src = url;

      var hasTriggered = false;
      function triggerDirectPlay() {
        if (hasTriggered) return;
        if (currentVideoEl.readyState >= 1) {
          hasTriggered = true;
          if (startSec > 0) {
            try { currentVideoEl.currentTime = startSec; } catch(e){}
          }
        }
        if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
        currentVideoEl.play().catch(function(){});
      }

      currentVideoEl.onloadedmetadata = triggerDirectPlay;
      currentVideoEl.oncanplay = triggerDirectPlay;

      currentVideoEl.onerror = function() {
        var archiveId = extractArchiveId(url);
        if (archiveId) {
          console.warn("Direct video failed on Archive link, falling back to embed:", archiveId);
          loadArchiveIframeEmbed(archiveId, startSec);
        } else {
          showError("Direct video load failed");
        }
      };
    }

    // E. Vimeo Player
    function loadVimeoPlayer(url, startSec) {
      var m = String(url).match(/vimeo\.com\/(?:video\/|channels\/[^\/]+\/|)(\d+)/);
      var vimeoId = m ? m[1] : url;
      setInfoBar("Vimeo: <b>" + vimeoId + "</b>", "vimeo");

      var wrap = document.getElementById("playerWrap");
      var iframe = document.createElement("iframe");
      iframe.src = "https://player.vimeo.com/video/" + vimeoId + "?autoplay=1&playsinline=1&controls=1&api=1&player_id=vimeoPlayer&dnt=1";
      iframe.allow = "autoplay; fullscreen; picture-in-picture; encrypted-media";
      iframe.setAttribute("allowfullscreen", "");
      iframe.setAttribute("playsinline", "");
      iframe.frameBorder = "0";
      wrap.appendChild(iframe);
      currentIframe = iframe;

      setTimeout(function() {
        if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
      }, 1000);
    }

    // Embed URL normalize: Rumble/Dailymotion/Drive page link bhi
    // app ke andar iframe embed me chale, external na khule.
    function normalizeEmbedUrl(url) {
      var u = String(url || "").trim();
      var srcMatch = u.match(/<iframe[^>]+src=["']([^"']+)["']/i);
      if (srcMatch) u = srcMatch[1].replace(/&amp;/g, "&");
      if (u.startsWith("//")) u = "https:" + u;
      if (u.includes("facebook.com/plugins/video.php")) {
        try { var href = new URL(u).searchParams.get("href"); if (href) return "https://www.facebook.com/plugins/video.php?href=" + encodeURIComponent(href) + "&show_text=false&autoplay=false"; } catch(e) {}
      }
      var fb = u.match(/facebook\.com\/(?:watch\/?\?v=|[^/]+\/videos\/|reel\/)([0-9]+)/) || u.match(/fb\.watch\/([A-Za-z0-9_-]+)/);
      if (fb) return "https://www.facebook.com/plugins/video.php?href=" + encodeURIComponent(u) + "&show_text=false&autoplay=false";
      if (u.includes("player.twitch.tv")) {
        try { var tu = new URL(u); tu.searchParams.set("parent", "archive.org"); tu.searchParams.set("autoplay", "false"); tu.searchParams.set("muted", "false"); return tu.toString(); } catch(e) {}
      }
      var tw = u.match(/twitch\.tv\/(?:videos\/)?([A-Za-z0-9_-]+)/);
      if (tw) return /\/videos\//.test(u) ? "https://player.twitch.tv/?video=v" + tw[1].replace(/^v/, "") + "&parent=archive.org&autoplay=false&muted=false" : "https://player.twitch.tv/?channel=" + tw[1] + "&parent=archive.org&autoplay=false&muted=false";
      var st = u.match(/streamable\.com\/(?:e\/)?([A-Za-z0-9]+)/);
      if (st) return "https://streamable.com/e/" + st[1] + "?autoplay=0&playsinline=1";
      var loom = u.match(/loom\.com\/(?:share|embed)\/([A-Za-z0-9]+)/);
      if (loom) return "https://www.loom.com/embed/" + loom[1] + "?hideEmbedTopBar=true";
      var wistia = u.match(/wistia\.(?:com|net)\/(?:medias|embed\/iframe)\/([A-Za-z0-9]+)/);
      if (wistia) return "https://fast.wistia.net/embed/iframe/" + wistia[1] + "?videoFoam=true&controlsVisibleOnLoad=true";
      var ig = u.match(/instagram\.com\/(?:reel|p)\/([A-Za-z0-9_-]+)/);
      if (ig) return "https://www.instagram.com/reel/" + ig[1] + "/embed";
      var m = u.match(/dailymotion\.com\/(?:embed\/)?video\/([A-Za-z0-9]+)/) ||
              u.match(/dai\.ly\/([A-Za-z0-9]+)/);
      // Legacy dailymotion.com/embed bina Player ID ke ab 403 deta hai, isliye
      // geo player-id wala link ho to wahi rakho, warna video page top-level
      // WebView me kholo (loadGenericIframePlayer handle karta hai).
      if (m) return "https://www.dailymotion.com/video/" + m[1];
      m = u.match(/drive\.google\.com\/file\/d\/([^\/\?]+)/);
      if (m) return "https://drive.google.com/file/d/" + m[1] + "/preview";
      // Rumble: page/share link ko embed me badlo (page iframe me block hota
      // hai), embed link par autoplay jodo. pub jaise query param rakho.
      var rumb = u.match(/rumble\.com\/(?:embed\/)?(?:[A-Za-z0-9]+\.)?(v[A-Za-z0-9]+)/i);
      if (rumb) {
        var rq = "";
        var qi = u.indexOf("?");
        if (qi !== -1) rq = u.substring(qi + 1).split("#")[0];
        var embed = "https://rumble.com/embed/" + rumb[1] + "/?" + (rq ? rq + "&" : "") + "autoplay=1";
        return embed;
      }
      return u;
    }

    // Drive: preview page zoom/header problem deta hai, isliye direct MP4
    // stream ko HTML5 player me perfect 16:9 fit + custom controls ke saath chalao.
    // Direct fail ho to preview iframe fallback.
    function loadDrivePlayer(url, startSec) {
      var m = String(url).match(/drive\.google\.com\/file\/d\/([^\/\?]+)/) || String(url).match(/[?&]id=([^&]+)/);
      if (!m) { loadGenericIframePlayer(url, startSec); return; }
      var direct = "https://drive.google.com/uc?export=download&id=" + m[1];
      loadDirectVideoPlayer(direct, startSec);
      if (currentVideoEl) {
        var prevErr = currentVideoEl.onerror;
        currentVideoEl.onerror = function() {
          var wrap = document.getElementById("playerWrap"); wrap.innerHTML = "";
          var iframe = document.createElement("iframe");
          iframe.src = "https://drive.google.com/file/d/" + m[1] + "/preview";
          iframe.allow = "autoplay; fullscreen; encrypted-media; picture-in-picture";
          iframe.setAttribute("allowfullscreen", ""); iframe.frameBorder = "0";
          iframe.style.width = "100%"; iframe.style.height = "100%";
          wrap.appendChild(iframe); currentIframe = iframe; currentVideoEl = null;
        };
      }
    }

    // MP4 quality list (Rumble unlisted) app player me: quality switch
    // switchArchiveQuality se hota hai, control saare app overlay ke.
    function loadMp4QualitiesPlayer(list, startSec) {
      qualities = list;
      var wrap = document.getElementById("playerWrap");
      if (!wrap) return;
      wrap.innerHTML = "";
      currentVideoEl = document.createElement("video");
      currentVideoEl.controls = false;
      currentVideoEl.playsInline = true;
      currentVideoEl.setAttribute("playsinline", "");
      currentVideoEl.setAttribute("webkit-playsinline", "");
      currentVideoEl.preload = "auto";
      currentVideoEl.autoplay = true;
      wireVideoElementEvents(currentVideoEl);
      wrap.appendChild(currentVideoEl);
      if (window.AndroidBridge && window.AndroidBridge.onAvailableQualities) {
        window.AndroidBridge.onAvailableQualities(JSON.stringify(list.map(function(q) {
          return { code: q.label, displayName: q.label, size: q.size || "" };
        })));
      }
      var idx = list.findIndex(function(q) { return q.label === "720p"; });
      if (idx === -1) idx = list.findIndex(function(q) { return q.label === "480p"; });
      if (idx === -1) idx = 0;
      if (startSec > 0) savedCurrentTime = startSec;
      switchArchiveQuality(idx);
      if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
    }

    // Locked platform player: Rumble/Dailymotion ka sirf stream nikalkar
    // app ke apne HTML5/HLS player me chalao. Platform icon/control/share/
    // browse kuch nahi dikhega, saare control app overlay ke honge.
    function loadLockedPlatformPlayer(url, startSec) {
      var u = String(url || "");
      var api = null, kind = null;
      var rm = u.match(/rumble\.com\/(?:embed\/)?(?:[A-Za-z0-9]+\.)?([A-Za-z0-9]+)/);
      var dm = u.match(/dailymotion\.com\/(?:embed\/)?video\/([A-Za-z0-9]+)/) || u.match(/dai\.ly\/([A-Za-z0-9]+)/);
      if (u.toLowerCase().includes("rumble.com") && rm) {
        kind = "rumble";
        var rqi = u.indexOf("?");
        var rqs = rqi !== -1 ? u.substring(rqi).split("#")[0] : "";
        api = "https://rumble.com/embed/" + rm[1] + "/" + rqs;
      }
      else if (dm) { kind = "dailymotion"; api = "https://www.dailymotion.com/player/metadata/video/" + dm[1]; }
      if (!api) { loadGenericIframePlayer(url, startSec); return; }
      try {
        var txt = (window.AndroidBridge && window.AndroidBridge.fetchJson) ? window.AndroidBridge.fetchJson(api) : "";
        var hls = null;
        if (kind === "rumble" && txt) {
          // embedJS Cloudflare block karta hai; embed page HTML me hi
          // hls-vod playlist URL hota hai, wahi nikalo.
          var normTxt = txt.split("\\/").join("/");
          var hm = normTxt.match(/https:\/\/rumble\.com\/hls-vod\/[^"]+?playlist\.m3u8/);
          if (hm) hls = hm[0];
          if (!hls) {
            // Unlisted/naye Rumble video me HLS nahi hota, embed page ke
            // "ua":{"mp4":{"360":{url},"720":{url}}} se MP4 qualities nikalo
            // aur app ke apne player + app control se chalao.
            var mp4s = [];
            var seenQ = {};
            var qre = /"(\d{3,4})":\{"url":"(https:[^"]+?\.mp4)"/g;
            var qm;
            while ((qm = qre.exec(normTxt)) !== null) {
              if (!seenQ[qm[1]]) { seenQ[qm[1]] = true; mp4s.push({ label: qm[1] + "p", url: qm[2], size: "" }); }
            }
            if (mp4s.length > 0) {
              mp4s.sort(function(a, b) { return parseInt(b.label) - parseInt(a.label); });
              loadMp4QualitiesPlayer(mp4s, startSec);
              return;
            }
            var singleMp4 = normTxt.match(/https:[^"]+?\.mp4/);
            if (singleMp4) { loadDirectVideoPlayer(singleMp4[0], startSec); return; }
          }
        }
        var data = null;
        try { data = txt ? JSON.parse(txt) : null; } catch(e2) {}
        if (kind === "rumble" && !hls && data) {
          if (data.u && data.u.hls && data.u.hls.url) hls = data.u.hls.url;
          else if (data.ua && data.ua.hls) { var ks = Object.keys(data.ua.hls); if (ks.length) hls = data.ua.hls[ks[0]].url; }
          if (!hls && data.ua && data.ua.mp4) { var mk = Object.keys(data.ua.mp4); if (mk.length) { loadDirectVideoPlayer(data.ua.mp4[mk[mk.length-1]].url, startSec); return; } }
        } else if (kind === "dailymotion" && data && data.qualities && data.qualities.auto && data.qualities.auto.length) {
          hls = data.qualities.auto[0].url;
        }
        if (hls) { loadHlsPlayer(hls, startSec); return; }
      } catch(e) {}
      // Fallback: iframe lekin tap bilkul band (pointer-events none),
      // platform icon/browse click nahi hoga.
      loadGenericIframePlayer(url, startSec);
      if (currentIframe) { currentIframe.style.pointerEvents = "none"; }
    }

    // F. Generic IFrame Player (Bunny, Drive, Rumble, Dailymotion, etc.)
    function loadGenericIframePlayer(url, startSec) {
      setInfoBar("Embedded Stream", "other");
      var normalized = normalizeEmbedUrl(url);
      var low = String(normalized).toLowerCase();
      // Dailymotion legacy embed (bina Player ID) 403 deta hai aur Rumble ka
      // page link iframe me block hota hai: dono ko top-level WebView page ki
      // tarah kholo taaki unke native controls seedha tap ho sakein.
      // geo.dailymotion.com/player/<id>.html wala sahi embed iframe me chalega.
      // Top-level page par kabhi mat jao (player/app control khatam ho jata hai,
      // user platform par browse karne lagta hai). DM ko embed iframe me badlo.
      if (low.includes("dailymotion.com/video/") && !low.includes("geo.dailymotion.com")) {
        var dmId = normalized.match(/dailymotion\.com\/video\/([A-Za-z0-9]+)/);
        if (dmId) normalized = "https://www.dailymotion.com/embed/video/" + dmId[1] + "?autoplay=1";
      }
      var wrap = document.getElementById("playerWrap");
      var iframe = document.createElement("iframe");
      iframe.src = normalized;
      iframe.allow = "accelerometer; autoplay; encrypted-media; gyroscope; picture-in-picture; fullscreen";
      iframe.setAttribute("allowfullscreen", "");
      iframe.setAttribute("playsinline", "");
      iframe.referrerPolicy = "strict-origin-when-cross-origin";
      iframe.frameBorder = "0";
      wrap.appendChild(iframe);
      currentIframe = iframe;

      setTimeout(function() {
        if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
      }, 1000);
    }

    /* ==========================================================
       9. UI HELPERS
       ========================================================== */
    function setInfoBar(html, type) {
      // No badges or text overlaid on the video
    }
    function showLoading(msg) {
      var bar = document.getElementById("loadingBar");
      if (bar) { bar.textContent = msg || "⚙️ Loading..."; bar.classList.add("show"); }
    }
    function hideLoading() {
      var bar = document.getElementById("loadingBar");
      if (bar) bar.classList.remove("show");
    }
    function showError(msg) {
      var err = document.getElementById("errBox");
      if (err) {
        err.textContent = "❌ " + msg;
        err.classList.add("show");
        setTimeout(function() { err.classList.remove("show"); }, 5000);
      }
    }

    /* ==========================================================
       10. UNIVERSAL EPISODE SWITCHER (window.playEpisode)
       ========================================================== */
    window.playEpisode = function(url, startSec) {
      if (!url) return;
      startSec = startSec || 0;

      cleanupCurrentPlayer();

      var thisSeq = currentEpisodeLoadSeq;
      activeVideoType = detectVideoType(url);

      setTimeout(function() {
        if (thisSeq !== currentEpisodeLoadSeq) return;
        switch (activeVideoType) {
          case "youtube":
            loadYouTubePlayer(url, startSec);
            break;
          case "archive":
            loadArchivePlayer(url, startSec, thisSeq);
            break;
          case "hls":
            loadHlsPlayer(url, startSec);
            break;
          case "vimeo":
            loadVimeoPlayer(url, startSec);
            break;
          case "iframe":
            var lu = String(url).toLowerCase();
            if (lu.includes("drive.google.com")) loadDrivePlayer(url, startSec);
            else if (lu.includes("rumble.com") || lu.includes("dailymotion.com") || lu.includes("dai.ly")) loadLockedPlatformPlayer(url, startSec);
            else loadGenericIframePlayer(url, startSec);
            break;
          case "mp4":
          default:
            loadDirectVideoPlayer(url, startSec);
            break;
        }
      }, 50);
    };

    /* ==========================================================
       11. EXTERNAL CONTROLS (Called by Compose Controls)
       ========================================================== */
    function sendIframeCommand(method, value) {
      try {
        if (!currentIframe || !currentIframe.contentWindow) return;
        var src = String(currentIframe.src || "").toLowerCase();
        if (src.includes("player.vimeo.com")) {
          var msg = { method: method };
          if (value !== undefined) msg.value = value;
          currentIframe.contentWindow.postMessage(JSON.stringify(msg), "https://player.vimeo.com");
        } else if (src.includes("dailymotion.com")) {
          currentIframe.contentWindow.postMessage(method, "*");
        }
      } catch(e) {}
    }

    window.playVideo = function() {
      if (currentVideoEl) currentVideoEl.play().catch(function(){});
      sendIframeCommand("play");
      if (activeVideoType === "youtube") {
        if (ytPlayer && typeof ytPlayer.playVideo === 'function') ytPlayer.playVideo();
        else sendYtCommand("playVideo");
        window.lastYtPaused = false;
      }
      if (window.AndroidBridge && window.AndroidBridge.onPlayState) window.AndroidBridge.onPlayState(true);
    };

    window.pauseVideo = function() {
      if (currentVideoEl) currentVideoEl.pause();
      sendIframeCommand("pause");
      if (activeVideoType === "youtube") {
        if (ytPlayer && typeof ytPlayer.pauseVideo === 'function') ytPlayer.pauseVideo();
        else sendYtCommand("pauseVideo");
        window.lastYtPaused = true;
      }
      if (window.AndroidBridge && window.AndroidBridge.onPlayState) window.AndroidBridge.onPlayState(false);
    };

    window.togglePlayPause = function() {
      if (currentVideoEl) {
        if (currentVideoEl.paused) window.playVideo(); else window.pauseVideo();
      } else if (activeVideoType === "youtube") {
        if (ytPlayer && typeof ytPlayer.getPlayerState === 'function') {
          var st = ytPlayer.getPlayerState();
          if (st === 1) window.pauseVideo(); else window.playVideo();
        } else {
          if (window.lastYtPaused) window.playVideo(); else window.pauseVideo();
        }
      }
    };

    window.seekTo = function(sec) {
      var target = Math.max(0, sec);
      if (currentVideoEl) currentVideoEl.currentTime = target;
      sendIframeCommand("setCurrentTime", target);
      if (activeVideoType === "youtube") {
        if (ytPlayer && typeof ytPlayer.seekTo === 'function') ytPlayer.seekTo(target, true);
        else sendYtCommand("seekTo", [target, true]);
        window.lastYtCurrentTime = target;
      }
    };

    window.seekBy = function(delta) {
      if (currentVideoEl) {
        var cur = currentVideoEl.currentTime || 0;
        var dur = currentVideoEl.duration || 0;
        var next = Math.max(0, cur + delta);
        if (dur > 0 && next > dur) next = dur;
        currentVideoEl.currentTime = next;
      } else if (activeVideoType === "youtube") {
        var cur = 0;
        var dur = 0;
        if (ytPlayer) {
          if (typeof ytPlayer.getCurrentTime === 'function') cur = ytPlayer.getCurrentTime() || 0;
          if (typeof ytPlayer.getDuration === 'function') dur = ytPlayer.getDuration() || 0;
        }
        if (cur <= 0) cur = window.lastYtCurrentTime || 0;
        if (dur <= 0) dur = window.lastYtDuration || 0;
        var next = Math.max(0, cur + delta);
        if (dur > 0 && next > dur) next = dur;
        window.seekTo(next);
      }
    };

    window.setSpeed = function(rate) {
      if (currentVideoEl) currentVideoEl.playbackRate = rate;
      sendIframeCommand("setPlaybackRate", rate);
      if (activeVideoType === "youtube") {
        if (ytPlayer && typeof ytPlayer.setPlaybackRate === 'function') ytPlayer.setPlaybackRate(rate);
        else sendYtCommand("setPlaybackRate", [rate]);
      }
    };

    window.setQuality = function(q) {
      if (qualities && qualities.length > 0 && currentVideoEl && !currentHls) {
        var target = String(q).toLowerCase();
        for (var i = 0; i < qualities.length; i++) {
          if (qualities[i].label.toLowerCase() === target || String(i) === target) {
            switchArchiveQuality(i);
            return;
          }
        }
      } else if (currentHls && currentHls.levels) {
        if (q === "auto") {
          currentHls.currentLevel = -1;
        } else {
          var targetH = parseInt(String(q).replace("p", ""));
          var found = -1;
          currentHls.levels.forEach(function(l, idx) {
            if (l.height === targetH) found = idx;
          });
          if (found !== -1) currentHls.currentLevel = found;
        }
      } else if (activeVideoType === "youtube") {
        sendYtCommand("setPlaybackQuality", [q]);
      }
    };

    window.getPlaybackInfo = function() {
      try {
        var cur = -1;
        var dur = 0;
        var paused = 1;
        var ended = 0;
        var v = (typeof currentVideoEl !== 'undefined' && currentVideoEl) ? currentVideoEl : document.querySelector('video');
        if (v) {
          cur = v.currentTime || 0;
          dur = v.duration || 0;
          paused = v.paused ? 1 : 0;
          ended = v.ended ? 1 : 0;
        } else if (activeVideoType === "youtube") {
          if (ytPlayer) {
            if (typeof ytPlayer.getCurrentTime === 'function') {
              var c = ytPlayer.getCurrentTime();
              if (typeof c === 'number' && !isNaN(c)) cur = c;
            }
            if (typeof ytPlayer.getDuration === 'function') {
              var d = ytPlayer.getDuration();
              if (typeof d === 'number' && !isNaN(d)) dur = d;
            }
            if (typeof ytPlayer.getPlayerState === 'function') {
              var st = ytPlayer.getPlayerState();
              paused = (st === 1) ? 0 : 1;
              ended = (st === 0) ? 1 : 0;
            } else {
              paused = (typeof window.lastYtPaused !== 'undefined' && window.lastYtPaused) ? 1 : 0;
            }
          }
          if (cur < 0) cur = window.lastYtCurrentTime || 0;
          if (dur <= 0) dur = window.lastYtDuration || 0;
          window.lastYtCurrentTime = cur;
          window.lastYtDuration = dur;
          window.lastYtPaused = (paused === 1);
        }
        return cur + ',' + dur + ',' + paused + ',' + ended;
      } catch(e) {
        return '-1,0,1,0';
      }
    };

    /* Floating Mini Player Logic (Issue 6 & Solution Approach) */
    var isMiniMode = false;
    var miniEl = document.getElementById("miniOverlay");
    var playerWrap = document.getElementById("playerWrap");
    var touchStartX = 0, touchStartY = 0, elemStartX = 0, elemStartY = 0;
    var miniCurrentX = 0, miniCurrentY = 0;

    window.enterMiniPlayer = function() {
      // Retain DOM layout and keep playing without interruption
      if (typeof window.playVideo === "function") window.playVideo();
    };

    window.exitMiniPlayer = function() {
      if (typeof window.playVideo === "function") window.playVideo();
    };

    window.closeMiniPlayer = function(e) {
      if (e) e.stopPropagation();
      window.pauseVideo();
      window.exitMiniPlayer();
      if (window.AndroidBack && window.AndroidBack.close) {
        window.AndroidBack.close();
      }
    };

    function updateMiniPos(x, y, animate) {
      if (!miniEl) return;
      if (animate) {
        miniEl.style.transition = "all 0.22s cubic-bezier(0.2, 0, 0, 1)";
      } else {
        miniEl.style.transition = "none";
      }
      miniEl.style.left = x + "px";
      miniEl.style.top = y + "px";
    }

    function snapMiniTo4Corners(x, y) {
      var screenW = window.innerWidth;
      var screenH = window.innerHeight;
      var w = 170, h = 96, pad = 16;
      var corners = [
        { x: pad, y: pad + 40 },
        { x: screenW - w - pad, y: pad + 40 },
        { x: pad, y: screenH - h - 80 },
        { x: screenW - w - pad, y: screenH - h - 80 }
      ];
      var best = corners[0];
      var minD = 99999999;
      for (var i = 0; i < corners.length; i++) {
        var dx = corners[i].x - x;
        var dy = corners[i].y - y;
        var d = dx*dx + dy*dy;
        if (d < minD) { minD = d; best = corners[i]; }
      }
      miniCurrentX = best.x;
      miniCurrentY = best.y;
      updateMiniPos(best.x, best.y, true);
    }

    if (miniEl) {
      miniEl.addEventListener("touchstart", function(e) {
        if (e.target.closest(".mini-controls")) return;
        var t = e.touches[0];
        touchStartX = t.clientX;
        touchStartY = t.clientY;
        elemStartX = miniCurrentX;
        elemStartY = miniCurrentY;
      }, { passive: false });

      miniEl.addEventListener("touchmove", function(e) {
        if (e.target.closest(".mini-controls")) return;
        var t = e.touches[0];
        var dx = t.clientX - touchStartX;
        var dy = t.clientY - touchStartY;
        miniCurrentX = elemStartX + dx;
        miniCurrentY = elemStartY + dy;
        updateMiniPos(miniCurrentX, miniCurrentY, false);
        e.preventDefault();
      }, { passive: false });

      miniEl.addEventListener("touchend", function(e) {
        if (e.target.closest(".mini-controls")) return;
        snapMiniTo4Corners(miniCurrentX, miniCurrentY);
      });

      miniEl.addEventListener("click", function(e) {
        if (e.target.closest(".mini-controls")) return;
        window.exitMiniPlayer();
      });
    }

    // AUTOSTART INITIAL EPISODE
    window.playEpisode("$cleanInitial", $startSeconds);
    </script>
    </body>
    </html>
    """.trimIndent()
}

/**
 * YouTube HTML Player with robust bidirectional event synchronization & playback controls
 */
private fun buildYouTubePlayerHtml(videoId: String, startSeconds: Int = 0): String {
    return """
    <!DOCTYPE html>
    <html>
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          * {
            margin: 0; padding: 0; box-sizing: border-box;
            -webkit-tap-highlight-color: transparent;
            user-select: none; -webkit-user-select: none;
          }
          html, body {
            width: 100%; height: 100%;
            background: #000;
            overflow: hidden;
          }
          .video-container {
            position: relative;
            width: 100%;
            height: 100%;
            background: #000;
            overflow: hidden;
          }
          .video-container iframe, #player {
            position: absolute;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            border: 0;
          }
        </style>
    </head>
    <body>
        <div class="video-container">
            <div id="player"></div>
        </div>

        <script>
        var player = null;
        var isPlayingVideo = true;
        var currentVideoTime = $startSeconds;
        var totalVideoDuration = 0;
        var apiReady = false;

        function postCmd(func, args) {
            try {
                var iframes = document.querySelectorAll('iframe');
                var argList = Array.isArray(args) ? args : (args !== undefined && args !== null && args !== "" ? [args] : []);
                for (var i = 0; i < iframes.length; i++) {
                    var ifr = iframes[i];
                    if (ifr && ifr.contentWindow) {
                        ifr.contentWindow.postMessage(JSON.stringify({ "event": "command", "func": func, "args": "" }), '*');
                        ifr.contentWindow.postMessage(JSON.stringify({ "event": "command", "func": func, "args": argList }), '*');
                    }
                }
            } catch(e){}
        }

        function sendListening() {
            try {
                var iframes = document.querySelectorAll('iframe');
                for (var i = 0; i < iframes.length; i++) {
                    var ifr = iframes[i];
                    if (ifr && ifr.contentWindow) {
                        ifr.contentWindow.postMessage(JSON.stringify({"event": "listening", "id": 1}), '*');
                        ifr.contentWindow.postMessage(JSON.stringify({"event": "listening"}), '*');
                    }
                }
            } catch(e){}
        }

        // Periodic ticker for exact duration & currentTime sync with Android Jetpack Compose overlay
        setInterval(function() {
            if (player) {
                try {
                    if (typeof player.getCurrentTime === 'function') {
                        var cur = player.getCurrentTime();
                        var dur = typeof player.getDuration === 'function' ? player.getDuration() : 0;
                        if (typeof cur === 'number' && !isNaN(cur)) {
                            currentVideoTime = cur;
                            if (dur > 0) totalVideoDuration = dur;
                            if (window.AndroidBridge && window.AndroidBridge.onTimeUpdate) {
                                window.AndroidBridge.onTimeUpdate(cur, dur);
                            }
                        }
                    }
                    if (typeof player.getPlayerState === 'function') {
                        var st = player.getPlayerState();
                        var isP = (st === 1);
                        if (isP !== isPlayingVideo) {
                            isPlayingVideo = isP;
                            if (window.AndroidBridge && window.AndroidBridge.onPlayState) {
                                window.AndroidBridge.onPlayState(isP);
                            }
                        }
                        if (window.AndroidBridge && window.AndroidBridge.onBuffering) {
                            window.AndroidBridge.onBuffering(st === 3);
                        }
                    }
                } catch(e){}
            } else {
                sendListening();
            }
        }, 250);

        // Listen to postMessage from iframe
        window.addEventListener('message', function(event) {
            try {
                var data = typeof event.data === 'string' ? JSON.parse(event.data) : event.data;
                if (!data) return;

                if (data.event === 'infoDelivery' && data.info) {
                    if (typeof data.info.currentTime === 'number') {
                        currentVideoTime = data.info.currentTime;
                        if (typeof data.info.duration === 'number' && data.info.duration > 0) {
                            totalVideoDuration = data.info.duration;
                        }
                        if (window.AndroidBridge && window.AndroidBridge.onTimeUpdate) {
                            window.AndroidBridge.onTimeUpdate(currentVideoTime, totalVideoDuration);
                        }
                    }
                    if (typeof data.info.playerState === 'number') {
                        var st = data.info.playerState;
                        isPlayingVideo = (st === 1);
                        if (window.AndroidBridge && window.AndroidBridge.onPlayState) {
                            window.AndroidBridge.onPlayState(st === 1);
                        }
                        if (window.AndroidBridge && window.AndroidBridge.onBuffering) {
                            window.AndroidBridge.onBuffering(st === 3);
                        }
                        if (st === 0 && window.AndroidBridge && window.AndroidBridge.onVideoCompleted) {
                            window.AndroidBridge.onVideoCompleted();
                        }
                    }
                } else if (data.event === 'onStateChange') {
                    var st = data.info;
                    isPlayingVideo = (st === 1);
                    if (window.AndroidBridge && window.AndroidBridge.onPlayState) {
                        window.AndroidBridge.onPlayState(st === 1);
                    }
                    if (window.AndroidBridge && window.AndroidBridge.onBuffering) {
                        window.AndroidBridge.onBuffering(st === 3);
                    }
                    if (st === 0 && window.AndroidBridge && window.AndroidBridge.onVideoCompleted) {
                        window.AndroidBridge.onVideoCompleted();
                    }
                } else if (data.event === 'initialDelivery' && data.info) {
                    if (data.info.duration) totalVideoDuration = data.info.duration;
                    if (data.info.currentTime) currentVideoTime = data.info.currentTime;
                    if (window.AndroidBridge && window.AndroidBridge.onTimeUpdate) {
                        window.AndroidBridge.onTimeUpdate(currentVideoTime, totalVideoDuration);
                    }
                    if (window.AndroidBridge && window.AndroidBridge.onReady) {
                        window.AndroidBridge.onReady();
                    }
                } else if (data.event === 'onReady') {
                    if (window.AndroidBridge && window.AndroidBridge.onReady) {
                        window.AndroidBridge.onReady();
                    }
                }
            } catch(e){}
        });

        // Initialize Official YouTube Iframe API
        function initPlayer() {
            var tag = document.createElement('script');
            tag.src = "https://www.youtube.com/iframe_api";
            var firstScriptTag = document.getElementsByTagName('script')[0];
            firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);
        }

        window.onYouTubeIframeAPIReady = function() {
            apiReady = true;
            try {
                player = new YT.Player('player', {
                    height: '100%',
                    width: '100%',
                    videoId: '$videoId',
                    playerVars: {
                        'autoplay': 1,
                        'controls': 0,
                        'rel': 0,
                        'playsinline': 1,
                        'modestbranding': 1,
                        'fs': 0,
                        'disablekb': 1,
                        'iv_load_policy': 3,
                        'enablejsapi': 1,
                        'start': $startSeconds,
                        'origin': 'https://www.youtube.com'
                    },
                    events: {
                        'onReady': onPlayerReady,
                        'onStateChange': onPlayerStateChange,
                        'onPlaybackQualityChange': onPlayerPlaybackQualityChange,
                        'onError': onPlayerError
                    }
                });
            } catch(e) {
                fallbackToIframe();
            }
        };

        function onPlayerError(event) {
            fallbackToIframe();
            if (window.AndroidBridge && window.AndroidBridge.onReady) {
                window.AndroidBridge.onReady();
            }
        }

        function onPlayerReady(event) {
            if (window.AndroidBridge && window.AndroidBridge.onReady) {
                window.AndroidBridge.onReady();
            }
            try {
                if ($startSeconds > 0 && typeof event.target.seekTo === 'function') {
                    event.target.seekTo($startSeconds, true);
                }
                if (typeof event.target.playVideo === 'function') {
                    event.target.playVideo();
                }
            } catch(e){}
        }

        function onPlayerPlaybackQualityChange(event) {
            if (window.AndroidBridge && window.AndroidBridge.onQualityChange) {
                window.AndroidBridge.onQualityChange(event.data);
            }
        }

        function onPlayerStateChange(event) {
            if (window.AndroidBridge && window.AndroidBridge.onStateChange) {
                window.AndroidBridge.onStateChange(event.data);
            }
            isPlayingVideo = (event.data === 1);
            if (window.AndroidBridge && window.AndroidBridge.onPlayState) {
                window.AndroidBridge.onPlayState(event.data === 1);
            }
            if (window.AndroidBridge && window.AndroidBridge.onBuffering) {
                window.AndroidBridge.onBuffering(event.data === 3);
            }
            if (event.data === 0 && window.AndroidBridge && window.AndroidBridge.onVideoCompleted) {
                window.AndroidBridge.onVideoCompleted();
            }
        }

        function fallbackToIframe() {
            var container = document.querySelector('.video-container');
            if (container && !document.querySelector('iframe')) {
                container.innerHTML = '<iframe id="player" src="https://www.youtube.com/embed/$videoId?autoplay=1&enablejsapi=1&origin=https://www.youtube.com&playsinline=1&controls=0&modestbranding=1&start=' + (currentVideoTime || $startSeconds || 0) + '" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>';
                sendListening();
            }
        }

        // Safety fallback timer if YT API doesn't load in 2.5s
        setTimeout(function() {
            if (!player) {
                fallbackToIframe();
            }
            if (window.AndroidBridge && window.AndroidBridge.onReady) {
                window.AndroidBridge.onReady();
            }
        }, 2500);

        initPlayer();

        // Android In-App Playback Control Handlers
        window.playVideo = function() {
            isPlayingVideo = true;
            if (player && typeof player.playVideo === 'function') {
                try { player.playVideo(); } catch(e){}
            }
            postCmd("playVideo", "");
            if (window.AndroidBridge && window.AndroidBridge.onPlayState) {
                window.AndroidBridge.onPlayState(true);
            }
        };

        window.pauseVideo = function() {
            isPlayingVideo = false;
            if (player && typeof player.pauseVideo === 'function') {
                try { player.pauseVideo(); } catch(e){}
            }
            postCmd("pauseVideo", "");
            if (window.AndroidBridge && window.AndroidBridge.onPlayState) {
                window.AndroidBridge.onPlayState(false);
            }
        };

        window.togglePlayPause = function() {
            if (player && typeof player.getPlayerState === 'function') {
                try {
                    var st = player.getPlayerState();
                    if (st === 1 || st === 3) {
                        window.pauseVideo();
                        return;
                    } else {
                        window.playVideo();
                        return;
                    }
                } catch(e){}
            }
            if (isPlayingVideo) {
                window.pauseVideo();
            } else {
                window.playVideo();
            }
        };

        window.seekTo = function(sec) {
            var target = Math.max(0, sec);
            currentVideoTime = target;
            if (player && typeof player.seekTo === 'function') {
                try { player.seekTo(target, true); } catch(e){}
            }
            postCmd("seekTo", [target, true]);
            if (window.AndroidBridge && window.AndroidBridge.onTimeUpdate) {
                window.AndroidBridge.onTimeUpdate(target, totalVideoDuration);
            }
        };

        window.seekBy = function(delta) {
            var cur = currentVideoTime || 0;
            var dur = totalVideoDuration || 0;
            var next = Math.max(0, cur + delta);
            if (dur > 0 && next > dur) next = dur;
            window.seekTo(next);
        };

        window.setSpeed = function(rate) {
            if (player && typeof player.setPlaybackRate === 'function') {
                try { player.setPlaybackRate(rate); } catch(e){}
            }
            postCmd("setPlaybackRate", [rate]);
        };

        window.setQuality = function(q) {
            if (player && typeof player.setPlaybackQuality === 'function') {
                try { player.setPlaybackQuality(q); } catch(e){}
            }
            postCmd("setPlaybackQuality", [q]);
        };

        /* Floating Mini Player Logic (Issue 6) */
        var isMiniMode = false;
        var miniEl = document.getElementById('miniOverlay');
        var playerWrap = document.getElementById('playerWrap');
        var touchStartX = 0, touchStartY = 0, elemStartX = 0, elemStartY = 0;
        var miniCurrentX = 0, miniCurrentY = 0;

        window.enterMiniPlayer = function() {
            if (!miniEl || !playerWrap) return;
            isMiniMode = true;
            miniEl.classList.add('active');
            miniEl.appendChild(playerWrap);
            var screenW = window.innerWidth;
            var screenH = window.innerHeight;
            miniCurrentX = screenW - 170 - 16;
            miniCurrentY = screenH - 96 - 80;
            updateMiniPos(miniCurrentX, miniCurrentY, false);
        };

        window.exitMiniPlayer = function() {
            if (!miniEl || !playerWrap) return;
            isMiniMode = false;
            miniEl.classList.remove('active');
            document.body.insertBefore(playerWrap, miniEl);
        };

        window.closeMiniPlayer = function(e) {
            if (e) e.stopPropagation();
            window.pauseVideo();
            window.exitMiniPlayer();
            if (window.AndroidBack && window.AndroidBack.close) {
                window.AndroidBack.close();
            }
        };

        function updateMiniPos(x, y, animate) {
            if (!miniEl) return;
            if (animate) {
                miniEl.style.transition = 'all 0.22s cubic-bezier(0.2, 0, 0, 1)';
            } else {
                miniEl.style.transition = 'none';
            }
            miniEl.style.left = x + 'px';
            miniEl.style.top = y + 'px';
        }

        function snapMiniTo4Corners(x, y) {
            var screenW = window.innerWidth;
            var screenH = window.innerHeight;
            var w = 170, h = 96, pad = 16;
            var corners = [
                { x: pad, y: pad + 40 },
                { x: screenW - w - pad, y: pad + 40 },
                { x: pad, y: screenH - h - 80 },
                { x: screenW - w - pad, y: screenH - h - 80 }
            ];
            var best = corners[0];
            var minD = 99999999;
            for (var i = 0; i < corners.length; i++) {
                var dx = corners[i].x - x;
                var dy = corners[i].y - y;
                var d = dx*dx + dy*dy;
                if (d < minD) { minD = d; best = corners[i]; }
            }
            miniCurrentX = best.x;
            miniCurrentY = best.y;
            updateMiniPos(best.x, best.y, true);
        }

        if (miniEl) {
            miniEl.addEventListener('touchstart', function(e) {
                if (e.target.closest('.mini-controls')) return;
                var t = e.touches[0];
                touchStartX = t.clientX;
                touchStartY = t.clientY;
                elemStartX = miniCurrentX;
                elemStartY = miniCurrentY;
            }, { passive: false });

            miniEl.addEventListener('touchmove', function(e) {
                if (e.target.closest('.mini-controls')) return;
                var t = e.touches[0];
                var dx = t.clientX - touchStartX;
                var dy = t.clientY - touchStartY;
                miniCurrentX = elemStartX + dx;
                miniCurrentY = elemStartY + dy;
                updateMiniPos(miniCurrentX, miniCurrentY, false);
                e.preventDefault();
            }, { passive: false });

            miniEl.addEventListener('touchend', function(e) {
                if (e.target.closest('.mini-controls')) return;
                snapMiniTo4Corners(miniCurrentX, miniCurrentY);
            });

            miniEl.addEventListener('click', function(e) {
                if (e.target.closest('.mini-controls')) return;
                window.exitMiniPlayer();
            });
        }
        </script>
    </body>
    </html>
    """.trimIndent()
}

/**
 * Archive.org Multi-Quality Video Player
 * Integrates metadata API quality discovery, auto-quality selection based on network speed (2G/3G/4G),
 * quality chips selector bar, position preservation on switch, and AndroidBridge bidirectional controls.
 */
private fun buildArchiveOrgPlayerHtml(episodeUrl: String, startSeconds: Int = 0, networkSpeedHint: String = "4g"): String {
    return """
    <!DOCTYPE html>
    <html lang="hi">
    <head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <title>Archive Multi-Quality Player</title>
    <style>
      * { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
      body { font-family: -apple-system, BlinkMacSystemFont, sans-serif; margin: 0; background: #0f0f0f; color: #fff; overflow-x: hidden; }

      .player-wrap {
        position: relative; width: 100%; background: #000;
        aspect-ratio: 16/9; overflow: hidden;
      }
      .player-wrap video { width: 100%; height: 100%; display: block; object-fit: contain; }

      .quality-bar {
        display: none; gap: 8px; padding: 10px 14px;
        background: #1a1a1a; overflow-x: auto;
        border-bottom: 1px solid #222;
        scrollbar-width: none;
        -webkit-overflow-scrolling: touch;
      }
      .quality-bar.show { display: flex; align-items: center; }
      .quality-bar::-webkit-scrollbar { display: none; }
      .quality-chip {
        flex-shrink: 0; padding: 6px 14px; border-radius: 20px;
        background: #2a2a2a; color: #e2e8f0;
        border: 2px solid transparent;
        font-size: 13px; font-weight: 600; cursor: pointer;
        transition: all 0.15s;
        user-select: none;
      }
      .quality-chip:active { transform: scale(0.95); }
      .quality-chip.active { background: #ff0000; color: #fff; border-color: #ff0000; }
      .quality-chip .size {
        display: block; font-size: 10px;
        font-weight: 400; opacity: 0.7; margin-top: 2px;
      }

      .loading-bar {
        display: none; padding: 10px 14px;
        background: #1e293b; color: #94a3b8;
        font-size: 13px; text-align: center;
      }
      .loading-bar.show { display: block; }

      .error-box {
        display: none; background: #450a0a; color: #fca5a5;
        padding: 12px 14px; font-size: 13px;
      }
      .error-box.show { display: block; }

      .info-bar {
        padding: 8px 14px; font-size: 11px; color: #888;
        border-top: 1px solid #222;
      }
      .info-bar b { color: #38bdf8; }
    </style>
    </head>
    <body>

    <div class="player-wrap" id="playerWrap">
      <div style="display:flex;align-items:center;justify-content:center;height:100%;color:#888;font-size:13px;">
        Loading video...
      </div>
    </div>

    <div class="loading-bar" id="loadingBar">⚙️ Fetching video qualities...</div>
    <div class="quality-bar" id="qualityBar"></div>
    <div class="error-box" id="errBox"></div>
    <div class="info-bar" id="infoBar"></div>

    <script>
    const EPISODE_URL = "$episodeUrl";
    const START_SECONDS = $startSeconds;
    const NETWORK_HINT = "$networkSpeedHint";

    function extractItemId(url) {
      if (!url) return null;
      var trimmed = String(url).trim();
      var patterns = [
        /archive\.org\/(?:details|download|embed|metadata)\/([^\/\?\s]+)/,
        /\/items\/([^\/\?\s]+)/,
        /ia[0-9]+\.us\.archive\.org\/[^\/]+\/([^\/\?\s]+)/
      ];
      for (var i = 0; i < patterns.length; i++) {
        var m = trimmed.match(patterns[i]);
        if (m) return m[1];
      }
      if (/^[A-Za-z0-9._-]+$/.test(trimmed)) return trimmed;
      return null;
    }

    const QUALITY_MAP = {
      "h.264":         { label: "1080p", rank: 1 },
      "h.264 IA":      { label: "720p",  rank: 2 },
      "MPEG4":         { label: "480p",  rank: 3 },
      "512Kb MPEG4":   { label: "360p",  rank: 4 },
      "256Kb MPEG4":   { label: "240p",  rank: 5 },
      "Ogg Video":     { label: "OGV",   rank: 6 },
      "Matroska":      { label: "MKV",   rank: 7 }
    };

    function formatSize(bytes) {
      if (!bytes) return "";
      if (bytes < 1048576) return (bytes / 1024).toFixed(0) + " KB";
      if (bytes < 1073741824) return (bytes / 1048576).toFixed(0) + " MB";
      return (bytes / 1073741824).toFixed(1) + " GB";
    }

    async function getQualities(itemId) {
      const res = await fetch("https://archive.org/metadata/" + encodeURIComponent(itemId));
      if (!res.ok) throw new Error("Metadata fetch failed: " + res.status);
      const data = await res.json();
      if (!data.files || !Array.isArray(data.files)) {
        throw new Error("Koi video file nahi mili");
      }

      const videoFiles = data.files.filter(function(f) {
        var fmt = (f.format || "").toLowerCase();
        var name = (f.name || "").toLowerCase();
        return (
          fmt.includes("mpeg4") ||
          fmt.includes("h.264") ||
          fmt.includes("ogg video") ||
          fmt.includes("matroska") ||
          name.endsWith(".mp4") ||
          name.endsWith(".webm") ||
          name.endsWith(".ogv") ||
          name.endsWith(".mkv")
        );
      });

      const list = videoFiles.map(function(f) {
        var info = QUALITY_MAP[f.format] || { label: f.format || "Video", rank: 99 };
        return {
          name: f.name,
          format: f.format,
          label: info.label,
          rank: info.rank,
          size: f.size ? formatSize(parseInt(f.size)) : "",
          url: "https://archive.org/download/" + itemId + "/" + encodeURIComponent(f.name)
        };
      });

      list.sort(function(a, b) { return a.rank - b.rank; });

      var seen = {};
      return list.filter(function(q) {
        var key = q.rank + "_" + q.label;
        if (seen[key]) return false;
        seen[key] = true;
        return true;
      });
    }

    let videoEl = null;
    let qualities = [];
    let currentIndex = 0;
    let savedTime = START_SECONDS || 0;
    let wasPlaying = true;

    function renderQualityChips() {
      const bar = document.getElementById("qualityBar");
      if (!bar) return;
      bar.classList.add("show");
      bar.innerHTML = qualities.map(function(q, i) {
        return '<div class="quality-chip ' + (i === currentIndex ? 'active' : '') + '" data-index="' + i + '" onclick="switchQuality(' + i + ')">' +
          q.label + (q.size ? '<span class="size">' + q.size + '</span>' : '') +
        '</div>';
      }).join("");
    }

    function wireVideoEvents(v) {
      v.onplay = function() {
        if (window.AndroidBridge && window.AndroidBridge.onPlayState) window.AndroidBridge.onPlayState(true);
        if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(false);
      };
      v.onpause = function() {
        if (window.AndroidBridge && window.AndroidBridge.onPlayState) window.AndroidBridge.onPlayState(false);
        if (window.AndroidBridge && window.AndroidBridge.onPositionSnapshot) window.AndroidBridge.onPositionSnapshot(v.currentTime);
      };
      v.ontimeupdate = function() {
        if (window.AndroidBridge && window.AndroidBridge.onTimeUpdate) {
          window.AndroidBridge.onTimeUpdate(v.currentTime, v.duration || 0);
        }
      };
      v.onwaiting = function() {
        if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(true);
      };
      v.onplaying = function() {
        if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(false);
      };
      v.onended = function() {
        if (window.AndroidBridge && window.AndroidBridge.onVideoCompleted) window.AndroidBridge.onVideoCompleted();
      };
    }

    function loadQuality(index) {
      if (!videoEl || !qualities[index]) return;
      const q = qualities[index];

      if (videoEl.currentTime > 0) {
        savedTime = videoEl.currentTime;
        wasPlaying = !videoEl.paused;
      }

      videoEl.src = q.url;
      videoEl.load();

      const onMeta = function() {
        if (savedTime > 0) videoEl.currentTime = savedTime;
        if (wasPlaying) videoEl.play().catch(function(){});
        videoEl.removeEventListener("loadedmetadata", onMeta);
      };
      videoEl.addEventListener("loadedmetadata", onMeta);

      videoEl.onerror = function() {
        const err = document.getElementById("errBox");
        if (err) {
          err.textContent = "❌ " + q.label + " load nahi hui";
          err.classList.add("show");
          setTimeout(function() { err.classList.remove("show"); }, 4000);
        }
      };

      currentIndex = index;
      document.querySelectorAll(".quality-chip").forEach(function(el, i) {
        el.classList.toggle("active", i === index);
      });

      if (window.AndroidBridge && window.AndroidBridge.onQualityChange) {
        window.AndroidBridge.onQualityChange(q.label);
      }
    }

    function switchQuality(i) {
      if (i === currentIndex) return;
      loadQuality(i);
    }

    async function init() {
      const wrap = document.getElementById("playerWrap");
      const info = document.getElementById("infoBar");
      const loading = document.getElementById("loadingBar");
      const errBox = document.getElementById("errBox");

      const itemId = extractItemId(EPISODE_URL);
      if (!itemId) {
        createDirectFallback(EPISODE_URL);
        return;
      }

      loading.classList.add("show");
      info.innerHTML = "Archive Item: <b>" + itemId + "</b>";

      try {
        qualities = await getQualities(itemId);
        loading.classList.remove("show");

        if (qualities.length === 0) {
          createDirectFallback(EPISODE_URL);
          return;
        }

        wrap.innerHTML = "";
        videoEl = document.createElement("video");
        videoEl.controls = false;
        videoEl.playsInline = true;
        videoEl.setAttribute("playsinline", "");
        videoEl.setAttribute("webkit-playsinline", "");
        videoEl.preload = "auto";
        videoEl.autoplay = true;
        wireVideoEvents(videoEl);
        wrap.appendChild(videoEl);

        renderQualityChips();

        if (window.AndroidBridge && window.AndroidBridge.onAvailableQualities) {
          var payload = qualities.map(function(q) {
            return { code: q.label, displayName: q.label, size: q.size };
          });
          window.AndroidBridge.onAvailableQualities(JSON.stringify(payload));
        }

        var autoIndex = 0;
        const conn = navigator.connection || navigator.mozConnection || navigator.webkitConnection;
        if (conn) {
          if (conn.saveData || conn.effectiveType === "2g" || conn.effectiveType === "slow-2g") {
            autoIndex = qualities.length - 1;
          } else if (conn.effectiveType === "3g") {
            autoIndex = Math.min(Math.floor(qualities.length / 2), qualities.length - 1);
          }
        } else if (NETWORK_HINT === "2g") {
          autoIndex = qualities.length - 1;
        } else if (NETWORK_HINT === "3g") {
          autoIndex = Math.min(Math.floor(qualities.length / 2), qualities.length - 1);
        }

        loadQuality(autoIndex);

        if (window.AndroidBridge && window.AndroidBridge.onReady) {
          window.AndroidBridge.onReady();
        }

      } catch (err) {
        loading.classList.remove("show");
        if (errBox) {
          errBox.textContent = "❌ " + err.message;
          errBox.classList.add("show");
        }
        createDirectFallback(EPISODE_URL);
      }
    }

    function createDirectFallback(url) {
      const wrap = document.getElementById("playerWrap");
      wrap.innerHTML = "";
      videoEl = document.createElement("video");
      videoEl.controls = false;
      videoEl.playsInline = true;
      videoEl.setAttribute("playsinline", "");
      videoEl.preload = "auto";
      videoEl.autoplay = true;
      videoEl.src = url;
      wireVideoEvents(videoEl);
      if (START_SECONDS > 0) videoEl.currentTime = START_SECONDS;
      wrap.appendChild(videoEl);
      videoEl.play().catch(function(){});
      if (window.AndroidBridge && window.AndroidBridge.onReady) {
        window.AndroidBridge.onReady();
      }
    }

    window.playVideo = function() { if (videoEl) videoEl.play().catch(function(){}); };
    window.pauseVideo = function() { if (videoEl) videoEl.pause(); };
    window.togglePlayPause = function() {
      if (videoEl) {
        if (videoEl.paused) videoEl.play().catch(function(){});
        else videoEl.pause();
      }
    };
    window.seekTo = function(sec) { if (videoEl) videoEl.currentTime = Math.max(0, sec); };
    window.seekBy = function(delta) {
      if (videoEl) {
        var cur = videoEl.currentTime || 0;
        var dur = videoEl.duration || 0;
        var next = Math.max(0, cur + delta);
        if (dur > 0 && next > dur) next = dur;
        videoEl.currentTime = next;
      }
    };
    window.setSpeed = function(rate) { if (videoEl) videoEl.playbackRate = rate; };
    window.setQuality = function(q) {
      if (!qualities || qualities.length === 0) return;
      var target = String(q).toLowerCase();
      for (var i = 0; i < qualities.length; i++) {
        if (qualities[i].label.toLowerCase() === target || String(i) === target) {
          switchQuality(i);
          return;
        }
      }
    };

    init();
    </script>
    </body>
    </html>
    """.trimIndent()
}

/**
 * Vimeo HTML Player with Vimeo JS API
 */
private fun buildVimeoPlayerHtml(vimeoId: String, startSeconds: Int = 0): String {
    return """
    <!DOCTYPE html>
    <html>
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          * { margin: 0; padding: 0; box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
          html, body { width: 100%; height: 100%; background: #000; overflow: hidden; }
          .video-container { position: relative; width: 100%; height: 100%; background: #000; overflow: hidden; }
          iframe { width: 100%; height: 100%; border: 0; pointer-events: none; }
        </style>
        <script src="https://player.vimeo.com/api/player.js"></script>
    </head>
    <body>
        <div class="video-container">
            <iframe id="vimeoPlayer" src="https://player.vimeo.com/video/$vimeoId?autoplay=1&playsinline=1&controls=0&title=0&byline=0&portrait=0" allow="autoplay; fullscreen" frameborder="0"></iframe>
        </div>
        <script>
        var player = null;
        var iframe = document.getElementById('vimeoPlayer');
        
        function initVimeo() {
            try {
                player = new Vimeo.Player(iframe);
                if ($startSeconds > 0) {
                    player.setCurrentTime($startSeconds);
                }
                player.on('loaded', function() {
                    if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
                    player.play();
                });
                player.on('play', function() {
                    if (window.AndroidBridge && window.AndroidBridge.onStateChange) window.AndroidBridge.onStateChange(1);
                });
                player.on('pause', function() {
                    if (window.AndroidBridge && window.AndroidBridge.onStateChange) window.AndroidBridge.onStateChange(2);
                });
                player.on('timeupdate', function(data) {
                    if (window.AndroidBridge && window.AndroidBridge.onTimeUpdate) {
                        window.AndroidBridge.onTimeUpdate(data.seconds || 0, data.duration || 0);
                    }
                });
                player.on('bufferstart', function() {
                    if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(true);
                });
                player.on('bufferend', function() {
                    if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(false);
                });
                player.on('ended', function() {
                    if (window.AndroidBridge && window.AndroidBridge.onVideoCompleted) window.AndroidBridge.onVideoCompleted();
                });
            } catch(e) {
                if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
            }
        }
        
        if (window.Vimeo && window.Vimeo.Player) {
            initVimeo();
        } else {
            iframe.onload = initVimeo;
        }

        setTimeout(function() {
            if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
        }, 2200);

        function playVideo() { if (player) player.play(); }
        function pauseVideo() { if (player) player.pause(); }
        function togglePlayPause() {
            if (player) {
                player.getPaused().then(function(paused) {
                    if (paused) player.play(); else player.pause();
                }).catch(function(){});
            }
        }
        function seekTo(sec) { if (player) player.setCurrentTime(sec); }
        function seekBy(sec) {
            if (player) {
                player.getCurrentTime().then(function(cur) {
                    player.setCurrentTime(Math.max(0, cur + sec));
                }).catch(function(){});
            }
        }
        function setSpeed(rate) { if (player) player.setPlaybackRate(rate); }
        function setQuality(q) {}
        </script>
    </body>
    </html>
    """.trimIndent()
}

/**
 * Bunny CDN / Bunny Stream HTML Player
 */
private fun buildBunnyPlayerHtml(embedUrl: String, startSeconds: Int = 0): String {
    val src = if (embedUrl.contains("?")) "$embedUrl&autoplay=true&preload=true" else "$embedUrl?autoplay=true&preload=true"
    return """
    <!DOCTYPE html>
    <html>
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          * { margin: 0; padding: 0; box-sizing: border-box; }
          html, body { width: 100%; height: 100%; background: #000; overflow: hidden; }
          .bunny-container { position: relative; width: 100%; height: 100%; background: #000; overflow: hidden; }
          iframe { width: 100%; height: 100%; border: 0; }
        </style>
    </head>
    <body>
        <div class="bunny-container">
            <iframe
                id="bunnyFrame"
                src="$src"
                loading="lazy"
                allow="accelerometer;gyroscope;autoplay;encrypted-media;picture-in-picture;"
                allowfullscreen="true"
            ></iframe>
        </div>
        <script>
        if (window.AndroidBridge && window.AndroidBridge.onReady) {
            window.AndroidBridge.onReady();
        }
        function playVideo() {}
        function pauseVideo() {}
        function togglePlayPause() {}
        function seekTo(sec) {}
        function seekBy(sec) {}
        function setSpeed(rate) {}
        function setQuality(q) {}
        </script>
    </body>
    </html>
    """.trimIndent()
}

/**
 * HLS Stream Player (.m3u8) using Hls.js fallback for universal Android WebView compatibility
 */
private fun buildHlsPlayerHtml(streamUrl: String, startSeconds: Int = 0): String {
    return """
    <!DOCTYPE html>
    <html>
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          * { margin: 0; padding: 0; box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
          html, body { width: 100%; height: 100%; background: #000; overflow: hidden; }
          .video-container { position: relative; width: 100%; height: 100%; background: #000; overflow: hidden; }
          video { width: 100%; height: 100%; object-fit: contain; pointer-events: none; }
        </style>
        <script src="https://cdn.jsdelivr.net/npm/hls.js@latest"></script>
    </head>
    <body>
        <div class="video-container">
            <video id="htmlVideo" autoplay playsinline controlsList="nodownload nofullscreen noremoteplayback"></video>
        </div>
        <script>
        var video = document.getElementById('htmlVideo');
        var hlsInstance = null;

        if (video) {
            if ($startSeconds > 0) video.currentTime = $startSeconds;

            if (window.Hls && Hls.isSupported()) {
                hlsInstance = new Hls({ enableWorker: true, autoStartLoad: true });
                hlsInstance.loadSource('$streamUrl');
                hlsInstance.attachMedia(video);
                hlsInstance.on(Hls.Events.MANIFEST_PARSED, function(event, data) {
                    if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
                    try { video.play(); } catch(e){}
                    if (data && data.levels && data.levels.length > 0) {
                        var list = ['auto'];
                        data.levels.forEach(function(l) {
                            if (l.height) list.push(l.height + 'p');
                        });
                        if (window.AndroidBridge && window.AndroidBridge.onAvailableQualities) {
                            window.AndroidBridge.onAvailableQualities(JSON.stringify(list));
                        }
                    }
                });
                hlsInstance.on(Hls.Events.ERROR, function(event, data) {
                    if (data.fatal) {
                        if (data.type === Hls.ErrorTypes.NETWORK_ERROR) {
                            hlsInstance.startLoad();
                        } else if (data.type === Hls.ErrorTypes.MEDIA_ERROR) {
                            hlsInstance.recoverMediaError();
                        } else {
                            hlsInstance.destroy();
                        }
                    }
                });
            } else if (video.canPlayType('application/vnd.apple.mpegurl')) {
                video.src = '$streamUrl';
                video.onloadedmetadata = function() {
                    if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
                    try { video.play(); } catch(e){}
                };
            } else {
                video.src = '$streamUrl';
            }

            video.onplay = function() {
                if (window.AndroidBridge && window.AndroidBridge.onStateChange) window.AndroidBridge.onStateChange(1);
            };
            video.onpause = function() {
                if (window.AndroidBridge && window.AndroidBridge.onStateChange) window.AndroidBridge.onStateChange(2);
                if (window.AndroidBridge && window.AndroidBridge.onPositionSnapshot) window.AndroidBridge.onPositionSnapshot(video.currentTime);
            };
            video.ontimeupdate = function() {
                if (window.AndroidBridge && window.AndroidBridge.onTimeUpdate) {
                    window.AndroidBridge.onTimeUpdate(video.currentTime, video.duration || 0);
                }
            };
            video.onwaiting = function() {
                if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(true);
            };
            video.onplaying = function() {
                if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(false);
            };
            video.onended = function() {
                if (window.AndroidBridge && window.AndroidBridge.onVideoCompleted) window.AndroidBridge.onVideoCompleted();
            };
        }

        setTimeout(function() {
            if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
        }, 2200);

        function seekTo(sec) { if (video) video.currentTime = Math.max(0, sec); }
        function seekBy(sec) {
            if (video) {
                var cur = video.currentTime || 0;
                var dur = video.duration || 0;
                var next = Math.max(0, cur + sec);
                if (dur > 0 && next > dur) next = dur;
                video.currentTime = next;
            }
        }
        function setSpeed(rate) { if (video) video.playbackRate = rate; }
        function setQuality(q) {
            if (hlsInstance && hlsInstance.levels) {
                if (q === 'auto') {
                    hlsInstance.currentLevel = -1;
                } else {
                    var targetH = parseInt(q.replace('p', ''));
                    var found = -1;
                    hlsInstance.levels.forEach(function(l, idx) {
                        if (l.height === targetH) found = idx;
                    });
                    if (found !== -1) hlsInstance.currentLevel = found;
                }
            }
        }
        function playVideo() { if (video) video.play(); }
        function pauseVideo() { if (video) video.pause(); }
        function togglePlayPause() {
            if (video) {
                if (video.paused) video.play(); else video.pause();
            }
        }
        </script>
    </body>
    </html>
    """.trimIndent()
}

/**
 * Direct Video HTML5 Player (MP4, WebM, OGG, MOV, generic direct stream)
 */
private fun buildDirectHtml5PlayerHtml(videoUrl: String, startSeconds: Int = 0): String {
    return """
    <!DOCTYPE html>
    <html>
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          * { margin: 0; padding: 0; box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
          html, body { width: 100%; height: 100%; background: #000; overflow: hidden; }
          .video-container {
            position: relative;
            width: 100%;
            height: 100%;
            background: #000;
            overflow: hidden;
          }
          video {
            width: 100%;
            height: 100%;
            object-fit: contain;
            pointer-events: none;
          }
        </style>
    </head>
    <body>
        <div class="video-container">
            <video
                id="htmlVideo"
                autoplay
                playsinline
                controlsList="nodownload nofullscreen noremoteplayback"
            >
                <source src="$videoUrl">
                Your device does not support this video format.
            </video>
        </div>
        <script>
        var video = document.getElementById('htmlVideo');
        if (video) {
            if ($startSeconds > 0) video.currentTime = $startSeconds;
            video.onloadeddata = function() {
                if (window.AndroidBridge && window.AndroidBridge.onReady) {
                    window.AndroidBridge.onReady();
                }
                try { video.play(); } catch(e){}
            };
            video.onplay = function() {
                if (window.AndroidBridge && window.AndroidBridge.onStateChange) window.AndroidBridge.onStateChange(1);
            };
            video.onpause = function() {
                if (window.AndroidBridge && window.AndroidBridge.onStateChange) window.AndroidBridge.onStateChange(2);
                if (window.AndroidBridge && window.AndroidBridge.onPositionSnapshot) window.AndroidBridge.onPositionSnapshot(video.currentTime);
            };
            video.ontimeupdate = function() {
                if (window.AndroidBridge && window.AndroidBridge.onTimeUpdate) {
                    window.AndroidBridge.onTimeUpdate(video.currentTime, video.duration || 0);
                }
            };
            video.onwaiting = function() {
                if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(true);
            };
            video.onplaying = function() {
                if (window.AndroidBridge && window.AndroidBridge.onBuffering) window.AndroidBridge.onBuffering(false);
            };
            video.onended = function() {
                if (window.AndroidBridge && window.AndroidBridge.onVideoCompleted) window.AndroidBridge.onVideoCompleted();
            };
        }

        setTimeout(function() {
            if (window.AndroidBridge && window.AndroidBridge.onReady) window.AndroidBridge.onReady();
        }, 2200);

        function seekTo(sec) { if (video) video.currentTime = Math.max(0, sec); }
        function seekBy(sec) {
            if (video) {
                var cur = video.currentTime || 0;
                var dur = video.duration || 0;
                var next = Math.max(0, cur + sec);
                if (dur > 0 && next > dur) next = dur;
                video.currentTime = next;
            }
        }
        function setSpeed(rate) { if (video) video.playbackRate = rate; }
        function setQuality(q) {}
        function playVideo() { if (video) video.play(); }
        function pauseVideo() { if (video) video.pause(); }
        function togglePlayPause() {
            if (video) {
                if (video.paused) video.play(); else video.pause();
            }
        }
        </script>
    </body>
    </html>
    """.trimIndent()
}

/**
 * Google Drive HTML Player (Cropped top header)
 */
private fun buildGoogleDrivePlayerHtml(fileId: String, startSeconds: Int = 0): String {
    val drivePreviewUrl = "https://drive.google.com/file/d/$fileId/preview"
    return """
    <!DOCTYPE html>
    <html>
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          * { margin: 0; padding: 0; box-sizing: border-box; }
          html, body { width: 100%; height: 100%; background: #000; overflow: hidden; }
          .drive-container {
            position: relative;
            width: 100%;
            height: 100%;
            background: #000;
            overflow: hidden;
          }
          .drive-container iframe {
            position: absolute;
            top: -58px;
            left: 0;
            width: 100%;
            height: calc(100% + 58px);
            border: 0;
            pointer-events: none;
          }
        </style>
    </head>
    <body>
        <div class="drive-container">
            <iframe
                id="driveFrame"
                src="$drivePreviewUrl"
                allow="accelerometer; autoplay; encrypted-media; gyroscope; picture-in-picture"
                frameborder="0"
            ></iframe>
        </div>
        <script>
        if (window.AndroidBridge && window.AndroidBridge.onReady) {
            window.AndroidBridge.onReady();
        }
        function playVideo() {}
        function pauseVideo() {}
        function togglePlayPause() {}
        function seekTo(sec) {}
        function seekBy(sec) {}
        function setSpeed(rate) {}
        function setQuality(q) {}
        </script>
    </body>
    </html>
    """.trimIndent()
}

/**
 * Telegram HTML Player (Embed widget)
 */
private fun buildTelegramPlayerHtml(url: String, startSeconds: Int = 0): String {
    val embedUrl = if (url.contains("?embed=1")) url else if (url.contains("?")) "$url&embed=1" else "$url?embed=1"
    return """
    <!DOCTYPE html>
    <html>
    <head>
        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
        <style>
          * { margin: 0; padding: 0; box-sizing: border-box; }
          html, body { width: 100%; height: 100%; background: #000; overflow: hidden; }
          .tg-container {
            position: relative;
            width: 100%;
            height: 100%;
            background: #000;
            overflow: hidden;
          }
          .tg-container iframe {
            position: absolute;
            top: -46px;
            left: 0;
            width: 100%;
            height: calc(100% + 90px);
            border: 0;
            pointer-events: none;
          }
        </style>
    </head>
    <body>
        <div class="tg-container">
            <iframe
                id="tgFrame"
                src="$embedUrl"
                frameborder="0"
                allow="autoplay; encrypted-media"
            ></iframe>
        </div>
        <script>
        if (window.AndroidBridge && window.AndroidBridge.onReady) {
            window.AndroidBridge.onReady();
        }
        function playVideo() {}
        function pauseVideo() {}
        function togglePlayPause() {}
        function seekTo(sec) {}
        function seekBy(sec) {}
        function setSpeed(rate) {}
        function setQuality(q) {}
        </script>
    </body>
    </html>
    """.trimIndent()
}

// -------------------------------------------------------------
// HELPER URL MATCHERS & EXTRACTORS
// -------------------------------------------------------------

fun extractYouTubeVideoId(url: String): String? {
    if (url.isBlank()) return null
    val clean = url.trim()
    if (clean.length == 11 && !clean.contains("/") && !clean.contains(".") && !clean.contains("?") && !clean.contains("&")) {
        return clean
    }
    val patterns = listOf(
        "(?:youtu\\.be\\/)([a-zA-Z0-9_-]{11})".toRegex(),
        "(?:[?&]v=)([a-zA-Z0-9_-]{11})".toRegex(),
        "(?:embed\\/)([a-zA-Z0-9_-]{11})".toRegex(),
        "(?:shorts\\/)([a-zA-Z0-9_-]{11})".toRegex(),
        "(?:live\\/)([a-zA-Z0-9_-]{11})".toRegex()
    )
    for (p in patterns) {
        val m = p.find(clean)
        if (m != null) return m.groupValues[1]
    }
    if (clean.contains("youtu.be/")) {
        val id = clean.substringAfter("youtu.be/").substringBefore("?").substringBefore("&").substringBefore("/").take(11)
        if (id.length == 11) return id
    }
    if (clean.contains("v=")) {
        val id = clean.substringAfter("v=").substringBefore("&").substringBefore("#").substringBefore("/").take(11)
        if (id.length == 11) return id
    }
    return null
}

fun extractVimeoVideoId(url: String): String? {
    if (url.isBlank()) return null
    val clean = url.trim()
    if (!clean.contains("vimeo.com")) return null
    val regex = "vimeo\\.com/(?:video/|channels/[^/]+/|)(\\d+)".toRegex()
    return regex.find(clean)?.groupValues?.getOrNull(1)
}

fun isBunnyEmbedUrl(url: String): Boolean {
    if (url.isBlank()) return false
    val clean = url.trim().lowercase()
    return clean.contains("iframe.mediadelivery.net") || clean.contains("video.bunnycdn.com")
}

fun isHlsStreamUrl(url: String): Boolean {
    if (url.isBlank()) return false
    val clean = url.trim().lowercase()
    return clean.contains(".m3u8") || clean.contains("application/x-mpegurl")
}

fun extractGoogleDriveFileId(url: String): String? {
    if (url.isBlank()) return null
    val clean = url.trim()
    if (!clean.contains("drive.google.com") && !clean.contains("docs.google.com")) return null
    val matchFileD = "/file/d/([a-zA-Z0-9_-]+)".toRegex().find(clean)
    if (matchFileD != null) return matchFileD.groupValues[1]
    val matchIdParam = "[?&]id=([a-zA-Z0-9_-]+)".toRegex().find(clean)
    if (matchIdParam != null) return matchIdParam.groupValues[1]
    return null
}

fun isTelegramVideoUrl(url: String): Boolean {
    if (url.isBlank()) return false
    val clean = url.trim().lowercase()
    return clean.contains("t.me/") || clean.contains("telegram.me/")
}

fun isArchiveOrgUrl(url: String): Boolean {
    if (url.isBlank()) return false
    val clean = url.trim().lowercase()
    return clean.contains("archive.org/") || clean.contains("/items/") || clean.matches(".*ia[0-9]+\\.us\\.archive\\.org/.*".toRegex())
}
