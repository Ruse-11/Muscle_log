package com.musclelog.app.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.musclelog.app.ui.body.BodyScreen
import com.musclelog.app.ui.exercise.ExerciseEditorScreen
import com.musclelog.app.ui.exercise.ExerciseScreen
import com.musclelog.app.ui.history.HistoryScreen
import com.musclelog.app.ui.history.SessionDetailScreen
import com.musclelog.app.ui.muscle.MuscleDetailScreen
import com.musclelog.app.ui.muscle.MuscleListScreen
import com.musclelog.app.ui.settings.SettingsScreen
import com.musclelog.app.ui.split.DayEditorScreen
import com.musclelog.app.ui.split.SplitEditorScreen
import com.musclelog.app.ui.today.TodayScreen

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val bottomTabs = listOf(
    BottomTab(Routes.BODY, "Body", Icons.Default.AccessibilityNew),
    BottomTab(Routes.TODAY, "Today", Icons.Default.FitnessCenter),
    BottomTab(Routes.HISTORY, "History", Icons.Default.History),
    BottomTab(Routes.SETTINGS, "Settings", Icons.Default.Settings)
    // Phase 3 will append Weight and Calories tabs here
)

@Composable
fun MuscleLogNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val topLevelRoutes = bottomTabs.map { it.route }.toSet()
    val showBottomBar = currentDestination?.route in topLevelRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.BODY,
            // No cross-fade: the 3D body is a SurfaceView that would otherwise linger on top mid-transition.
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.BODY) {
                BodyScreen(
                    onOpenMuscle = { muscleId ->
                        navController.navigate(Routes.muscle(muscleId))
                    },
                    onOpenMuscleList = {
                        navController.navigate(Routes.MUSCLE_LIST)
                    },
                    onOpenToday = {
                        navController.navigate(Routes.TODAY) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Routes.MUSCLE_LIST) {
                MuscleListScreen(
                    onBack = { navController.popBackStack() },
                    onOpenMuscle = { muscleId ->
                        navController.navigate(Routes.muscle(muscleId))
                    }
                )
            }

            composable(
                route = Routes.MUSCLE,
                arguments = listOf(navArgument("muscleId") { type = NavType.LongType })
            ) {
                MuscleDetailScreen(
                    onBack = { navController.popBackStack() },
                    onOpenMuscle = { muscleId ->
                        navController.navigate(Routes.muscle(muscleId))
                    },
                    onOpenExercise = { exerciseId ->
                        navController.navigate(Routes.exercise(exerciseId))
                    },
                    onAddExercise = { defaultPrimaryId ->
                        navController.navigate(Routes.exerciseEditor(primaryMuscleId = defaultPrimaryId))
                    },
                    onEditExercise = { exerciseId ->
                        navController.navigate(Routes.exerciseEditor(exerciseId = exerciseId))
                    },
                    onOpenSession = { sessionId ->
                        navController.navigate(Routes.sessionDetail(sessionId))
                    }
                )
            }

            composable(Routes.TODAY) {
                TodayScreen(
                    onOpenExercise = { exerciseId, sessionId ->
                        navController.navigate(Routes.exercise(exerciseId, sessionId = sessionId, tab = 0))
                    },
                    onEditSplit = { splitId ->
                        navController.navigate(Routes.splitEditor(splitId))
                    }
                )
            }

            composable(
                route = Routes.EXERCISE,
                arguments = listOf(
                    navArgument("exerciseId") { type = NavType.LongType },
                    navArgument("sessionId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("tab") { type = NavType.IntType; defaultValue = 0 }
                )
            ) {
                ExerciseScreen(
                    onBack = { navController.popBackStack() },
                    onEditExercise = { exId ->
                        navController.navigate(Routes.exerciseEditor(exerciseId = exId))
                    }
                )
            }

            composable(
                route = Routes.EXERCISE_EDITOR,
                arguments = listOf(
                    navArgument("exerciseId") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("primaryMuscleId") { type = NavType.LongType; defaultValue = -1L }
                )
            ) {
                ExerciseEditorScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    onDeleted = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Routes.HISTORY) {
                HistoryScreen(
                    onOpenSession = { sessionId ->
                        navController.navigate(Routes.sessionDetail(sessionId))
                    },
                    onOpenMuscle = { muscleId ->
                        navController.navigate(Routes.muscle(muscleId))
                    },
                    onOpenExerciseHistory = { exerciseId ->
                        navController.navigate(Routes.exercise(exerciseId, tab = 1))
                    }
                )
            }

            composable(
                route = Routes.SESSION_DETAIL,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) {
                SessionDetailScreen(
                    onBack = { navController.popBackStack() },
                    onOpenExercise = { exerciseId ->
                        navController.navigate(Routes.exercise(exerciseId, tab = 1))
                    },
                    onCopiedToToday = {
                        navController.navigate(Routes.TODAY) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen()
            }

            composable(
                route = Routes.SPLIT_EDITOR,
                arguments = listOf(navArgument("splitId") { type = NavType.StringType })
            ) {
                SplitEditorScreen(
                    onBack = { navController.popBackStack() },
                    onOpenDay = { splitId, index -> navController.navigate(Routes.splitDay(splitId, index)) }
                )
            }

            composable(
                route = Routes.SPLIT_DAY,
                arguments = listOf(
                    navArgument("splitId") { type = NavType.StringType },
                    navArgument("dayIndex") { type = NavType.IntType }
                )
            ) {
                DayEditorScreen(
                    onBack = { navController.popBackStack() },
                    onNewExercise = { muscleId ->
                        navController.navigate(Routes.exerciseEditor(primaryMuscleId = muscleId))
                    }
                )
            }
        }
    }
}
