package dev.naturalise.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.naturalise.quiz.data.ContentRepository
import dev.naturalise.quiz.data.StatsStore
import dev.naturalise.quiz.quiz.QuizScreen
import dev.naturalise.quiz.quiz.QuizViewModel
import dev.naturalise.quiz.ui.NaturaliseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = ContentRepository(applicationContext)
        val stats = StatsStore(applicationContext)
        setContent {
            NaturaliseTheme {
                AppRoot(repo, stats)
            }
        }
    }
}

@Composable
private fun AppRoot(repo: ContentRepository, stats: StatsStore) {
    val vm: QuizViewModel = viewModel(factory = QuizViewModel.Factory(repo, stats))
    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
    ) {
        QuizScreen(vm)
    }
}
