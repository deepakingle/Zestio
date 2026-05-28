package com.zestio.feature.auth

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.zestio.core.domain.model.UserRole
import com.zestio.feature.auth.login.LoginScreen
import com.zestio.feature.auth.onboarding.OnboardingScreen
import com.zestio.feature.auth.roleselect.RoleSelectScreen

private object AuthRoutes {
    const val GRAPH = "auth_graph"
    const val SPLASH = "auth/splash"
    const val LOGIN = "auth/login"
    const val ONBOARDING = "auth/onboarding"
    const val ROLE_SELECT = "auth/role_select"
}

fun NavGraphBuilder.AuthNavGraph(
    navController: NavHostController,
    onAuthSuccess: (UserRole) -> Unit
) {
    navigation(
        startDestination = AuthRoutes.SPLASH,
        route = AuthRoutes.GRAPH
    ) {
        // Splash — checks auth state and routes accordingly
        composable(AuthRoutes.SPLASH) {
            SplashScreen(
                onNavigateToLogin = {
                    navController.navigate(AuthRoutes.LOGIN) {
                        popUpTo(AuthRoutes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(AuthRoutes.ONBOARDING) {
                        popUpTo(AuthRoutes.SPLASH) { inclusive = true }
                    }
                },
                onAuthSuccess = onAuthSuccess
            )
        }

        // Login
        composable(AuthRoutes.LOGIN) {
            LoginScreen(
                onLoginSuccess = { role ->
                    onAuthSuccess(role)
                },
                onNavigateToOnboarding = {
                    navController.navigate(AuthRoutes.ONBOARDING)
                }
            )
        }

        // Onboarding
        composable(AuthRoutes.ONBOARDING) {
            OnboardingScreen(
                onOnboardingComplete = {
                    navController.navigate(AuthRoutes.LOGIN) {
                        popUpTo(AuthRoutes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        // Role Selection
        composable(AuthRoutes.ROLE_SELECT) {
            RoleSelectScreen(
                onRoleSelected = { role ->
                    onAuthSuccess(role)
                },
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }
    }
}
