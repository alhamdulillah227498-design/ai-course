package com.example.ui.admin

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BroadcastOnPersonal
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import com.example.data.model.AppSettings
import com.example.data.model.SupportLink
import java.util.UUID
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Course
import com.example.data.model.PaymentRecord
import com.example.data.model.StoreApp
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentSuccess
import com.example.ui.theme.AppColors
import com.example.ui.theme.BrandDeepIndigo
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AdminTab
import com.example.ui.viewmodel.AppViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboard(viewModel: AppViewModel) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val currentTab by viewModel.adminActiveTab.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()

    if (currentTab != AdminTab.DASHBOARD) {
        BackHandler {
            viewModel.adminActiveTab.value = AdminTab.DASHBOARD
        }
    }
    val adminSettings by viewModel.adminSettings.collectAsState()
    val stats by viewModel.adminStats.collectAsState()
    val courses by viewModel.courses.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val promotions by viewModel.promotions.collectAsState()
    val liveSession by viewModel.liveSession.collectAsState()
    val payments by viewModel.payments.collectAsState()
    val adminEmails by viewModel.adminEmails.collectAsState()
    val apps by viewModel.apps.collectAsState()

    val showAddCourseDialog by viewModel.showAddCourseDialog.collectAsState()
    val showAddCategoryDialog by viewModel.showAddCategoryDialog.collectAsState()
    val showAddPromoDialog by viewModel.showAddPromoDialog.collectAsState()
    val showAddAppDialog by viewModel.showAddAppDialog.collectAsState()
    val showAddSoftwareDialog by viewModel.showAddSoftwareDialog.collectAsState()
    val previewScreenshotUrl by viewModel.previewScreenshotUrl.collectAsState()
    val selectedCourseForEpisodes by viewModel.selectedCourseForEpisodes.collectAsState()
    val editingCourse by viewModel.editingCourse.collectAsState()
    val editingEpisode by viewModel.editingEpisode.collectAsState()
    val editingApp by viewModel.editingApp.collectAsState()

    val brandGradient = Brush.linearGradient(listOf(BrandPurple, BrandPrimary))

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color(0xFF1A1A2E),
                drawerContentColor = Color.White,
                modifier = Modifier.width(300.dp)
            ) {
                // Drawer Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(brandGradient)
                        .padding(20.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = appSettings.appName.ifEmpty { "Admin Master" },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Control Center • Master Admin",
                            fontSize = 12.sp,
                            color = Color(0xFFE0E0FF)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Menu items
                val navItems = listOf(
                    Triple(AdminTab.DASHBOARD, "Dashboard", Icons.Default.AdminPanelSettings),
                    Triple(AdminTab.ANALYTICS, "Analytics & Revenue", Icons.Default.TrendingUp),
                    Triple(AdminTab.HOMEPAGE_CUSTOMIZER, "Homepage Customizer", Icons.Default.DashboardCustomize),
                    Triple(AdminTab.MESSENGER, "Messenger", Icons.Default.Email),
                    Triple(AdminTab.APP_CONTROLS, "App Controls", Icons.Default.PhoneAndroid),
                    Triple(AdminTab.COURSES, "Courses", Icons.Default.Book),
                    Triple(AdminTab.APPS, "Apps & Software", Icons.Default.Apps),
                    Triple(AdminTab.PROMPT_POSTS, "Prompt & Posts", Icons.Default.Description),
                    Triple(AdminTab.CATEGORIES, "Categories", Icons.Default.Category),
                    Triple(AdminTab.SLIDER, "Banners", Icons.Default.Image),
                    Triple(AdminTab.LIVE, "Live Stream", Icons.Default.Videocam),
                    Triple(AdminTab.PAYMENTS, "Payments (${stats.pendingPaymentsCount})", Icons.Default.CreditCard),
                    Triple(AdminTab.NOTIFICATIONS, "Push Notify", Icons.Default.Notifications),
                    Triple(AdminTab.MANAGE_ADMINS, "Admin Roles", Icons.Default.SupervisorAccount),
                    Triple(AdminTab.SETTINGS, "Pay Settings", Icons.Default.Settings)
                )

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    items(navItems) { (tab, label, icon) ->
                        val isSelected = currentTab == tab
                        NavigationDrawerItem(
                            label = {
                                Text(
                                    text = label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            icon = { Icon(icon, contentDescription = null) },
                            selected = isSelected,
                            onClick = {
                                viewModel.adminActiveTab.value = tab
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = BrandPrimary,
                                selectedTextColor = Color.White,
                                selectedIconColor = Color.White,
                                unselectedTextColor = Color(0xFFCCCCCC),
                                unselectedIconColor = Color(0xFFCCCCCC)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }

                HorizontalDivider(color = Color(0xFF2A2A44), modifier = Modifier.padding(horizontal = 16.dp))

                // Logout Item
                NavigationDrawerItem(
                    label = { Text("Logout", color = AccentCoral, fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.ExitToApp, contentDescription = null, tint = AccentCoral) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        viewModel.logout()
                    },
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (appSettings.appLogo.isNotEmpty()) {
                                AsyncImage(
                                    model = appSettings.appLogo,
                                    contentDescription = "Logo",
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                            }
                            Text(
                                text = when (currentTab) {
                                    AdminTab.DASHBOARD -> "Dashboard Overview"
                                    AdminTab.ANALYTICS -> "Sales & Revenue Analytics"
                                    AdminTab.HOMEPAGE_CUSTOMIZER -> "Homepage Customizer"
                                    AdminTab.MESSENGER -> "Messenger Support"
                                    AdminTab.APP_CONTROLS -> "App Controls"
                                    AdminTab.COURSES -> "Course Catalog"
                                    AdminTab.APPS -> "Apps & Software Catalog"
                                    AdminTab.PROMPT_POSTS -> "Prompt & Posts (Admin)"
                                    AdminTab.CATEGORIES -> "Categories"
                                    AdminTab.SLIDER -> "Promotional Banners"
                                    AdminTab.LIVE -> "Live Session Control"
                                    AdminTab.PAYMENTS -> "Payment Verifications"
                                    AdminTab.NOTIFICATIONS -> "Broadcast Alerts"
                                    AdminTab.MANAGE_ADMINS -> "Manage Administrators"
                                    AdminTab.SETTINGS -> "Payment Settings"
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = TextMain)
                        }
                    },
                    actions = {
                        val isDark = AppColors.isDark
                        IconButton(onClick = { viewModel.toggleTheme(isDark) }) {
                            Icon(
                                imageVector = if (isDark) com.example.ui.theme.ThemeSunIcon else com.example.ui.theme.ThemeMoonIcon,
                                contentDescription = "Toggle Theme",
                                tint = if (isDark) Color(0xFFFFD166) else BrandPrimary
                            )
                        }
                        // Quick Logout Action
                        IconButton(onClick = { viewModel.logout() }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = AccentCoral)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AppColors.headerBg,
                        titleContentColor = AppColors.textPrimary,
                        navigationIconContentColor = AppColors.textPrimary
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(AppColors.background)
            ) {
            val isRefreshing by viewModel.isRefreshing.collectAsState()

            @OptIn(ExperimentalMaterial3Api::class)
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refreshData() },
                modifier = Modifier.fillMaxSize()
            ) {
                when (currentTab) {
                    AdminTab.DASHBOARD -> DashboardSection(stats, viewModel)
                    AdminTab.ANALYTICS -> AnalyticsSection(
                        payments = payments,
                        courses = courses,
                        apps = apps,
                        viewModel = viewModel,
                        onBackToDashboard = { viewModel.adminActiveTab.value = AdminTab.DASHBOARD }
                    )
                    AdminTab.HOMEPAGE_CUSTOMIZER -> HomepageCustomizerSection(appSettings, courses, viewModel)
                    AdminTab.MESSENGER -> AdminMessengerSection(viewModel)
                    AdminTab.APP_CONTROLS -> AppControlsSection(appSettings, viewModel)
                    AdminTab.COURSES -> CoursesSection(courses, viewModel)
                    AdminTab.APPS -> AppsSection(apps, categories, viewModel)
                    AdminTab.PROMPT_POSTS -> androidx.compose.runtime.key("admin_prompt_posts") {
                        com.example.ui.components.PromptPostsHtmlScreen(
                            viewModel = viewModel,
                            initialMode = "admin",
                            onDismiss = { viewModel.adminActiveTab.value = AdminTab.DASHBOARD },
                            showNativeHeader = false
                        )
                    }
                    AdminTab.CATEGORIES -> CategoriesSection(categories, viewModel)
                    AdminTab.SLIDER -> BannersSection(promotions, viewModel)
                    AdminTab.LIVE -> LiveStreamSection(liveSession, viewModel)
                    AdminTab.PAYMENTS -> PaymentsSection(payments, viewModel)
                    AdminTab.NOTIFICATIONS -> PushNotifySection(viewModel)
                    AdminTab.MANAGE_ADMINS -> ManageAdminsSection(adminEmails, viewModel)
                    AdminTab.SETTINGS -> PaymentSettingsSection(adminSettings, viewModel)
                }
            }
            }
        }
    }

    // Add / Edit App Modal Dialog
    if (showAddAppDialog || editingApp != null) {
        AddEditAppDialog(
            app = editingApp,
            availableCategories = categories,
            isInitialSoftware = false,
            onDismiss = {
                viewModel.showAddAppDialog.value = false
                viewModel.editingApp.value = null
            },
            onSave = { updatedApp, notifyUsers ->
                viewModel.addOrUpdateApp(updatedApp, notifyUsers)
            }
        )
    }

    // Add Software Modal Dialog
    if (showAddSoftwareDialog) {
        AddEditAppDialog(
            app = null,
            availableCategories = categories,
            isInitialSoftware = true,
            onDismiss = {
                viewModel.showAddSoftwareDialog.value = false
            },
            onSave = { updatedApp, notifyUsers ->
                viewModel.addOrUpdateApp(updatedApp.copy(isSoftware = true), notifyUsers)
                viewModel.showAddSoftwareDialog.value = false
            }
        )
    }

    // Add Course Modal Dialog
    if (showAddCourseDialog) {
        AddCourseDialog(categories = categories, onDismiss = { viewModel.showAddCourseDialog.value = false }) { newCourse, notifyUsers ->
            viewModel.addCourse(newCourse, notifyUsers)
        }
    }

    // Add Category Modal Dialog
    if (showAddCategoryDialog) {
        AddCategoryDialog(onDismiss = { viewModel.showAddCategoryDialog.value = false }) { catName, catType ->
            viewModel.addCategory(catName, catType)
        }
    }

    // Add Promotion Modal Dialog
    if (showAddPromoDialog) {
        AddPromoDialog(onDismiss = { viewModel.showAddPromoDialog.value = false }) { img, link ->
            viewModel.addPromotion(img, link)
        }
    }

    // Add Highlight Story Modal Dialog
    val showAddHighlightDialog by viewModel.showAddHighlightDialog.collectAsState()
    if (showAddHighlightDialog) {
        AddHighlightDialog(
            onDismiss = { viewModel.showAddHighlightDialog.value = false },
            onSave = { newHighlight ->
                viewModel.addHighlight(newHighlight)
            }
        )
    }

    // Fullscreen Screenshot Viewer
    if (previewScreenshotUrl != null) {
        AlertDialog(
            onDismissRequest = { viewModel.previewScreenshotUrl.value = null },
            title = { Text("Payment Proof Screenshot", fontWeight = FontWeight.Bold) },
            text = {
                AsyncImage(
                    model = previewScreenshotUrl,
                    contentDescription = "Payment Screenshot",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Fit
                )
            },
            confirmButton = {
                Button(onClick = { viewModel.previewScreenshotUrl.value = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Episode Management Dialog
    if (selectedCourseForEpisodes != null) {
        val currentSelectedCourse = courses.find { it.id == selectedCourseForEpisodes?.id } ?: selectedCourseForEpisodes!!
        EpisodesManagementDialog(
            course = currentSelectedCourse,
            onDismiss = { viewModel.selectedCourseForEpisodes.value = null },
            onAddEpisode = { ep ->
                viewModel.addEpisode(currentSelectedCourse.id, ep)
            },
            onEditEpisode = { ep ->
                viewModel.editingEpisode.value = ep
            },
            onDeleteEpisode = { epId ->
                viewModel.deleteEpisode(currentSelectedCourse.id, epId)
            }
        )
    }

    // Edit Course Dialog
    if (editingCourse != null) {
        EditCourseDialog(
            course = editingCourse!!,
            categories = categories,
            onDismiss = { viewModel.editingCourse.value = null },
            onSave = { updated, notifyUsers ->
                viewModel.updateCourse(updated, notifyUsers)
            }
        )
    }

    // Edit Episode Dialog
    if (editingEpisode != null && selectedCourseForEpisodes != null) {
        EditEpisodeDialog(
            episode = editingEpisode!!,
            onDismiss = { viewModel.editingEpisode.value = null },
            onSave = { updatedEp ->
                viewModel.updateEpisode(selectedCourseForEpisodes!!.id, updatedEp)
            }
        )
    }
}

// 1. DASHBOARD OVERVIEW SECTION
@Composable
private fun DashboardSection(stats: com.example.ui.viewmodel.AdminOverviewStats, viewModel: AppViewModel) {
    val scrollState = rememberScrollState()
    val courses by viewModel.courses.collectAsState()
    val apps by viewModel.apps.collectAsState()
    val payments by viewModel.payments.collectAsState()

    var selectedRevenueFilter by remember { mutableStateOf("Lifetime") }
    val filteredRevenue = remember(payments, courses, apps, stats.totalRevenue, selectedRevenueFilter) {
        val now = System.currentTimeMillis()
        val cutoff = when (selectedRevenueFilter) {
            "28D" -> now - (28L * 24 * 60 * 60 * 1000L)
            "90D" -> now - (90L * 24 * 60 * 60 * 1000L)
            "365D" -> now - (365L * 24 * 60 * 60 * 1000L)
            else -> 0L
        }
        val activeCourseIds = courses.map { it.id }.toSet()
        val activeAppIds = apps.map { it.id }.toSet()
        val activeCourseTitles = courses.map { it.title.trim().lowercase() }.toSet()
        val activeAppTitles = apps.map { it.title.trim().lowercase() }.toSet()

        val approved = payments.filter {
            val cleanTitle = it.courseTitle.replace("[APP]", "").trim().lowercase()
            it.status == "APPROVED" && (
                activeCourseIds.contains(it.courseId) ||
                activeAppIds.contains(it.courseId) ||
                activeCourseTitles.contains(cleanTitle) ||
                activeAppTitles.contains(cleanTitle)
            )
        }
        val sum = approved.filter { cutoff == 0L || it.timestamp >= cutoff }.sumOf { it.amount }
        if (selectedRevenueFilter == "Lifetime" && sum == 0.0) stats.totalRevenue else sum
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "Welcome back, Admin!",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextMain
        )
        Text(
            text = "Real-time status of your courses, apps, and learners",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 14.dp)
        )

        // Quick Primary Actions (Add Course, Add App, Add Software, Add Highlight)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                onClick = { viewModel.showAddCourseDialog.value = true },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("Course", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }

            Button(
                onClick = {
                    viewModel.editingApp.value = null
                    viewModel.showAddAppDialog.value = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C5CE7)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("App", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }

            Button(
                onClick = {
                    viewModel.editingApp.value = null
                    viewModel.showAddSoftwareDialog.value = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("Software", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }

            Button(
                onClick = { viewModel.showAddHighlightDialog.value = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE1306C)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("Story", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Prompt & Posts Action Card for Admin
        val promptPosts by viewModel.promptPosts.collectAsState()
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.Black, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ">_",
                                color = Color(0xFF34D399),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Prompt & Posts",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                            Text(
                                text = "${promptPosts.size} posts published • Live synced",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(Color(0xFFDCFCE7), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Admin Mode",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.openPromptPostsForAdmin() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF34D399))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+ New Post", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.adminActiveTab.value = AdminTab.PROMPT_POSTS
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Manage All", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextMain)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Revenue Card (Full Width Hero with 28D, 90D, 365D, Lifetime Filters & Clickable to Analytics)
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(listOf(BrandPrimary, BrandPurple)),
                    shape = RoundedCornerShape(20.dp)
                )
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { viewModel.adminActiveTab.value = AdminTab.ANALYTICS },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "TOTAL REVENUE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE0E0FF),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0x33FFFFFF)
                        ) {
                            Text(
                                text = "Analytics →",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = "Open Analytics",
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { viewModel.adminActiveTab.value = AdminTab.ANALYTICS }
                ) {
                    Text(
                        text = "₹${"%.0f".format(filteredRevenue)}",
                        fontSize = 34.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "From verified enrollments ($selectedRevenueFilter) • Tap for details",
                        fontSize = 12.sp,
                        color = Color(0xFFDCD6FF)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Filter chips: 28D, 90D, 365D, Lifetime
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("28D", "90D", "365D", "Lifetime").forEach { filterTag ->
                        val isSelected = selectedRevenueFilter == filterTag
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color.White else Color(0x33FFFFFF),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedRevenueFilter = filterTag }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = filterTag,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (isSelected) BrandPurple else Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Interactive banner button linking directly to Analytics section
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0x2EFFFFFF),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x4DFFFFFF)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { viewModel.adminActiveTab.value = AdminTab.ANALYTICS }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Detailed Analytics & Graphs",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Course & App sales breakdown, daily charts",
                                    fontSize = 10.sp,
                                    color = Color(0xFFE0E0FF)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid Stats
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Courses Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.adminActiveTab.value = AdminTab.COURSES }
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFFE0F2F1), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, tint = AccentSuccess)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "${stats.activeCourses}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextMain)
                    Text(text = "Active Courses", fontSize = 12.sp, color = TextSecondary)
                }
            }

            // Apps & Software Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.adminActiveTab.value = AdminTab.APPS }
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFFEDE9FE), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Apps, contentDescription = null, tint = BrandPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "${apps.size}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextMain)
                    Text(text = "Store Apps", fontSize = 12.sp, color = TextSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Users Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color(0xFFEDE7F6), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.People, contentDescription = null, tint = BrandPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "${stats.totalUsers}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextMain)
                    Text(text = "Total Users", fontSize = 12.sp, color = TextSecondary)
                }
            }

            // Pending Payments Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable { viewModel.adminActiveTab.value = AdminTab.PAYMENTS }
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(if (stats.pendingPaymentsCount > 0) Color(0xFFFFEBEE) else Color(0xFFF0F4F8), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.CreditCard,
                            contentDescription = null,
                            tint = if (stats.pendingPaymentsCount > 0) AccentCoral else TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "${stats.pendingPaymentsCount}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (stats.pendingPaymentsCount > 0) AccentCoral else TextMain)
                    Text(text = "Verifications", fontSize = 12.sp, color = TextSecondary)
                }
            }
        }
    }
}

// 2. APP CONTROLS (BRANDING & CONFIG & UPDATES & HOMEPAGE CUSTOMIZATION)
@Composable
private fun AppControlsSection(settings: com.example.data.model.AppSettings, viewModel: AppViewModel) {
    var appName by remember(settings) { mutableStateOf(settings.appName) }
    var appLogo by remember(settings) { mutableStateOf(settings.appLogo) }
    var supportLink by remember(settings) { mutableStateOf(settings.supportLink) }
    var promptPostsUrl by remember(settings) { mutableStateOf(settings.promptPostsUrl.ifBlank { "https://mraarifxv.github.io/mraarif-prompts/" }) }
    var policyText by remember(settings) { mutableStateOf(settings.policyText) }
    var showSupportLinksManagerInAppControls by remember { mutableStateOf(false) }
    var newSupportTitle by remember { mutableStateOf("") }
    var newSupportUrl by remember { mutableStateOf("") }

    // Homepage Customizer State
    var homepageHeadline by remember(settings) { mutableStateOf(settings.homepageHeadline) }
    var homepageSubtitle by remember(settings) { mutableStateOf(settings.homepageSubtitle) }
    var showHomepageHeadline by remember(settings) { mutableStateOf(settings.showHomepageHeadline) }
    var homepageFootline by remember(settings) { mutableStateOf(settings.homepageFootline) }
    var homepageFootSubtitle by remember(settings) { mutableStateOf(settings.homepageFootSubtitle) }
    var showHomepageFootline by remember(settings) { mutableStateOf(settings.showHomepageFootline) }
    var featuredVideoTitle by remember(settings) { mutableStateOf(settings.featuredVideoTitle) }
    var featuredVideoUrl by remember(settings) { mutableStateOf(settings.featuredVideoUrl) }
    var featuredVideoThumbnail by remember(settings) { mutableStateOf(settings.featuredVideoThumbnail) }
    var featuredVideoDesc by remember(settings) { mutableStateOf(settings.featuredVideoDesc) }
    var showFeaturedVideo by remember(settings) { mutableStateOf(settings.showFeaturedVideo) }

    // App Update State
    var updateVersionName by remember(settings) { mutableStateOf(settings.latestVersionName) }
    var updateDownloadUrl by remember(settings) { mutableStateOf(settings.updateDownloadUrl) }
    var updateReleaseNotes by remember(settings) { mutableStateOf(settings.updateReleaseNotes) }
    var isUpdateForce by remember(settings) { mutableStateOf(settings.isUpdateForce) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Card 1: Homepage Customizer & Featured Video
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFEDE9FE), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Homepage Headline & Hero", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextMain)
                        Text(text = "Controls welcome banner text on student homepage", fontSize = 12.sp, color = TextSecondary)
                    }

                    // Enable / Disable Toggle Badge + Switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (showHomepageHeadline) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (showHomepageHeadline) Color(0xFF16A34A) else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showHomepageHeadline = !showHomepageHeadline }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            if (showHomepageHeadline) Color(0xFF16A34A) else Color(0xFF94A3B8),
                                            CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showHomepageHeadline) "Enabled" else "Disabled",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showHomepageHeadline) Color(0xFF16A34A) else Color(0xFF64748B)
                                )
                            }
                        }
                        Switch(
                            checked = showHomepageHeadline,
                            onCheckedChange = { showHomepageHeadline = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = homepageHeadline,
                    onValueChange = { homepageHeadline = it },
                    label = { Text("Homepage Headline") },
                    placeholder = { Text("e.g. Become a Creator") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = homepageSubtitle,
                    onValueChange = { homepageSubtitle = it },
                    label = { Text("Homepage Subtitle") },
                    placeholder = { Text("e.g. YouTube & Facebook Mastery") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val updated = settings.copy(
                            homepageHeadline = homepageHeadline.trim(),
                            homepageSubtitle = homepageSubtitle.trim(),
                            showHomepageHeadline = showHomepageHeadline
                        )
                        viewModel.saveFullAppSettings(updated)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Headline & Subtitle", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Show Featured Video on Home", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextMain)
                        Text("Display a highlighted video with custom thumbnail", fontSize = 11.sp, color = TextSecondary)
                    }
                    Switch(
                        checked = showFeaturedVideo,
                        onCheckedChange = { showFeaturedVideo = it }
                    )
                }

                if (showFeaturedVideo) {
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = featuredVideoTitle,
                        onValueChange = { featuredVideoTitle = it },
                        label = { Text("Featured Video Title *") },
                        placeholder = { Text("e.g. Creator Masterclass: Viral Content & Editing") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = featuredVideoUrl,
                        onValueChange = { featuredVideoUrl = it },
                        label = { Text("Featured Video URL (YouTube / Stream / MP4) *") },
                        placeholder = { Text("https://www.youtube.com/watch?v=...") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = featuredVideoThumbnail,
                        onValueChange = { featuredVideoThumbnail = it },
                        label = { Text("Featured Video Thumbnail Image URL") },
                        placeholder = { Text("https://example.com/thumbnail.jpg") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (featuredVideoThumbnail.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0F172A)),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = featuredVideoThumbnail,
                                contentDescription = "Thumbnail Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = featuredVideoDesc,
                        onValueChange = { featuredVideoDesc = it },
                        label = { Text("Featured Video Short Description") },
                        placeholder = { Text("Official featured masterclass selected by admin.") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Card 1B: Homepage Footline & Subtitle Customizer
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Homepage Footline & Subtitle",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Text(
                            text = "Text displayed at the very bottom of student homepage",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    // Enable / Disable Toggle Badge + Switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (showHomepageFootline) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (showHomepageFootline) Color(0xFF16A34A) else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showHomepageFootline = !showHomepageFootline }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            if (showHomepageFootline) Color(0xFF16A34A) else Color(0xFF94A3B8),
                                            CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showHomepageFootline) "Enabled" else "Disabled",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showHomepageFootline) Color(0xFF16A34A) else Color(0xFF64748B)
                                )
                            }
                        }
                        Switch(
                            checked = showHomepageFootline,
                            onCheckedChange = { showHomepageFootline = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = homepageFootline,
                    onValueChange = { homepageFootline = it },
                    label = { Text("Homepage Footline") },
                    placeholder = { Text("e.g. Empowering Creators Worldwide") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = homepageFootSubtitle,
                    onValueChange = { homepageFootSubtitle = it },
                    label = { Text("Homepage Footline Subtitle") },
                    placeholder = { Text("e.g. Start your digital journey with proven courses and premium tools") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val updated = settings.copy(
                            homepageFootline = homepageFootline.trim(),
                            homepageFootSubtitle = homepageFootSubtitle.trim(),
                            showHomepageFootline = showHomepageFootline
                        )
                        viewModel.saveFullAppSettings(updated)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Footline & Subtitle", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Card 2: App Update & Version Control
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFDCFCE7), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "App Update & Download Link", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextMain)
                        Text(text = "Admin update link for 'Check for Update' button in profile", fontSize = 12.sp, color = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = updateVersionName,
                    onValueChange = { updateVersionName = it },
                    label = { Text("Latest App Version (e.g. 2.1, 2.2) *") },
                    placeholder = { Text("2.1") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = updateDownloadUrl,
                    onValueChange = { updateDownloadUrl = it },
                    label = { Text("App Update Download URL (Direct APK / Drive / Web Link) *") },
                    placeholder = { Text("https://example.com/app-update.apk") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = updateReleaseNotes,
                    onValueChange = { updateReleaseNotes = it },
                    label = { Text("Release Notes / What's New") },
                    placeholder = { Text("Bug fixes, fast APK download, new creator courses.") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Force Update", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text("Require students to update before continuing", fontSize = 11.sp, color = TextSecondary)
                    }
                    Switch(checked = isUpdateForce, onCheckedChange = { isUpdateForce = it })
                }

                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        val cleanVer = updateVersionName.trim().ifEmpty { "2.1" }
                        viewModel.updateAppSettings(
                            appName = appName,
                            logo = appLogo,
                            support = supportLink,
                            policy = policyText,
                            videoUrl = featuredVideoUrl,
                            videoTitle = featuredVideoTitle,
                            videoThumbnail = featuredVideoThumbnail,
                            videoDesc = featuredVideoDesc,
                            headline = homepageHeadline,
                            subtitle = homepageSubtitle,
                            showVideo = showFeaturedVideo,
                            updateVersion = cleanVer,
                            updateUrl = updateDownloadUrl.trim(),
                            updateNotes = updateReleaseNotes.trim(),
                            isForce = isUpdateForce,
                            promptPostsUrl = promptPostsUrl
                        )
                        viewModel.showToast("App Version v$cleanVer saved & broadcasted to users!")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save App Version & Broadcast to Users", fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { viewModel.showDownloadsWebViewDialog.value = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF0A8F3D))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Preview In-App Downloads Portal (WebView)", color = Color(0xFF0A8F3D), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Card 3: App Branding & Support
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "App Branding & Support", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextMain)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = appName,
                    onValueChange = { appName = it },
                    label = { Text("App Name") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = appLogo,
                    onValueChange = { appLogo = it },
                    label = { Text("Logo Image URL") },
                    placeholder = { Text("https://example.com/logo.png") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = supportLink,
                    onValueChange = { supportLink = it },
                    label = { Text("Primary Support Link (Telegram / WhatsApp)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = promptPostsUrl,
                    onValueChange = { promptPostsUrl = it },
                    label = { Text("Prompt & Posts Link (opens inside app)") },
                    placeholder = { Text("https://mraarifxv.github.io/mraarif-prompts/") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Profile / Me Section Support Channels
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(Color(0xFFEDE9FE), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Link, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Profile Support Channels",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = TextMain
                                    )
                                    Text(
                                        text = "Visible in Student Profile (Me) -> Support & Help",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFEDE9FE),
                                modifier = Modifier.padding(start = 6.dp)
                            ) {
                                Text(
                                    text = "${settings.supportLinks.size} Links",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (settings.supportLinks.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            settings.supportLinks.forEach { link ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .background(Color.White, RoundedCornerShape(10.dp))
                                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = link.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextMain)
                                        Text(text = link.url, fontSize = 11.sp, color = BrandPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    IconButton(
                                        onClick = { viewModel.removeSupportLink(link.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        // Quick Presets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("WhatsApp" to "https://wa.me/", "Telegram" to "https://t.me/", "Instagram" to "https://instagram.com/", "Email" to "mailto:").forEach { (title, url) ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.White,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            newSupportTitle = "$title Support"
                                            newSupportUrl = url
                                        }
                                ) {
                                    Text(
                                        text = "+ $title",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextMain,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = newSupportTitle,
                                onValueChange = { newSupportTitle = it },
                                placeholder = { Text("Title (e.g. WhatsApp)", fontSize = 11.sp) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = newSupportUrl,
                                onValueChange = { newSupportUrl = it },
                                placeholder = { Text("URL / Link", fontSize = 11.sp) },
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1.3f),
                                singleLine = true
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (newSupportTitle.isNotBlank() && newSupportUrl.isNotBlank()) {
                                    viewModel.addSupportLink(newSupportTitle, newSupportUrl)
                                    newSupportTitle = ""
                                    newSupportUrl = ""
                                } else {
                                    viewModel.showToast("Please enter both Title and URL")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add Channel to Profile (Me)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = policyText,
                    onValueChange = { policyText = it },
                    label = { Text("Privacy Policy Text") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        viewModel.updateAppSettings(
                            appName = appName,
                            logo = appLogo,
                            support = supportLink,
                            policy = policyText,
                            videoUrl = featuredVideoUrl,
                            videoTitle = featuredVideoTitle,
                            videoThumbnail = featuredVideoThumbnail,
                            videoDesc = featuredVideoDesc,
                            headline = homepageHeadline,
                            subtitle = homepageSubtitle,
                            showHeadline = showHomepageHeadline,
                            showVideo = showFeaturedVideo,
                            updateVersion = updateVersionName,
                            updateUrl = updateDownloadUrl,
                            updateNotes = updateReleaseNotes,
                            isForce = isUpdateForce,
                            footline = homepageFootline,
                            footSubtitle = homepageFootSubtitle,
                            showFootline = showHomepageFootline,
                            promptPostsUrl = promptPostsUrl
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Save All Settings & Update App Link", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// HOMEPAGE CUSTOMIZER SECTION
// ==========================================
@Composable
private fun HomepageCustomizerSection(
    appSettings: AppSettings,
    courses: List<Course>,
    viewModel: AppViewModel
) {
    val highlights by viewModel.highlights.collectAsState()

    // 0. Hero Headline & Subtitle
    var homepageHeadline by remember(appSettings.homepageHeadline) { mutableStateOf(appSettings.homepageHeadline) }
    var homepageSubtitle by remember(appSettings.homepageSubtitle) { mutableStateOf(appSettings.homepageSubtitle) }
    var showHomepageHeadline by remember(appSettings.showHomepageHeadline) { mutableStateOf(appSettings.showHomepageHeadline) }
    var homepageFootline by remember(appSettings.homepageFootline) { mutableStateOf(appSettings.homepageFootline) }
    var homepageFootSubtitle by remember(appSettings.homepageFootSubtitle) { mutableStateOf(appSettings.homepageFootSubtitle) }
    var showHomepageFootline by remember(appSettings.showHomepageFootline) { mutableStateOf(appSettings.showHomepageFootline) }

    // 1. Featured Courses Selection (Homepage)
    var selectedCourseIds by remember(appSettings.featuredCourseIds) {
        mutableStateOf(appSettings.featuredCourseIds.toSet())
    }

    // 2. Quiz Area Customizer
    var quizTitle by remember(appSettings.quizTitle) { mutableStateOf(appSettings.quizTitle) }
    var quizSubtitle by remember(appSettings.quizSubtitle) { mutableStateOf(appSettings.quizSubtitle) }
    var quizDescription by remember(appSettings.quizDescription) { mutableStateOf(appSettings.quizDescription) }
    var quizBadge by remember(appSettings.quizBadge) { mutableStateOf(appSettings.quizBadge) }

    // 3. Featured Video Customizer
    var showFeaturedVideo by remember(appSettings.showFeaturedVideo) { mutableStateOf(appSettings.showFeaturedVideo) }
    var videoTitle by remember(appSettings.featuredVideoTitle) { mutableStateOf(appSettings.featuredVideoTitle) }
    var videoUrl by remember(appSettings.featuredVideoUrl) { mutableStateOf(appSettings.featuredVideoUrl) }
    var videoThumbnail by remember(appSettings.featuredVideoThumbnail) { mutableStateOf(appSettings.featuredVideoThumbnail) }
    var videoDesc by remember(appSettings.featuredVideoDesc) { mutableStateOf(appSettings.featuredVideoDesc) }

    // 4. Support Links Manager
    var supportLinks by remember(appSettings.supportLinks) { mutableStateOf(appSettings.supportLinks) }
    var newLinkTitle by remember { mutableStateOf("") }
    var newLinkUrl by remember { mutableStateOf("") }

    fun buildCurrentSettings(): AppSettings {
        return appSettings.copy(
            homepageHeadline = homepageHeadline.trim(),
            homepageSubtitle = homepageSubtitle.trim(),
            showHomepageHeadline = showHomepageHeadline,
            featuredCourseIds = selectedCourseIds.toList(),
            quizTitle = quizTitle.trim(),
            quizSubtitle = quizSubtitle.trim(),
            quizBadge = quizBadge.trim(),
            quizDescription = quizDescription.trim(),
            showFeaturedVideo = showFeaturedVideo,
            featuredVideoTitle = videoTitle.trim(),
            featuredVideoUrl = videoUrl.trim(),
            featuredVideoThumbnail = videoThumbnail.trim(),
            featuredVideoDesc = videoDesc.trim(),
            supportLinks = supportLinks,
            homepageFootline = homepageFootline.trim(),
            homepageFootSubtitle = homepageFootSubtitle.trim(),
            showHomepageFootline = showHomepageFootline
        )
    }

    fun saveAllSettings() {
        viewModel.saveFullAppSettings(buildCurrentSettings())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // TOP BANNER: Save All Actions
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Homepage Live Customizer",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Customize student homepage banners, courses, quiz & video",
                        fontSize = 12.sp,
                        color = Color(0xFFC7D2FE)
                    )
                }
                Button(
                    onClick = { saveAllSettings() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save All", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // CARD 0: HOMEPAGE HEADLINE & SUBTITLE
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Homepage Headline & Subtitle",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Text(
                            text = "Controls the main welcome banner text on student homepage",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    // Enable / Disable Toggle Badge + Switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (showHomepageHeadline) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (showHomepageHeadline) Color(0xFF16A34A) else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showHomepageHeadline = !showHomepageHeadline }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            if (showHomepageHeadline) Color(0xFF16A34A) else Color(0xFF94A3B8),
                                            CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showHomepageHeadline) "Enabled" else "Disabled",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showHomepageHeadline) Color(0xFF16A34A) else Color(0xFF64748B)
                                )
                            }
                        }

                        Switch(
                            checked = showHomepageHeadline,
                            onCheckedChange = { showHomepageHeadline = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = homepageHeadline,
                    onValueChange = { homepageHeadline = it },
                    label = { Text("Homepage Headline") },
                    placeholder = { Text("e.g. Become a Creator") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = homepageSubtitle,
                    onValueChange = { homepageSubtitle = it },
                    label = { Text("Homepage Subtitle") },
                    placeholder = { Text("e.g. YouTube & Facebook Mastery") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val toSave = buildCurrentSettings().copy(
                            homepageHeadline = homepageHeadline.trim(),
                            homepageSubtitle = homepageSubtitle.trim(),
                            showHomepageHeadline = showHomepageHeadline
                        )
                        viewModel.saveFullAppSettings(toSave)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Headline & Subtitle", fontWeight = FontWeight.Bold)
                }
            }
        }

        // CARD 1: HOMEPAGE FEATURED COURSES
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Featured Courses (Homepage)",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Text(
                            text = "Choose which courses appear prominently on the homepage",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                if (selectedCourseIds.isNotEmpty()) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${selectedCourseIds.size} Selected",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedCourseIds.isNotEmpty()) Color(0xFF16A34A) else Color(0xFFD97706)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (courses.isEmpty()) {
                    Text("No courses available to select.", fontSize = 13.sp, color = TextSecondary)
                } else {
                    courses.forEach { course ->
                        val isSelected = selectedCourseIds.contains(course.id)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) Color(0xFFF5F3FF) else Color(0xFFF8FAFC))
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) BrandPrimary else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    if (isSelected) {
                                        selectedCourseIds = selectedCourseIds - course.id
                                    } else {
                                        if (selectedCourseIds.size < 6) {
                                            selectedCourseIds = selectedCourseIds + course.id
                                        } else {
                                            viewModel.showToast("Up to 6 courses can be featured on Homepage.")
                                        }
                                    }
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (isSelected) BrandPrimary else Color(0xFF94A3B8),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = course.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMain
                                    )
                                    Text(
                                        text = "${course.categoryName.ifEmpty { "Course" }} • ₹${course.price.toInt()}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        viewModel.saveFullAppSettings(buildCurrentSettings())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Featured Courses (${selectedCourseIds.size})", fontWeight = FontWeight.Bold)
                }
            }
        }

        // CARD 2: DAILY QUIZ BANNER CUSTOMIZER
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Daily Quiz Banner Text",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
                Text(
                    text = "Updates quiz area title, subtitle, and description on all users' homepages",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = quizTitle,
                    onValueChange = { quizTitle = it },
                    label = { Text("Quiz Title (e.g. Become a Creator)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = quizSubtitle,
                    onValueChange = { quizSubtitle = it },
                    label = { Text("Quiz Subtitle (e.g. YouTube & Facebook Mastery)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = quizBadge,
                    onValueChange = { quizBadge = it },
                    label = { Text("Badge Label (e.g. Daily Quiz)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = quizDescription,
                    onValueChange = { quizDescription = it },
                    label = { Text("Quiz Description") },
                    shape = RoundedCornerShape(10.dp),
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        viewModel.saveFullAppSettings(buildCurrentSettings())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Quiz Banner Text", fontWeight = FontWeight.Bold)
                }
            }
        }

        // CARD 3: HOMEPAGE FEATURED VIDEO
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Homepage Featured Video",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Text(
                            text = "Plays directly inside homepage for users",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = showFeaturedVideo,
                        onCheckedChange = { showFeaturedVideo = it }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = videoTitle,
                    onValueChange = { videoTitle = it },
                    label = { Text("Video Title") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("Video URL (Direct MP4 or YouTube)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = videoThumbnail,
                    onValueChange = { videoThumbnail = it },
                    label = { Text("Thumbnail URL") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = videoDesc,
                    onValueChange = { videoDesc = it },
                    label = { Text("Video Description") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        viewModel.saveFullAppSettings(buildCurrentSettings())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Featured Video", fontWeight = FontWeight.Bold)
                }
            }
        }

        // CARD 4: PROFILE SUPPORT & HELP CHANNELS (ME SECTION)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Profile Support & Help Channels (Me Section)",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
                Text(
                    text = "Add and manage channels (WhatsApp, Telegram, YouTube, Website, Email) displayed in student Profile (Me) -> Support & Help.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                // List of existing support links
                if (supportLinks.isEmpty()) {
                    Text(
                        text = "No support links added yet. Add channels below to appear in the student Profile (Me) tab.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                } else {
                    supportLinks.forEach { link ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Link, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(text = link.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextMain)
                                    Text(text = link.url, fontSize = 11.sp, color = TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            IconButton(
                                onClick = {
                                    val updated = supportLinks.filter { it.id != link.id }
                                    supportLinks = updated
                                    viewModel.saveFullAppSettings(buildCurrentSettings().copy(supportLinks = updated))
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Add new support link form
                Text(text = "Add New Support Channel", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextMain)
                Spacer(modifier = Modifier.height(6.dp))

                // Quick Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("WhatsApp" to "https://wa.me/", "Telegram" to "https://t.me/", "Instagram" to "https://instagram.com/", "YouTube" to "https://youtube.com/").forEach { (title, url) ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    newLinkTitle = "$title Support"
                                    newLinkUrl = url
                                }
                        ) {
                            Text(
                                text = "+ $title",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextMain,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = newLinkTitle,
                    onValueChange = { newLinkTitle = it },
                    label = { Text("Channel Title (e.g. WhatsApp Support / Telegram)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = newLinkUrl,
                    onValueChange = { newLinkUrl = it },
                    label = { Text("URL / Link (e.g. https://wa.me/... or https://t.me/...)") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        if (newLinkTitle.isBlank() || newLinkUrl.isBlank()) {
                            viewModel.showToast("Title and URL cannot be empty")
                            return@Button
                        }
                        val newEntry = SupportLink(
                            id = "sl_${UUID.randomUUID().toString().take(8)}",
                            title = newLinkTitle.trim(),
                            url = newLinkUrl.trim()
                        )
                        val updated = supportLinks + newEntry
                        supportLinks = updated
                        newLinkTitle = ""
                        newLinkUrl = ""
                        viewModel.saveFullAppSettings(buildCurrentSettings().copy(supportLinks = updated))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Channel to Profile (Me)", fontWeight = FontWeight.Bold)
                }
            }
        }

        // CARD 5: HOMEPAGE FOOTLINE & SUBTITLE (At the very bottom of student homepage)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Homepage Footline & Subtitle",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Text(
                            text = "Text displayed at the very bottom of the student homepage (like headline/subtitle at top)",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    // Enable / Disable Toggle Badge + Switch
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (showHomepageFootline) Color(0xFFDCFCE7) else Color(0xFFF1F5F9),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (showHomepageFootline) Color(0xFF16A34A) else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showHomepageFootline = !showHomepageFootline }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            if (showHomepageFootline) Color(0xFF16A34A) else Color(0xFF94A3B8),
                                            CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (showHomepageFootline) "Enabled" else "Disabled",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (showHomepageFootline) Color(0xFF16A34A) else Color(0xFF64748B)
                                )
                            }
                        }

                        Switch(
                            checked = showHomepageFootline,
                            onCheckedChange = { showHomepageFootline = it }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = homepageFootline,
                    onValueChange = { homepageFootline = it },
                    label = { Text("Homepage Footline") },
                    placeholder = { Text("e.g. Empowering Creators Worldwide") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = homepageFootSubtitle,
                    onValueChange = { homepageFootSubtitle = it },
                    label = { Text("Homepage Footline Subtitle") },
                    placeholder = { Text("e.g. Start your digital journey with proven courses and premium tools") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val toSave = buildCurrentSettings().copy(
                            homepageFootline = homepageFootline.trim(),
                            homepageFootSubtitle = homepageFootSubtitle.trim(),
                            showHomepageFootline = showHomepageFootline
                        )
                        viewModel.saveFullAppSettings(toSave)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Save Footline & Subtitle", fontWeight = FontWeight.Bold)
                }
            }
        }

        // CARD 6: HIGHLIGHTS & STORIES MANAGER (Single line Instagram / Facebook stories)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Highlights & Stories (${highlights.size})",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Text(
                            text = "Single-line story circles on homepage. Admin can add unlimited photo & video highlights.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    Button(
                        onClick = { viewModel.showAddHighlightDialog.value = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE1306C)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Story", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (highlights.isEmpty()) {
                    Text("No highlight stories added yet. Tap '+ Add Story' to add one.", fontSize = 12.sp, color = TextSecondary)
                } else {
                    highlights.forEach { hl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (hl.isVideo) Color(0xFF6C5CE7) else Color(0xFFE1306C)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (hl.isVideo) Icons.Default.PlayArrow else Icons.Default.Image,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = hl.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextMain)
                                    Text(
                                        text = "${if (hl.isVideo) "🎬 Video" else "📸 Photo"} • ${hl.viewsCount} views • ${hl.likesCount} likes",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                            IconButton(
                                onClick = { viewModel.deleteHighlight(hl.id) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // BOTTOM STICKY/ACCENT SAVE ALL BANNER
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ready to publish changes?",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Updates headline, courses, quiz & video live instantly",
                        fontSize = 11.sp,
                        color = Color(0xFFC7D2FE)
                    )
                }
                Button(
                    onClick = { saveAllSettings() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Save All Settings", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// 3. COURSES SECTION
@Composable
private fun CoursesSection(courses: List<Course>, viewModel: AppViewModel) {
    var courseSearch by remember { mutableStateOf("") }
    val filteredCourses = remember(courses, courseSearch) {
        if (courseSearch.isBlank()) courses
        else courses.filter {
            it.title.contains(courseSearch, ignoreCase = true) ||
            it.categoryName.contains(courseSearch, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "All Courses (${courses.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextMain)
            Button(
                onClick = { viewModel.showAddCourseDialog.value = true },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Course", fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (courses.size > 2) {
            OutlinedTextField(
                value = courseSearch,
                onValueChange = { courseSearch = it },
                placeholder = { Text("Search course by title or category...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                trailingIcon = {
                    if (courseSearch.isNotEmpty()) {
                        IconButton(onClick = { courseSearch = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )
        }

        if (filteredCourses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (courses.isEmpty()) "No courses created yet. Tap '+ Add Course' to publish one." else "No courses matching '$courseSearch'",
                    color = TextSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredCourses, key = { it.id }) { course ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = course.bannerUrl.ifEmpty { "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=1200&q=85" },
                                contentDescription = course.title,
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                // 1. Title
                                Text(
                                    text = course.title,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))

                                // 2. Category (uske niche category)
                                Text(
                                    text = course.categoryName.ifEmpty { "General" },
                                    fontSize = 12.sp,
                                    color = Color(0xFF6B7280),
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(3.dp))

                                // 3. Price / Type and uske aage % off (horizontally)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (course.isComingSoon) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFFFEF3C7)
                                        ) {
                                            Text(
                                                text = "COMING SOON",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFD97706),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else if (course.isFree || course.price <= 0.0) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(0xFFDCFCE7)
                                        ) {
                                            Text(
                                                text = "FREE COURSE",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF16A34A),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "₹${"%.0f".format(course.price)}",
                                            fontSize = 13.sp,
                                            color = BrandPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (course.effectiveDiscountPercent > 0) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFDCFCE7), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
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
                                Spacer(modifier = Modifier.height(6.dp))

                                // 4. Episode section (iske niche Episode section jisse episode add kar sake)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AssistChip(
                                        onClick = { viewModel.selectedCourseForEpisodes.value = course },
                                        label = { Text("Episode (${course.episodes.size}) +", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                        leadingIcon = { Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                        colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFFECEBFF), labelColor = BrandPrimary)
                                    )
                                }
                            }
                            IconButton(onClick = { viewModel.editingCourse.value = course }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Course", tint = BrandPrimary)
                            }
                            IconButton(onClick = { viewModel.deleteCourse(course.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AccentCoral)
                            }
                        }
                    }
                }
            }
        }
    }
}

// 4. CATEGORIES SECTION (COURSES & APPS MANUAL CATEGORIES)
@Composable
private fun CategoriesSection(categories: List<com.example.data.model.Category>, viewModel: AppViewModel) {
    var newCatName by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("COURSE") } // "COURSE" or "APP"
    var filterTab by remember { mutableStateOf("ALL") } // "ALL", "COURSE", "APP"

    val filteredList = remember(categories, filterTab) {
        when (filterTab) {
            "COURSE" -> categories.filter { it.type.equals("COURSE", ignoreCase = true) || it.type.isEmpty() }
            "APP" -> categories.filter { it.type.equals("APP", ignoreCase = true) }
            else -> categories
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(text = "Create New Category", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextMain)
                Spacer(modifier = Modifier.height(10.dp))

                // Select Type: Course or App Category
                Text(text = "Choose Category Target:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedType == "COURSE") Color(0xFFEDE9FE) else Color(0xFFF3F4F6),
                        border = androidx.compose.foundation.BorderStroke(
                            1.2.dp,
                            if (selectedType == "COURSE") Color(0xFF7C3AED) else Color.Transparent
                        ),
                        modifier = Modifier.clickable { selectedType = "COURSE" }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("🎓 Course Category", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (selectedType == "COURSE") Color(0xFF7C3AED) else TextMain)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selectedType == "APP") Color(0xFFDCFCE7) else Color(0xFFF3F4F6),
                        border = androidx.compose.foundation.BorderStroke(
                            1.2.dp,
                            if (selectedType == "APP") Color(0xFF16A34A) else Color.Transparent
                        ),
                        modifier = Modifier.clickable { selectedType = "APP" }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("📱 App Category", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if (selectedType == "APP") Color(0xFF16A34A) else TextMain)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newCatName,
                        onValueChange = { newCatName = it },
                        placeholder = {
                            Text(if (selectedType == "COURSE") "e.g. Editing, YouTube, Monetization" else "e.g. Video Tools, Photo, Utilities")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newCatName.isNotBlank()) {
                                val typeToAdd = selectedType.trim().uppercase().ifEmpty { "COURSE" }
                                viewModel.addCategory(newCatName.trim(), typeToAdd)
                                if (filterTab != "ALL" && filterTab != typeToAdd) {
                                    filterTab = typeToAdd
                                }
                                newCatName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Add")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Header with filter pills (All, Courses, Apps)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Categories (${filteredList.size})", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ALL" to "All", "COURSE" to "Courses", "APP" to "Apps").forEach { (typeKey, label) ->
                    val isSel = filterTab == typeKey
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSel) BrandPrimary else Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) BrandPrimary else Color(0xFFE2E8F0)),
                        modifier = Modifier.clickable { filterTab = typeKey }
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) Color.White else TextMain,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(filteredList, key = { index, cat -> "${cat.id}_${cat.type}_${cat.name}_$index" }) { _, cat ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (cat.type == "APP") Color(0xFFDCFCE7) else Color(0xFFEDE9FE),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (cat.type == "APP") "📱 APP" else "🎓 COURSE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (cat.type == "APP") Color(0xFF16A34A) else Color(0xFF6D28D9)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = cat.name, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                        IconButton(onClick = { viewModel.deleteCategory(cat.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AccentCoral)
                        }
                    }
                }
            }
        }
    }
}

// 5. BANNERS / PROMOTIONS SECTION
@Composable
private fun BannersSection(promotions: List<com.example.data.model.Promotion>, viewModel: AppViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Home Banner Slides (${promotions.size})", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Button(
                onClick = { viewModel.showAddPromoDialog.value = true },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Banner")
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(promotions, key = { it.id }) { promo ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = promo.img,
                            contentDescription = "Banner",
                            modifier = Modifier
                                .size(90.dp, 60.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = promo.link.ifEmpty { "No action link" },
                                fontSize = 12.sp,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { viewModel.deletePromotion(promo.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = AccentCoral)
                        }
                    }
                }
            }
        }
    }
}

// 6. LIVE STREAM SECTION
@Composable
private fun LiveStreamSection(live: com.example.data.model.LiveSession, viewModel: AppViewModel) {
    var desc by remember(live) { mutableStateOf(live.description) }
    var link by remember(live) { mutableStateOf(live.link) }
    var priceStr by remember(live) { mutableStateOf(if (live.price > 0) live.price.toString() else "0") }
    var isLiveNow by remember(live) { mutableStateOf(live.isLive) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Live Broadcast Controls", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isLiveNow) "LIVE NOW" else "OFFLINE",
                            fontWeight = FontWeight.Bold,
                            color = if (isLiveNow) AccentCoral else TextSecondary,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = isLiveNow,
                            onCheckedChange = { isLiveNow = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = AccentCoral, checkedTrackColor = Color(0xFFFFCDD2))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Session Title / Topic") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it },
                    label = { Text("Meeting Link (Google Meet / Zoom / YouTube)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = priceStr,
                    onValueChange = { priceStr = it },
                    label = { Text("Price (₹0 for Free)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val p = priceStr.toDoubleOrNull() ?: 0.0
                        viewModel.updateLiveSession(desc, link, p, if (isLiveNow) "ON" else "OFF")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Update Live Broadcast", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 7. PAYMENTS SECTION
@Composable
private fun PaymentsSection(payments: List<PaymentRecord>, viewModel: AppViewModel) {
    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Payment Verifications (${payments.size})", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(14.dp))

        if (payments.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No payment submissions yet.", color = TextSecondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(payments, key = { it.id }) { pay ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = pay.courseTitle, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(text = pay.userEmail, fontSize = 12.sp, color = TextSecondary)
                                }
                                Box(
                                    modifier = Modifier
                                        .background(
                                            when (pay.status) {
                                                "APPROVED" -> Color(0xFFE8F5E9)
                                                "REJECTED" -> Color(0xFFFFEBEE)
                                                else -> Color(0xFFFFF8E1)
                                            },
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = pay.status,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = when (pay.status) {
                                            "APPROVED" -> AccentSuccess
                                            "REJECTED" -> AccentCoral
                                            else -> Color(0xFFF57F17)
                                        }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Amount: ₹${"%.0f".format(pay.amount)}",
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary,
                                fontSize = 15.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // UTR / UPI Transaction ID Card
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F0FF)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "UTR / UPI TRANSACTION ID",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandDeepIndigo,
                                            letterSpacing = 0.5.sp
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = pay.utrNumber.ifEmpty { "Not Provided" },
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandPrimary
                                        )
                                    }
                                    if (pay.utrNumber.isNotEmpty()) {
                                        IconButton(onClick = {
                                            clipboardManager.setText(AnnotatedString(pay.utrNumber))
                                            viewModel.showToast("UTR Copied to clipboard")
                                        }) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy UTR", tint = BrandPrimary)
                                        }
                                    }
                                }
                            }

                            // If legacy screenshot image URL exists
                            if (pay.screenshot.startsWith("http://") || pay.screenshot.startsWith("https://")) {
                                Spacer(modifier = Modifier.height(8.dp))
                                AsyncImage(
                                    model = pay.screenshot,
                                    contentDescription = "Payment Screenshot",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            viewModel.previewScreenshotUrl.value = pay.screenshot
                                        },
                                    contentScale = ContentScale.Crop
                                )
                            }

                            if (pay.status == "PENDING") {
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewModel.processPayment(pay.id, pay.userId, pay.courseId, approve = true)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Approve Access", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            viewModel.processPayment(pay.id, pay.userId, pay.courseId, approve = false)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Reject", color = AccentCoral, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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

// 8. PUSH NOTIFY SECTION
@Composable
private fun PushNotifySection(viewModel: AppViewModel) {
    var targetType by remember { mutableStateOf("ALL") }
    var targetEmail by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Send Alert & Notifications", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(16.dp))

                // Audience selector
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (targetType == "ALL") BrandPrimary else Color(0xFFF0F4F8))
                            .clickable { targetType = "ALL" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "All Users",
                            fontWeight = FontWeight.Bold,
                            color = if (targetType == "ALL") Color.White else TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (targetType == "SINGLE") BrandPrimary else Color(0xFFF0F4F8))
                            .clickable { targetType = "SINGLE" }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Single User",
                            fontWeight = FontWeight.Bold,
                            color = if (targetType == "SINGLE") Color.White else TextSecondary
                        )
                    }
                }

                if (targetType == "SINGLE") {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = targetEmail,
                        onValueChange = { targetEmail = it },
                        label = { Text("Target User Email") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Notification Message") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it },
                    label = { Text("Action Link (Optional)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        viewModel.sendNotification(targetType, targetEmail, message, link)
                        message = ""
                        link = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Send Notification", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 9. PAYMENT SETTINGS SECTION
@Composable
private fun PaymentSettingsSection(settings: com.example.data.model.AdminSettings, viewModel: AppViewModel) {
    var upi by remember(settings) { mutableStateOf(settings.upi) }
    var qr by remember(settings) { mutableStateOf(settings.qr) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(text = "Payment Methods & QR", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = upi,
                    onValueChange = { upi = it },
                    label = { Text("UPI ID (e.g. name@bank)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = qr,
                    onValueChange = { qr = it },
                    label = { Text("QR Code Image URL") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (qr.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(text = "QR Preview:", fontSize = 12.sp, color = TextSecondary)
                    AsyncImage(
                        model = qr,
                        contentDescription = "QR Preview",
                        modifier = Modifier
                            .size(140.dp)
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        viewModel.updateAdminSettings(upi, qr)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Save Payment Info", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // SUPABASE BACKEND CONFIGURATION & LIVE SYNC CARD
        val context = androidx.compose.ui.platform.LocalContext.current
        val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
        val isConnected by viewModel.isSupabaseConnected.collectAsState()
        val syncStatus by viewModel.supabaseSyncStatus.collectAsState()

        var supabaseUrlInput by remember {
            mutableStateOf(com.example.data.supabase.SupabaseConfig.getSupabaseUrl(context))
        }
        var supabaseKeyInput by remember {
            mutableStateOf(com.example.data.supabase.SupabaseConfig.getAnonKey(context))
        }
        var connectionTestMsg by remember { mutableStateOf<String?>(null) }
        var isTestingConnection by remember { mutableStateOf(false) }
        var showSqlDialog by remember { mutableStateOf(false) }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "⚡ Supabase Backend Connection", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(text = "Firebase Disconnected • Live Supabase Powered", fontSize = 12.sp, color = TextSecondary)
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                if (isConnected) Color(0xFF2E7D32).copy(alpha = 0.2f) else Color(0xFFE65100).copy(alpha = 0.2f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isConnected) "ONLINE" else "SYNCING",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isConnected) Color(0xFF4CAF50) else Color(0xFFFF9800)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(text = "Status: $syncStatus", fontSize = 12.sp, color = BrandPrimary)

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = supabaseUrlInput,
                    onValueChange = { supabaseUrlInput = it },
                    label = { Text("Supabase Project URL (e.g. https://xyz.supabase.co)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = supabaseKeyInput,
                    onValueChange = { supabaseKeyInput = it },
                    label = { Text("Supabase Public Anon Key") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (connectionTestMsg != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = connectionTestMsg ?: "",
                        fontSize = 12.sp,
                        color = if (connectionTestMsg?.contains("Connected", ignoreCase = true) == true) Color(0xFF4CAF50) else Color(0xFFFF5252),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            isTestingConnection = true
                            connectionTestMsg = "Testing live connection..."
                            viewModel.testSupabaseConnection { ok, msg ->
                                isTestingConnection = false
                                connectionTestMsg = if (ok) "✅ $msg" else "❌ $msg"
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text(if (isTestingConnection) "Testing..." else "Test Connection", fontSize = 13.sp)
                    }

                    Button(
                        onClick = {
                            viewModel.saveCustomSupabaseConfig(supabaseUrlInput, supabaseKeyInput)
                            connectionTestMsg = "Configuration saved! Reconnecting..."
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(46.dp)
                    ) {
                        Text("Save & Reconnect", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { viewModel.syncAllToSupabaseNow() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text("⚡ Push All Catalog to Supabase Now", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { showSqlDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp)
                ) {
                    Text("📋 View / Copy Supabase SQL Schema Script", fontSize = 12.sp)
                }
            }
        }

        if (showSqlDialog) {
            AlertDialog(
                onDismissRequest = { showSqlDialog = false },
                title = { Text("Supabase SQL Schema Script", fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            text = "Copy and run this script in your Supabase SQL Editor to automatically create all tables and policies:",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = com.example.data.supabase.SupabaseConfig.SQL_SCHEMA_SCRIPT,
                                fontSize = 10.sp,
                                color = Color(0xFF81C784),
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(com.example.data.supabase.SupabaseConfig.SQL_SCHEMA_SCRIPT))
                            viewModel.showToast("SQL Script copied to clipboard!")
                            showSqlDialog = false
                        }
                    ) {
                        Text("Copy SQL Script")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSqlDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}

// MODAL DIALOGS

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddCourseDialog(
    categories: List<com.example.data.model.Category>,
    onDismiss: () -> Unit,
    onSave: (Course, Boolean) -> Unit
) {
    var notifyUsers by remember { mutableStateOf(true) }
    var title by remember { mutableStateOf("") }
    val courseCats = remember(categories) {
        categories.filter { it.type.equals("COURSE", ignoreCase = true) || it.type.isEmpty() }
    }
    var selectedCatId by remember { mutableStateOf(courseCats.firstOrNull()?.id ?: "") }
    var selectedCatName by remember { mutableStateOf(courseCats.firstOrNull()?.name ?: "General") }
    var priceStr by remember { mutableStateOf("499") }
    var originalPriceStr by remember { mutableStateOf("999") }
    var discountPercentStr by remember { mutableStateOf("50") }
    var description by remember { mutableStateOf("") }
    var bannerUrl by remember { mutableStateOf("") }
    var videoUrl by remember { mutableStateOf("") }
    var notesUrl by remember { mutableStateOf("") }
    var qrUrl by remember { mutableStateOf("") }
    var upiId by remember { mutableStateOf("") }
    var coupon20 by remember { mutableStateOf("") }
    var coupon50 by remember { mutableStateOf("") }
    var coupon100 by remember { mutableStateOf("") }
    var coupon20Qr by remember { mutableStateOf("") }
    var coupon50Qr by remember { mutableStateOf("") }
    var coupon100Qr by remember { mutableStateOf("") }
    var courseType by remember { mutableStateOf("Paid") } // "Free", "Paid", "Coming Soon"
    var isComingSoon by remember { mutableStateOf(false) }
    var expandedCat by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Course", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Course Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text("Course Type & Pricing *", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextMain)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // 1. Free
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (courseType == "Free") Color(0xFF10B981) else Color(0xFFF1F5F9),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                courseType = "Free"
                                isComingSoon = false
                                priceStr = "0"
                                originalPriceStr = "0"
                                discountPercentStr = "0"
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (courseType == "Free") Color.White else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Free",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (courseType == "Free") Color.White else TextMain
                            )
                        }
                    }

                    // 2. Paid
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (courseType == "Paid") Color(0xFF6C63FF) else Color(0xFFF1F5F9),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                courseType = "Paid"
                                isComingSoon = false
                                if (priceStr == "0" || priceStr.isEmpty()) priceStr = "499"
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                tint = if (courseType == "Paid") Color.White else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Paid",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (courseType == "Paid") Color.White else TextMain
                            )
                        }
                    }

                    // 3. Coming Soon
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (courseType == "Coming Soon") Color(0xFFF59E0B) else Color(0xFFF1F5F9),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                courseType = "Coming Soon"
                                isComingSoon = true
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = if (courseType == "Coming Soon") Color.White else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Coming Soon",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (courseType == "Coming Soon") Color.White else TextMain
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                // Category selector
                ExposedDropdownMenuBox(
                    expanded = expandedCat,
                    onExpandedChange = { expandedCat = !expandedCat }
                ) {
                    OutlinedTextField(
                        value = selectedCatName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCat) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCat,
                        onDismissRequest = { expandedCat = false }
                    ) {
                        courseCats.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCatId = cat.id
                                    selectedCatName = cat.name
                                    expandedCat = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { input ->
                            priceStr = input.filter { ch -> ch.isDigit() }
                            val p = priceStr.toDoubleOrNull() ?: 0.0
                            val d = discountPercentStr.toIntOrNull() ?: 0
                            if (p > 0 && d in 1..95) {
                                originalPriceStr = kotlin.math.round((p / (1.0 - (d / 100.0)))).toInt().toString()
                            }
                        },
                        label = { Text("Selling Price (₹) *") },
                        placeholder = { Text("e.g. 499") },
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = discountPercentStr,
                        onValueChange = { input ->
                            discountPercentStr = input.filter { ch -> ch.isDigit() }.take(2)
                            val p = priceStr.toDoubleOrNull() ?: 0.0
                            val d = discountPercentStr.toIntOrNull() ?: 0
                            if (p > 0 && d in 1..95) {
                                originalPriceStr = kotlin.math.round((p / (1.0 - (d / 100.0)))).toInt().toString()
                            }
                        },
                        label = { Text("% Off (Discount)") },
                        placeholder = { Text("e.g. 50") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = originalPriceStr,
                    onValueChange = { input ->
                        originalPriceStr = input.filter { ch -> ch.isDigit() }
                        val orig = originalPriceStr.toDoubleOrNull() ?: 0.0
                        val p = priceStr.toDoubleOrNull() ?: 0.0
                        if (orig > p && orig > 0) {
                            discountPercentStr = kotlin.math.round((((orig - p) / orig) * 100)).toInt().toString()
                        }
                    },
                    label = { Text("Original Price / MRP (₹)") },
                    placeholder = { Text("e.g. 999") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Realtime Discount Preview Card
                val addSellingPriceNum = priceStr.toDoubleOrNull() ?: 0.0
                val addDiscNum = discountPercentStr.toIntOrNull() ?: 0
                val addOrigNum = originalPriceStr.toDoubleOrNull() ?: 0.0
                if (addSellingPriceNum > 0.0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF0FDF4),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Student will see:", fontSize = 11.sp, color = Color(0xFF166534))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("₹${addSellingPriceNum.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF14532D))
                                    if (addOrigNum > addSellingPriceNum) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "₹${addOrigNum.toInt()}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280),
                                            style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                        )
                                    }
                                }
                            }
                            if (addDiscNum > 0) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF22C55E), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text("$addDiscNum% OFF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = bannerUrl,
                    onValueChange = { bannerUrl = it },
                    label = { Text("Cover Image URL") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("Course Video / Ep. 1 Link (YouTube or MP4)") },
                    placeholder = { Text("Plays directly inside app without external redirect") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "💡 You can add unlimited episodes (Episode 1 to 10+) to this course anytime from the Episodes button.",
                    fontSize = 11.sp,
                    color = BrandPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notesUrl,
                    onValueChange = { notesUrl = it },
                    label = { Text("Notes Link (PDF / Drive)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = qrUrl,
                    onValueChange = { qrUrl = it },
                    label = { Text("Course-Specific QR Code URL (Optional)") },
                    placeholder = { Text("Leave empty to use global QR") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("Course-Specific UPI ID (Optional)") },
                    placeholder = { Text("Leave empty to use global UPI") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("🎟️ Discount Coupon Codes (Optional)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BrandPrimary)
                Text("Create 3 specific coupons: 20% off, 50% off, and 100% free unlock", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = coupon20,
                    onValueChange = { coupon20 = it.trim().uppercase() },
                    label = { Text("20% Off Coupon Code") },
                    placeholder = { Text("e.g. SAVE20") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = coupon20Qr,
                    onValueChange = { coupon20Qr = it.trim() },
                    label = { Text("20% Off Dedicated QR Code URL (Optional)") },
                    placeholder = { Text("https://.../qr20.jpg") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = coupon50,
                    onValueChange = { coupon50 = it.trim().uppercase() },
                    label = { Text("50% Off Coupon Code") },
                    placeholder = { Text("e.g. HALF50") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = coupon50Qr,
                    onValueChange = { coupon50Qr = it.trim() },
                    label = { Text("50% Off Dedicated QR Code URL (Optional)") },
                    placeholder = { Text("https://.../qr50.jpg") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = coupon100,
                    onValueChange = { coupon100 = it.trim().uppercase() },
                    label = { Text("100% Free Unlock Coupon Code") },
                    placeholder = { Text("e.g. FREE100") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = coupon100Qr,
                    onValueChange = { coupon100Qr = it.trim() },
                    label = { Text("100% Free / Special QR Code URL (Optional)") },
                    placeholder = { Text("https://.../qr100.jpg") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF1F5F9))
                        .clickable { notifyUsers = !notifyUsers }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Notify All Users", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextMain)
                            Text("Send push notification to all users about this course", fontSize = 11.sp, color = TextSecondary)
                        }
                    }
                    Switch(checked = notifyUsers, onCheckedChange = { notifyUsers = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = if (courseType == "Free") 0.0 else (priceStr.toDoubleOrNull() ?: if (courseType == "Paid") 99.0 else 0.0)
                    val origVal = if (courseType == "Free") 0.0 else (originalPriceStr.toDoubleOrNull() ?: 0.0)
                    val discVal = if (courseType == "Free") 0 else (discountPercentStr.toIntOrNull() ?: 0)
                    val finalComingSoon = (courseType == "Coming Soon")
                    onSave(
                        Course(
                            title = title,
                            categoryId = selectedCatId,
                            categoryName = selectedCatName,
                            description = description,
                            price = p,
                            originalPrice = origVal,
                            discountPercent = discVal,
                            bannerUrl = bannerUrl,
                            videoUrl = videoUrl,
                            notesUrl = notesUrl,
                            qrUrl = qrUrl.trim(),
                            upiId = upiId.trim(),
                            coupon20 = coupon20.trim().uppercase(),
                            coupon50 = coupon50.trim().uppercase(),
                            coupon100 = coupon100.trim().uppercase(),
                            coupon20Qr = coupon20Qr.trim(),
                            coupon50Qr = coupon50Qr.trim(),
                            coupon100Qr = coupon100Qr.trim(),
                            isComingSoon = finalComingSoon
                        ),
                        notifyUsers
                    )
                }
            ) {
                Text(if (courseType == "Coming Soon") "Publish (Coming Soon)" else if (courseType == "Free") "Publish Free Course" else "Publish Course")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddCategoryDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("COURSE") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Category", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Select Category Target:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (type == "COURSE") Color(0xFFEDE9FE) else Color(0xFFF3F4F6),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (type == "COURSE") Color(0xFF7C3AED) else Color.Transparent),
                        modifier = Modifier.clickable { type = "COURSE" }
                    ) {
                        Text(
                            "🎓 Course Category",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (type == "COURSE") Color(0xFF7C3AED) else TextMain,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (type == "APP") Color(0xFFDCFCE7) else Color(0xFFF3F4F6),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (type == "APP") Color(0xFF16A34A) else Color.Transparent),
                        modifier = Modifier.clickable { type = "APP" }
                    ) {
                        Text(
                            "📱 App Category",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (type == "APP") Color(0xFF16A34A) else TextMain,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category Name") },
                    placeholder = { Text(if (type == "COURSE") "e.g. Editing, YouTube" else "e.g. Photo, Tools") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onSave(name.trim(), type)
                    onDismiss()
                }
            }) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddPromoDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var img by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Promotional Banner", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = img,
                    onValueChange = { img = it },
                    label = { Text("Image URL") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it },
                    label = { Text("Action Tap Link (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(img, link) }) { Text("Add Banner") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddHighlightDialog(
    onDismiss: () -> Unit,
    onSave: (com.example.data.model.HighlightItem) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var mediaUrl by remember { mutableStateOf("") }
    var thumbnailUrl by remember { mutableStateOf("") }
    var isVideo by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Highlight / Story", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Add photos or videos to show in the single-line highlight section like Facebook / Instagram stories.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("Media Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextMain)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (!isVideo) Color(0xFFE1306C) else Color(0xFFF1F5F9),
                        modifier = Modifier.weight(1f).clickable { isVideo = false }
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("📸 Photo Story", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (!isVideo) Color.White else TextMain)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isVideo) Color(0xFF6C5CE7) else Color(0xFFF1F5F9),
                        modifier = Modifier.weight(1f).clickable { isVideo = true }
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text("🎬 Video Reel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isVideo) Color.White else TextMain)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Highlight Title *") },
                    placeholder = { Text("e.g. Viral Hook Strategy 🚀") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = mediaUrl,
                    onValueChange = { mediaUrl = it },
                    label = { Text(if (isVideo) "Video URL (Direct MP4 / YouTube) *" else "Photo Image URL *") },
                    placeholder = { Text(if (isVideo) "https://...video.mp4" else "https://...image.jpg") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = thumbnailUrl,
                    onValueChange = { thumbnailUrl = it },
                    label = { Text("Thumbnail Cover URL (Optional)") },
                    placeholder = { Text("Leave empty to use media URL") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && mediaUrl.isNotBlank()) {
                        val thumb = if (thumbnailUrl.isNotBlank()) thumbnailUrl.trim() else mediaUrl.trim()
                        onSave(
                            com.example.data.model.HighlightItem(
                                title = title.trim(),
                                mediaUrl = mediaUrl.trim(),
                                thumbnailUrl = thumb,
                                isVideo = isVideo,
                                viewsCount = 0L,
                                likesCount = 0L,
                                timestamp = System.currentTimeMillis()
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary)
            ) {
                Text("Add Highlight")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// 8. MANAGE ADMINS SECTION
@Composable
private fun ManageAdminsSection(
    adminEmails: List<com.example.data.model.AdminRoleRecord>,
    viewModel: AppViewModel
) {
    var newAdminEmail by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Add Admin Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SupervisorAccount, contentDescription = null, tint = BrandPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Grant Admin Access",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                }

                Text(
                    text = "Add email IDs that should have administrator rights to manage courses, live streams, and verify payments.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                OutlinedTextField(
                    value = newAdminEmail,
                    onValueChange = { newAdminEmail = it },
                    label = { Text("Admin Email Address") },
                    placeholder = { Text("e.g. partner@gmail.com") },
                    leadingIcon = { Icon(Icons.Default.People, contentDescription = null, tint = BrandPrimary) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        if (newAdminEmail.isNotBlank()) {
                            viewModel.addAdminRole(newAdminEmail.trim())
                            newAdminEmail = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Make Admin", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Active Administrators (${adminEmails.size})",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = TextMain
        )

        Spacer(modifier = Modifier.height(10.dp))

        adminEmails.forEach { admin ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = admin.email,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextMain
                            )
                            if (admin.isPrimary) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFE8F5E9), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("Super Admin", color = AccentSuccess, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = if (admin.isPrimary) "Primary Owner" else "Full Admin Access",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    if (!admin.isPrimary) {
                        IconButton(
                            onClick = { viewModel.removeAdminRole(admin.email) }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Revoke Admin", tint = AccentCoral)
                        }
                    }
                }
            }
        }
    }
}

// 9. EPISODES MANAGEMENT DIALOG
@Composable
private fun EpisodesManagementDialog(
    course: Course,
    onDismiss: () -> Unit,
    onAddEpisode: (com.example.data.model.CourseEpisode) -> Unit,
    onEditEpisode: (com.example.data.model.CourseEpisode) -> Unit,
    onDeleteEpisode: (String) -> Unit
) {
    var episodeTitle by remember { mutableStateOf("") }
    var episodeVideoUrl by remember { mutableStateOf("") }
    var episodeDuration by remember { mutableStateOf("") }
    var episodeNotesUrl by remember { mutableStateOf("") }
    var isFree by remember { mutableStateOf(false) }
    var showAddEpisodeForm by remember { mutableStateOf(false) }
    var episodeSearch by remember { mutableStateOf("") }

    val sortedEpisodes = remember(course.episodes) {
        course.episodes.sortedBy { it.episodeNumber }
    }
    val filteredEpisodes = remember(sortedEpisodes, episodeSearch) {
        if (episodeSearch.isBlank()) sortedEpisodes
        else sortedEpisodes.filter {
            it.title.contains(episodeSearch, ignoreCase = true) ||
            it.episodeNumber.toString().contains(episodeSearch) ||
            "ep. ${it.episodeNumber}".contains(episodeSearch, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Manage Episodes", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(course.title, fontSize = 13.sp, color = BrandPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header with Add Episode Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Episodes (${course.episodes.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextMain
                    )
                    TextButton(onClick = { showAddEpisodeForm = !showAddEpisodeForm }) {
                        Icon(if (showAddEpisodeForm) Icons.Default.Close else Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showAddEpisodeForm) "Close Form" else "Add Episode", fontSize = 12.sp)
                    }
                }

                // Add Episode Form
                if (showAddEpisodeForm) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("New Episode Details", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextMain)
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = episodeTitle,
                                onValueChange = { episodeTitle = it },
                                label = { Text("Episode Title") },
                                placeholder = { Text("e.g. Episode ${course.episodes.size + 1}: Foundations") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = episodeVideoUrl,
                                onValueChange = { episodeVideoUrl = it },
                                label = { Text("Video Link (YouTube or Video URL)") },
                                placeholder = { Text("e.g. https://www.youtube.com/watch?v=...") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = episodeDuration,
                                    onValueChange = { episodeDuration = it },
                                    label = { Text("Duration") },
                                    placeholder = { Text("15:30") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedTextField(
                                    value = episodeNotesUrl,
                                    onValueChange = { episodeNotesUrl = it },
                                    label = { Text("Notes URL") },
                                    placeholder = { Text("PDF / Drive Link") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))

                            // Access Type Selector (Paid vs Free Preview)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isFree) Color(0xFFE8F5E9) else Color(0xFFF3F0FF))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isFree) "Free Preview Episode" else "Paid Episode (Course Purchase Required)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (isFree) Color(0xFF1B5E20) else BrandPrimary
                                    )
                                    Text(
                                        text = if (isFree) "Any student can watch without buying full course" else "Students must buy course to unlock",
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                }
                                Switch(
                                    checked = isFree,
                                    onCheckedChange = { isFree = it },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color(0xFF2E7D32),
                                        checkedTrackColor = Color(0xFFA5D6A7)
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (episodeTitle.isNotBlank()) {
                                        val newEp = com.example.data.model.CourseEpisode(
                                            id = "ep_" + java.util.UUID.randomUUID().toString().take(8),
                                            episodeNumber = course.episodes.size + 1,
                                            title = episodeTitle.trim(),
                                            description = "",
                                            videoUrl = episodeVideoUrl.trim(),
                                            duration = episodeDuration.trim(),
                                            notesUrl = episodeNotesUrl.trim(),
                                            isFree = isFree
                                        )
                                        onAddEpisode(newEp)
                                        episodeTitle = ""
                                        episodeVideoUrl = ""
                                        episodeDuration = ""
                                        episodeNotesUrl = ""
                                        isFree = false
                                        showAddEpisodeForm = false
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Publish Episode to Course", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Search Bar for Large Episode Lists (smooth filtering)
                if (course.episodes.size > 4 && !showAddEpisodeForm) {
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = episodeSearch,
                        onValueChange = { episodeSearch = it },
                        placeholder = { Text("Search episode (e.g. 10 or Title)...", fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp)) },
                        trailingIcon = {
                            if (episodeSearch.isNotEmpty()) {
                                IconButton(onClick = { episodeSearch = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // List of Current Episodes - Virtualized LazyColumn with Keys for Zero-Lag Performance
                if (course.episodes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No episodes added yet. Tap '+ Add Episode' above.", color = TextSecondary, fontSize = 12.sp)
                    }
                } else if (filteredEpisodes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No episodes found matching '$episodeSearch'", color = TextSecondary, fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = if (showAddEpisodeForm) 220.dp else 400.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredEpisodes, key = { it.id }) { ep ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF0F0F0)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "Ep. ${ep.episodeNumber}: ${ep.title}",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(if (ep.isFree) Color(0xFFE8F5E9) else Color(0xFFEDE7F6), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = if (ep.isFree) "FREE" else "PAID",
                                                    color = if (ep.isFree) Color(0xFF2E7D32) else BrandPrimary,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (ep.duration.isNotEmpty()) "Duration: ${ep.duration}" else "Video attached",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(onClick = { onEditEpisode(ep) }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit Episode", tint = BrandPrimary, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteEpisode(ep.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete Episode", tint = AccentCoral, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )
}

// 10. EDIT COURSE DIALOG
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditCourseDialog(
    course: Course,
    categories: List<com.example.data.model.Category>,
    onDismiss: () -> Unit,
    onSave: (Course, Boolean) -> Unit
) {
    var notifyUsers by remember { mutableStateOf(false) }
    val courseCats = remember(categories) {
        categories.filter { it.type.equals("COURSE", ignoreCase = true) || it.type.isEmpty() }
    }
    var title by remember(course) { mutableStateOf(course.title) }
    var selectedCatId by remember(course) { mutableStateOf(course.categoryId.ifEmpty { courseCats.firstOrNull()?.id ?: "" }) }
    var selectedCatName by remember(course) { mutableStateOf(course.categoryName.ifEmpty { courseCats.firstOrNull()?.name ?: "General" }) }
    var priceStr by remember(course) { mutableStateOf(if (course.price > 0) course.price.toInt().toString() else "0") }
    var discountPercentStr by remember(course) {
        mutableStateOf(
            if (course.discountPercent > 0) course.discountPercent.toString()
            else if (course.effectiveDiscountPercent > 0) course.effectiveDiscountPercent.toString()
            else ""
        )
    }
    var originalPriceStr by remember(course) {
        mutableStateOf(
            if (course.originalPrice > 0) course.originalPrice.toInt().toString()
            else if (course.effectiveOriginalPrice > course.price) course.effectiveOriginalPrice.toInt().toString()
            else ""
        )
    }
    var description by remember(course) { mutableStateOf(course.description) }
    var bannerUrl by remember(course) { mutableStateOf(course.bannerUrl) }
    var videoUrl by remember(course) { mutableStateOf(course.videoUrl) }
    var notesUrl by remember(course) { mutableStateOf(course.notesUrl) }
    var qrUrl by remember(course) { mutableStateOf(course.qrUrl) }
    var upiId by remember(course) { mutableStateOf(course.upiId) }
    var coupon20 by remember(course) { mutableStateOf(course.coupon20) }
    var coupon50 by remember(course) { mutableStateOf(course.coupon50) }
    var coupon100 by remember(course) { mutableStateOf(course.coupon100) }
    var coupon20Qr by remember(course) { mutableStateOf(course.coupon20Qr) }
    var coupon50Qr by remember(course) { mutableStateOf(course.coupon50Qr) }
    var coupon100Qr by remember(course) { mutableStateOf(course.coupon100Qr) }
    val initialType = when {
        course.isComingSoon -> "Coming Soon"
        course.price <= 0.0 -> "Free"
        else -> "Paid"
    }
    var courseType by remember(course) { mutableStateOf(initialType) }
    var isComingSoon by remember(course) { mutableStateOf(course.isComingSoon) }
    var expandedCat by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Course Details", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Course Title") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text("Course Type & Pricing *", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextMain)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // 1. Free
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (courseType == "Free") Color(0xFF10B981) else Color(0xFFF1F5F9),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                courseType = "Free"
                                isComingSoon = false
                                priceStr = "0"
                                originalPriceStr = "0"
                                discountPercentStr = "0"
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = if (courseType == "Free") Color.White else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Free",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (courseType == "Free") Color.White else TextMain
                            )
                        }
                    }

                    // 2. Paid
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (courseType == "Paid") Color(0xFF6C63FF) else Color(0xFFF1F5F9),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                courseType = "Paid"
                                isComingSoon = false
                                if (priceStr == "0" || priceStr.isEmpty()) priceStr = if (course.price > 0.0) course.price.toInt().toString() else "499"
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                tint = if (courseType == "Paid") Color.White else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Paid",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (courseType == "Paid") Color.White else TextMain
                            )
                        }
                    }

                    // 3. Coming Soon
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (courseType == "Coming Soon") Color(0xFFF59E0B) else Color(0xFFF1F5F9),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                courseType = "Coming Soon"
                                isComingSoon = true
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 9.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = if (courseType == "Coming Soon") Color.White else Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Coming Soon",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (courseType == "Coming Soon") Color.White else TextMain
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                ExposedDropdownMenuBox(
                    expanded = expandedCat,
                    onExpandedChange = { expandedCat = !expandedCat }
                ) {
                    OutlinedTextField(
                        value = selectedCatName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCat) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCat,
                        onDismissRequest = { expandedCat = false }
                    ) {
                        courseCats.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.name) },
                                onClick = {
                                    selectedCatId = cat.id
                                    selectedCatName = cat.name
                                    expandedCat = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceStr,
                        onValueChange = { input ->
                            priceStr = input.filter { ch -> ch.isDigit() }
                            val p = priceStr.toDoubleOrNull() ?: 0.0
                            val d = discountPercentStr.toIntOrNull() ?: 0
                            if (p > 0 && d in 1..95) {
                                originalPriceStr = kotlin.math.round((p / (1.0 - (d / 100.0)))).toInt().toString()
                            }
                        },
                        label = { Text("Selling Price (₹) *") },
                        placeholder = { Text("e.g. 499") },
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = discountPercentStr,
                        onValueChange = { input ->
                            discountPercentStr = input.filter { ch -> ch.isDigit() }.take(2)
                            val p = priceStr.toDoubleOrNull() ?: 0.0
                            val d = discountPercentStr.toIntOrNull() ?: 0
                            if (p > 0 && d in 1..95) {
                                originalPriceStr = kotlin.math.round((p / (1.0 - (d / 100.0)))).toInt().toString()
                            }
                        },
                        label = { Text("% Off (Discount)") },
                        placeholder = { Text("e.g. 50") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = originalPriceStr,
                    onValueChange = { input ->
                        originalPriceStr = input.filter { ch -> ch.isDigit() }
                        val orig = originalPriceStr.toDoubleOrNull() ?: 0.0
                        val p = priceStr.toDoubleOrNull() ?: 0.0
                        if (orig > p && orig > 0) {
                            discountPercentStr = kotlin.math.round((((orig - p) / orig) * 100)).toInt().toString()
                        }
                    },
                    label = { Text("Original Price / MRP (₹)") },
                    placeholder = { Text("e.g. 999") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Realtime Discount Preview Card
                val editSellingPriceNum = priceStr.toDoubleOrNull() ?: 0.0
                val editDiscNum = discountPercentStr.toIntOrNull() ?: 0
                val editOrigNum = originalPriceStr.toDoubleOrNull() ?: 0.0
                if (editSellingPriceNum > 0.0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF0FDF4),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Student will see:", fontSize = 11.sp, color = Color(0xFF166534))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("₹${editSellingPriceNum.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF14532D))
                                    if (editOrigNum > editSellingPriceNum) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "₹${editOrigNum.toInt()}",
                                            fontSize = 12.sp,
                                            color = Color(0xFF6B7280),
                                            style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                        )
                                    }
                                }
                            }
                            if (editDiscNum > 0) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFF22C55E), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text("$editDiscNum% OFF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = bannerUrl,
                    onValueChange = { bannerUrl = it },
                    label = { Text("Cover Image URL") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    label = { Text("Course Video / Intro URL") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notesUrl,
                    onValueChange = { notesUrl = it },
                    label = { Text("Notes Link (PDF / Drive)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = qrUrl,
                    onValueChange = { qrUrl = it },
                    label = { Text("Course QR Code URL (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = upiId,
                    onValueChange = { upiId = it },
                    label = { Text("Course UPI ID (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("🎟️ Discount Coupon Codes (Optional)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BrandPrimary)
                Text("Create 3 specific coupons: 20% off, 50% off, and 100% free unlock", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = coupon20,
                    onValueChange = { coupon20 = it.trim().uppercase() },
                    label = { Text("20% Off Coupon Code") },
                    placeholder = { Text("e.g. SAVE20") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = coupon20Qr,
                    onValueChange = { coupon20Qr = it.trim() },
                    label = { Text("20% Off Dedicated QR Code URL (Optional)") },
                    placeholder = { Text("https://.../qr20.jpg") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = coupon50,
                    onValueChange = { coupon50 = it.trim().uppercase() },
                    label = { Text("50% Off Coupon Code") },
                    placeholder = { Text("e.g. HALF50") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = coupon50Qr,
                    onValueChange = { coupon50Qr = it.trim() },
                    label = { Text("50% Off Dedicated QR Code URL (Optional)") },
                    placeholder = { Text("https://.../qr50.jpg") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = coupon100,
                    onValueChange = { coupon100 = it.trim().uppercase() },
                    label = { Text("100% Free Unlock Coupon Code") },
                    placeholder = { Text("e.g. FREE100") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = coupon100Qr,
                    onValueChange = { coupon100Qr = it.trim() },
                    label = { Text("100% Free / Special QR Code URL (Optional)") },
                    placeholder = { Text("https://.../qr100.jpg") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF1F5F9))
                        .clickable { notifyUsers = !notifyUsers }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Notify All Users", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextMain)
                            Text("Send push notification to all users about this update", fontSize = 11.sp, color = TextSecondary)
                        }
                    }
                    Switch(checked = notifyUsers, onCheckedChange = { notifyUsers = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = if (courseType == "Free") 0.0 else (priceStr.toDoubleOrNull() ?: if (courseType == "Paid") (if (course.price > 0.0) course.price else 99.0) else 0.0)
                    val origVal = if (courseType == "Free") 0.0 else (originalPriceStr.toDoubleOrNull() ?: 0.0)
                    val discVal = if (courseType == "Free") 0 else (discountPercentStr.toIntOrNull() ?: 0)
                    val finalComingSoon = (courseType == "Coming Soon")
                    onSave(
                        course.copy(
                            title = title.trim(),
                            categoryId = selectedCatId,
                            categoryName = selectedCatName,
                            description = description.trim(),
                            price = p,
                            originalPrice = origVal,
                            discountPercent = discVal,
                            bannerUrl = bannerUrl.trim(),
                            videoUrl = videoUrl.trim(),
                            notesUrl = notesUrl.trim(),
                            qrUrl = qrUrl.trim(),
                            upiId = upiId.trim(),
                            coupon20 = coupon20.trim().uppercase(),
                            coupon50 = coupon50.trim().uppercase(),
                            coupon100 = coupon100.trim().uppercase(),
                            coupon20Qr = coupon20Qr.trim(),
                            coupon50Qr = coupon50Qr.trim(),
                            coupon100Qr = coupon100Qr.trim(),
                            isComingSoon = finalComingSoon
                        ),
                        notifyUsers
                    )
                }
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// 11. EDIT EPISODE DIALOG
@Composable
private fun EditEpisodeDialog(
    episode: com.example.data.model.CourseEpisode,
    onDismiss: () -> Unit,
    onSave: (com.example.data.model.CourseEpisode) -> Unit
) {
    var episodeNumStr by remember(episode) { mutableStateOf(episode.episodeNumber.toString()) }
    var episodeTitle by remember(episode) { mutableStateOf(episode.title) }
    var episodeVideoUrl by remember(episode) { mutableStateOf(episode.videoUrl) }
    var episodeDuration by remember(episode) { mutableStateOf(episode.duration) }
    var episodeNotesUrl by remember(episode) { mutableStateOf(episode.notesUrl) }
    var isFree by remember(episode) { mutableStateOf(episode.isFree) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Episode", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = episodeNumStr,
                    onValueChange = { episodeNumStr = it },
                    label = { Text("Episode Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = episodeTitle,
                    onValueChange = { episodeTitle = it },
                    label = { Text("Episode Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = episodeVideoUrl,
                    onValueChange = { episodeVideoUrl = it },
                    label = { Text("Video Link (YouTube or MP4 URL)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = episodeDuration,
                        onValueChange = { episodeDuration = it },
                        label = { Text("Duration") },
                        placeholder = { Text("15:30") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = episodeNotesUrl,
                        onValueChange = { episodeNotesUrl = it },
                        label = { Text("Notes URL") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Free Preview vs Paid Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isFree) Color(0xFFE8F5E9) else Color(0xFFF3F0FF))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isFree) "Free Preview Episode" else "Paid Episode (Locked)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isFree) Color(0xFF1B5E20) else BrandPrimary
                        )
                        Text(
                            text = if (isFree) "Any student can watch without buying course" else "Students must purchase course to unlock",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = isFree,
                        onCheckedChange = { isFree = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF2E7D32),
                            checkedTrackColor = Color(0xFFA5D6A7)
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val num = episodeNumStr.toIntOrNull() ?: episode.episodeNumber
                    onSave(
                        episode.copy(
                            episodeNumber = num,
                            title = episodeTitle.trim(),
                            videoUrl = episodeVideoUrl.trim(),
                            duration = episodeDuration.trim(),
                            notesUrl = episodeNotesUrl.trim(),
                            isFree = isFree
                        )
                    )
                }
            ) {
                Text("Save Episode")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// -------------------------------------------------------------
// APPS MANAGEMENT SECTION
// -------------------------------------------------------------
@Composable
private fun AppsSection(
    apps: List<StoreApp>,
    availableCategories: List<com.example.data.model.Category> = emptyList(),
    viewModel: AppViewModel
) {
    var search by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf("ALL") }

    val categories = remember(apps, availableCategories) {
        val appTypeCats = availableCategories.filter { it.type.equals("APP", ignoreCase = true) }.map { it.name }
        (listOf("ALL") + appTypeCats + apps.map { it.category }).distinct().filter { it.isNotBlank() }
    }

    val filteredApps = remember(apps, search, selectedCat) {
        apps.filter { app ->
            val matchCat = selectedCat == "ALL" || app.category.equals(selectedCat, ignoreCase = true)
            val matchSearch = search.isBlank() || app.title.contains(search, ignoreCase = true) || app.description.contains(search, ignoreCase = true)
            matchCat && matchSearch
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Header Bar
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Apps & Software (${apps.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Manage APKs, software tools & links",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.editingApp.value = null
                                viewModel.showAddAppDialog.value = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ App", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        Button(
                            onClick = {
                                viewModel.editingApp.value = null
                                viewModel.showAddSoftwareDialog.value = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ Software", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        item {
            // Search Input
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search apps by name, tech or description...") },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandPrimary,
                    unfocusedBorderColor = if (AppColors.isDark) Color(0xFF33334D) else Color(0xFFDDDDDD),
                    focusedContainerColor = AppColors.surface,
                    unfocusedContainerColor = AppColors.surface,
                    focusedTextColor = AppColors.textPrimary,
                    unfocusedTextColor = AppColors.textPrimary,
                    focusedPlaceholderColor = AppColors.textSecondary,
                    unfocusedPlaceholderColor = AppColors.textSecondary
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (categories.size > 1) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSel = selectedCat.equals(cat, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSel) BrandPrimary else Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) BrandPrimary else Color(0xFFE2E8F0)),
                            modifier = Modifier.clickable { selectedCat = cat }
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) Color.White else TextMain,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        if (filteredApps.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 30.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Apps,
                            contentDescription = null,
                            tint = Color(0xFFAAAAAA),
                            modifier = Modifier.size(54.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (apps.isEmpty()) "No apps in catalog yet" else "No matching apps found",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        Text(
                            text = "Tap 'Add App' above to add your first app or APK package.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredApps) { app ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // App Logo
                            if (app.logo.isNotEmpty()) {
                                AsyncImage(
                                    model = app.logo,
                                    contentDescription = app.title,
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .background(BrandPrimary, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Apps,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = app.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextMain,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    // Free / Price badge
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (app.isFree) Color(0xFFE8F5E9) else Color(0xFFEDE9FE),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (app.isFree) "FREE" else "₹${app.price.toInt()}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (app.isFree) Color(0xFF2E7D32) else BrandPrimary
                                        )
                                    }
                                    if (app.isSoftware) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFE0F2FE), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 7.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = "💻 Software",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0369A1)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = app.category,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextSecondary
                                    )
                                    Text(text = " • ", color = TextSecondary, fontSize = 12.sp)
                                    Text(
                                        text = "★ ${app.rating}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF59E0B)
                                    )
                                    Text(text = " • ", color = TextSecondary, fontSize = 12.sp)
                                    Text(
                                        text = "${app.screenshots.size} Screenshots",
                                        fontSize = 11.sp,
                                        color = BrandPrimary
                                    )
                                }
                            }
                        }

                        if (app.description.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = app.description,
                                fontSize = 13.sp,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (app.downloadUrl.isNotEmpty()) "Download URL ready" else "No download URL",
                                fontSize = 11.sp,
                                color = if (app.downloadUrl.isNotEmpty()) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                            )

                            Row {
                                OutlinedButton(
                                    onClick = {
                                        viewModel.editingApp.value = app
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit")
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Button(
                                    onClick = { viewModel.deleteApp(app.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentCoral),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ADD / EDIT APP DIALOG
// -------------------------------------------------------------
@Composable
private fun AddEditAppDialog(
    app: StoreApp?,
    availableCategories: List<com.example.data.model.Category> = emptyList(),
    isInitialSoftware: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (StoreApp, Boolean) -> Unit
) {
    var notifyUsers by remember { mutableStateOf(app == null) }
    var title by remember { mutableStateOf(app?.title ?: "") }
    var category by remember { mutableStateOf(app?.category ?: if (isInitialSoftware) "Software" else "Tools") }
    var logoUrl by remember { mutableStateOf(app?.logo ?: "") }
    var description by remember { mutableStateOf(app?.description ?: "") }
    var isSoftware by remember { mutableStateOf(app?.isSoftware ?: isInitialSoftware) }
    var isFree by remember { mutableStateOf(app?.isFree ?: true) }
    var priceStr by remember { mutableStateOf(if ((app?.price ?: 0.0) > 0) app?.price?.toInt().toString() else "99") }
    var discountPercentStr by remember {
        mutableStateOf(
            if (app != null && app.discountPercent > 0) app.discountPercent.toString()
            else if (app != null && app.originalPrice > app.price && app.originalPrice > 0)
                (((app.originalPrice - app.price) / app.originalPrice) * 100).toInt().toString()
            else "50"
        )
    }
    var originalPriceStr by remember {
        mutableStateOf(
            if (app != null && app.originalPrice > 0) app.originalPrice.toInt().toString()
            else if (app != null && app.price > 0) ((app.price * 2).toInt().toString())
            else "199"
        )
    }
    var qrCodeUrl by remember { mutableStateOf(app?.qrCodeUrl ?: "") }
    var upiId by remember { mutableStateOf(app?.upiId ?: "") }
    var downloadUrl by remember { mutableStateOf(app?.downloadUrl ?: "") }
    var sizeStr by remember { mutableStateOf(app?.size?.ifEmpty { "31 MB" } ?: "31 MB") }
    var versionStr by remember { mutableStateOf(app?.version?.ifEmpty { "1.0.0" } ?: "1.0.0") }
    var coupon20 by remember(app) { mutableStateOf(app?.coupon20 ?: "") }
    var coupon50 by remember(app) { mutableStateOf(app?.coupon50 ?: "") }
    var coupon100 by remember(app) { mutableStateOf(app?.coupon100 ?: "") }
    var coupon20Qr by remember(app) { mutableStateOf(app?.coupon20Qr ?: "") }
    var coupon50Qr by remember(app) { mutableStateOf(app?.coupon50Qr ?: "") }
    var coupon100Qr by remember(app) { mutableStateOf(app?.coupon100Qr ?: "") }
    var showCustomCatInput by remember { mutableStateOf(false) }

    // Dynamic Screenshots state
    val screenshotUrls = remember {
        mutableStateListOf<String>().apply {
            if (app != null && app.screenshots.isNotEmpty()) {
                addAll(app.screenshots)
            } else {
                add("")
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (app != null) (if (isSoftware) "Edit Software" else "Edit App") else (if (isSoftware) "Add New Software" else "Add New App"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. App Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("App Title *") },
                    placeholder = { Text("e.g. MrAarif Dev Studio") },
                    modifier = Modifier.fillMaxWidth()
                )

                // App Version
                OutlinedTextField(
                    value = versionStr,
                    onValueChange = { versionStr = it },
                    label = { Text("App Version (e.g. 1.0.0, 2.1.0)") },
                    placeholder = { Text("1.0.0") },
                    modifier = Modifier.fillMaxWidth()
                )

                // 2. Category Selection & Input
                val appCategories = (availableCategories.filter { it.type.equals("APP", ignoreCase = true) }.map { it.name } +
                    listOf("Editing Tools", "Photo & Video", "Social Media", "Productivity", "Utilities", "Tools")).distinct()
                if (appCategories.isNotEmpty()) {
                    Text(
                        text = "Tap to Pick App Category (or type below):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                    ) {
                        appCategories.forEach { catName ->
                            val isSel = category.equals(catName, ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) BrandPrimary else Color(0xFFF1F5F9),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isSel) BrandPrimary else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier.clickable { category = catName }
                            ) {
                                Text(
                                    text = catName,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else TextMain,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category *") },
                    placeholder = { Text("e.g. Dev Tools, Android Apps, Utilities") },
                    modifier = Modifier.fillMaxWidth()
                )

                // 3. App Logo URL
                OutlinedTextField(
                    value = logoUrl,
                    onValueChange = { logoUrl = it },
                    label = { Text("App Logo URL") },
                    placeholder = { Text("https://example.com/logo.png") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (logoUrl.isNotEmpty()) {
                    AsyncImage(
                        model = logoUrl,
                        contentDescription = "Logo preview",
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                // Type selection: Mobile App vs Software
                Text("Type / Classification *", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = !isSoftware,
                        onClick = { isSoftware = false },
                        label = { Text("📱 Mobile App (In-App DL)", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = isSoftware,
                        onClick = { isSoftware = true },
                        label = { Text("💻 Software (External Browser)", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isSoftware) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFEFF6FF),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBFDBFE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🌐 Software Mode Active: When students tap download, they will be redirected to an external app/browser (e.g. Chrome) to download the URL directly.",
                                fontSize = 12.sp,
                                color = Color(0xFF1E40AF),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // 4. Free or Buy choice
                Text("Pricing Type *", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = isFree,
                        onClick = { isFree = true },
                        label = { Text("Free Download", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = !isFree,
                        onClick = { isFree = false },
                        label = { Text("Buy / Paid", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f)
                    )
                }

                // If Buy: Selling Price, % Off, Original Price & QR Code
                if (!isFree) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = priceStr,
                            onValueChange = { input ->
                                priceStr = input.filter { ch -> ch.isDigit() }
                                val p = priceStr.toDoubleOrNull() ?: 0.0
                                val d = discountPercentStr.toIntOrNull() ?: 0
                                if (p > 0 && d in 1..95) {
                                    originalPriceStr = kotlin.math.round((p / (1.0 - (d / 100.0)))).toInt().toString()
                                }
                            },
                            label = { Text("Selling Price (₹) *") },
                            placeholder = { Text("e.g. 199") },
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = discountPercentStr,
                            onValueChange = { input ->
                                discountPercentStr = input.filter { ch -> ch.isDigit() }.take(2)
                                val p = priceStr.toDoubleOrNull() ?: 0.0
                                val d = discountPercentStr.toIntOrNull() ?: 0
                                if (p > 0 && d in 1..95) {
                                    originalPriceStr = kotlin.math.round((p / (1.0 - (d / 100.0)))).toInt().toString()
                                }
                            },
                            label = { Text("% Off (Discount) *") },
                            placeholder = { Text("e.g. 50") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    OutlinedTextField(
                        value = originalPriceStr,
                        onValueChange = { input ->
                            originalPriceStr = input.filter { ch -> ch.isDigit() }
                            val orig = originalPriceStr.toDoubleOrNull() ?: 0.0
                            val p = priceStr.toDoubleOrNull() ?: 0.0
                            if (orig > p && orig > 0) {
                                discountPercentStr = kotlin.math.round((((orig - p) / orig) * 100)).toInt().toString()
                            }
                        },
                        label = { Text("Original Price / MRP (₹)") },
                        placeholder = { Text("e.g. 399") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Realtime Discount Preview Card
                    val sellingPriceNum = priceStr.toDoubleOrNull() ?: 0.0
                    val discNum = discountPercentStr.toIntOrNull() ?: 0
                    val origNum = originalPriceStr.toDoubleOrNull() ?: 0.0
                    if (sellingPriceNum > 0.0) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFF0FDF4),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFBBF7D0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Preview: ₹${sellingPriceNum.toInt()} ",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFF166534)
                                )
                                if (origNum > sellingPriceNum) {
                                    Text(
                                        text = "₹${origNum.toInt()} ",
                                        fontSize = 12.sp,
                                        color = Color(0xFF6B7280),
                                        style = androidx.compose.ui.text.TextStyle(textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough)
                                    )
                                }
                                if (discNum > 0) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFF22C55E), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "$discNum% OFF",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = qrCodeUrl,
                        onValueChange = { qrCodeUrl = it },
                        label = { Text("Payment QR Code URL *") },
                        placeholder = { Text("https://api.qrserver.com/... or QR image link") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("App UPI ID for Payment *") },
                        placeholder = { Text("e.g. aarifadmin@okaxis or your-upi@upi") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("🎟️ Discount Coupon Codes (Optional)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BrandPrimary)
                    Text("Create 3 specific coupons: 20% off, 50% off, and 100% free unlock", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = coupon20,
                        onValueChange = { coupon20 = it.trim().uppercase() },
                        label = { Text("20% Off Coupon Code") },
                        placeholder = { Text("e.g. APP20") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = coupon20Qr,
                        onValueChange = { coupon20Qr = it.trim() },
                        label = { Text("20% Off Dedicated QR Code URL (Optional)") },
                        placeholder = { Text("https://.../app_qr20.jpg") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = coupon50,
                        onValueChange = { coupon50 = it.trim().uppercase() },
                        label = { Text("50% Off Coupon Code") },
                        placeholder = { Text("e.g. APP50") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = coupon50Qr,
                        onValueChange = { coupon50Qr = it.trim() },
                        label = { Text("50% Off Dedicated QR Code URL (Optional)") },
                        placeholder = { Text("https://.../app_qr50.jpg") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = coupon100,
                        onValueChange = { coupon100 = it.trim().uppercase() },
                        label = { Text("100% Free Unlock Coupon Code") },
                        placeholder = { Text("e.g. FREE100") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = coupon100Qr,
                        onValueChange = { coupon100Qr = it.trim() },
                        label = { Text("100% Free / Special QR Code URL (Optional)") },
                        placeholder = { Text("https://.../app_qr100.jpg") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (qrCodeUrl.isNotEmpty()) {
                        AsyncImage(
                            model = qrCodeUrl,
                            contentDescription = "QR Code Preview",
                            modifier = Modifier
                                .size(100.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                // 5. Download URL
                OutlinedTextField(
                    value = downloadUrl,
                    onValueChange = { downloadUrl = it },
                    label = { Text(if (isSoftware) "Software Download URL (External Browser Link) *" else "Download URL (APK / Direct Link) *") },
                    placeholder = { Text(if (isSoftware) "https://... or Drive/Mega/Software link" else "https://.../app-release.apk") },
                    modifier = Modifier.fillMaxWidth()
                )

                // 6. App Size (Admin entered size e.g. 31 MB, 24 MB)
                OutlinedTextField(
                    value = sizeStr,
                    onValueChange = { sizeStr = it },
                    label = { Text("App Size (e.g. 24 MB, 35 MB) *") },
                    placeholder = { Text("e.g. 31 MB") },
                    modifier = Modifier.fillMaxWidth()
                )

                // 7. Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    placeholder = { Text("Explain features, changelog, tools included...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                // 8. Dynamic Screenshots
                Text("Screenshots (URLs) *", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    text = "Provide screenshot URLs showing the app interface:",
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                screenshotUrls.forEachIndexed { index, url ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = url,
                            onValueChange = { newValue -> screenshotUrls[index] = newValue },
                            label = { Text("Screenshot ${index + 1} URL") },
                            placeholder = { Text("https://...") },
                            modifier = Modifier.weight(1f)
                        )
                        if (screenshotUrls.size > 1) {
                            IconButton(
                                onClick = { screenshotUrls.removeAt(index) },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove Screenshot",
                                    tint = Color.Red.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { screenshotUrls.add("") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add + Screenshot")
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF1F5F9))
                        .clickable { notifyUsers = !notifyUsers }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Notify All Users", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextMain)
                            Text("Send push notification to all users about this update", fontSize = 11.sp, color = TextSecondary)
                        }
                    }
                    Switch(checked = notifyUsers, onCheckedChange = { notifyUsers = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) return@Button
                    val priceVal = if (isFree) 0.0 else (priceStr.toDoubleOrNull() ?: 99.0)
                    val screenshotsList = screenshotUrls.map { it.trim() }.filter { it.isNotEmpty() }
                    val appId = app?.id?.ifEmpty { "app_${System.currentTimeMillis()}" } ?: "app_${System.currentTimeMillis()}"

                    val origVal = if (isFree) 0.0 else (originalPriceStr.toDoubleOrNull() ?: 0.0)
                    val discVal = if (isFree) 0 else (discountPercentStr.toIntOrNull() ?: 0)

                    val newApp = StoreApp(
                        id = appId,
                        title = title.trim(),
                        category = category.trim().ifEmpty { "Tools" },
                        logo = logoUrl.trim(),
                        screenshots = screenshotsList,
                        description = description.trim(),
                        isFree = isFree,
                        price = priceVal,
                        originalPrice = origVal,
                        discountPercent = discVal,
                        qrCodeUrl = qrCodeUrl.trim(),
                        downloadUrl = downloadUrl.trim(),
                        rating = app?.rating ?: "4.8",
                        downloadsCount = app?.downloadsCount ?: "1.5K+",
                        timestamp = app?.timestamp ?: System.currentTimeMillis(),
                        upiId = upiId.trim(),
                        size = sizeStr.trim().ifEmpty { "31 MB" },
                        opensCount = app?.opensCount ?: 0L,
                        coupon20 = coupon20.trim().uppercase(),
                        coupon50 = coupon50.trim().uppercase(),
                        coupon100 = coupon100.trim().uppercase(),
                        coupon20Qr = coupon20Qr.trim(),
                        coupon50Qr = coupon50Qr.trim(),
                        coupon100Qr = coupon100Qr.trim(),
                        version = versionStr.trim().ifEmpty { "1.0.0" },
                        isSoftware = isSoftware
                    )
                    onSave(newApp, notifyUsers)
                }
            ) {
                Text(if (app != null) "Update App" else "Add App")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
