package dev.naturalise.quiz.daily

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.naturalise.quiz.achievements.checkAndAnnounceAchievements
import dev.naturalise.quiz.data.ContentRepository
import dev.naturalise.quiz.data.Item
import dev.naturalise.quiz.data.Source
import dev.naturalise.quiz.data.StatsStore
import dev.naturalise.quiz.data.Tell
import dev.naturalise.quiz.data.TellsRepository
import dev.naturalise.quiz.feedback.FeedbackController
import dev.naturalise.quiz.score.ScoreResult
import dev.naturalise.quiz.score.scoreGuess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.random.Random

private const val ROUNDS_PER_DAY = 10

sealed interface DailyUi {
    data object Loading : DailyUi
    data class Error(val message: String) : DailyUi
    data class AlreadyDone(
        val date: String,
        val score: Int,
        val correct: Int,
        val total: Int,
        val correctness: List<Boolean>,
    ) : DailyUi
    data class Question(
        val item: Item,
        val roundIndex: Int,
        val totalRounds: Int,
        val score: Int,
        val streak: Int,
        val date: String,
    ) : DailyUi
    data class Reveal(
        val item: Item,
        val chosen: Source,
        val correct: Boolean,
        val score: ScoreResult,
        val cumulativeScore: Int,
        val roundIndex: Int,
        val totalRounds: Int,
        val date: String,
    ) : DailyUi
    data class Summary(
        val score: Int,
        val correct: Int,
        val total: Int,
        val date: String,
        val isPersonalBest: Boolean,
        val correctness: List<Boolean>,
    ) : DailyUi
}

class DailyViewModel(
    private val repo: ContentRepository,
    private val stats: StatsStore,
    private val tells: TellsRepository,
    private val feedback: FeedbackController?,
    private val clock: () -> LocalDate = LocalDate::now,
) : ViewModel() {

    suspend fun tellFor(id: String?): Tell? = tells.byId(id)

    private val _ui = MutableStateFlow<DailyUi>(DailyUi.Loading)
    val ui: StateFlow<DailyUi> = _ui.asStateFlow()

    private var queue: List<Item> = emptyList()
    private var streak = 0
    private var cumulative = 0
    private var correctCount = 0
    private var roundIndex = 0
    private val correctness = mutableListOf<Boolean>()
    private var today: String = ""

    init { viewModelScope.launch { bootstrap() } }

    private suspend fun bootstrap() {
        try {
            val pool = repo.loadAll()
            if (pool.isEmpty()) { _ui.value = DailyUi.Error("No items bundled."); return }
            today = clock().toString()
            queue = dailyQueue(pool, clock(), ROUNDS_PER_DAY)
            val snap = stats.stats.first()

            if (snap.daily.lastCompletedDate == today) {
                _ui.value = DailyUi.AlreadyDone(
                    date = today,
                    score = snap.daily.lastCompletedScore,
                    correct = snap.daily.lastCompletedCorrect,
                    total = ROUNDS_PER_DAY,
                    correctness = snap.daily.lastCompletedCorrectness,
                )
                return
            }

            if (snap.daily.inProgressDate == today && snap.daily.inProgressRound in 1 until ROUNDS_PER_DAY) {
                roundIndex = snap.daily.inProgressRound
                cumulative = snap.daily.inProgressScore
                streak = snap.daily.inProgressStreak
                correctCount = snap.daily.inProgressCorrect
                correctness.clear()
                correctness.addAll(snap.daily.inProgressCorrectness)
            } else {
                roundIndex = 0; cumulative = 0; streak = 0; correctCount = 0
                correctness.clear()
            }
            emitQuestion()
        } catch (t: Throwable) {
            _ui.value = DailyUi.Error(t.message ?: "Daily load failed.")
        }
    }

    fun guess(chosen: Source) {
        val item = queue.getOrNull(roundIndex) ?: return
        val correct = chosen == item.source
        val result = scoreGuess(correct, streak)
        cumulative += result.scoreDelta
        streak = result.newStreak
        if (correct) correctCount += 1
        correctness += correct
        if (correct) feedback?.playCorrect() else feedback?.playWrong()
        _ui.value = DailyUi.Reveal(
            item = item,
            chosen = chosen,
            correct = correct,
            score = result,
            cumulativeScore = cumulative,
            roundIndex = roundIndex,
            totalRounds = ROUNDS_PER_DAY,
            date = today,
        )
    }

    fun next() {
        if (_ui.value !is DailyUi.Reveal) return
        roundIndex += 1
        viewModelScope.launch {
            if (roundIndex >= ROUNDS_PER_DAY) {
                val previousBest = stats.stats.first().daily.bestScore
                stats.finaliseDaily(
                    date = today,
                    score = cumulative,
                    correct = correctCount,
                    correctness = correctness.toList(),
                )
                checkAndAnnounceAchievements(stats, stats.stats.first())
                _ui.value = DailyUi.Summary(
                    score = cumulative,
                    correct = correctCount,
                    total = ROUNDS_PER_DAY,
                    date = today,
                    isPersonalBest = cumulative > previousBest,
                    correctness = correctness.toList(),
                )
            } else {
                stats.saveDailyProgress(
                    date = today,
                    round = roundIndex,
                    score = cumulative,
                    streak = streak,
                    correct = correctCount,
                    correctness = correctness.toList(),
                )
                emitQuestion()
            }
        }
    }

    private fun emitQuestion() {
        val item = queue.getOrNull(roundIndex) ?: return
        _ui.value = DailyUi.Question(
            item = item,
            roundIndex = roundIndex,
            totalRounds = ROUNDS_PER_DAY,
            score = cumulative,
            streak = streak,
            date = today,
        )
    }

    class Factory(
        private val repo: ContentRepository,
        private val stats: StatsStore,
        private val tells: TellsRepository,
        private val feedback: FeedbackController?,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DailyViewModel(repo, stats, tells, feedback) as T
    }
}

internal fun dailyQueue(pool: List<Item>, date: LocalDate, size: Int): List<Item> {
    if (pool.isEmpty()) return emptyList()
    val rng = Random(date.toEpochDay())
    val shuffled = pool.shuffled(rng)
    return shuffled.take(size.coerceAtMost(shuffled.size))
}
