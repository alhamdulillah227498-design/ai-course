package com.example.ui.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Course
import com.example.data.model.PaymentRecord
import com.example.data.model.PromptPost
import com.example.data.model.StoreApp
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

enum class AnalyticsSubTab(val title: String) {
    ANALYTICS("Trends"),
    COURSE("Courses"),
    APPS("Apps & Software"),
    PROMPTS("Prompt Posts")
}

data class DailyStat(
    val dateLabel: String,
    val fullDate: String,
    val sellsCount: Int,
    val revenue: Double
)

@Composable
fun AnalyticsSection(
    payments: List<PaymentRecord>,
    courses: List<Course>,
    apps: List<StoreApp>,
    viewModel: AppViewModel,
    onBackToDashboard: () -> Unit = {}
) {
    var activeSubTab by remember { mutableStateOf(AnalyticsSubTab.ANALYTICS) }
    val clipboardManager = LocalClipboardManager.current
    val promptPosts by viewModel.promptPosts.collectAsState()

    // 1. Existing Active Sets (Used to sync revenue: if a paid course/app is deleted, its revenue is removed!)
    val activeCourseIds = remember(courses) { courses.map { it.id }.toSet() }
    val activeAppIds = remember(apps) { apps.map { it.id }.toSet() }
    val activeCourseTitles = remember(courses) { courses.map { it.title.trim().lowercase() }.toSet() }
    val activeAppTitles = remember(apps) { apps.map { it.title.trim().lowercase() }.toSet() }

    // 2. Active Approved Payments (Only for currently existing courses or apps)
    val approvedPayments = remember(payments) { payments.filter { it.status == "APPROVED" } }
    val activeApprovedPayments = remember(approvedPayments, activeCourseIds, activeAppIds, activeCourseTitles, activeAppTitles) {
        approvedPayments.filter { pay ->
            val cleanTitle = pay.courseTitle.replace("[APP]", "").trim().lowercase()
            activeCourseIds.contains(pay.courseId) ||
            activeAppIds.contains(pay.courseId) ||
            activeCourseTitles.contains(cleanTitle) ||
            activeAppTitles.contains(cleanTitle)
        }
    }

    val totalRevenue = remember(activeApprovedPayments) { activeApprovedPayments.sumOf { it.amount } }
    val totalApprovedOrders = remember(activeApprovedPayments) { activeApprovedPayments.size }

    // Course vs App Active Revenue breakdown
    val coursePayments = remember(activeApprovedPayments, activeCourseIds, activeCourseTitles) {
        activeApprovedPayments.filter { pay ->
            val cleanTitle = pay.courseTitle.replace("[APP]", "").trim().lowercase()
            activeCourseIds.contains(pay.courseId) || activeCourseTitles.contains(cleanTitle)
        }
    }
    val appPayments = remember(activeApprovedPayments, activeAppIds, activeAppTitles) {
        activeApprovedPayments.filter { pay ->
            val cleanTitle = pay.courseTitle.replace("[APP]", "").trim().lowercase()
            activeAppIds.contains(pay.courseId) || activeAppTitles.contains(cleanTitle) || pay.courseTitle.startsWith("[APP]")
        }
    }

    val courseRevenue = remember(coursePayments) { coursePayments.sumOf { it.amount } }
    val appRevenue = remember(appPayments) { appPayments.sumOf { it.amount } }

    // Total Downloads across all Apps & Software
    val totalDownloads = remember(apps) { apps.sumOf { viewModel.getAppDownloads(it) } }
    // Total Views across all Prompts
    val totalPromptViews = remember(promptPosts) { promptPosts.sumOf { viewModel.getPromptPostViews(it.id) } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background)
    ) {
        // TOP HEADER SUMMARY CARD (Professional KPI Dashboard)
        Card(
            shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1B4B)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0x33FFFFFF),
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { onBackToDashboard() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Admin Business Analytics",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Live synced revenue, downloads & prompt views",
                                fontSize = 11.sp,
                                color = Color(0xFFC7D2FE)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0x3310B981),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(6.dp).background(Color(0xFF10B981), CircleShape))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "LIVE DATA",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF34D399)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4-Card Quick KPI Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiStatBadge(
                        title = "TOTAL REVENUE",
                        value = "₹${"%.0f".format(totalRevenue)}",
                        subtitle = "${activeApprovedPayments.size} active orders",
                        color = Color(0xFF10B981),
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatBadge(
                        title = "APP DOWNLOADS",
                        value = formatStatNumber(totalDownloads),
                        subtitle = "${apps.size} apps & software",
                        color = Color(0xFF38BDF8),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    KpiStatBadge(
                        title = "COURSE REVENUE",
                        value = "₹${"%.0f".format(courseRevenue)}",
                        subtitle = "${coursePayments.size} course enrollments",
                        color = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatBadge(
                        title = "PROMPT VIEWS",
                        value = formatStatNumber(totalPromptViews),
                        subtitle = "${promptPosts.size} posts published",
                        color = Color(0xFFA78BFA),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4 TABS SELECTOR (Trends , Courses , Apps & Software , Prompt Posts)
        Surface(
            color = AppColors.surface,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnalyticsSubTab.values().forEach { tab ->
                    val isSelected = activeSubTab == tab
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) BrandPrimary else Color(0xFFF1F5F9),
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { activeSubTab = tab }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (tab) {
                                    AnalyticsSubTab.ANALYTICS -> Icons.Default.TrendingUp
                                    AnalyticsSubTab.COURSE -> Icons.Default.School
                                    AnalyticsSubTab.APPS -> Icons.Default.Apps
                                    AnalyticsSubTab.PROMPTS -> Icons.Default.Article
                                },
                                contentDescription = tab.title,
                                tint = if (isSelected) Color.White else TextSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = if (isSelected) Color.White else TextMain
                            )
                        }
                    }
                }
            }
        }

        // TAB CONTENT
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeSubTab) {
                AnalyticsSubTab.ANALYTICS -> GeneralDailyAnalyticsContent(
                    payments = payments,
                    activeApprovedPayments = activeApprovedPayments
                )
                AnalyticsSubTab.COURSE -> CourseAnalyticsContent(
                    courses = courses,
                    activeApprovedPayments = activeApprovedPayments,
                    viewModel = viewModel,
                    onCopy = { text ->
                        clipboardManager.setText(AnnotatedString(text))
                        viewModel.showToast("Copied: $text")
                    }
                )
                AnalyticsSubTab.APPS -> AppsAnalyticsContent(
                    apps = apps,
                    activeApprovedPayments = activeApprovedPayments,
                    viewModel = viewModel,
                    onCopy = { text ->
                        clipboardManager.setText(AnnotatedString(text))
                        viewModel.showToast("Copied: $text")
                    }
                )
                AnalyticsSubTab.PROMPTS -> PromptsAnalyticsContent(
                    promptPosts = promptPosts,
                    viewModel = viewModel
                )
            }
        }
    }
}

