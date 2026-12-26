package com.example.ui.student

import android.app.Activity
import androidx.compose.ui.zIndex
import com.example.ui.auth.AuthScreen
import android.content.Intent
import android.graphics.BlurMaskFilter
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.Icons
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import android.os.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Laptop
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Upload
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CheckCircleOutline
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.Visibility
import java.io.File
import kotlinx.coroutines.delay
import java.util.Locale
import com.example.data.model.CourseEpisode
import com.example.data.model.HighlightItem
import com.example.data.model.StoreApp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.ExperimentalFoundationApi
import com.example.ui.components.InAppCourseVideoPlayer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.firebase.AuthState
import com.example.data.local.LocalStore
import com.example.data.model.AppNotification
import com.example.data.model.Course
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentSuccess
import com.example.ui.theme.AppColors
import com.example.ui.theme.BrandDeepIndigo
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.IOS27LiquidActionButton
import com.example.ui.theme.IOS27LiquidFooterDock
import com.example.ui.theme.IOS27LiquidTokens
import com.example.ui.theme.ios27LiquidBackground
import com.example.ui.theme.liquidGlassFrost
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.StudentTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentScreen(viewModel: AppViewModel) {
    val context = LocalContext.current
    val currentTab by viewModel.studentActiveTab.collectAsState()
    val authState by viewModel.authState.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    val adminSettings by viewModel.adminSettings.collectAsState()
    val courses by viewModel.courses.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val promotions by viewModel.promotions.collectAsState()
    val liveSession by viewModel.liveSession.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val userOwnedCourses by viewModel.userOwnedCourses.collectAsState()
    val readNotificationIds by viewModel.readNotificationIds.collectAsState()
    val localStore = remember { LocalStore(context) }
    val clearedNotificationIds by viewModel.clearedNotificationIds.collectAsState()
    val notificationsClearedTime by viewModel.notificationsClearedTime.collectAsState()

    val selectedCourseForDetail by viewModel.selectedCourseForDetail.collectAsState()
    val floatingPlayer by viewModel.floatingPlayerState.collectAsState()
    val selectedCourseForPayment by viewModel.selectedCourseForPayment.collectAsState()
    val showEditProfileDialog by viewModel.showEditProfileDialog.collectAsState()
    val showPolicyDialog by viewModel.showPolicyDialog.collectAsState()
    val showNotificationSheet by viewModel.showNotificationSheet.collectAsState()
    val showCreatorQuizDialog by viewModel.showCreatorQuizDialog.collectAsState()
    val showSupportChatDialog by viewModel.showSupportChatDialog.collectAsState()
    val showWatchHistoryDialog by viewModel.showWatchHistoryDialog.collectAsState()
    val showUpdateDialog by viewModel.showUpdateDialog.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()

    var selectedEpisodeForPlay by remember { mutableStateOf<CourseEpisode?>(null) }
    var selectedAppForBuy by remember { mutableStateOf<StoreApp?>(null) }
    var selectedAppForInsideView by remember { mutableStateOf<StoreApp?>(null) }
    // Notification deep-link (app_<id>/software_<id>): app ke andar hi detail khule
    val deepLinkApp by viewModel.selectedAppForDetail.collectAsState()
    LaunchedEffect(deepLinkApp) {
        val app = deepLinkApp
        if (app != null) {
            selectedAppForInsideView = app
            viewModel.studentActiveTab.value =
                if (app.isSoftware) StudentTab.SOFTWARE else StudentTab.APPS
        }
    }
    val selectedAppForPayment by viewModel.selectedAppForPayment.collectAsState()
    var previewScreenshotUrl by remember { mutableStateOf<String?>(null) }
    val coursePaymentDiscountedPrice by viewModel.coursePaymentDiscountedPrice.collectAsState()
    val coursePaymentCouponQr by viewModel.coursePaymentCouponQr.collectAsState()
    val appPaymentDiscountedPrice by viewModel.appPaymentDiscountedPrice.collectAsState()
    val appPaymentCouponQr by viewModel.appPaymentCouponQr.collectAsState()
    val showAuthPromptForPurchase by viewModel.showAuthPromptForPurchase.collectAsState()

    val selectedHighlightForReel by viewModel.selectedHighlightForReel.collectAsState()
    val showAllHighlightsReel by viewModel.showAllHighlightsReel.collectAsState()
    val showAllHighlightsSection by viewModel.showAllHighlightsSection.collectAsState()
    val highlights by viewModel.highlights.collectAsState()
    val likedHighlights by viewModel.likedHighlights.collectAsState()

    var isSearchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val currentUser = (authState as? AuthState.Authenticated)?.user

    // Resume pending purchase automatically once user logs in or signs up
    LaunchedEffect(currentUser) {
        if (currentUser != null) {
            viewModel.resumePendingPurchaseIfAny()
        }
    }

    // Intercept course payment if user is not logged in
    LaunchedEffect(selectedCourseForPayment, currentUser) {
        if (selectedCourseForPayment != null && currentUser == null) {
            val c = selectedCourseForPayment
            viewModel.selectedCourseForPayment.value = null
            if (c != null) {
                viewModel.setPendingCoursePurchase(c)
            }
        }
    }

    // Intercept app payment if user is not logged in
    LaunchedEffect(selectedAppForPayment, currentUser) {
        if (selectedAppForPayment != null && currentUser == null) {
            val a = selectedAppForPayment
            viewModel.selectedAppForPayment.value = null
            if (a != null) {
                viewModel.setPendingAppPurchase(a)
            }
        }
    }

    LaunchedEffect(currentUser?.uid) {
        viewModel.refreshUserQuizPoints()
        viewModel.loadWatchHistory()
    }

    LaunchedEffect(appSettings.latestVersionName, appSettings.isUpdateForce) {
        val currentAppVersion = com.example.BuildConfig.VERSION_NAME
        if (appSettings.latestVersionName.isNotBlank() &&
            appSettings.latestVersionName != currentAppVersion &&
            appSettings.isUpdateForce &&
            appSettings.updateDownloadUrl.isNotBlank()
        ) {
            viewModel.showUpdateDialog.value = true
        }
    }

    // Step-by-step Back Navigation: maintains tab history, closes modals, sheets, search & sub-screens in reverse order
    val tabHistory = remember { mutableStateListOf<StudentTab>(StudentTab.HOME) }
    var lastBackPressTime by remember { mutableStateOf(0L) }

    val focusManager = LocalFocusManager.current

    fun switchTab(target: StudentTab) {
        focusManager.clearFocus()
        if (currentTab != target) {
            tabHistory.add(target)
            viewModel.studentActiveTab.value = target
        }
    }

    BackHandler(enabled = true) {
        focusManager.clearFocus()
        when {
            showAuthPromptForPurchase -> {
                viewModel.clearPendingPurchase()
            }
            showAllHighlightsSection -> {
                viewModel.showAllHighlightsSection.value = false
            }
            showAllHighlightsReel || selectedHighlightForReel != null -> {
                viewModel.showAllHighlightsReel.value = false
                viewModel.selectedHighlightForReel.value = null
            }
            previewScreenshotUrl != null -> {
                previewScreenshotUrl = null
            }
            selectedCourseForPayment != null -> {
                viewModel.selectedCourseForPayment.value = null
                viewModel.coursePaymentDiscountedPrice.value = null
                viewModel.coursePaymentCouponQr.value = null
            }
            selectedAppForPayment != null -> {
                viewModel.selectedAppForPayment.value = null
                viewModel.appPaymentDiscountedPrice.value = null
                viewModel.appPaymentCouponQr.value = null
            }
            selectedAppForBuy != null -> {
                selectedAppForBuy = null
            }
            selectedCourseForDetail != null -> {
                val c = selectedCourseForDetail
                if (c != null) {
                    if (!isOnline) {
                        viewModel.showToast("You're offline. Connect to internet to play course videos.")
                    } else {
                        val activeEp = selectedEpisodeForPlay ?: c.episodes.firstOrNull()
                        val activeVid = activeEp?.videoUrl ?: c.effectiveVideoUrl
                        if (activeVid.isNotEmpty()) {
                            val currentFp = viewModel.floatingPlayerState.value
                            val sharedWv = currentFp?.sharedWebView
                            (sharedWv?.parent as? ViewGroup)?.removeView(sharedWv)
                            viewModel.floatingPlayerState.value = com.example.ui.viewmodel.FloatingPlayerState(
                                course = c,
                                episode = activeEp,
                                videoUrl = activeVid,
                                initialPositionSec = currentFp?.initialPositionSec ?: 0L,
                                isPlaying = true,
                                sharedWebView = sharedWv
                            )
                        }
                    }
                }
                viewModel.selectedCourseForDetail.value = null
                selectedEpisodeForPlay = null
            }
            selectedAppForInsideView != null -> {
                selectedAppForInsideView = null
            }
            showCreatorQuizDialog -> {
                viewModel.showCreatorQuizDialog.value = false
                viewModel.refreshUserQuizPoints()
            }
            showSupportChatDialog -> {
                viewModel.showSupportChatDialog.value = false
            }
            showWatchHistoryDialog -> {
                viewModel.showWatchHistoryDialog.value = false
            }
            showNotificationSheet -> {
                viewModel.showNotificationSheet.value = false
            }
            showEditProfileDialog -> {
                viewModel.showEditProfileDialog.value = false
            }
            showPolicyDialog -> {
                viewModel.showPolicyDialog.value = false
            }
            showUpdateDialog -> {
                viewModel.showUpdateDialog.value = false
            }
            isSearchExpanded || searchQuery.isNotBlank() -> {
                isSearchExpanded = false
                searchQuery = ""
            }
            tabHistory.size > 1 -> {
                tabHistory.removeAt(tabHistory.lastIndex)
                viewModel.studentActiveTab.value = tabHistory.last()
            }
            currentTab != StudentTab.HOME -> {
                tabHistory.clear()
                tabHistory.add(StudentTab.HOME)
                viewModel.studentActiveTab.value = StudentTab.HOME
            }
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressTime < 2000L) {
                    (context as? Activity)?.finish()
                } else {
                    lastBackPressTime = now
                    viewModel.showToast("Press back again to exit")
                }
            }
        }
    }

    // Compute unread notifications strictly for students (excluding admin notifications, old notifications for new users, and cleared notifications)
    val userNotifications = remember(notifications, currentUser, clearedNotificationIds, notificationsClearedTime) {
        val email = currentUser?.email ?: ""
        val uid = currentUser?.uid ?: ""
        val joinedTime = localStore.getUserJoinedTimestamp(uid)
        val installTime = localStore.getAppFirstInstallTime()
        val minAllowedTime = if (joinedTime > 0) joinedTime else installTime
        val clearedIds = localStore.getClearedNotificationIds(uid)
        val clearedTime = localStore.getNotificationsClearedTimestamp(uid)

        notifications.filter { notif ->
            // Exclude admin notifications
            if (notif.targetType == "ADMIN") return@filter false
            if (notif.message.contains("Payment Verification Request", ignoreCase = true) ||
                notif.message.contains("Please review and approve", ignoreCase = true)) return@filter false

            // Bina login aur bina sign up walo ko sirf update wale notifications dena
            if (currentUser == null) {
                val isUpdate = notif.link.contains("update", ignoreCase = true) ||
                    notif.link.startsWith("app_update", ignoreCase = true) ||
                    notif.message.contains("update", ignoreCase = true) ||
                    notif.message.contains("version", ignoreCase = true) ||
                    notif.message.contains("new release", ignoreCase = true) ||
                    notif.link.contains("download", ignoreCase = true)
                if (!isUpdate) return@filter false
            }

            val isForMe = notif.targetType == "ALL" ||
                (notif.targetType == "SINGLE" && (
                    notif.targetEmail.equals(email, ignoreCase = true) ||
                    (uid.isNotBlank() && notif.targetUserId == uid)
                ))
            if (!isForMe) return@filter false

            // Rule: New user ko old broadcast notification show na ho
            if (notif.targetType == "ALL" && notif.timestamp < (minAllowedTime - 30_000L)) {
                return@filter false
            }

            // Exclude cleared notifications
            if (clearedIds.contains(notif.id) || clearedNotificationIds.contains(notif.id)) return@filter false
            if (clearedTime > 0 && notif.timestamp <= clearedTime) return@filter false
            if (notificationsClearedTime > 0 && notif.timestamp <= notificationsClearedTime) return@filter false

            true
        }
    }
    val unreadCount = userNotifications.count { !readNotificationIds.contains(it.id) }
    val isDark = AppColors.isDark

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .ios27LiquidBackground(isDark)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ================= 1. HEADER (iOS 27 Liquid Glass - 80% to 40% Gradient with Frost Blur) =================
            if (selectedAppForInsideView == null && currentTab != StudentTab.PROFILE) {
                val header80Color = if (isDark) Color(0xCC0E1022) else Color(0xCCFFFFFF)
                val header40Color = if (isDark) Color(0x660E1022) else Color(0x66FFFFFF)

                Surface(
                    color = Color.Transparent,
                    shadowElevation = 0.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(header80Color, header40Color)
                            )
                        )
                        .drawBehind {
                            // Frost blur specular glass reflection sheen on top
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x35FFFFFF),
                                        Color(0x0AFFFFFF),
                                        Color.Transparent
                                    ),
                                    startY = 0f,
                                    endY = 32.dp.toPx()
                                )
                            )
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (currentTab == StudentTab.HOME) {
                                // HOME TAB HEADER: Left corner Profile Pic + "Hi, {userName}"
                                val userName = currentUser?.name?.ifBlank { "User" } ?: "User"
                                val userAvatarUri by viewModel.userAvatar.collectAsState()

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEDE9FE))
                                            .border(1.5.dp, BrandPrimary.copy(alpha = 0.5f), CircleShape)
                                            .clickable { switchTab(StudentTab.PROFILE) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (userAvatarUri.isNotEmpty()) {
                                            coil.compose.AsyncImage(
                                                model = userAvatarUri,
                                                contentDescription = "Profile Picture",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = "Profile",
                                                tint = BrandPrimary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Hi, $userName",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AppColors.textPrimary
                                    )
                                }

                                // Right corner: Theme toggle, Search icon, Notification icon!
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // 0. Quick Dark / Light Theme Toggle
                                    val isDark = AppColors.isDark
                                    IconButton(
                                        onClick = { viewModel.toggleTheme(isDark) },
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isDark) com.example.ui.theme.ThemeSunIcon else com.example.ui.theme.ThemeMoonIcon,
                                            contentDescription = "Toggle Theme",
                                            tint = if (isDark) Color(0xFFFFD166) else AppColors.textPrimary,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }

                                    // 1. Search Icon FIRST
                                    IconButton(
                                        onClick = {
                                            isSearchExpanded = !isSearchExpanded
                                            if (!isSearchExpanded) searchQuery = ""
                                        },
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                                            contentDescription = "Search",
                                            tint = AppColors.textPrimary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }

                                    // 2. Notification Icon SECOND
                                    IconButton(
                                        onClick = {
                                            viewModel.showNotificationSheet.value = true
                                            viewModel.markAllNotificationsRead()
                                        },
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        if (unreadCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(
                                                        containerColor = AccentCoral,
                                                        contentColor = Color.White
                                                    ) {
                                                        Text("$unreadCount", fontSize = 9.sp)
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    Icons.Default.Notifications,
                                                    contentDescription = "Notifications",
                                                    tint = AppColors.textPrimary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        } else {
                                            Icon(
                                                Icons.Default.Notifications,
                                                contentDescription = "Notifications",
                                                tint = AppColors.textPrimary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            } else {
                                // SECONDARY TABS HEADER (Course, Apps, Me):
                                // Left: Back Navigation Icon
                                IconButton(
                                    onClick = {
                                        if (tabHistory.size > 1) {
                                            tabHistory.removeAt(tabHistory.lastIndex)
                                            viewModel.studentActiveTab.value = tabHistory.last()
                                        } else {
                                            viewModel.studentActiveTab.value = StudentTab.HOME
                                        }
                                    },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = AppColors.textPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                // Center: Section Name
                                val headerTitle = when (currentTab) {
                                    StudentTab.APPS -> "Apps"
                                    StudentTab.SOFTWARE -> "Software"
                                    StudentTab.COURSES -> "Course"
                                    StudentTab.PROFILE -> "Me"
                                    else -> ""
                                }
                                Text(
                                    text = headerTitle,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AppColors.textPrimary
                                )

                                // Right: Search icon
                                IconButton(
                                    onClick = {
                                        isSearchExpanded = !isSearchExpanded
                                        if (!isSearchExpanded) searchQuery = ""
                                    },
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSearchExpanded) Icons.Default.Close else Icons.Default.Search,
                                        contentDescription = "Search",
                                        tint = AppColors.textPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }

                        // Expandable Live Search Bar
                        AnimatedVisibility(visible = isSearchExpanded) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    when (currentTab) {
                                        StudentTab.APPS -> "Search apps, tools..."
                                        StudentTab.SOFTWARE -> "Search software, PC tools..."
                                        StudentTab.COURSES -> "Search courses & lessons..."
                                        else -> "Search all courses & apps..."
                                    },
                                    fontSize = 13.sp
                                )
                            },
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = null, tint = BrandPrimary)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
                                    }
                                }
                            },
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandPrimary,
                                unfocusedBorderColor = if (AppColors.isDark) Color(0x35818CF8) else Color(0x256366F1),
                                focusedContainerColor = if (AppColors.isDark) Color(0xD016182E) else Color(0xF2FFFFFF),
                                unfocusedContainerColor = if (AppColors.isDark) Color(0xD016182E) else Color(0xF2FFFFFF),
                                focusedTextColor = AppColors.textPrimary,
                                unfocusedTextColor = AppColors.textPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            }

            // ================= 2. MAIN CONTENT AREA =================
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (currentTab) {
                    StudentTab.HOME -> StudentHomeTab(
                        promotions = promotions,
                        categories = categories,
                        courses = courses,
                        userOwnedCourses = userOwnedCourses,
                        liveSession = liveSession,
                        viewModel = viewModel,
                        externalSearch = searchQuery,
                        onEpisodeClick = { course, ep ->
                            selectedEpisodeForPlay = ep
                            viewModel.selectedCourseForDetail.value = course
                        },
                        onAppClick = { app ->
                            selectedAppForInsideView = app
                            switchTab(StudentTab.APPS)
                        },
                        onSwitchTab = { switchTab(it) }
                    )
                    StudentTab.COURSES -> StudentCoursesTab(
                        courses = courses,
                        categories = categories,
                        userOwnedCourses = userOwnedCourses,
                        viewModel = viewModel,
                        isOnline = isOnline,
                        externalSearch = searchQuery,
                        onBuyCourseClick = { course ->
                            if (currentUser == null) {
                                viewModel.setPendingCoursePurchase(course)
                            } else {
                                viewModel.coursePaymentDiscountedPrice.value = null
                                viewModel.coursePaymentCouponQr.value = null
                                viewModel.selectedCourseForPayment.value = course
                            }
                        },
                        onEpisodeClick = { course, ep ->
                            selectedEpisodeForPlay = ep
                            viewModel.selectedCourseForDetail.value = course
                        }
                    )
                    StudentTab.APPS -> StudentAppsTab(
                        viewModel = viewModel,
                        context = context,
                        externalSearch = searchQuery,
                        selectedAppForInsideView = selectedAppForInsideView,
                        userOwnedCourses = userOwnedCourses,
                        isOnline = isOnline,
                        isSoftwareMode = false,
                        onSelectApp = { app -> selectedAppForInsideView = app },
                        onBackFromInsideView = { selectedAppForInsideView = null },
                        onBuyAppClick = { app ->
                            if (currentUser == null) {
                                viewModel.setPendingAppPurchase(app)
                            } else {
                                viewModel.appPaymentDiscountedPrice.value = null
                                viewModel.appPaymentCouponQr.value = null
                                viewModel.selectedAppForPayment.value = app
                            }
                        },
                        onApplyCouponDiscount = { app, discounted, qr ->
                            if (currentUser == null) {
                                viewModel.setPendingAppPurchase(app, discounted, qr)
                            } else {
                                viewModel.appPaymentDiscountedPrice.value = discounted
                                viewModel.appPaymentCouponQr.value = qr
                                viewModel.selectedAppForPayment.value = app
                            }
                        }
                    )
                    StudentTab.SOFTWARE -> StudentAppsTab(
                        viewModel = viewModel,
                        context = context,
                        externalSearch = searchQuery,
                        selectedAppForInsideView = selectedAppForInsideView,
                        userOwnedCourses = userOwnedCourses,
                        isOnline = isOnline,
                        isSoftwareMode = true,
                        onSelectApp = { app -> selectedAppForInsideView = app },
                        onBackFromInsideView = { selectedAppForInsideView = null },
                        onBuyAppClick = { app ->
                            if (currentUser == null) {
                                viewModel.setPendingAppPurchase(app)
                            } else {
                                viewModel.appPaymentDiscountedPrice.value = null
                                viewModel.appPaymentCouponQr.value = null
                                viewModel.selectedAppForPayment.value = app
                            }
                        },
                        onApplyCouponDiscount = { app, discounted, qr ->
                            if (currentUser == null) {
                                viewModel.setPendingAppPurchase(app, discounted, qr)
                            } else {
                                viewModel.appPaymentDiscountedPrice.value = discounted
                                viewModel.appPaymentCouponQr.value = qr
                                viewModel.selectedAppForPayment.value = app
                            }
                        }
                    )
                    StudentTab.PROFILE -> {
                        if (currentUser == null) {
                            AuthScreen(
                                viewModel = viewModel,
                                onDismiss = {
                                    switchTab(StudentTab.HOME)
                                }
                            )
                        } else {
                            StudentProfileTab(
                                user = currentUser,
                                courses = courses,
                                userOwnedCourses = userOwnedCourses,
                                supportLink = appSettings.supportLink,
                                viewModel = viewModel,
                                appSettings = appSettings,
                                onEpisodeClick = { course: Course, ep: CourseEpisode? ->
                                    selectedEpisodeForPlay = ep
                                    viewModel.selectedCourseForDetail.value = course
                                },
                                onAppClick = { app ->
                                    selectedAppForInsideView = app
                                    switchTab(StudentTab.APPS)
                                },
                                onSwitchTab = { switchTab(it) }
                            )
                        }
                    }
                }
            }
        }

        // ================= 3. FLOATING FOOTER DOCK (Fully iOS 27 Liquid Glass) =================
        IOS27LiquidFooterDock(
            currentTab = currentTab,
            onTabSelected = { targetTab ->
                // Pop-to-root: footer se section select karte hi detail se
                // bahar usi section ki list par (wahi tab dobara dabane par bhi)
                focusManager.clearFocus()
                selectedAppForInsideView = null
                selectedAppForBuy = null
                selectedEpisodeForPlay = null
                viewModel.selectedCourseForDetail.value = null
                viewModel.selectedAppForDetail.value = null
                isSearchExpanded = false
                searchQuery = ""
                if (currentTab == targetTab) {
                    tabHistory.clear()
                    tabHistory.add(targetTab)
                }
                switchTab(targetTab)
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    val showDeviceConflictDialog by viewModel.showDeviceConflictDialog.collectAsState()
    if (showDeviceConflictDialog) {
        AlertDialog(
            onDismissRequest = { },
            icon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = BrandPrimary,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Your account logged in to another device",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Your account was logged in on a different device. For security, you have been automatically logged out from this device.",
                    fontSize = 14.sp,
                    color = AppColors.textSecondary,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.showDeviceConflictDialog.value = false
                        viewModel.showAuthPromptForPurchase.value = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Login Back", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        viewModel.showDeviceConflictDialog.value = false
                        viewModel.showAuthPromptForPurchase.value = true
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Sign Up", fontWeight = FontWeight.SemiBold, color = AppColors.textPrimary)
                }
            }
        )
    }

    // Direct Course Detail View (Issue 3: Direct open, no slide-up bottom-sheet animation)
    if (selectedCourseForDetail != null) {
        val course = selectedCourseForDetail!!
        val isOwned = userOwnedCourses.contains(course.id) || (course.price <= 0.0 && !course.isComingSoon)

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.background),
            color = AppColors.background
        ) {
            CourseDetailContent(
                course = course,
                isOwned = isOwned,
                initialSelectedEpisode = selectedEpisodeForPlay,
                onClose = {
                    viewModel.selectedCourseForDetail.value = null
                    selectedEpisodeForPlay = null
                },
                onBuyClick = {
                    if (currentUser == null) {
                        viewModel.setPendingCoursePurchase(course)
                    } else {
                        selectedEpisodeForPlay = null
                        viewModel.coursePaymentDiscountedPrice.value = null
                        viewModel.coursePaymentCouponQr.value = null
                        viewModel.selectedCourseForPayment.value = course
                    }
                },
                onApplyCouponDiscount = { discounted, qr ->
                    if (currentUser == null) {
                        viewModel.setPendingCoursePurchase(course, discounted?.toDouble(), qr)
                    } else {
                        viewModel.coursePaymentDiscountedPrice.value = discounted?.toDouble()
                        viewModel.coursePaymentCouponQr.value = qr
                        viewModel.selectedCourseForPayment.value = course
                    }
                },
                viewModel = viewModel,
                context = context
            )
        }
    }

    // Floating Mini Video Player (Issue 6: Default bottom-right corner, 4-corner snap, smooth drag, play/pause + close)
    if (selectedCourseForDetail == null && floatingPlayer != null) {
        FloatingMiniVideoPlayer(
            floating = floatingPlayer!!,
            onRestore = {
                val c = floatingPlayer!!.course
                val ep = floatingPlayer!!.episode
                val sharedWv = floatingPlayer!!.sharedWebView
                val epKey = ep?.id?.ifEmpty { floatingPlayer!!.videoUrl } ?: floatingPlayer!!.videoUrl

                // Query exact current playback position from video element before restoring to normal screen
                sharedWv?.evaluateJavascript(
                    """
                    (function(){
                        try {
                            if (typeof window.getPlaybackInfo === 'function') return window.getPlaybackInfo();
                            var v = (typeof currentVideoEl !== 'undefined' && currentVideoEl) ? currentVideoEl : document.querySelector('video');
                            if (v) return (v.currentTime || 0) + ',' + (v.duration || 0);
                            if (typeof window.lastYtCurrentTime !== 'undefined') return (window.lastYtCurrentTime || 0) + ',' + (window.lastYtDuration || 0);
                            return '0,0';
                        } catch(e) { return '0,0'; }
                    })();
                    """.trimIndent()
                ) { posStr ->
                    val cleanStr = posStr?.trim('"', ' ', '\'') ?: ""
                    val parts = cleanStr.split(",")
                    val curPos = parts.getOrNull(0)?.toFloatOrNull()?.toLong() ?: 0L
                    if (curPos > 0) {
                        viewModel.savePlaybackPosition(epKey, curPos)
                        viewModel.floatingPlayerState.value = floatingPlayer!!.copy(initialPositionSec = curPos)
                    }
                    (sharedWv?.parent as? ViewGroup)?.removeView(sharedWv)
                    sharedWv?.evaluateJavascript("if (typeof exitMiniPlayer === 'function') exitMiniPlayer();", null)
                    viewModel.selectedCourseForDetail.value = c
                    selectedEpisodeForPlay = ep
                }
            },
            onClose = {
                val sharedWv = floatingPlayer!!.sharedWebView
                try {
                    sharedWv?.evaluateJavascript("if (typeof cleanupCurrentPlayer === 'function') cleanupCurrentPlayer(); else if (typeof pauseVideo === 'function') pauseVideo();", null)
                    sharedWv?.stopLoading()
                    sharedWv?.loadUrl("about:blank")
                    (sharedWv?.parent as? ViewGroup)?.removeView(sharedWv)
                    sharedWv?.destroy()
                } catch (_: Exception) {}
                viewModel.floatingPlayerState.value = null
            }
        )
    }

    // Modal: Secure Payment BottomSheet
    if (selectedCourseForPayment != null) {
        val course = selectedCourseForPayment!!

        ModalBottomSheet(
            onDismissRequest = {
                viewModel.selectedCourseForPayment.value = null
                viewModel.coursePaymentDiscountedPrice.value = null
                viewModel.coursePaymentCouponQr.value = null
            },
            properties = ModalBottomSheetDefaults.properties(
                securePolicy = SecureFlagPolicy.SecureOff
            ),
            containerColor = AppColors.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            PaymentSheetContent(
                course = course,
                adminSettings = adminSettings,
                overridePrice = coursePaymentDiscountedPrice,
                couponQr = coursePaymentCouponQr,
                isOnline = isOnline,
                onSubmit = { utrNumber ->
                    viewModel.submitPaymentProof(course, utrNumber, coursePaymentDiscountedPrice)
                    viewModel.selectedCourseForPayment.value = null
                    viewModel.coursePaymentDiscountedPrice.value = null
                    viewModel.coursePaymentCouponQr.value = null
                },
                onCancel = {
                    viewModel.selectedCourseForPayment.value = null
                    viewModel.coursePaymentDiscountedPrice.value = null
                    viewModel.coursePaymentCouponQr.value = null
                }
            )
        }
    }

    // Modal: App Buy / Download BottomSheet
    if (selectedAppForBuy != null) {
        val app = selectedAppForBuy!!
        ModalBottomSheet(
            onDismissRequest = { selectedAppForBuy = null },
            containerColor = AppColors.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            AppBuyBottomSheet(
                app = app,
                adminSettings = adminSettings,
                onDismiss = { selectedAppForBuy = null },
                context = context,
                viewModel = viewModel
            )
        }
    }

    // Modal: App Payment BottomSheet (Same interface as course payment: QR, UPI, UTR verification)
    if (selectedAppForPayment != null) {
        val app = selectedAppForPayment!!
        ModalBottomSheet(
            onDismissRequest = {
                viewModel.selectedAppForPayment.value = null
                viewModel.appPaymentDiscountedPrice.value = null
                viewModel.appPaymentCouponQr.value = null
            },
            properties = ModalBottomSheetDefaults.properties(
                securePolicy = SecureFlagPolicy.SecureOff
            ),
            containerColor = AppColors.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            AppPaymentSheetContent(
                app = app,
                adminSettings = adminSettings,
                overridePrice = appPaymentDiscountedPrice,
                couponQr = appPaymentCouponQr,
                isOnline = isOnline,
                onSubmit = { utrNumber ->
                    viewModel.submitAppPaymentProof(app, utrNumber, "", appPaymentDiscountedPrice) {
                        viewModel.selectedAppForPayment.value = null
                        viewModel.appPaymentDiscountedPrice.value = null
                        viewModel.appPaymentCouponQr.value = null
                    }
                },
                onCancel = {
                    viewModel.selectedAppForPayment.value = null
                    viewModel.appPaymentDiscountedPrice.value = null
                    viewModel.appPaymentCouponQr.value = null
                }
            )
        }
    }

    // Highlights & Stories Section Grid Modal (WhatsApp Status & Highlights Section)
    if (showAllHighlightsSection) {
        AllHighlightsSectionDialog(
            highlights = highlights,
            likedHighlightIds = likedHighlights,
            onSelectHighlight = { hl ->
                viewModel.selectedHighlightForReel.value = hl
            },
            onDismiss = {
                viewModel.showAllHighlightsSection.value = false
            }
        )
    }

    // Fullscreen Reel / Story Viewer Dialog
    if (showAllHighlightsReel || selectedHighlightForReel != null) {
        HighlightReelViewerDialog(
            initialHighlight = selectedHighlightForReel,
            highlights = highlights,
            likedHighlightIds = likedHighlights,
            onToggleLike = { id -> viewModel.toggleHighlightLike(id) },
            onIncrementView = { id -> viewModel.incrementHighlightView(id) },
            onDismiss = {
                viewModel.showAllHighlightsReel.value = false
                viewModel.selectedHighlightForReel.value = null
            }
        )
    }

    // Dialog: Full Screenshot Preview
    if (previewScreenshotUrl != null) {
        ScreenshotPreviewDialog(
            imageUrl = previewScreenshotUrl!!,
            onDismiss = { previewScreenshotUrl = null }
        )
    }

    // Modal: Notifications BottomSheet
    if (showNotificationSheet) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.showNotificationSheet.value = false },
            containerColor = if (isDark) Color(0xFF14172B) else Color.White,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            NotificationsSheetContent(
                notifications = userNotifications,
                onDismiss = { viewModel.showNotificationSheet.value = false },
                viewModel = viewModel,
                context = context
            )
        }
    }

    // Dialog: Edit Profile Name
    if (showEditProfileDialog) {
        var newName by remember { mutableStateOf(currentUser?.name ?: "") }
        AlertDialog(
            onDismissRequest = { viewModel.showEditProfileDialog.value = false },
            title = { Text("Update Profile", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Full Name") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.updateProfile(newName) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showEditProfileDialog.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Dialog: Privacy Policy
    if (showPolicyDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.showPolicyDialog.value = false },
            title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = appSettings.policyText.ifEmpty { "Privacy policy details will be displayed here." },
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.showPolicyDialog.value = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Fullscreen Overlay: Creator Quiz
    if (showCreatorQuizDialog) {
        CreatorQuizScreen(
            viewModel = viewModel,
            onBack = {
                viewModel.showCreatorQuizDialog.value = false
                viewModel.refreshUserQuizPoints()
            }
        )
    }

    // Fullscreen Overlay: Support Chat (Direct with Admin)
    if (showSupportChatDialog) {
        SupportChatScreen(
            viewModel = viewModel,
            onBack = { viewModel.showSupportChatDialog.value = false }
        )
    }

    // Modal / Dialog: Watch History Full View ("View All")
    if (showWatchHistoryDialog) {
        val watchHistory by viewModel.watchHistory.collectAsState()
        WatchHistoryDialog(
            watchHistory = watchHistory,
            courses = courses,
            onDismiss = { viewModel.showWatchHistoryDialog.value = false },
            onClear = { viewModel.clearWatchHistory() },
            onSelectVideo = { item ->
                viewModel.showWatchHistoryDialog.value = false
                val matchedCourse = courses.find { it.id == item.courseId }
                if (matchedCourse != null) {
                    val ep = matchedCourse.episodes.find { it.id == item.episodeId }
                    selectedEpisodeForPlay = ep
                    viewModel.selectedCourseForDetail.value = matchedCourse
                } else if (item.videoUrl.isNotEmpty()) {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.videoUrl)))
                    } catch (_: Exception) {}
                }
            }
        )
    }

    // Modal: Check For Update Dialog
    val appDownloadProgressMap by viewModel.appDownloadProgress.collectAsState()
    val updateProgress = appDownloadProgressMap["app_update"]

    if (showUpdateDialog) {
        UpdateAppDialog(
            appSettings = appSettings,
            updateProgress = updateProgress,
            onDismiss = { viewModel.showUpdateDialog.value = false },
            onDownload = {
                viewModel.downloadUpdateApkInApp(context)
            },
            onInstall = {
                val appName = appSettings.appName.ifEmpty { "App" }
                val verName = appSettings.latestVersionName.ifEmpty { "2.1" }
                val fileName = "${appName.replace("[^a-zA-Z0-9_.-]".toRegex(), "_")}_v${verName}.apk"
                val targetPath = updateProgress?.downloadedFilePath?.ifEmpty { null } ?: fileName
                com.example.data.util.AppDownloadHelper.promptInstallApk(context, targetPath, updateProgress?.downloadId ?: -1L)
            }
        )
    }

    // Modal: Downloads History Dialog
    val showDownloadsHistoryDialog by viewModel.showDownloadsHistoryDialog.collectAsState()
    val downloadedFiles by viewModel.downloadedFiles.collectAsState()
    if (showDownloadsHistoryDialog) {
        DownloadsHistoryDialog(
            downloadedFiles = downloadedFiles,
            onDismiss = { viewModel.showDownloadsHistoryDialog.value = false },
            onOpenFile = { record -> viewModel.openDownloadedFile(context, record) },
            onRemoveFile = { id -> viewModel.removeDownloadedFile(id) },
            onOpenFolder = { com.example.data.util.AppDownloadHelper.openDeviceDownloadsFolder(context) },
            onOpenWebViewPortal = { viewModel.showDownloadsWebViewDialog.value = true },
            viewModel = viewModel,
            apps = viewModel.apps.collectAsState().value,
            context = context
        )
    }

    // Fullscreen Auth overlay when attempting to buy paid course or app while unauthenticated
    if (showAuthPromptForPurchase && currentUser == null) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(300f),
            color = AppColors.background
        ) {
            AuthScreen(
                viewModel = viewModel,
                onDismiss = {
                    viewModel.clearPendingPurchase()
                }
            )
        }
    }
}

