package dev.naturalise.quiz.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.naturalise.quiz.data.StatsStore
import dev.naturalise.quiz.share.ImageShare
import dev.naturalise.quiz.share.StreakShareCard
import kotlinx.coroutines.launch

@Composable
fun StatsScreen(statsStore: StatsStore) {
    val stats by statsStore.stats.collectAsState(initial = null)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 12.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Spacer(Modifier.height(8.dp))
        Text(
            "Stats",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )

        val s = stats
        val accuracyPct = if (s != null && s.roundsPlayed > 0) {
            (s.roundsCorrect * 100) / s.roundsPlayed
        } else 0

        StatsCard(
            sectionLabel = "Streaks",
            rows = listOf(
                "Day streak" to (s?.dayStreak ?: 0).toString(),
                "Streak freezes" to (s?.streakFreezes ?: 0).toString(),
                "Top round streak" to (s?.topStreak ?: 0).toString(),
            ),
        )

        StatsCard(
            sectionLabel = "Endless",
            rows = listOf(
                "Personal best" to (s?.personalBest ?: 0).toString(),
                "Rounds played" to (s?.roundsPlayed ?: 0).toString(),
                "Accuracy" to "$accuracyPct%",
            ),
        )

        StatsCard(
            sectionLabel = "Daily",
            rows = listOf(
                "Best daily score" to (s?.daily?.bestScore ?: 0).toString(),
                "Days played" to (s?.daily?.playedCount ?: 0).toString(),
                "Last result" to lastResult(s?.daily?.lastCompletedDate, s?.daily?.lastCompletedScore),
            ),
        )

        Text(
            "SHARE CARD",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // The graphicsLayer wrapper records draws on every frame so the
        // captured bitmap is always fresh — no extra render pass needed.
        Box(
            Modifier
                .fillMaxWidth()
                .drawWithContent {
                    layer.record { this@drawWithContent.drawContent() }
                    drawLayer(layer)
                },
        ) {
            if (s != null) StreakShareCard(stats = s)
        }

        Button(
            onClick = {
                val safe = s ?: return@Button
                scope.launch {
                    val bitmap = layer.toImageBitmap().asAndroidBitmap()
                    ImageShare.share(
                        context = context,
                        bitmap = bitmap,
                        filename = "naturalise-streak.png",
                        subject = "${safe.dayStreak}-day Naturalise streak",
                    )
                }
            },
            enabled = s != null,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) { Text("Share card", style = MaterialTheme.typography.titleMedium) }

        Spacer(Modifier.height(16.dp))
    }
}

private fun lastResult(date: String?, score: Int?): String =
    if (date == null) "—" else "$score on $date"

@Composable
private fun StatsCard(sectionLabel: String, rows: List<Pair<String, String>>) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 22.dp, vertical = 20.dp)) {
            Text(
                sectionLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
            rows.forEachIndexed { i, (label, value) ->
                if (i > 0) Box(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
