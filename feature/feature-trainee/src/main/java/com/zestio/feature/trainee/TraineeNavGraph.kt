package com.zestio.feature.trainee

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioPrimaryContainer
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.feature.trainee.healthconnect.HealthConnectScreen
import com.zestio.feature.trainee.home.HomeScreen
import com.zestio.feature.trainee.meal.MealLoggerScreen
import com.zestio.feature.trainee.profile.TraineeProfileScreen
import com.zestio.feature.trainee.progress.ProgressScreen
import com.zestio.feature.trainee.workout.WorkoutPlayerScreen

@Composable
fun TraineeScaffold(onLogout: () -> Unit = {}) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = ZestioBackground,
        bottomBar = {
            NavigationBar(
                containerColor = ZestioSurface,
                tonalElevation = 0.dp
            ) {
                TraineeTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(TraineeTab.HOME.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ZestioPrimary,
                            selectedTextColor = ZestioPrimary,
                            unselectedIconColor = ZestioTextSecondary,
                            unselectedTextColor = ZestioTextSecondary,
                            indicatorColor = ZestioPrimaryContainer
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = TraineeTab.HOME.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(TraineeTab.HOME.route) {
                HomeScreen(
                    onStartWorkout = { navController.navigate(TraineeTab.WORKOUT.route) },
                    onLogout = onLogout
                )
            }
            composable(TraineeTab.WORKOUT.route) {
                WorkoutPlayerScreen(
                    onBack = { navController.navigateUp() }
                )
            }
            composable(TraineeTab.MEAL.route) {
                MealLoggerScreen()
            }
            composable(TraineeTab.PROGRESS.route) {
                ProgressScreen()
            }
            composable(TraineeTab.HEALTH.route) {
                HealthConnectScreen(
                    onBack = { navController.navigateUp() }
                )
            }
            composable(TraineeTab.PROFILE.route) {
                TraineeProfileScreen()
            }
        }
    }
}

fun NavGraphBuilder.traineeNavGraph(navController: NavHostController, onLogout: () -> Unit = {}) {
    navigation(
        startDestination = "trainee/home_scaffold",
        route = "trainee_graph"
    ) {
        composable("trainee/home_scaffold") {
            TraineeScaffold(onLogout = onLogout)
        }
    }
}
