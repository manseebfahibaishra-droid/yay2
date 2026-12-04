package com.example.expensetracker.ui

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
    canvas = Color(0xFFF6F4EE),          // Warm archival paper
    surface = Color(0xFFFFFDF9),         // Crisp ivory card surface
    surfaceElevated = Color(0xFFEFECE2), // Subtle warm stone shift
    surfaceTint = Color(0xFFE2ECE6),     // Muted botanical sage wash
    ink = Color(0xFF161917),             // Deep charcoal ink (WCAG AAA)
    inkSecondary = Color(0xFF474E4A),    // High-contrast slate (> 7:1 on paper)
    border = Color(0xFFC8C3B6),          // Hard 1dp architectural hairline
    borderStrong = Color(0xFF161917),    // High-contrast structural rule
    accentForest = Color(0xFF184E3E),    // Deep forest green
    accentForestInk = Color(0xFFF6F4EE), // Paper ink on forest
    positive = Color(0xFF185E45),        // Deep emerald ledger gain
    negative = Color(0xFFB33225),        // Terracotta brick debit
    warningSurface = Color(0xFFFBEAE7)   // Soft terracotta tint
)

val DarkLedgerTokens = LedgerTokens(
    canvas = Color(0xFF121413),          // Deep obsidian slate
    surface = Color(0xFF1A1D1B),         // Elevated charcoal surface
    surfaceElevated = Color(0xFF232724), // Secondary stone surface
    surfaceTint = Color(0xFF192B24),     // Deep pine wash
    ink = Color(0xFFF2EFE7),             // Warm bone ink (95%+ contrast)
    inkSecondary = Color(0xFFC4C0B5),    // >80% opacity warm stone
    border = Color(0xFF393E3B),          // Hard 1dp structural hairline
    borderStrong = Color(0xFFD5D0C3),    // Crisp rule
    accentForest = Color(0xFF6BC4A6),    // Luminous sage mint
    accentForestInk = Color(0xFF0E1F19), // Deep forest ink
    positive = Color(0xFF6BC4A6),        // Sage emerald gain
    negative = Color(0xFFF27D70),        // Warm coral terracotta debit
    warningSurface = Color(0xFF331C19)   // Deep terracotta wash
)

val LocalLedgerTokens = staticCompositionLocalOf { LightLedgerTokens }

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
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    displaySmall = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = EditorialSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodySmall = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = LedgerMono,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 19.sp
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
        lineHeight = 15.sp
    )
)

// Architectural sharp shapes: 4dp for buttons/inputs, 8dp max for cards
val LedgerShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

@Composable
fun ExpenseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val tokens = if (darkTheme) DarkLedgerTokens else LightLedgerTokens
    val scheme = if (darkTheme) DarkColors else LightColors
    CompositionLocalProvider(LocalLedgerTokens provides tokens) {
        MaterialTheme(
            colorScheme = scheme,
            typography = LedgerTypography,
            shapes = LedgerShapes,
            content = content
        )
    }
}
