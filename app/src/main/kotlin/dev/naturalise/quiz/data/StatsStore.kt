package dev.naturalise.quiz.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "naturalise_stats")

class StatsStore(private val context: Context) {

    val stats: Flow<Stats> = context.dataStore.data.map { prefs ->
        Stats(
            personalBest = prefs[KEY_PERSONAL_BEST] ?: 0,
            currentStreak = prefs[KEY_STREAK] ?: 0,
            topStreak = prefs[KEY_TOP_STREAK] ?: 0,
            roundsPlayed = prefs[KEY_ROUNDS] ?: 0,
            roundsCorrect = prefs[KEY_CORRECT] ?: 0,
            seenIds = prefs[KEY_SEEN] ?: emptySet(),
            seenOnboarding = prefs[KEY_ONBOARDING] ?: false,
            daily = DailyStats(
                inProgressDate = prefs[KEY_DAILY_SESSION_DATE],
                inProgressRound = prefs[KEY_DAILY_SESSION_ROUND] ?: 0,
                inProgressScore = prefs[KEY_DAILY_SESSION_SCORE] ?: 0,
                inProgressStreak = prefs[KEY_DAILY_SESSION_STREAK] ?: 0,
                inProgressCorrect = prefs[KEY_DAILY_SESSION_CORRECT] ?: 0,
                inProgressCorrectness = decode(prefs[KEY_DAILY_SESSION_CORRECTNESS]),
                lastCompletedDate = prefs[KEY_DAILY_LAST_DATE],
                lastCompletedScore = prefs[KEY_DAILY_LAST_SCORE] ?: 0,
                lastCompletedCorrect = prefs[KEY_DAILY_LAST_CORRECT] ?: 0,
                lastCompletedCorrectness = decode(prefs[KEY_DAILY_LAST_CORRECTNESS]),
                bestScore = prefs[KEY_DAILY_BEST] ?: 0,
                playedCount = prefs[KEY_DAILY_PLAYED_COUNT] ?: 0,
            ),
        )
    }

