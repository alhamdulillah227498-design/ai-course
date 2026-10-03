package com.aistudio.coursecreator.aarif.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey val id: String = "",
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val originalPrice: Double = 0.0,
    val thumbnailUrl: String = "",
    val demoVideoUrl: String = "",
    val qrCodeUrl: String = "",
    val defaultAccessCode: String = "",
    val category: String = "Full Stack",
    val badge: String = "HOT",
    val rating: Float = 4.9f,
    val episodeCount: Int = 0,
    val howToBuyVideoUrl: String = "",
    val instructor: String = "Master Aarif",
    val isFeatured: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "episodes")
data class Episode(
    @PrimaryKey val id: String = "",
    val courseId: String = "",
    val episodeNumber: Int = 1,
    val title: String = "",
    val duration: String = "15:00",
    val videoUrl: String = "",
    val description: String = "",
    val isFreePreview: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "coupons")
data class Coupon(
    @PrimaryKey val code: String = "",
    val discountPercent: Int = 0,
    val discountAmount: Double = 0.0,
    val isActive: Boolean = true,
    val description: String = ""
)

@Entity(tableName = "user_course_access")
data class UserCourseAccess(
    @PrimaryKey val id: String = "", // "${userId}_${courseId}"
    val userId: String = "",
    val userEmail: String = "",
    val courseId: String = "",
    val accessCode: String = "",
    val isUnlocked: Boolean = false,
    val unlockedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "payment_requests")
data class PaymentRequest(
    @PrimaryKey val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val amountPaid: Double = 0.0,
    val appliedCoupon: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "VERIFYING", // VERIFYING, APPROVED, UNLOCKED
    val assignedCode: String = ""
)

@Entity(tableName = "notifications")
data class InAppNotification(
    @PrimaryKey val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "NEW_EPISODE", // NEW_EPISODE, PAYMENT_ALERT, ACCESS_CODE
    val courseId: String = "",
    val accessCode: String = ""
)

data class QuizQuestion(
    val id: Int = 0,
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String = ""
)

data class UserAccount(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val isAdmin: Boolean = false
)
