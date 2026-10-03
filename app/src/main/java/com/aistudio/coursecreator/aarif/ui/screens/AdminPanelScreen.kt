package com.aistudio.coursecreator.aarif.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Discount
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.aistudio.coursecreator.aarif.ui.theme.GlossyGoldenGradient
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.coursecreator.aarif.data.model.Course
import com.aistudio.coursecreator.aarif.ui.CourseViewModel
import com.aistudio.coursecreator.aarif.ui.components.GlossyBadge
import com.aistudio.coursecreator.aarif.ui.components.GlossyButton
import com.aistudio.coursecreator.aarif.ui.components.GlossyCard
import com.aistudio.coursecreator.aarif.ui.components.GlossyTextField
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
import kotlinx.coroutines.launch

@Composable
fun AdminPanelScreen(
    viewModel: CourseViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allCourses by viewModel.allCourses.collectAsState()
    val allCoupons by viewModel.allCoupons.collectAsState()
    val paymentRequests by viewModel.paymentRequests.collectAsState()
    val allAccess by viewModel.allUserAccess.collectAsState()
    val upiId by viewModel.upiId.collectAsState()
    val upiName by viewModel.upiName.collectAsState()
    val adminSelectedCourseId by viewModel.adminSelectedCourseId.collectAsState()

    var selectedAdminTab by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GlossyScreenGradient)
            .testTag("admin_panel_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Admin Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextPrimary
                    )
                }

                Text(
                    text = "Admin Control Center",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                GlossyBadge(
                    text = "MASTER AARIF",
                    backgroundColor = Color(0x33F59E0B),
                    borderColor = RadiantGold,
                    textColor = RadiantGold,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }

            // Admin Navigation Tabs
            val tabs = listOf("Courses", "Episodes", "Coupons", "User Access", "UPI QR")
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs.size) { index ->
                    val isSelected = selectedAdminTab == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) NeonCyan else Color(0x221E293B))
                            .border(1.dp, if (isSelected) NeonCyan else FrostedBorder, RoundedCornerShape(12.dp))
                            .clickable { selectedAdminTab = index }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tabs[index],
                            color = if (isSelected) DarkBackground else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tab Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp)
            ) {
                when (selectedAdminTab) {
                    0 -> AdminCoursesTab(
                        viewModel = viewModel,
                        courses = allCourses,
                        onNavigateToEpisodes = { courseId ->
                            viewModel.setAdminSelectedCourse(courseId)
                            selectedAdminTab = 1
                        }
                    )
                    1 -> AdminEpisodesTab(
                        viewModel = viewModel,
                        courses = allCourses,
                        initialCourseId = adminSelectedCourseId
                    )
                    2 -> AdminCouponsTab(viewModel = viewModel, coupons = allCoupons)
                    3 -> AdminUserAccessTab(viewModel = viewModel, paymentRequests = paymentRequests, allAccess = allAccess, courses = allCourses)
                    4 -> AdminUpiTab(viewModel = viewModel, currentUpi = upiId, currentName = upiName)
                }
            }
        }
    }
}

