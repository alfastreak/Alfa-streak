package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val username: String = "AlfaDiscipline",
    val avatarSeed: String = "avatar_cyber",
    val xp: Int = 0,
    val level: Int = 1,
    val streak: Int = 0,
    val maxStreak: Int = 0,
    val aura: String = "Neon Cyan Glow",
    val frame: String = "Cyber Circuit",
    val selectedThemeColor: String = "#00F0FF",
    val title: String = "Monk Initiate",
    val futureGoals: String = "Build my ultimate digital empire and achieve absolute physical & mental dominance.",
    val dreamLifestyle: String = "Wake up at 5:00 AM daily, eat raw healthy foods, execute with hyper focus, grow creator assets.",
    val totalSavedHours: Double = 0.0,
    val totalFocusMinutes: Long = 0L,
    val totalUploads: Int = 0,
    val badgeCollection: String = "First Flame,Focus Titan,Consistency King", // Comma separated values
    val currentMissionMode: String = "Monk Mode" // Chose Mode: Creator, Student, Gym, Business, Study, Monk
) {
    fun getLevelTitle(): String {
        return when {
            level >= 50 -> "Legendary"
            level >= 30 -> "Diamond"
            level >= 15 -> "Gold"
            level >= 5 -> "Silver"
            else -> "Bronze"
        }
    }
    
    fun getXPExtraNeeded(): Int {
        return level * 100
    }
}

@Entity(tableName = "habit_tasks")
data class HabitTask(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "CORE" or "MISSION"
    val category: String, // "Creator", "Student", "Gym", "Business", "Study", "Monk", "Water", "Focus", "Sleep" etc.
    val description: String,
    val isCompleted: Boolean = false,
    val dateString: String // format: "yyyy-MM-dd"
)

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String,
    val dateString: String // "yyyy-MM-dd"
)

@Entity(tableName = "history_logs")
data class HistoryLog(
    @PrimaryKey val dateString: String, // format "yyyy-MM-dd"
    val completedTasksCount: Int = 0,
    val failedTasksCount: Int = 0,
    val screenTimeSocialMinutes: Int = 0,
    val screenTimeGamingMinutes: Int = 0,
    val screenTimeEntMinutes: Int = 0,
    val focusMinutes: Int = 0,
    val uploadsCompleted: Int = 0,
    val productivityPercentage: Int = 0, // calculated completed / total tasks
    val status: String = "PARTIAL" // "COMPLETED" (green), "FAILED" (red), "PARTIAL" (yellow), "FOCUS" (blue)
)