// ==========================================
// 1. GENERAL ANALYTICS WITH CLEAN HORIZONTAL GRAPHS (FIXED VERTICAL TEXT)
// ==========================================
@Composable
private fun GeneralDailyAnalyticsContent(
    payments: List<PaymentRecord>,
    activeApprovedPayments: List<PaymentRecord>
) {
    var selectedRange by remember { mutableStateOf("7D") } // "7D", "14D", "30D"
    val scrollState = rememberScrollState()

    val dateFormat = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }
    val fullDateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    // Generate daily statistics based only on active existing items!
    val dailyStats = remember(selectedRange, payments, activeApprovedPayments) {
        val daysCount = when (selectedRange) {
            "7D" -> 7
            "14D" -> 14
            "30D" -> 30
            else -> 7
        }
        val list = mutableListOf<DailyStat>()
        for (i in (daysCount - 1) downTo 0) {
            val cal = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -i)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val startOfDay = cal.timeInMillis
            val endOfDay = startOfDay + (24 * 60 * 60 * 1000L) - 1

            val dayPayments = payments.filter { it.timestamp in startOfDay..endOfDay }
            val dayApproved = activeApprovedPayments.filter { it.timestamp in startOfDay..endOfDay }
            val rev = dayApproved.sumOf { it.amount }
            val sells = dayApproved.size

            val label = if (i == 0) "Today" else if (i == 1) "Y'day" else dateFormat.format(cal.time)

            list.add(
                DailyStat(
                    dateLabel = label,
                    fullDate = fullDateFormat.format(cal.time),
                    sellsCount = sells,
                    revenue = rev
                )
            )
        }
        list
    }

    val rangeRevenue = remember(dailyStats) { dailyStats.sumOf { it.revenue } }
    val rangeSells = remember(dailyStats) { dailyStats.sumOf { it.sellsCount } }
    val peakRevenueStat = remember(dailyStats) { dailyStats.maxByOrNull { it.revenue } }
    val peakSellsStat = remember(dailyStats) { dailyStats.maxByOrNull { it.sellsCount } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TIME RANGE FILTER ROW
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Daily Real-time Trends",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
                Text(
                    text = "Showing performance for $selectedRange",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("7D", "14D", "30D").forEach { r ->
                    val isSel = selectedRange == r
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) BrandPrimary else Color(0xFFF1F5F9),
                        border = if (isSel) null else androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedRange = r }
                    ) {
                        Text(
                            text = r,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) Color.White else TextMain,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // ==========================================
        // GRAPH 1: DAILY SELLS GRAPH (SALES COUNT) - FIXED HORIZONTAL TEXT & WIDE BARS
        // ==========================================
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFEDE9FE), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "1. Daily Sells Graph",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                            Text(
                                text = "Verified purchases per day",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFEDE9FE)
                    ) {
                        Text(
                            text = "$rangeSells Total Sells",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BrandPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Spacious Horizontal Scroll Bar Chart (58.dp width per item prevents vertical text wrapping!)
                val maxSells = remember(dailyStats) {
                    (dailyStats.maxOfOrNull { it.sellsCount } ?: 1).coerceAtLeast(1)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(165.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    dailyStats.forEach { stat ->
                        val ratio = stat.sellsCount.toFloat() / maxSells.toFloat()
                        val barHeight = (ratio * 105).coerceAtLeast(8f).dp
                        val isZero = stat.sellsCount == 0

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.width(58.dp)
                        ) {
                            // Value on top (Clean Horizontal)
                            Text(
                                text = "${stat.sellsCount} sells",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isZero) Color(0xFF94A3B8) else BrandPrimary,
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Bar with modern rounded pill and track
                            Box(
                                modifier = Modifier
                                    .width(26.dp)
                                    .height(110.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                // Background subtle track
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (AppColors.isDark) Color(0xFF222442) else Color(0xFFF1F5F9))
                                )
                                // Active bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (isZero) Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFE2E8F0)))
                                            else Brush.verticalGradient(listOf(Color(0xFF818CF8), BrandPrimary))
                                        )
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Date label (Horizontal pill, NO vertical wrapping!)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (stat.dateLabel == "Today") Color(0xFFEDE9FE) else Color.Transparent
                            ) {
                                Text(
                                    text = stat.dateLabel,
                                    fontSize = 10.sp,
                                    fontWeight = if (stat.dateLabel == "Today") FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (stat.dateLabel == "Today") BrandPrimary else TextSecondary,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Peak: ${peakSellsStat?.dateLabel ?: "-"} (${peakSellsStat?.sellsCount ?: 0} sells)",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "Avg: ${"%.1f".format(rangeSells.toDouble() / dailyStats.size)} sells/day",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = BrandPrimary
                    )
                }
            }
        }

        // ==========================================
        // GRAPH 2: DAILY REVENUE GRAPH (₹ AMOUNT) - FIXED HORIZONTAL TEXT & WIDE BARS
        // ==========================================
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFDCFCE7), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AttachMoney, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "2. Daily Revenue Graph",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                            Text(
                                text = "Verified active revenue generated day-by-day",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFDCFCE7)
                    ) {
                        Text(
                            text = "₹${"%.0f".format(rangeRevenue)} Earned",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF15803D),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                val maxRevenue = remember(dailyStats) {
                    (dailyStats.maxOfOrNull { it.revenue } ?: 100.0).coerceAtLeast(100.0)
                }

                // Spacious Horizontal Scroll Bar Chart (62.dp width per item prevents vertical text wrapping!)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    dailyStats.forEach { stat ->
                        val ratio = (stat.revenue / maxRevenue).toFloat()
                        val barHeight = (ratio * 105).coerceAtLeast(8f).dp
                        val isZero = stat.revenue == 0.0

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.width(62.dp)
                        ) {
                            // Amount on top (Clean Horizontal Text)
                            Text(
                                text = if (stat.revenue >= 1000) "₹${"%.1f".format(stat.revenue / 1000)}k" else "₹${stat.revenue.toInt()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isZero) Color(0xFF94A3B8) else Color(0xFF10B981),
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Revenue Bar with track
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
                                    .height(110.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (AppColors.isDark) Color(0xFF222442) else Color(0xFFF1F5F9))
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (isZero) Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFE2E8F0)))
                                            else Brush.verticalGradient(listOf(Color(0xFF34D399), Color(0xFF059669)))
                                        )
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Date label (Horizontal pill)
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (stat.dateLabel == "Today") Color(0xFFDCFCE7) else Color.Transparent
                            ) {
                                Text(
                                    text = stat.dateLabel,
                                    fontSize = 10.sp,
                                    fontWeight = if (stat.dateLabel == "Today") FontWeight.ExtraBold else FontWeight.SemiBold,
                                    color = if (stat.dateLabel == "Today") Color(0xFF15803D) else TextSecondary,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFFF1F5F9))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Peak: ${peakRevenueStat?.dateLabel ?: "-"} (₹${peakRevenueStat?.revenue?.toInt() ?: 0})",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "Daily Avg: ₹${"%.0f".format(rangeRevenue / dailyStats.size)}/day",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF10B981)
                    )
                }
            }
        }

        // ==========================================
        // DAILY BREAKDOWN LOG TABLE
        // ==========================================
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Daily Breakdown Summary",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
                Text(
                    text = "Verified active purchases & revenue day-wise",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                dailyStats.asReversed().take(7).forEach { stat ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (stat.sellsCount > 0) Color(0xFF10B981) else Color(0xFFCBD5E1),
                                        CircleShape
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stat.fullDate,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextMain
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${stat.sellsCount} sells",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "₹${stat.revenue.toInt()}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (stat.revenue > 0) Color(0xFF15803D) else TextSecondary
                            )
                        }
                    }
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                }
            }
        }
    }
}

