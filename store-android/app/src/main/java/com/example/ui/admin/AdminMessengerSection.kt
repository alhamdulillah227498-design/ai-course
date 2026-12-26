package com.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import com.example.ui.theme.AppColors
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SupportChatMessage
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMessengerSection(viewModel: AppViewModel) {
    val allMessagesMap by viewModel.supportMessages.collectAsState()
    val payments by viewModel.payments.collectAsState()

    // Determine premium users from approved payments
    val approvedUserIds = remember(payments) {
        payments.filter { it.status.equals("APPROVED", ignoreCase = true) }.map { it.userId }.toSet()
    }
    val approvedUserEmails = remember(payments) {
        payments.filter { it.status.equals("APPROVED", ignoreCase = true) }.map { it.userEmail.lowercase() }.toSet()
    }

    var selectedUserId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var readThreadIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    if (selectedUserId == null) {
        // --- THREADS LIST VIEW ---
        val threadList = remember(allMessagesMap, searchQuery, approvedUserIds, approvedUserEmails, readThreadIds) {
            allMessagesMap.entries.mapNotNull { (uId, msgs) ->
                if (msgs.isEmpty()) return@mapNotNull null
                val lastMsg = msgs.last()
                val userMsg = msgs.firstOrNull { !it.isFromAdmin } ?: msgs.first()
                val isPremium = lastMsg.isUserPremium ||
                        userMsg.isUserPremium ||
                        approvedUserIds.contains(uId) ||
                        approvedUserEmails.contains(userMsg.senderEmail.lowercase())
                val name = userMsg.senderName.ifEmpty { "Student ($uId)" }
                val email = userMsg.senderEmail

                val match = searchQuery.isBlank() ||
                        name.contains(searchQuery, ignoreCase = true) ||
                        email.contains(searchQuery, ignoreCase = true) ||
                        lastMsg.message.contains(searchQuery, ignoreCase = true)

                val rawUnread = msgs.count { !it.isFromAdmin }
                val finalUnread = if (readThreadIds.contains(uId)) 0 else rawUnread

                if (match) {
                    ChatThreadItem(
                        userId = uId,
                        userName = name,
                        userEmail = email,
                        isPremium = isPremium,
                        lastMessage = lastMsg.message,
                        lastTimestamp = lastMsg.timestamp,
                        unreadCount = finalUnread
                    )
                } else null
            }.sortedByDescending { it.lastTimestamp }
        }

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Header card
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Email, contentDescription = null, tint = BrandPrimary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Messenger Support",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFEDE9FE), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${threadList.size} Active Chats",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by user name or email...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (threadList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No user conversations yet.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(threadList, key = { it.userId }) { thread ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedUserId = thread.userId
                                    readThreadIds = readThreadIds + thread.userId
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Avatar
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .background(
                                            if (thread.isPremium) Color(0xFFFEF3C7) else Color(0xFFF1F5F9),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = if (thread.isPremium) Color(0xFFD97706) else Color(0xFF64748B),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = thread.userName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = TextMain
                                        )
                                        if (thread.isPremium) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(Color(0xFFFEF3C7), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(11.dp))
                                                    Spacer(modifier = Modifier.width(2.dp))
                                                    Text("Premium", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                                                }
                                            }
                                        }
                                    }
                                    if (thread.userEmail.isNotEmpty()) {
                                        Text(
                                            text = thread.userEmail,
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = thread.lastMessage,
                                        fontSize = 12.sp,
                                        color = Color(0xFF334155),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Column(horizontalAlignment = Alignment.End) {
                                    val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(thread.lastTimestamp))
                                    Text(
                                        text = timeStr,
                                        fontSize = 10.sp,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    if (thread.unreadCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .background(BrandPrimary, CircleShape)
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "${thread.unreadCount}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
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
    } else {
        // --- ACTIVE CHAT CONVERSATION VIEW (ADMIN) ---
        val uId = selectedUserId!!
        val msgs = allMessagesMap[uId] ?: emptyList()
        val userMsg = msgs.firstOrNull { !it.isFromAdmin } ?: msgs.firstOrNull()
        val isPremium = userMsg?.isUserPremium == true ||
                approvedUserIds.contains(uId) ||
                (userMsg != null && approvedUserEmails.contains(userMsg.senderEmail.lowercase()))
        val name = userMsg?.senderName?.ifEmpty { "Student ($uId)" } ?: "Student"
        val email = userMsg?.senderEmail ?: ""

        var adminReplyText by remember { mutableStateOf("") }
        val chatListState = rememberLazyListState()

        LaunchedEffect(msgs.size) {
            if (msgs.isNotEmpty()) {
                try {
                    chatListState.animateScrollToItem(msgs.size - 1)
                } catch (_: Exception) {}
            }
        }

        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))) {
            // Chat Header
            Surface(
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedUserId = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextMain)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextMain
                            )
                            if (isPremium) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFFEF3C7), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text("Premium", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                                    }
                                }
                            }
                        }
                        if (email.isNotEmpty()) {
                            Text(text = email, fontSize = 11.sp, color = TextSecondary)
                        }
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = chatListState,
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = msgs,
                    key = { msg -> msg.id.ifEmpty { "${msg.senderUid}_${msg.timestamp}_${msg.hashCode()}" } }
                ) { msg ->
                    val isAdminMsg = msg.isFromAdmin
                    val timeStr = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(msg.timestamp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isAdminMsg) Arrangement.End else Arrangement.Start
                    ) {
                        Column(
                            horizontalAlignment = if (isAdminMsg) Alignment.End else Alignment.Start,
                            modifier = Modifier.widthIn(max = 290.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 16.dp,
                                            topEnd = 16.dp,
                                            bottomStart = if (isAdminMsg) 16.dp else 4.dp,
                                            bottomEnd = if (isAdminMsg) 4.dp else 16.dp
                                        )
                                    )
                                    .background(if (isAdminMsg) BrandPrimary else Color.White)
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Column {
                                    if (!isAdminMsg) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = name,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF334155)
                                            )
                                            if (isPremium) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("⭐ Premium", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(3.dp))
                                    }
                                    Text(
                                        text = msg.message,
                                        fontSize = 14.sp,
                                        color = if (isAdminMsg) Color.White else TextMain,
                                        lineHeight = 20.sp
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = timeStr,
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                                if (isAdminMsg) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Admin Input Bar (Admin can send unlimited consecutive messages!)
            Surface(
                color = Color.White,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = adminReplyText,
                        onValueChange = { adminReplyText = it },
                        placeholder = { Text("Reply as Admin...", fontSize = 13.sp) },
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = if (AppColors.isDark) Color(0xFF33334D) else Color(0xFFE2E8F0),
                            focusedContainerColor = if (AppColors.isDark) Color(0xFF1E1E34) else Color(0xFFF8FAFC),
                            unfocusedContainerColor = if (AppColors.isDark) Color(0xFF1E1E34) else Color(0xFFF8FAFC),
                            focusedTextColor = AppColors.textPrimary,
                            unfocusedTextColor = AppColors.textPrimary,
                            focusedPlaceholderColor = AppColors.textSecondary,
                            unfocusedPlaceholderColor = AppColors.textSecondary
                        ),
                        maxLines = 4,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    val canSend = adminReplyText.isNotBlank()

                    IconButton(
                        onClick = {
                            if (canSend) {
                                val reply = adminReplyText
                                adminReplyText = ""
                                viewModel.sendAdminChatMessage(uId, reply)
                            }
                        },
                        enabled = canSend,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (canSend) BrandPrimary else Color(0xFFCBD5E1))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class ChatThreadItem(
    val userId: String,
    val userName: String,
    val userEmail: String,
    val isPremium: Boolean,
    val lastMessage: String,
    val lastTimestamp: Long,
    val unreadCount: Int
)
