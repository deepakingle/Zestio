package com.zestio.feature.dietitian

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RestaurantMenu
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.feature.dietitian.clients.DietClientsScreen
import com.zestio.feature.dietitian.compliance.ComplianceScreen
import com.zestio.feature.dietitian.library.LibraryScreen
import com.zestio.feature.dietitian.mealplan.MealPlanScreen

private val DietPrimaryContainer = ZestioSecondary.copy(alpha = 0.15f)

private enum class DietitianTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    CLIENTS("dietitian/clients", "Clients", Icons.Default.Group),
    MEAL_PLANS("dietitian/meal-plans", "Plans", Icons.Default.RestaurantMenu),
    LIBRARY("dietitian/library", "Library", Icons.Default.MenuBook),
    COMPLIANCE("dietitian/compliance", "Compliance", Icons.Default.CheckCircle)
}

@Composable
fun DietitianScaffold(onLogout: () -> Unit = {}) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        containerColor = ZestioBackground,
        bottomBar = {
            NavigationBar(
                containerColor = ZestioSurface,
                tonalElevation = 0.dp
            ) {
                DietitianTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(DietitianTab.CLIENTS.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(imageVector = tab.icon, contentDescription = tab.label)
                        },
                        label = {
                            Text(text = tab.label, style = MaterialTheme.typography.labelSmall)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ZestioSecondary,
                            selectedTextColor = ZestioSecondary,
                            unselectedIconColor = ZestioTextSecondary,
                            unselectedTextColor = ZestioTextSecondary,
                            indicatorColor = DietPrimaryContainer
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = DietitianTab.CLIENTS.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(DietitianTab.CLIENTS.route) { DietClientsScreen(onLogout = onLogout) }
            composable(DietitianTab.MEAL_PLANS.route) { MealPlanScreen() }
            composable(DietitianTab.LIBRARY.route) { LibraryScreen() }
            composable(DietitianTab.COMPLIANCE.route) { ComplianceScreen() }
        }
    }
}

fun NavGraphBuilder.dietitianNavGraph(navController: NavHostController, onLogout: () -> Unit = {}) {
    navigation(
        startDestination = "dietitian/scaffold",
        route = "dietitian_graph"
    ) {
        composable("dietitian/scaffold") {
            DietitianScaffold(onLogout = onLogout)
        }
    }
}
