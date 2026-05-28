package com.zestio.core.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zestio.core.ui.theme.ZestioCard
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme

@Composable
fun ZestioProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    strokeWidth: Dp = 10.dp,
    color: Color = ZestioPrimary,
    backgroundColor: Color = ZestioCard,
    label: String? = null,
    value: String? = null
) {
    // Clamp progress to [0, 1]
    val clampedProgress = progress.coerceIn(0f, 1f)

    var targetProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(clampedProgress) {
        targetProgress = clampedProgress
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 800),
        label = "progress_animation"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(size)
        ) {
            Canvas(modifier = Modifier.size(size)) {
                val strokePx = strokeWidth.toPx()
                val diameter = size.toPx() - strokePx
                val topLeft = Offset(strokePx / 2, strokePx / 2)
                val arcSize = Size(diameter, diameter)

                // Background arc
                drawArc(
                    color = backgroundColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )

                // Progress arc
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }

            // Inner content
            if (value != null || label != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (value != null) {
                        Text(
                            text = value,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = ZestioTextPrimary,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                    if (label != null) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = ZestioTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        )
                    }
                }
            }
        }
    }
}

// ─── Previews ────────────────────────────────────────────────────────────────
@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Progress Ring — 75%")
@Composable
private fun ZestioProgressRingPreview() {
    ZestioTheme {
        ZestioProgressRing(
            progress = 0.75f,
            size = 120.dp,
            strokeWidth = 10.dp,
            value = "75%",
            label = "Complete"
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F, name = "Progress Ring — 0%")
@Composable
private fun ZestioProgressRingEmptyPreview() {
    ZestioTheme {
        ZestioProgressRing(
            progress = 0f,
            size = 100.dp,
            value = "0%",
            label = "Start"
        )
    }
}
