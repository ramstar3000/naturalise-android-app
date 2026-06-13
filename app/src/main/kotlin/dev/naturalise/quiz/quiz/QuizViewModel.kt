package dev.naturalise.quiz.quiz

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
import dev.naturalise.quiz.data.isHard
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
        val hardMode: Boolean,
    ) : QuizUi
    data class Reveal(
        val item: Item,
        val chosen: Source,
        val correct: Boolean,
        val score: ScoreResult,
        val sessionScore: Int,
        val personalBest: Int,
        val hardMode: Boolean,
    ) : QuizUi
}

class QuizViewModel(
    private val repo: ContentRepository,
    private val stats: StatsStore,
    private val tells: TellsRepository,
    private val feedback: FeedbackController?,
    private val hardOnly: Boolean = false,
) : ViewModel() {

    suspend fun tellFor(id: String?): Tell? = tells.byId(id)

    private val _ui = MutableStateFlow<QuizUi>(QuizUi.Loading)
    val ui: StateFlow<QuizUi> = _ui.asStateFlow()

    private var pool: List<Item> = emptyList()
    private var queue: ArrayDeque<Item> = ArrayDeque()

    init { viewModelScope.launch { bootstrap() } }

    private suspend fun bootstrap() {
        try {
            val all = repo.loadAll()
            if (all.isEmpty()) {
                _ui.value = QuizUi.Error("No quiz items bundled.")
                return
            }
            pool = if (hardOnly) {
                val hard = all.filter { it.isHard() }
                if (hard.size >= 6) hard else all
            } else {
                all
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
            checkAndAnnounceAchievements(stats, stats.stats.first())
        }
        _ui.value = QuizUi.Reveal(
            item = state.item,
            chosen = chosen,
            correct = correct,
            score = result,
            sessionScore = newSession,
            personalBest = newPb,
            hardMode = hardOnly,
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
            hardMode = hardOnly,
        )
    }

    class Factory(
        private val repo: ContentRepository,
        private val stats: StatsStore,
        private val tells: TellsRepository,
        private val feedback: FeedbackController?,
        private val hardOnly: Boolean = false,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            QuizViewModel(repo, stats, tells, feedback, hardOnly) as T
    }
}