// FLOATING DOCK ITEM COMPONENT (Fast & impressive shrink-expand click animation, spring physics, dynamic icon pop)
@Composable
private fun DockItem(
    isSelected: Boolean,
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val bounceAnim = remember { Animatable(1f) }
    val iconScaleAnim = remember { Animatable(1f) }
    val iconRotateAnim = remember { Animatable(0f) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    // Fast, responsive press compression with high stiffness
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "dockItemPressScale"
    )

    val currentScale = bounceAnim.value * pressScale

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF7C3AED) else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dockItemBg"
    )

    val iconTint by animateColorAsState(
        targetValue = if (isSelected) Color(0xFF7C3AED) else Color(0xFF94A3B8),
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dockItemIconTint"
    )

    val iconBgColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dockItemIconBg"
    )

    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = currentScale
                scaleY = currentScale
            }
            .clip(CircleShape)
            .background(containerColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    try {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    } catch (_: Exception) {}
                    coroutineScope.launch {
                        // 1. Snappy, impressive shrink & elastic overshoot bounce (~180ms total)
                        launch {
                            bounceAnim.animateTo(0.82f, tween(40, easing = FastOutLinearInEasing))
                            bounceAnim.animateTo(
                                1.0f,
                                spring(
                                    dampingRatio = 0.44f, // Under-damped spring triggers instant elastic expansion to ~1.12f before settling
                                    stiffness = 950f
                                )
                            )
                        }
                        // 2. Punchy dynamic icon pop
                        launch {
                            iconScaleAnim.animateTo(0.72f, tween(35))
                            iconScaleAnim.animateTo(
                                1.0f,
                                spring(dampingRatio = 0.40f, stiffness = 1000f)
                            )
                        }
                        // 3. Playful micro-rotation wiggle for high visual polish
                        launch {
                            iconRotateAnim.animateTo(if (isSelected) 8f else -8f, tween(45))
                            iconRotateAnim.animateTo(
                                0f,
                                spring(dampingRatio = 0.50f, stiffness = 850f)
                            )
                        }
                    }
                    onClick()
                }
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
            .padding(
                start = if (isSelected) 5.dp else 4.dp,
                end = if (isSelected) 12.dp else 4.dp,
                top = 4.dp,
                bottom = 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(if (isSelected) 32.dp else 36.dp)
                .clip(CircleShape)
                .background(iconBgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier
                    .size(if (isSelected) 18.dp else 22.dp)
                    .graphicsLayer {
                        scaleX = iconScaleAnim.value
                        scaleY = iconScaleAnim.value
                        rotationZ = iconRotateAnim.value
                    }
            )
        }

        AnimatedVisibility(
            visible = isSelected,
            enter = fadeIn(animationSpec = tween(140)) + expandHorizontally(
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMedium)
            ),
            exit = fadeOut(animationSpec = tween(90)) + shrinkHorizontally(
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1
                )
            }
        }
    }
}

