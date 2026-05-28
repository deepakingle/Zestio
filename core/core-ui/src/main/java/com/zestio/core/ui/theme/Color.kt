package com.zestio.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

// ─── Background & Surface ────────────────────────────────────────────────────
val ZestioBackground = Color(0xFF0A0A0F)
val ZestioSurface = Color(0xFF14141F)
val ZestioCard = Color(0xFF1C1C2E)
val ZestioBorder = Color(0xFF2A2A3E)
val ZestioSurfaceVariant = Color(0xFF1F1F30)

// ─── Brand / Primary ─────────────────────────────────────────────────────────
val ZestioPrimary = Color(0xFF6C63FF)
val ZestioPrimaryLight = Color(0xFF9D97FF)
val ZestioPrimaryDark = Color(0xFF4A43CC)
val ZestioPrimaryContainer = Color(0xFF1A1940)

// ─── Secondary / Cyan ────────────────────────────────────────────────────────
val ZestioSecondary = Color(0xFF00E5FF)
val ZestioSecondaryLight = Color(0xFF7FFFFF)
val ZestioSecondaryDark = Color(0xFF00B2CC)
val ZestioSecondaryContainer = Color(0xFF002A33)

// ─── Tertiary / Coral ────────────────────────────────────────────────────────
val ZestioTertiary = Color(0xFFFF6B6B)
val ZestioTertiaryLight = Color(0xFFFF9999)
val ZestioTertiaryDark = Color(0xFFCC4444)
val ZestioTertiaryContainer = Color(0xFF330000)

// ─── Semantic Colors ─────────────────────────────────────────────────────────
val ZestioSuccess = Color(0xFF4CAF50)
val ZestioSuccessContainer = Color(0xFF0A2E0B)
val ZestioError = Color(0xFFFF4444)
val ZestioErrorContainer = Color(0xFF330000)
val ZestioWarning = Color(0xFFFF9800)
val ZestioWarningContainer = Color(0xFF331F00)
val ZestioInfo = Color(0xFF2196F3)
val ZestioInfoContainer = Color(0xFF001833)

// ─── Text ────────────────────────────────────────────────────────────────────
val ZestioTextPrimary = Color(0xFFFFFFFF)
val ZestioTextSecondary = Color(0xFF9999BB)
val ZestioTextHint = Color(0xFF55557A)
val ZestioTextDisabled = Color(0xFF3A3A55)
val ZestioTextOnPrimary = Color(0xFFFFFFFF)

// ─── Gradient Presets ────────────────────────────────────────────────────────
val GradientPrimarySecondary = listOf(ZestioPrimary, ZestioSecondary)
val GradientPrimaryTertiary = listOf(ZestioPrimary, ZestioTertiary)
val GradientSecondaryTertiary = listOf(ZestioSecondary, ZestioTertiary)
val GradientSurface = listOf(ZestioSurface, ZestioCard)
val GradientDark = listOf(ZestioBackground, ZestioSurface)

// ─── Material3 Color Scheme ───────────────────────────────────────────────────
val ZestioDarkColorScheme = darkColorScheme(
    primary = ZestioPrimary,
    onPrimary = ZestioTextOnPrimary,
    primaryContainer = ZestioPrimaryContainer,
    onPrimaryContainer = ZestioPrimaryLight,
    secondary = ZestioSecondary,
    onSecondary = Color(0xFF001F24),
    secondaryContainer = ZestioSecondaryContainer,
    onSecondaryContainer = ZestioSecondaryLight,
    tertiary = ZestioTertiary,
    onTertiary = Color(0xFF330000),
    tertiaryContainer = ZestioTertiaryContainer,
    onTertiaryContainer = ZestioTertiaryLight,
    error = ZestioError,
    onError = Color(0xFF1A0000),
    errorContainer = ZestioErrorContainer,
    onErrorContainer = Color(0xFFFFB4AB),
    background = ZestioBackground,
    onBackground = ZestioTextPrimary,
    surface = ZestioSurface,
    onSurface = ZestioTextPrimary,
    surfaceVariant = ZestioSurfaceVariant,
    onSurfaceVariant = ZestioTextSecondary,
    outline = ZestioBorder,
    outlineVariant = Color(0xFF1E1E30),
    scrim = Color(0x99000000),
    inverseSurface = Color(0xFFE6E1E5),
    inverseOnSurface = Color(0xFF1C1B1F),
    inversePrimary = ZestioPrimaryDark,
)
