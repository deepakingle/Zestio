package com.zestio.feature.auth.onboarding

data class OnboardingPage(
    val emoji: String,
    val title: String,
    val description: String,
    val highlightColor: androidx.compose.ui.graphics.Color =
        com.zestio.core.ui.theme.ZestioPrimary
)

data class OnboardingUiState(
    val currentPage: Int = 0,
    val pages: List<OnboardingPage> = defaultPages(),
    val isOnboardingComplete: Boolean = false
) {
    val isLastPage: Boolean get() = currentPage == pages.lastIndex
    val totalPages: Int get() = pages.size
}

private fun defaultPages() = listOf(
    OnboardingPage(
        emoji = "🏋️",
        title = "Your Gym, Your Rules",
        description = "Manage every aspect of your gym from one powerful dashboard. Staff, memberships, schedules, and revenue — all in one place.",
        highlightColor = com.zestio.core.ui.theme.ZestioPrimary
    ),
    OnboardingPage(
        emoji = "💪",
        title = "Expert Guidance",
        description = "Whether you're a trainer crafting workout programs or a dietitian building personalized meal plans, Zestio gives you the tools to deliver results.",
        highlightColor = com.zestio.core.ui.theme.ZestioSecondary
    ),
    OnboardingPage(
        emoji = "📈",
        title = "Track Every Rep",
        description = "Log your workouts, monitor your nutrition, and visualize your progress over time. Your transformation journey starts here.",
        highlightColor = com.zestio.core.ui.theme.ZestioTertiary
    )
)