// --- Tab 1: Course Management ---
@Composable
fun AdminCoursesTab(
    viewModel: CourseViewModel,
    courses: List<Course>,
    onNavigateToEpisodes: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isAddingCourse by remember { mutableStateOf(false) }

    // Course fields
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("499") }
    var originalPriceText by remember { mutableStateOf("1999") }
    var category by remember { mutableStateOf("Android Dev") }
    var demoUrl by remember { mutableStateOf("") }
    var thumbUrl by remember { mutableStateOf("") }
    var qrCodeUrl by remember { mutableStateOf("") }
    var defaultAccessCode by remember { mutableStateOf("") }

    // Optional Episode 1 during creation
    var includeFirstEpisode by remember { mutableStateOf(false) }
    var ep1Title by remember { mutableStateOf("") }
    var ep1VideoUrl by remember { mutableStateOf("") }
    var ep1Duration by remember { mutableStateOf("15:00") }
    var ep1IsPreview by remember { mutableStateOf(true) }

    // Quick Add Episode Dialog state
    var quickAddEpisodeCourse by remember { mutableStateOf<Course?>(null) }
    var quickEpTitle by remember { mutableStateOf("") }
    var quickEpVideoUrl by remember { mutableStateOf("") }
    var quickEpDuration by remember { mutableStateOf("18:00") }
    var quickEpIsPreview by remember { mutableStateOf(false) }

    // Edit Master Code Dialog state
    var editingCodeCourse by remember { mutableStateOf<Course?>(null) }
    var newCodeInput by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            qrCodeUrl = uri.toString()
            Toast.makeText(context, "Payment QR selected from gallery! 📸", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 40.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Course Library (${courses.size})",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            GlossyButton(
                text = if (isAddingCourse) "Close Form" else "+ Add New Course",
                onClick = { isAddingCourse = !isAddingCourse },
                gradient = if (isAddingCourse) Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF1E293B))) else GlossyCyanVioletGradient,
                textColor = if (isAddingCourse) TextPrimary else DarkBackground,
                modifier = Modifier.height(38.dp)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Add Course Form
        AnimatedVisibility(visible = isAddingCourse) {
            GlossyCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                borderColor = NeonCyan.copy(alpha = 0.6f),
                borderWidth = 1.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🚀 Create & Publish New Video Course",
                        color = NeonCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Fill in the details below. Once published, all users will see this course immediately!",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    GlossyTextField(
                        value = title,
                        onValueChange = { title = it },
                        placeholder = "Course Title * (e.g. Master Full Stack & AI)"
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    GlossyTextField(
                        value = description,
                        onValueChange = { description = it },
                        placeholder = "Course Description",
                        singleLine = false
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlossyTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            placeholder = "Sale Price ₹",
                            modifier = Modifier.weight(1f)
                        )
                        GlossyTextField(
                            value = originalPriceText,
                            onValueChange = { originalPriceText = it },
                            placeholder = "Original Price ₹",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Category chips
                    Text("Category:", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    val sampleCategories = listOf("Android Dev", "Full Stack", "AI & Cloud", "Web Dev", "Python")
                    LazyRow(
                        modifier = Modifier.padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(sampleCategories) { cat ->
                            val isSel = category.equals(cat, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) NeonCyan else Color(0x221E293B))
                                    .clickable { category = cat }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(cat, color = if (isSel) DarkBackground else TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    GlossyTextField(
                        value = category,
                        onValueChange = { category = it },
                        placeholder = "Category Name"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    GlossyTextField(
                        value = demoUrl,
                        onValueChange = { demoUrl = it },
                        placeholder = "Demo YouTube Link (e.g. https://youtu.be/...)"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    GlossyTextField(
                        value = thumbUrl,
                        onValueChange = { thumbUrl = it },
                        placeholder = "Thumbnail Image URL (Optional)"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // QR Code Selection from Gallery or URL
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlossyTextField(
                            value = qrCodeUrl,
                            onValueChange = { qrCodeUrl = it },
                            placeholder = "Course QR Image URL or Gallery",
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, RadiantGold.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                .background(Color(0x33F59E0B))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Image, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("QR Gallery", color = RadiantGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    GlossyTextField(
                        value = defaultAccessCode,
                        onValueChange = { defaultAccessCode = it },
                        placeholder = "Master Access Code for New Users (e.g. ANDR-100)"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Optional first episode inclusion
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x221E293B))
                            .clickable { includeFirstEpisode = !includeFirstEpisode }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (includeFirstEpisode) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = null,
                            tint = if (includeFirstEpisode) NeonCyan else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (includeFirstEpisode) "Adding Episode 1 with this course" else "+ Add Episode 1 directly now",
                            color = if (includeFirstEpisode) NeonCyan else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (includeFirstEpisode) {
                        Spacer(modifier = Modifier.height(8.dp))
                        GlossyTextField(value = ep1Title, onValueChange = { ep1Title = it }, placeholder = "Episode 1 Title (e.g. Course Intro)")
                        Spacer(modifier = Modifier.height(6.dp))
                        GlossyTextField(value = ep1VideoUrl, onValueChange = { ep1VideoUrl = it }, placeholder = "Episode 1 YouTube Video URL")
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlossyTextField(value = ep1Duration, onValueChange = { ep1Duration = it }, placeholder = "Duration (e.g. 15:00)", modifier = Modifier.weight(1f))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (ep1IsPreview) Color(0x3310B981) else Color(0x221E293B))
                                    .clickable { ep1IsPreview = !ep1IsPreview }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (ep1IsPreview) "Preview: YES" else "Preview: NO", color = if (ep1IsPreview) EmeraldSuccess else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    GlossyButton(
                        text = "Publish Course & Broadcast 🚀",
                        onClick = {
                            if (title.isBlank()) {
                                Toast.makeText(context, "Please enter course title", Toast.LENGTH_SHORT).show()
                                return@GlossyButton
                            }
                            val price = priceText.toDoubleOrNull() ?: 499.0
                            val origPrice = originalPriceText.toDoubleOrNull() ?: 1499.0
                            viewModel.addNewCourse(
                                title = title,
                                description = description.ifBlank { "Comprehensive course by Master Aarif" },
                                price = price,
                                originalPrice = origPrice,
                                category = category.ifBlank { "Technology" },
                                thumbnailUrl = thumbUrl,
                                demoVideoUrl = demoUrl.ifBlank { "https://www.youtube.com/watch?v=fiz16n6W9k0" },
                                qrCodeUrl = qrCodeUrl,
                                defaultAccessCode = defaultAccessCode.trim().uppercase(),
                                initialEpisodeTitle = if (includeFirstEpisode) ep1Title else "",
                                initialEpisodeUrl = if (includeFirstEpisode) ep1VideoUrl else "",
                                initialEpisodeDuration = if (includeFirstEpisode) ep1Duration else "15:00",
                                initialEpisodeIsPreview = ep1IsPreview,
                                onSuccess = { created ->
                                    Toast.makeText(context, "Course \"${created.title}\" published successfully! 🎉", Toast.LENGTH_LONG).show()
                                    isAddingCourse = false
                                    title = ""
                                    description = ""
                                    qrCodeUrl = ""
                                    defaultAccessCode = ""
                                    ep1Title = ""
                                    ep1VideoUrl = ""
                                    includeFirstEpisode = false
                                }
                            )
                        },
                        icon = Icons.Default.Check,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // List Existing Courses
        if (courses.isEmpty()) {
            GlossyCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "No courses added yet. Tap '+ Add New Course' above to create your first course!",
                    color = TextMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        } else {
            courses.forEach { course ->
                GlossyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = course.title,
                                        color = TextPrimary,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = "₹${course.price.toInt()} (Reg ₹${course.originalPrice.toInt()}) • Category: ${course.category}",
                                    color = NeonCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Text(
                                    text = "Master Unlock Code: ${course.defaultAccessCode.ifBlank { "Auto-Gen" }}",
                                    color = RadiantGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                if (course.qrCodeUrl.isNotBlank()) {
                                    Text(
                                        text = "✓ Custom Payment QR Attached",
                                        color = EmeraldSuccess,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }

                            // Episode count badge
                            GlossyBadge(
                                text = "${course.episodeCount} Episodes",
                                backgroundColor = if (course.episodeCount > 0) Color(0x3310B981) else Color(0x33F43F5E),
                                borderColor = if (course.episodeCount > 0) EmeraldSuccess else CoralHot,
                                textColor = if (course.episodeCount > 0) EmeraldSuccess else CoralHot
                            )
                        }

                        if (course.episodeCount == 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "⚠️ No episodes uploaded yet for this course. Add episodes below to enable streaming!",
                                color = CoralHot,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Actions Row: + Add Episode, Manage Episodes, Edit Code, Delete
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Quick Add Episode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NeonCyan)
                                    .clickable {
                                        quickAddEpisodeCourse = course
                                        quickEpTitle = ""
                                        quickEpVideoUrl = ""
                                        quickEpDuration = "15:00"
                                        quickEpIsPreview = (course.episodeCount == 0)
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = DarkBackground, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("+ Add Episode", color = DarkBackground, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Full Episode Manager tab jump
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, AuroraViolet, RoundedCornerShape(10.dp))
                                    .background(Color(0x338B5CF6))
                                    .clickable { onNavigateToEpisodes(course.id) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Episodes List", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }

                            // Edit Master Code
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, RadiantGold, RoundedCornerShape(10.dp))
                                    .background(Color(0x22F59E0B))
                                    .clickable {
                                        editingCodeCourse = course
                                        newCodeInput = course.defaultAccessCode
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Edit Code", color = RadiantGold, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }

                            // Delete Course
                            IconButton(
                                onClick = {
                                    viewModel.deleteCourse(course.id)
                                    Toast.makeText(context, "\"${course.title}\" deleted", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Course",
                                    tint = CoralHot,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Quick Add Episode Dialog
    if (quickAddEpisodeCourse != null) {
        val targetCourse = quickAddEpisodeCourse!!
        androidx.compose.ui.window.Dialog(onDismissRequest = { quickAddEpisodeCourse = null }) {
            GlossyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonCyan,
                borderWidth = 1.5.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Add Episode to \"${targetCourse.title}\"",
                        color = NeonCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Next Episode #${targetCourse.episodeCount + 1}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    GlossyTextField(
                        value = quickEpTitle,
                        onValueChange = { quickEpTitle = it },
                        placeholder = "Episode Title (e.g. Jetpack Compose State)"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    GlossyTextField(
                        value = quickEpVideoUrl,
                        onValueChange = { quickEpVideoUrl = it },
                        placeholder = "YouTube Link (e.g. https://youtu.be/...)"
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlossyTextField(
                            value = quickEpDuration,
                            onValueChange = { quickEpDuration = it },
                            placeholder = "Duration (e.g. 18:30)",
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (quickEpIsPreview) Color(0x3310B981) else Color(0x221E293B))
                                .border(1.dp, if (quickEpIsPreview) EmeraldSuccess else FrostedBorder, RoundedCornerShape(12.dp))
                                .clickable { quickEpIsPreview = !quickEpIsPreview }
                                .padding(horizontal = 10.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (quickEpIsPreview) "Preview: YES" else "Preview: NO",
                                color = if (quickEpIsPreview) EmeraldSuccess else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, FrostedBorder, RoundedCornerShape(14.dp))
                                .clickable { quickAddEpisodeCourse = null }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Cancel", color = TextSecondary, fontSize = 13.sp)
                        }

                        GlossyButton(
                            text = "Save Episode 🎬",
                            onClick = {
                                if (quickEpTitle.isBlank()) {
                                    Toast.makeText(context, "Please enter episode title", Toast.LENGTH_SHORT).show()
                                    return@GlossyButton
                                }
                                val epNum = targetCourse.episodeCount + 1
                                viewModel.addEpisodeToCourse(
                                    courseId = targetCourse.id,
                                    courseTitle = targetCourse.title,
                                    episodeNumber = epNum,
                                    title = quickEpTitle,
                                    duration = quickEpDuration,
                                    videoUrl = quickEpVideoUrl.ifBlank { "https://www.youtube.com/watch?v=fiz16n6W9k0" },
                                    isFreePreview = quickEpIsPreview,
                                    onSuccess = {
                                        Toast.makeText(context, "Episode $epNum added! Stream is live 🚀", Toast.LENGTH_LONG).show()
                                        quickAddEpisodeCourse = null
                                    }
                                )
                            },
                            modifier = Modifier.weight(1.5f)
                        )
                    }
                }
            }
        }
    }

    // Edit Master Code Dialog
    if (editingCodeCourse != null) {
        val course = editingCodeCourse!!
        androidx.compose.ui.window.Dialog(onDismissRequest = { editingCodeCourse = null }) {
            GlossyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = RadiantGold,
                borderWidth = 1.5.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Change Access Code for New Users",
                        color = RadiantGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Course: ${course.title}",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    GlossyTextField(
                        value = newCodeInput,
                        onValueChange = { newCodeInput = it.uppercase() },
                        placeholder = "New Master Access Code (e.g. VIP-2025)"
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, FrostedBorder, RoundedCornerShape(14.dp))
                                .clickable { editingCodeCourse = null }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Cancel", color = TextSecondary, fontSize = 13.sp)
                        }

                        GlossyButton(
                            text = "Update Code ✓",
                            onClick = {
                                if (newCodeInput.isBlank()) {
                                    Toast.makeText(context, "Code cannot be empty", Toast.LENGTH_SHORT).show()
                                    return@GlossyButton
                                }
                                viewModel.updateCourseDefaultAccessCode(course.id, newCodeInput.trim().uppercase())
                                Toast.makeText(context, "Access code updated to $newCodeInput", Toast.LENGTH_SHORT).show()
                                editingCodeCourse = null
                            },
                            gradient = GlossyGoldenGradient,
                            textColor = DarkBackground,
                            modifier = Modifier.weight(1.5f)
                        )
                    }
                }
            }
        }
    }
}

// --- Tab 2: Episode by Episode Management ---
@Composable
fun AdminEpisodesTab(
    viewModel: CourseViewModel,
    courses: List<Course>,
    initialCourseId: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    if (courses.isEmpty()) {
        GlossyCard(modifier = Modifier.fillMaxWidth()) {
            Text("Please create a course first in the Courses tab.", color = TextMuted, modifier = Modifier.padding(20.dp))
        }
        return
    }

    var selectedCourseId by remember(courses) {
        val target = if (initialCourseId != null && courses.any { it.id == initialCourseId }) {
            initialCourseId
        } else {
            courses.first().id
        }
        mutableStateOf(target)
    }

    val selectedCourse = courses.find { it.id == selectedCourseId } ?: courses.first()

    val courseEpisodes by remember(selectedCourseId) {
        viewModel.repository.getEpisodesForCourse(selectedCourseId)
    }.collectAsState(initial = emptyList())

    var editingEpisodeId by remember { mutableStateOf<String?>(null) }
    var epNumberText by remember { mutableStateOf("${(courseEpisodes.size + 1)}") }
    var epTitle by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("18:30") }
    var videoUrl by remember { mutableStateOf("") }
    var isFreePreview by remember { mutableStateOf(false) }

    // Preview video dialog
    var previewEpisodeVideo by remember { mutableStateOf<com.aistudio.coursecreator.aarif.data.model.Episode?>(null) }

    // Automatically synchronize episode number when not editing
    LaunchedEffect(courseEpisodes.size, selectedCourseId, editingEpisodeId) {
        if (editingEpisodeId == null) {
            epNumberText = "${courseEpisodes.size + 1}"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 40.dp)
    ) {
        Text(
            text = "Select Course to Manage Episodes:",
            color = TextSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Course Selector Horizontal Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(courses) { c ->
                val isSelected = c.id == selectedCourseId
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) Color(0x3300E5FF) else Color(0x20FFFFFF))
                        .border(1.dp, if (isSelected) NeonCyan else FrostedBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            selectedCourseId = c.id
                            editingEpisodeId = null
                            epTitle = ""
                            videoUrl = ""
                            epNumberText = "${c.episodeCount + 1}"
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = c.title,
                            color = if (isSelected) NeonCyan else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) NeonCyan else Color(0x401E293B))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${c.episodeCount} eps",
                                color = if (isSelected) DarkBackground else TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Episode Upload / Edit Form
        GlossyCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = if (editingEpisodeId != null) RadiantGold.copy(alpha = 0.8f) else NeonCyan.copy(alpha = 0.5f),
            borderWidth = 1.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (editingEpisodeId != null) "Edit Episode for \"${selectedCourse.title}\""
                        else "Upload Episode to \"${selectedCourse.title}\"",
                        color = if (editingEpisodeId != null) RadiantGold else TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )

                    if (editingEpisodeId != null) {
                        Text(
                            text = "Cancel Edit",
                            color = CoralHot,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                editingEpisodeId = null
                                epTitle = ""
                                videoUrl = ""
                                epNumberText = "${courseEpisodes.size + 1}"
                            }
                        )
                    }
                }

                Text(
                    text = "🔒 YouTube direct link. Player controls, share, and YouTube redirects are automatically hidden for safety!",
                    color = NeonCyan,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlossyTextField(
                        value = epNumberText,
                        onValueChange = { epNumberText = it },
                        placeholder = "Ep #",
                        modifier = Modifier.width(90.dp)
                    )

                    GlossyTextField(
                        value = epTitle,
                        onValueChange = { epTitle = it },
                        placeholder = "Episode Title * (e.g. Kotlin Coroutines)",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlossyTextField(
                        value = durationText,
                        onValueChange = { durationText = it },
                        placeholder = "Duration (e.g. 22:15)",
                        modifier = Modifier.weight(1f)
                    )

                    // Free Preview Toggle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, FrostedBorder, RoundedCornerShape(14.dp))
                            .background(Color(0x221E293B))
                            .clickable { isFreePreview = !isFreePreview }
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isFreePreview) "Preview: YES" else "Preview: NO",
                            color = if (isFreePreview) NeonCyan else TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                GlossyTextField(
                    value = videoUrl,
                    onValueChange = { videoUrl = it },
                    placeholder = "YouTube Video URL (e.g. https://youtu.be/fiz16n6W9k0)"
                )

                Spacer(modifier = Modifier.height(16.dp))

                GlossyButton(
                    text = if (editingEpisodeId != null) "Save Episode Update ✓" else "Upload Episode & Notify Users 🔔",
                    onClick = {
                        if (epTitle.isBlank()) {
                            Toast.makeText(context, "Please enter episode title", Toast.LENGTH_SHORT).show()
                            return@GlossyButton
                        }
                        val epNum = epNumberText.toIntOrNull() ?: (courseEpisodes.size + 1)
                        if (editingEpisodeId != null) {
                            val updated = com.aistudio.coursecreator.aarif.data.model.Episode(
                                id = editingEpisodeId!!,
                                courseId = selectedCourse.id,
                                episodeNumber = epNum,
                                title = epTitle.trim(),
                                duration = durationText.ifBlank { "15:00" },
                                videoUrl = videoUrl.ifBlank { "https://www.youtube.com/watch?v=fiz16n6W9k0" },
                                isFreePreview = isFreePreview
                            )
                            viewModel.updateEpisode(updated)
                            Toast.makeText(context, "Episode updated successfully! ✨", Toast.LENGTH_SHORT).show()
                            editingEpisodeId = null
                        } else {
                            viewModel.addEpisodeToCourse(
                                courseId = selectedCourse.id,
                                courseTitle = selectedCourse.title,
                                episodeNumber = epNum,
                                title = epTitle,
                                duration = durationText,
                                videoUrl = videoUrl.ifBlank { "https://www.youtube.com/watch?v=fiz16n6W9k0" },
                                isFreePreview = isFreePreview,
                                onSuccess = {
                                    Toast.makeText(context, "Episode $epNum uploaded! Users notified 🚀", Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                        epTitle = ""
                        videoUrl = ""
                    },
                    gradient = if (editingEpisodeId != null) GlossyGoldenGradient else GlossyBluePurpleGradient,
                    textColor = if (editingEpisodeId != null) DarkBackground else TextPrimary,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Existing Episodes of this course with Edit & Delete options
        Text(
            text = "Existing Episodes for \"${selectedCourse.title}\" (${courseEpisodes.size}):",
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (courseEpisodes.isEmpty()) {
            GlossyCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "No episodes uploaded for this course yet. Use the upload form above to add Episode 1!",
                    color = TextMuted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            courseEpisodes.forEach { ep ->
                GlossyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Ep ${ep.episodeNumber}: ${ep.title}",
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                if (ep.isFreePreview) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0x3310B981))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("FREE PREVIEW", color = EmeraldSuccess, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Text(
                                text = "${ep.duration} • Link: ${ep.videoUrl.take(35)}...",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Test Play
                            IconButton(
                                onClick = { previewEpisodeVideo = ep },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Test Play",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            // Edit
                            IconButton(
                                onClick = {
                                    editingEpisodeId = ep.id
                                    epNumberText = "${ep.episodeNumber}"
                                    epTitle = ep.title
                                    durationText = ep.duration
                                    videoUrl = ep.videoUrl
                                    isFreePreview = ep.isFreePreview
                                    Toast.makeText(context, "Editing Ep ${ep.episodeNumber}", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit",
                                    tint = RadiantGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            // Delete
                            IconButton(
                                onClick = {
                                    viewModel.deleteEpisode(ep.id, selectedCourse.id)
                                    Toast.makeText(context, "Episode removed", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = CoralHot,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Video Test Preview Dialog for Admin
    if (previewEpisodeVideo != null) {
        val ep = previewEpisodeVideo!!
        androidx.compose.ui.window.Dialog(onDismissRequest = { previewEpisodeVideo = null }) {
            GlossyCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = NeonCyan,
                borderWidth = 1.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Testing: Ep ${ep.episodeNumber}",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { previewEpisodeVideo = null }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    com.aistudio.coursecreator.aarif.ui.components.GlossyVideoPlayer(
                        videoUrl = ep.videoUrl,
                        title = ep.title,
                        thumbnailUrl = "",
                        videoDuration = ep.duration
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "✓ Zero YouTube UI, controls completely shielded from user extraction.",
                        color = EmeraldSuccess,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// --- Tab 3: Coupon Codes Management ---
@Composable
fun AdminCouponsTab(
    viewModel: CourseViewModel,
    coupons: List<com.aistudio.coursecreator.aarif.data.model.Coupon>
) {
    val context = LocalContext.current
    var code by remember { mutableStateOf("") }
    var discountPercentText by remember { mutableStateOf("50") }
    var desc by remember { mutableStateOf("Special Launch Discount") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 40.dp)
    ) {
        // Create Coupon Form
        GlossyCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = RadiantGold.copy(alpha = 0.5f),
            borderWidth = 1.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Create & Approve Discount Coupon",
                    color = RadiantGold,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Users can enter this code in the payment window to get instant discounts.",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlossyTextField(
                        value = code,
                        onValueChange = { code = it },
                        placeholder = "Code (e.g. FLAT60)",
                        modifier = Modifier.weight(1.3f)
                    )

                    GlossyTextField(
                        value = discountPercentText,
                        onValueChange = { discountPercentText = it },
                        placeholder = "% Off",
                        modifier = Modifier.weight(0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                GlossyTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    placeholder = "Coupon Description (e.g. 50% Off for Aarif VIPs)"
                )

                Spacer(modifier = Modifier.height(14.dp))

                GlossyButton(
                    text = "Create & Activate Coupon",
                    onClick = {
                        if (code.isBlank()) {
                            Toast.makeText(context, "Please enter coupon code", Toast.LENGTH_SHORT).show()
                            return@GlossyButton
                        }
                        val pct = discountPercentText.toIntOrNull() ?: 20
                        viewModel.createCoupon(code, pct, desc)
                        Toast.makeText(context, "Coupon $code Activated!", Toast.LENGTH_SHORT).show()
                        code = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Active Coupons (${coupons.size})",
            color = TextPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        coupons.forEach { coupon ->
            GlossyCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = coupon.code,
                            color = NeonCyan,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = if (coupon.discountPercent > 0) "${coupon.discountPercent}% OFF • ${coupon.description}"
                            else "₹${coupon.discountAmount.toInt()} OFF • ${coupon.description}",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }

                    GlossyBadge(
                        text = if (coupon.isActive) "APPROVED" else "DISABLED",
                        backgroundColor = if (coupon.isActive) Color(0x3310B981) else Color(0x33F43F5E),
                        borderColor = if (coupon.isActive) EmeraldSuccess else CoralHot,
                        textColor = if (coupon.isActive) EmeraldSuccess else CoralHot
                    )
                }
            }
        }
    }
}

// --- Tab 4: User Access, Secret Codes & Lock/Unlock ---
@Composable
fun AdminUserAccessTab(
    viewModel: CourseViewModel,
    paymentRequests: List<com.aistudio.coursecreator.aarif.data.model.PaymentRequest>,
    allAccess: List<com.aistudio.coursecreator.aarif.data.model.UserCourseAccess>,
    courses: List<Course>
) {
    val context = LocalContext.current

    var selectedCourseForCode by remember { mutableStateOf(courses.firstOrNull()?.id ?: "") }
    val currentSelectedCourse = courses.find { it.id == selectedCourseForCode } ?: courses.firstOrNull()
    var masterCodeInput by remember { mutableStateOf(currentSelectedCourse?.defaultAccessCode ?: "") }

    LaunchedEffect(selectedCourseForCode) {
        masterCodeInput = currentSelectedCourse?.defaultAccessCode ?: ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 40.dp)
    ) {
        // --- 1. Master Code Management for New Users ---
        if (courses.isNotEmpty()) {
            GlossyCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                borderColor = RadiantGold.copy(alpha = 0.5f),
                borderWidth = 1.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Change Access Code for New Users 🔑",
                        color = RadiantGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Set or update the master secret code that unlocks this course for new buyers.",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                    )

                    // Horizontal chips to pick course
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(courses) { c ->
                            val isSelected = c.id == selectedCourseForCode
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) RadiantGold else Color(0x221E293B))
                                    .border(1.dp, if (isSelected) RadiantGold else FrostedBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        selectedCourseForCode = c.id
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = c.title,
                                    color = if (isSelected) DarkBackground else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlossyTextField(
                            value = masterCodeInput,
                            onValueChange = { masterCodeInput = it },
                            placeholder = "Secret Code (e.g. ANDR-2026)",
                            modifier = Modifier.weight(1f)
                        )

                        GlossyButton(
                            text = "Save Code",
                            onClick = {
                                if (currentSelectedCourse != null) {
                                    viewModel.updateCourseDefaultAccessCode(
                                        currentSelectedCourse.id,
                                        masterCodeInput
                                    )
                                    Toast.makeText(
                                        context,
                                        "Master code updated to $masterCodeInput for ${currentSelectedCourse.title}!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            gradient = GlossyGoldenGradient,
                            textColor = DarkBackground,
                            modifier = Modifier.height(52.dp)
                        )
                    }
                }
            }
        }

        Text(
            text = "Course Access & Payment Requests",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Admin can set unique secret code per user/course and manually lock or unlock courses.",
            color = TextSecondary,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
        )

        // Pending Payment Alerts
        if (paymentRequests.isNotEmpty()) {
            Text(
                text = "Recent Payments Received (${paymentRequests.size}):",
                color = RadiantGold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            paymentRequests.take(6).forEach { req ->
                GlossyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    borderColor = RadiantGold.copy(alpha = 0.5f),
                    borderWidth = 1.dp
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = req.userName,
                                color = TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Paid ₹${req.amountPaid.toInt()}",
                                color = NeonCyan,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "${req.userEmail} • Course: ${req.courseTitle}",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Generated Secret Code: ${req.assignedCode}",
                                color = RadiantGold,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )

                            // Quick Unlock Button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x3310B981))
                                    .border(1.dp, EmeraldSuccess, RoundedCornerShape(8.dp))
                                    .clickable {
                                        viewModel.toggleUserCourseAccess(
                                            userId = req.userId,
                                            userEmail = req.userEmail,
                                            courseId = req.courseId,
                                            unlock = true,
                                            customCode = req.assignedCode
                                        )
                                        Toast.makeText(context, "Course Unlocked for ${req.userName}!", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Unlock Now", color = EmeraldSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // All User Access Entries (Direct Lock/Unlock Toggles)
        Text(
            text = "Manage User Course Access Toggles:",
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (allAccess.isEmpty()) {
            Text("No user accesses registered yet.", color = TextMuted, fontSize = 12.sp)
        } else {
            allAccess.forEach { access ->
                val course = courses.find { it.id == access.courseId }
                GlossyCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = course?.title ?: access.courseId,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = "User: ${access.userEmail}",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Code: ${access.accessCode}",
                                color = NeonCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Direct Lock / Unlock Toggle
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (access.isUnlocked) "UNLOCKED" else "LOCKED",
                                color = if (access.isUnlocked) EmeraldSuccess else CoralHot,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = access.isUnlocked,
                                onCheckedChange = { isChecked ->
                                    viewModel.toggleUserCourseAccess(
                                        userId = access.userId,
                                        userEmail = access.userEmail,
                                        courseId = access.courseId,
                                        unlock = isChecked,
                                        customCode = access.accessCode
                                    )
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = EmeraldSuccess,
                                    checkedTrackColor = Color(0x3310B981),
                                    uncheckedThumbColor = CoralHot,
                                    uncheckedTrackColor = Color(0x33F43F5E)
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- Tab 5: Payment QR Settings ---
@Composable
fun AdminUpiTab(
    viewModel: CourseViewModel,
    currentUpi: String,
    currentName: String
) {
    val context = LocalContext.current
    var upiInput by remember { mutableStateOf(currentUpi) }
    var nameInput by remember { mutableStateOf(currentName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 40.dp)
    ) {
        GlossyCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = RadiantGold.copy(alpha = 0.5f),
            borderWidth = 1.dp
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "Configure UPI Payment Gateway",
                    color = RadiantGold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "This UPI ID is rendered in the user checkout QR and copy button.",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp)
                )

                GlossyTextField(
                    value = upiInput,
                    onValueChange = { upiInput = it },
                    placeholder = "Receiver UPI ID (e.g. alhamdulillah227498@okaxis)"
                )

                Spacer(modifier = Modifier.height(10.dp))

                GlossyTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    placeholder = "Receiver Business Name (e.g. Aarif Course Academy)"
                )

                Spacer(modifier = Modifier.height(18.dp))

                GlossyButton(
                    text = "Save UPI Configuration",
                    onClick = {
                        viewModel.repository.updateUpiDetails(upiInput.trim(), nameInput.trim())
                        Toast.makeText(context, "UPI Details Updated Successfully!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
