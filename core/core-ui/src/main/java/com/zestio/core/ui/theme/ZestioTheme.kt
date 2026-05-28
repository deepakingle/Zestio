package com.zestio.core.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

// ─── Custom Composition Locals ────────────────────────────────────────────────
data class ZestioExtendedColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val border: Color,
    val card: Color,
    val textHint: Color,
    val textDisabled: Color,
    val gradientPrimarySecondary: List<Color>,
    val gradientPrimaryTertiary: List<Color>
)

val LocalZestioExtendedColors = staticCompositionLocalOf {
    ZestioExtendedColors(
        success = ZestioSuccess,
        successContainer = ZestioSuccessContainer,
        warning = ZestioWarning,
        warningContainer = ZestioWarningContainer,
        info = ZestioInfo,
        infoContainer = ZestioInfoContainer,
        border = ZestioBorder,
        card = ZestioCard,
        textHint = ZestioTextHint,
        textDisabled = ZestioTextDisabled,
        gradientPrimarySecondary = GradientPrimarySecondary,
        gradientPrimaryTertiary = GradientPrimaryTertiary
    )
}

// ─── Extension Property for Easy Access ──────────────────────────────────────
val MaterialTheme.extendedColors: ZestioExtendedColors
    @Composable
    get() = LocalZestioExtendedColors.current

// ─── Zestio Theme ─────────────────────────────────────────────────────────────
@Composable
fun ZestioTheme(
    content: @Composable () -> Unit
) {
    val extendedColors = ZestioExtendedColors(
        success = ZestioSuccess,
        successContainer = ZestioSuccessContainer,
        warning = ZestioWarning,
        warningContainer = ZestioWarningContainer,
        info = ZestioInfo,
        infoContainer = ZestioInfoContainer,
        border = ZestioBorder,
        card = ZestioCard,
        textHint = ZestioTextHint,
        textDisabled = ZestioTextDisabled,
        gradientPrimarySecondary = GradientPrimarySecondary,
        gradientPrimaryTertiary = GradientPrimaryTertiary
    )

    CompositionLocalProvider(
        LocalZestioExtendedColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = ZestioDarkColorScheme,
            typography = ZestioTypography,
            shapes = ZestioShapes
        ) {
            // Always fill with the dark background so no composable is
            // ever on a transparent / system-default white surface.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ZestioBackground)
            ) {
                content()
            }
        }
    }
}
