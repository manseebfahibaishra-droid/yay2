package com.example.expensetracker.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.R

val EditorialSerif = FontFamily(
    Font(R.font.editorial_serif_regular, FontWeight.Normal),
    Font(R.font.editorial_serif_semibold, FontWeight.SemiBold),
    Font(R.font.editorial_serif_bold, FontWeight.Bold)
)

val LedgerMono = FontFamily(
    Font(R.font.ledger_mono_regular, FontWeight.Normal),
    Font(R.font.ledger_mono_medium, FontWeight.Medium),
    Font(R.font.ledger_mono_bold, FontWeight.Bold)
)

data class LedgerTokens(
    val canvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceTint: Color,
    val ink: Color,
    val inkSecondary: Color,
    val border: Color,
    val borderStrong: Color,
    val accentForest: Color,
    val accentForestInk: Color,
    val positive: Color,
    val negative: Color,
    val warningSurface: Color
)

val LightLedgerTokens = LedgerTokens(
    canvas = Color(0xFFF6F4EE),
    surface = Color(0xFFFFFDF9),
    surfaceElevated = Color(0xFFEFECE2),
    surfaceTint = Color(0xFFE2ECE6),
    ink = Color(0xFF161917),
    inkSecondary = Color(0xFF474E4A),
    border = Color(0xFFC8C3B6),
    borderStrong = Color(0xFF161917),
    accentForest = Color(0xFF184E3E),
    accentForestInk = Color(0xFFF6F4EE),
    positive = Color(0xFF185E45),
    negative = Color(0xFFB33225),
    warningSurface = Color(0xFFFBEAE7)
)

// Pure AMOLED Black theme with crisp section separation
val DarkLedgerTokens = LedgerTokens(
    canvas = Color(0xFF000000),          // Pure AMOLED black
    surface = Color(0xFF0E0E0E),         // Distinct elevated dark card
    surfaceElevated = Color(0xFF171717), // Secondary nested surface
    surfaceTint = Color(0xFF091A14),     // Deep AMOLED emerald tint
    ink = Color(0xFFF5F3EC),             // High-contrast warm white
    inkSecondary = Color(0xFFB5B2A8),    // Muted warm gray
    border = Color(0xFF2B2F2D),          // Crisp 1dp section border
    borderStrong = Color(0xFF4D5450),    // Stronger active border
    accentForest = Color(0xFF6BC4A6),    // Luminous sage mint
    accentForestInk = Color(0xFF05140E), // Deep ink on accent
    positive = Color(0xFF6BC4A6),        // Gain green
    negative = Color(0xFFF27D70),        // Debit coral
    warningSurface = Color(0xFF24100E)   // Deep AMOLED warning tint
)

val LocalLedgerTokens = staticCompositionLocalOf { DarkLedgerTokens }

private val LightColors = lightColorScheme(
    primary = LightLedgerTokens.accentForest,
    onPrimary = LightLedgerTokens.accentForestInk,
    primaryContainer = LightLedgerTokens.surfaceTint,
    onPrimaryContainer = LightLedgerTokens.ink,
    secondary = Color(0xFF3C4942),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = LightLedgerTokens.surfaceElevated,
    onSecondaryContainer = LightLedgerTokens.ink,
    background = LightLedgerTokens.canvas,
    onBackground = LightLedgerTokens.ink,
    surface = LightLedgerTokens.surface,
    onSurface = LightLedgerTokens.ink,
    surfaceVariant = LightLedgerTokens.surfaceElevated,
    onSurfaceVariant = LightLedgerTokens.inkSecondary,
    outline = LightLedgerTokens.border,
    outlineVariant = LightLedgerTokens.border,
    error = LightLedgerTokens.negative,
    onError = Color(0xFFFFFFFF),
    errorContainer = LightLedgerTokens.warningSurface,
    onErrorContainer = LightLedgerTokens.negative
)

private val DarkColors = darkColorScheme(
    primary = DarkLedgerTokens.accentForest,
    onPrimary = DarkLedgerTokens.accentForestInk,
    primaryContainer = DarkLedgerTokens.surfaceTint,
    onPrimaryContainer = DarkLedgerTokens.ink,
    secondary = Color(0xFFB3CCC0),
    onSecondary = Color(0xFF1E352C),
    secondaryContainer = DarkLedgerTokens.surfaceElevated,
    onSecondaryContainer = DarkLedgerTokens.ink,
    background = DarkLedgerTokens.canvas,
    onBackground = DarkLedgerTokens.ink,
    surface = DarkLedgerTokens.surface,
    onSurface = DarkLedgerTokens.ink,
    surfaceVariant = DarkLedgerTokens.surfaceElevated,
    onSurfaceVariant = DarkLedgerTokens.inkSecondary,
    outline = DarkLedgerTokens.border,
    outlineVariant = DarkLedgerTokens.border,
    error = DarkLedgerTokens.negative,
    onError = Color(0xFF2B0B07),
    errorContainer = DarkLedgerTokens.warningSurface,
    onErrorContainer = DarkLedgerTokens.negative
)

val LedgerTypography = Typography(
    displayMedium = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    ),
    displaySmall = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodySmall = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

val LedgerShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

/**
 * Locks fontScale for UI chrome (headers, bottom nav, stat tiles) so large system fonts never clip text.
 */
@Composable
fun FixedFontScale(maxScale: Float = 1.0f, content: @Composable () -> Unit) {
    val current = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(
            density = current.density,
            fontScale = current.fontScale.coerceAtMost(maxScale)
        ),
        content = content
    )
}

@Composable
fun ExpenseTheme(
    darkTheme: Boolean = true, // Pure AMOLED black by default
    content: @Composable () -> Unit
) {
    val tokens = if (darkTheme) DarkLedgerTokens else LightLedgerTokens
    val scheme = if (darkTheme) DarkColors else LightColors
    val currentDensity = LocalDensity.current
    // Cap global fontScale at 1.08f so large system fonts remain readable without breaking layouts
    val cappedDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale.coerceIn(0.85f, 1.08f)
    )

    CompositionLocalProvider(
        LocalLedgerTokens provides tokens,
        LocalDensity provides cappedDensity
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = LedgerTypography,
            shapes = LedgerShapes,
            content = content
        )
    }
}
