package com.zestio.feature.auth.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.domain.model.UserRole
import com.zestio.core.ui.components.ZestioGradientBackground
import com.zestio.core.ui.components.ZestioPrimaryButton
import com.zestio.core.ui.components.ZestioTextButton
import com.zestio.core.ui.components.ZestioTextField
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme

private object LoginStrings {
    const val WORDMARK = "ZESTIO"
    const val TAGLINE = "Train Smart. Live Better."
    const val EMAIL_LABEL = "Email"
    const val EMAIL_PLACEHOLDER = "you@example.com"
    const val PASSWORD_LABEL = "Password"
    const val SIGN_IN_BUTTON = "Sign In"
    const val FORGOT_PASSWORD = "Forgot Password?"
    const val NEW_USER_PREFIX = "New to Zestio? "
    const val GET_STARTED = "Get Started"
}

@Composable
fun LoginScreen(
    onLoginSuccess: (UserRole) -> Unit,
    onNavigateToOnboarding: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }

    // Handle state changes
    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is LoginUiState.Success -> onLoginSuccess(state.role)
            is LoginUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.clearError()
            }
            else -> Unit
        }
    }

    val isLoading = uiState is LoginUiState.Loading

    Box(modifier = Modifier.fillMaxSize()) {
        ZestioGradientBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(80.dp))

                // ── Brand Section ───────────────────────────────────────
                Text(
                    text = LoginStrings.WORDMARK,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        brush = Brush.horizontalGradient(
                            colors = listOf(ZestioPrimary, ZestioSecondary)
                        )
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = LoginStrings.TAGLINE,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ZestioTextSecondary
                )

                Spacer(modifier = Modifier.height(60.dp))

                // ── Form Section ─────────────────────────────────────────
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { it / 2 }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ZestioTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                emailError = null
                            },
                            label = LoginStrings.EMAIL_LABEL,
                            placeholder = LoginStrings.EMAIL_PLACEHOLDER,
                            leadingIcon = Icons.Filled.Email,
                            keyboardType = KeyboardType.Email,
                            isError = emailError != null,
                            errorMessage = emailError,
                            enabled = !isLoading
                        )

                        ZestioTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = LoginStrings.PASSWORD_LABEL,
                            leadingIcon = Icons.Filled.Lock,
                            isPassword = true,
                            keyboardType = KeyboardType.Password,
                            enabled = !isLoading
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // ── Forgot Password ─────────────────────────────────────
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    ZestioTextButton(
                        text = LoginStrings.FORGOT_PASSWORD,
                        onClick = { /* TODO: Navigate to forgot password */ },
                        enabled = !isLoading
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── Sign In Button ──────────────────────────────────────
                ZestioPrimaryButton(
                    text = LoginStrings.SIGN_IN_BUTTON,
                    onClick = { viewModel.login(email, password) },
                    isLoading = isLoading,
                    enabled = email.isNotBlank() && password.isNotBlank() && !isLoading
                )

                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(24.dp))

                // ── Sign Up Prompt ──────────────────────────────────────
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LoginStrings.NEW_USER_PREFIX,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZestioTextSecondary
                    )
                    androidx.compose.material3.TextButton(
                        onClick = onNavigateToOnboarding,
                        enabled = !isLoading
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.SemiBold,
                                        brush = Brush.horizontalGradient(
                                            listOf(ZestioPrimary, ZestioSecondary)
                                        )
                                    )
                                ) {
                                    append(LoginStrings.GET_STARTED)
                                }
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // ── Snackbar ──────────────────────────────────────────────────
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
            snackbar = { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error
                )
            }
        )
    }
}

// ─── Previews ────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Login Screen")
@Composable
private fun LoginScreenPreview() {
    ZestioTheme {
        LoginScreenContent(
            email = "",
            password = "",
            isLoading = false,
            onEmailChange = {},
            onPasswordChange = {},
            onSignInClick = {},
            onForgotPasswordClick = {},
            onGetStartedClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Login Screen — Filled")
@Composable
private fun LoginScreenFilledPreview() {
    ZestioTheme {
        LoginScreenContent(
            email = "trainer@zestio.com",
            password = "password123",
            isLoading = false,
            onEmailChange = {},
            onPasswordChange = {},
            onSignInClick = {},
            onForgotPasswordClick = {},
            onGetStartedClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Login Screen — Loading")
@Composable
private fun LoginScreenLoadingPreview() {
    ZestioTheme {
        LoginScreenContent(
            email = "trainer@zestio.com",
            password = "password123",
            isLoading = true,
            onEmailChange = {},
            onPasswordChange = {},
            onSignInClick = {},
            onForgotPasswordClick = {},
            onGetStartedClick = {}
        )
    }
}

@Composable
private fun LoginScreenContent(
    email: String,
    password: String,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignInClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onGetStartedClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        ZestioGradientBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(80.dp))

                Text(
                    text = LoginStrings.WORDMARK,
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        brush = Brush.horizontalGradient(
                            colors = listOf(ZestioPrimary, ZestioSecondary)
                        )
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = LoginStrings.TAGLINE,
                    style = MaterialTheme.typography.bodyLarge,
                    color = ZestioTextSecondary
                )

                Spacer(modifier = Modifier.height(60.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    ZestioTextField(
                        value = email,
                        onValueChange = onEmailChange,
                        label = LoginStrings.EMAIL_LABEL,
                        placeholder = LoginStrings.EMAIL_PLACEHOLDER,
                        leadingIcon = Icons.Filled.Email,
                        keyboardType = KeyboardType.Email,
                        enabled = !isLoading
                    )

                    ZestioTextField(
                        value = password,
                        onValueChange = onPasswordChange,
                        label = LoginStrings.PASSWORD_LABEL,
                        leadingIcon = Icons.Filled.Lock,
                        isPassword = true,
                        keyboardType = KeyboardType.Password,
                        enabled = !isLoading
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    ZestioTextButton(text = LoginStrings.FORGOT_PASSWORD, onClick = onForgotPasswordClick)
                }

                Spacer(modifier = Modifier.height(24.dp))

                ZestioPrimaryButton(
                    text = LoginStrings.SIGN_IN_BUTTON,
                    onClick = onSignInClick,
                    isLoading = isLoading
                )

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = LoginStrings.NEW_USER_PREFIX,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZestioTextSecondary
                    )
                    androidx.compose.material3.TextButton(onClick = onGetStartedClick) {
                        Text(
                            text = LoginStrings.GET_STARTED,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = ZestioPrimary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
