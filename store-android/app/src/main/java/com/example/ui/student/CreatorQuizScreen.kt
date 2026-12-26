package com.example.ui.student

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.firebase.AuthState
import com.example.data.model.CreatorQuizQuestion
import com.example.data.quiz.CreatorQuizManager
import com.example.data.quiz.QuizResult
import com.example.data.quiz.QuizStatus
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AppColors
import com.example.ui.theme.AccentSuccess
import com.example.ui.theme.BrandDeepIndigo
import com.example.ui.theme.BrandPrimary
import com.example.ui.theme.BrandPurple
import com.example.ui.theme.liquidGlassFrost
import com.example.ui.theme.TextMain
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorQuizScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit
) {
    val authState by viewModel.authState.collectAsState()
    val userId = (authState as? AuthState.Authenticated)?.user?.uid ?: ""
    val userPoints by viewModel.userQuizPoints.collectAsState()

    var quizStatus by remember { mutableStateOf<QuizStatus?>(null) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var resultState by remember { mutableStateOf<QuizResult?>(null) }
    var countdownSeconds by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    // Function to reload next question
    fun loadNextQuestion() {
        selectedOptionIndex = null
        resultState = null
        countdownSeconds = 0
        quizStatus = CreatorQuizManager.getNextQuestion(viewModel.localStore, userId)
        viewModel.refreshUserQuizPoints()
    }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            loadNextQuestion()
        }
    }

    // Auto-advance countdown timer
    LaunchedEffect(countdownSeconds) {
        if (countdownSeconds > 0) {
            delay(1000)
            countdownSeconds -= 1
            if (countdownSeconds == 0) {
                loadNextQuestion()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Become a Creator",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.textPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFFEF3C7), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("YT & FB", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFD97706))
                            }
                        }
                        Text(
                            text = "Viral algorithm & monetization quiz",
                            fontSize = 12.sp,
                            color = AppColors.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AppColors.textPrimary
                        )
                    }
                },
                actions = {
                    // Points pill
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (AppColors.isDark) Color(0xFF262140) else Color(0xFFFAF5FF),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (AppColors.isDark) Color(0xFF4C3D7A) else Color(0xFFDDD6FE)),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stars,
                                contentDescription = null,
                                tint = BrandPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$userPoints pts",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AppColors.surface)
            )
        },
        containerColor = AppColors.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp)
        ) {
            when (val status = quizStatus) {
                null -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Loading Creator Quiz...", color = TextSecondary)
                        }
                    }
                }

                is QuizStatus.DailyLimitReached -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(Color(0xFFFEF3C7), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Daily Limit Reached! 🎉",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "You have completed all 30 questions for today (${status.count}/30). Excellent work mastering YouTube and Facebook creator strategies!",
                                    fontSize = 13.sp,
                                    color = AppColors.textSecondary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Return tomorrow for 30 new creator questions and earn more points.",
                                    fontSize = 12.sp,
                                    color = BrandPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = onBack,
                                    colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Back to Home", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                is QuizStatus.HourlyLimitReached -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(if (AppColors.isDark) Color(0xFF2E2452) else Color(0xFFEDE9FE), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AccessTime,
                                        contentDescription = null,
                                        tint = BrandPrimary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Hourly Batch Completed! ⏱️",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.textPrimary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "You've answered 10/10 questions in this 1-hour window. Take a break to apply these strategies!",
                                    fontSize = 13.sp,
                                    color = AppColors.textSecondary,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    modifier = Modifier
                                        .background(if (AppColors.isDark) Color(0xFF222442) else Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "Next 10 questions unlock in ~${status.minutesRemaining} minutes\n(Today's progress: ${status.dailyCount}/${status.dailyMax})",
                                        fontSize = 12.sp,
                                        color = AppColors.textPrimary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                                Spacer(modifier = Modifier.height(20.dp))
                                OutlinedButton(
                                    onClick = onBack,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Back to Home", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                is QuizStatus.Ready -> {
                    val q = status.question
                    val result = resultState

                    // Progress indicators
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Daily Goal: ${status.dailyAnswered}/30 Questions",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AppColors.textPrimary
                                    )
                                    Text(
                                        text = "Hour: ${status.hourlyAnswered}/10",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = BrandPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { status.dailyAnswered.toFloat() / 30f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                    color = BrandPrimary,
                                    trackColor = if (AppColors.isDark) Color(0xFF222442) else Color(0xFFF1F5F9)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Question Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = AppColors.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(if (AppColors.isDark) Color(0xFF2E2452) else Color(0xFFEDE9FE), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "🎬 Creator Strategy Question",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = BrandPrimary
                                        )
                                    }

                                    if (countdownSeconds > 0) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFFEF3C7), RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "Next in ${countdownSeconds}s",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFB45309)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Question English
                                Text(
                                    text = q.questionEn,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.textPrimary,
                                    lineHeight = 22.sp
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                // Question Hindi
                                Text(
                                    text = q.questionHi,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AppColors.textSecondary,
                                    lineHeight = 20.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Options list
                    items(q.optionsEn.size) { index ->
                        val optEn = q.optionsEn[index]
                        val optHi = q.optionsHi.getOrNull(index) ?: ""

                        val isSelected = selectedOptionIndex == index
                        val isCorrectOption = index == q.correctOptionIndex

                        val isAnswerRevealed = result != null

                        val cardBg = when {
                            !isAnswerRevealed -> AppColors.surface
                            isCorrectOption -> if (AppColors.isDark) Color(0xFF062E1A) else Color(0xFFF0FDF4) // Green
                            isSelected && !result.isCorrect -> if (AppColors.isDark) Color(0xFF3B1212) else Color(0xFFFEF2F2) // Red
                            else -> AppColors.surface
                        }

                        val borderColor = when {
                            !isAnswerRevealed -> if (isSelected) BrandPrimary else (if (AppColors.isDark) Color(0xFF333352) else Color(0xFFE2E8F0))
                            isCorrectOption -> Color(0xFF22C55E) // Green border
                            isSelected && !result.isCorrect -> Color(0xFFEF4444) // Red border
                            else -> if (AppColors.isDark) Color(0xFF333352) else Color(0xFFE2E8F0)
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .liquidGlassFrost(shape = RoundedCornerShape(16.dp), borderColor = if (AppColors.isDark) Color(0x20818CF8) else Color(0x30FFFFFF))
                                .clickable(enabled = selectedOptionIndex == null) {
                                    if (selectedOptionIndex == null) {
                                        selectedOptionIndex = index
                                        val res = CreatorQuizManager.submitAnswer(
                                            localStore = viewModel.localStore,
                                            userId = userId,
                                            question = q,
                                            selectedOptionIndex = index
                                        )
                                        resultState = res
                                        viewModel.refreshUserQuizPoints()
                                        // Set auto-advance countdown (2s for correct, 5s for wrong)
                                        countdownSeconds = res.delaySeconds
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Option letter pill
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(
                                            when {
                                                !isAnswerRevealed -> if (AppColors.isDark) Color(0xFF222442) else Color(0xFFF1F5F9)
                                                isCorrectOption -> Color(0xFF22C55E)
                                                isSelected && !result.isCorrect -> Color(0xFFEF4444)
                                                else -> if (AppColors.isDark) Color(0xFF222442) else Color(0xFFF1F5F9)
                                            },
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isAnswerRevealed && isCorrectOption) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    } else if (isAnswerRevealed && isSelected && !result.isCorrect) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    } else {
                                        Text(
                                            text = ('A' + index).toString(),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = AppColors.textPrimary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = optEn,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isAnswerRevealed && isCorrectOption) Color(0xFF22C55E) else AppColors.textPrimary
                                    )
                                    if (optHi.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = optHi,
                                            fontSize = 12.sp,
                                            color = if (isAnswerRevealed && isCorrectOption) Color(0xFF4ADE80) else AppColors.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Explanation Card after answering
                    if (result != null) {
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (result.isCorrect) (if (AppColors.isDark) Color(0xFF062E1A) else Color(0xFFF0FDF4)) else (if (AppColors.isDark) Color(0xFF332305) else Color(0xFFFFFBEB))
                                ),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (result.isCorrect) Color(0xFF86EFAC) else Color(0xFFFDE68A)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (result.isCorrect) Icons.Default.CheckCircle else Icons.Default.Lightbulb,
                                            contentDescription = null,
                                            tint = if (result.isCorrect) Color(0xFF16A34A) else Color(0xFFD97706),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (result.isCorrect) "Awesome! +10 Points Earned! 🌟" else "Creator Strategy Tip 💡",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = if (result.isCorrect) Color(0xFF4ADE80) else Color(0xFFFBBF24)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = result.explanationEn,
                                        fontSize = 13.sp,
                                        color = AppColors.textPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = result.explanationHi,
                                        fontSize = 12.sp,
                                        color = AppColors.textSecondary
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Auto next in ${countdownSeconds}s",
                                            fontSize = 11.sp,
                                            color = AppColors.textSecondary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Button(
                                            onClick = { loadNextQuestion() },
                                            colors = ButtonDefaults.buttonColors(containerColor = BrandPrimary),
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                        ) {
                                            Text("Next Now ➔", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
