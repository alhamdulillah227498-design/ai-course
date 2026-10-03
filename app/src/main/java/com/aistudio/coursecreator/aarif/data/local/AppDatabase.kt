package com.aistudio.coursecreator.aarif.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.aistudio.coursecreator.aarif.data.model.Coupon
import com.aistudio.coursecreator.aarif.data.model.Course
import com.aistudio.coursecreator.aarif.data.model.Episode
import com.aistudio.coursecreator.aarif.data.model.InAppNotification
import com.aistudio.coursecreator.aarif.data.model.PaymentRequest
import com.aistudio.coursecreator.aarif.data.model.UserCourseAccess

@Database(
    entities = [
        Course::class,
        Episode::class,
        Coupon::class,
        UserCourseAccess::class,
        PaymentRequest::class,
        InAppNotification::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "glossy_courses.db"
                ).fallbackToDestructiveMigration()
                 .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
