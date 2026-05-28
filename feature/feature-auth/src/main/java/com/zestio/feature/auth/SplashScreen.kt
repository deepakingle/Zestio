package com.zestio.feature.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.domain.model.UserRole
import com.zestio.core.ui.components.ZestioLoadingScreen

@Composable
internal fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    onAuthSuccess: (UserRole) -> Unit,
    viewModel: SplashViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state) {
        when (val s = state) {
            is SplashState.Authenticated -> onAuthSuccess(s.role)
            is SplashState.Unauthenticated -> {
                if (s.showOnboarding) onNavigateToOnboarding()
                else onNavigateToLogin()
            }
            SplashState.Loading -> Unit
        }
    }

    ZestioLoadingScreen()
}
