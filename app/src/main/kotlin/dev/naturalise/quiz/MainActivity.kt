package dev.naturalise.quiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dev.naturalise.quiz.achievements.AchievementBus
import dev.naturalise.quiz.achievements.AchievementsScreen
import dev.naturalise.quiz.daily.DailyScreen
import dev.naturalise.quiz.daily.DailyViewModel
import dev.naturalise.quiz.data.ContentRepository
import dev.naturalise.quiz.data.StatsStore
import dev.naturalise.quiz.data.TellsRepository
import dev.naturalise.quiz.feedback.FeedbackController
import dev.naturalise.quiz.glossary.GlossaryScreen
import dev.naturalise.quiz.glossary.TellDetailScreen
import dev.naturalise.quiz.home.HomeScreen
import dev.naturalise.quiz.onboarding.OnboardingScreen
import dev.naturalise.quiz.quiz.QuizScreen
import dev.naturalise.quiz.quiz.QuizViewModel
import dev.naturalise.quiz.settings.SettingsScreen
import dev.naturalise.quiz.settings.SettingsStore
import dev.naturalise.quiz.stats.StatsScreen
import dev.naturalise.quiz.ui.NaturaliseTheme

private object Route {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val ENDLESS = "endless"
    const val HARD_ENDLESS = "endless_hard"
    const val DAILY = "daily"
    const val STATS = "stats"
    const val GLOSSARY = "glossary"
    const val SETTINGS = "settings"
    const val ACHIEVEMENTS = "achievements"
    const val TELL_DETAIL = "tell/{id}"
    fun tellDetail(id: String) = "tell/$id"
}

class MainActivity : ComponentActivity() {

    private lateinit var repo: ContentRepository
    private lateinit var stats: StatsStore
    private lateinit var tells: TellsRepository
    private lateinit var settings: SettingsStore
    private lateinit var feedback: FeedbackController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        repo = ContentRepository(applicationContext)
        stats = StatsStore(applicationContext)
        tells = TellsRepository(applicationContext)
        settings = SettingsStore(applicationContext)
        feedback = FeedbackController(applicationContext, settings, lifecycleScope)
        setContent {
            NaturaliseTheme {
                AppRoot(repo, stats, tells, settings, feedback)
            }
        }
    }
}

@Composable
private fun AppRoot(
    repo: ContentRepository,
    stats: StatsStore,
    tells: TellsRepository,
    settings: SettingsStore,
    feedback: FeedbackController,
) {
    val nav = rememberNavController()
    val statsSnapshot by stats.stats.collectAsStateWithLifecycle(initialValue = null)
    val startRoute = remember(statsSnapshot?.seenOnboarding) {
        if (statsSnapshot?.seenOnboarding == false) Route.ONBOARDING else Route.HOME
    }

    val currentEntry by nav.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route
    val canGoHome = currentRoute != null &&
        currentRoute != Route.HOME &&
        currentRoute != Route.ONBOARDING

    val snackbarHost = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        AchievementBus.unlocks.collect { ach ->
            snackbarHost.showSnackbar(message = "Unlocked: ${ach.title}")
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            // widthIn keeps line lengths legible on tablets and landscape.
            // Below the cap (phones) it's a no-op.
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
            ) {
                Wordmark(
                    canGoHome = canGoHome,
                    onHome = {
                        nav.navigate(Route.HOME) {
                            popUpTo(Route.HOME) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                )
                Box(Modifier.fillMaxSize()) {
                    if (statsSnapshot == null) {
                        // First emission not in yet — render nothing for the split second.
                    } else {
                        NavGraph(
                            nav = nav,
                            startRoute = startRoute,
                            repo = repo,
                            stats = stats,
                            tells = tells,
                            settings = settings,
                            feedback = feedback,
                        )
                    }
                }
            }
            SnackbarHost(
                hostState = snackbarHost,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
            ) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) { Text(data.visuals.message) }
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
    tells: TellsRepository,
    settings: SettingsStore,
    feedback: FeedbackController,
) {
    val openTell: (String) -> Unit = { id -> nav.navigate(Route.tellDetail(id)) }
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
                onHardEndless = { nav.navigate(Route.HARD_ENDLESS) },
                onDaily = { nav.navigate(Route.DAILY) },
                onStats = { nav.navigate(Route.STATS) },
                onGlossary = { nav.navigate(Route.GLOSSARY) },
                onAchievements = { nav.navigate(Route.ACHIEVEMENTS) },
                onSettings = { nav.navigate(Route.SETTINGS) },
            )
        }
        composable(Route.ENDLESS) {
            val vm: QuizViewModel = viewModel(
                factory = QuizViewModel.Factory(repo, stats, tells, feedback, hardOnly = false),
            )
            QuizScreen(vm, onOpenTell = openTell)
        }
        composable(Route.HARD_ENDLESS) {
            val vm: QuizViewModel = viewModel(
                key = "hard",
                factory = QuizViewModel.Factory(repo, stats, tells, feedback, hardOnly = true),
            )
            QuizScreen(vm, onOpenTell = openTell)
        }
        composable(Route.DAILY) {
            val vm: DailyViewModel = viewModel(
                factory = DailyViewModel.Factory(repo, stats, tells, feedback),
            )
            DailyScreen(vm, onBack = { nav.popBackStack() }, onOpenTell = openTell)
        }
        composable(Route.STATS) {
            StatsScreen(stats)
        }
        composable(Route.GLOSSARY) {
            GlossaryScreen(repo = tells, onOpenTell = openTell)
        }
        composable(Route.SETTINGS) {
            SettingsScreen(settingsStore = settings, statsStore = stats)
        }
        composable(Route.ACHIEVEMENTS) {
            AchievementsScreen(statsStore = stats)
        }
        composable(
            route = Route.TELL_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.StringType }),
        ) { entry ->
            val id = entry.arguments?.getString("id").orEmpty()
            TellDetailScreen(repo = tells, tellId = id)
        }
    }
}

@Composable
private fun Wordmark(canGoHome: Boolean, onHome: () -> Unit) {
    val rowModifier = Modifier
        .fillMaxWidth()
        .let { if (canGoHome) it.clickable(onClick = onHome) else it }
        .padding(horizontal = 28.dp, vertical = 18.dp)
    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        if (canGoHome) {
            Text(
                "‹",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.size(12.dp))
        }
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
