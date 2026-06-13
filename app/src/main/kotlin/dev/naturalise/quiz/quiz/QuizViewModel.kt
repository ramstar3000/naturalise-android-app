package dev.naturalise.quiz.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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

sealed interface QuizUi {
    data object Loading : QuizUi
    data class Error(val message: String) : QuizUi
    data class Question(
        val item: Item,
        val streak: Int,
        val personalBest: Int,
        val sessionScore: Int,
    ) : QuizUi
    data class Reveal(
        val item: Item,
        val chosen: Source,
        val correct: Boolean,
        val score: ScoreResult,
        val sessionScore: Int,
        val personalBest: Int,
    ) : QuizUi
}

class QuizViewModel(
    private val repo: ContentRepository,
    private val stats: StatsStore,
    private val tells: TellsRepository,
    private val feedback: FeedbackController?,
) : ViewModel() {

    suspend fun tellFor(id: String?): Tell? = tells.byId(id)

    private val _ui = MutableStateFlow<QuizUi>(QuizUi.Loading)
    val ui: StateFlow<QuizUi> = _ui.asStateFlow()

    private var pool: List<Item> = emptyList()
    private var queue: ArrayDeque<Item> = ArrayDeque()

    init { viewModelScope.launch { bootstrap() } }

    private suspend fun bootstrap() {
        try {
            pool = repo.loadAll()
            if (pool.isEmpty()) {
                _ui.value = QuizUi.Error("No quiz items bundled.")
                return
            }
            val current = stats.stats.first()
            queue = ArrayDeque(pool.shuffled())
            showNext(current.currentStreak, current.personalBest, sessionScore = 0)
        } catch (t: Throwable) {
            _ui.value = QuizUi.Error(t.message ?: "Failed to load items.")
        }
    }

    fun guess(chosen: Source) {
        val state = _ui.value as? QuizUi.Question ?: return
        val correct = chosen == state.item.source
        val result = scoreGuess(correct, state.streak)
        val newSession = state.sessionScore + result.scoreDelta
        val newPb = maxOf(state.personalBest, newSession)
        if (correct) feedback?.playCorrect() else feedback?.playWrong()
        viewModelScope.launch {
            stats.recordRound(
                scoreDelta = result.scoreDelta,
                newStreak = result.newStreak,
                correct = correct,
                itemId = state.item.id,
            )
        }
        _ui.value = QuizUi.Reveal(
            item = state.item,
            chosen = chosen,
            correct = correct,
            score = result,
            sessionScore = newSession,
            personalBest = newPb,
        )
    }

    fun next() {
        val reveal = _ui.value as? QuizUi.Reveal ?: return
        showNext(reveal.score.newStreak, reveal.personalBest, reveal.sessionScore)
    }

    private fun showNext(streak: Int, personalBest: Int, sessionScore: Int) {
        if (queue.isEmpty()) queue = ArrayDeque(pool.shuffled())
        val item = queue.removeFirst()
        _ui.value = QuizUi.Question(
            item = item,
            streak = streak,
            personalBest = personalBest,
            sessionScore = sessionScore,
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
            QuizViewModel(repo, stats, tells, feedback) as T
    }
}
