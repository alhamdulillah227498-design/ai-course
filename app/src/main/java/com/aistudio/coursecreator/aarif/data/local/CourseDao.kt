package com.aistudio.coursecreator.aarif.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.aistudio.coursecreator.aarif.data.model.Coupon
import com.aistudio.coursecreator.aarif.data.model.Course
import com.aistudio.coursecreator.aarif.data.model.Episode
import com.aistudio.coursecreator.aarif.data.model.InAppNotification
import com.aistudio.coursecreator.aarif.data.model.PaymentRequest
import com.aistudio.coursecreator.aarif.data.model.UserCourseAccess
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Query("SELECT * FROM courses ORDER BY createdAt DESC")
    fun getAllCoursesFlow(): Flow<List<Course>>

    @Query("SELECT * FROM courses WHERE id = :courseId LIMIT 1")
    suspend fun getCourseById(courseId: String): Course?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: Course)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<Course>)

    @Query("DELETE FROM courses WHERE id = :courseId")
    suspend fun deleteCourse(courseId: String)

    @Query("DELETE FROM episodes WHERE courseId = :courseId")
    suspend fun deleteEpisodesForCourse(courseId: String)

    // Episodes
    @Query("SELECT * FROM episodes WHERE courseId = :courseId ORDER BY episodeNumber ASC")
    fun getEpisodesForCourseFlow(courseId: String): Flow<List<Episode>>

    @Query("SELECT * FROM episodes WHERE courseId = :courseId ORDER BY episodeNumber ASC")
    suspend fun getEpisodesForCourse(courseId: String): List<Episode>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisode(episode: Episode)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<Episode>)

    @Query("DELETE FROM episodes WHERE id = :episodeId")
    suspend fun deleteEpisode(episodeId: String)

    @Query("SELECT COUNT(*) FROM episodes WHERE courseId = :courseId")
    suspend fun getEpisodeCount(courseId: String): Int

    // Coupons
    @Query("SELECT * FROM coupons")
    fun getAllCouponsFlow(): Flow<List<Coupon>>

    @Query("SELECT * FROM coupons WHERE code = :code AND isActive = 1 LIMIT 1")
    suspend fun getCouponByCode(code: String): Coupon?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoupon(coupon: Coupon)

    @Update
    suspend fun updateCoupon(coupon: Coupon)

    // User Course Access
    @Query("SELECT * FROM user_course_access WHERE userId = :userId AND isUnlocked = 1")
    fun getUnlockedCoursesForUser(userId: String): Flow<List<UserCourseAccess>>

    @Query("SELECT * FROM user_course_access WHERE userId = :userId AND courseId = :courseId LIMIT 1")
    suspend fun getUserCourseAccess(userId: String, courseId: String): UserCourseAccess?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccess(access: UserCourseAccess)

    @Query("SELECT * FROM user_course_access")
    fun getAllAccessFlow(): Flow<List<UserCourseAccess>>

    // Payment Requests
    @Query("SELECT * FROM payment_requests ORDER BY timestamp DESC")
    fun getAllPaymentRequests(): Flow<List<PaymentRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentRequest(request: PaymentRequest)

    @Update
    suspend fun updatePaymentRequest(request: PaymentRequest)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<InAppNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: InAppNotification)
}
