package dev.naturalise.quiz.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.naturalise.quiz.data.Provenance
import dev.naturalise.quiz.data.Source

@Composable
fun RevealView(s: QuizUi.Reveal, onNext: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Verdict(correct = s.correct, scoreDelta = s.score.scoreDelta)
            Spacer(Modifier.height(20.dp))
            Text(
                "Actually: ${if (s.item.source == Source.HUMAN) "Human" else "AI"}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(16.dp))
            ProvenanceCard(s.item.provenance)
            Spacer(Modifier.height(20.dp))
            Text(
                "Session score: ${s.sessionScore}   •   Best: ${s.personalBest}   •   Streak: ${s.score.newStreak}",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(60.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(),
        ) {
            Text("Next", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun Verdict(correct: Boolean, scoreDelta: Int) {
    val title = if (correct) "Correct" else "Wrong"
    val tint = if (correct) Color(0xFF1F6F4A) else Color(0xFFA0334E)
    Text(title, style = MaterialTheme.typography.displaySmall, color = tint, fontWeight = FontWeight.Bold)
    Text(
        text = if (correct) "+$scoreDelta points" else "Streak reset",
        style = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
private fun ProvenanceCard(p: Provenance) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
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
private fun Field(label: String, value: String) {
    Text(label, style = MaterialTheme.typography.labelMedium)
    Text(value, style = MaterialTheme.typography.bodyMedium)
    Spacer(Modifier.height(8.dp))
}
