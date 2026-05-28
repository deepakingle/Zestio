package com.zestio.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTheme

/**
 * A full-screen gradient background container that wraps content.
 * Uses a radial gradient at the top-left with primary color at low opacity
 * combined with a linear gradient to the background color for depth.
 */
@Composable
fun ZestioGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val backgroundGradient = Brush.radialGradient(
        colors = listOf(
            ZestioPrimary.copy(alpha = 0.15f),
            ZestioBackground
        ),
        center = Offset(0f, 0f),
        radius = 1200f
    )

    val overlayGradient = Brush.verticalGradient(
        colors = listOf(
            ZestioBackground.copy(alpha = 0f),
            ZestioBackground.copy(alpha = 0.7f),
            ZestioBackground
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ZestioBackground)
            .background(backgroundGradient)
    ) {
        // Additional subtle secondary glow at bottom-right
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            ZestioSecondary.copy(alpha = 0.05f),
                            ZestioBackground.copy(alpha = 0f)
                        ),
                        center = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
                        radius = 800f
                    )
                )
        )
        content()
    }
}

// ─── Previews ────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Gradient Background")
@Composable
private fun ZestioGradientBackgroundPreview() {
    ZestioTheme {
        ZestioGradientBackground {
            Text(
                text = "Content over gradient",
                color = ZestioTextPrimary
            )
        }
    }
}
