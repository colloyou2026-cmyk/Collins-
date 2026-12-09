package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.HistoryCatalog
import com.example.data.StudyRepository
import com.example.data.local.AppDatabase
import com.example.ui.StudyViewModel
import com.example.ui.screens.ChapterReaderScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.PracticeHubScreen
import com.example.ui.screens.TimelineScreen
import com.example.ui.theme.HistoryStudyTheme

const val ROUTE_HOME = "home"
const val ROUTE_TIMELINE = "timeline"
const val ROUTE_PRACTICE = "practice"
const val ROUTE_NOTES = "notes"
const val ROUTE_READER = "reader"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_DESTINATIONS = listOf(
    TopLevelDestination(ROUTE_HOME, R.string.nav_study, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_tab_study"),
    TopLevelDestination(ROUTE_TIMELINE, R.string.nav_timeline, Icons.Filled.Timeline, Icons.Outlined.Timeline, "nav_tab_timeline"),
    TopLevelDestination(ROUTE_PRACTICE, R.string.nav_practice, Icons.Filled.Quiz, Icons.Outlined.Quiz, "nav_tab_practice"),
    TopLevelDestination(ROUTE_NOTES, R.string.nav_notes, Icons.Filled.EditNote, Icons.Outlined.EditNote, "nav_tab_notes")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = StudyRepository(database.studyDao())

        setContent {
            HistoryStudyTheme {
                val viewModel: StudyViewModel = viewModel(
                    factory = StudyViewModel.factory(repository)
                )
                HistoryAppShell(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun HistoryAppShell(viewModel: StudyViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val activeQuiz by viewModel.activeQuiz.collectAsStateWithLifecycle()
    val activeFlashcards by viewModel.activeFlashcards.collectAsStateWithLifecycle()

    val showChrome = currentRoute in TOP_DESTINATIONS.map { it.route } &&
        activeQuiz == null && activeFlashcards == null

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (showChrome && !useNavRail) {
                    NavigationBar {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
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
                if (showChrome && useNavRail) {
                    NavigationRail {
                        TOP_DESTINATIONS.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            state = dashboardState,
                            onSelectFormFilter = viewModel::setFormFilter,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onOpenChapter = { chapterId ->
                                navController.navigate("$ROUTE_READER/$chapterId")
                            },
                            onToggleBookmark = viewModel::toggleChapterBookmark
                        )
                    }

                    composable(ROUTE_TIMELINE) {
                        TimelineScreen(
                            events = dashboardState.timelineEvents,
                            selectedFilter = dashboardState.timelineFilter,
                            onSelectFilter = viewModel::setTimelineFilter,
                            onOpenChapter = { chapterId ->
                                navController.navigate("$ROUTE_READER/$chapterId")
                            }
                        )
                    }

                    composable(ROUTE_PRACTICE) {
                        PracticeHubScreen(
                            state = dashboardState,
                            activeQuiz = activeQuiz,
                            activeFlashcards = activeFlashcards,
                            onStartQuiz = { form -> viewModel.startQuiz(formLevel = form) },
                            onSelectQuizOption = viewModel::selectQuizOption,
                            onSubmitQuizAnswer = viewModel::submitQuizAnswer,
                            onNextQuizQuestion = viewModel::nextQuizQuestion,
                            onCloseQuiz = viewModel::closeQuiz,
                            onStartFlashcards = { form -> viewModel.startFlashcards(formLevel = form) },
                            onFlipFlashcard = viewModel::flipFlashcard,
                            onRateFlashcard = viewModel::rateFlashcard,
                            onCloseFlashcards = viewModel::closeFlashcards
                        )
                    }

                    composable(ROUTE_NOTES) {
                        NotesScreen(
                            state = dashboardState,
                            onOpenChapter = { chapterId ->
                                navController.navigate("$ROUTE_READER/$chapterId")
                            },
                            onSaveNote = viewModel::saveStudyNote,
                            onDeleteNote = viewModel::deleteStudyNote
                        )
                    }

                    composable(
                        route = "$ROUTE_READER/{chapterId}",
                        arguments = listOf(navArgument("chapterId") { type = NavType.StringType })
                    ) { entry ->
                        val chapterId = entry.arguments?.getString("chapterId") ?: ""
                        val chapter = HistoryCatalog.getChapterById(chapterId)
                        if (chapter != null) {
                            val progress = dashboardState.progressByChapterId[chapter.id]
                            ChapterReaderScreen(
                                chapter = chapter,
                                isCompleted = progress?.isCompleted == true,
                                isBookmarked = progress?.isBookmarked == true,
                                onBack = { navController.popBackStack() },
                                onVisited = { viewModel.markChapterVisited(chapter.id) },
                                onToggleCompleted = { viewModel.toggleChapterCompleted(chapter.id) },
                                onToggleBookmark = { viewModel.toggleChapterBookmark(chapter.id) },
                                onStartChapterQuiz = {
                                    viewModel.startQuiz(chapterId = chapter.id)
                                    navigateToTab(ROUTE_PRACTICE)
                                },
                                onStartChapterFlashcards = {
                                    viewModel.startFlashcards(chapterId = chapter.id)
                                    navigateToTab(ROUTE_PRACTICE)
                                },
                                onSaveNote = { title, content ->
                                    viewModel.saveStudyNote(chapter = chapter, title = title, content = content)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
