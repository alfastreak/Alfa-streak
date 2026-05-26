package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AlfaRepository(private val dao: AlfaStreakDao) {

    val userProfile: Flow<UserProfile?> = dao.getUserProfile()
    val allHistoryLogs: Flow<List<HistoryLog>> = dao.getAllHistoryLogs()
    val allFocusSessions: Flow<List<FocusSession>> = dao.getAllFocusSessions()

    fun getTasksForDate(dateString: String): Flow<List<HabitTask>> = dao.getTasksForDate(dateString)

    // Ensure database contains a user profile and today's initial tasks
    suspend fun initializeToday(dateString: String) = withContext(Dispatchers.IO) {
        var profile = dao.getUserProfileSync()
        if (profile == null) {
            profile = UserProfile()
            dao.insertOrUpdateUserProfile(profile)
        }

        // Check if we need to auto-reset streak if a day was skipped
        checkStreakValidity(profile, dateString)

        val existingTasks = dao.getTasksForDateSync(dateString)
        if (existingTasks.isEmpty()) {
            val freshTasks = mutableListOf<HabitTask>()
            
            // 1. Prepopulate Necessary Core Tasks
            freshTasks.add(HabitTask(type = "CORE", category = "Discipline", description = "Sleep on time (Cyber bedtime routine)", dateString = dateString))
            freshTasks.add(HabitTask(type = "CORE", category = "Vitality", description = "Drink 3 Liters of oxygenated water", dateString = dateString))
            freshTasks.add(HabitTask(type = "CORE", category = "Focus", description = "Perform 1 Focus deep work block", dateString = dateString))
            freshTasks.add(HabitTask(type = "CORE", category = "Power", description = "Daily physical workout or yoga routine", dateString = dateString))
            freshTasks.add(HabitTask(type = "CORE", category = "Shield", description = "No distraction scroll period (60 min)", dateString = dateString))

            // 2. Prepopulate Custom Chosen Mode Tasks
            val missionTasks = getMissionTasksForMode(profile.currentMissionMode, dateString)
            freshTasks.addAll(missionTasks)

            dao.insertTasks(freshTasks)

            // Setup empty History Log for today
            val existingLog = dao.getHistoryLogForDateSync(dateString)
            if (existingLog == null) {
                dao.insertHistoryLog(
                    HistoryLog(
                        dateString = dateString,
                        status = "FAILED" // Initial status with 0% progress
                    )
                )
            }
        }
    }

    private suspend fun checkStreakValidity(profile: UserProfile, todayString: String) {
        // Query history of yesterday to see if it was completed
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        try {
            val parsedToday = sdf.parse(todayString) ?: return
            val cal = Calendar.getInstance()
            cal.time = parsedToday
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayString = sdf.format(cal.time)

            val yesterdayLog = dao.getHistoryLogForDateSync(yesterdayString)
            val yesterdayTasks = dao.getTasksForDateSync(yesterdayString)

            if (yesterdayTasks.isNotEmpty()) {
                val completedCount = yesterdayTasks.count { it.isCompleted }
                val pct = (completedCount * 100) / yesterdayTasks.size
                
                // If yesterday was failed (< 80%) and today has just started, the streak breaks!
                if (pct < 80 && profile.streak > 0) {
                    // Update profile to break streak
                    val updated = profile.copy(streak = 0)
                    dao.insertOrUpdateUserProfile(updated)
                }
            }
        } catch (e: Exception) {
            Log.e("AlfaRepository", "Error checking streak: ${e.message}")
        }
    }

    private fun getMissionTasksForMode(mode: String, dateString: String): List<HabitTask> {
        return when (mode) {
            "Creator Mode" -> listOf(
                HabitTask(type = "MISSION", category = "Creator", description = "Upload 1 discipline vlog or short", dateString = dateString),
                HabitTask(type = "MISSION", category = "Creator", description = "Script next content growth idea", dateString = dateString),
                HabitTask(type = "MISSION", category = "Creator", description = "Spend 45 mins editing raw video logs", dateString = dateString)
            )
            "Student Mode" -> listOf(
                HabitTask(type = "MISSION", category = "Student", description = "Dedicated 2 hours undisturbed study", dateString = dateString),
                HabitTask(type = "MISSION", category = "Student", description = "Solve 3 practice review questions", dateString = dateString),
                HabitTask(type = "MISSION", category = "Student", description = "Organize digital index study guide", dateString = dateString)
            )
            "Gym Mode" -> listOf(
                HabitTask(type = "MISSION", category = "Gym", description = "Intense muscle overload workout session", dateString = dateString),
                HabitTask(type = "MISSION", category = "Gym", description = "Perform 15 mins mobility muscle stretch", dateString = dateString),
                HabitTask(type = "MISSION", category = "Gym", description = "Eat high protein diet, zero insulin spike", dateString = dateString)
            )
            "Business Mode" -> listOf(
                HabitTask(type = "MISSION", category = "Business", description = "Send 10 laser-focused client pitches", dateString = dateString),
                HabitTask(type = "MISSION", category = "Business", description = "Analyze cash flow and operation metrics", dateString = dateString),
                HabitTask(type = "MISSION", category = "Business", description = "Build marketing layout funnel structure", dateString = dateString)
            )
            "Study Mode" -> listOf(
                HabitTask(type = "MISSION", category = "Study", description = "Read 15 pages of philosophy or business book", dateString = dateString),
                HabitTask(type = "MISSION", category = "Study", description = "Solve 2 complex brain logic math puzzles", dateString = dateString),
                HabitTask(type = "MISSION", category = "Study", description = "Complete 1 undisturbed pomodoro session", dateString = dateString)
            )
            else -> listOf( // Monk Mode (Default)
                HabitTask(type = "MISSION", category = "Monk", description = "Absolute social media block (zero scroll)", dateString = dateString),
                HabitTask(type = "MISSION", category = "Monk", description = "Ascend early: Wake details at 5:00 AM", dateString = dateString),
                HabitTask(type = "MISSION", category = "Monk", description = "20 mins deep breath focus meditation", dateString = dateString)
            )
        }
    }

    // Toggle Habit completion & recalculate XP, Streaks, Levels, History
    suspend fun toggleTask(task: HabitTask) = withContext(Dispatchers.IO) {
        val updatedTask = task.copy(isCompleted = !task.isCompleted)
        dao.updateTask(updatedTask)

        val allTasks = dao.getTasksForDateSync(task.dateString)
        val completedCount = allTasks.count { it.isCompleted }
        val totalCount = allTasks.size
        val completionPct = if (totalCount > 0) (completedCount * 100) / totalCount else 0

        // Fetch profile
        var profile = dao.getUserProfileSync() ?: UserProfile()

        // Give or take XP depending on check/uncheck
        var xpGain = if (updatedTask.isCompleted) 15 else -15
        
        // Bonus for all completed
        val newlyCompletedAll = (completedCount == totalCount && updatedTask.isCompleted)
        val lostCompleteAll = (allTasks.count { it.isCompleted } == totalCount - 1 && !updatedTask.isCompleted)
        
        if (newlyCompletedAll) xpGain += 50
        if (lostCompleteAll) xpGain -= 50

        var currentXp = profile.xp + xpGain
        if (currentXp < 0) currentXp = 0

        // Handle Level up
        var currentLevel = profile.level
        var xpNeeded = currentLevel * 100
        
        while (currentXp >= xpNeeded) {
            currentXp -= xpNeeded
            currentLevel++
            xpNeeded = currentLevel * 100
        }
        
        while (currentXp < 0 && currentLevel > 1) {
            currentLevel--
            currentXp += currentLevel * 100
        }

        // Decide streak updates for TODAY
        var currentStreak = profile.streak
        var currentMaxStreak = profile.maxStreak
        
        val yesterdayString = getOffsetDateString(task.dateString, -1)
        val yesterdaySuccess = checkDaySuccessSync(yesterdayString)

        val isTodaySuccess = completionPct >= 80
        val wasTodaySuccess = (allTasks.filter { it.id != task.id }.count { it.isCompleted } + (if (task.isCompleted) 1 else 0) >= (totalCount * 0.8)) // check previous success

        // If today transitions to success (>= 80%)
        if (isTodaySuccess && completionPct >= 80 && (completedCount - (if (updatedTask.isCompleted) 1 else -1)) < totalCount * 0.8) {
            if (currentStreak == 0) {
                currentStreak = 1
            } else {
                // If it was already positive, maybe they had successfully maintained it or we increment it
                // To prevent double adding:
                // If yesterday was success, streak = previous yesterday streak + 1
                // We just increment if yesterday succeeded and we haven't already counted today
                currentStreak++
            }
            if (currentStreak > currentMaxStreak) {
                currentMaxStreak = currentStreak
            }
        } 
        // If today drops below success (< 80%) and it WAS success previously
        else if (!isTodaySuccess && (completedCount + (if (updatedTask.isCompleted) -1 else 1)) >= totalCount * 0.8) {
            if (currentStreak > 0) {
                currentStreak--
            }
        }

        // Match titles based on level & streaks
        val dynamicTitle = when {
            currentLevel >= 25 && currentStreak >= 30 -> "Discipline King"
            currentLevel >= 15 && currentStreak >= 15 -> "Monk Master"
            currentStreamSucceeded(currentStreak) -> "Focus Titan"
            profile.currentMissionMode == "Creator Mode" -> "Creator Elite"
            else -> "Monk Initiate"
        }

        // Save adjusted profile
        val updatedProfile = profile.copy(
            xp = currentXp,
            level = currentLevel,
            streak = currentStreak,
            maxStreak = currentMaxStreak,
            title = dynamicTitle
        )
        dao.insertOrUpdateUserProfile(updatedProfile)

        // Save or update Today's Historical Log
        val existingLog = dao.getHistoryLogForDateSync(task.dateString)
        val finalStatus = when {
            completionPct >= 80 -> if (existingLog?.focusMinutes ?: 0 >= 45) "FOCUS" else "COMPLETED"
            completionPct >= 40 -> "PARTIAL"
            else -> "FAILED"
        }

        val updatedLog = (existingLog ?: HistoryLog(dateString = task.dateString)).copy(
            completedTasksCount = completedCount,
            failedTasksCount = totalCount - completedCount,
            productivityPercentage = completionPct,
            status = finalStatus
        )
        dao.insertHistoryLog(updatedLog)
    }

    private fun currentStreamSucceeded(streak: Int): Boolean {
        return streak >= 7
    }

    // Helper to calculate yesterday
    private fun getOffsetDateString(todayString: String, offsetDays: Int): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return try {
            val date = sdf.parse(todayString) ?: return todayString
            val cal = Calendar.getInstance()
            cal.time = date
            cal.add(Calendar.DAY_OF_YEAR, offsetDays)
            sdf.format(cal.time)
        } catch (e: Exception) {
            todayString
        }
    }

    private suspend fun checkDaySuccessSync(dateStr: String): Boolean {
        val tasks = dao.getTasksForDateSync(dateStr)
        if (tasks.isEmpty()) return false
        val completed = tasks.count { it.isCompleted }
        return (completed * 100) / tasks.size >= 80
    }

    // Insert Custom Focus Deep-work block
    suspend fun insertFocusSession(session: FocusSession) = withContext(Dispatchers.IO) {
        dao.insertFocusSession(session)

        // Update profile focus statistics & add XP
        val profile = dao.getUserProfileSync() ?: UserProfile()
        val bonusXp = session.durationMinutes * 2 // 2 XP per focus minute
        var currentXp = profile.xp + bonusXp
        var currentLevel = profile.level
        var xpNeeded = currentLevel * 100
        while (currentXp >= xpNeeded) {
            currentXp -= xpNeeded
            currentLevel++
            xpNeeded = currentLevel * 100
        }

        val updatedProfile = profile.copy(
            xp = currentXp,
            level = currentLevel,
            totalFocusMinutes = profile.totalFocusMinutes + session.durationMinutes
        )
        dao.insertOrUpdateUserProfile(updatedProfile)

        // Update Today's History Log details
        val log = dao.getHistoryLogForDateSync(session.dateString) ?: HistoryLog(dateString = session.dateString)
        val newFocusMins = log.focusMinutes + session.durationMinutes
        val finalStatus = if (log.productivityPercentage >= 80 && newFocusMins >= 45) "FOCUS" else log.status
        dao.insertHistoryLog(
            log.copy(
                focusMinutes = newFocusMins,
                status = finalStatus
            )
        )
    }

    // Log Creator Upload and increase stats
    suspend fun logCreatorVideoUpload(dateString: String, title: String) = withContext(Dispatchers.IO) {
        val profile = dao.getUserProfileSync() ?: UserProfile()

        // 50 XP bonus for content creator consistency
        var currentXp = profile.xp + 50
        var currentLevel = profile.level
        var xpNeeded = currentLevel * 100
        while (currentXp >= xpNeeded) {
            currentXp -= xpNeeded
            currentLevel++
            xpNeeded = currentLevel * 100
        }

        val updatedProfile = profile.copy(
            xp = currentXp,
            level = currentLevel,
            totalUploads = profile.totalUploads + 1
        )
        dao.insertOrUpdateUserProfile(updatedProfile)

        // Update history log count
        val log = dao.getHistoryLogForDateSync(dateString) ?: HistoryLog(dateString = dateString)
        dao.insertHistoryLog(
            log.copy(
                uploadsCompleted = log.uploadsCompleted + 1
            )
        )
    }

    // Update screen time distraction reports
    suspend fun updateScreenTime(dateString: String, socialMins: Int, gamingMins: Int, entMins: Int) = withContext(Dispatchers.IO) {
        val log = dao.getHistoryLogForDateSync(dateString) ?: HistoryLog(dateString = dateString)
        val updatedLog = log.copy(
            screenTimeSocialMinutes = socialMins,
            screenTimeGamingMinutes = gamingMins,
            screenTimeEntMinutes = entMins
        )
        dao.insertHistoryLog(updatedLog)

        // Calculate saved hours: Assuming standard Gen-Z distraction budget is 5 hours (300 mins) daily.
        // Screen time used = social + gaming + entertainment.
        // Saved hours = (300 - used) / 60.0. If negative, they did not save hours.
        val totalUsed = socialMins + gamingMins + entMins
        val savedMinutes = 300 - totalUsed
        val savedHours = if (savedMinutes > 0) savedMinutes / 60.0 else 0.0

        val profile = dao.getUserProfileSync() ?: UserProfile()
        dao.insertOrUpdateUserProfile(
            profile.copy(
                totalSavedHours = profile.totalSavedHours + savedHours
            )
        )
    }

    // Change Mission Mode & swap tasks for today
    suspend fun changeMissionMode(dateString: String, newMode: String) = withContext(Dispatchers.IO) {
        val profile = dao.getUserProfileSync() ?: UserProfile()
        val updatedProfile = profile.copy(currentMissionMode = newMode)
        dao.insertOrUpdateUserProfile(updatedProfile)

        // Replace MISSION tasks for today with the new mode's tasks
        val todayTasks = dao.getTasksForDateSync(dateString)
        
        // Remove old MISSION tasks
        for (task in todayTasks) {
            if (task.type == "MISSION") {
                dao.deleteTaskById(task.id)
            }
        }

        // Add new MISSION tasks
        val newMissionTasks = getMissionTasksForMode(newMode, dateString)
        dao.insertTasks(newMissionTasks)
    }

    // Update Profile Customizations (Aura, Frame, Badges, Color, Username)
    suspend fun updateProfileCustomizations(
        username: String,
        themeColor: String,
        aura: String,
        frame: String
    ) = withContext(Dispatchers.IO) {
        val profile = dao.getUserProfileSync() ?: UserProfile()
        val updated = profile.copy(
            username = username,
            selectedThemeColor = themeColor,
            aura = aura,
            frame = frame
        )
        dao.insertOrUpdateUserProfile(updated)
    }

    // Update AI Future Self Goals and Dream Lifestyle statement
    suspend fun updateFutureSelf(goals: String, dreamLifestyle: String) = withContext(Dispatchers.IO) {
        val profile = dao.getUserProfileSync() ?: UserProfile()
        val updated = profile.copy(
            futureGoals = goals,
            dreamLifestyle = dreamLifestyle
        )
        dao.insertOrUpdateUserProfile(updated)
    }

    // Recover Streak via a Comeback Mission Challenge
    // Spends 100 XP to rebuild the broken streak back to 1 (or adds +3 streak bonus challenge)
    suspend fun executeStreakComeback(dateString: String) = withContext(Dispatchers.IO) {
        val profile = dao.getUserProfileSync() ?: UserProfile()
        
        // Penalize 100 XP but restore streak to 1 (or add +2 recovery streak)
        var newXp = profile.xp - 100
        if (newXp < 0) newXp = 0
        
        val updatedProfile = profile.copy(
            xp = newXp,
            streak = maxOf(profile.streak, 1) + 1,
            badgeCollection = if (profile.badgeCollection.contains("Reborn Flame")) profile.badgeCollection else "${profile.badgeCollection},Reborn Flame"
        )
        dao.insertOrUpdateUserProfile(updatedProfile)

        // Create specialized comeback tasks for today to prove discipline
        val recoveryTasks = listOf(
            HabitTask(type = "MISSION", category = "Comeback", description = "⚡ EXTREME: 90 mins deep work focus timer complete", dateString = dateString),
            HabitTask(type = "MISSION", category = "Comeback", description = "⚡ EXTREME: Read 25 pages of business books", dateString = dateString),
            HabitTask(type = "MISSION", category = "Comeback", description = "⚡ EXTREME: 100 pushups or intense physical sweat", dateString = dateString)
        )
        dao.insertTasks(recoveryTasks)
    }
}