    suspend fun recordRound(scoreDelta: Int, newStreak: Int, correct: Boolean, itemId: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ROUNDS] = (prefs[KEY_ROUNDS] ?: 0) + 1
            if (correct) prefs[KEY_CORRECT] = (prefs[KEY_CORRECT] ?: 0) + 1
            prefs[KEY_STREAK] = newStreak
            if (newStreak > (prefs[KEY_TOP_STREAK] ?: 0)) prefs[KEY_TOP_STREAK] = newStreak
            val sessionScore = (prefs[KEY_SESSION_SCORE] ?: 0) + scoreDelta
            prefs[KEY_SESSION_SCORE] = sessionScore
            if (sessionScore > (prefs[KEY_PERSONAL_BEST] ?: 0)) prefs[KEY_PERSONAL_BEST] = sessionScore
            prefs[KEY_SEEN] = (prefs[KEY_SEEN] ?: emptySet()) + itemId
        }
    }

    suspend fun markOnboardingSeen() {
        context.dataStore.edit { it[KEY_ONBOARDING] = true }
    }

    suspend fun saveDailyProgress(
        date: String,
        round: Int,
        score: Int,
        streak: Int,
        correct: Int,
        correctness: List<Boolean>,
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DAILY_SESSION_DATE] = date
            prefs[KEY_DAILY_SESSION_ROUND] = round
            prefs[KEY_DAILY_SESSION_SCORE] = score
            prefs[KEY_DAILY_SESSION_STREAK] = streak
            prefs[KEY_DAILY_SESSION_CORRECT] = correct
            prefs[KEY_DAILY_SESSION_CORRECTNESS] = encode(correctness)
        }
    }

    suspend fun finaliseDaily(
        date: String,
        score: Int,
        correct: Int,
        correctness: List<Boolean>,
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DAILY_LAST_DATE] = date
            prefs[KEY_DAILY_LAST_SCORE] = score
            prefs[KEY_DAILY_LAST_CORRECT] = correct
            prefs[KEY_DAILY_LAST_CORRECTNESS] = encode(correctness)
            if (score > (prefs[KEY_DAILY_BEST] ?: 0)) prefs[KEY_DAILY_BEST] = score
            prefs[KEY_DAILY_PLAYED_COUNT] = (prefs[KEY_DAILY_PLAYED_COUNT] ?: 0) + 1
            prefs.remove(KEY_DAILY_SESSION_DATE)
            prefs.remove(KEY_DAILY_SESSION_ROUND)
            prefs.remove(KEY_DAILY_SESSION_SCORE)
            prefs.remove(KEY_DAILY_SESSION_STREAK)
            prefs.remove(KEY_DAILY_SESSION_CORRECT)
            prefs.remove(KEY_DAILY_SESSION_CORRECTNESS)
        }
    }

    suspend fun resetAll() {
        context.dataStore.edit { prefs ->
            prefs.clear()
            prefs[KEY_ONBOARDING] = true
        }
    }

    private fun encode(correctness: List<Boolean>): String =
        correctness.joinToString("") { if (it) "1" else "0" }

    private fun decode(raw: String?): List<Boolean> =
        raw.orEmpty().map { it == '1' }

    private companion object {
        val KEY_PERSONAL_BEST = intPreferencesKey("personal_best")
        val KEY_STREAK = intPreferencesKey("current_streak")
        val KEY_TOP_STREAK = intPreferencesKey("top_streak")
        val KEY_SESSION_SCORE = intPreferencesKey("session_score")
        val KEY_ROUNDS = intPreferencesKey("rounds_played")
        val KEY_CORRECT = intPreferencesKey("rounds_correct")
        val KEY_SEEN = stringSetPreferencesKey("seen_ids")
        val KEY_ONBOARDING = booleanPreferencesKey("onboarding_seen")
        val KEY_DAILY_SESSION_DATE = stringPreferencesKey("daily_session_date")
        val KEY_DAILY_SESSION_ROUND = intPreferencesKey("daily_session_round")
        val KEY_DAILY_SESSION_SCORE = intPreferencesKey("daily_session_score")
        val KEY_DAILY_SESSION_STREAK = intPreferencesKey("daily_session_streak")
        val KEY_DAILY_SESSION_CORRECT = intPreferencesKey("daily_session_correct")
        val KEY_DAILY_SESSION_CORRECTNESS = stringPreferencesKey("daily_session_correctness")
        val KEY_DAILY_LAST_DATE = stringPreferencesKey("daily_last_date")
        val KEY_DAILY_LAST_SCORE = intPreferencesKey("daily_last_score")
        val KEY_DAILY_LAST_CORRECT = intPreferencesKey("daily_last_correct")
        val KEY_DAILY_LAST_CORRECTNESS = stringPreferencesKey("daily_last_correctness")
        val KEY_DAILY_BEST = intPreferencesKey("daily_best")
        val KEY_DAILY_PLAYED_COUNT = intPreferencesKey("daily_played_count")
    }
}

data class Stats(
    val personalBest: Int,
    val currentStreak: Int,
    val topStreak: Int,
    val roundsPlayed: Int,
    val roundsCorrect: Int,
    val seenIds: Set<String>,
    val seenOnboarding: Boolean,
    val daily: DailyStats,
)

data class DailyStats(
    val inProgressDate: String?,
    val inProgressRound: Int,
    val inProgressScore: Int,
    val inProgressStreak: Int,
    val inProgressCorrect: Int,
    val inProgressCorrectness: List<Boolean>,
    val lastCompletedDate: String?,
    val lastCompletedScore: Int,
    val lastCompletedCorrect: Int,
    val lastCompletedCorrectness: List<Boolean>,
    val bestScore: Int,
    val playedCount: Int,
)
