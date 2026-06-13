package dev.naturalise.quiz.achievements

import dev.naturalise.quiz.data.Stats
import dev.naturalise.quiz.data.StatsStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Process-wide bus that fires when an achievement is freshly unlocked.
 * ViewModels emit into it after stats mutate. UI collects (typically at
 * MainActivity level) to surface a snackbar.
 */
object AchievementBus {
    private val _unlocks = MutableSharedFlow<Achievement>(
        extraBufferCapacity = 4,
    )
    val unlocks: SharedFlow<Achievement> = _unlocks.asSharedFlow()

    fun emit(achievement: Achievement) {
        _unlocks.tryEmit(achievement)
    }
}

/**
 * Checks all known achievements against a fresh Stats snapshot. Returns the
 * achievements that should now be unlocked but weren't before. Persists them
 * via the supplied StatsStore and emits each on the AchievementBus.
 */
suspend fun checkAndAnnounceAchievements(stats: StatsStore, snapshot: Stats) {
    val newlyUnlocked = Achievements.ALL.filter {
        it.id !in snapshot.unlockedAchievements && it.condition(snapshot)
    }
    if (newlyUnlocked.isEmpty()) return
    stats.unlockAchievements(newlyUnlocked.map { it.id })
    newlyUnlocked.forEach { AchievementBus.emit(it) }
}
