package com.aistudio.coursecreator.aarif.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aistudio.coursecreator.aarif.data.model.Coupon
import com.aistudio.coursecreator.aarif.data.model.Course
import com.aistudio.coursecreator.aarif.data.model.Episode
import com.aistudio.coursecreator.aarif.data.model.InAppNotification
import com.aistudio.coursecreator.aarif.data.model.PaymentRequest
import com.aistudio.coursecreator.aarif.data.model.QuizQuestion
import com.aistudio.coursecreator.aarif.data.model.UserAccount
import com.aistudio.coursecreator.aarif.data.model.UserCourseAccess
import com.aistudio.coursecreator.aarif.data.repository.CourseRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

sealed class BuyStep {
    object PaymentAndCoupon : BuyStep()
    object ThirtySecondsTimer : BuyStep()
    object EnterAccessCode : BuyStep()
    object SuccessUnlocked : BuyStep()
}

class CourseViewModel(application: Application) : AndroidViewModel(application) {

    val repository = CourseRepository(application)

    val currentUser: StateFlow<UserAccount?> = repository.currentUser
    val isLowBandwidthMode: StateFlow<Boolean> = repository.isLowBandwidthMode
    val upiId: StateFlow<String> = repository.upiId
    val upiName: StateFlow<String> = repository.upiName

