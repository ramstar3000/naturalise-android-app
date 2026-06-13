package dev.naturalise.quiz.achievements

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.naturalise.quiz.data.StatsStore

@Composable
fun AchievementsScreen(statsStore: StatsStore) {
    val stats by statsStore.stats.collectAsState(initial = null)
    val unlocked = stats?.unlockedAchievements ?: emptySet()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            "Achievements",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            "${unlocked.size}/${Achievements.ALL.size} unlocked.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))

        Achievements.ALL.forEach { ach ->
            AchievementRow(achievement = ach, isUnlocked = ach.id in unlocked)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun AchievementRow(achievement: Achievement, isUnlocked: Boolean) {
    val container = if (isUnlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val titleColor = if (isUnlocked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val bodyColor = if (isUnlocked) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = container,
        border = if (isUnlocked) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    achievement.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    achievement.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = bodyColor,
                )
            }
            Text(
                if (isUnlocked) "✓" else "🔒",
                style = MaterialTheme.typography.titleLarge,
                color = titleColor,
            )
        }
    }
}
