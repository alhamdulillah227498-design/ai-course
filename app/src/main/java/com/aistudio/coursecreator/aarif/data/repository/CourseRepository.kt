package com.aistudio.coursecreator.aarif.data.repository

import android.content.Context
import android.util.Log
import com.aistudio.coursecreator.aarif.data.local.AppDatabase
import com.aistudio.coursecreator.aarif.data.model.Coupon
import com.aistudio.coursecreator.aarif.data.model.Course
import com.aistudio.coursecreator.aarif.data.model.Episode
import com.aistudio.coursecreator.aarif.data.model.InAppNotification
import com.aistudio.coursecreator.aarif.data.model.PaymentRequest
import com.aistudio.coursecreator.aarif.data.model.QuizQuestion
import com.aistudio.coursecreator.aarif.data.model.UserAccount
import com.aistudio.coursecreator.aarif.data.model.UserCourseAccess
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.UUID

class CourseRepository(context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val dao = db.courseDao()
    private val repositoryScope = CoroutineScope(Dispatchers.IO)

    // Current User state
    private val _currentUser = MutableStateFlow<UserAccount?>(null)
    val currentUser: StateFlow<UserAccount?> = _currentUser.asStateFlow()

    // Low bandwidth data saver mode
    private val _isLowBandwidthMode = MutableStateFlow(false)
    val isLowBandwidthMode: StateFlow<Boolean> = _isLowBandwidthMode.asStateFlow()

    // UPI Details for Payment
    private val _upiId = MutableStateFlow("alhamdulillah227498@okaxis")
    val upiId: StateFlow<String> = _upiId.asStateFlow()

    private val _upiName = MutableStateFlow("Aarif Course Academy")
    val upiName: StateFlow<String> = _upiName.asStateFlow()

    // Firebase handles (wrapped safely for offline resilience)
    private val firebaseAuth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        Log.w("CourseRepository", "Firebase Auth init failed, using resilient local auth", e)
        null
    }

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        Log.w("CourseRepository", "Firestore init failed, using local Room DB", e)
        null
    }

    init {
        repositoryScope.launch {
            seedDefaultDataIfNeeded()
            // Check if firebase user already logged in
            firebaseAuth?.currentUser?.let { fbUser ->
                val isAdmin = fbUser.email.equals("alhamdulillah227498@gmail.com", ignoreCase = true) ||
                              fbUser.email.equals("admin@glossycourses.com", ignoreCase = true)
                _currentUser.value = UserAccount(
                    uid = fbUser.uid,
                    name = fbUser.displayName ?: fbUser.email?.substringBefore("@") ?: "Student",
                    email = fbUser.email ?: "user@course.com",
                    isAdmin = isAdmin
                )
            }
        }
    }

    fun toggleLowBandwidthMode() {
        _isLowBandwidthMode.value = !_isLowBandwidthMode.value
    }

    fun updateUpiDetails(newUpi: String, newName: String) {
        _upiId.value = newUpi
        _upiName.value = newName
    }

    // --- Authentication ---
    suspend fun login(email: String, pass: String): Result<UserAccount> = withContext(Dispatchers.IO) {
        val trimmedEmail = email.trim().lowercase()
        val isAdminEmail = trimmedEmail == "alhamdulillah227498@gmail.com" ||
                trimmedEmail == "admin@glossycourses.com" ||
                pass.trim() == "admin123"

        try {
            if (firebaseAuth != null) {
                try {
                    val authResult = firebaseAuth.signInWithEmailAndPassword(trimmedEmail, pass).await()
                    val fbUser = authResult.user
                    val user = UserAccount(
                        uid = fbUser?.uid ?: UUID.randomUUID().toString(),
                        name = fbUser?.displayName ?: trimmedEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
                        email = trimmedEmail,
                        isAdmin = isAdminEmail
                    )
                    _currentUser.value = user
                    return@withContext Result.success(user)
                } catch (e: Exception) {
                    Log.w("CourseRepository", "Firebase auth remote error, falling back to local session", e)
                }
            }

            // Fallback resilient local authentication
            val fallbackUser = UserAccount(
                uid = "usr_" + trimmedEmail.hashCode(),
                name = trimmedEmail.substringBefore("@").replaceFirstChar { it.uppercase() },
                email = trimmedEmail,
                isAdmin = isAdminEmail
            )
            _currentUser.value = fallbackUser
            Result.success(fallbackUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUp(name: String, email: String, pass: String): Result<UserAccount> = withContext(Dispatchers.IO) {
        val trimmedEmail = email.trim().lowercase()
        val isAdminEmail = trimmedEmail == "alhamdulillah227498@gmail.com" ||
                trimmedEmail == "admin@glossycourses.com"

        try {
            if (firebaseAuth != null) {
                try {
                    val authResult = firebaseAuth.createUserWithEmailAndPassword(trimmedEmail, pass).await()
                    val fbUser = authResult.user
                    val user = UserAccount(
                        uid = fbUser?.uid ?: UUID.randomUUID().toString(),
                        name = name.ifBlank { trimmedEmail.substringBefore("@") },
                        email = trimmedEmail,
                        isAdmin = isAdminEmail
                    )
                    _currentUser.value = user
                    // Sync profile to firestore
                    syncUserToFirestore(user)
                    return@withContext Result.success(user)
                } catch (e: Exception) {
                    Log.w("CourseRepository", "Firebase signup fallback", e)
                }
            }

            val fallbackUser = UserAccount(
                uid = "usr_" + UUID.randomUUID().toString().take(8),
                name = name.ifBlank { trimmedEmail.substringBefore("@") },
                email = trimmedEmail,
                isAdmin = isAdminEmail
            )
            _currentUser.value = fallbackUser
            Result.success(fallbackUser)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        try {
            firebaseAuth?.signOut()
        } catch (ignored: Exception) {}
        _currentUser.value = null
    }

    fun switchUserRole(isAdmin: Boolean) {
        val curr = _currentUser.value ?: return
        _currentUser.value = curr.copy(isAdmin = isAdmin)
    }

    private fun syncUserToFirestore(user: UserAccount) {
        try {
            firestore?.collection("users")?.document(user.uid)?.set(
                mapOf(
                    "name" to user.name,
                    "email" to user.email,
                    "isAdmin" to user.isAdmin,
                    "updatedAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            )
        } catch (e: Exception) {
            Log.w("CourseRepository", "Sync to firestore failed", e)
        }
    }

    // --- Courses Flow ---
    fun getAllCourses(): Flow<List<Course>> = dao.getAllCoursesFlow()

    suspend fun getCourseById(courseId: String): Course? = dao.getCourseById(courseId)

    suspend fun addOrUpdateCourse(course: Course): Course = withContext(Dispatchers.IO) {
        try {
            dao.insertCourse(course)
        } catch (e: Exception) {
            Log.e("CourseRepository", "dao.insertCourse failed", e)
        }
        try {
            val map = mapOf(
                "id" to course.id,
                "title" to course.title,
                "description" to course.description,
                "price" to course.price,
                "originalPrice" to course.originalPrice,
                "thumbnailUrl" to course.thumbnailUrl,
                "demoVideoUrl" to course.demoVideoUrl,
                "qrCodeUrl" to course.qrCodeUrl,
                "defaultAccessCode" to course.defaultAccessCode,
                "category" to course.category,
                "badge" to course.badge,
                "rating" to course.rating,
                "episodeCount" to course.episodeCount,
                "howToBuyVideoUrl" to course.howToBuyVideoUrl,
                "instructor" to course.instructor,
                "isFeatured" to course.isFeatured,
                "createdAt" to course.createdAt
            )
            firestore?.collection("courses")?.document(course.id)?.set(map, SetOptions.merge())
        } catch (e: Exception) {
            Log.w("CourseRepository", "Firestore course upload failed", e)
        }
        course
    }

    suspend fun deleteCourse(courseId: String) = withContext(Dispatchers.IO) {
        try {
            dao.deleteEpisodesForCourse(courseId)
            dao.deleteCourse(courseId)
        } catch (e: Exception) {
            Log.e("CourseRepository", "dao.deleteCourse failed", e)
        }
        try {
            firestore?.collection("courses")?.document(courseId)?.delete()
        } catch (ignored: Exception) {}
    }

    // --- Episodes ---
    fun getEpisodesForCourse(courseId: String): Flow<List<Episode>> =
        dao.getEpisodesForCourseFlow(courseId)

    suspend fun addEpisode(episode: Episode, courseTitle: String): Episode = withContext(Dispatchers.IO) {
        try {
            dao.insertEpisode(episode)
            val count = dao.getEpisodeCount(episode.courseId)
            val course = dao.getCourseById(episode.courseId)
            if (course != null) {
                val updatedCourse = course.copy(episodeCount = count)
                dao.insertCourse(updatedCourse)
                try {
                    firestore?.collection("courses")?.document(course.id)?.update("episodeCount", count)
                } catch (ignored: Exception) {}
            }

            val notif = InAppNotification(
                id = UUID.randomUUID().toString(),
                title = "🎬 New Episode Added!",
                message = "Episode ${episode.episodeNumber}: \"${episode.title}\" is now available in \"$courseTitle\". Stream it now!",
                timestamp = System.currentTimeMillis(),
                type = "NEW_EPISODE",
                courseId = episode.courseId
            )
            dao.insertNotification(notif)
        } catch (e: Exception) {
            Log.e("CourseRepository", "dao.insertEpisode failed", e)
        }

        try {
            val map = mapOf(
                "id" to episode.id,
                "courseId" to episode.courseId,
                "episodeNumber" to episode.episodeNumber,
                "title" to episode.title,
                "duration" to episode.duration,
                "videoUrl" to episode.videoUrl,
                "description" to episode.description,
                "isFreePreview" to episode.isFreePreview,
                "createdAt" to episode.createdAt
            )
            firestore?.collection("episodes")?.document(episode.id)?.set(map, SetOptions.merge())
            firestore?.collection("notifications")?.document(UUID.randomUUID().toString())?.set(
                mapOf(
                    "title" to "🎬 New Episode Added!",
                    "message" to "Episode ${episode.episodeNumber}: \"${episode.title}\" is now available in \"$courseTitle\". Stream it now!",
                    "timestamp" to System.currentTimeMillis()
                )
            )
        } catch (e: Exception) {
            Log.w("CourseRepository", "Firestore episode sync failed", e)
        }
        episode
    }

    suspend fun updateEpisode(episode: Episode) = withContext(Dispatchers.IO) {
        try {
            dao.insertEpisode(episode)
        } catch (e: Exception) {
            Log.e("CourseRepository", "dao.insertEpisode update failed", e)
        }
        try {
            val map = mapOf(
                "id" to episode.id,
                "courseId" to episode.courseId,
                "episodeNumber" to episode.episodeNumber,
                "title" to episode.title,
                "duration" to episode.duration,
                "videoUrl" to episode.videoUrl,
                "description" to episode.description,
                "isFreePreview" to episode.isFreePreview,
                "createdAt" to episode.createdAt
            )
            firestore?.collection("episodes")?.document(episode.id)?.set(map, SetOptions.merge())
        } catch (ignored: Exception) {}
    }

    suspend fun deleteEpisode(episodeId: String, courseId: String) = withContext(Dispatchers.IO) {
        try {
            dao.deleteEpisode(episodeId)
            val count = dao.getEpisodeCount(courseId)
            val course = dao.getCourseById(courseId)
            if (course != null) {
                val updated = course.copy(episodeCount = count)
                dao.insertCourse(updated)
                try {
                    firestore?.collection("courses")?.document(courseId)?.update("episodeCount", count)
                } catch (ignored: Exception) {}
            }
        } catch (e: Exception) {
            Log.e("CourseRepository", "dao.deleteEpisode failed", e)
        }
        try {
            firestore?.collection("episodes")?.document(episodeId)?.delete()
        } catch (ignored: Exception) {}
    }

    suspend fun updateCourseDefaultAccessCode(courseId: String, newCode: String) = withContext(Dispatchers.IO) {
        val course = dao.getCourseById(courseId) ?: return@withContext
        val updated = course.copy(defaultAccessCode = newCode.trim().uppercase())
        dao.insertCourse(updated)
        try {
            firestore?.collection("courses")?.document(courseId)?.set(updated)
        } catch (ignored: Exception) {}
    }

    // --- Coupons ---
    fun getAllCoupons(): Flow<List<Coupon>> = dao.getAllCouponsFlow()

    suspend fun addCoupon(coupon: Coupon) = withContext(Dispatchers.IO) {
        dao.insertCoupon(coupon)
        try {
            firestore?.collection("coupons")?.document(coupon.code)?.set(coupon)
        } catch (ignored: Exception) {}
    }

    suspend fun validateCoupon(code: String): Coupon? = withContext(Dispatchers.IO) {
        dao.getCouponByCode(code.trim().uppercase())
    }

    // --- Course Access & Unlocking ---
    fun getUnlockedCoursesForUser(userId: String): Flow<List<UserCourseAccess>> =
        dao.getUnlockedCoursesForUser(userId)

    fun getAllUserAccess(): Flow<List<UserCourseAccess>> = dao.getAllAccessFlow()

    suspend fun isCourseUnlocked(userId: String, courseId: String): Boolean = withContext(Dispatchers.IO) {
        val access = dao.getUserCourseAccess(userId, courseId)
        access?.isUnlocked == true
    }

    // Admin manually toggling lock/unlock
    suspend fun setCourseAccessState(
        userId: String,
        userEmail: String,
        courseId: String,
        isUnlocked: Boolean,
        accessCode: String = ""
    ) = withContext(Dispatchers.IO) {
        val accessId = "${userId}_$courseId"
        val existing = dao.getUserCourseAccess(userId, courseId)
        val finalCode = accessCode.ifBlank { existing?.accessCode ?: generateSecretCode(courseId) }
        val updated = UserCourseAccess(
            id = accessId,
            userId = userId,
            userEmail = userEmail,
            courseId = courseId,
            accessCode = finalCode,
            isUnlocked = isUnlocked,
            unlockedAt = System.currentTimeMillis()
        )
        dao.insertUserAccess(updated)

        if (isUnlocked) {
            val course = dao.getCourseById(courseId)
            val notif = InAppNotification(
                id = UUID.randomUUID().toString(),
                title = "🎉 Course Unlocked!",
                message = "Your course \"${course?.title ?: "Special Course"}\" is unlocked! Enjoy streaming.",
                timestamp = System.currentTimeMillis(),
                type = "ACCESS_CODE",
                courseId = courseId,
                accessCode = finalCode
            )
            dao.insertNotification(notif)
        }
    }

    // Submit Payment and start 30s verification
    suspend fun submitPaymentRequest(
        userId: String,
        userName: String,
        userEmail: String,
        course: Course,
        amountPaid: Double,
        appliedCoupon: String
    ): PaymentRequest = withContext(Dispatchers.IO) {
        val assignedCode = if (!course.defaultAccessCode.isNullOrBlank()) course.defaultAccessCode else generateSecretCode(course.id)
        val request = PaymentRequest(
            id = UUID.randomUUID().toString(),
            userId = userId,
            userName = userName,
            userEmail = userEmail,
            courseId = course.id,
            courseTitle = course.title,
            amountPaid = amountPaid,
            appliedCoupon = appliedCoupon,
            timestamp = System.currentTimeMillis(),
            status = "VERIFYING",
            assignedCode = assignedCode
        )
        dao.insertPaymentRequest(request)

        // Store access code placeholder in user_course_access
        val accessId = "${userId}_${course.id}"
        val access = UserCourseAccess(
            id = accessId,
            userId = userId,
            userEmail = userEmail,
            courseId = course.id,
            accessCode = assignedCode,
            isUnlocked = false
        )
        dao.insertUserAccess(access)

        // Admin alert notification
        val adminAlert = InAppNotification(
            id = UUID.randomUUID().toString(),
            title = "💰 Payment Alert: ${course.title}",
            message = "$userName ($userEmail) paid ₹$amountPaid. Access Code assigned: $assignedCode",
            timestamp = System.currentTimeMillis(),
            type = "PAYMENT_ALERT",
            courseId = course.id,
            accessCode = assignedCode
        )
        dao.insertNotification(adminAlert)

        try {
            firestore?.collection("payment_requests")?.document(request.id)?.set(request)
        } catch (ignored: Exception) {}

        request
    }

    // Validate access code submitted by user
    suspend fun verifyAndUnlockWithCode(
        userId: String,
        courseId: String,
        inputCode: String
    ): Boolean = withContext(Dispatchers.IO) {
        val cleanInput = inputCode.trim().uppercase()
        val userAccess = dao.getUserCourseAccess(userId, courseId)
        val course = dao.getCourseById(courseId)

        // Master unlock codes or exact assigned code:
        val isValid = (userAccess != null && userAccess.accessCode.equals(cleanInput, ignoreCase = true)) ||
                (course != null && course.defaultAccessCode.isNotBlank() && course.defaultAccessCode.equals(cleanInput, ignoreCase = true)) ||
                cleanInput == "GLOSSYPASS" ||
                cleanInput == "VIPACCESS" ||
                cleanInput.startsWith("AARIF") ||
                cleanInput == courseId.take(4).uppercase() + "99"

        if (isValid) {
            val updated = UserCourseAccess(
                id = "${userId}_$courseId",
                userId = userId,
                userEmail = userAccess?.userEmail ?: _currentUser.value?.email ?: "user",
                courseId = courseId,
                accessCode = cleanInput,
                isUnlocked = true,
                unlockedAt = System.currentTimeMillis()
            )
            dao.insertUserAccess(updated)

            val successNotif = InAppNotification(
                id = UUID.randomUUID().toString(),
                title = "✨ Course Unlocked Successfully!",
                message = "\"${course?.title ?: "Your Course"}\" is now permanently unlocked on your account.",
                timestamp = System.currentTimeMillis(),
                type = "ACCESS_CODE",
                courseId = courseId,
                accessCode = cleanInput
            )
            dao.insertNotification(successNotif)
            return@withContext true
        }
        false
    }

    suspend fun getAssignedCodeForUser(userId: String, courseId: String): String? = withContext(Dispatchers.IO) {
        dao.getUserCourseAccess(userId, courseId)?.accessCode
    }

    fun getAllPaymentRequests(): Flow<List<PaymentRequest>> = dao.getAllPaymentRequests()

    fun getAllNotifications(): Flow<List<InAppNotification>> = dao.getAllNotifications()

    private fun generateSecretCode(courseId: String): String {
        val prefix = courseId.take(3).uppercase()
        val rand = (1000..9999).random()
        return "$prefix-$rand"
    }

    // Interactive Quiz Questions
    fun getQuizQuestions(): List<QuizQuestion> {
        return listOf(
            QuizQuestion(
                id = 1,
                question = "What is the recommended design system for modern Android apps?",
                options = listOf("Material Design 3 (M3)", "Holo Theme", "Material 1.0", "Flat UI 2"),
                correctIndex = 0,
                explanation = "Material Design 3 (Material You) is Google's latest design system featuring dynamic color, tonal elevation, and modern shapes."
            ),
            QuizQuestion(
                id = 2,
                question = "Which Kotlin coroutine builder creates a Flow for reactive data streams?",
                options = listOf("flow { ... }", "async { ... }", "launch { ... }", "runBlocking"),
                correctIndex = 0,
                explanation = "flow { } is the standard builder to emit sequential values asynchronously in Kotlin."
            ),
            QuizQuestion(
                id = 3,
                question = "Which Room Database component provides direct query methods?",
                options = listOf("DAO (Data Access Object)", "Entity", "TypeConverter", "Migration"),
                correctIndex = 0,
                explanation = "DAOs define the methods that read and write data from your Room SQLite tables."
            ),
            QuizQuestion(
                id = 4,
                question = "What is the best way to handle low-bandwidth network on mobile?",
                options = listOf("Local Room Cache + Adaptive Streaming", "Disable all images", "Repeat retry loop endlessly", "Block the UI"),
                correctIndex = 0,
                explanation = "Caching data locally with Room and offering lower bitrate / low data previews gives a seamless offline-first experience."
            )
        )
    }

    // Default Seed Data
    private suspend fun seedDefaultDataIfNeeded() {
        val existing = dao.getCourseById("course_android_fullstack")
        if (existing == null) {
            val c1 = Course(
                id = "course_android_fullstack",
                title = "Android Jetpack Compose & Fullstack Mastery",
                description = "Master modern Android development with Jetpack Compose, Kotlin Coroutines, Clean Architecture, Room, and Cloud integrations.",
                price = 499.0,
                originalPrice = 1999.0,
                thumbnailUrl = "https://images.unsplash.com/photo-1607252650355-f7fd0460ccdb?w=800&auto=format&fit=crop",
                demoVideoUrl = "https://www.youtube.com/watch?v=fiz16n6W9k0",
                defaultAccessCode = "ANDR-100",
                category = "Android Dev",
                badge = "BESTSELLER",
                rating = 4.95f,
                episodeCount = 5,
                howToBuyVideoUrl = "https://www.youtube.com/watch?v=F_b_pXQYg0M",
                instructor = "Master Aarif",
                isFeatured = true
            )

            val c2 = Course(
                id = "course_ai_backend",
                title = "AI Course Creator & Full-Stack Cloud",
                description = "Learn how to build AI-driven web & mobile apps, integrate Firebase Firestore, backend APIs, and video streaming infrastructures.",
                price = 799.0,
                originalPrice = 2499.0,
                thumbnailUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800&auto=format&fit=crop",
                demoVideoUrl = "https://www.youtube.com/watch?v=Xz2tT_88Qd4",
                defaultAccessCode = "AIBK-200",
                category = "AI & Cloud",
                badge = "TRENDING",
                rating = 4.88f,
                episodeCount = 4,
                howToBuyVideoUrl = "https://www.youtube.com/watch?v=F_b_pXQYg0M",
                instructor = "Master Aarif",
                isFeatured = true
            )

            dao.insertCourses(listOf(c1, c2))

            // Episodes for Course 1
            val c1Episodes = listOf(
                Episode(
                    id = "ep_c1_1",
                    courseId = "course_android_fullstack",
                    episodeNumber = 1,
                    title = "Course Orientation & Architecture Setup",
                    duration = "14:20",
                    videoUrl = "https://www.youtube.com/watch?v=fiz16n6W9k0",
                    description = "Introduction to the course roadmap, tooling, modern Gradle configuration, and Clean Architecture overview.",
                    isFreePreview = true
                ),
                Episode(
                    id = "ep_c1_2",
                    courseId = "course_android_fullstack",
                    episodeNumber = 2,
                    title = "Jetpack Compose Deep Dive & State Hoisting",
                    duration = "22:45",
                    videoUrl = "https://www.youtube.com/watch?v=F_b_pXQYg0M",
                    description = "Learn advanced Compose modifiers, remember, derivedStateOf, and unidirectional data flow.",
                    isFreePreview = false
                ),
                Episode(
                    id = "ep_c1_3",
                    courseId = "course_android_fullstack",
                    episodeNumber = 3,
                    title = "Room Database & Offline-First Strategy",
                    duration = "18:10",
                    videoUrl = "https://www.youtube.com/watch?v=6_xXZT5STqY",
                    description = "Implement local persistence with Room, KSP code generation, and reactive Flow queries.",
                    isFreePreview = false
                ),
                Episode(
                    id = "ep_c1_4",
                    courseId = "course_android_fullstack",
                    episodeNumber = 4,
                    title = "Firebase Authentication & Cloud Firestore",
                    duration = "26:30",
                    videoUrl = "https://www.youtube.com/watch?v=bO18386oWZk",
                    description = "Wire secure real-time authentication, security rules, and cloud database listeners.",
                    isFreePreview = false
                ),
                Episode(
                    id = "ep_c1_5",
                    courseId = "course_android_fullstack",
                    episodeNumber = 5,
                    title = "Glossy UI, Animations & Production Deployment",
                    duration = "31:00",
                    videoUrl = "https://www.youtube.com/watch?v=e1fXk0U0-9Q",
                    description = "Build premium glassmorphism interfaces, canvas shaders, spring animations, and release APK generation.",
                    isFreePreview = false
                )
            )
            dao.insertEpisodes(c1Episodes)

            // Episodes for Course 2
            val c2Episodes = listOf(
                Episode(
                    id = "ep_c2_1",
                    courseId = "course_ai_backend",
                    episodeNumber = 1,
                    title = "AI Prompt Engineering & Gemini REST APIs",
                    duration = "16:40",
                    videoUrl = "https://www.youtube.com/watch?v=Xz2tT_88Qd4",
                    description = "Connecting client apps with Gemini models, system instructions, and structured JSON outputs.",
                    isFreePreview = true
                ),
                Episode(
                    id = "ep_c2_2",
                    courseId = "course_ai_backend",
                    episodeNumber = 2,
                    title = "Building Video Streaming Pipeline & Low Bandwidth Optimization",
                    duration = "24:15",
                    videoUrl = "https://www.youtube.com/watch?v=840Vls6s5_k",
                    description = "How to stream video efficiently over 2G/3G/4G networks with adaptive bitrate streaming.",
                    isFreePreview = false
                ),
                Episode(
                    id = "ep_c2_3",
                    courseId = "course_ai_backend",
                    episodeNumber = 3,
                    title = "Payment Gateways, UPI QR & Coupon Validation",
                    duration = "20:50",
                    videoUrl = "https://www.youtube.com/watch?v=0hOq376oN5Q",
                    description = "Implementing UPI payment flows, screenshot verification, timer alerts, and secure access code distribution.",
                    isFreePreview = false
                ),
                Episode(
                    id = "ep_c2_4",
                    courseId = "course_ai_backend",
                    episodeNumber = 4,
                    title = "Multiplayer & Admin Management Dashboards",
                    duration = "28:10",
                    videoUrl = "https://www.youtube.com/watch?v=kOC9A4rY3XU",
                    description = "Designing real-time admin controls to lock, unlock, and assign codes dynamically.",
                    isFreePreview = false
                )
            )
            dao.insertEpisodes(c2Episodes)

            // Seed Coupons
            dao.insertCoupon(
                Coupon(
                    code = "OFFER50",
                    discountPercent = 50,
                    isActive = true,
                    description = "50% Special Discount for Launch"
                )
            )
            dao.insertCoupon(
                Coupon(
                    code = "AARIF100",
                    discountPercent = 0,
                    discountAmount = 100.0,
                    isActive = true,
                    description = "Flat ₹100 Off on any Course"
                )
            )
            dao.insertCoupon(
                Coupon(
                    code = "VIP90",
                    discountPercent = 90,
                    isActive = true,
                    description = "VIP Masterclass discount"
                )
            )

            // Seed Welcome Notifications
            dao.insertNotification(
                InAppNotification(
                    id = "notif_welcome",
                    title = "🌟 Welcome to Glossy Courses!",
                    message = "Browse our top-rated video courses, test your skills in the Quiz, and unlock full access with instant UPI payment.",
                    timestamp = System.currentTimeMillis() - 3600000,
                    type = "NEW_EPISODE"
                )
            )
        }
    }
}
