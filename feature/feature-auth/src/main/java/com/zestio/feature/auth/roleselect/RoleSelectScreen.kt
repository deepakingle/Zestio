package com.zestio.feature.auth.roleselect

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.domain.model.UserRole
import com.zestio.core.ui.components.ZestioGradientBackground
import com.zestio.core.ui.components.ZestioPrimaryButton
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioCard
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioTertiary
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme

private object RoleSelectStrings {
    const val TITLE = "I am a..."
    const val SUBTITLE = "Select your role to get started with Zestio"
    const val CONTINUE_BUTTON = "Continue"
}

private data class RoleCardData(
    val role: UserRole,
    val emoji: String,
    val accentColor: Color
)

private val roleCards = listOf(
    RoleCardData(
        role = UserRole.OWNER,
        emoji = "🏢",
        accentColor = ZestioPrimary
    ),
    RoleCardData(
        role = UserRole.TRAINER,
        emoji = "🏋️",
        accentColor = ZestioSecondary
    ),
    RoleCardData(
        role = UserRole.DIETITIAN,
        emoji = "🥗",
        accentColor = Color(0xFF4CAF50)
    ),
    RoleCardData(
        role = UserRole.TRAINEE,
        emoji = "🎯",
        accentColor = ZestioTertiary
    )
)

@Composable
fun RoleSelectScreen(
    onRoleSelected: (UserRole) -> Unit,
    onBackClick: () -> Unit,
    viewModel: RoleSelectViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedRole by viewModel.selectedRole.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is RoleSelectUiState.Success -> onRoleSelected(state.role)
            is RoleSelectUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
                viewModel.clearError()
            }
            else -> Unit
        }
    }

    val isLoading = uiState is RoleSelectUiState.Loading

    Box(modifier = Modifier.fillMaxSize()) {
        ZestioGradientBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ZestioTextPrimary
                        )
                    }
                }

                // Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = RoleSelectStrings.TITLE,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            brush = Brush.horizontalGradient(
                                colors = listOf(ZestioPrimary, ZestioSecondary)
                            )
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = RoleSelectStrings.SUBTITLE,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZestioTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Role Cards Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(roleCards) { cardData ->
                        RoleCard(
                            data = cardData,
                            isSelected = selectedRole == cardData.role,
                            onClick = { viewModel.selectRole(cardData.role) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Continue Button
                ZestioPrimaryButton(
                    text = RoleSelectStrings.CONTINUE_BUTTON,
                    onClick = viewModel::confirmRoleSelection,
                    enabled = selectedRole != null && !isLoading,
                    isLoading = isLoading,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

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

@Composable
private fun RoleCard(
    data: RoleCardData,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) data.accentColor else ZestioBorder,
        animationSpec = tween(200),
        label = "border_color"
    )

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) data.accentColor.copy(alpha = 0.1f) else ZestioCard,
        animationSpec = tween(200),
        label = "container_color"
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = borderColor
        ),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = ZestioTextPrimary
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 12.dp else 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Emoji with circular glow background
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isSelected) {
                            Brush.radialGradient(
                                colors = listOf(
                                    data.accentColor.copy(alpha = 0.3f),
                                    data.accentColor.copy(alpha = 0.1f)
                                )
                            )
                        } else {
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF2A2A3E),
                                    Color(0xFF1C1C2E)
                                )
                            )
                        }
                    )
            ) {
                Text(text = data.emoji, fontSize = 32.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = data.role.displayName,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) data.accentColor else ZestioTextPrimary,
                    textAlign = TextAlign.Center
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = data.role.description,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = ZestioTextHint,
                    textAlign = TextAlign.Center,
                    lineHeight = 14.sp
                ),
                maxLines = 3
            )
        }
    }
}

// ─── Previews ────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Role Select Screen")
@Composable
private fun RoleSelectScreenPreview() {
    ZestioTheme {
        ZestioGradientBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = RoleSelectStrings.TITLE,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            brush = Brush.horizontalGradient(
                                colors = listOf(ZestioPrimary, ZestioSecondary)
                            )
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = RoleSelectStrings.SUBTITLE,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZestioTextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(roleCards) { cardData ->
                        RoleCard(
                            data = cardData,
                            isSelected = cardData.role == UserRole.TRAINER,
                            onClick = {}
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                ZestioPrimaryButton(
                    text = RoleSelectStrings.CONTINUE_BUTTON,
                    onClick = {},
                    enabled = true,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Role Card — Selected")
@Composable
private fun RoleCardSelectedPreview() {
    ZestioTheme {
        Box(
            modifier = Modifier
                .background(ZestioCard)
                .padding(16.dp)
        ) {
            RoleCard(
                data = RoleCardData(
                    role = UserRole.TRAINER,
                    emoji = "🏋️",
                    accentColor = ZestioSecondary
                ),
                isSelected = true,
                onClick = {}
            )
        }
    }
}
