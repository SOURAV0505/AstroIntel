package com.astrointel.jyotish.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.astrointel.jyotish.domain.model.AppUiMode

// Shared tokens (overridden in feel by CosmicBackground / components)
val VoidBlack = Color(0xFF03010A)
val DeepViolet = Color(0xFF1A0535)
val UltraViolet = Color(0xFF4C1D95)
val ElectricMagenta = Color(0xFFFF00E5)
val HotPink = Color(0xFFFF2D95)
val RadioCyan = Color(0xFF00F0FF)
val ToxicCyan = Color(0xFF22D3EE)
val SolarOrange = Color(0xFFFF6A00)
val SolarFlare = Color(0xFFFF9F1A)
val PhosphorLime = Color(0xFFB8FF3C)
val LiquidGold = Color(0xFFFFE566)
val Amethyst = Color(0xFFBF5AF2)
val NebulaBlue = Color(0xFF1B3BFF)
val CardGlass = Color(0xE6120628)
val CardGlassDeep = Color(0xF2080418)
val TextPrimary = Color(0xFFFFF8FF)
val TextMuted = Color(0xFFC9B8F0)
val Starburst = Color(0xFFFFFFFF)

// Calm / quiet-luxury palette
val CalmBg = Color(0xFF0B0C10)
val CalmSurface = Color(0xFF14161C)
val CalmCard = Color(0xF0161820)
val CalmGold = Color(0xFFC9A227)
val CalmAccent = Color(0xFF8FA3B8)
val CalmText = Color(0xFFF2F0EA)
val CalmMuted = Color(0xFF9AA0A8)

val PrismBrush = Brush.linearGradient(
    listOf(ElectricMagenta, HotPink, SolarOrange, LiquidGold, PhosphorLime, RadioCyan, Amethyst)
)

val NeonEdgeBrush = Brush.linearGradient(
    listOf(RadioCyan, ElectricMagenta, LiquidGold, HotPink, RadioCyan)
)

val CalmEdgeBrush = Brush.linearGradient(
    listOf(CalmGold.copy(alpha = 0.7f), CalmAccent.copy(alpha = 0.5f), CalmGold.copy(alpha = 0.7f))
)

val VoidGradient = Brush.verticalGradient(
    listOf(
        Color(0xFF050218),
        Color(0xFF12002E),
        Color(0xFF1A0040),
        Color(0xFF0A1838),
        Color(0xFF180828),
        Color(0xFF03010A)
    )
)

val CalmGradient = Brush.verticalGradient(
    listOf(Color(0xFF0B0C10), Color(0xFF101218), Color(0xFF0B0C10))
)

val LocalAppUiMode = staticCompositionLocalOf { AppUiMode.CALM }

private val CosmicColors = darkColorScheme(
    primary = ElectricMagenta,
    onPrimary = TextPrimary,
    secondary = RadioCyan,
    onSecondary = VoidBlack,
    tertiary = LiquidGold,
    background = VoidBlack,
    onBackground = TextPrimary,
    surface = DeepViolet,
    onSurface = TextPrimary,
    surfaceVariant = CardGlass,
    onSurfaceVariant = TextMuted,
    outline = ElectricMagenta.copy(alpha = 0.55f)
)

private val CalmColors = darkColorScheme(
    primary = CalmGold,
    onPrimary = CalmBg,
    secondary = CalmAccent,
    onSecondary = CalmBg,
    tertiary = CalmGold,
    background = CalmBg,
    onBackground = CalmText,
    surface = CalmSurface,
    onSurface = CalmText,
    surfaceVariant = CalmCard,
    onSurfaceVariant = CalmMuted,
    outline = CalmGold.copy(alpha = 0.4f)
)

private val CosmicTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Black,
        fontSize = 40.sp,
        letterSpacing = 1.sp,
        color = TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = 0.5.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = TextMuted
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        letterSpacing = 1.sp
    )
)

@Composable
fun AstroIntelTheme(
    uiMode: AppUiMode = AppUiMode.CALM,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalAppUiMode provides uiMode) {
        MaterialTheme(
            colorScheme = if (uiMode == AppUiMode.CALM) CalmColors else CosmicColors,
            typography = CosmicTypography,
            content = content
        )
    }
}
