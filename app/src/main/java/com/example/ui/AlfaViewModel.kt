package com.example.ui

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.service.GeminiFutureSelfService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AlfaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AlfaRepository
    
    // Core Flows mapped directly to Room queries
    val userProfile: StateFlow<UserProfile?>
    val allHistoryLogs: StateFlow<List<HistoryLog>>
    val allFocusSessions: StateFlow<List<FocusSession>>

    // Date selections
    var selectedDateString by mutableStateOf(getTodayDateString())
        private set

    // Real-time reactive task flow for the selected date
    private val _currentDate = MutableStateFlow(getTodayDateString())
    val tasksForSelectedDate: StateFlow<List<HabitTask>> = _currentDate
        .flatMapLatest { date -> repository.getTasksForDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- State for Focus Deep work Block Timer ---
    var focusTimerSecondsLeft by mutableStateOf(1500) // 25:00 minutes standard Pomodoro default
    var isFocusTimerRunning by mutableStateOf(false)
    var isFocusTimerPaused by mutableStateOf(false)
    var selectedFocusCategory by mutableStateOf("Deep Work")
    var focusTimerTotalDurationMinutes by mutableStateOf(25)
    private var focusTimerJob: Job? = null

    // --- Screen Time trackers (for today log slider/inputs) ---
    var socialTimeInput by mutableStateOf(120) // in minutes
    var gamingTimeInput by mutableStateOf(60)
    var entTimeInput by mutableStateOf(90)

    // --- AI Future Self Response state ---
    var aiFutureSelfWisdom by mutableStateOf("")
        private set
    var isAiLoading by mutableStateOf(false)
        private set

    // --- Temporary Profiles updates ---
    var tempUsername by mutableStateOf("AlfaDiscipline")
    var tempAura by mutableStateOf("Neon Cyan Glow")
    var tempFrame by mutableStateOf("Cyber Circuit")
    var tempThemeColor by mutableStateOf("#00F0FF")

    // --- Temporary Mission Goal updates ---
    var tempGoalsInput by mutableStateOf("")
    var tempLifestyleInput by mutableStateOf("")

    init {
        val database = AlfaDatabase.getDatabase(application)
        repository = AlfaRepository(database.dao())

        // Map Repository Flows to cold states in ViewModel list
        userProfile = repository.userProfile
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

        allHistoryLogs = repository.allHistoryLogs
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allFocusSessions = repository.allFocusSessions
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Initialize user database
        viewModelScope.launch {
            repository.initializeToday(selectedDateString)
            
            // Sync initial state values after profile loads
            userProfile.collectLatest { profile ->
                profile?.let {
                    tempUsername = it.username
                    tempAura = it.aura
                    tempFrame = it.frame
                    tempThemeColor = it.selectedThemeColor
                    tempGoalsInput = it.futureGoals
                    tempLifestyleInput = it.dreamLifestyle
                    
                    // Sync initial screen times if exist
                    val log = database.dao().getHistoryLogForDateSync(selectedDateString)
                    log?.let { l ->
                        socialTimeInput = l.screenTimeSocialMinutes
                        gamingTimeInput = l.screenTimeGamingMinutes
                        entTimeInput = l.screenTimeEntMinutes
                    }
                }
            }
        }
    }

    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    // Date change triggers
    fun changeSelectedDate(newDateString: String) {
        selectedDateString = newDateString
        _currentDate.value = newDateString
        
        viewModelScope.launch {
            repository.initializeToday(newDateString)
            
            // Also sync timers if applicable
            val database = AlfaDatabase.getDatabase(getApplication())
            val log = database.dao().getHistoryLogForDateSync(newDateString)
            log?.let {
                socialTimeInput = it.screenTimeSocialMinutes
                gamingTimeInput = it.screenTimeGamingMinutes
                entTimeInput = it.screenTimeEntMinutes
            }
        }
    }

    // Task check triggers
    fun toggleTask(task: HabitTask) {
        viewModelScope.launch {
            repository.toggleTask(task)
        }
    }

    // Add direct custom task for today
    fun addNewTask(desc: String, type: String = "CORE", category: String = "Mission") {
        viewModelScope.launch {
            val database = AlfaDatabase.getDatabase(getApplication())
            val newTask = HabitTask(
                type = type,
                category = category,
                description = desc,
                dateString = selectedDateString
            )
            database.dao().insertTask(newTask)
        }
    }

    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            val database = AlfaDatabase.getDatabase(getApplication())
            database.dao().deleteTaskById(taskId)
        }
    }

    // Timer operations
    fun startFocusTimer(durationMins: Int, category: String) {
        focusTimerTotalDurationMinutes = durationMins
        selectedFocusCategory = category
        focusTimerSecondsLeft = durationMins * 60
        isFocusTimerRunning = true
        isFocusTimerPaused = false

        focusTimerJob?.cancel()
        focusTimerJob = viewModelScope.launch {
            while (focusTimerSecondsLeft > 0) {
                delay(1000)
                if (!isFocusTimerPaused) {
                    focusTimerSecondsLeft--
                }
            }
            // Timer complete! Log it to db
            completeFocusTimer()
        }
    }

    fun pauseFocusTimer() {
        isFocusTimerPaused = !isFocusTimerPaused
    }

    fun stopFocusTimer() {
        focusTimerJob?.cancel()
        isFocusTimerRunning = false
        isFocusTimerPaused = false
        focusTimerSecondsLeft = 25 * 60
    }

    private suspend fun completeFocusTimer() {
        isFocusTimerRunning = false
        isFocusTimerPaused = false
        
        val finishedSession = FocusSession(
            title = "Deep Focus: $selectedFocusCategory Block",
            durationMinutes = focusTimerTotalDurationMinutes,
            category = selectedFocusCategory,
            dateString = selectedDateString
        )
        repository.insertFocusSession(finishedSession)
    }

    // Creator logs video upload
    fun logCreatorUpload(videoTitle: String, platform: String) {
        viewModelScope.launch {
            repository.logCreatorVideoUpload(selectedDateString, videoTitle)
        }
    }

    // Save customized distraction parameters
    fun saveScreenDistractions() {
        viewModelScope.launch {
            repository.updateScreenTime(selectedDateString, socialTimeInput, gamingTimeInput, entTimeInput)
        }
    }

    // Swap the mission preset
    fun updateMissionMode(newMode: String) {
        viewModelScope.launch {
            repository.changeMissionMode(selectedDateString, newMode)
        }
    }

    // Save future self details
    fun saveFutureSelfEdits() {
        viewModelScope.launch {
            repository.updateFutureSelf(tempGoalsInput, tempLifestyleInput)
        }
    }

    // Save profile customizing aspects
    fun saveProfileSettings() {
        viewModelScope.launch {
            repository.updateProfileCustomizations(tempUsername, tempThemeColor, tempAura, tempFrame)
        }
    }

    // Emergency Rebuild Streak Comeback details
    fun initiateStreakComeback() {
        viewModelScope.launch {
            repository.executeStreakComeback(selectedDateString)
            // Re-fetch advice immediately after comeback launches
            triggerFutureSelfSynapse()
        }
    }

    // Query AI for progress wisdom statement
    fun triggerFutureSelfSynapse() {
        val currentProfile = userProfile.value ?: return
        val currentTasks = tasksForSelectedDate.value
        val completed = currentTasks.count { it.isCompleted }
        val total = currentTasks.size

        viewModelScope.launch {
            isAiLoading = true
            aiFutureSelfWisdom = "INITIALIZING HIGH-BANDWIDTH SYNAPTIC LINK TO TIMELINE GENERATION..."
            delay(1200) // Aesthetic cyber delay
            try {
                val wisdom = GeminiFutureSelfService.getFutureSelfResponse(currentProfile, completed, total)
                aiFutureSelfWisdom = wisdom
            } catch (e: Exception) {
                Log.e("AlfaViewModel", "Gemini synapse error: ${e.message}")
            } finally {
                isAiLoading = false
            }
        }
    }
}
