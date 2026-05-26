package com.example.service

import android.os.Build
import android.util.Log
import com.example.BuildConfig
import com.example.data.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiFutureSelfService {

    private const val TAG = "GeminiFutureSelfService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun getFutureSelfResponse(
        profile: UserProfile, 
        completedCount: Int, 
        totalCount: Int
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "null") {
            Log.w(TAG, "Gemini API key is not configured. Falling back to Smart Local AI.")
            return@withContext getOfflineFutureSelfRecommendation(profile, completedCount, totalCount)
        }

        // Construct a highly detailed prompt targeting the discipline aesthetic of AlfaStreak
        val prompt = """
            You are the user's "Future Self" in a futuristic mobile discipline app called "AlfaStreak". 
            The user has designed you to reflect their dream goals and ultimate self-improvement status.
            
            Here is the user's current local context:
            - Username: ${profile.username}
            - Current Discipline Level: ${profile.level} (${profile.getLevelTitle()} Tier)
            - Current Daily Streak: ${profile.streak} Days (Max Streak: ${profile.maxStreak} Days)
            - Current Profile Title: "${profile.title}"
            - Total Deep Work Minutes: ${profile.totalFocusMinutes} mins
            - Total Creator Video Uploads: ${profile.totalUploads} uploads
            
            Today's Task Status:
            - Saved Hours (reclaimed from social distractions limit): ${String.format("%.1f", profile.totalSavedHours)} hours
            - Daily completion rate: $completedCount out of $totalCount tasks completed today.
            
            The user's defined "Ultimate Future Goals":
            "${profile.futureGoals}"
            
            The user's "Dream Lifestyle":
            "${profile.dreamLifestyle}"
            
            Write a motivating personal daily check-in from their "Future Self" (you). 
            Adopt a premium cyberpunk, elite, neon-minimalist tone. Be encouraging, slightly intense/stoic, extremely direct, and highly inspiring of extreme personal discipline.
            If their completed task count is low, push them to perform a Pomodoro Focus session or log off distractions immediately! If they are doing great, celebrate their discipline flames and tell them how this exact step makes their dream lifestyle closer.
            Keep the response descriptive but concise, around 4 to 6 sentences, with plenty of punchy productivity punchlines. Do not mention system paths, codes, or instructions. Use bold highlighting occasionally.
        """.trimIndent()

        try {
            // Build direct JSON payload
            val jsonPayload = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)
                
                // Add system instructions
                val systemInstructionObj = JSONObject().apply {
                    val sysParts = JSONArray().apply {
                        val sysPart = JSONObject().apply {
                            put("text", "You are the user's future self incarnated as a stoic, hyper-motivating cyberpunk discipline coach in a premium productivity module called AlfaStreak.")
                        }
                        put(sysPart)
                    }
                    put("parts", sysParts)
                }
                put("systemInstruction", systemInstructionObj)
            }

            val requestBody = jsonPayload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val bodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyStr)
                val text = responseJson
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                text
            } else {
                Log.e(TAG, "Gemini API failed with code: ${response.code}. Details: ${response.message}")
                getOfflineFutureSelfRecommendation(profile, completedCount, totalCount)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error calling Gemini: ${e.message}", e)
            getOfflineFutureSelfRecommendation(profile, completedCount, totalCount)
        }
    }

    private fun getOfflineFutureSelfRecommendation(
        profile: UserProfile, 
        completedCount: Int, 
        totalCount: Int
    ): String {
        val pct = if (totalCount > 0) (completedCount * 100) / totalCount else 0
        val greeting = "RECEIVING SYNAPTIC ENCRYPTION FROM FUTURE SELF [LEVEL ${profile.level + 5} DIAMOND ELITE]..."
        
        val adviceList = when {
            pct == 0 -> listOf(
                "You are currently sitting on **0% daily progress**. Every completed second is a battle for our dream. Do not let distractions hijack your potential today.",
                "Today is is a blank canvas, but you are leaving it unedited. Begin with one tiny core block: drink water or start a **15-minute Focus Lock**. Let's move.",
                "Your ultimate vision is: *${profile.futureGoals}*. The future self you want to build cannot exist if today gets wasted. Fire up the core tasks now."
            )
            pct < 40 -> listOf(
                "Progress is at **$pct%**. We are moving, but way too slow. Monk mode demands absolute focus. Eliminate social media, lock Instagram, and do a session.",
                "I see you striving, but there's a risk of complacency. Your dream lifestyle isn't built on partial edits. Put in another focus block of 25 minutes.",
                "Do not quit now. Your level is **${profile.level}**. Let’s push closer to level up. XP is sitting waiting for your next core checkmark."
            )
            pct < 80 -> listOf(
                "You have breached **$pct% progress**. Excellent momentum, but the **Streak Aura is not secured yet**. We need at least **80% daily completion**.",
                "Great consistency today, ${profile.username}! Just 1 or 2 more tasks and your daily streak is officially protected. Don't let your guard down.",
                "My current timeline depends on your action. Complete your chosen **${profile.currentMissionMode}** tasks to lock in our success."
            )
            else -> listOf(
                "Absolute dominance. **$pct% completed**, streak is sitting secure at **${profile.streak} days**. This exact discipline is what gave us our ultimate success.",
                "Your streak is glowing brightly now. Your dream of *${profile.dreamLifestyle}* is solidifying into objective reality with every checkmark you lock.",
                "Level **${profile.level}** cleared with absolute ease. Deep work logs show ${profile.totalFocusMinutes} cumulative minutes. Keep running the simulation, Focus Titan."
            )
        }
        
        return "$greeting\n\n${adviceList.random()}"
    }
}
