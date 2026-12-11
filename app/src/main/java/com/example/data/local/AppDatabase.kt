package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StudentProfileEntity::class,
        TopicProgressEntity::class,
        TutorSessionEntity::class,
        TutorMessageEntity::class,
        MistakeRecordEntity::class,
        RevisionItemEntity::class,
        PracticeAttemptEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun studentProfileDao(): StudentProfileDao
    abstract fun topicProgressDao(): TopicProgressDao
    abstract fun tutorDao(): TutorDao
    abstract fun mistakeDao(): MistakeDao
    abstract fun revisionDao(): RevisionDao
    abstract fun practiceAttemptDao(): PracticeAttemptDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cognicoach_db"
                ).fallbackToDestructiveMigration(true).build().also { INSTANCE = it }
            }
        }
    }
}