    val allCourses: StateFlow<List<Course>> = repository.getAllCourses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCoupons: StateFlow<List<Coupon>> = repository.getAllCoupons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<InAppNotification>> = repository.getAllNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paymentRequests: StateFlow<List<PaymentRequest>> = repository.getAllPaymentRequests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUserAccess: StateFlow<List<UserCourseAccess>> = repository.getAllUserAccess()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Unlocked course IDs for current user
    val unlockedCourseIds: StateFlow<Set<String>> = combine(
        currentUser,
        repository.getAllUserAccess()
    ) { user, accessList ->
        if (user == null) emptySet()
        else {
            accessList
                .filter { it.userId == user.uid && it.isUnlocked }
                .map { it.courseId }
                .toSet()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Quiz Questions
    val quizQuestions: List<QuizQuestion> = repository.getQuizQuestions()

    // Active Selected Course for Detail or Streaming
    private val _selectedCourse = MutableStateFlow<Course?>(null)
    val selectedCourse: StateFlow<Course?> = _selectedCourse.asStateFlow()

    private val _selectedCourseEpisodes = MutableStateFlow<List<Episode>>(emptyList())
    val selectedCourseEpisodes: StateFlow<List<Episode>> = _selectedCourseEpisodes.asStateFlow()

    private val _currentPlayingEpisode = MutableStateFlow<Episode?>(null)
    val currentPlayingEpisode: StateFlow<Episode?> = _currentPlayingEpisode.asStateFlow()

    // --- Purchase Flow State ---
    private val _buyStep = MutableStateFlow<BuyStep>(BuyStep.PaymentAndCoupon)
    val buyStep: StateFlow<BuyStep> = _buyStep.asStateFlow()

    private val _countdownSeconds = MutableStateFlow(30)
    val countdownSeconds: StateFlow<Int> = _countdownSeconds.asStateFlow()

    private val _appliedCoupon = MutableStateFlow<Coupon?>(null)
    val appliedCoupon: StateFlow<Coupon?> = _appliedCoupon.asStateFlow()

    private val _couponError = MutableStateFlow<String?>(null)
    val couponError: StateFlow<String?> = _couponError.asStateFlow()

    private val _accessCodeInput = MutableStateFlow("")
    val accessCodeInput: StateFlow<String> = _accessCodeInput.asStateFlow()

    private val _codeErrorMessage = MutableStateFlow<String?>(null)
    val codeErrorMessage: StateFlow<String?> = _codeErrorMessage.asStateFlow()

    private val _isVerifyingCode = MutableStateFlow(false)
    val isVerifyingCode: StateFlow<Boolean> = _isVerifyingCode.asStateFlow()

    private val _assignedAccessCodeHint = MutableStateFlow<String?>(null)
    val assignedAccessCodeHint: StateFlow<String?> = _assignedAccessCodeHint.asStateFlow()

    private var countdownJob: Job? = null

    // UI Navigation State:
    // Tab 0: Home, Tab 1: My Courses, Tab 2: Profile
    // Modal screens: "detail", "buy", "admin"
    private val _selectedBottomTab = MutableStateFlow(0)
    val selectedBottomTab: StateFlow<Int> = _selectedBottomTab.asStateFlow()

    private val _currentModalScreen = MutableStateFlow<String?>(null)
    val currentModalScreen: StateFlow<String?> = _currentModalScreen.asStateFlow()

    // Admin Selected Course ID for Episodes Tab
    private val _adminSelectedCourseId = MutableStateFlow<String?>(null)
    val adminSelectedCourseId: StateFlow<String?> = _adminSelectedCourseId.asStateFlow()

    fun setAdminSelectedCourse(courseId: String) {
        _adminSelectedCourseId.value = courseId
    }

    fun selectBottomTab(tab: Int) {
        _selectedBottomTab.value = tab
        _currentModalScreen.value = null
    }

    private var loadEpisodesJob: Job? = null

    fun openCourseDetail(course: Course) {
        _selectedCourse.value = course
        _currentPlayingEpisode.value = null
        _selectedCourseEpisodes.value = emptyList()
        _currentModalScreen.value = "detail"
        loadEpisodes(course.id)
    }

    fun openBuyCourse(course: Course) {
        _selectedCourse.value = course
        _appliedCoupon.value = null
        _couponError.value = null
        _buyStep.value = BuyStep.PaymentAndCoupon
        _countdownSeconds.value = 30
        _accessCodeInput.value = ""
        _codeErrorMessage.value = null
        _currentModalScreen.value = "buy"
    }

    fun openAdminPanel(targetCourseId: String? = null) {
        if (targetCourseId != null) {
            _adminSelectedCourseId.value = targetCourseId
        }
        _currentModalScreen.value = "admin"
    }

    fun closeCurrentModal() {
        countdownJob?.cancel()
        _currentModalScreen.value = null
    }

    private fun loadEpisodes(courseId: String) {
        loadEpisodesJob?.cancel()
        loadEpisodesJob = viewModelScope.launch {
            repository.getEpisodesForCourse(courseId).collect { epList ->
                _selectedCourseEpisodes.value = epList
                if (epList.isNotEmpty()) {
                    val current = _currentPlayingEpisode.value
                    if (current == null || current.courseId != courseId || epList.none { it.id == current.id }) {
                        _currentPlayingEpisode.value = epList.first()
                    }
                } else {
                    _currentPlayingEpisode.value = null
                }
            }
        }
    }

    fun selectEpisodeToPlay(episode: Episode) {
        _currentPlayingEpisode.value = episode
    }

    // --- Coupon Validation ---
    fun applyCoupon(code: String, coursePrice: Double) {
        viewModelScope.launch {
            if (code.isBlank()) {
                _couponError.value = "Please enter a coupon code"
                return@launch
            }
            val coupon = repository.validateCoupon(code)
            if (coupon != null) {
                _appliedCoupon.value = coupon
                _couponError.value = null
            } else {
                _couponError.value = "Invalid or expired coupon code"
            }
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
        _couponError.value = null
    }

    // --- Submit Payment & Start 30-sec Timer ---
    fun submitPayment(finalAmount: Double) {
        val user = currentUser.value ?: return
        val course = selectedCourse.value ?: return

        viewModelScope.launch {
            val req = repository.submitPaymentRequest(
                userId = user.uid,
                userName = user.name,
                userEmail = user.email,
                course = course,
                amountPaid = finalAmount,
                appliedCoupon = _appliedCoupon.value?.code ?: ""
            )

            _assignedAccessCodeHint.value = req.assignedCode
            _buyStep.value = BuyStep.ThirtySecondsTimer
            _countdownSeconds.value = 30

            // Run 30s countdown
            countdownJob?.cancel()
            countdownJob = launch {
                while (_countdownSeconds.value > 0) {
                    delay(1000)
                    _countdownSeconds.value -= 1
                }
                // Transition to code input screen automatically!
                _buyStep.value = BuyStep.EnterAccessCode
            }
        }
    }

    fun setAccessCodeInput(code: String) {
        _accessCodeInput.value = code
        _codeErrorMessage.value = null
    }

    fun verifyAccessCode() {
        val user = currentUser.value ?: return
        val course = selectedCourse.value ?: return
        val code = _accessCodeInput.value.trim()

        if (code.isBlank()) {
            _codeErrorMessage.value = "Please enter the access code sent by Admin"
            return
        }

        viewModelScope.launch {
            _isVerifyingCode.value = true
            delay(800) // sleek verification feel
            val success = repository.verifyAndUnlockWithCode(user.uid, course.id, code)
            _isVerifyingCode.value = false

            if (success) {
                _buyStep.value = BuyStep.SuccessUnlocked
                delay(1200)
                // Automatically open course detail in unlocked mode
                _currentModalScreen.value = "detail"
            } else {
                _codeErrorMessage.value = "Invalid Access Code. Please verify with Admin or re-check code."
            }
        }
    }

    // Next / Prev Episode Navigation
    fun playNextEpisode() {
        val currentEp = _currentPlayingEpisode.value ?: return
        val list = _selectedCourseEpisodes.value
        val currentIndex = list.indexOfFirst { it.id == currentEp.id }
        if (currentIndex != -1 && currentIndex < list.size - 1) {
            _currentPlayingEpisode.value = list[currentIndex + 1]
        }
    }

    fun playPrevEpisode() {
        val currentEp = _currentPlayingEpisode.value ?: return
        val list = _selectedCourseEpisodes.value
        val currentIndex = list.indexOfFirst { it.id == currentEp.id }
        if (currentIndex > 0) {
            _currentPlayingEpisode.value = list[currentIndex - 1]
        }
    }

    // --- Admin Operations ---
    fun addNewCourse(
        title: String,
        description: String,
        price: Double,
        originalPrice: Double,
        category: String,
        thumbnailUrl: String,
        demoVideoUrl: String,
        qrCodeUrl: String = "",
        defaultAccessCode: String = "",
        initialEpisodeTitle: String = "",
        initialEpisodeUrl: String = "",
        initialEpisodeDuration: String = "15:00",
        initialEpisodeIsPreview: Boolean = true,
        onSuccess: (Course) -> Unit = {}
    ) {
        viewModelScope.launch {
            val courseId = "course_" + UUID.randomUUID().toString().take(8)
            val cleanCode = if (defaultAccessCode.isNotBlank()) defaultAccessCode.trim().uppercase() else "COURSE-${(100..999).random()}"
            val newCourse = Course(
                id = courseId,
                title = title.trim(),
                description = description.ifBlank { "Comprehensive course by Master Aarif" },
                price = price,
                originalPrice = originalPrice,
                thumbnailUrl = thumbnailUrl.ifBlank { "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?w=800&auto=format&fit=crop" },
                demoVideoUrl = demoVideoUrl.ifBlank { initialEpisodeUrl.ifBlank { "https://www.youtube.com/watch?v=fiz16n6W9k0" } },
                qrCodeUrl = qrCodeUrl,
                defaultAccessCode = cleanCode,
                category = category.ifBlank { "Technology" },
                badge = "NEW",
                episodeCount = if (initialEpisodeTitle.isNotBlank()) 1 else 0
            )
            repository.addOrUpdateCourse(newCourse)

            // If initial episode title was provided, insert episode 1 immediately
            if (initialEpisodeTitle.isNotBlank()) {
                val ep1 = Episode(
                    id = "ep_${courseId}_1",
                    courseId = courseId,
                    episodeNumber = 1,
                    title = initialEpisodeTitle.trim(),
                    duration = initialEpisodeDuration.ifBlank { "15:00" },
                    videoUrl = initialEpisodeUrl.ifBlank { "https://www.youtube.com/watch?v=fiz16n6W9k0" },
                    isFreePreview = initialEpisodeIsPreview
                )
                repository.addEpisode(ep1, newCourse.title)
            }

            _adminSelectedCourseId.value = courseId
            onSuccess(newCourse)
        }
    }

    fun deleteCourse(courseId: String) {
        viewModelScope.launch {
            repository.deleteCourse(courseId)
            if (_selectedCourse.value?.id == courseId) {
                _selectedCourse.value = null
                _currentPlayingEpisode.value = null
                _selectedCourseEpisodes.value = emptyList()
            }
        }
    }

    fun updateCourse(course: Course) {
        viewModelScope.launch {
            repository.addOrUpdateCourse(course)
        }
    }

    fun updateEpisode(episode: Episode) {
        viewModelScope.launch {
            repository.updateEpisode(episode)
        }
    }

    fun deleteEpisode(episodeId: String, courseId: String) {
        viewModelScope.launch {
            repository.deleteEpisode(episodeId, courseId)
        }
    }

    fun updateCourseDefaultAccessCode(courseId: String, newCode: String) {
        viewModelScope.launch {
            repository.updateCourseDefaultAccessCode(courseId, newCode)
        }
    }

    fun addEpisodeToCourse(
        courseId: String,
        courseTitle: String,
        episodeNumber: Int,
        title: String,
        duration: String,
        videoUrl: String,
        isFreePreview: Boolean,
        onSuccess: (Episode) -> Unit = {}
    ) {
        viewModelScope.launch {
            val newEpisode = Episode(
                id = "ep_${courseId}_${System.currentTimeMillis().toString().takeLast(6)}",
                courseId = courseId,
                episodeNumber = episodeNumber,
                title = title.trim(),
                duration = duration.ifBlank { "15:00" },
                videoUrl = videoUrl.ifBlank { "https://www.youtube.com/watch?v=fiz16n6W9k0" },
                isFreePreview = isFreePreview
            )
            repository.addEpisode(newEpisode, courseTitle)
            onSuccess(newEpisode)
        }
    }

    fun createCoupon(code: String, discountPercent: Int, description: String) {
        viewModelScope.launch {
            val coupon = Coupon(
                code = code.trim().uppercase(),
                discountPercent = discountPercent,
                isActive = true,
                description = description
            )
            repository.addCoupon(coupon)
        }
    }

    fun toggleUserCourseAccess(
        userId: String,
        userEmail: String,
        courseId: String,
        unlock: Boolean,
        customCode: String = ""
    ) {
        viewModelScope.launch {
            repository.setCourseAccessState(
                userId = userId,
                userEmail = userEmail,
                courseId = courseId,
                isUnlocked = unlock,
                accessCode = customCode
            )
        }
    }

    fun toggleLowBandwidthMode() {
        repository.toggleLowBandwidthMode()
    }

    fun logout() {
        repository.logout()
        _currentModalScreen.value = null
        _selectedBottomTab.value = 0
    }
}
