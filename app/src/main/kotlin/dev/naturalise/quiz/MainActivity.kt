package dev.naturalise.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.naturalise.quiz.daily.DailyScreen
import dev.naturalise.quiz.daily.DailyViewModel
import dev.naturalise.quiz.data.ContentRepository
import dev.naturalise.quiz.data.StatsStore
import dev.naturalise.quiz.home.HomeScreen
import dev.naturalise.quiz.onboarding.OnboardingScreen
import dev.naturalise.quiz.quiz.QuizScreen
import dev.naturalise.quiz.quiz.QuizViewModel
import dev.naturalise.quiz.stats.StatsScreen
import dev.naturalise.quiz.ui.NaturaliseTheme

private object Route {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val ENDLESS = "endless"
    const val DAILY = "daily"
    const val STATS = "stats"
}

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
    val nav = rememberNavController()
    val statsSnapshot by stats.stats.collectAsStateWithLifecycle(initialValue = null)
    val startRoute = remember(statsSnapshot?.seenOnboarding) {
        if (statsSnapshot?.seenOnboarding == false) Route.ONBOARDING else Route.HOME
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
    ) {
        Column(Modifier.fillMaxSize()) {
            Wordmark()
            Box(Modifier.fillMaxSize()) {
                if (statsSnapshot == null) {
                    // First emission not in yet — render nothing for the split second.
                } else {
                    NavGraph(nav = nav, startRoute = startRoute, repo = repo, stats = stats)
                }
            }
        }
    }
}

@Composable
private fun NavGraph(
    nav: NavHostController,
    startRoute: String,
    repo: ContentRepository,
    stats: StatsStore,
) {
    NavHost(navController = nav, startDestination = startRoute) {
        composable(Route.ONBOARDING) {
            OnboardingScreen(statsStore = stats, onDone = {
                nav.navigate(Route.HOME) {
                    popUpTo(Route.ONBOARDING) { inclusive = true }
                }
            })
        }
        composable(Route.HOME) {
            HomeScreen(
                statsStore = stats,
                onEndless = { nav.navigate(Route.ENDLESS) },
                onDaily = { nav.navigate(Route.DAILY) },
                onStats = { nav.navigate(Route.STATS) },
            )
        }
        composable(Route.ENDLESS) {
            val vm: QuizViewModel = viewModel(factory = QuizViewModel.Factory(repo, stats))
            QuizScreen(vm)
        }
        composable(Route.DAILY) {
            val vm: DailyViewModel = viewModel(factory = DailyViewModel.Factory(repo, stats))
            DailyScreen(vm, onBack = { nav.popBackStack() })
        }
        composable(Route.STATS) {
            StatsScreen(stats)
        }
    }
}

@Composable
private fun Wordmark() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary),
        )
        Spacer(Modifier.size(10.dp))
        Text(
            "NATURALISE",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
