package com.zestio.app.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zestio.core.domain.model.UserRole
import com.zestio.feature.auth.AuthNavGraph
import com.zestio.feature.dietitian.dietitianNavGraph
import com.zestio.feature.owner.ownerNavGraph
import com.zestio.feature.trainee.traineeNavGraph
import com.zestio.feature.trainer.trainerNavGraph

@Composable
fun ZestioNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val onLogout: () -> Unit = {
        navController.navigate(NavigationRoutes.Auth.Graph.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = NavigationRoutes.Auth.Graph.route,
        modifier = modifier
    ) {
        AuthNavGraph(
            navController = navController,
            onAuthSuccess = { role ->
                val destination = when (role) {
                    UserRole.OWNER -> NavigationRoutes.Owner.Graph.route
                    UserRole.TRAINER -> NavigationRoutes.Trainer.Graph.route
                    UserRole.DIETITIAN -> NavigationRoutes.Dietitian.Graph.route
                    UserRole.TRAINEE -> NavigationRoutes.Trainee.Graph.route
                }
                navController.navigate(destination) {
                    popUpTo(NavigationRoutes.Auth.Graph.route) { inclusive = true }
                }
            }
        )

        // Owner Role Graph
        ownerNavGraph(navController, onLogout = onLogout)

        // Trainer Role Graph
        trainerNavGraph(navController, onLogout = onLogout)

        // Dietitian Role Graph
        dietitianNavGraph(navController, onLogout = onLogout)

        // Trainee Role Graph
        traineeNavGraph(navController, onLogout = onLogout)
    }
}
