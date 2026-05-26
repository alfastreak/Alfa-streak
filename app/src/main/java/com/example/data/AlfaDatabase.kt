package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfile::class,
        HabitTask::class,
        FocusSession::class,
        HistoryLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AlfaDatabase : RoomDatabase() {
    abstract fun dao(): AlfaStreakDao

    companion object {
        @Volatile
        private var INSTANCE: AlfaDatabase? = null

        fun getDatabase(context: Context): AlfaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AlfaDatabase::class.java,
                    "alfa_streak_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
