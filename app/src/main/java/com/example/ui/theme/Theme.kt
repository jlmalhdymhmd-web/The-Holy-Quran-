package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class IslamicExtraColors(
    val gold: Color,
    val goldLight: Color,
    val emeraldDeep: Color,
    val emeraldCard: Color,
    val mushafPageBg: Color,
    val mushafPageBorder: Color,
    val mushafText: Color,
    val subtleDivider: Color
)

val LocalIslamicColors = staticCompositionLocalOf {
    IslamicExtraColors(
        gold = GoldPrimary,
        goldLight = GoldBright,
        emeraldDeep = EmeraldDeep,
        emeraldCard = EmeraldDark,
        mushafPageBg = ParchmentLight,
        mushafPageBorder = ParchmentBorder,
        mushafText = InkDark,
        subtleDivider = ParchmentBorder
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = PureWhite,
    primaryContainer = EmeraldTint,
    onPrimaryContainer = EmeraldDark,
    secondary = GoldPrimary,
    onSecondary = ObsidianBlack,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = InkDark,
    tertiary = EmeraldRich,
    onTertiary = PureWhite,
    background = SoftOffWhite,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = ParchmentCream,
    onSurfaceVariant = InkMuted,
    outline = ParchmentBorder,
    error = ErrorCrimson,
    onError = PureWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = ObsidianBlack,
    primaryContainer = EmeraldDeep,
    onPrimaryContainer = GoldBright,
    secondary = GoldBright,
    onSecondary = ObsidianBlack,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldBright,
    tertiary = EmeraldSoft,
    onTertiary = PureWhite,
    background = ObsidianBlack,
    onBackground = MushafNightText,
    surface = ObsidianSurface,
    onSurface = MushafNightText,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = Color(0xFFAFC0B7),
    outline = Color(0xFF2D4238),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410)
)

@Composable
fun AlQuranTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    mushafNightMode: Boolean = darkTheme,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = IslamicExtraColors(
        gold = if (darkTheme) GoldBright else GoldPrimary,
        goldLight = GoldBright,
        emeraldDeep = EmeraldDeep,
        emeraldCard = if (darkTheme) ObsidianElevated else EmeraldDeep,
        mushafPageBg = if (mushafNightMode) MushafNightBg else ParchmentLight,
        mushafPageBorder = if (mushafNightMode) MushafNightBorder else GoldPrimary,
        mushafText = if (mushafNightMode) MushafNightText else InkDark,
        subtleDivider = if (darkTheme) Color(0xFF24382F) else Color(0xFFE6DEC8)
    )

    CompositionLocalProvider(LocalIslamicColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
