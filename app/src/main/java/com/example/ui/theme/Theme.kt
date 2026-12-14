package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MasjidSectionColors(
    val isDark: Boolean,
    val screenBg: Color,
    val appBarBg: Color,
    val appBarContent: Color,
    val darkCardBg: Color,
    val onDarkCard: Color,
    val onDarkCardMuted: Color,
    val surfaceCardBg: Color,
    val surfaceCardBorder: Color,
    val onSurfaceCard: Color,
    val onSurfaceCardMuted: Color,
    val bottomSheetBg: Color,
    val dragHandleColor: Color,
    val sageButton: Color,
    val onSageButton: Color,
    val amberAccent: Color,
    val highlightGold: Color,
    val onHighlightGold: Color,
    val chipSurface: Color,
    val chipText: Color
)

private val LightSectionColors = MasjidSectionColors(
    isDark = false,
    screenBg = MintBackground,
    appBarBg = ForestDark,
    appBarContent = TextOnDark,
    darkCardBg = ForestDark,
    onDarkCard = TextOnDark,
    onDarkCardMuted = DarkMintText,
    surfaceCardBg = PureWhite,
    surfaceCardBorder = SoftMintBorder,
    onSurfaceCard = ForestDark,
    onSurfaceCardMuted = TextMutedOnLight,
    bottomSheetBg = PureWhite,
    dragHandleColor = SoftMintBorder,
    sageButton = SagePrimary,
    onSageButton = TextOnDark,
    amberAccent = AmberSecondary,
    highlightGold = GoldenHighlight,
    onHighlightGold = ForestDark,
    chipSurface = MintBackground,
    chipText = ForestDark
)

private val DarkSectionColors = MasjidSectionColors(
    isDark = true,
    screenBg = DarkForestBg,
    appBarBg = ForestDark,
    appBarContent = TextOnDark,
    darkCardBg = ForestDark,
    onDarkCard = TextOnDark,
    onDarkCardMuted = DarkMintText,
    surfaceCardBg = ForestDark,
    surfaceCardBorder = DarkForestBorder,
    onSurfaceCard = TextOnDark,
    onSurfaceCardMuted = DarkMutedMintText,
    bottomSheetBg = ForestDark,
    dragHandleColor = DarkForestBorder,
    sageButton = SagePrimary,
    onSageButton = TextOnDark,
    amberAccent = GoldenHighlight,
    highlightGold = GoldenHighlight,
    onHighlightGold = ForestDark,
    chipSurface = DarkForestElevated,
    chipText = DarkMintText
)

val LocalMasjidSectionColors = staticCompositionLocalOf { LightSectionColors }

object MasjidTheme {
    val sectionColors: MasjidSectionColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMasjidSectionColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = SagePrimary,
    onPrimary = TextOnDark,
    primaryContainer = SoftMintElevated,
    onPrimaryContainer = ForestDark,
    secondary = AmberSecondary,
    onSecondary = TextOnDark,
    secondaryContainer = SoftAmberSurface,
    onSecondaryContainer = ForestDark,
    tertiary = GoldenHighlight,
    onTertiary = ForestDark,
    background = MintBackground,
    onBackground = ForestDark,
    surface = PureWhite,
    onSurface = ForestDark,
    surfaceVariant = SoftMintElevated,
    onSurfaceVariant = TextMutedOnLight,
    outline = SoftMintBorder,
    error = StatusConflict,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = SagePrimary,
    onPrimary = TextOnDark,
    primaryContainer = DarkForestElevated,
    onPrimaryContainer = DarkMintText,
    secondary = AmberSecondary,
    onSecondary = TextOnDark,
    secondaryContainer = DarkForestElevated,
    onSecondaryContainer = GoldenHighlight,
    tertiary = GoldenHighlight,
    onTertiary = ForestDark,
    background = DarkForestBg,
    onBackground = DarkMintText,
    surface = ForestDark,
    onSurface = TextOnDark,
    surfaceVariant = DarkForestElevated,
    onSurfaceVariant = DarkMutedMintText,
    outline = DarkForestBorder,
    error = DarkErrorColor,
    onError = DarkForestBg
)

val MasjidConnectShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MasjidConnectTheme(
    darkThemeMode: String = "SYSTEM",
    content: @Composable () -> Unit
) {
    val useDark = when (darkThemeMode) {
        "DARK" -> true
        "LIGHT" -> false
        else -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val sectionColors = if (useDark) DarkSectionColors else LightSectionColors

    CompositionLocalProvider(LocalMasjidSectionColors provides sectionColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MasjidConnectTypography,
            shapes = MasjidConnectShapes,
            content = content
        )
    }
}
