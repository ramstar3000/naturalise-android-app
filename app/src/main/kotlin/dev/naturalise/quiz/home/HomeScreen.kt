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
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Composable
fun HomeScreen(
    statsStore: StatsStore,
    onEndless: () -> Unit,
    onDaily: () -> Unit,
    onStats: () -> Unit,
    onGlossary: () -> Unit,
    onSettings: () -> Unit,
) {
    val stats by statsStore.stats.collectAsStateWithLifecycle(initialValue = null)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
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
        Spacer(Modifier.height(20.dp))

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
        ModeCard(
            title = "Tells library",
            subtitle = "Learn the AI patterns. Spot them faster.",
            emphasised = false,
            onClick = onGlossary,
        )
        ModeCard(
            title = "Stats",
            subtitle = "Your accuracy, streaks, and history.",
            emphasised = false,
            onClick = onStats,
        )
        ModeCard(
            title = "Settings",
            subtitle = "Sounds, daily reminder, reset.",
            emphasised = false,
            onClick = onSettings,
        )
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
private fun ModeCard(
    title: String,
    subtitle: String,
    emphasised: Boolean,
    onClick: () -> Unit,
) {
    val container = if (emphasised) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val title_ = if (emphasised) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val sub_ = if (emphasised) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = container,
        border = if (emphasised) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = title_)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = sub_)
            }
            Box(
                Modifier
                    .size(8.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (emphasised) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary),
            )
        }
    }
}

@Suppress("unused")
private val _statsType: Stats? = null
