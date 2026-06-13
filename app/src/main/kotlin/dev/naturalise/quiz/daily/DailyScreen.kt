package dev.naturalise.quiz.daily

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.naturalise.quiz.data.Provenance
import dev.naturalise.quiz.data.Source
import dev.naturalise.quiz.data.Tell
import dev.naturalise.quiz.quiz.AiTellCard
import dev.naturalise.quiz.share.WordleCard

@Composable
fun DailyScreen(
    vm: DailyViewModel,
    onBack: () -> Unit,
    onOpenTell: (String) -> Unit = {},
) {
    val state by vm.ui.collectAsStateWithLifecycle()
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        when (val s = state) {
            is DailyUi.Loading -> Loading()
            is DailyUi.Error -> CenteredMessage(s.message, onBack)
            is DailyUi.AlreadyDone -> AlreadyDone(s, onBack)
            is DailyUi.Question -> Question(s, onGuess = vm::guess)
            is DailyUi.Reveal -> Reveal(
                s = s,
                tellLookup = vm::tellFor,
                onLearnMore = onOpenTell,
                onNext = vm::next,
            )
            is DailyUi.Summary -> Summary(s, onBack)
        }
    }
}

@Composable private fun Loading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun CenteredMessage(msg: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(msg, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onBack) { Text("Back") }
    }
}

@Composable
private fun AlreadyDone(s: DailyUi.AlreadyDone, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(20.dp))
            Text("Done today.", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(8.dp))
            Text(
                "You scored ${s.score} points and got ${s.correct} of ${s.total} on ${s.date}. Come back tomorrow for a new set.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (s.correctness.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                WordleGrid(s.correctness)
            }
        }
        Column(Modifier.fillMaxWidth()) {
            if (s.correctness.isNotEmpty()) {
                Button(
                    onClick = { WordleCard.share(context, s.date, s.score, s.correctness) },
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) { Text("Share result", style = MaterialTheme.typography.titleMedium) }
                Spacer(Modifier.height(10.dp))
            }
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) { Text("Back to home", style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
private fun Question(s: DailyUi.Question, onGuess: (Source) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        DailyHeader(roundIndex = s.roundIndex, total = s.totalRounds, score = s.score, streak = s.streak)
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        ) {
            Spacer(Modifier.height(28.dp))
            TopicPill(s.item.topic)
            Spacer(Modifier.height(20.dp))
            Text("Human, or AI?", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(24.dp))
            PassageCard(s.item.bodyText)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ChoiceButton("Human", primary = true, modifier = Modifier.weight(1f)) { onGuess(Source.HUMAN) }
            ChoiceButton("AI", primary = false, modifier = Modifier.weight(1f)) { onGuess(Source.AI) }
        }
    }
}

@Composable
private fun Reveal(
    s: DailyUi.Reveal,
    tellLookup: suspend (String?) -> Tell?,
    onLearnMore: (String) -> Unit,
    onNext: () -> Unit,
) {
    val tellId = s.item.provenance.dominantTellId.takeIf { s.item.source == Source.AI }
    var tell by remember(s.item.id) { mutableStateOf<Tell?>(null) }
    LaunchedEffect(s.item.id) { tell = tellLookup(tellId) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            DailyHeader(roundIndex = s.roundIndex, total = s.totalRounds, score = s.cumulativeScore, streak = s.score.newStreak)
            Spacer(Modifier.height(24.dp))
            val accent = if (s.correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(width = 3.dp, height = 44.dp).clip(RoundedCornerShape(2.dp)).background(accent))
                Spacer(Modifier.size(14.dp))
                Column {
                    Text(if (s.correct) "Correct" else "Wrong", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.onBackground)
                    Text(
                        if (s.correct) "+${s.score.scoreDelta} points" else "Actually ${sourceName(s.item.source)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            tell?.let { t ->
                Spacer(Modifier.height(20.dp))
                AiTellCard(
                    tell = t,
                    evidence = s.item.provenance.evidence,
                    onLearnMore = { onLearnMore(t.id) },
                )
            }
            Spacer(Modifier.height(20.dp))
            ProvenanceCard(s.item.provenance)
        }
        val isLast = s.roundIndex == s.totalRounds - 1
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(58.dp).padding(top = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) { Text(if (isLast) "See result" else "Next", style = MaterialTheme.typography.titleMedium) }
    }
}

@Composable
private fun Summary(s: DailyUi.Summary, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(20.dp))
            Text(
                if (s.isPersonalBest) "New personal best." else "Daily complete.",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "You scored ${s.score} points and got ${s.correct} of ${s.total} on ${s.date}.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(28.dp))
            WordleGrid(s.correctness)
        }
        Column(Modifier.fillMaxWidth()) {
            Button(
                onClick = { WordleCard.share(context, s.date, s.score, s.correctness) },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) { Text("Share result", style = MaterialTheme.typography.titleMedium) }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) { Text("Back to home", style = MaterialTheme.typography.titleMedium) }
        }
    }
}

@Composable
private fun WordleGrid(correctness: List<Boolean>) {
    val correctColor = MaterialTheme.colorScheme.primary
    val wrongColor = MaterialTheme.colorScheme.error
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        correctness.forEach { isCorrect ->
            Box(
                Modifier
                    .size(width = 24.dp, height = 28.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isCorrect) correctColor else wrongColor),
            )
        }
    }
}

@Composable
private fun DailyHeader(roundIndex: Int, total: Int, score: Int, streak: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "DAILY  •  ${roundIndex + 1} / $total",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            "$score pts  •  streak $streak",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun TopicPill(topic: String) {
    Surface(shape = RoundedCornerShape(100), color = MaterialTheme.colorScheme.surfaceVariant) {
        Text(
            topic.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun PassageCard(body: String) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
        )
    }
}

@Composable
private fun ChoiceButton(label: String, primary: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    if (primary) {
        Button(
            onClick = onClick,
            modifier = modifier.height(58.dp),
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) { Text(label, style = MaterialTheme.typography.titleMedium) }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier.height(58.dp),
            shape = shape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) { Text(label, style = MaterialTheme.typography.titleMedium) }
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
            Text(
                "PROVENANCE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
private fun Field(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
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
