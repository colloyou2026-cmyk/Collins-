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
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.RacingRepository
import com.example.data.local.AppDatabase
import com.example.ui.RacingViewModel
import com.example.ui.screens.CareerScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.RaceHubScreen
import com.example.ui.screens.RaceScreen
import com.example.ui.theme.ApexDriftTheme

const val ROUTE_HUB = "hub"
const val ROUTE_GARAGE = "garage"
const val ROUTE_CAREER = "career"
const val ROUTE_RACE = "race"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TOP_DESTINATIONS = listOf(
    TopLevelDestination(ROUTE_HUB, R.string.nav_race, Icons.Filled.Flag, Icons.Outlined.Flag, "nav_tab_race"),
    TopLevelDestination(ROUTE_GARAGE, R.string.nav_garage, Icons.Filled.DirectionsCar, Icons.Outlined.DirectionsCar, "nav_tab_garage"),
    TopLevelDestination(ROUTE_CAREER, R.string.nav_career, Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_tab_career")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = AppDatabase.getInstance(applicationContext)
        val repository = RacingRepository(database.racingDao())

        setContent {
            ApexDriftTheme {
                val viewModel: RacingViewModel = viewModel(
                    factory = RacingViewModel.factory(repository)
                )
                ApexDriftAppShell(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ApexDriftAppShell(viewModel: RacingViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        statusBanner?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusBanner()
        }
    }

    val isRacing = currentRoute == ROUTE_RACE
    val showChrome = !isRacing && currentRoute in TOP_DESTINATIONS.map { it.route }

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
            contentWindowInsets = if (isRacing) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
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
                    startDestination = ROUTE_HUB,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HUB) {
                        RaceHubScreen(
                            state = state,
                            onSelectTrack = viewModel::selectTrack,
                            onSelectMode = viewModel::selectMode,
                            onUpdateControls = viewModel::updateControls,
                            onOpenGarage = { navigateToTab(ROUTE_GARAGE) },
                            onStartRace = {
                                navController.navigate(ROUTE_RACE) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(ROUTE_GARAGE) {
                        GarageScreen(
                            state = state,
                            onSelectCar = viewModel::selectCar,
                            onUnlockCar = viewModel::unlockCar,
                            onUpgradeCar = viewModel::upgradeCar,
                            onSelectPaint = viewModel::selectCarPaint
                        )
                    }

                    composable(ROUTE_CAREER) {
                        CareerScreen(state = state)
                    }

                    composable(ROUTE_RACE) {
                        val activeCar = state.activeCar
                        if (activeCar != null) {
                            RaceScreen(
                                track = state.activeTrack,
                                mode = state.activeMode,
                                playerCar = activeCar,
                                controlScheme = state.controlScheme,
                                autoThrottle = state.profile.autoThrottle,
                                onSaveRaceSummary = viewModel::saveRaceSummary,
                                onExitRace = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
