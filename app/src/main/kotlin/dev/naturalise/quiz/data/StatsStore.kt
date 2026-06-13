package dev.naturalise.quiz.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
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
            roundsPlayed = prefs[KEY_ROUNDS] ?: 0,
            roundsCorrect = prefs[KEY_CORRECT] ?: 0,
            seenIds = prefs[KEY_SEEN] ?: emptySet(),
        )
    }

    suspend fun recordRound(scoreDelta: Int, newStreak: Int, correct: Boolean, itemId: String) {
        context.dataStore.edit { prefs ->
            val rounds = (prefs[KEY_ROUNDS] ?: 0) + 1
            val correctCount = (prefs[KEY_CORRECT] ?: 0) + if (correct) 1 else 0
            val sessionScore = (prefs[KEY_SESSION_SCORE] ?: 0) + scoreDelta
            prefs[KEY_ROUNDS] = rounds
            prefs[KEY_CORRECT] = correctCount
            prefs[KEY_STREAK] = newStreak
            prefs[KEY_SESSION_SCORE] = sessionScore
            val pb = prefs[KEY_PERSONAL_BEST] ?: 0
            if (sessionScore > pb) prefs[KEY_PERSONAL_BEST] = sessionScore
            prefs[KEY_SEEN] = (prefs[KEY_SEEN] ?: emptySet()) + itemId
        }
    }

    suspend fun resetSession() {
        context.dataStore.edit { prefs ->
            prefs[KEY_SESSION_SCORE] = 0
            prefs[KEY_STREAK] = 0
        }
    }

    private companion object {
        val KEY_PERSONAL_BEST = intPreferencesKey("personal_best")
        val KEY_STREAK = intPreferencesKey("current_streak")
        val KEY_SESSION_SCORE = intPreferencesKey("session_score")
        val KEY_ROUNDS = intPreferencesKey("rounds_played")
        val KEY_CORRECT = intPreferencesKey("rounds_correct")
        val KEY_SEEN = stringSetPreferencesKey("seen_ids")
    }
}

data class Stats(
    val personalBest: Int,
    val currentStreak: Int,
    val roundsPlayed: Int,
    val roundsCorrect: Int,
    val seenIds: Set<String>,
)