// ==========================================
// 2. COURSE ANALYTICS SECTION (BUYERS & REVENUE LIST)
// ==========================================
@Composable
private fun CourseAnalyticsContent(
    courses: List<Course>,
    activeApprovedPayments: List<PaymentRecord>,
    viewModel: AppViewModel,
    onCopy: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var sortBy by remember { mutableStateOf("Revenue") } // "Revenue", "Buyers", "Views", "Name"

    val courseStats = remember(courses, activeApprovedPayments, searchQuery, sortBy) {
        val list = courses.map { course ->
            val coursePays = activeApprovedPayments.filter {
                it.courseId == course.id || it.courseTitle.equals(course.title, ignoreCase = true)
            }
            val totalRev = coursePays.sumOf { it.amount }
            val buyersCount = coursePays.map { it.userId.ifEmpty { it.userEmail } }.filter { it.isNotEmpty() }.toSet().size
            val views = viewModel.getCourseViews(course.id)

            CourseAnalyticsItem(
                course = course,
                totalRevenue = totalRev,
                buyersCount = buyersCount,
                viewsCount = views,
                buyersList = coursePays.sortedByDescending { it.timestamp }
            )
        }.filter {
            searchQuery.isBlank() ||
            it.course.title.contains(searchQuery, ignoreCase = true) ||
            it.course.categoryName.contains(searchQuery, ignoreCase = true)
        }

        when (sortBy) {
            "Revenue" -> list.sortedByDescending { it.totalRevenue }
            "Buyers" -> list.sortedByDescending { it.buyersCount }
            "Views" -> list.sortedByDescending { it.viewsCount }
            "Name" -> list.sortedBy { it.course.title }
            else -> list.sortedByDescending { it.totalRevenue }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "course_header_search") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search course by title or category...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BrandPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Courses (${courseStats.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Revenue", "Buyers", "Views", "Name").forEach { s ->
                            val isSel = sortBy == s
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) BrandPrimary else Color(0xFFF1F5F9),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { sortBy = s }
                            ) {
                                Text(
                                    text = s,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSel) Color.White else TextMain,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (courseStats.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No active courses found", color = TextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            items(courseStats, key = { it.course.id }) { item ->
                CourseAnalyticsCard(item = item, onCopy = onCopy)
            }
        }
    }
}

