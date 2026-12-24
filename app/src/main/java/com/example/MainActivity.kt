package com.example

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.repository.HistoryRepository
import com.example.ui.screens.CivilizationAtlasScreen
import com.example.ui.screens.EpochDetailScreen
import com.example.ui.screens.EventDetailScreen
import com.example.ui.screens.ParallelRealmsScreen
import com.example.ui.screens.TodayHistoryScreen
import com.example.ui.screens.TriviaArenaScreen
import com.example.ui.theme.ChronoAtlasTheme
import com.example.viewmodel.AtlasViewModel
import com.example.viewmodel.TodayHistoryViewModel
import com.example.viewmodel.TriviaViewModel

private const val ROUTE_TODAY = "today_history"
private const val ROUTE_ATLAS = "civilization_atlas"
private const val ROUTE_PARALLEL = "parallel_realms"
private const val ROUTE_TRIVIA = "trivia_arena"
private const val ROUTE_EVENT_DETAIL = "event_detail/{eventId}"
private const val ROUTE_EPOCH_DETAIL = "epoch_detail/{epochId}"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = ROUTE_TODAY,
        labelRes = R.string.nav_today,
        selectedIcon = Icons.Rounded.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_tab_today"
    ),
    TopLevelDestination(
        route = ROUTE_ATLAS,
        labelRes = R.string.nav_atlas,
        selectedIcon = Icons.Rounded.Public,
        unselectedIcon = Icons.Outlined.Public,
        testTag = "nav_tab_atlas"
    ),
    TopLevelDestination(
        route = ROUTE_PARALLEL,
        labelRes = R.string.nav_parallel,
        selectedIcon = Icons.Rounded.CompareArrows,
        unselectedIcon = Icons.Outlined.CompareArrows,
        testTag = "nav_tab_parallel"
    ),
    TopLevelDestination(
        route = ROUTE_TRIVIA,
        labelRes = R.string.nav_trivia,
        selectedIcon = Icons.Rounded.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_tab_trivia"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(true) }

            SideEffect {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(Color.Transparent.toArgb())
                } else {
                    SystemBarStyle.light(Color.Transparent.toArgb(), Color.Transparent.toArgb())
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            ChronoAtlasTheme(darkTheme = isDarkTheme) {
                ChronoAtlasAppShell(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

@Composable
private fun ChronoAtlasAppShell(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember(context) { HistoryRepository.getInstance(context) }

    val todayViewModel: TodayHistoryViewModel = viewModel(
        factory = remember(repository) { TodayHistoryViewModel.Factory(repository) }
    )
    val atlasViewModel: AtlasViewModel = viewModel(
        factory = remember(repository) { AtlasViewModel.Factory(repository) }
    )
    val triviaViewModel: TriviaViewModel = viewModel(
        factory = remember(repository) { TriviaViewModel.Factory(repository) }
    )

    val todayState by todayViewModel.uiState.collectAsStateWithLifecycle()
    val atlasState by atlasViewModel.uiState.collectAsStateWithLifecycle()
    val triviaState by triviaViewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in topLevelDestinations.map { it.route }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 680.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showTopLevelNav && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 6.dp
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_TODAY,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_TODAY) {
                        TodayHistoryScreen(
                            uiState = todayState,
                            isDarkTheme = isDarkTheme,
                            onToggleTheme = onToggleTheme,
                            onSelectDate = todayViewModel::selectDate,
                            onStepDay = todayViewModel::stepDay,
                            onJumpToday = todayViewModel::jumpToToday,
                            onJumpRandom = todayViewModel::jumpToRandomDay,
                            onSelectCategory = todayViewModel::selectCategory,
                            onSearchChange = todayViewModel::updateSearchQuery,
                            onRetrySync = todayViewModel::retrySync,
                            onEventClick = { eventId ->
                                navController.navigate("event_detail/${Uri.encode(eventId)}")
                            }
                        )
                    }

                    composable(ROUTE_ATLAS) {
                        CivilizationAtlasScreen(
                            uiState = atlasState,
                            onYearChange = atlasViewModel::updateYear,
                            onSelectCivilization = atlasViewModel::selectCivilization,
                            onEpochClick = { epochId ->
                                navController.navigate("epoch_detail/${Uri.encode(epochId)}")
                            }
                        )
                    }

                    composable(ROUTE_PARALLEL) {
                        ParallelRealmsScreen(
                            uiState = atlasState,
                            onSelectCentury = atlasViewModel::selectParallelCentury,
                            onToggleButterfly = atlasViewModel::toggleButterflyChain
                        )
                    }

                    composable(ROUTE_TRIVIA) {
                        TriviaArenaScreen(
                            uiState = triviaState,
                            onSwitchMode = triviaViewModel::switchMode,
                            onAnswerDuel = triviaViewModel::answerDuel,
                            onGuessedYearChange = triviaViewModel::updateGuessedYear,
                            onSubmitYearGuess = triviaViewModel::submitYearGuess,
                            onNextRound = triviaViewModel::nextRound
                        )
                    }

                    composable(
                        route = ROUTE_EVENT_DETAIL,
                        arguments = listOf(navArgument("eventId") { type = NavType.StringType })
                    ) { entry ->
                        val eventId = entry.arguments?.getString("eventId").orEmpty()
                        EventDetailScreen(
                            eventId = eventId,
                            loadEvent = todayViewModel::loadEventDetail,
                            eraContextProvider = todayViewModel::getEraContextForYear,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = ROUTE_EPOCH_DETAIL,
                        arguments = listOf(navArgument("epochId") { type = NavType.StringType })
                    ) { entry ->
                        val epochId = entry.arguments?.getString("epochId").orEmpty()
                        val epoch = remember(epochId) { atlasViewModel.getEpochById(epochId) }
                        EpochDetailScreen(
                            epoch = epoch,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