// 1. STUDENT HOME TAB
@Composable
private fun StudentHomeTab(
    promotions: List<com.example.data.model.Promotion>,
    categories: List<com.example.data.model.Category>,
    courses: List<Course>,
    userOwnedCourses: Set<String>,
    liveSession: com.example.data.model.LiveSession = com.example.data.model.LiveSession(),
    viewModel: AppViewModel,
    externalSearch: String = "",
    onEpisodeClick: (Course, CourseEpisode) -> Unit,
    onAppClick: (StoreApp) -> Unit,
    onSwitchTab: (StudentTab) -> Unit = {}
) {
    val context = LocalContext.current
    val apps by viewModel.apps.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    val promptPosts by viewModel.promptPosts.collectAsState()
    val highlights by viewModel.highlights.collectAsState()
    val likedHighlights by viewModel.likedHighlights.collectAsState()
    val selectedHighlightForReel by viewModel.selectedHighlightForReel.collectAsState()
    val showAllHighlightsReel by viewModel.showAllHighlightsReel.collectAsState()
    val selectedCategory by viewModel.selectedCategoryFilter.collectAsState()
    val effectiveQuery = externalSearch

    val homeCourseList = remember(courses, appSettings.featuredCourseIds) {
        val selectedIds = appSettings.featuredCourseIds
        if (selectedIds.isNotEmpty()) {
            selectedIds.mapNotNull { id -> courses.find { it.id == id } }
        } else {
            emptyList()
        }
    }

    val filteredCourses = remember(courses, selectedCategory) {
        if (selectedCategory == "ALL") courses else courses.filter { it.categoryName == selectedCategory }
    }

    // Unified Search across: 1. Courses, 2. Course Episodes, 3. Apps & Software
    val searchCourses = remember(courses, effectiveQuery) {
        if (effectiveQuery.isBlank()) emptyList()
        else courses.filter {
            it.title.contains(effectiveQuery, ignoreCase = true) ||
            it.description.contains(effectiveQuery, ignoreCase = true) ||
            it.categoryName.contains(effectiveQuery, ignoreCase = true)
        }
    }

    val searchEpisodes = remember(courses, effectiveQuery) {
        if (effectiveQuery.isBlank()) emptyList()
        else courses.flatMap { course ->
            val eps = if (course.episodes.isNotEmpty()) course.episodes else if (course.effectiveVideoUrl.isNotEmpty()) {
                listOf(
                    CourseEpisode(
                        id = "ep_1",
                        episodeNumber = 1,
                        title = course.title,
                        description = "Full Lesson",
                        videoUrl = course.effectiveVideoUrl,
                        duration = "Full Lesson",
                        notesUrl = course.notesUrl,
                        isFree = false
                    )
                )
            } else emptyList()
            eps.filter { ep ->
                ep.title.contains(effectiveQuery, ignoreCase = true) ||
                course.title.contains(effectiveQuery, ignoreCase = true)
            }.map { ep -> Pair(course, ep) }
        }
    }

    val searchApps = remember(apps, effectiveQuery) {
        if (effectiveQuery.isBlank()) emptyList()
        else apps.filter {
            it.title.contains(effectiveQuery, ignoreCase = true) ||
            it.description.contains(effectiveQuery, ignoreCase = true) ||
            it.category.contains(effectiveQuery, ignoreCase = true)
        }
    }

    val searchPosts = remember(promptPosts, effectiveQuery) {
        if (effectiveQuery.isBlank()) emptyList()
        else promptPosts.filter { post ->
            post.title.contains(effectiveQuery, ignoreCase = true) ||
            post.blocks.any { it.content.contains(effectiveQuery, ignoreCase = true) }
        }
    }

    val searchHighlights = remember(highlights, effectiveQuery) {
        if (effectiveQuery.isBlank()) emptyList()
        else highlights.filter {
            it.title.contains(effectiveQuery, ignoreCase = true)
        }
    }

    val highlightsRowState = rememberLazyListState()
    val appsRowState = rememberLazyListState()
    val softwareRowState = rememberLazyListState()

    val recentHighlights = remember(highlights) {
        highlights.sortedByDescending { it.timestamp }
    }
    val recentPosts = remember(promptPosts) {
        promptPosts.sortedByDescending { it.createdAt }.take(2)
    }
    val displayApps = remember(apps) {
        apps.take(8)
    }
    val softwareList = remember(apps) {
        apps.filter { it.isSoftware }
    }
    val chunkedSearchApps = remember(searchApps) { searchApps.chunked(2) }

    val isRefreshing by viewModel.isRefreshing.collectAsState()

    @OptIn(ExperimentalMaterial3Api::class)
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshData() },
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
        // Search Results Section (Shown only when user expands and types in Header Search)
        if (effectiveQuery.isNotBlank()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Results for '$effectiveQuery'",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    Text(
                        text = "${searchCourses.size + searchEpisodes.size + searchApps.size + searchPosts.size + searchHighlights.size} Found",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandPrimary
                    )
                }
            }

            if (searchCourses.isEmpty() && searchEpisodes.isEmpty() && searchApps.isEmpty() && searchPosts.isEmpty() && searchHighlights.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No results matched '$effectiveQuery'",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                // 1. Matched Courses
                if (searchCourses.isNotEmpty()) {
                    item {
                        Text(
                            text = "🎓 Courses (${searchCourses.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                    items(searchCourses, key = { "sc_${it.id}" }) { course ->
                        val isOwned = userOwnedCourses.contains(course.id) || (course.price <= 0.0 && !course.isComingSoon)
                        CourseItemCard(
                            course = course,
                            isOwned = isOwned,
                            onClick = { viewModel.selectedCourseForDetail.value = course },
                            viewModel = viewModel,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                        )
                    }
                }

                // 2. Matched Course Episodes
                if (searchEpisodes.isNotEmpty()) {
                    item {
                        Text(
                            text = "🎬 Course Episodes (${searchEpisodes.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                    items(searchEpisodes, key = { "sep_${it.first.id}_${it.second.id}" }) { (course, ep) ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 5.dp)
                                .clickable { onEpisodeClick(course, ep) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .background(Color(0xFFEDE9FE), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayCircle,
                                        contentDescription = null,
                                        tint = BrandPrimary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ep.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = TextMain,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFF1F5F9), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = course.title,
                                                fontSize = 10.sp,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (ep.duration.isNotEmpty()) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "• ${ep.duration}",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                IOS27LiquidActionButton(
                                    onClick = { onEpisodeClick(course, ep) },
                                    containerColor = Color(0xFF7C3AED),
                                    shape = RoundedCornerShape(12.dp),
                                    text = "Watch Now",
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // 3. Matched Apps & Software
                if (searchApps.isNotEmpty()) {
                    item {
                        Text(
                            text = "📱 Apps & Software (${searchApps.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                    items(chunkedSearchApps, key = { "sapp_${it.first().id}" }) { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            AppGridCard(
                                app = pair[0],
                                isPurchased = userOwnedCourses.contains(pair[0].id),
                                onClick = { onAppClick(pair[0]) },
                                modifier = Modifier.weight(1f),
                                viewModel = viewModel
                            )
                            if (pair.size > 1) {
                                AppGridCard(
                                    app = pair[1],
                                    isPurchased = userOwnedCourses.contains(pair[1].id),
                                    onClick = { onAppClick(pair[1]) },
                                    modifier = Modifier.weight(1f),
                                    viewModel = viewModel
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // 4. Matched Prompts & Skills (single entry)
                if (searchPosts.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 4.dp)
                                .clickable {
                                    viewModel.openPromptPostsForUser(postId = null)
                                }
                        ) {
                            Text(
                                text = "Prompts & Skills",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextMain,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
                // 5. Matched Highlights & Stories
                if (searchHighlights.isNotEmpty()) {
                    item {
                        Text(
                            text = "✨ Highlights & Stories (${searchHighlights.size})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                    items(searchHighlights, key = { "shl_${it.id}" }) { hl ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 4.dp)
                                .clickable {
                                    viewModel.selectedHighlightForReel.value = hl
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFEDE9FE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (hl.isVideo) Icons.Default.PlayArrow else Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        tint = BrandPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = hl.title.ifEmpty { "Creator Highlight" },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = TextMain,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${if (hl.isVideo) "Video" else "Photo"} Highlight • ${hl.viewsCount} views",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Normal Home Tab Content:
            // 0. Homepage Headline & Subtitle Banner (Controlled by Admin showHomepageHeadline switch - appears above Quiz when enabled)
            if (appSettings.showHomepageHeadline && (appSettings.homepageHeadline.isNotBlank() || appSettings.homepageSubtitle.isNotBlank())) {
                item(key = "home_headline_banner") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFFEDE9FE).copy(alpha = 0.7f),
                                            Color(0xFFF8FAFC),
                                            Color.White
                                        ),
                                        start = androidx.compose.ui.geometry.Offset(0f, 0f),
                                        end = androidx.compose.ui.geometry.Offset(1000f, 1000f)
                                    )
                                )
                                .padding(horizontal = 18.dp, vertical = 16.dp)
                        ) {
                            Column {
                                if (appSettings.homepageHeadline.isNotBlank()) {
                                    Text(
                                        text = appSettings.homepageHeadline,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1E1B4B),
                                        letterSpacing = (-0.3).sp,
                                        lineHeight = 25.sp
                                    )
                                }
                                if (appSettings.homepageSubtitle.isNotBlank()) {
                                    if (appSettings.homepageHeadline.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    Text(
                                        text = appSettings.homepageSubtitle,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF6D28D9),
                                        lineHeight = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 1. "Become a Creator" Daily Quiz Banner
            item(key = "home_quiz_banner") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                        .clickable { viewModel.showCreatorQuizDialog.value = true }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFEDE9FE), Color(0xFFF3E8FF), Color.White),
                                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                                    end = androidx.compose.ui.geometry.Offset(1000f, 1000f)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .background(
                                                brush = Brush.linearGradient(
                                                    colors = listOf(Color(0xFF7C3AED), Color(0xFF9333EA))
                                                ),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = com.example.R.drawable.ic_quiz_bulb),
                                            contentDescription = "Quiz",
                                            tint = Color.White,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f, fill = false)) {
                                        Text(
                                            text = appSettings.quizTitle.ifEmpty { "Daily Creator Quiz" },
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF1E1B4B),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = appSettings.quizSubtitle.ifEmpty { "YouTube & Facebook Mastery" },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF7C3AED),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                IOS27LiquidActionButton(
                                    onClick = { viewModel.showCreatorQuizDialog.value = true },
                                    text = "Play",
                                    icon = Icons.Default.PlayArrow,
                                    containerColor = Color(0xFF7C3AED),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 7.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = appSettings.quizDescription.ifEmpty {
                                    "Play interactive bilingual creator quizzes, master viral algorithms, and earn points on your profile!"
                                },
                                fontSize = 12.sp,
                                color = Color(0xFF475569),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            // 2. Live Workshop Alert Banner (if active)
            if (liveSession.isLive) {
                item(key = "home_live_session_banner") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                            .border(1.5.dp, AccentCoral, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(AccentCoral, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "🔴 LIVE WORKSHOP NOW",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentCoral
                                    )
                                    Text(
                                        text = liveSession.description.ifEmpty { "Join Live Learning Stream" },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextMain,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            IOS27LiquidActionButton(
                                onClick = {
                                    if (liveSession.link.isNotEmpty()) {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(liveSession.link)))
                                        } catch (_: Exception) {}
                                    }
                                },
                                text = "Join",
                                containerColor = AccentCoral,
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 3. Highlights & Stories Section (Below Quiz & Above Apps, single line story circles like FB/Instagram)
            item(key = "home_highlights_section") {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Highlights",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFFCE7F3), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Stories",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFDB2777)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { viewModel.showAllHighlightsSection.value = true }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "All",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "See All Highlights",
                                tint = BrandPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (recentHighlights.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No highlights added yet.", color = TextSecondary, fontSize = 12.sp)
                        }
                    } else {
                        LazyRow(
                            state = highlightsRowState,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp)
                        ) {
                            items(recentHighlights, key = { "hl_${it.id}" }) { hl ->
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.8.dp, Color(0xFF25D366)),
                                    colors = CardDefaults.cardColors(containerColor = Color.Black),
                                    modifier = Modifier
                                        .width(96.dp)
                                        .height(148.dp)
                                        .clickable { viewModel.selectedHighlightForReel.value = hl }
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        // Background Image
                                        AsyncImage(
                                            model = hl.thumbnailUrl.ifEmpty { hl.mediaUrl },
                                            contentDescription = hl.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )

                                        // Dark Gradient for readability
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color(0x33000000), Color.Transparent, Color(0xDD000000))
                                                    )
                                                )
                                        )

                                        // Top Badges Row: icon on left, views on right
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .background(Color(0xFF25D366), CircleShape)
                                                    .border(1.2.dp, Color.White, CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = if (hl.isVideo) Icons.Default.PlayArrow else Icons.Default.CameraAlt,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                            }

                                            // Top-right views badge
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.75f),
                                                shape = RoundedCornerShape(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Visibility,
                                                        contentDescription = "Views",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(10.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(2.dp))
                                                    Text(
                                                        text = "${hl.viewsCount}",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }

                                        // Bottom status title & stats
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(horizontal = 7.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = hl.title,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Default.Visibility,
                                                        contentDescription = null,
                                                        tint = Color.White.copy(alpha = 0.85f),
                                                        modifier = Modifier.size(10.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(2.dp))
                                                    Text(
                                                        text = "${hl.viewsCount}",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White.copy(alpha = 0.9f)
                                                    )
                                                }
                                                Text(
                                                    text = "•",
                                                    fontSize = 9.sp,
                                                    color = Color.White.copy(alpha = 0.5f)
                                                )
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Default.Favorite,
                                                        contentDescription = null,
                                                        tint = if (likedHighlights.contains(hl.id)) Color(0xFFE1306C) else Color.White.copy(alpha = 0.8f),
                                                        modifier = Modifier.size(9.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(2.dp))
                                                    Text(
                                                        text = "${hl.likesCount}",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White.copy(alpha = 0.9f)
                                                    )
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

            // 3.5 Prompts & Skills (single entry, opens website in-app, styled like Quiz banner)
            item(key = "home_prompt_posts_section") {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(top = 18.dp)
                        .clickable {
                            viewModel.openPromptPostsForUser(postId = null)
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFEDE9FE), Color(0xFFF3E8FF), Color.White),
                                    start = androidx.compose.ui.geometry.Offset(0f, 0f),
                                    end = androidx.compose.ui.geometry.Offset(1000f, 1000f)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Prompts & Skills",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1E1B4B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF7C3AED), CircleShape)
                                    .clickable {
                                        viewModel.openPromptPostsForUser(postId = null)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open Prompts & Skills",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Horizontal Apps Section (corner "All" option)
            item(key = "home_apps_section") {
                Column(modifier = Modifier.padding(top = 20.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Apps",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSwitchTab(StudentTab.APPS) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "All",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "See All Apps",
                                tint = BrandPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (displayApps.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No apps available right now.", color = TextSecondary, fontSize = 13.sp)
                        }
                    } else {
                        LazyRow(
                            state = appsRowState,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp)
                        ) {
                            items(displayApps, key = { "h_app_${it.id}" }) { app ->
                                val isOwned = userOwnedCourses.contains(app.id)
                                AppCompactHorizontalCard(
                                    app = app,
                                    isOwned = isOwned,
                                    onClick = { onAppClick(app) },
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }

            // 5. Featured Video Section (Direct Playable on Homepage, controlled by Homepage Customizer)
            if (appSettings.showFeaturedVideo && appSettings.featuredVideoUrl.isNotBlank()) {
                item(key = "home_featured_video_section") {
                    val videoTitle = appSettings.featuredVideoTitle.ifEmpty { "Creator Masterclass: Viral Content & Editing" }
                    val videoUrl = appSettings.featuredVideoUrl
                    var isPlayingHomeFeaturedVideo by remember { mutableStateOf(false) }

                Column(modifier = Modifier.padding(top = 22.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Featured Video",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFEDE9FE), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("Admin Pick", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val videoThumbnail = appSettings.featuredVideoThumbnail.ifEmpty { "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=1200&q=85" }
                    val videoDesc = appSettings.featuredVideoDesc.ifEmpty { "Official featured video added by admin • Tap to watch now" }

                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                    ) {
                        Column {
                            if (isPlayingHomeFeaturedVideo && videoUrl.isNotEmpty()) {
                                // Homepage featured video: episode wale hi controls
                                // (play/pause, 10s forward/backward, long-press 2x, seek bar/time)
                                // lekin PiP bilkul off — dusre section par jaane par pause ho jayega.
                                InAppCourseVideoPlayer(
                                    videoUrl = videoUrl,
                                    episodeTitle = videoTitle,
                                    hasPrevEpisode = false,
                                    hasNextEpisode = false,
                                    allowPictureInPicture = false,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .background(Color(0xFF0F172A))
                                        .clickable {
                                            if (videoUrl.isNotEmpty()) {
                                                isPlayingHomeFeaturedVideo = true
                                                viewModel.recordWatchHistory(
                                                    com.example.data.model.WatchHistoryItem(
                                                        id = "featured_${System.currentTimeMillis()}",
                                                        courseId = "featured_home",
                                                        courseTitle = videoTitle,
                                                        episodeId = "featured_vid",
                                                        episodeTitle = videoTitle,
                                                        thumbnailUrl = videoThumbnail,
                                                        videoUrl = videoUrl,
                                                        durationText = "Featured",
                                                        watchedTimestamp = System.currentTimeMillis()
                                                    )
                                                )
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = videoThumbnail,
                                        contentDescription = "Featured Video Preview",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .alpha(0.7f),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(AccentCoral, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Play Video",
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = videoTitle,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextMain,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = videoDesc,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }
            }

            // 6. Courses Section (Exactly 2 courses selected by admin, corner "All" option)
            item(key = "home_courses_header") {
                Column(modifier = Modifier.padding(top = 22.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Courses",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSwitchTab(StudentTab.COURSES) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "All",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "See All Courses",
                                tint = BrandPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (homeCourseList.isEmpty()) {
                item(key = "home_courses_empty") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No courses available right now.", color = TextSecondary)
                    }
                }
            } else {
                items(homeCourseList, key = { "hc_${it.id}" }) { course ->
                    val isOwned = userOwnedCourses.contains(course.id) || (course.price <= 0.0 && !course.isComingSoon)
                    CourseItemCard(
                        course = course,
                        isOwned = isOwned,
                        onClick = { viewModel.selectedCourseForDetail.value = course },
                        viewModel = viewModel,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }
            }

            // 6.5 Horizontal Software Section (Placed right below Courses, with "All" redirecting to Software section)
            item(key = "home_software_section") {
                Column(modifier = Modifier.padding(top = 22.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Software",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.textPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE0F2FE), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "PC Tools",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0284C7)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSwitchTab(StudentTab.SOFTWARE) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "All",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary
                            )
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "See All Software",
                                tint = BrandPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (softwareList.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No software available right now.", color = AppColors.textSecondary, fontSize = 13.sp)
                        }
                    } else {
                        LazyRow(
                            state = softwareRowState,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 18.dp)
                        ) {
                            items(softwareList, key = { "h_sw_${it.id}" }) { sw ->
                                val isOwned = userOwnedCourses.contains(sw.id)
                                AppCompactHorizontalCard(
                                    app = sw,
                                    isOwned = isOwned,
                                    onClick = { onAppClick(sw) },
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }

            // 7. Homepage Footline & Subtitle (Controlled by Admin Homepage Customizer)
            if (appSettings.showHomepageFootline && (appSettings.homepageFootline.isNotBlank() || appSettings.homepageFootSubtitle.isNotBlank())) {
                item(key = "home_footline_section") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 26.dp, bottom = 12.dp, start = 20.dp, end = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        HorizontalDivider(
                            modifier = Modifier
                                .fillMaxWidth(0.5f)
                                .padding(bottom = 16.dp),
                            color = Color(0xFFE2E8F0),
                            thickness = 1.dp
                        )
                        if (appSettings.homepageFootline.isNotBlank()) {
                            Text(
                                text = appSettings.homepageFootline,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (appSettings.homepageFootSubtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = appSettings.homepageFootSubtitle,
                                fontSize = 12.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Extra bottom spacing so content scrolls past floating footer dock
            item(key = "home_bottom_dock_spacer") {
                Spacer(modifier = Modifier.height(86.dp))
            }
        }
    }
}
}

// 2. STUDENT APPS TAB (100% exact to course apps section.jpg and app section app inside interface.jpg)
@Composable
private fun CategoryCountBadge(
    count: Int,
    isSelected: Boolean
) {
    val isDark = AppColors.isDark
    val badgeBg = if (isSelected) Color.White else (if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0))
    val badgeTextColor = if (isSelected) Color(0xFF7C3AED) else (if (isDark) Color.White else Color(0xFF1E293B))

    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(badgeBg),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$count",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            style = TextStyle(
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                ),
                lineHeight = 11.sp
            ),
            color = badgeTextColor
        )
    }
}

/**
 * Universal Category Chip with iOS 27 Liquid Glass Frost Sheen
 * and footer-matching active purple color (#7C3AED) with exact same bounce & press animations.
 */
@Composable
private fun CategoryChipItem(
    title: String,
    isSelected: Boolean,
    count: Int = 0,
    hasCount: Boolean = false,
    onClick: () -> Unit
) {
    val isDark = AppColors.isDark
    val coroutineScope = rememberCoroutineScope()
    val bounceAnim = remember { Animatable(1f) }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    // Ultra-snappy press compression (fluid liquid jelly feel like footer dock)
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "categoryChipPressScale"
    )

    val currentScale = bounceAnim.value * pressScale

    // Active pill color: #7C3AED (exact same as footer active tab)
    val chipBgColor = if (isSelected) Color(0xFF7C3AED) else if (isDark) Color(0x351E2238) else Color(0xB8FFFFFF)
    val chipTextColor = if (isSelected) Color.White else AppColors.textPrimary

    Row(
        modifier = Modifier
            .graphicsLayer {
                scaleX = currentScale
                scaleY = currentScale
            }
            .clip(RoundedCornerShape(50))
            .background(chipBgColor)
            .border(
                width = if (isSelected) 0.8.dp else 1.dp,
                color = if (isSelected) Color(0x60FFFFFF) else if (isDark) Color(0x25818CF8) else Color(0x206366F1),
                shape = RoundedCornerShape(50)
            )
            .drawBehind {
                if (isSelected) {
                    // Frosted specular sheen on upper pill half (iOS 27 liquid glass)
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color(0x38FFFFFF),
                                Color(0x08FFFFFF),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.65f
                        )
                    )
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    try {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    } catch (_: Exception) {}

                    coroutineScope.launch {
                        // Snappy liquid bounce pop (exact same animation as footer)
                        bounceAnim.animateTo(0.80f, tween(35, easing = FastOutLinearInEasing))
                        bounceAnim.animateTo(
                            1.0f,
                            spring(
                                dampingRatio = 0.46f,
                                stiffness = 850f
                            )
                        )
                    }
                    onClick()
                }
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (title == "Recent") {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White else AppColors.textSecondary)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = chipTextColor
        )
        if (hasCount) {
            Spacer(modifier = Modifier.width(6.dp))
            CategoryCountBadge(count = count, isSelected = isSelected)
        }
    }
}

/**
 * Fixed Sticky Category Bar for Apps Section with continuous gradient
 * fading from header (40%) down to 0% opacity (transparent) at categories.
 */
@Composable
private fun AppsCategoryBar(
    selectedCat: String,
    onSelectCat: (String) -> Unit,
    appsCount: Int,
    freeAppsCount: Int,
    appCategories: List<String>,
    rowState: androidx.compose.foundation.lazy.LazyListState,
    modifier: Modifier = Modifier
) {
    val isDark = AppColors.isDark
    val header40Color = if (isDark) Color(0x660E1022) else Color(0x66FFFFFF)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(header40Color, Color.Transparent)
                )
            )
            .padding(vertical = 8.dp)
    ) {
        LazyRow(
            state = rowState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. "Recent (X)" Chip (with count)
            item {
                val isSelected = selectedCat == "ALL" || selectedCat == "Recent"
                CategoryChipItem(
                    title = "Recent",
                    isSelected = isSelected,
                    count = appsCount,
                    hasCount = true,
                    onClick = { onSelectCat("Recent") }
                )
            }

            // 2. "Free (X)" Chip (with count)
            item {
                val isSelected = selectedCat == "Free"
                CategoryChipItem(
                    title = "Free",
                    isSelected = isSelected,
                    count = freeAppsCount,
                    hasCount = true,
                    onClick = { onSelectCat("Free") }
                )
            }

            // Dynamic Categories from Apps (NO count numbers as requested)
            itemsIndexed(
                appCategories.filter { it != "Free" && it != "ALL" && it != "Recent" },
                key = { index, cat -> "${cat}_$index" }
            ) { _, cat ->
                val isSelected = selectedCat == cat
                CategoryChipItem(
                    title = cat,
                    isSelected = isSelected,
                    count = 0,
                    hasCount = false,
                    onClick = { onSelectCat(cat) }
                )
            }
        }
    }
}

/**
 * Fixed Sticky Category Bar for Courses Section with continuous gradient
 * fading from header (40%) down to 0% opacity (transparent) at categories.
 */
@Composable
private fun CoursesCategoryBar(
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    coursesCount: Int,
    freeCoursesCount: Int,
    categories: List<com.example.data.model.Category>,
    rowState: androidx.compose.foundation.lazy.LazyListState,
    modifier: Modifier = Modifier
) {
    val isDark = AppColors.isDark
    val header40Color = if (isDark) Color(0x660E1022) else Color(0x66FFFFFF)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(header40Color, Color.Transparent)
                )
            )
            .padding(vertical = 8.dp)
    ) {
        LazyRow(
            state = rowState,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 1. "Recent (X)" Pill (with count)
            item {
                val isSelected = selectedCategory == "Recent"
                CategoryChipItem(
                    title = "Recent",
                    isSelected = isSelected,
                    count = coursesCount,
                    hasCount = true,
                    onClick = { onSelectCategory("Recent") }
                )
            }

            // 2. "Free (X)" Pill (with count)
            item {
                val isSelected = selectedCategory == "Free"
                CategoryChipItem(
                    title = "Free",
                    isSelected = isSelected,
                    count = freeCoursesCount,
                    hasCount = true,
                    onClick = { onSelectCategory("Free") }
                )
            }

            // Dynamic Categories from Admin (NO count numbers as requested)
            val courseCategories = categories.filter {
                it.type.equals("COURSE", ignoreCase = true) ||
                it.type.equals("BOTH", ignoreCase = true) ||
                it.type.isEmpty()
            }.distinctBy { it.name.trim().lowercase() }

            itemsIndexed(courseCategories, key = { index, cat -> "${cat.id}_${cat.name}_$index" }) { _, cat ->
                val isSelected = selectedCategory == cat.name
                CategoryChipItem(
                    title = cat.name,
                    isSelected = isSelected,
                    count = 0,
                    hasCount = false,
                    onClick = { onSelectCategory(if (isSelected) "Recent" else cat.name) }
                )
            }
        }
    }
}

@Composable
fun OfflineStateView(
    modifier: Modifier = Modifier,
    onRetry: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(Color(0xFFFEE2E2), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = "Offline",
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "You're offline",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Please check your internet connection.\nOnce you reconnect, the screen will refresh automatically.",
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retry Connection", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StudentAppsTab(
    viewModel: AppViewModel,
    context: android.content.Context,
    externalSearch: String = "",
    selectedAppForInsideView: StoreApp?,
    userOwnedCourses: Set<String>,
    isOnline: Boolean = true,
    isSoftwareMode: Boolean = false,
    onSelectApp: (StoreApp) -> Unit,
    onBackFromInsideView: () -> Unit,
    onBuyAppClick: (StoreApp) -> Unit,
    onApplyCouponDiscount: ((StoreApp, Double, String?) -> Unit)? = null
) {
    val allStoreApps by viewModel.apps.collectAsState()
    val apps = remember(allStoreApps, isSoftwareMode) {
        if (isSoftwareMode) allStoreApps.filter { it.isSoftware }
        else allStoreApps.filter { !it.isSoftware }
    }
    val allCategories by viewModel.categories.collectAsState()
    var search by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("ALL") }
    var sortOption by remember { mutableStateOf("Latest") } // "Latest", "Top", "A-Z"

    val effectiveSearch = if (externalSearch.isNotBlank()) externalSearch else search
    val freeAppsCount = remember(apps) { apps.count { it.isFree } }

    val appCategories = remember(apps, allCategories) {
        val appTypeCats = allCategories.filter { it.type.equals(if (isSoftwareMode) "SOFTWARE" else "APP", ignoreCase = true) }.map { it.name }
        (listOf("ALL", "Free") + appTypeCats + apps.map { it.category }).distinct().filter { it.isNotBlank() }
    }

    val filteredApps = remember(apps, effectiveSearch, selectedCat) {
        apps.filter { app ->
            val matchCat = when (selectedCat) {
                "Free" -> app.isFree
                "ALL", "Recent" -> true
                else -> app.category.equals(selectedCat, ignoreCase = true)
            }
            val matchSearch = effectiveSearch.isBlank() ||
                app.title.contains(effectiveSearch, ignoreCase = true) ||
                app.description.contains(effectiveSearch, ignoreCase = true) ||
                app.category.contains(effectiveSearch, ignoreCase = true)
            matchCat && matchSearch
        }
    }

    val sortedApps = remember(filteredApps, sortOption) {
        when (sortOption) {
            "Top" -> filteredApps.sortedWith(
                compareByDescending<StoreApp> { it.rating.toDoubleOrNull() ?: 0.0 }
                    .thenByDescending { it.downloadsCount }
            )
            "A-Z" -> filteredApps.sortedBy { it.title.lowercase() }
            else -> filteredApps.sortedByDescending { it.timestamp } // Latest
        }
    }

    val chunkedApps = remember(sortedApps) { sortedApps.chunked(2) }
    val appCategoriesRowState = rememberLazyListState()

    if (selectedAppForInsideView != null) {
        // --- APP INSIDE INTERFACE (100% exact to app section app inside interface.jpg) ---
        val app = selectedAppForInsideView
        val isOwned = userOwnedCourses.contains(app.id)
        val pendingTimestamps by viewModel.pendingVerificationTimestamps.collectAsState()
        val authState by viewModel.authState.collectAsState()
        val currentUser = (authState as? AuthState.Authenticated)?.user
        val payments by viewModel.payments.collectAsState()

        val isPending = if (currentUser != null) {
            payments.any {
                it.courseId == app.id &&
                it.status.equals("PENDING", ignoreCase = true) &&
                (
                    (currentUser.uid.isNotBlank() && it.userId == currentUser.uid) ||
                    (currentUser.email.isNotBlank() && it.userEmail.equals(currentUser.email, ignoreCase = true))
                )
            } || pendingTimestamps.containsKey("${currentUser.uid}_${app.id}")
        } else {
            false
        }

        val allCoursesList by viewModel.courses.collectAsState()

        AppInsideDetailScreen(
            app = app,
            allApps = apps,
            courses = allCoursesList,
            userOwnedCourses = userOwnedCourses,
            onEpisodeClick = { course, ep ->
                viewModel.selectedCourseForDetail.value = course
                viewModel.studentActiveTab.value = StudentTab.COURSES
            },
            isOwned = isOwned,
            isPendingApproval = isPending,
            onBackClick = onBackFromInsideView,
            onDownloadClick = {
                if (!isOnline) {
                    viewModel.showToast("You're offline. Connect to internet to download apps or software.")
                } else {
                    viewModel.downloadAppInApp(context, app)
                }
            },
            onBuyClick = { onBuyAppClick(app) },
            onApplyCouponDiscount = { discounted, qr ->
                onApplyCouponDiscount?.invoke(app, discounted, qr)
            },
            onSelectApp = onSelectApp,
            context = context,
            viewModel = viewModel
        )
    } else {
        val isRefreshing by viewModel.isRefreshing.collectAsState()

        @OptIn(ExperimentalMaterial3Api::class)
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refreshData() },
            modifier = Modifier.fillMaxSize()
        ) {
            // --- APPS GRID SECTION (Fixed Category Bar with Liquid Glass Frost Blur + Scrollable Apps Grid) ---
            Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 58.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Sorting Controls Row: Latest, Top, A-Z
                item(key = "apps_sorting_controls") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Showing ${sortedApps.size} apps",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("Latest", "Top", "A-Z").forEach { sort ->
                            val isSortActive = sortOption == sort
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSortActive) Color(0xFFEDE9FE) else Color.White)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSortActive) BrandPrimary else Color(0xFFE2E8F0),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { sortOption = sort }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = sort,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSortActive) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSortActive) BrandPrimary else Color(0xFF475569)
                                )
                            }
                        }
                    }
                }
            }

            if (sortedApps.isEmpty()) {
                item(key = "apps_empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (apps.isEmpty()) "No apps published yet." else "No apps found matching '$effectiveSearch'",
                            color = TextSecondary
                        )
                    }
                }
            } else {
                // 2-Column Grid of Apps
                items(chunkedApps, key = { pair -> pair.first().id }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AppGridCard(
                            app = pair[0],
                            isPurchased = userOwnedCourses.contains(pair[0].id),
                            onClick = { onSelectApp(pair[0]) },
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f)
                        )
                        if (pair.size > 1) {
                            AppGridCard(
                                app = pair[1],
                                isPurchased = userOwnedCourses.contains(pair[1].id),
                                onClick = { onSelectApp(pair[1]) },
                                viewModel = viewModel,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Sticky Fixed Category Bar at Top with Liquid Glass transparent blur look
        AppsCategoryBar(
            selectedCat = selectedCat,
            onSelectCat = { selectedCat = it },
            appsCount = apps.size,
            freeAppsCount = freeAppsCount,
            appCategories = appCategories,
            rowState = appCategoriesRowState,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }
}
}
}

// HORIZONTAL APP CARD COMPONENT (Used in Home tab horizontal section)
@Composable
private fun AppCompactHorizontalCard(
    app: StoreApp,
    isOwned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppViewModel? = null
) {
    val appProgress = viewModel?.appDownloadProgress?.collectAsState()?.value?.get(app.id)
        ?: remember(app.id) { com.example.data.util.AppDownloadHelper.activeDownloadsFlow.value[app.id] }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, AppColors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .width(155.dp)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF3F4F6))
            ) {
                if (app.logo.isNotEmpty()) {
                    AsyncImage(
                        model = app.logo,
                        contentDescription = app.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = app.title.take(1).uppercase(),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF00875A)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = app.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (app.isSoftware) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE0F2FE), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text("💻", fontSize = 9.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (app.isFree) {
                Text(
                    text = "Free",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF22C55E)
                )
            } else if (isOwned) {
                Text(
                    text = "Purchased ✓",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF16A34A)
                )
            } else {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "₹${app.price.toInt()}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.textPrimary
                        )
                        if (app.effectiveDiscountPercent > 0) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${app.effectiveDiscountPercent}% OFF",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF16A34A)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Validity : Lifetime",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF16A34A)
                    )
                }
            }

            // Download Progress (Outside detail screen, on homepage)
            if (appProgress != null && (appProgress.isDownloading || appProgress.isPaused) && !appProgress.isCompleted && appProgress.progressPercent < 100) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (appProgress.isPaused) "Paused" else "Downloading",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (appProgress.isPaused) Color(0xFFD97706) else Color(0xFF00875A)
                    )
                    Text(
                        text = "${appProgress.progressPercent}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (appProgress.isPaused) Color(0xFFD97706) else Color(0xFF00875A)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { (appProgress.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = if (appProgress.isPaused) Color(0xFFD97706) else Color(0xFF00875A),
                    trackColor = Color(0xFFE5E7EB)
                )
            }
        }
    }
}