data class CourseAnalyticsItem(
    val course: Course,
    val totalRevenue: Double,
    val buyersCount: Int,
    val viewsCount: Long,
    val buyersList: List<PaymentRecord>
)

@Composable
private fun CourseAnalyticsCard(
    item: CourseAnalyticsItem,
    onCopy: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.course.bannerUrl.isNotEmpty()) {
                    AsyncImage(
                        model = item.course.bannerUrl,
                        contentDescription = item.course.title,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color(0xFFEDE9FE), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.School, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(24.dp))
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.course.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.course.categoryName.ifEmpty { "General" }} • Price: ₹${item.course.price.toInt()}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stat pills row (Clean Horizontal Layout, NO vertical squishing)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Buyers Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEDE9FE),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Column {
                            Text(text = "Buyers", fontSize = 9.sp, color = TextSecondary)
                            Text(
                                text = "${item.buyersCount}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary
                            )
                        }
                    }
                }

                // Revenue Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFDCFCE7),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AttachMoney, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Column {
                            Text(text = "Revenue", fontSize = 9.sp, color = TextSecondary)
                            Text(
                                text = "₹${item.totalRevenue.toInt()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }
                    }
                }

                // Views Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFEF3C7),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Column {
                            Text(text = "Views", fontSize = 9.sp, color = TextSecondary)
                            Text(
                                text = formatStatNumber(item.viewsCount),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Toggle Buyers List Button
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isExpanded) Color(0xFF1E1B4B) else Color(0xFFF8FAFC),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { isExpanded = !isExpanded }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isExpanded) "Hide Buyers List" else "View Buyers List (${item.buyersList.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isExpanded) Color.White else TextMain
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = if (isExpanded) Color.White else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Expanded Buyers List
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (item.buyersList.isEmpty()) {
                        Text(
                            text = "No verified buyers yet.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        item.buyersList.forEach { buyerPay ->
                            BuyerRecordRow(payment = buyerPay, onCopy = onCopy)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. APPS & SOFTWARE ANALYTICS SECTION (ALL DOWNLOADS DATA + REVENUE)
// ==========================================
@Composable
private fun AppsAnalyticsContent(
    apps: List<StoreApp>,
    activeApprovedPayments: List<PaymentRecord>,
    viewModel: AppViewModel,
    onCopy: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterType by remember { mutableStateOf("ALL") } // "ALL", "APPS", "SOFTWARE", "FREE", "PAID"
    var sortBy by remember { mutableStateOf("Downloads") } // "Downloads", "Revenue", "Buyers", "Name"

    val appStats = remember(apps, activeApprovedPayments, searchQuery, filterType, sortBy) {
        val list = apps.map { app ->
            val appPays = activeApprovedPayments.filter {
                it.courseId == app.id || it.courseTitle.contains(app.title, ignoreCase = true)
            }
            val totalRev = appPays.sumOf { it.amount }
            val buyersCount = appPays.map { it.userId.ifEmpty { it.userEmail } }.filter { it.isNotEmpty() }.toSet().size
            val downloads = viewModel.getAppDownloads(app)
            val opens = viewModel.getAppOpens(app.id)

            AppAnalyticsItem(
                app = app,
                totalRevenue = totalRev,
                buyersCount = buyersCount,
                downloadsCount = downloads,
                opensCount = opens,
                buyersList = appPays.sortedByDescending { it.timestamp }
            )
        }.filter {
            val matchesSearch = searchQuery.isBlank() ||
                it.app.title.contains(searchQuery, ignoreCase = true) ||
                it.app.category.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (filterType) {
                "APPS" -> !it.app.isSoftware
                "SOFTWARE" -> it.app.isSoftware
                "FREE" -> it.app.isFree
                "PAID" -> !it.app.isFree
                else -> true
            }
            matchesSearch && matchesFilter
        }

        when (sortBy) {
            "Downloads" -> list.sortedByDescending { it.downloadsCount }
            "Revenue" -> list.sortedByDescending { it.totalRevenue }
            "Buyers" -> list.sortedByDescending { it.buyersCount }
            "Name" -> list.sortedBy { it.app.title }
            else -> list.sortedByDescending { it.downloadsCount }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Search & Filter Header
        item(key = "apps_header_search") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search app or software by title...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BrandPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Filter Pills: All, Mobile Apps, PC Software, Free, Paid
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("ALL" to "All", "APPS" to "Mobile Apps", "SOFTWARE" to "PC Software", "FREE" to "Free", "PAID" to "Paid").forEach { (key, label) ->
                        val isSel = filterType == key
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) BrandPrimary else Color(0xFFF1F5F9),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { filterType = key }
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) Color.White else TextMain,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Catalog (${appStats.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Downloads", "Revenue", "Buyers", "Name").forEach { s ->
                            val isSel = sortBy == s
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) BrandPrimary else Color(0xFFF1F5F9),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { sortBy = s }
                            ) {
                                Text(
                                    text = s,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSel) Color.White else TextMain,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (appStats.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No matching apps or software found", color = TextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            items(appStats, key = { it.app.id }) { item ->
                AppAnalyticsCard(item = item, onCopy = onCopy)
            }
        }
    }
}

data class AppAnalyticsItem(
    val app: StoreApp,
    val totalRevenue: Double,
    val buyersCount: Int,
    val downloadsCount: Long,
    val opensCount: Long,
    val buyersList: List<PaymentRecord>
)

@Composable
private fun AppAnalyticsCard(
    item: AppAnalyticsItem,
    onCopy: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.app.logo.isNotEmpty()) {
                    AsyncImage(
                        model = item.app.logo,
                        contentDescription = item.app.title,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(Color(0xFFEDE9FE), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Apps, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(24.dp))
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.app.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (item.app.isSoftware) Color(0xFFE0F2FE) else Color(0xFFF3E8FF)
                        ) {
                            Text(
                                text = if (item.app.isSoftware) "PC" else "APP",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (item.app.isSoftware) Color(0xFF0369A1) else BrandPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${item.app.category} • Price: ${if (item.app.isFree) "FREE" else "₹" + item.app.price.toInt()}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stat pills row (Clean Horizontal Layout: Downloads Data + Revenue + Buyers)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Downloads Data Badge (CRITICAL USER REQUEST)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFE0F2FE),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Column {
                            Text(text = "Downloads", fontSize = 9.sp, color = TextSecondary)
                            Text(
                                text = "${formatStatNumber(item.downloadsCount)} (${item.downloadsCount})",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0369A1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Revenue Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFDCFCE7),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AttachMoney, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Column {
                            Text(text = "Revenue", fontSize = 9.sp, color = TextSecondary)
                            Text(
                                text = "₹${item.totalRevenue.toInt()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }
                    }
                }

                // Buyers Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFEDE9FE),
                    modifier = Modifier.weight(0.9f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Column {
                            Text(text = "Buyers", fontSize = 9.sp, color = TextSecondary)
                            Text(
                                text = "${item.buyersCount}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Toggle Buyers List Button
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (isExpanded) Color(0xFF1E1B4B) else Color(0xFFF8FAFC),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { isExpanded = !isExpanded }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isExpanded) "Hide Buyers List" else "View Buyers List (${item.buyersList.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isExpanded) Color.White else TextMain
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = if (isExpanded) Color.White else TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Expanded Buyers List
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (item.buyersList.isEmpty()) {
                        Text(
                            text = if (item.app.isFree) "This is a free app/software (No paid orders required)." else "No buyers have purchased this app yet.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        item.buyersList.forEach { buyerPay ->
                            BuyerRecordRow(payment = buyerPay, onCopy = onCopy)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. PROMPT POSTS ANALYTICS SECTION (ALL VIEWS DATA)
// ==========================================
@Composable
private fun PromptsAnalyticsContent(
    promptPosts: List<PromptPost>,
    viewModel: AppViewModel
) {
    var searchQuery by remember { mutableStateOf("") }
    var sortBy by remember { mutableStateOf("Views") } // "Views", "Date", "Title"

    val promptStats = remember(promptPosts, searchQuery, sortBy) {
        val list = promptPosts.map { post ->
            val views = viewModel.getPromptPostViews(post.id)
            PromptAnalyticsItem(
                post = post,
                viewsCount = views
            )
        }.filter {
            searchQuery.isBlank() || it.post.title.contains(searchQuery, ignoreCase = true)
        }

        when (sortBy) {
            "Views" -> list.sortedByDescending { it.viewsCount }
            "Date" -> list.sortedByDescending { it.post.createdAt }
            "Title" -> list.sortedBy { it.post.title }
            else -> list.sortedByDescending { it.viewsCount }
        }
    }

    val totalViews = remember(promptStats) { promptStats.sumOf { it.viewsCount } }
    val avgViews = remember(promptStats, totalViews) { if (promptStats.isNotEmpty()) totalViews / promptStats.size else 0L }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "prompts_summary_banner") {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F3FF)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFDDD6FE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Prompt & Posts Engagement",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF5B21B6)
                        )
                        Text(
                            text = "Total ${formatStatNumber(totalViews)} views across ${promptPosts.size} published prompts",
                            fontSize = 12.sp,
                            color = Color(0xFF7C3AED)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BrandPrimary
                    ) {
                        Text(
                            text = "Avg: $avgViews / post",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        item(key = "prompts_search") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search prompt posts...", fontSize = 13.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = BrandPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextSecondary)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Published Posts (${promptStats.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Views", "Date", "Title").forEach { s ->
                            val isSel = sortBy == s
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSel) BrandPrimary else Color(0xFFF1F5F9),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { sortBy = s }
                            ) {
                                Text(
                                    text = s,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSel) Color.White else TextMain,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (promptStats.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No prompt posts created yet", color = TextSecondary, fontSize = 14.sp)
                }
            }
        } else {
            items(promptStats, key = { it.post.id }) { item ->
                PromptAnalyticsCard(item = item, viewModel = viewModel)
            }
        }
    }
}

data class PromptAnalyticsItem(
    val post: PromptPost,
    val viewsCount: Long
)

@Composable
private fun PromptAnalyticsCard(
    item: PromptAnalyticsItem,
    viewModel: AppViewModel
) {
    val dateStr = remember(item.post.createdAt) {
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(item.post.createdAt))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(Color.Black, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = ">_", color = Color(0xFF34D399), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.post.title.ifEmpty { "Untitled Prompt" },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextMain,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$dateStr • ${item.post.blocks.size} content blocks",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Views Counter Pill Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFEDE9FE),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC4B5FD))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = "Views",
                            tint = BrandPrimary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${formatStatNumber(item.viewsCount)} views",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary
                        )
                    }
                }

                var showDeleteDialog by remember { mutableStateOf(false) }
                if (showDeleteDialog) {
                    AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        title = { Text("Delete Prompt Post", fontWeight = FontWeight.Bold) },
                        text = { Text("Are you sure you want to delete '${item.post.title}'? This action cannot be undone.") },
                        confirmButton = {
                            Button(
                                onClick = {
                                    viewModel.deletePromptPost(item.post.id)
                                    showDeleteDialog = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                            ) {
                                Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteDialog = false }) {
                                Text("Cancel")
                            }
                        }
                    )
                }

                IconButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// REUSABLE BUYER RECORD ROW COMPONENT
// ==========================================
@Composable
private fun BuyerRecordRow(
    payment: PaymentRecord,
    onCopy: (String) -> Unit
) {
    val fullDate = remember(payment.timestamp) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(payment.timestamp))
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFFEDE9FE), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = payment.userEmail.take(1).uppercase().ifEmpty { "U" },
                            fontWeight = FontWeight.Bold,
                            color = BrandPrimary,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = payment.userEmail.ifEmpty { "User: ${payment.userId.take(8)}" },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = fullDate,
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹${payment.amount.toInt()}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF15803D)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = when (payment.status) {
                            "APPROVED" -> Color(0xFFDCFCE7)
                            "REJECTED" -> Color(0xFFFEE2E2)
                            else -> Color(0xFFFEF3C7)
                        }
                    ) {
                        Text(
                            text = payment.status,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (payment.status) {
                                "APPROVED" -> Color(0xFF15803D)
                                "REJECTED" -> Color(0xFFB91C1C)
                                else -> Color(0xFFB45309)
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (payment.utrNumber.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "UTR: ${payment.utrNumber}",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onCopy(payment.utrNumber) }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = BrandPrimary, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Copy", fontSize = 10.sp, color = BrandPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiStatBadge(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0x1AFFFFFF),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFDCD6FF),
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = value,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = color
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = Color(0xFFA5B4FC),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatStatNumber(num: Long): String {
    return when {
        num >= 1_000_000 -> "${"%.1f".format(num / 1_000_000.0)}M"
        num >= 1_000 -> "${"%.1f".format(num / 1_000.0)}K"
        else -> "$num"
    }
}
