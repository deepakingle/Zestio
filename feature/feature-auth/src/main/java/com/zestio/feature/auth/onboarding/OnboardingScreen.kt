package com.zestio.feature.auth.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.zestio.core.ui.components.ZestioGradientBackground
import com.zestio.core.ui.components.ZestioPrimaryButton
import com.zestio.core.ui.components.ZestioTextButton
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioTertiary
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme

private object OnboardingStrings {
    const val SKIP = "Skip"
    const val NEXT = "Next"
    const val GET_STARTED = "Get Started"
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onOnboardingComplete: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isOnboardingComplete) {
        if (uiState.isOnboardingComplete) {
            onOnboardingComplete()
        }
    }

    val pagerState = rememberPagerState(pageCount = { uiState.totalPages })

    // Sync pager with ViewModel state
    LaunchedEffect(uiState.currentPage) {
        if (pagerState.currentPage != uiState.currentPage) {
            pagerState.animateScrollToPage(uiState.currentPage)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        viewModel.goToPage(pagerState.currentPage)
    }

    ZestioGradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Skip button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (!uiState.isLastPage) {
                    ZestioTextButton(
                        text = OnboardingStrings.SKIP,
                        onClick = viewModel::skipOnboarding
                    )
                }
            }

            // Pager content
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val pageData = uiState.pages[page]
                OnboardingPageContent(page = pageData)
            }

            // Page indicators
            PageIndicators(
                totalPages = uiState.totalPages,
                currentPage = uiState.currentPage,
                pages = uiState.pages
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Navigation button
            ZestioPrimaryButton(
                text = if (uiState.isLastPage) OnboardingStrings.GET_STARTED
                       else OnboardingStrings.NEXT,
                onClick = {
                    if (uiState.isLastPage) {
                        viewModel.completeOnboarding()
                    } else {
                        viewModel.nextPage()
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Emoji / Icon
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            page.highlightColor.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Text(
                text = page.emoji,
                fontSize = 80.sp
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Title with gradient
        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold,
                brush = Brush.horizontalGradient(
                    colors = listOf(page.highlightColor, ZestioSecondary)
                ),
                textAlign = TextAlign.Center
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Description
        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            color = ZestioTextSecondary,
            textAlign = TextAlign.Center,
            lineHeight = 26.sp
        )
    }
}

@Composable
private fun PageIndicators(
    totalPages: Int,
    currentPage: Int,
    pages: List<OnboardingPage>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalPages) { index ->
            val isSelected = index == currentPage
            val color by animateColorAsState(
                targetValue = if (isSelected) pages[index].highlightColor else ZestioTextHint,
                animationSpec = tween(300),
                label = "indicator_color_$index"
            )
            val width by animateDpAsState(
                targetValue = if (isSelected) 24.dp else 8.dp,
                animationSpec = tween(300),
                label = "indicator_width_$index"
            )

            Box(
                modifier = Modifier
                    .width(width)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

// ─── Previews ────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Onboarding Page 1")
@Composable
private fun OnboardingPage1Preview() {
    ZestioTheme {
        ZestioGradientBackground {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(1f))
                OnboardingPageContent(
                    page = OnboardingPage(
                        emoji = "🏋️",
                        title = "Your Gym, Your Rules",
                        description = "Manage every aspect of your gym from one powerful dashboard.",
                        highlightColor = ZestioPrimary
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                PageIndicators(
                    totalPages = 3,
                    currentPage = 0,
                    pages = listOf(
                        OnboardingPage("🏋️", "Page 1", "", ZestioPrimary),
                        OnboardingPage("💪", "Page 2", "", ZestioSecondary),
                        OnboardingPage("📈", "Page 3", "", ZestioTertiary)
                    )
                )
                Spacer(modifier = Modifier.height(32.dp))
                ZestioPrimaryButton(text = "Next", onClick = {})
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
