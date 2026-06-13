package dev.naturalise.quiz.quiz

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.naturalise.quiz.data.Provenance
import dev.naturalise.quiz.data.Source
import dev.naturalise.quiz.data.Tell

@Composable
fun RevealView(
    s: QuizUi.Reveal,
    tellLookup: suspend (String?) -> Tell?,
    onLearnMore: (String) -> Unit,
    onNext: () -> Unit,
) {
    val tellId = s.item.provenance.dominantTellId.takeIf { s.item.source == Source.AI }
    var tell by remember(s.item.id) { mutableStateOf<Tell?>(null) }
    LaunchedEffect(s.item.id) { tell = tellLookup(tellId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Verdict(correct = s.correct, scoreDelta = s.score.scoreDelta)
            Spacer(Modifier.height(28.dp))
            AnswerRow(chosen = s.chosen, actual = s.item.source)
            tell?.let { t ->
                Spacer(Modifier.height(24.dp))
                AiTellCard(
                    tell = t,
                    evidence = s.item.provenance.evidence,
                    onLearnMore = { onLearnMore(t.id) },
                )
            }
            Spacer(Modifier.height(24.dp))
            ProvenanceCard(s.item.provenance)
            Spacer(Modifier.height(20.dp))
            StatsLine(
                sessionScore = s.sessionScore,
                personalBest = s.personalBest,
                streak = s.score.newStreak,
            )
        }
        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .padding(top = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text("Next", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Verdict(correct: Boolean, scoreDelta: Int) {
    val accent = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(width = 3.dp, height = 44.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent),
        )
        Spacer(Modifier.size(14.dp))
        Column {
            Text(
                if (correct) "Correct" else "Wrong",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                if (correct) "+$scoreDelta points" else "Streak reset",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AnswerRow(chosen: Source, actual: Source) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        AnswerChip(label = "You", value = sourceName(chosen), emphasised = false)
        AnswerChip(label = "Actual", value = sourceName(actual), emphasised = true)
    }
}

@Composable
private fun AnswerChip(label: String, value: String, emphasised: Boolean) {
    val container = if (emphasised) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val content = if (emphasised) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val sub = if (emphasised) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = container,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = sub)
            Spacer(Modifier.size(2.dp))
            Text(value, style = MaterialTheme.typography.titleMedium, color = content)
        }
    }
}

private fun sourceName(s: Source): String = if (s == Source.HUMAN) "Human" else "AI"

@Composable
private fun ProvenanceCard(p: Provenance) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(horizontal = 22.dp, vertical = 20.dp)) {
            SectionLabel("Provenance")
            Spacer(Modifier.height(12.dp))
            Field("Kind", p.kind)
            p.author?.let { Field("Author", it) }
            p.work?.let { Field("Work", it) }
            p.model?.let { Field("Model", it) }
            p.recipe?.let { Field("Recipe", it) }
            p.sourceUrl?.let { Field("Source", it) }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Field(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(width = 84.dp, height = 22.dp),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun StatsLine(sessionScore: Int, personalBest: Int, streak: Int) {
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        StatInline("Score", sessionScore.toString(), muted)
        Dot(muted)
        StatInline("Best", personalBest.toString(), muted)
        Dot(muted)
        StatInline("Streak", streak.toString(), muted)
    }
}

@Composable
private fun StatInline(label: String, value: String, muted: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = muted,
        )
        Spacer(Modifier.size(6.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun Dot(muted: Color) {
    Box(
        Modifier
            .size(3.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(muted.copy(alpha = 0.5f)),
    )
}
