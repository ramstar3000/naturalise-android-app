package dev.naturalise.quiz.achievements

import dev.naturalise.quiz.data.Stats

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val condition: (Stats) -> Boolean,
)

object Achievements {

    val ALL: List<Achievement> = listOf(
        Achievement(
            id = "first_correct",
            title = "First sight",
            description = "Get your first correct guess.",
            condition = { it.roundsCorrect >= 1 },
        ),
        Achievement(
            id = "rounds_50",
            title = "Warmed up",
            description = "Play 50 rounds.",
            condition = { it.roundsPlayed >= 50 },
        ),
        Achievement(
            id = "rounds_500",
            title = "Marathon eye",
            description = "Play 500 rounds.",
            condition = { it.roundsPlayed >= 500 },
        ),
        Achievement(
            id = "streak_5",
            title = "On a roll",
            description = "Get 5 correct guesses in a row.",
            condition = { it.topStreak >= 5 },
        ),
        Achievement(
            id = "streak_10",
            title = "Sharp eye",
            description = "Get 10 correct guesses in a row.",
            condition = { it.topStreak >= 10 },
        ),
        Achievement(
            id = "streak_25",
            title = "Slop detector",
            description = "Get 25 correct guesses in a row.",
            condition = { it.topStreak >= 25 },
        ),
        Achievement(
            id = "pb_100",
            title = "Triple digits",
            description = "Reach a personal best of 100.",
            condition = { it.personalBest >= 100 },
        ),
        Achievement(
            id = "pb_500",
            title = "Five hundred club",
            description = "Reach a personal best of 500.",
            condition = { it.personalBest >= 500 },
        ),
        Achievement(
            id = "daily_first",
            title = "First daily done",
            description = "Complete your first Daily.",
            condition = { it.daily.playedCount >= 1 },
        ),
        Achievement(
            id = "daily_perfect",
            title = "Clean sweep",
            description = "Get 10/10 on a Daily.",
            condition = { it.daily.lastCompletedCorrect == 10 },
        ),
        Achievement(
            id = "day_streak_7",
            title = "One week strong",
            description = "Play the Daily 7 days in a row.",
            condition = { it.dayStreak >= 7 },
        ),
        Achievement(
            id = "day_streak_30",
            title = "Monthly devotee",
            description = "Play the Daily 30 days in a row.",
            condition = { it.dayStreak >= 30 },
        ),
    )

    fun byId(id: String): Achievement? = ALL.firstOrNull { it.id == id }
}
