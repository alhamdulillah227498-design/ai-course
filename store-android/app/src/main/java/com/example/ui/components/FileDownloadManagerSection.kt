package com.example.ui.components

import com.example.ui.theme.AppColors

import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DownloadQueueItem
import com.example.data.model.DownloadStatus
import com.example.ui.viewmodel.AppViewModel

// Theme colors matching the HTML specification
private val BgDark = Color(0xFF0F172A)
private val CardBg = Color(0xFF1E293B)
private val BorderSlate = Color(0xFF334155)
private val InputBorder = Color(0xFF475569)
private val SkyPrimary = Color(0xFF38BDF8)
private val SkyHover = Color(0xFF0EA5E9)
private val TextMain = Color(0xFFE2E8F0)
private val TextMuted = Color(0xFF94A3B8)
private val StatusOk = Color(0xFF4ADE80)
private val StatusErr = Color(0xFFF87171)
private val StatusInfo = Color(0xFFFACC15)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FileDownloadManagerSection(
    viewModel: AppViewModel,
    isAdminMode: Boolean = true,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val downloadQueue by viewModel.downloadQueue.collectAsState()

    var urlInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }

    val isGoogleDriveLink = remember(urlInput) {
        val u = urlInput.trim().lowercase()
        u.contains("drive.google.com") || u.contains("docs.google.com")
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AppColors.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Heading
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "📥 File Download Manager",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = SkyPrimary,
                        modifier = Modifier.testTag("download_manager_title")
                    )
                    Text(
                        text = if (isAdminMode) {
                            "Direct Download Link Converter & Background Queue"
                        } else {
                            "Download Course Files, Notes & APK Packages"
                        },
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }

                if (downloadQueue.isNotEmpty()) {
                    TextButton(
                        onClick = { viewModel.clearCompletedDownloads() },
                        colors = ButtonDefaults.textButtonColors(contentColor = TextMuted)
                    ) {
                        Icon(Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear Done", fontSize = 12.sp)
                    }
                }
            }
        }

        // CARD 1: Admin Download Link Add karo
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSlate, RoundedCornerShape(12.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isAdminMode) "Admin: Download Link Add karo" else "Add Download Link",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMain
                        )
                        IconButton(
                            onClick = {
                                val text = clipboardManager.getText()?.text
                                if (!text.isNullOrBlank()) {
                                    urlInput = text.trim()
                                }
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                Icons.Default.ContentPaste,
                                contentDescription = "Paste from clipboard",
                                tint = SkyPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // URL Input
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        placeholder = {
                            Text(
                                "https://example.com/file.pdf ya Google Drive link",
                                color = TextMuted,
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        trailingIcon = {
                            if (urlInput.isNotEmpty()) {
                                IconButton(onClick = { urlInput = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = BgDark,
                            unfocusedContainerColor = BgDark,
                            focusedBorderColor = SkyPrimary,
                            unfocusedBorderColor = InputBorder,
                            focusedTextColor = TextMain,
                            unfocusedTextColor = TextMain
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("download_url_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Optional File Name Input
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = {
                            Text(
                                "filename.pdf (optional)",
                                color = TextMuted,
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        trailingIcon = {
                            if (nameInput.isNotEmpty()) {
                                IconButton(onClick = { nameInput = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear", tint = TextMuted)
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = BgDark,
                            unfocusedContainerColor = BgDark,
                            focusedBorderColor = SkyPrimary,
                            unfocusedBorderColor = InputBorder,
                            focusedTextColor = TextMain,
                            unfocusedTextColor = TextMain
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("download_name_input")
                    )

                    // Google Drive Live Detection Notice
                    AnimatedVisibility(visible = isGoogleDriveLink) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(top = 10.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF0C4A6E).copy(alpha = 0.5f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = SkyPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "⚡ Google Drive link detected! Will auto-convert to direct uc?export=download stream.",
                                fontSize = 11.sp,
                                color = SkyPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Add & Download Button
                    Button(
                        onClick = {
                            if (urlInput.isBlank()) {
                                viewModel.showToast("URL daalo")
                                return@Button
                            }
                            val addedUrl = urlInput.trim()
                            val addedName = nameInput.trim().ifEmpty { null }
                            viewModel.addDownloadQueueItem(
                                rawUrl = addedUrl,
                                customName = addedName,
                                autoStart = true
                            )
                            urlInput = ""
                            nameInput = ""
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SkyPrimary,
                            contentColor = BgDark
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("add_download_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = BgDark)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "➕ Add & Download",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Quick Presets / Test Chips
                    Text(
                        text = "Quick Test Links:",
                        fontSize = 11.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = false,
                            onClick = {
                                urlInput = "https://drive.google.com/file/d/1BxiMVs0XRA5nFMdKvBdBZjgmUUqptlbs/view?usp=sharing"
                                nameInput = "google_drive_sample.pdf"
                            },
                            label = { Text("Google Drive Sample", fontSize = 11.sp, color = SkyPrimary) },
                            colors = FilterChipDefaults.filterChipColors(containerColor = BgDark)
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                urlInput = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf"
                                nameInput = "creator_handbook.pdf"
                            },
                            label = { Text("Direct PDF", fontSize = 11.sp, color = SkyPrimary) },
                            colors = FilterChipDefaults.filterChipColors(containerColor = BgDark)
                        )
                        FilterChip(
                            selected = false,
                            onClick = {
                                urlInput = "https://picsum.photos/800/600"
                                nameInput = "course_thumbnail.jpg"
                            },
                            label = { Text("HD Image", fontSize = 11.sp, color = SkyPrimary) },
                            colors = FilterChipDefaults.filterChipColors(containerColor = BgDark)
                        )
                    }
                }
            }
        }

        // CARD 2: Download Queue Heading
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Download Queue (${downloadQueue.size})",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMain
                )
                if (downloadQueue.isNotEmpty()) {
                    Text(
                        text = "Auto-saved to Downloads folder",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }
        }

        // Empty state
        if (downloadQueue.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderSlate, RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Download,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Download queue is empty",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextMain
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add any PDF, APK, Google Drive, or media link above to start downloading.",
                            fontSize = 12.sp,
                            color = TextMuted,
                            lineHeight = 16.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(downloadQueue, key = { it.id }) { item ->
                DownloadQueueCard(
                    item = item,
                    viewModel = viewModel,
                    context = context,
                    clipboardManager = clipboardManager
                )
            }
        }
    }
}

@Composable
private fun DownloadQueueCard(
    item: DownloadQueueItem,
    viewModel: AppViewModel,
    context: Context,
    clipboardManager: androidx.compose.ui.platform.ClipboardManager
) {
    val isActive = item.status == DownloadStatus.PREPARING ||
            item.status == DownloadStatus.FETCHING ||
            item.status == DownloadStatus.SAVING

    Card(
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderSlate, RoundedCornerShape(10.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Raw URL with copy button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.rawUrl,
                    fontSize = 12.sp,
                    color = TextMuted,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(item.rawUrl))
                        viewModel.showToast("URL copied")
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.ContentCopy,
                        contentDescription = "Copy URL",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            // Google Drive Converted Pill
            if (item.isGoogleDrive) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF0369A1).copy(alpha = 0.3f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "⚡ Converted Google Drive uc?export=download",
                        fontSize = 10.sp,
                        color = SkyPrimary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // File Name + Status
            Text(
                text = item.fileName.ifEmpty { "File" },
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextMain
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Status display with exact classes & colors from HTML snippet:
            // .ok -> #4ade80, .err -> #f87171, .info -> #facc15
            val statusColor = when (item.status) {
                DownloadStatus.COMPLETED -> StatusOk
                DownloadStatus.ERROR -> StatusErr
                DownloadStatus.FALLBACK_BROWSER -> StatusInfo
                DownloadStatus.PREPARING, DownloadStatus.FETCHING, DownloadStatus.SAVING -> StatusInfo
                DownloadStatus.IDLE -> TextMuted
            }

            Text(
                text = item.statusMessage,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = statusColor,
                lineHeight = 16.sp
            )

            // Progress bar if active
            if (isActive) {
                Spacer(modifier = Modifier.height(8.dp))
                if (item.progress >= 0f) {
                    LinearProgressIndicator(
                        progress = { item.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = SkyPrimary,
                        trackColor = BorderSlate,
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = SkyPrimary,
                        trackColor = BorderSlate,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Main Download / Download Again Button
                Button(
                    onClick = {
                        viewModel.startDownload(item.id)
                    },
                    enabled = !isActive,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SkyPrimary,
                        contentColor = BgDark,
                        disabledContainerColor = SkyPrimary.copy(alpha = 0.5f),
                        disabledContentColor = BgDark.copy(alpha = 0.7f)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = when {
                            isActive -> "Downloading..."
                            item.status == DownloadStatus.COMPLETED -> "⬇️ Download again"
                            item.status == DownloadStatus.ERROR -> "🔄 Retry download"
                            else -> "⬇️ Download"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // If completed and file exists, show Open File button
                if (item.status == DownloadStatus.COMPLETED && !item.localFilePath.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = {
                            viewModel.openDownloadedFile(context, item)
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = StatusOk
                        ),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusOk),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            Icons.Default.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Open File", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                // Fallback / Open in browser button
                OutlinedButton(
                    onClick = {
                        viewModel.openDownloadInBrowser(context, item)
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = TextMuted
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        Icons.Default.OpenInBrowser,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Browser", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.weight(1f))

                // Delete button
                IconButton(
                    onClick = {
                        viewModel.removeDownloadItem(item.id)
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Remove",
                        tint = StatusErr.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