// 2-COLUMN APP GRID CARD COMPONENT (100% exact to course apps section.jpg)
@Composable
private fun AppGridCard(
    app: StoreApp,
    isPurchased: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppViewModel? = null
) {
    val appProgress = viewModel?.appDownloadProgress?.collectAsState()?.value?.get(app.id)
        ?: remember(app.id) { com.example.data.util.AppDownloadHelper.activeDownloadsFlow.value[app.id] }

    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, AppColors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Large Squircle App Logo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF3F4F6))
            ) {
                if (app.logo.isNotEmpty()) {
                    AsyncImage(
                        model = app.logo,
                        contentDescription = app.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = app.title.take(1).uppercase(),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF00875A)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // App Title (e.g. Lightroom 10.3.1 [Mod])
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = app.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (app.isSoftware) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE0F2FE), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text("💻", fontSize = 8.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Status / Price and Views Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (app.isFree) {
                    Text(
                        text = "Free",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF22C55E)
                    )
                } else if (isPurchased) {
                    Text(
                        text = "Purchased ✓",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF16A34A)
                    )
                } else {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "₹${app.price.toInt()}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.textPrimary
                            )
                            if (app.effectiveDiscountPercent > 0) {
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${app.effectiveDiscountPercent}% OFF",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF16A34A)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = "Validity : Lifetime",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF16A34A)
                        )
                    }
                }
            }

            // Download Progress (Outside detail screen, in apps list)
            if (appProgress != null && (appProgress.isDownloading || appProgress.isPaused) && !appProgress.isCompleted && appProgress.progressPercent < 100) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (appProgress.isPaused) "Paused" else "Downloading",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (appProgress.isPaused) Color(0xFFD97706) else Color(0xFF00875A)
                    )
                    Text(
                        text = "${appProgress.progressPercent}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (appProgress.isPaused) Color(0xFFD97706) else Color(0xFF00875A)
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                LinearProgressIndicator(
                    progress = { (appProgress.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = if (appProgress.isPaused) Color(0xFFD97706) else Color(0xFF00875A),
                    trackColor = Color(0xFFE5E7EB)
                )
            }
        }
    }
}

// APP SECTION APP INSIDE INTERFACE (100% exact to app section app inside interface.jpg)
@Composable
private fun AppInsideDetailScreen(
    app: StoreApp,
    allApps: List<StoreApp>,
    courses: List<Course> = emptyList(),
    userOwnedCourses: Set<String> = emptySet(),
    onEpisodeClick: (Course, CourseEpisode) -> Unit = { _, _ -> },
    isOwned: Boolean,
    isPendingApproval: Boolean,
    onBackClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onBuyClick: () -> Unit,
    onApplyCouponDiscount: ((Double, String?) -> Unit)? = null,
    onSelectApp: (StoreApp) -> Unit,
    context: android.content.Context,
    viewModel: AppViewModel
) {
    var previewScreenshotIndex by remember { mutableStateOf<Int?>(null) }
    var showCouponDialog by remember { mutableStateOf(false) }
    var couponInput by remember { mutableStateOf("") }
    var couponError by remember { mutableStateOf<String?>(null) }
    var isSearchActive by remember { mutableStateOf(false) }
    var internalSearchQuery by remember { mutableStateOf("") }
    val highlights by viewModel.highlights.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    val screenshots = remember(app) {
        val list = app.screenshots.filter { it.isNotBlank() }.toMutableList()
        if (list.isEmpty() && app.logo.isNotBlank()) {
            list.add(app.logo)
        }
        list
    }

    // Fullscreen Screenshot Preview with Prev / Next Navigation!
    if (previewScreenshotIndex != null) {
        val currIndex = previewScreenshotIndex!!
        Dialog(
            onDismissRequest = { previewScreenshotIndex = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.95f))
            ) {
                // Top Bar with Counter and Close
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${currIndex + 1} / ${screenshots.size}",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { previewScreenshotIndex = null },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                // Main Screenshot Center
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 70.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = screenshots[currIndex],
                        contentDescription = "Screenshot Preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Fit
                    )
                }

                // Previous Button
                if (currIndex > 0) {
                    IconButton(
                        onClick = { previewScreenshotIndex = currIndex - 1 },
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 12.dp)
                            .size(48.dp)
                            .background(Color.White.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }

                // Next Button
                if (currIndex < screenshots.size - 1) {
                    IconButton(
                        onClick = { previewScreenshotIndex = currIndex + 1 },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 12.dp)
                            .size(48.dp)
                            .background(Color.White.copy(alpha = 0.3f), CircleShape)
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.surface)
    ) {
        // 1. Play Store Style Top Bar - Back button, App Title & Real Search Icon (Cleanly Aligned)
        Surface(
            color = AppColors.headerBg,
            shadowElevation = 0.5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(56.dp)
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick, modifier = Modifier.size(42.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AppColors.textPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = app.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            val rawUpdateUrl = appSettings.updateDownloadUrl.trim()
                            val shareUrl = if (rawUpdateUrl.isNotEmpty()) {
                                rawUpdateUrl
                            } else {
                                app.downloadUrl.trim().ifEmpty { "https://example.com" }
                            }
                            val shareText = if (rawUpdateUrl.isNotEmpty()) {
                                "Check out ${app.title} update link: $shareUrl"
                            } else {
                                "Check out ${app.title}: $shareUrl"
                            }
                            try {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "${app.title} Download & Update Link")
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Share Link via")
                                shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(shareIntent)
                            } catch (e: Exception) {
                                viewModel.showToast("Unable to share link")
                            }
                        },
                        modifier = Modifier.size(42.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = AppColors.textPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(onClick = { isSearchActive = true }, modifier = Modifier.size(42.dp)) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = AppColors.textPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // Search Inside App Overlay Dialog / Sheet
        if (isSearchActive) {
            Dialog(
                onDismissRequest = {
                    isSearchActive = false
                    internalSearchQuery = ""
                },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    color = AppColors.background
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    isSearchActive = false
                                    internalSearchQuery = ""
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Close Search",
                                    tint = AppColors.textPrimary
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            OutlinedTextField(
                                value = internalSearchQuery,
                                onValueChange = { internalSearchQuery = it },
                                placeholder = {
                                    Text(
                                        text = "Search apps, courses, highlights...",
                                        fontSize = 13.sp,
                                        color = AppColors.textSecondary
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(20.dp),
                                trailingIcon = {
                                    if (internalSearchQuery.isNotEmpty()) {
                                        IconButton(onClick = { internalSearchQuery = "" }) {
                                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = AppColors.textSecondary)
                                        }
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandPrimary,
                                    unfocusedBorderColor = AppColors.border,
                                    focusedContainerColor = AppColors.surface,
                                    unfocusedContainerColor = AppColors.surface,
                                    focusedTextColor = AppColors.textPrimary,
                                    unfocusedTextColor = AppColors.textPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val q = internalSearchQuery.trim()
                        val matchedApps = remember(allApps, q) {
                            if (q.isBlank()) emptyList()
                            else allApps.filter {
                                it.title.contains(q, ignoreCase = true) ||
                                it.description.contains(q, ignoreCase = true) ||
                                it.category.contains(q, ignoreCase = true)
                            }
                        }
                        val matchedCourses = remember(courses, q) {
                            if (q.isBlank()) emptyList()
                            else courses.filter {
                                it.title.contains(q, ignoreCase = true) ||
                                it.description.contains(q, ignoreCase = true) ||
                                it.categoryName.contains(q, ignoreCase = true)
                            }
                        }
                        val matchedHighlights = remember(highlights, q) {
                            if (q.isBlank()) emptyList()
                            else highlights.filter {
                                it.title.contains(q, ignoreCase = true)
                            }
                        }

                        if (q.isBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Type to search apps, courses, stories & highlights",
                                    color = AppColors.textSecondary,
                                    fontSize = 14.sp
                                )
                            }
                        } else if (matchedApps.isEmpty() && matchedCourses.isEmpty() && matchedHighlights.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No results found for '$q'",
                                    color = AppColors.textSecondary,
                                    fontSize = 14.sp
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (matchedApps.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = "📱 Apps & Software (${matchedApps.size})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = AppColors.textPrimary
                                        )
                                    }
                                    items(matchedApps, key = { "sr_app_${it.id}" }) { itemApp ->
                                        Card(
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.border),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    isSearchActive = false
                                                    onSelectApp(itemApp)
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(Color(0xFFF3F4F6))
                                                ) {
                                                    if (itemApp.logo.isNotEmpty()) {
                                                        AsyncImage(
                                                            model = itemApp.logo,
                                                            contentDescription = itemApp.title,
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = itemApp.title,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = AppColors.textPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${if (itemApp.isSoftware) "💻 Software" else "📱 App"} • ${itemApp.category}",
                                                        fontSize = 11.sp,
                                                        color = AppColors.textSecondary
                                                    )
                                                }
                                                Text(
                                                    text = if (itemApp.isFree) "Free" else "₹${itemApp.price.toInt()}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = if (itemApp.isFree) Color(0xFF22C55E) else BrandPrimary
                                                )
                                            }
                                        }
                                    }
                                }

                                if (matchedCourses.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = "🎓 Courses (${matchedCourses.size})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = AppColors.textPrimary,
                                            modifier = Modifier.padding(top = 8.dp)
                                        )
                                    }
                                    items(matchedCourses, key = { "sr_crs_${it.id}" }) { itemCrs ->
                                        Card(
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.border),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    isSearchActive = false
                                                    viewModel.selectedCourseForDetail.value = itemCrs
                                                    viewModel.studentActiveTab.value = StudentTab.COURSES
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PlayCircle,
                                                    contentDescription = null,
                                                    tint = BrandPrimary,
                                                    modifier = Modifier.size(36.dp)
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = itemCrs.title,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = AppColors.textPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "Course • ${itemCrs.categoryName}",
                                                        fontSize = 11.sp,
                                                        color = AppColors.textSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (matchedHighlights.isNotEmpty()) {
                                    item {
                                        Text(
                                            text = "✨ Highlights (${matchedHighlights.size})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = AppColors.textPrimary,
                                            modifier = Modifier.padding(top = 8.dp)
                                        )
                                    }
                                    items(matchedHighlights, key = { "sr_hl_${it.id}" }) { itemHl ->
                                        Card(
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.border),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    isSearchActive = false
                                                    viewModel.selectedHighlightForReel.value = itemHl
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFEDE9FE)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = null,
                                                        tint = BrandPrimary,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = itemHl.title,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        color = AppColors.textPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "Story / Highlight • ${itemHl.viewsCount} views • ${itemHl.likesCount} likes",
                                                        fontSize = 11.sp,
                                                        color = AppColors.textSecondary
                                                    )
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
        }

        // 2. Scrollable Body
        val isRefreshing by viewModel.isRefreshing.collectAsState()

        @OptIn(ExperimentalMaterial3Api::class)
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refreshData() },
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, bottom = 100.dp)
            ) {
            val appOpensCount = viewModel.getAppOpens(app.id)

            // App Icon & Title Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFF3F4F6))
                        .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(18.dp))
                ) {
                    if (app.logo.isNotEmpty()) {
                        AsyncImage(
                            model = app.logo,
                            contentDescription = app.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = app.title.take(1).uppercase(),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF00875A)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = app.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.textPrimary,
                        lineHeight = 26.sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = app.category.ifEmpty { "MrAarif Official" },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00875A)
                    )
                    val appVersionDisplay = remember(app.version) {
                        val ver = app.version.trim()
                        if (ver.isEmpty()) "v1.0.0"
                        else if (ver.startsWith("v", ignoreCase = true) || ver.startsWith("ver", ignoreCase = true)) ver
                        else "v$ver"
                    }
                    if (app.isFree) {
                        Text(
                            text = "Free • $appVersionDisplay",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF22C55E),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    } else {
                        // Price section thoda upar
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Text(
                                text = "₹${app.price.toInt()}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = AppColors.textPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "• $appVersionDisplay",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.textSecondary
                            )
                            if (app.effectiveOriginalPrice > app.price) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "₹${app.effectiveOriginalPrice.toInt()}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF9CA3AF),
                                    style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                )
                            }
                            if (app.effectiveDiscountPercent > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFDCFCE7), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "${app.effectiveDiscountPercent}% OFF",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF16A34A)
                                    )
                                }
                            }
                        }
                        // Uske niche "Validity : Lifetime"
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Validity : Lifetime",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            val appRating = remember(app) {
                val ratingList = listOf("4.6", "4.8", "4.7", "4.9", "4.5")
                if (app.rating.isNotBlank() && app.rating != "4.9") app.rating
                else ratingList[kotlin.math.abs(app.id.hashCode()) % ratingList.size]
            }
            val appReviews = remember(app) {
                val rev = 45 + (kotlin.math.abs(app.id.hashCode() / 7) % 850)
                if (rev >= 100) "${String.format(Locale.US, "%.1fK", rev / 100.0)} reviews" else "$rev reviews"
            }
            val appSize = remember(app) {
                if (app.size.isNotBlank()) app.size else "31 MB"
            }
            val appRated = remember(app) {
                val list = listOf("3+", "7+", "12+", "16+")
                list[kotlin.math.abs(app.id.hashCode() / 13) % list.size]
            }
            val appDownloads = remember(app) {
                // Har app ka alag alag ho, 10 se lekar 1k+ 2k+ yani 10k ke ander hi rahe
                val base = 150 + (kotlin.math.abs(app.id.hashCode() / 11) % 8500)
                val total = base.toLong().coerceIn(10L, 9500L)
                if (total >= 1000) {
                    val thousands = total / 1000
                    val hundreds = (total % 1000) / 100
                    if (hundreds > 0) "${thousands}.${hundreds}K+" else "${thousands}K+"
                } else {
                    "${(total / 10) * 10}+"
                }
            }

            // Metrics Row (Google Play Store style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Metric 1: Rating
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = appRating, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.textPrimary)
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(Icons.Default.Star, contentDescription = null, tint = AppColors.textPrimary, modifier = Modifier.size(13.dp))
                    }
                    Text(text = appReviews, fontSize = 11.sp, color = AppColors.textSecondary)
                }

                Box(modifier = Modifier.size(width = 1.dp, height = 28.dp).background(AppColors.border))

                // Metric 2: Size
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = AppColors.textPrimary, modifier = Modifier.size(15.dp))
                    Text(text = appSize, fontSize = 11.sp, color = AppColors.textSecondary)
                }

                Box(modifier = Modifier.size(width = 1.dp, height = 28.dp).background(AppColors.border))

                // Metric 3: Rated
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .border(1.dp, AppColors.textPrimary, RoundedCornerShape(3.dp))
                            .padding(horizontal = 4.dp, vertical = 0.5.dp)
                    ) {
                        Text(text = appRated, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AppColors.textPrimary)
                    }
                    Text(text = "Rated for $appRated", fontSize = 11.sp, color = AppColors.textSecondary)
                }

                Box(modifier = Modifier.size(width = 1.dp, height = 28.dp).background(AppColors.border))

                // Metric 4: Downloads
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = appDownloads, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = AppColors.textPrimary)
                    Text(text = "Downloads", fontSize = 11.sp, color = AppColors.textSecondary)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            val downloadProgressMap by viewModel.appDownloadProgress.collectAsState()
            val appProgress = downloadProgressMap[app.id]
                ?: remember(app.id) { com.example.data.util.AppDownloadHelper.getAppDownloadStatus(context, app.id, app.title, app.downloadUrl) }
            val downloadedFilesList by viewModel.downloadedFiles.collectAsState()
            val cleanName = app.title.replace("[^a-zA-Z0-9_.-]".toRegex(), "_")
            val extDir = remember(context) {
                context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
                    ?: java.io.File(context.filesDir, "downloads")
            }
            val isApkTarget = !app.isSoftware && (
                app.downloadUrl.contains(".apk", ignoreCase = true) ||
                app.title.contains("apk", ignoreCase = true)
            )
            val verifiedDiskFile = remember(app.id, app.title, downloadedFilesList, appProgress) {
                com.example.data.util.AppDownloadHelper.isAppFullyDownloadedAndValid(
                    context = context,
                    appId = app.id,
                    title = app.title,
                    isApk = isApkTarget
                )
            }
            val localRecord = remember(downloadedFilesList, app) {
                downloadedFilesList.firstOrNull {
                    (it.appId.isNotBlank() && it.appId == app.id) ||
                    it.title.equals(app.title, ignoreCase = true) ||
                    it.name.startsWith(cleanName, ignoreCase = true)
                }
            }

            // Main Action Button Area
            if (app.isFree || isOwned) {
                val isActivelyDownloading = appProgress != null &&
                    (appProgress.isDownloading || appProgress.isPaused) &&
                    !appProgress.isCompleted &&
                    appProgress.progressPercent < 100

                if (isActivelyDownloading) {
                    val percent = appProgress.progressPercent.coerceIn(0, 99)
                    val isPaused = appProgress.isPaused

                    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.55f,
                        targetValue = 0.95f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(800),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulseAlpha"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // In-Button background fill progress bar
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFE2E8F0))
                                .clickable { viewModel.togglePauseDownload(app.id) }
                        ) {
                            // Filled progress bar effect from left: 0 to width: percent%
                            Box(
                                modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction = (percent / 100f).coerceIn(0f, 1f))
                                .background(
                                    if (isPaused) Color(0xFFF59E0B).copy(alpha = pulseAlpha)
                                    else Color(0xFF00875A)
                                )
                            )

                            // Centered text label (No ⏳ icon!)
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val labelText = if (isPaused) "$percent%  ⏸ Paused" else "$percent%"
                                Text(
                                    text = labelText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (percent > 45 || isPaused) Color.White else Color(0xFF1E293B)
                                )
                            }
                        }

                        // Right-side Delete/Cancel download button
                        IconButton(
                            onClick = { viewModel.cancelDownloadInApp(app.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEE2E2))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel Download",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else if (verifiedDiskFile != null) {
                    val isApk = isApkTarget || verifiedDiskFile.name.endsWith(".apk", ignoreCase = true)

                    val isUrlChanged = remember(app.downloadUrl, localRecord) {
                        if (localRecord == null || app.downloadUrl.isBlank()) false
                        else localRecord.url.isNotBlank() && !localRecord.url.trim().equals(app.downloadUrl.trim(), ignoreCase = true)
                    }

                    // Download hone ke baad 2 button show ho: "Install App" / "Open File" aur "Re-download" (ya "Update" jab admin url change kare)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Button 1: "Install App" or "Open File" (iOS 27 Liquid Glass Frost)
                        IOS27LiquidActionButton(
                            onClick = {
                                if (isApk) {
                                    val dlId = appProgress?.downloadId ?: localRecord?.downloadId ?: -1L
                                    com.example.data.util.AppDownloadHelper.promptInstallApk(context, verifiedDiskFile.absolutePath, dlId)
                                } else {
                                    if (localRecord != null) {
                                        viewModel.openDownloadedFile(context, localRecord)
                                    } else {
                                        val dummyRecord = com.example.data.model.DownloadedFileRecord(
                                            id = "disk_${verifiedDiskFile.name.hashCode()}",
                                            name = verifiedDiskFile.name,
                                            title = app.title,
                                            filePath = verifiedDiskFile.absolutePath,
                                            sizeBytes = verifiedDiskFile.length(),
                                            isApk = false
                                        )
                                        viewModel.openDownloadedFile(context, dummyRecord)
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(24.dp),
                            icon = Icons.Default.DownloadDone,
                            text = if (isApk) "Install App" else "Open File",
                            containerColor = Color(0xFF00875A)
                        )

                        // Button 2: "Re-download" or "Update" (agar admin ne URL update kiya ho)
                        OutlinedButton(
                            onClick = onDownloadClick,
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(24.dp),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, if (isUrlChanged) Color(0xFF2563EB) else Color(0xFF00875A)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isUrlChanged) Color(0xFFEFF6FF) else Color.Transparent
                            )
                        ) {
                            Icon(
                                imageVector = if (isUrlChanged) Icons.Default.Refresh else Icons.Default.Download,
                                contentDescription = if (isUrlChanged) "Update" else "Re-download",
                                tint = if (isUrlChanged) Color(0xFF2563EB) else Color(0xFF00875A),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isUrlChanged) "Update" else "Re-download",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUrlChanged) Color(0xFF2563EB) else Color(0xFF00875A)
                            )
                        }

                    }
                } else {
                    val isFailed = appProgress?.isFailed == true
                    IOS27LiquidActionButton(
                        onClick = {
                            viewModel.recordAppDownload(app.id)
                            onDownloadClick()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        icon = if (isFailed) Icons.Default.Refresh else Icons.Default.Download,
                        text = if (isFailed) "Retry Download" else "Download",
                        containerColor = if (isFailed) Color(0xFFD97706) else Color(0xFF00875A)
                    )
                }
            } else if (isPendingApproval) {
                Button(
                    onClick = { viewModel.showToast("Payment under review. Admin will approve shortly!") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
                ) {
                    Text(text = "Verification Pending ⏳ (Admin Will Approve)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            } else {
                IOS27LiquidActionButton(
                    onClick = onBuyClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    icon = Icons.Default.CreditCard,
                    text = "Pay to Download",
                    containerColor = Color(0xFF7C3AED)
                )

                // "Use coupon code" option directly under Pay to Download
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(
                        onClick = {
                            couponInput = ""
                            couponError = null
                            showCouponDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "🎟️ Use coupon code",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF00875A),
                            style = TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)
                        )
                    }
                }
            }

            if (screenshots.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))

                // Screenshots Horizontal Carousel
                Text(
                    text = "Screenshots (${screenshots.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(screenshots.size) { idx ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .width(130.dp)
                                .height(220.dp)
                                .clickable { previewScreenshotIndex = idx },
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            AsyncImage(
                                model = screenshots[idx],
                                contentDescription = "Screenshot ${idx + 1}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                             )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // About this app section (Expandable via right arrow button)
            var isAboutExpanded by remember { mutableStateOf(false) }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isAboutExpanded = !isAboutExpanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "About this app",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.textPrimary
                )
                IconButton(
                    onClick = { isAboutExpanded = !isAboutExpanded },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (isAboutExpanded) Icons.Default.KeyboardArrowUp else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = if (isAboutExpanded) "Collapse" else "Expand full description",
                        tint = AppColors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = app.description.ifEmpty { "Simple. Reliable. Private.\nEnjoy high quality features and unlimited premium tools." },
                fontSize = 13.sp,
                color = AppColors.textSecondary,
                lineHeight = 19.sp,
                maxLines = if (isAboutExpanded) Int.MAX_VALUE else 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!isAboutExpanded && (app.description.length > 25 || app.description.contains("\n"))) {
                Text(
                    text = "...more",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimary,
                    modifier = Modifier
                        .clickable { isAboutExpanded = true }
                        .padding(top = 2.dp)
                )
            } else if (isAboutExpanded) {
                Text(
                    text = "Show less",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimary,
                    modifier = Modifier
                        .clickable { isAboutExpanded = false }
                        .padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .border(1.dp, AppColors.border, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "#1 top free in ${app.category}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Suggested Apps ("Similar Apps") - category wise as requested
            val similarApps = remember(allApps, app) {
                val sameCategory = allApps.filter { it.id != app.id && it.category.equals(app.category, ignoreCase = true) }
                if (sameCategory.isNotEmpty()) sameCategory.take(6)
                else allApps.filter { it.id != app.id }.take(6)
            }
            if (similarApps.isNotEmpty()) {
                Text(
                    text = "Similar Apps",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(similarApps, key = { it.id }) { simApp ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.border),
                            elevation = CardDefaults.cardElevation(2.dp),
                            modifier = Modifier
                                .width(120.dp)
                                .clickable { onSelectApp(simApp) }
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(AppColors.chipBg)
                                ) {
                                    if (simApp.logo.isNotEmpty()) {
                                        AsyncImage(
                                            model = simApp.logo,
                                            contentDescription = simApp.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = simApp.title,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (simApp.isFree) "Free" else "₹${simApp.price.toInt()}",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (simApp.isFree) Color(0xFF22C55E) else AppColors.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    }

    if (showCouponDialog) {
        AlertDialog(
            onDismissRequest = { showCouponDialog = false },
            title = { Text("🎟️ Use Coupon Code", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    Text("Enter coupon code for '${app.title}':", fontSize = 13.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = couponInput,
                        onValueChange = {
                            couponInput = it.uppercase().trim()
                            couponError = null
                        },
                        placeholder = { Text("e.g. APP20, APP50, FREE100") },
                        singleLine = true,
                        isError = couponError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (couponError != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(couponError!!, color = Color(0xFFDC2626), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val code = couponInput.trim().uppercase()
                        if (code.isEmpty()) {
                            couponError = "Please enter a coupon code"
                            return@Button
                        }
                        val c100 = app.coupon100.trim().uppercase()
                        val c50 = app.coupon50.trim().uppercase()
                        val c20 = app.coupon20.trim().uppercase()

                        when {
                            c100.isNotEmpty() && code == c100 -> {
                                showCouponDialog = false
                                viewModel.unlockAppWithCoupon(app.id, app.title)
                            }
                            c50.isNotEmpty() && code == c50 -> {
                                showCouponDialog = false
                                val discounted = app.price * 0.5
                                onApplyCouponDiscount?.invoke(discounted, app.coupon50Qr.ifEmpty { null })
                            }
                            c20.isNotEmpty() && code == c20 -> {
                                showCouponDialog = false
                                val discounted = app.price * 0.8
                                onApplyCouponDiscount?.invoke(discounted, app.coupon20Qr.ifEmpty { null })
                            }
                            else -> {
                                couponError = "Invalid coupon code for this app"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00875A))
                ) {
                    Text("Apply Coupon")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCouponDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// 3. STUDENT COURSES TAB
@Composable
private fun StudentCoursesTab(
    courses: List<Course>,
    categories: List<com.example.data.model.Category>,
    userOwnedCourses: Set<String>,
    viewModel: AppViewModel,
    isOnline: Boolean = true,
    externalSearch: String = "",
    onBuyCourseClick: ((Course) -> Unit)? = null,
    onEpisodeClick: (Course, CourseEpisode) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Recent") }

    val effectiveSearch = if (externalSearch.isNotBlank()) externalSearch else search

    val freeCoursesCount = remember(courses) { courses.count { (it.price == 0.0 || it.episodes.any { ep -> ep.isFree }) && !it.isComingSoon } }

    val filtered = remember(courses, effectiveSearch, selectedCategory) {
        var list = courses
        if (selectedCategory == "Free") {
            list = list.filter { (it.price == 0.0 || it.episodes.any { ep -> ep.isFree }) && !it.isComingSoon }
        } else if (selectedCategory != "Recent" && selectedCategory != "ALL") {
            list = list.filter { it.categoryName.equals(selectedCategory, ignoreCase = true) }
        }
        if (effectiveSearch.isNotBlank()) {
            list = list.filter {
                it.title.contains(effectiveSearch, ignoreCase = true) ||
                it.description.contains(effectiveSearch, ignoreCase = true) ||
                it.categoryName.contains(effectiveSearch, ignoreCase = true)
            }
        }
        list
    }

    // Matching episodes in Courses Tab search
    val matchingEpisodes = remember(courses, effectiveSearch) {
        if (effectiveSearch.isBlank()) emptyList()
        else courses.flatMap { course ->
            val eps = if (course.episodes.isNotEmpty()) course.episodes else if (course.effectiveVideoUrl.isNotEmpty()) {
                listOf(
                    CourseEpisode(
                        id = "ep_1",
                        episodeNumber = 1,
                        title = course.title,
                        description = "Full Lesson",
                        videoUrl = course.effectiveVideoUrl,
                        duration = "Full Lesson",
                        notesUrl = course.notesUrl,
                        isFree = false
                    )
                )
            } else emptyList()
            eps.filter { it.title.contains(effectiveSearch, ignoreCase = true) }.map { Pair(course, it) }
        }
    }

    val courseCategoriesRowState = rememberLazyListState()

    val isRefreshing by viewModel.isRefreshing.collectAsState()

    @OptIn(ExperimentalMaterial3Api::class)
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshData() },
        modifier = Modifier.fillMaxSize()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 58.dp, bottom = 100.dp)
        ) {
            // Matched Episodes if searching
            if (matchingEpisodes.isNotEmpty()) {
            item(key = "courses_matching_episodes_title") {
                Text(
                    text = "🎬 Matching Episodes (${matchingEpisodes.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimary
                )
            }
            items(matchingEpisodes, key = { "mep_${it.first.id}_${it.second.id}" }) { (course, ep) ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEFF0F6)),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEpisodeClick(course, ep) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PlayCircle, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = ep.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextMain)
                            Text(text = "Course: ${course.title}", fontSize = 11.sp, color = TextSecondary)
                        }
                        Button(
                            onClick = { onEpisodeClick(course, ep) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Watch Now", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty() && matchingEpisodes.isEmpty()) {
            item(key = "courses_empty_state") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No courses found.", color = TextSecondary)
                }
            }
        } else {
            items(filtered, key = { it.id }) { course ->
                val isOwned = userOwnedCourses.contains(course.id) || (course.price <= 0.0 && !course.isComingSoon)
                CourseItemCard(
                    course = course,
                    isOwned = isOwned,
                    onClick = { viewModel.selectedCourseForDetail.value = course },
                    onBuyClick = { onBuyCourseClick?.invoke(course) ?: run { viewModel.selectedCourseForPayment.value = course } },
                    viewModel = viewModel
                )
            }
        }
    }

    // Sticky Fixed Category Bar at Top with Liquid Glass transparent blur look
    CoursesCategoryBar(
        selectedCategory = selectedCategory,
        onSelectCategory = { selectedCategory = it },
        coursesCount = courses.size,
        freeCoursesCount = freeCoursesCount,
        categories = categories,
        rowState = courseCategoriesRowState,
        modifier = Modifier.align(Alignment.TopCenter)
    )
}
}
}

// MODAL: APP BUY / UNLOCK BOTTOM SHEET
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppBuyBottomSheet(
    app: StoreApp,
    adminSettings: com.example.data.model.AdminSettings,
    onDismiss: () -> Unit,
    context: android.content.Context,
    viewModel: AppViewModel
) {
    var utrNumber by remember { mutableStateOf("") }
    var isSubmitted by remember { mutableStateOf(false) }

    val upiId = adminSettings.upi.ifEmpty { "admin@upi" }
    val effectiveQrUrl = if (app.qrCodeUrl.isNotEmpty()) {
        app.qrCodeUrl
    } else if (adminSettings.qr.isNotEmpty()) {
        adminSettings.qr
    } else {
        "https://api.qrserver.com/v1/create-qr-code/?size=250x250&data=upi://pay?pa=$upiId%26pn=AppStore%26am=${app.price.toInt()}%26cu=INR"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp, vertical = 14.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (app.isFree) "Download App" else "Unlock & Buy App",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextMain
        )

        Spacer(modifier = Modifier.height(12.dp))

        // App Info Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (app.logo.isNotEmpty()) {
                AsyncImage(
                    model = app.logo,
                    contentDescription = app.title,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = app.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextMain)
                Text(text = app.category, fontSize = 12.sp, color = TextSecondary)
                Text(
                    text = if (app.isFree) "Free Download" else "Price: ₹${app.price.toInt()}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (app.isFree) Color(0xFF2E7D32) else BrandPrimary
                )
                if (!app.isFree && app.price > 0.0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Validity : Lifetime",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF16A34A)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (!app.isFree) {
            // QR Code for payment
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE)),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Scan QR to Pay ₹${app.price.toInt()}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    AsyncImage(
                        model = effectiveQrUrl,
                        contentDescription = "Payment QR Code",
                        modifier = Modifier
                            .size(190.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "UPI: $upiId", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextMain)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Copy",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary,
                            modifier = Modifier.clickable {
                                val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                val clip = android.content.ClipData.newPlainText("UPI ID", upiId)
                                clipboard.setPrimaryClip(clip)
                                viewModel.showToast("UPI ID Copied: $upiId")
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // UTR Submission
            OutlinedTextField(
                value = utrNumber,
                onValueChange = { utrNumber = it },
                label = { Text("Transaction ID / UTR Number") },
                placeholder = { Text("e.g. 423985729103") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    if (utrNumber.isBlank()) {
                        viewModel.showToast("Please enter transaction ID / UTR")
                    } else {
                        isSubmitted = true
                        viewModel.showToast("Verification submitted! APK Download is ready.")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Text(if (isSubmitted) "Verified ✓" else "Verify & Get Download Link", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Direct Download APK Button
        IOS27LiquidActionButton(
            onClick = {
                viewModel.downloadAppInApp(context, app)
                onDismiss()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            icon = Icons.Default.Download,
            text = if (app.isFree || isSubmitted) "Download APK Now" else "Direct Download (if unlocked)",
            containerColor = if (app.isFree || isSubmitted) Color(0xFF1B5E20) else Color(0xFF455A64)
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// SCREENSHOT FULL PREVIEW DIALOG
@Composable
private fun ScreenshotPreviewDialog(
    imageUrl: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Screenshot Preview",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Fit
                )
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

// ALL HIGHLIGHTS SECTION SCREEN / DIALOG (Opened on clicking "All" from Home Highlights)
@Composable
fun AllHighlightsSectionDialog(
    highlights: List<HighlightItem>,
    likedHighlightIds: Set<String>,
    onSelectHighlight: (HighlightItem) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("Latest") } // "Latest", "Most Views", "Oldest"

    val filteredList = remember(highlights, selectedFilter) {
        when (selectedFilter) {
            "Most Views" -> highlights.sortedByDescending { it.viewsCount }
            "Oldest" -> highlights.sortedBy { it.timestamp }
            else -> highlights.sortedByDescending { it.timestamp }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = true)
    ) {
        BackHandler { onDismiss() }
        Scaffold(
            topBar = {
                Surface(
                    color = AppColors.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.statusBarsPadding()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onDismiss) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = AppColors.textPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    Text(
                                        text = "Highlights & Stories",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AppColors.textPrimary
                                    )
                                    Text(
                                        text = "${highlights.size} Updates available",
                                        fontSize = 11.sp,
                                        color = AppColors.textSecondary
                                    )
                                }
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = AppColors.textSecondary)
                            }
                        }

                        // Filter Chips ("Latest", "Most Views", "Oldest") - iOS 27 Liquid Glass Animated Chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val filters = listOf(
                                "Latest" to "⚡ Latest",
                                "Most Views" to "🔥 Most Views",
                                "Oldest" to "⏳ Oldest"
                            )
                            filters.forEach { (key, label) ->
                                val isSelected = selectedFilter == key
                                CategoryChipItem(
                                    title = label,
                                    isSelected = isSelected,
                                    onClick = { selectedFilter = key }
                                )
                            }
                        }
                    }
                }
            },
            containerColor = AppColors.background
        ) { padding ->
            if (filteredList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color(0xFFCBD5E1), modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No highlights found", color = TextSecondary, fontSize = 14.sp)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredList, key = { "grid_${it.id}" }) { hl ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            border = androidx.compose.foundation.BorderStroke(1.8.dp, Color(0xFF25D366)),
                            colors = CardDefaults.cardColors(containerColor = Color.Black),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.68f)
                                .clickable {
                                    onSelectHighlight(hl)
                                }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = hl.thumbnailUrl.ifEmpty { hl.mediaUrl },
                                    contentDescription = hl.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0x55000000), Color.Transparent, Color(0xEE000000))
                                            )
                                        )
                                )

                                // Top Badges
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(Color(0xFF25D366), CircleShape)
                                            .border(1.5.dp, Color.White, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (hl.isVideo) Icons.Default.PlayArrow else Icons.Default.CameraAlt,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }

                                    // Top right views badge: always visible outside
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.75f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Visibility,
                                                contentDescription = "Views",
                                                tint = Color.White,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = "${hl.viewsCount} views",
                                                color = Color.White,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Bottom Details
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = hl.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        // Views count pill
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.65f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Visibility,
                                                    contentDescription = "Views",
                                                    tint = Color.White.copy(alpha = 0.9f),
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "${hl.viewsCount} views",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color.White
                                                )
                                            }
                                        }

                                        // Likes count pill
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.65f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Favorite,
                                                    contentDescription = "Likes",
                                                    tint = if (likedHighlightIds.contains(hl.id)) Color(0xFFE1306C) else Color.White.copy(alpha = 0.85f),
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "${hl.likesCount} likes",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color.White
                                                )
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
    }
}

