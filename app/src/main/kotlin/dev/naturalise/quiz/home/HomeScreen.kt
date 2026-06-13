package dev.naturalise.quiz.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.naturalise.quiz.data.DailyStats
import dev.naturalise.quiz.data.Stats
import dev.naturalise.quiz.data.StatsStore
import java.time.LocalDate

private const val HARD_MODE_UNLOCK_TOP_STREAK = 10

@Composable
fun HomeScreen(
    statsStore: StatsStore,
    onEndless: () -> Unit,
    onHardEndless: () -> Unit,
    onDaily: () -> Unit,
    onStats: () -> Unit,
    onGlossary: () -> Unit,
    onAchievements: () -> Unit,
    onSettings: () -> Unit,
) {
    val stats by statsStore.stats.collectAsStateWithLifecycle(initialValue = null)
    val hardUnlocked = (stats?.topStreak ?: 0) >= HARD_MODE_UNLOCK_TOP_STREAK

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(20.dp))
        Text(
            "Spot the difference.",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            "Human, or AI. Train your eye.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DayStreakChip(stats?.dayStreak ?: 0, stats?.streakFreezes ?: 0)
        Spacer(Modifier.height(8.dp))

        ModeCard(
            title = "Daily",
            subtitle = dailySubtitle(stats?.daily),
            emphasised = true,
            onClick = onDaily,
        )
        ModeCard(
            title = "Endless",
            subtitle = "Pick from the full pool. Personal best: ${stats?.personalBest ?: 0}",
            emphasised = false,
            onClick = onEndless,
        )
        if (hardUnlocked) {
            ModeCard(
                title = "Hard endless",
                subtitle = "Subtle tells only. Longer passages.",
                emphasised = false,
                onClick = onHardEndless,
            )
        } else {
            ModeCard(
                title = "Hard endless",
                subtitle = "Unlocks at a top streak of $HARD_MODE_UNLOCK_TOP_STREAK. You're at ${stats?.topStreak ?: 0}.",
                emphasised = false,
                onClick = {},
                locked = true,
            )
        }
        ModeCard(
            title = "Tells library",
            subtitle = "Learn the AI patterns. Spot them faster.",
            emphasised = false,
            onClick = onGlossary,
        )
        ModeCard(
            title = "Achievements",
            subtitle = "${stats?.unlockedAchievements?.size ?: 0} / 12 unlocked.",
            emphasised = false,
            onClick = onAchievements,
        )
        ModeCard(
            title = "Stats",
            subtitle = "Your accuracy, streaks, history, and share card.",
            emphasised = false,
            onClick = onStats,
        )
        ModeCard(
            title = "Settings",
            subtitle = "Sounds, daily reminder, reset.",
            emphasised = false,
            onClick = onSettings,
        )
        Spacer(Modifier.height(20.dp))
    }
}

private fun dailySubtitle(daily: DailyStats?): String {
    if (daily == null) return "Today's set — same for everyone."
    val today = LocalDate.now().toString()
    return when {
        daily.lastCompletedDate == today -> "Done today. ${daily.lastCompletedScore} points."
        daily.inProgressDate == today && daily.inProgressRound > 0 ->
            "${daily.inProgressRound}/10 in progress."
        else -> "Today's set — same for everyone."
    }
}

@Composable
private fun DayStreakChip(dayStreak: Int, freezes: Int) {
    if (dayStreak <= 0 && freezes <= 0) return
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (dayStreak > 0) {
            Surface(shape = RoundedCornerShape(100), color = MaterialTheme.colorScheme.surfaceVariant) {
                Text(
                    "$dayStreak-day streak",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
        if (freezes > 0) {
            Surface(shape = RoundedCornerShape(100), color = MaterialTheme.colorScheme.surfaceVariant) {
                Text(
                    "$freezes freeze${if (freezes > 1) "s" else ""}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    subtitle: String,
    emphasised: Boolean,
    onClick: () -> Unit,
    locked: Boolean = false,
) {
    val container = when {
        emphasised -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surface
    }
    val titleColor = when {
        emphasised -> MaterialTheme.colorScheme.onPrimary
        locked -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }
    val subColor = when {
        emphasised -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val accent = when {
        locked -> MaterialTheme.colorScheme.outlineVariant
        emphasised -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.primary
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = container,
        border = if (emphasised) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = !locked, onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = titleColor)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = subColor)
            }
            Box(
                Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent),
            )
        }
    }
}

@Suppress("unused")
private val _statsType: Stats? = null
