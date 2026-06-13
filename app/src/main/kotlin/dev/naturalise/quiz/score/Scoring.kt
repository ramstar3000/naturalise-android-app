package dev.naturalise.quiz.score

/**
 * Kotlin port of packages/core/src/engine/scoring.ts in the HumanOrAI repo.
 * Formula is locked — keep this file in sync if the TS version ever changes.
 */
const val BASE_CORRECT_POINTS = 10
const val STREAK_CAP = 5
const val STREAK_MULTIPLIER = 2

data class ScoreBreakdown(
    val base: Int,
    val streakBonus: Int,
    val streakLength: Int,
)

data class ScoreResult(
    val scoreDelta: Int,
    val newStreak: Int,
    val breakdown: ScoreBreakdown,
)

fun scoreGuess(correct: Boolean, currentStreak: Int): ScoreResult {
    if (!correct) {
        return ScoreResult(0, 0, ScoreBreakdown(0, 0, 0))
    }
    val streakBonus = minOf(currentStreak, STREAK_CAP) * STREAK_MULTIPLIER
    val newStreak = currentStreak + 1
    val scoreDelta = BASE_CORRECT_POINTS + streakBonus
    return ScoreResult(
        scoreDelta = scoreDelta,
        newStreak = newStreak,
        breakdown = ScoreBreakdown(BASE_CORRECT_POINTS, streakBonus, newStreak),
    )
}