// FULLSCREEN REEL / STORY VIEWER DIALOG (Instagram / Facebook Stories & Reels Style)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HighlightReelViewerDialog(
    initialHighlight: HighlightItem?,
    highlights: List<HighlightItem>,
    likedHighlightIds: Set<String>,
    onToggleLike: (String) -> Unit,
    onIncrementView: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (highlights.isEmpty()) {
        onDismiss()
        return
    }

    var selectedFilter by remember { mutableStateOf("Latest") } // "Latest", "Most Views", "Old"

    val sortedHighlights = remember(highlights, selectedFilter) {
        when (selectedFilter) {
            "Most Views" -> highlights.sortedByDescending { it.viewsCount }
            "Old" -> highlights.sortedBy { it.timestamp }
            else -> highlights.sortedByDescending { it.timestamp }
        }
    }

    val initialIndex = remember(sortedHighlights, initialHighlight) {
        if (initialHighlight != null) {
            val idx = sortedHighlights.indexOfFirst { it.id == initialHighlight.id }
            if (idx >= 0) idx else 0
        } else 0
    }

    val pagerState = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, (sortedHighlights.size - 1).coerceAtLeast(0)),
        pageCount = { sortedHighlights.size }
    )

    // Sirf active page ka view count ho (pager paas wale page pehle compose
    // kar deta hai, unka count nahi badhna chahiye — iPhone jaisa)
    LaunchedEffect(pagerState.currentPage, sortedHighlights.size) {
        sortedHighlights.getOrNull(pagerState.currentPage)?.let { onIncrementView(it.id) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true
        )
    ) {
        BackHandler {
            onDismiss()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            VerticalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val hl = sortedHighlights[page]

                val isLiked = likedHighlightIds.contains(hl.id)
                // likesCount pehle se shared Supabase count hai (toggle par +/-1
                // wahi me judta hai) — upar se +1 dobara mat jodo
                val displayLikes = hl.likesCount

                Box(modifier = Modifier.fillMaxSize()) {
                    // Media (Video or Image)
                    val isVideoMedia = hl.isVideo || hl.mediaUrl.endsWith(".mp4", ignoreCase = true) ||
                            hl.mediaUrl.contains(".m3u8", ignoreCase = true) ||
                            hl.mediaUrl.contains("youtube.com", ignoreCase = true) ||
                            hl.mediaUrl.contains("youtu.be", ignoreCase = true)

                    if (isVideoMedia && hl.mediaUrl.isNotEmpty()) {
                        InAppCourseVideoPlayer(
                            videoUrl = hl.mediaUrl,
                            episodeTitle = hl.title,
                            fillMaxContainer = true,
                            allowPictureInPicture = false,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        val media = hl.mediaUrl.ifEmpty { hl.thumbnailUrl }
                        AsyncImage(
                            model = media,
                            contentDescription = hl.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }

                    // Top Gradient Shadow for readability
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xB3000000), Color.Transparent)
                                )
                            )
                    )

                    // Bottom Gradient Shadow for readability
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0xE6000000))
                                )
                            )
                    )

                    // Bottom Overlay: Title & Views
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 18.dp, bottom = 28.dp, end = 90.dp)
                    ) {
                        Text(
                            text = hl.title.ifEmpty { "Creator Highlight" },
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = null,
                                tint = Color(0xFFD1D5DB),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${hl.viewsCount} views",
                                color = Color(0xFFD1D5DB),
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Right Side Actions (Reels style): Like button & Counts
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Like Button
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { onToggleLike(hl.id) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color(0x33000000), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLiked) Color(0xFFEF4444) else Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$displayLikes",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Views Indicator
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(Color(0x33000000), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Visibility,
                                    contentDescription = "Views",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${hl.viewsCount}",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Top Overlay Bar: Close Button only (Category chips removed from player)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .background(Color(0x66000000), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

// 4. STUDENT PROFILE TAB
@Composable
private fun StudentProfileTab(
    user: com.example.data.model.AppUser?,
    courses: List<Course>,
    userOwnedCourses: Set<String>,
    supportLink: String,
    viewModel: AppViewModel,
    appSettings: com.example.data.model.AppSettings = com.example.data.model.AppSettings(),
    onEpisodeClick: (Course, CourseEpisode?) -> Unit = { _, _ -> },
    onAppClick: (StoreApp) -> Unit = {},
    onSwitchTab: (StudentTab) -> Unit = {}
) {
    val context = LocalContext.current
    val ownedList = remember(courses, userOwnedCourses) {
        courses.filter { (userOwnedCourses.contains(it.id) || it.price <= 0.0) && !it.isComingSoon }
    }
    val allApps by viewModel.apps.collectAsState()
    val ownedApps = remember(allApps, userOwnedCourses) {
        allApps.filter { userOwnedCourses.contains(it.id) || (!it.isFree && userOwnedCourses.contains(it.id)) }
    }
    val brandGradient = Brush.linearGradient(listOf(BrandPurple, BrandPrimary))
    val userAvatarUri by viewModel.userAvatar.collectAsState()
    val watchedMap by viewModel.watchedEpisodes.collectAsState()

    val totalWatchedCount = remember(watchedMap) {
        watchedMap.values.sumOf { it.size }
    }

    // Photo picker from gallery (copies to local file so it never expires and stays permanently)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val effectiveUid = user?.uid ?: "user_default"
                val avatarFile = File(context.filesDir, "avatar_${effectiveUid}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    avatarFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                val localUri = Uri.fromFile(avatarFile).toString()
                viewModel.updateProfileAvatar(localUri)
            } catch (_: Exception) {
                viewModel.updateProfileAvatar(uri.toString())
            }
        }
    }

    val isRefreshing by viewModel.isRefreshing.collectAsState()

    @OptIn(ExperimentalMaterial3Api::class)
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = { viewModel.refreshData() },
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp)
        ) {
        // Top Bar: Profile title on left & Logout option at the top right corner
        item(key = "profile_top_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp, start = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profile",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )

                // Top right corner: सिर्फ "Logout" with icon
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFFEE2E2))
                        .clickable { viewModel.logout() }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Logout",
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Logout",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFDC2626)
                    )
                }
            }
        }

        // User Profile Header Card
        item(key = "profile_header_card") {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Profile Avatar with Gallery Upload Badge
                    Box(
                        modifier = Modifier.size(92.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(brandGradient)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (userAvatarUri.isNotEmpty()) {
                                AsyncImage(
                                    model = userAvatarUri,
                                    contentDescription = "Profile Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(46.dp)
                                )
                            }
                        }

                        // Camera overlay badge
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(BrandPrimary)
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Change Photo",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // User Name with Edit Pencil Icon
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = user?.name?.ifEmpty { "Student" } ?: "Student",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = { viewModel.showEditProfileDialog.value = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Name",
                                tint = BrandPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = user?.email ?: "student@example.com",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .background(Color(0xFFEDE9FE), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (ownedList.isNotEmpty()) "⭐ PREMIUM STUDENT" else "📚 ACTIVE LEARNER",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.showEditProfileDialog.value = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Name", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Set Avatar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Learning Stats Card
        item(key = "profile_learning_stats") {
            Spacer(modifier = Modifier.height(14.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${ownedList.size}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary
                        )
                        Text(text = "Watch Now", fontSize = 11.sp, color = TextSecondary)
                    }
                    Box(modifier = Modifier.size(width = 1.dp, height = 30.dp).background(Color(0xFFEFF0F6)))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$totalWatchedCount",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentSuccess
                        )
                        Text(text = "Lessons Done", fontSize = 11.sp, color = TextSecondary)
                    }
                }
            }
        }

        // Creator Quiz Points Card
        item(key = "profile_quiz_points") {
            val userQuizPoints by viewModel.userQuizPoints.collectAsState()
            LaunchedEffect(Unit) { viewModel.refreshUserQuizPoints() }

            Spacer(modifier = Modifier.height(12.dp))
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFFDE68A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.showCreatorQuizDialog.value = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(Color(0xFFFEF3C7), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⭐", fontSize = 22.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Creator Quiz Points",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E)
                            )
                            Text(
                                text = "$userQuizPoints Points",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFD97706)
                            )
                        }
                    }
                    IOS27LiquidActionButton(
                        onClick = { viewModel.showCreatorQuizDialog.value = true },
                        text = "Play Quiz",
                        containerColor = Color(0xFFD97706),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // YouTube-style compact horizontal Watch History with View All
        item(key = "profile_watch_history") {
            val watchHistory by viewModel.watchHistory.collectAsState()
            LaunchedEffect(Unit) { viewModel.loadWatchHistory() }

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Watch History",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    if (watchHistory.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${watchHistory.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                }

                if (watchHistory.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.showWatchHistoryDialog.value = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "View All",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (watchHistory.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFF1F5F9), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.PlayCircle, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "No watched videos yet. Start learning to see history here.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(watchHistory.take(10), key = { it.id.ifEmpty { "${it.courseId}_${it.watchedTimestamp}" } }) { item ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .width(135.dp)
                                .clickable {
                                    val matchedCourse = courses.find { it.id == item.courseId }
                                    if (matchedCourse != null) {
                                        val ep = matchedCourse.episodes.find { it.id == item.episodeId }
                                        onEpisodeClick(matchedCourse, ep)
                                    } else if (item.videoUrl.isNotEmpty()) {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.videoUrl)))
                                        } catch (_: Exception) {}
                                    }
                                }
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(76.dp)
                                        .background(Color(0xFF0F172A))
                                ) {
                                    AsyncImage(
                                        model = item.thumbnailUrl.ifEmpty { "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=1200&q=85" },
                                        contentDescription = item.episodeTitle,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(28.dp)
                                            .background(Color(0x99000000), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (item.durationText.isNotEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .padding(4.dp)
                                                .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = item.durationText,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = item.episodeTitle.ifEmpty { item.courseTitle },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextMain,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.courseTitle,
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // YouTube-style compact horizontal My Courses with View All (matches Watch History)
        item(key = "profile_my_courses") {
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "My Courses",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    if (ownedList.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${ownedList.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                }

                if (ownedList.isNotEmpty()) {
                    TextButton(
                        onClick = { onSwitchTab(StudentTab.COURSES) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "View All",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (ownedList.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFF1F5F9), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "You haven't unlocked any courses yet. Browse catalog to start watching!",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ownedList, key = { it.id }) { course ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .width(135.dp)
                                .clickable {
                                    val firstEp = course.episodes.firstOrNull()
                                    onEpisodeClick(course, firstEp)
                                }
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(76.dp)
                                        .background(Color(0xFF0F172A))
                                ) {
                                    AsyncImage(
                                        model = course.bannerUrl.ifEmpty { "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=1200&q=85" },
                                        contentDescription = course.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(28.dp)
                                            .background(Color(0x99000000), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(4.dp)
                                            .background(Color(0xCC000000), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${course.episodes.size} eps",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = course.title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMain,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = course.categoryName.ifEmpty { "Master Course" },
                                        fontSize = 10.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // YouTube-style compact horizontal My Apps with View All (matches My Courses)
        item(key = "profile_my_apps") {
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = null,
                        tint = BrandPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "My Apps",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    if (ownedApps.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${ownedApps.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                    }
                }

                if (ownedApps.isNotEmpty()) {
                    TextButton(
                        onClick = { onSwitchTab(StudentTab.APPS) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "View All",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary
                        )
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = BrandPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (ownedApps.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFF1F5F9), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Apps, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "You haven't unlocked any apps yet. Browse catalog to start exploring!",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ownedApps, key = { it.id }) { app ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .width(135.dp)
                                .clickable {
                                    onAppClick(app)
                                }
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(76.dp)
                                        .background(Color(0xFFF3F4F6)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (app.logo.isNotEmpty()) {
                                        AsyncImage(
                                            model = app.logo,
                                            contentDescription = app.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Text(
                                            text = app.title.take(1).uppercase(),
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF00875A)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = app.title,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMain,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        lineHeight = 14.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (app.isFree) "Free App" else "Purchased ✓",
                                        fontSize = 10.sp,
                                        color = Color(0xFF16A34A),
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // In-App Downloads Card (Right below My Apps, as requested)
        item(key = "profile_downloads_card") {
            Spacer(modifier = Modifier.height(14.dp))
            val downloadedFilesList by viewModel.downloadedFiles.collectAsState()
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.showDownloadsHistoryDialog.value = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFFE0F2E9), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF0A8F3D), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "Downloads", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextMain)
                                if (downloadedFilesList.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFDCFCE7), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("${downloadedFilesList.size}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0A8F3D))
                                    }
                                }
                            }
                            Text(
                                text = if (downloadedFilesList.isEmpty()) "Saved in-app downloads" else "${downloadedFilesList.size} file(s) saved in device",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
            }
        }

        // Settings / Account Options
        item(key = "profile_account_settings_section") {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Account & Settings",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.textPrimary
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Theme Mode Card (Dark Mode / Light Mode / System Default)
            val currentThemeMode by viewModel.themeMode.collectAsState()
            val isDark = AppColors.isDark
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, AppColors.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        if (isDark) Color(0xFF312E81) else Color(0xFFFEF3C7),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isDark) com.example.ui.theme.ThemeMoonIcon else com.example.ui.theme.ThemeSunIcon,
                                    contentDescription = null,
                                    tint = if (isDark) Color(0xFFA5B4FC) else Color(0xFFD97706),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Theme & Appearance",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = AppColors.textPrimary
                                )
                                Text(
                                    text = when (currentThemeMode) {
                                        "DARK" -> "Dark Mode Active 🌙"
                                        "LIGHT" -> "Light Mode Active ☀️"
                                        else -> "System Default ⚙️"
                                    },
                                    fontSize = 12.sp,
                                    color = AppColors.textSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = currentThemeMode == "LIGHT",
                            onClick = { viewModel.setThemeMode("LIGHT") },
                            label = { Text("☀️ Light", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = currentThemeMode == "DARK",
                            onClick = { viewModel.setThemeMode("DARK") },
                            label = { Text("🌙 Dark", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = currentThemeMode == "SYSTEM",
                            onClick = { viewModel.setThemeMode("SYSTEM") },
                            label = { Text("⚙️ Auto", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 1. Support Chat Option (Direct Chat with Admin)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFE0E7FF)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.showSupportChatDialog.value = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFFEEF2FF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "Support Chat", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextMain)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFDCFCE7), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Direct Admin", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                }
                            }
                            Text(text = "Chat live with admin • Instant assistance", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Support & Help (External Support Links - Supports multiple links configured by admin)
            val allSupportLinks = remember(appSettings.supportLinks, supportLink) {
                val list = mutableListOf<com.example.data.model.SupportLink>()
                if (appSettings.supportLinks.isNotEmpty()) {
                    list.addAll(appSettings.supportLinks)
                }
                if (supportLink.isNotEmpty() && list.none { it.url.equals(supportLink, ignoreCase = true) }) {
                    list.add(com.example.data.model.SupportLink("main_support", "Official Support", supportLink))
                }
                list
            }
            var showSupportLinksDialog by remember { mutableStateOf(false) }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (allSupportLinks.isNotEmpty()) {
                            showSupportLinksDialog = true
                        } else {
                            viewModel.showToast("Support links not configured by admin yet")
                        }
                    }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFFEDE9FE), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.HeadsetMic, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = "Support & Help", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = TextMain)
                            Text(
                                text = if (allSupportLinks.size > 1) "${allSupportLinks.size} Support Channels Configured" else if (allSupportLinks.size == 1) allSupportLinks.first().title.ifEmpty { "1 Support Channel Available" } else "Contact Admin Support",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
            }

            // Dialog for multiple support channels
            if (showSupportLinksDialog) {
                AlertDialog(
                    onDismissRequest = { showSupportLinksDialog = false },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.HeadsetMic, contentDescription = null, tint = BrandPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Support & Help Channels", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        }
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Select an official channel to contact admin support:", fontSize = 13.sp, color = TextSecondary)
                            allSupportLinks.forEach { link ->
                                val lowerTitle = link.title.lowercase()
                                val lowerUrl = link.url.lowercase()
                                val channelColor = when {
                                    lowerTitle.contains("whatsapp") || lowerUrl.contains("wa.me") -> Color(0xFF25D366)
                                    lowerTitle.contains("telegram") || lowerUrl.contains("t.me") -> Color(0xFF229ED9)
                                    lowerTitle.contains("youtube") || lowerUrl.contains("youtu") -> Color(0xFFEF4444)
                                    lowerTitle.contains("instagram") -> Color(0xFFE1306C)
                                    lowerTitle.contains("email") || lowerUrl.contains("mailto:") || lowerUrl.contains("@") -> Color(0xFFF59E0B)
                                    else -> BrandPrimary
                                }
                                val channelIcon = when {
                                    lowerTitle.contains("youtube") || lowerUrl.contains("youtu") -> Icons.Default.PlayArrow
                                    lowerTitle.contains("instagram") -> Icons.Default.CameraAlt
                                    lowerTitle.contains("email") || lowerUrl.contains("mailto:") -> Icons.Default.Email
                                    else -> Icons.Default.Link
                                }

                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showSupportLinksDialog = false
                                            try {
                                                val raw = link.url.trim()
                                                val formatted = if (!raw.startsWith("http://", ignoreCase = true) &&
                                                    !raw.startsWith("https://", ignoreCase = true) &&
                                                    !raw.startsWith("mailto:", ignoreCase = true) &&
                                                    !raw.startsWith("tel:", ignoreCase = true)
                                                ) "https://$raw" else raw
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formatted)).apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                                context.startActivity(intent)
                                            } catch (e: Exception) {
                                                viewModel.showToast("Cannot open link: ${e.localizedMessage}")
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .background(channelColor.copy(alpha = 0.15f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(channelIcon, contentDescription = null, tint = channelColor, modifier = Modifier.size(18.dp))
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(text = link.title.ifEmpty { "Support Channel" }, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextMain)
                                                Text(text = link.url, fontSize = 11.sp, color = BrandPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showSupportLinksDialog = false }) {
                            Text("Close")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Privacy Policy link
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.showPolicyDialog.value = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFFEDE9FE), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Security, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "Privacy Policy", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
            }



            Spacer(modifier = Modifier.height(10.dp))

            // Check for Update Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                border = androidx.compose.foundation.BorderStroke(1.2.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.showUpdateDialog.value = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFFEDE9FE), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SystemUpdate, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "Check for Update", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextMain)
                                if (appSettings.updateDownloadUrl.isNotEmpty()) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFDCFCE7), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("v${appSettings.latestVersionName}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                    }
                                }
                            }
                            Text(text = "Current: v${com.example.BuildConfig.VERSION_NAME} • Latest: v${appSettings.latestVersionName}", fontSize = 12.sp, color = TextSecondary)
                        }
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Very bottom center: "Create by MD Aarif" in light grey color
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Create by MD Aarif",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF9CA3AF) // light grey color
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
}

// COURSE ITEM CARD COMPONENT (100% exact to user's design)
@Composable
private fun CourseItemCard(
    course: Course,
    isOwned: Boolean,
    onClick: () -> Unit,
    viewModel: AppViewModel,
    onBuyClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val watchedMap by viewModel.watchedEpisodes.collectAsState()
    val watchedSet = watchedMap[course.id] ?: emptySet()
    val totalEpisodes = course.episodes.size.coerceAtLeast(if (course.effectiveVideoUrl.isNotEmpty()) 1 else 0)
    val completedCount = if (course.episodes.isNotEmpty()) {
        course.episodes.count { watchedSet.contains(it.id) }
    } else {
        if (watchedSet.isNotEmpty()) 1 else 0
    }
    val progressRatio = if (totalEpisodes > 0) completedCount.toFloat() / totalEpisodes.toFloat() else 0f
    val cardViewsCount = course.viewsCount // Supabase courses.views_count (shared, iPhone jaisa)
    val cardViewsFormatted = remember(cardViewsCount) {
        if (cardViewsCount >= 1000) "${String.format(Locale.US, "%.1fK", cardViewsCount / 1000.0)} views" else "$cardViewsCount views"
    }

    var showComingSoonDialog by remember { mutableStateOf(false) }

    if (showComingSoonDialog) {
        AlertDialog(
            onDismissRequest = { showComingSoonDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Coming Soon",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "You will be notified as soon as this course is available.",
                    fontSize = 14.sp,
                    color = AppColors.textSecondary,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = { showComingSoonDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        )
    }

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, AppColors.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (course.isComingSoon) {
                    showComingSoonDialog = true
                } else {
                    onClick()
                }
            }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // 1. Thumbnail: 16:9 ratio with rounded corners
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF101216))
            ) {
                AsyncImage(
                    model = course.bannerUrl.ifEmpty { "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=1200&q=85" },
                    contentDescription = course.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 2. Title
            Text(
                text = course.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (isOwned) {
                // --- OWNED / BOUGHT COURSE STATE ---
                // Left side: Progress bar + "Course progress  1/10"
                // Right side: Views count directly above "Start Now" button (green, drop shadow, no stroke)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { progressRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Color(0xFF6B46C1),
                            trackColor = Color(0xFFD1D5DB)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Course progress",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = AppColors.textSecondary
                            )
                            Text(
                                text = if (totalEpisodes > 0) "$completedCount/$totalEpisodes" else "0/0",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.textPrimary
                            )
                        }
                    }

                    // Views count directly above "Start Now" button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Views",
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = cardViewsFormatted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.textSecondary
                            )
                        }

                        // "Start Now" / "Coming Soon" Pill Button (iOS 27 Liquid Glass Frost)
                        IOS27LiquidActionButton(
                            onClick = {
                                if (course.isComingSoon) {
                                    showComingSoonDialog = true
                                } else {
                                    onClick()
                                }
                            },
                            text = if (course.isComingSoon) "Coming Soon" else "Start Now",
                            containerColor = if (course.isComingSoon) Color(0xFFF59E0B) else Color(0xFF10B981),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 7.dp)
                        )
                    }
                }
            } else {
                // --- UNOWNED COURSE STATE ---
                // Left side: Category badge + Price with % OFF discount + Episode count
                // Right side: Views count directly above "Buy Now" button (#6C63FF, drop shadow, no stroke)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF3E8FF), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = course.categoryName.ifEmpty { "Video Course" },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF9333EA)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (course.isComingSoon) {
                                Text(
                                    text = if (course.price > 0.0) "₹${course.price.toInt()}" else "Coming Soon",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (course.price > 0.0) AppColors.textPrimary else Color(0xFFD97706)
                                )
                            } else if (course.isFree || course.price <= 0.0) {
                                Text(
                                    text = "FREE",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF16A34A)
                                )
                            } else {
                                Text(
                                    text = "₹${course.price.toInt()}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.textPrimary
                                )
                                if (course.effectiveOriginalPrice > course.price) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "₹${course.effectiveOriginalPrice.toInt()}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF9CA3AF),
                                        style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                    )
                                }
                                if (course.effectiveDiscountPercent > 0) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFDCFCE7), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = "${course.effectiveDiscountPercent}% OFF",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF16A34A)
                                        )
                                    }
                                }
                            }
                        }

                        if (course.price > 0.0 && !course.isComingSoon) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Validity : Lifetime",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF16A34A)
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = if (totalEpisodes > 1) "Full Course Lesson 1/$totalEpisodes" else "Full Course Lesson 1/10",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }

                    // Views count directly above "Buy Now" button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Visibility,
                                contentDescription = "Views",
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = cardViewsFormatted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF4B5563)
                            )
                        }

                        // "Buy Now" / "Coming Soon" Pill Button (iOS 27 Liquid Glass Frost)
                        IOS27LiquidActionButton(
                            onClick = {
                                if (course.isComingSoon) {
                                    showComingSoonDialog = true
                                } else {
                                    if (onBuyClick != null) onBuyClick()
                                    else viewModel.selectedCourseForPayment.value = course
                                }
                            },
                            text = if (course.isComingSoon) "Coming Soon" else "Buy Now",
                            containerColor = if (course.isComingSoon) Color(0xFFF59E0B) else Color(0xFF6C63FF),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

// COURSE DETAIL BOTTOM SHEET CONTENT
@Composable
private fun CourseDetailContent(
    course: Course,
    isOwned: Boolean,
    initialSelectedEpisode: CourseEpisode? = null,
    onClose: () -> Unit = {},
    onBuyClick: () -> Unit,
    onApplyCouponDiscount: (Double, String?) -> Unit,
    viewModel: AppViewModel,
    context: android.content.Context
) {
    var showCouponDialog by remember { mutableStateOf(false) }
    var showDetailComingSoonDialog by remember { mutableStateOf(false) }
    var couponInput by remember { mutableStateOf("") }
    val floatingPlayerState by viewModel.floatingPlayerState.collectAsState()
    var couponError by remember { mutableStateOf<String?>(null) }

    if (showDetailComingSoonDialog) {
        AlertDialog(
            onDismissRequest = { showDetailComingSoonDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = "Coming Soon",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "You will be notified as soon as this course is available.",
                    fontSize = 14.sp,
                    color = AppColors.textSecondary,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = { showDetailComingSoonDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("OK", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        )
    }
    val payments by viewModel.payments.collectAsState()
    val pendingVerificationTimestamps by viewModel.pendingVerificationTimestamps.collectAsState()
    val authState by viewModel.authState.collectAsState()
    val currentUser = (authState as? AuthState.Authenticated)?.user

    LaunchedEffect(course.id) {
        viewModel.recordCourseView(course.id)
    }

    val pendingPayment = if (currentUser != null) {
        payments.find {
            it.courseId == course.id &&
            it.status.equals("PENDING", ignoreCase = true) &&
            (
                (currentUser.uid.isNotBlank() && it.userId == currentUser.uid) ||
                (currentUser.email.isNotBlank() && it.userEmail.equals(currentUser.email, ignoreCase = true))
            )
        }
    } else {
        null
    }
    val submissionTime = if (currentUser != null) {
        pendingVerificationTimestamps["${currentUser.uid}_${course.id}"] ?: pendingPayment?.timestamp
    } else {
        null
    }

    var tickerTime by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(submissionTime) {
        if (submissionTime != null) {
            while (true) {
                delay(1000)
                tickerTime = System.currentTimeMillis()
            }
        }
    }

    val elapsedMs = if (submissionTime != null) (tickerTime - submissionTime).coerceAtLeast(0) else 0L
    val remainingSec = if (submissionTime != null) ((120_000L - elapsedMs) / 1000).coerceAtLeast(0) else 0L
    val isTimerActive = submissionTime != null && remainingSec > 0

    val displayEpisodes = remember(course) {
        if (course.episodes.isNotEmpty()) {
            course.episodes
        } else if (course.effectiveVideoUrl.isNotEmpty()) {
            listOf(
                CourseEpisode(
                    id = "ep_1",
                    episodeNumber = 1,
                    title = "Episode 1: Full Course Lesson",
                    description = "Comprehensive video lesson",
                    videoUrl = course.effectiveVideoUrl,
                    duration = "Full Lesson",
                    notesUrl = course.notesUrl,
                    isFree = false
                )
            )
        } else {
            emptyList()
        }
    }

    // Default to initialSelectedEpisode if provided, or first free episode if not owned, or first episode if owned
    val initialEpisode = remember(course, displayEpisodes, isOwned, initialSelectedEpisode) {
        initialSelectedEpisode ?: if (isOwned) {
            displayEpisodes.firstOrNull()
        } else {
            displayEpisodes.firstOrNull { it.isFree } ?: displayEpisodes.firstOrNull()
        }
    }

    var activeEpisode by remember(course, displayEpisodes, initialSelectedEpisode) {
        mutableStateOf(initialEpisode)
    }

    LaunchedEffect(initialSelectedEpisode) {
        if (initialSelectedEpisode != null) {
            activeEpisode = initialSelectedEpisode
        }
    }

    val isEpisodePlayable = isOwned || (activeEpisode?.isFree == true) || (activeEpisode?.episodeNumber == 1) || (activeEpisode == null && displayEpisodes.isNotEmpty())
    val activeVideo = activeEpisode?.videoUrl ?: course.effectiveVideoUrl
    val currentEpisodeIndex = displayEpisodes.indexOfFirst { it.id == activeEpisode?.id }

    var currentPlaybackPositionSec by remember { mutableStateOf(0L) }
    var isCurrentlyPlaying by remember { mutableStateOf(true) }
    var activeWebView by remember { mutableStateOf<WebView?>(null) }
    var isPreservedForFloating by remember { mutableStateOf(false) }

    val handleBackOrClose: () -> Unit = {
        if (isEpisodePlayable && activeVideo.isNotEmpty()) {
            isPreservedForFloating = true
            val wv = activeWebView ?: viewModel.floatingPlayerState.value?.sharedWebView
            (wv?.parent as? ViewGroup)?.removeView(wv)
            viewModel.floatingPlayerState.value = com.example.ui.viewmodel.FloatingPlayerState(
                course = course,
                episode = activeEpisode,
                videoUrl = activeVideo,
                initialPositionSec = currentPlaybackPositionSec,
                isPlaying = true,
                sharedWebView = wv
            )
        }
        onClose()
    }

    val selectedCourseForPaymentState by viewModel.selectedCourseForPayment.collectAsState()
    LaunchedEffect(isEpisodePlayable, activeVideo, selectedCourseForPaymentState) {
        if (selectedCourseForPaymentState != null) {
            viewModel.isCourseEpisodePlaying.value = false
        } else {
            viewModel.isCourseEpisodePlaying.value = (isEpisodePlayable && activeVideo.isNotBlank())
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.isCourseEpisodePlaying.value = false
        }
    }

    BackHandler {
        handleBackOrClose()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .background(AppColors.background)
    ) {
        // Issue 4: FIXED TOP AREA (Back, title, video, Prev/Next, Download materials stay fixed)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            // TOP HEADER BAR: Back / Close buttons with clear spacing from notification bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { handleBackOrClose() }
                        .padding(vertical = 4.dp, horizontal = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextMain,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Back",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextMain
                    )
                }

                IconButton(
                    onClick = handleBackOrClose,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = AppColors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

        // 1. COURSE TITLE (Bold) - Above video
        Text(
            text = course.title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextMain
        )
        Spacer(modifier = Modifier.height(3.dp))

        // 2. CATEGORY & PRICE - Above video (with % OFF and original price like apps)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Category: ${course.categoryName.ifEmpty { "General" }}",
                fontSize = 12.sp,
                color = BrandPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Price: ₹${course.price.toInt()}",
                        fontSize = 13.sp,
                        color = TextMain,
                        fontWeight = FontWeight.Bold
                    )
                    if (course.effectiveOriginalPrice > course.price) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "₹${course.effectiveOriginalPrice.toInt()}",
                            fontSize = 11.sp,
                            color = AppColors.textSecondary,
                            style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                        )
                    }
                    if (course.effectiveDiscountPercent > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .background(if (AppColors.isDark) Color(0xFF14532D) else Color(0xFFDCFCE7), RoundedCornerShape(4.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "${course.effectiveDiscountPercent}% OFF",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (AppColors.isDark) Color(0xFF4ADE80) else Color(0xFF16A34A)
                            )
                        }
                    }
                }
                if (course.price > 0.0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Validity : Lifetime",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (AppColors.isDark) Color(0xFF4ADE80) else Color(0xFF16A34A)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))

        // 3. EPISODE TITLE (Smaller, NOT bold) - Above video
        val currentEpisodeTitle = activeEpisode?.title ?: "Episode 1: Full Lesson"
        Text(
            text = if (activeEpisode != null && activeEpisode!!.episodeNumber > 0) {
                "Ep. ${activeEpisode!!.episodeNumber}: $currentEpisodeTitle"
            } else {
                currentEpisodeTitle
            },
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            color = AppColors.textSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))

        // 4. VIDEO PLAYER (Direct In-App Player or Locked Preview)
        if (isEpisodePlayable && activeVideo.isNotEmpty()) {
            val epKey = activeEpisode?.id?.ifEmpty { activeVideo } ?: activeVideo
            val initialPos = remember(epKey) {
                val savedMini = floatingPlayerState?.takeIf { it.videoUrl == activeVideo }?.initialPositionSec
                val dbSaved = viewModel.getPlaybackPosition(epKey)
                if (savedMini != null && savedMini > 0L) savedMini else dbSaved
            }

            LaunchedEffect(activeEpisode?.id, activeVideo) {
                if (activeVideo.isNotEmpty()) {
                    viewModel.recordWatchHistory(
                        com.example.data.model.WatchHistoryItem(
                            id = "${course.id}_${activeEpisode?.id ?: "main"}",
                            courseId = course.id,
                            courseTitle = course.title,
                            episodeId = activeEpisode?.id ?: "main",
                            episodeTitle = activeEpisode?.title ?: course.title,
                            thumbnailUrl = course.bannerUrl.ifEmpty { "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=1200&q=85" },
                            videoUrl = activeVideo,
                            durationText = activeEpisode?.duration?.ifEmpty { "Lesson" } ?: "Lesson",
                            watchedTimestamp = System.currentTimeMillis()
                        )
                    )
                }
            }

            androidx.compose.runtime.key(course.id) {
                InAppCourseVideoPlayer(
                    videoUrl = activeVideo,
                    episodeTitle = activeEpisode?.title ?: course.title,
                    hasPrevEpisode = currentEpisodeIndex > 0,
                    hasNextEpisode = currentEpisodeIndex < displayEpisodes.size - 1,
                    onPrevEpisode = if (displayEpisodes.size > 1) {
                        {
                            if (currentEpisodeIndex > 0) {
                                val prevEp = displayEpisodes[currentEpisodeIndex - 1]
                                if (isOwned || prevEp.isFree) {
                                    activeEpisode = prevEp
                                } else {
                                    viewModel.showToast("Previous episode is locked. Buy full course to unlock.")
                                }
                            }
                        }
                    } else null,
                    onNextEpisode = if (displayEpisodes.size > 1) {
                        {
                            if (currentEpisodeIndex < displayEpisodes.size - 1) {
                                val nextEp = displayEpisodes[currentEpisodeIndex + 1]
                                if (isOwned || nextEp.isFree) {
                                    activeEpisode = nextEp
                                } else {
                                    viewModel.showToast("Next episode is locked. Buy full course to unlock.")
                                }
                            }
                        }
                    } else null,
                    onEpisodeCompleted = {
                        activeEpisode?.id?.let { epId ->
                            viewModel.markEpisodeWatched(course.id, epId)
                        }
                    },
                    episodeIndexText = if (displayEpisodes.isNotEmpty()) "Ep. ${(currentEpisodeIndex + 1).coerceAtLeast(1)} / ${displayEpisodes.size}" else "",
                    initialPositionSec = initialPos,
                    onPlaybackPositionUpdate = { pos ->
                        currentPlaybackPositionSec = pos
                        viewModel.savePlaybackPosition(epKey, pos)
                    },
                    onIsPlayingChanged = { playing ->
                        isCurrentlyPlaying = playing
                        viewModel.isCourseEpisodePlaying.value = playing
                    },
                    onWebViewCreated = { wv -> activeWebView = wv },
                    existingWebView = floatingPlayerState?.takeIf { it.videoUrl == activeVideo }?.sharedWebView,
                    isPreservedForFloating = { isPreservedForFloating },
                    modifier = Modifier.fillMaxWidth()
                )
                LaunchedEffect(activeVideo) {
                    val floating = viewModel.floatingPlayerState.value
                    if (floating != null) {
                        if (floating.videoUrl == activeVideo) {
                            viewModel.floatingPlayerState.value = null
                        } else {
                            try {
                                floating.sharedWebView?.evaluateJavascript("if (typeof cleanupCurrentPlayer === 'function') cleanupCurrentPlayer(); else if (typeof pauseVideo === 'function') pauseVideo();", null)
                                floating.sharedWebView?.stopLoading()
                                floating.sharedWebView?.loadUrl("about:blank")
                                (floating.sharedWebView?.parent as? ViewGroup)?.removeView(floating.sharedWebView)
                                floating.sharedWebView?.destroy()
                            } catch (_: Exception) {}
                            viewModel.floatingPlayerState.value = null
                        }
                    }
                }
            }
        } else {
            // Locked Preview Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                AsyncImage(
                    model = course.bannerUrl,
                    contentDescription = "Cover",
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.6f),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x88000000)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Course Locked", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            text = "${displayEpisodes.size.coerceAtLeast(1)} Episodes Included",
                            color = Color(0xFFDDDDDD),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 5. CONTROLS / PREV & NEXT EPISODE BUTTONS
        if (displayEpisodes.size > 1) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        if (currentEpisodeIndex > 0) {
                            val prevEp = displayEpisodes[currentEpisodeIndex - 1]
                            if (isOwned || prevEp.isFree) {
                                activeEpisode = prevEp
                            } else {
                                viewModel.showToast("Previous episode is locked. Buy full course to unlock.")
                            }
                        }
                    },
                    enabled = currentEpisodeIndex > 0,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("← Prev Episode", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "Ep. ${(currentEpisodeIndex + 1).coerceAtLeast(1)} / ${displayEpisodes.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimary
                )

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = {
                        if (currentEpisodeIndex < displayEpisodes.size - 1) {
                            val nextEp = displayEpisodes[currentEpisodeIndex + 1]
                            if (isOwned || nextEp.isFree) {
                                activeEpisode = nextEp
                            } else {
                                viewModel.showToast("Next episode is locked. Buy full course to unlock.")
                            }
                        }
                    },
                    enabled = currentEpisodeIndex < displayEpisodes.size - 1,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Next Episode →", fontSize = 12.sp)
                }
            }
        }

        // 6. DOWNLOAD EPISODE MATERIALS BUTTON
        val notes = activeEpisode?.notesUrl?.ifEmpty { course.notesUrl } ?: course.notesUrl
        if (notes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(notes)))
                    } catch (_: Exception) {
                        viewModel.showToast("Cannot open materials link")
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Download Episode Materials", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        } // End of Fixed Top Area (Issue 4)

        // Issue 4: SCROLLABLE CONTENT (Only content below download button scrolls!)
        val isRefreshing by viewModel.isRefreshing.collectAsState()

        @OptIn(ExperimentalMaterial3Api::class)
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refreshData() },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
            // 7. DESCRIPTION (Sirf 1 line truncated + corner me "...more" button + YouTube views count underneath)
        Spacer(modifier = Modifier.height(10.dp))
        val courseDesc = course.description.ifEmpty { "Comprehensive course designed to build practical mastery with guided videos and instructor notes." }
        var isDescExpanded by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Text(
                text = courseDesc,
                fontSize = 13.sp,
                color = TextSecondary,
                lineHeight = 18.sp,
                maxLines = if (isDescExpanded) Int.MAX_VALUE else 1,
                overflow = TextOverflow.Ellipsis
            )
            if (courseDesc.length > 30 || isDescExpanded) {
                Text(
                    text = if (isDescExpanded) "Show less" else "...more",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandPrimary,
                    modifier = Modifier
                        .align(Alignment.End)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { isDescExpanded = !isDescExpanded }
                        .padding(vertical = 2.dp, horizontal = 4.dp)
                )
            }

            // YouTube-style Course Views count right below description
            val liveCourses by viewModel.courses.collectAsState()
            val viewsCount = liveCourses.firstOrNull { it.id == course.id }?.viewsCount ?: course.viewsCount
            val formattedViews = remember(viewsCount) {
                if (viewsCount >= 1_000_000) "${String.format(Locale.US, "%.1fM", viewsCount / 1_000_000.0)} views"
                else if (viewsCount >= 1_000) "${String.format(Locale.US, "%.1fK", viewsCount / 1_000.0)} views"
                else "$viewsCount views"
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = "Views",
                    tint = AppColors.textSecondary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = formattedViews,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.textSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "• ${displayEpisodes.size} episodes",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }
        }

        // Free preview indicator or Lifetime Access badge
        if (!isOwned && activeEpisode?.isFree == true) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = if (AppColors.isDark) Color(0xFF1E2A22) else Color(0xFFE8F5E9)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = null,
                        tint = if (AppColors.isDark) Color(0xFF81C784) else Color(0xFF2E7D32),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FREE PREVIEW EPISODE",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = if (AppColors.isDark) Color(0xFF81C784) else Color(0xFF1B5E20),
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Ep. ${activeEpisode?.episodeNumber}: ${activeEpisode?.title}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TextMain
                        )
                        Text(
                            text = "Enjoying this preview? Buy the full course to unlock all ${displayEpisodes.size} episodes & materials.",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // COURSE WATCH PROGRESS CARD
        val watchedMap by viewModel.watchedEpisodes.collectAsState()
        val watchedSet = watchedMap[course.id] ?: emptySet()
        val totalEpCount = displayEpisodes.size.coerceAtLeast(1)
        val completedEpCount = displayEpisodes.count { watchedSet.contains(it.id) }
        val completionRatio = completedEpCount.toFloat() / totalEpCount.toFloat()

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (completionRatio >= 1f) (if (AppColors.isDark) Color(0xFF1E2A22) else Color(0xFFE8F5E9)) else (if (AppColors.isDark) Color(0xFF1E1C38) else Color(0xFFF6F5FF))
            ),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (completionRatio >= 1f) Color(0xFFA5D6A7) else (if (AppColors.isDark) Color(0xFF3B2F75) else Color(0xFFDDD6FE))
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (completionRatio >= 1f) Icons.Default.CheckCircle else Icons.Default.School,
                            contentDescription = null,
                            tint = if (completionRatio >= 1f) (if (AppColors.isDark) Color(0xFF81C784) else Color(0xFF2E7D32)) else BrandPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (completionRatio >= 1f) "Course 100% Completed! 🎉" else "Course Watch Progress",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (completionRatio >= 1f) (if (AppColors.isDark) Color(0xFF81C784) else Color(0xFF1B5E20)) else BrandPrimary
                        )
                    }
                    Text(
                        text = "$completedEpCount / $totalEpCount Episodes (${(completionRatio * 100).toInt()}%)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (completionRatio >= 1f) (if (AppColors.isDark) Color(0xFF81C784) else Color(0xFF2E7D32)) else BrandPrimary
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { completionRatio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (completionRatio >= 1f) (if (AppColors.isDark) Color(0xFF81C784) else Color(0xFF2E7D32)) else BrandPrimary,
                    trackColor = if (AppColors.isDark) Color(0xFF2D2D46) else Color(0xFFE2E8F0)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // PAYMENT VERIFICATION TIMER OR BUY FULL COURSE SECTION
        if (!isOwned) {
            if (submissionTime != null) {
                if (isTimerActive) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = if (AppColors.isDark) Color(0xFF2A2311) else Color(0xFFFFF8E1)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, if (AppColors.isDark) Color(0xFFB48500) else Color(0xFFFFB300)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HourglassTop,
                                    contentDescription = null,
                                    tint = if (AppColors.isDark) Color(0xFFFFB74D) else Color(0xFFE65100),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "wait for payment confirmation",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = if (AppColors.isDark) Color(0xFFFFB74D) else Color(0xFFE65100)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = String.format(Locale.getDefault(), "%02d:%02d", remainingSec / 60, remainingSec % 60),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (AppColors.isDark) Color(0xFFFFCC80) else Color(0xFFBF360C),
                                letterSpacing = 2.sp
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = "Admin has been notified. Verification takes ~2 minutes.\nOnce approved, this course unlocks automatically!",
                                fontSize = 12.sp,
                                color = if (AppColors.isDark) Color(0xFFD7CCC8) else Color(0xFF4E342E),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = if (AppColors.isDark) Color(0xFF2A1F15) else Color(0xFFFFF3E0)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (AppColors.isDark) Color(0xFFE65100) else Color(0xFFFF9800)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Verification In Review",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (AppColors.isDark) Color(0xFFFFB74D) else Color(0xFFE65100)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Verification is taking a little longer than expected. Admin is reviewing your payment. You can wait or resubmit verification with your UTR.",
                                fontSize = 12.sp,
                                color = if (AppColors.isDark) Color(0xFFD7CCC8) else Color(0xFF5D4037),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onBuyClick,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Submit for Verification", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            } else if (course.isComingSoon) {
                Button(
                    onClick = {
                        showDetailComingSoonDialog = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Coming Soon", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    }
                }
            } else {
                IOS27LiquidActionButton(
                    onClick = onBuyClick,
                    text = "Buy Full Course: ₹${course.price.toInt()}" + if (course.effectiveDiscountPercent > 0) " (${course.effectiveDiscountPercent}% OFF)" else "",
                    containerColor = Color(0xFF7C3AED),
                    shape = RoundedCornerShape(26.dp),
                    height = 52.dp,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 13.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // "Use coupon code" option
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(
                        onClick = {
                            couponInput = ""
                            couponError = null
                            showCouponDialog = true
                        },
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "🎟️ Use coupon code",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = BrandPrimary,
                            style = TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 8. EPISODES SECTION
        var episodeSearchQuery by remember { mutableStateOf("") }
        var episodeLimit by remember(displayEpisodes.size) { mutableIntStateOf(40) }

        val filteredEpisodes = remember(displayEpisodes, episodeSearchQuery) {
            if (episodeSearchQuery.isBlank()) {
                displayEpisodes
            } else {
                val q = episodeSearchQuery.trim().lowercase()
                displayEpisodes.filter {
                    it.title.lowercase().contains(q) ||
                    "ep. ${it.episodeNumber}".contains(q) ||
                    "${it.episodeNumber}".contains(q)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Course Episodes (${displayEpisodes.size.coerceAtLeast(1)})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextMain
            )
            if (displayEpisodes.size > 40 && filteredEpisodes.size > episodeLimit) {
                Text(
                    text = "Showing $episodeLimit of ${filteredEpisodes.size}",
                    fontSize = 12.sp,
                    color = AppColors.textSecondary
                )
            }
        }

        if (displayEpisodes.size > 8) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = episodeSearchQuery,
                onValueChange = { episodeSearchQuery = it },
                placeholder = { Text("Search episode (e.g. 5 or Title)...", fontSize = 12.sp) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = AppColors.textSecondary, modifier = Modifier.size(18.dp))
                },
                trailingIcon = {
                    if (episodeSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { episodeSearchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = AppColors.textSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = AppColors.surface,
                    focusedContainerColor = AppColors.surface,
                    focusedTextColor = AppColors.textPrimary,
                    unfocusedTextColor = AppColors.textPrimary,
                    focusedPlaceholderColor = AppColors.textSecondary,
                    unfocusedPlaceholderColor = AppColors.textSecondary,
                    focusedBorderColor = BrandPrimary,
                    unfocusedBorderColor = AppColors.border
                ),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredEpisodes.isEmpty()) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isOwned) Icons.Default.PlayCircle else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isOwned) BrandPrimary else TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (episodeSearchQuery.isNotEmpty()) "No episodes match '$episodeSearchQuery'" else "Full Video Lesson",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextMain
                        )
                        Text(
                            text = if (episodeSearchQuery.isNotEmpty()) "Try searching by episode number or topic keyword" else if (isOwned) "Unlocked & ready to watch" else "Unlock all episodes by purchasing full course",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            val visibleEpisodes = filteredEpisodes.take(episodeLimit)
            visibleEpisodes.forEach { ep ->
                androidx.compose.runtime.key(ep.id) {
                val epUnlocked = isOwned || ep.isFree || (ep.episodeNumber == 1)
                val isPlaying = epUnlocked && activeEpisode?.id == ep.id

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isPlaying) (if (AppColors.isDark) Color(0xFF251E4F) else Color(0xFFF0EFFF)) else AppColors.surface
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isPlaying) BrandPrimary else AppColors.border
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable {
                            if (epUnlocked) {
                                activeEpisode = ep
                            } else {
                                if (isTimerActive) {
                                    viewModel.showToast("Payment verification in progress. Please wait for admin confirmation.")
                                } else {
                                    viewModel.showToast("This episode is locked. Buy the full course to unlock all episodes.")
                                }
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!epUnlocked) {
                            // Locked Episode: Only Lock icon on left, and Episode Title! No PAID badge, no bell icon.
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (AppColors.isDark) Color(0xFF232542) else Color(0xFFF1F5F9)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Locked",
                                    tint = AppColors.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "Ep. ${ep.episodeNumber}: ${ep.title}",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = AppColors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            // Unlocked Episode: Play icon on left, Episode Title + Mark Done action. No Play text, no bell icon.
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isPlaying) BrandPrimary else (if (AppColors.isDark) Color(0xFF2D235C) else Color(0xFFEDE9FE))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.PlayCircle else Icons.Default.PlayCircleOutline,
                                    contentDescription = "Play",
                                    tint = if (isPlaying) Color.White else BrandPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Ep. ${ep.episodeNumber}: ${ep.title}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isPlaying) BrandPrimary else TextMain,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val isEpWatched = watchedSet.contains(ep.id)
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isEpWatched) (if (AppColors.isDark) Color(0xFF1E2A22) else Color(0xFFE8F5E9)) else (if (AppColors.isDark) Color(0xFF232542) else Color(0xFFF1F5F9)))
                                        .clickable { viewModel.toggleEpisodeWatched(course.id, ep.id) }
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isEpWatched) Icons.Default.CheckCircle else Icons.Default.CheckCircleOutline,
                                            contentDescription = null,
                                            tint = if (isEpWatched) (if (AppColors.isDark) Color(0xFF81C784) else Color(0xFF2E7D32)) else TextSecondary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isEpWatched) "Watched" else "Mark Done",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isEpWatched) (if (AppColors.isDark) Color(0xFF81C784) else Color(0xFF2E7D32)) else TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Pagination Controls for Large Courses (40+ episodes)
            if (filteredEpisodes.size > visibleEpisodes.size) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { episodeLimit += 40 },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Load More Episodes (+40)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { episodeLimit = filteredEpisodes.size },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Show All (${filteredEpisodes.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
    }

    if (showCouponDialog) {
        AlertDialog(
            onDismissRequest = { showCouponDialog = false },
            title = { Text("🎟️ Use Coupon Code", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    Text("Enter coupon code for '${course.title}':", fontSize = 13.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = couponInput,
                        onValueChange = {
                            couponInput = it.uppercase().trim()
                            couponError = null
                        },
                        placeholder = { Text("e.g. SAVE20, HALF50, FREE100") },
                        singleLine = true,
                        isError = couponError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (couponError != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(couponError!!, color = Color(0xFFDC2626), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val code = couponInput.trim().uppercase()
                        if (code.isEmpty()) {
                            couponError = "Please enter a coupon code"
                            return@Button
                        }
                        val c100 = course.coupon100.trim().uppercase()
                        val c50 = course.coupon50.trim().uppercase()
                        val c20 = course.coupon20.trim().uppercase()

                        when {
                            c100.isNotEmpty() && code == c100 -> {
                                showCouponDialog = false
                                viewModel.unlockCourseWithCoupon(course.id, course.title)
                            }
                            c50.isNotEmpty() && code == c50 -> {
                                showCouponDialog = false
                                val discounted = course.price * 0.5
                                onApplyCouponDiscount(discounted, course.coupon50Qr.ifEmpty { null })
                            }
                            c20.isNotEmpty() && code == c20 -> {
                                showCouponDialog = false
                                val discounted = course.price * 0.8
                                onApplyCouponDiscount(discounted, course.coupon20Qr.ifEmpty { null })
                            }
                            else -> {
                                couponError = "Invalid coupon code for this course"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
                ) {
                    Text("Apply Coupon")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCouponDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
}
}

// ==========================================
// FLOATING MINI VIDEO PLAYER (Issue 6)
// ==========================================
@Composable
fun FloatingMiniVideoPlayer(
    floating: com.example.ui.viewmodel.FloatingPlayerState,
    onRestore: () -> Unit,
    onClose: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(floating.isPlaying) }
    var miniWebView by remember { mutableStateOf<WebView?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val resumePlayback: () -> Unit = {
        val wv = miniWebView ?: floating.sharedWebView
        wv?.post {
            try {
                wv.resumeTimers()
                wv.onResume()
                wv.evaluateJavascript(
                    "(function() { if (typeof window.playVideo === 'function') window.playVideo(); var v = document.querySelector('video'); if (v) { v.muted = false; var p = v.play(); if (p !== undefined) p.catch(function(){ v.muted = true; v.play().then(function(){ v.muted = false; }).catch(function(){}); }); } })();",
                    null
                )
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(Unit) {
        for (delayMs in listOf(60L, 180L, 350L, 700L, 1200L)) {
            kotlinx.coroutines.delay(delayMs)
            resumePlayback()
        }
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val density = LocalDensity.current
        val parentWidthPx = constraints.maxWidth.toFloat()
        val parentHeightPx = constraints.maxHeight.toFloat()

        val widthDp = 180.dp
        val heightDp = 101.dp
        val widthPx = with(density) { widthDp.toPx() }
        val heightPx = with(density) { heightDp.toPx() }

        val marginXPx = with(density) { 16.dp.toPx() }
        val topMarginPx = with(density) { 54.dp.toPx() }
        val bottomMarginPx = with(density) { 96.dp.toPx() }

        val minX = marginXPx
        val maxX = (parentWidthPx - widthPx - marginXPx).coerceAtLeast(minX)
        val minY = topMarginPx
        val maxY = (parentHeightPx - heightPx - bottomMarginPx).coerceAtLeast(minY)

        // Default position: Bottom-Right corner
        val offsetX = remember { Animatable(maxX) }
        val offsetY = remember { Animatable(maxY) }

        LaunchedEffect(maxX, maxY) {
            if (offsetX.value > maxX) offsetX.snapTo(maxX)
            if (offsetY.value > maxY) offsetY.snapTo(maxY)
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .size(width = widthDp, height = heightDp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
                .border(1.5.dp, Color(0x55FFFFFF), RoundedCornerShape(14.dp))
                .pointerInput(parentWidthPx, parentHeightPx) {
                    detectDragGestures(
                        onDragEnd = {
                            val curX = offsetX.value
                            val curY = offsetY.value
                            // Snap to the closest of the 4 corners only:
                            // Top-Left, Top-Right, Bottom-Left, Bottom-Right
                            val targetX = if (curX < (minX + maxX) / 2f) minX else maxX
                            val targetY = if (curY < (minY + maxY) / 2f) minY else maxY
                            coroutineScope.launch {
                                offsetX.animateTo(
                                    targetX,
                                    spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                            coroutineScope.launch {
                                offsetY.animateTo(
                                    targetY,
                                    spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            coroutineScope.launch {
                                val nextX = (offsetX.value + dragAmount.x).coerceIn(0f, (parentWidthPx - widthPx).coerceAtLeast(0f))
                                val nextY = (offsetY.value + dragAmount.y).coerceIn(0f, (parentHeightPx - heightPx).coerceAtLeast(0f))
                                offsetX.snapTo(nextX)
                                offsetY.snapTo(nextY)
                            }
                        }
                    )
                }
        ) {
            // Video WebView inside mini player
            AndroidView(
                factory = { ctx ->
                    val existing = floating.sharedWebView
                    if (existing != null) {
                        (existing.parent as? ViewGroup)?.removeView(existing)
                        existing.resumeTimers()
                        existing.onResume()
                        miniWebView = existing
                        existing.post { resumePlayback() }
                        existing
                    } else {
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                mediaPlaybackRequiresUserGesture = false
                                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                                allowFileAccess = false
                                allowContentAccess = false
                                loadWithOverviewMode = true
                                useWideViewPort = true
                            }
                            setBackgroundColor(android.graphics.Color.BLACK)
                            isLongClickable = false
                            setOnLongClickListener { true }

                            val cleanUrl = floating.videoUrl.trim()
                            val html = com.example.ui.components.buildUniversalPlayerHtml(
                                cleanUrl,
                                floating.initialPositionSec.toInt(),
                                com.example.ui.components.getNetworkSpeedType(ctx)
                            )
                            loadDataWithBaseURL("https://archive.org", html, "text/html", "UTF-8", null)
                            postDelayed({
                                resumePlayback()
                            }, 400)
                            miniWebView = this
                        }
                    }
                },
                update = { wv ->
                    wv.post { resumePlayback() }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Transparent overlay to capture click anywhere on video to restore/zoom back
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onRestore() }
            )

            // Top-Left: Play / Pause Button
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.75f))
                    .clickable {
                        isPlaying = !isPlaying
                        val wv = miniWebView ?: floating.sharedWebView
                        if (isPlaying) {
                            wv?.evaluateJavascript("(function() { if (typeof window.playVideo === 'function') window.playVideo(); var v = document.querySelector('video'); if (v) v.play().catch(function(){}); })();", null)
                        } else {
                            wv?.evaluateJavascript("(function() { if (typeof window.pauseVideo === 'function') window.pauseVideo(); var v = document.querySelector('video'); if (v) v.pause(); })();", null)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Top-Right: 'X' (Close) Button
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.75f))
                    .clickable {
                        val wv = miniWebView ?: floating.sharedWebView
                        try {
                            wv?.evaluateJavascript("(function() { if (typeof window.pauseVideo === 'function') window.pauseVideo(); var v = document.querySelector('video'); if (v) v.pause(); })();", null)
                            wv?.stopLoading()
                            (wv?.parent as? ViewGroup)?.removeView(wv)
                            wv?.destroy()
                        } catch (_: Exception) {}
                        onClose()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// SECURE PAYMENT VERIFICATION SHEET
@Composable
private fun PaymentSheetContent(
    course: Course,
    adminSettings: com.example.data.model.AdminSettings,
    overridePrice: Double? = null,
    couponQr: String? = null,
    isOnline: Boolean = true,
    onSubmit: (utrNumber: String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var utrInput by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current
    var copiedFeedback by remember { mutableStateOf(false) }

    val effectiveQr = couponQr?.ifEmpty { null } ?: course.qrUrl.ifEmpty {
        adminSettings.qr.ifEmpty { "https://images.unsplash.com/photo-1595079672139-545c064f2105?w=400" }
    }
    val effectiveUpi = course.upiId.ifEmpty {
        adminSettings.upi.ifEmpty { "aarifadmin@okaxis" }
    }
    val hasCourseSpecificPayment = (couponQr != null && couponQr.isNotEmpty()) || course.qrUrl.isNotEmpty() || course.upiId.isNotEmpty()
    val finalPrice = overridePrice ?: course.price
    val hasDiscount = overridePrice != null && overridePrice < course.price

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppColors.textPrimary)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text("Secure Payment", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextMain)
        }
        if (hasDiscount) {
            val discPercent = (((course.price - finalPrice) / course.price) * 100).toInt()
            Text(
                text = "🎟️ Coupon Applied! $discPercent% OFF",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AccentSuccess,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "( Pay ${finalPrice.toInt()} ₹ Now on UPI )",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BrandPrimary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        } else {
            Text(
                text = "Pay ₹${"%.0f".format(finalPrice)} for '${course.title}'",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            )
        }

        if (finalPrice > 0.0) {
            Text(
                text = "Validity : Lifetime",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF16A34A),
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        if (hasCourseSpecificPayment) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (couponQr != null && couponQr.isNotEmpty()) "Coupon Discount QR Code" else "Course-Dedicated QR Code",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentSuccess
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        } else {
            Spacer(modifier = Modifier.height(6.dp))
        }

        // QR Code Box
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.padding(8.dp)
        ) {
            AsyncImage(
                model = effectiveQr,
                contentDescription = "QR Code",
                modifier = Modifier
                    .size(190.dp)
                    .padding(14.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Save QR (.jpg) button right below QR
        OutlinedButton(
            onClick = {
                val ctx = context
                com.example.data.util.AppDownloadHelper.saveQrImage(
                    context = ctx,
                    imageUrl = effectiveQr,
                    title = "Course_${course.title}"
                ) { success, msg ->
                    android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
        ) {
            Icon(Icons.Default.Download, contentDescription = "Save QR", modifier = Modifier.size(16.dp), tint = BrandPrimary)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save QR Code", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Pay UPI ID with Copy
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0EFFF)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Pay UPI ID", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = effectiveUpi,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimary,
                        fontSize = 14.sp
                    )
                }
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(effectiveUpi))
                        copiedFeedback = true
                    }
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy UPI", tint = BrandPrimary)
                }
            }
        }

        if (copiedFeedback) {
            Text("Pay UPI ID Copied to clipboard!", color = AccentSuccess, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }

        // Direct Open Payment App (UPI Intent)
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                try {
                    val upiUri = Uri.parse("upi://pay?pa=$effectiveUpi&pn=${Uri.encode("Course Store")}&am=${finalPrice.toInt()}&cu=INR")
                    val intent = Intent(Intent.ACTION_VIEW, upiUri)
                    context.startActivity(Intent.createChooser(intent, "Pay via UPI App"))
                } catch (e: Exception) {
                    android.widget.Toast.makeText(context, "No UPI payment app found. Please copy Pay UPI ID or scan QR.", android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Proceed to Pay", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEDE9FE), RoundedCornerShape(10.dp))
                .padding(vertical = 8.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Fill Payment Detail After Pay",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BrandPrimary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // UTR or UPI Transaction ID Input
        OutlinedTextField(
            value = utrInput,
            onValueChange = { utrInput = it },
            label = { Text("UTR or UPI Transaction ID") },
            placeholder = { Text("e.g. 402812345678 or UPI Ref No") },
            leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null, tint = BrandPrimary) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Enter 12-digit UTR or Transaction Ref ID from your payment app (Google Pay, PhonePe, Paytm, etc.)",
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 4.dp, end = 4.dp)
        )

        if (!isOnline) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "You're offline. Connect to internet to submit verification.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF991B1B)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        IOS27LiquidActionButton(
            onClick = {
                if (isOnline) {
                    onSubmit(utrInput)
                }
            },
            enabled = isOnline,
            containerColor = if (isOnline) BrandPrimary else Color(0xFF94A3B8),
            shape = RoundedCornerShape(14.dp),
            text = if (isOnline) "Submit for Verification" else "Offline - Connect to Submit",
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onCancel,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel", color = TextSecondary)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// APP PAYMENT BOTTOM SHEET CONTENT (Same interface as course: QR, UPI, UTR verification)
@Composable
private fun AppPaymentSheetContent(
    app: StoreApp,
    adminSettings: com.example.data.model.AdminSettings,
    overridePrice: Double? = null,
    couponQr: String? = null,
    isOnline: Boolean = true,
    onSubmit: (utrNumber: String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    var utrInput by remember { mutableStateOf("") }
    val clipboardManager = LocalClipboardManager.current
    var copiedFeedback by remember { mutableStateOf(false) }

    val effectiveQr = couponQr?.ifEmpty { null } ?: app.qrCodeUrl.ifEmpty {
        adminSettings.qr.ifEmpty { "https://images.unsplash.com/photo-1595079672139-545c064f2105?w=400" }
    }
    val effectiveUpi = app.upiId.ifEmpty { adminSettings.upi.ifEmpty { "aarifadmin@okaxis" } }
    val hasAppSpecificPayment = (couponQr != null && couponQr.isNotEmpty()) || app.qrCodeUrl.isNotEmpty() || app.upiId.isNotEmpty()
    val finalPrice = overridePrice ?: app.price
    val hasDiscount = overridePrice != null && overridePrice < app.price

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onCancel, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppColors.textPrimary)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text("Secure Payment", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextMain)
        }
        if (hasDiscount) {
            val discPercent = (((app.price - finalPrice) / app.price) * 100).toInt()
            Text(
                text = "🎟️ Coupon Applied! $discPercent% OFF",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AccentSuccess,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                text = "( Pay ${finalPrice.toInt()} ₹ Now on UPI )",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = BrandPrimary,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        } else {
            Text(
                text = "Pay ₹${"%.0f".format(finalPrice)} for '${app.title}'",
                fontSize = 13.sp,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
            )
        }

        if (!app.isFree && finalPrice > 0.0) {
            Text(
                text = "Validity : Lifetime",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF16A34A),
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        if (hasAppSpecificPayment) {
            Box(
                modifier = Modifier
                    .background(Color(0xFFE8F5E9), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (couponQr != null && couponQr.isNotEmpty()) "Coupon Discount QR Code" else "App-Dedicated QR Code & UPI",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentSuccess
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        } else {
            Spacer(modifier = Modifier.height(6.dp))
        }

        // QR Code Box
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.padding(8.dp)
        ) {
            AsyncImage(
                model = effectiveQr,
                contentDescription = "QR Code",
                modifier = Modifier
                    .size(190.dp)
                    .padding(14.dp),
                contentScale = ContentScale.Fit
            )
        }

        // Save QR (.jpg) button right below QR
        OutlinedButton(
            onClick = {
                val ctx = context
                com.example.data.util.AppDownloadHelper.saveQrImage(
                    context = ctx,
                    imageUrl = effectiveQr,
                    title = "App_${app.title}"
                ) { success, msg ->
                    android.widget.Toast.makeText(ctx, msg, android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            modifier = Modifier.padding(top = 4.dp, bottom = 6.dp)
        ) {
            Icon(Icons.Default.Download, contentDescription = "Save QR", modifier = Modifier.size(16.dp), tint = BrandPrimary)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save QR Code", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Pay UPI ID with Copy
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0EFFF)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Pay UPI ID", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = effectiveUpi,
                        fontWeight = FontWeight.Bold,
                        color = BrandPrimary,
                        fontSize = 14.sp
                    )
                }
                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(effectiveUpi))
                        copiedFeedback = true
                    }
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy UPI", tint = BrandPrimary)
                }
            }
        }

        if (copiedFeedback) {
            Text("Pay UPI ID Copied to clipboard!", color = AccentSuccess, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        }

        // Direct Open Payment App (UPI Intent)
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                try {
                    val upiUri = Uri.parse("upi://pay?pa=$effectiveUpi&pn=${Uri.encode(app.title)}&am=${finalPrice.toInt()}&cu=INR")
                    val intent = Intent(Intent.ACTION_VIEW, upiUri)
                    context.startActivity(Intent.createChooser(intent, "Pay via UPI App"))
                } catch (e: Exception) {
                    android.widget.Toast.makeText(context, "No UPI payment app found. Please copy Pay UPI ID or scan QR.", android.widget.Toast.LENGTH_SHORT).show()
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Proceed to Pay", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFEDE9FE), RoundedCornerShape(10.dp))
                .padding(vertical = 8.dp, horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Fill Payment Detail After Pay",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = BrandPrimary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // UTR or UPI Transaction ID Input
        OutlinedTextField(
            value = utrInput,
            onValueChange = { utrInput = it },
            label = { Text("UTR or UPI Transaction ID *") },
            placeholder = { Text("e.g. 402812345678 or UPI Ref No") },
            leadingIcon = { Icon(Icons.Default.CreditCard, contentDescription = null, tint = BrandPrimary) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Enter 12-digit UTR or Transaction Ref ID from your payment app (Google Pay, PhonePe, Paytm, etc.)",
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 4.dp, end = 4.dp)
        )

        if (!isOnline) {
            Spacer(modifier = Modifier.height(10.dp))
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiOff,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "You're offline. Connect to internet to submit verification.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF991B1B)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        IOS27LiquidActionButton(
            onClick = {
                if (isOnline) {
                    onSubmit(utrInput)
                }
            },
            enabled = isOnline,
            containerColor = if (isOnline) BrandPrimary else Color(0xFF94A3B8),
            shape = RoundedCornerShape(14.dp),
            text = if (isOnline) "Submit for Verification" else "Offline - Connect to Submit",
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onCancel,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel", color = TextSecondary)
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// NOTIFICATIONS SHEET
@Composable
private fun NotificationsSheetContent(
    notifications: List<AppNotification>,
    onDismiss: () -> Unit,
    viewModel: AppViewModel,
    context: android.content.Context
) {
    val isDark = AppColors.isDark
    val cardBg = if (isDark) Color(0xFF1E2238) else Color(0xFFF9FAFD)
    val textPrimary = if (isDark) Color.White else TextMain
    val textSecondary = if (isDark) Color(0xFF9E9E9E) else TextSecondary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Notifications",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                if (notifications.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = BrandPrimary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${notifications.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (notifications.isNotEmpty()) {
                    TextButton(
                        onClick = {
                            viewModel.clearAllSavedNotifications()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE53935))
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Clear All",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Clear All",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close",
                        tint = textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp, horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = CircleShape,
                        color = if (isDark) Color(0xFF252A42) else Color(0xFFEDE7F6),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No notifications yet",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "You're all caught up! New alerts will appear here.",
                        fontSize = 13.sp,
                        color = textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { notif ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        if (isDark) Color(0xFF2A2E4B) else Color(0xFFEDE7F6),
                                        RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        viewModel.handleDeepLink(notif.link, "user", notif.message)
                                        onDismiss()
                                    }
                            ) {
                                Text(
                                    text = notif.message,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = BrandPrimary,
                                    lineHeight = 18.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = formatTimeAgo(notif.timestamp),
                                    fontSize = 11.sp,
                                    color = textSecondary
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "Tap to Open",
                                        fontSize = 12.sp,
                                        color = BrandPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = BrandPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }

                            // Individual notification delete button
                            IconButton(
                                onClick = {
                                    viewModel.clearSavedNotification(notif.id)
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Remove notification",
                                    tint = textSecondary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun formatTimeAgo(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60000 -> "Just now"
        diff < 3600000 -> "${diff / 60000} mins ago"
        diff < 86400000 -> "${diff / 3600000} hours ago"
        else -> "${diff / 86400000} days ago"
    }
}

// ==========================================
// CHECK FOR UPDATE DIALOG
// ==========================================
@Composable
private fun UpdateAppDialog(
    appSettings: com.example.data.model.AppSettings,
    updateProgress: com.example.data.model.AppDownloadProgress? = null,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onInstall: () -> Unit
) {
    val currentVersion = com.example.BuildConfig.VERSION_NAME
    val hasDownloadUrl = appSettings.updateDownloadUrl.isNotBlank()
    val updateAvailable = hasDownloadUrl

    AlertDialog(
        onDismissRequest = {
            if (!appSettings.isUpdateForce) {
                onDismiss()
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(if (updateAvailable) Color(0xFFDCFCE7) else Color(0xFFEDE9FE), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (updateAvailable) Icons.Default.SystemUpdate else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (updateAvailable) Color(0xFF16A34A) else BrandPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (appSettings.isUpdateForce && updateAvailable) "Required App Update" else if (updateAvailable) "App Update Available" else "App is Up to Date",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    Text(
                        text = "Current: v$currentVersion • Latest: v${appSettings.latestVersionName}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (updateAvailable) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, AppColors.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "What's New in v${appSettings.latestVersionName}:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = AppColors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = appSettings.updateReleaseNotes.ifEmpty { "Bug fixes, direct fast APK download, and updated creator courses." },
                                fontSize = 12.sp,
                                color = AppColors.textSecondary,
                                lineHeight = 18.sp
                            )
                        }
                    }

                    if (updateProgress != null && updateProgress.isDownloading) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF16A34A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(
                                            progress = { updateProgress.progressPercent / 100f },
                                            modifier = Modifier.size(18.dp),
                                            color = Color(0xFF16A34A),
                                            trackColor = Color(0xFF86EFAC),
                                            strokeWidth = 2.5.dp
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Downloading APK update...", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF16A34A), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("${updateProgress.progressPercent}%", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { (updateProgress.progressPercent / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = Color(0xFF16A34A),
                                    trackColor = Color(0xFFDCFCE7)
                                )
                            }
                        }
                    }
                } else {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "You have the latest version installed (v$currentVersion).",
                                fontSize = 13.sp,
                                color = Color(0xFF166534),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Enjoy learning! Any upcoming creator tools and courses will appear automatically.",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (updateAvailable) {
                if (updateProgress != null && (updateProgress.isDownloading || updateProgress.isInstalling)) {
                    Button(
                        onClick = {},
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF16A34A),
                            disabledContainerColor = Color(0xFF16A34A),
                            disabledContentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        val progressTxt = if (updateProgress.isInstalling || updateProgress.progressPercent >= 100) "⏳ Installing..." else "⏳ ${updateProgress.progressPercent}%"
                        Text(progressTxt, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                } else if (updateProgress != null && updateProgress.isCompleted) {
                    IOS27LiquidActionButton(
                        onClick = onInstall,
                        containerColor = Color(0xFF16A34A),
                        icon = Icons.Default.DownloadDone,
                        text = "Installed (Tap to Reinstall)"
                    )
                } else {
                    IOS27LiquidActionButton(
                        onClick = onDownload,
                        containerColor = Color(0xFF16A34A),
                        icon = Icons.Default.Download,
                        text = "Download & Install Update"
                    )
                }
            } else {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Got It")
                }
            }
        },
        dismissButton = {
            if (updateAvailable && !appSettings.isUpdateForce) {
                TextButton(onClick = onDismiss) {
                    Text("Later", color = TextSecondary)
                }
            }
        }
    )
}

// ==========================================
// IN-APP DOWNLOADS & SAVED FILES DIALOG
// ==========================================
@Composable
private fun DownloadsHistoryDialog(
    downloadedFiles: List<com.example.data.model.DownloadedFileRecord>,
    onDismiss: () -> Unit,
    onOpenFile: (com.example.data.model.DownloadedFileRecord) -> Unit,
    onRemoveFile: (String) -> Unit,
    onOpenFolder: () -> Unit,
    onOpenWebViewPortal: () -> Unit,
    viewModel: AppViewModel? = null,
    apps: List<StoreApp> = emptyList(),
    context: android.content.Context? = null
) {
    val vmProgress = viewModel?.appDownloadProgress?.collectAsState()?.value ?: emptyMap()
    val helperProgress = com.example.data.util.AppDownloadHelper.activeDownloadsFlow.collectAsState().value
    val dlProgressMap = vmProgress + helperProgress
    val activeDownloads = remember(dlProgressMap) {
        dlProgressMap.values.filter { (it.isDownloading || it.isPaused) && !it.isCompleted && it.progressPercent < 100 }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 28.dp),
            color = AppColors.background,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.surface)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFFE0F2E9), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF0A8F3D), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "My Downloads",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.textPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFEDE9FE), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("${downloadedFiles.size + activeDownloads.size}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BrandPrimary)
                                }
                            }
                            Text(
                                text = "Saved in device Downloads folder",
                                fontSize = 11.sp,
                                color = AppColors.textSecondary
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = AppColors.textSecondary)
                    }
                }

                // Quick Action Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenFolder,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("📁 Open Device Files", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AppColors.textPrimary)
                    }
                    Button(
                        onClick = onOpenWebViewPortal,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0A8F3D))
                    ) {
                        Text("Web Downloader ↗", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                // Content
                if (downloadedFiles.isEmpty() && activeDownloads.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .background(Color(0xFFEDE9FE), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Download,
                                    contentDescription = null,
                                    tint = BrandPrimary,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Koi download nahi hua abhi",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Apps section me free ya purchased apps download karne par wo yaha add honge aur directly device me save honge.",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // ACTIVE DOWNLOADS SECTION
                        if (activeDownloads.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Active Downloads",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimary,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }

                            items(activeDownloads, key = { "active_${it.appId}" }) { activeDl ->
                                val matchedApp = remember(activeDl.appId, apps) { apps.find { it.id == activeDl.appId } }
                                val appTitle = matchedApp?.title ?: "Downloading App..."
                                val statusText = if (activeDl.isPaused) "Paused" else "Downloading"

                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (activeDl.isPaused) Color(0xFFF59E0B) else Color(0xFF00875A)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(Color(0xFFF3F4F6)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (matchedApp != null && matchedApp.logo.isNotEmpty()) {
                                                        AsyncImage(
                                                            model = matchedApp.logo,
                                                            contentDescription = appTitle,
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                    } else {
                                                        Text(appTitle.take(1).uppercase(), fontWeight = FontWeight.Bold, color = Color(0xFF00875A))
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = appTitle,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = AppColors.textPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "$statusText • ${activeDl.progressPercent}%",
                                                        fontSize = 11.sp,
                                                        color = if (activeDl.isPaused) Color(0xFFD97706) else Color(0xFF00875A),
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                // Pause / Resume Button
                                                IconButton(
                                                    onClick = { viewModel?.togglePauseDownload(activeDl.appId) },
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(if (activeDl.isPaused) Color(0xFFFEF3C7) else Color(0xFFDCFCE7))
                                                ) {
                                                    Icon(
                                                        imageVector = if (activeDl.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                                        contentDescription = if (activeDl.isPaused) "Resume" else "Pause",
                                                        tint = if (activeDl.isPaused) Color(0xFFD97706) else Color(0xFF16A34A),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(6.dp))

                                                // Cancel / Delete Button
                                                IconButton(
                                                    onClick = { viewModel?.cancelDownloadInApp(activeDl.appId) },
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(0xFFFEE2E2))
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = "Cancel",
                                                        tint = Color(0xFFEF4444),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        LinearProgressIndicator(
                                            progress = { (activeDl.progressPercent / 100f).coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = if (activeDl.isPaused) Color(0xFFF59E0B) else Color(0xFF00875A),
                                            trackColor = Color(0xFFE5E7EB)
                                        )
                                    }
                                }
                            }

                            if (downloadedFiles.isNotEmpty()) {
                                item {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Saved Files",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // COMPLETED DOWNLOADS SECTION
                        items(downloadedFiles, key = { it.id }) { item ->
                            val dateStr = remember(item.timestamp) {
                                try {
                                    java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(item.timestamp))
                                } catch (_: Exception) {
                                    "Saved"
                                }
                            }
                            val matchedApp = remember(item.appId, apps) {
                                apps.find { it.id == item.appId || it.title.equals(item.title, ignoreCase = true) }
                            }

                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(if (item.isApk) Color(0xFFDCFCE7) else Color(0xFFEDE9FE), RoundedCornerShape(12.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (item.isApk) "APK" else "FILE",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                color = if (item.isApk) Color(0xFF16A34A) else BrandPrimary
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.title.ifBlank { item.name },
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = AppColors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${item.sizeFormatted.ifBlank { "Downloads folder" }} • $dateStr",
                                                fontSize = 11.sp,
                                                color = AppColors.textSecondary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        // Button 1: "Install App" / "Open"
                                        Button(
                                            onClick = { onOpenFile(item) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (item.isApk) Color(0xFF0A8F3D) else BrandPrimary
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = if (item.isApk) "Install App" else "Open",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        // Button 2: "Re-download"
                                        if (context != null) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (matchedApp != null) {
                                                        viewModel?.downloadAppInApp(context, matchedApp)
                                                    } else if (item.url.isNotBlank()) {
                                                        viewModel?.downloadFileToDevice(context, item.url, item.name, item.title.ifBlank { item.name })
                                                    } else {
                                                        viewModel?.showToast("Download URL not found")
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00875A))
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = "Re-download",
                                                    tint = Color(0xFF00875A),
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Re-download",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF00875A)
                                                )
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
    }
}

// ==========================================
// WATCH HISTORY FULL VIEW DIALOG ("VIEW ALL")
// ==========================================
@Composable
private fun WatchHistoryDialog(
    watchHistory: List<com.example.data.model.WatchHistoryItem>,
    courses: List<Course>,
    onDismiss: () -> Unit,
    onClear: () -> Unit,
    onSelectVideo: (com.example.data.model.WatchHistoryItem) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = AppColors.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Action Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppColors.textPrimary)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = "Full Watch History",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.textPrimary
                            )
                            Text(
                                text = "${watchHistory.size} videos recorded",
                                fontSize = 11.sp,
                                color = AppColors.textSecondary
                            )
                        }
                    }

                    if (watchHistory.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onClear,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF4444))
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear All", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (watchHistory.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Your Watch History is Empty",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Videos and course episodes you play will appear here.",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(watchHistory, key = { it.id.ifEmpty { "${it.courseId}_${it.watchedTimestamp}" } }) { item ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectVideo(item) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // 16:9 thumbnail
                                    Box(
                                        modifier = Modifier
                                            .size(width = 110.dp, height = 66.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF0F172A))
                                    ) {
                                        AsyncImage(
                                            model = item.thumbnailUrl.ifEmpty { "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=1200&q=85" },
                                            contentDescription = item.episodeTitle,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.Center)
                                                .size(24.dp)
                                                .background(Color(0x99000000), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PlayArrow,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        if (item.durationText.isNotEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(3.dp)
                                                    .background(Color(0xCC000000), RoundedCornerShape(3.dp))
                                                    .padding(horizontal = 3.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = item.durationText,
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.episodeTitle.ifEmpty { item.courseTitle },
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = TextMain,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            lineHeight = 17.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = item.courseTitle,
                                            fontSize = 11.sp,
                                            color = TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Watched ${formatTimeAgo(item.watchedTimestamp)}",
                                            fontSize = 10.sp,
                                            color = BrandPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = "Play",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
