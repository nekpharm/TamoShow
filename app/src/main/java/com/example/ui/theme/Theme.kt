package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class SportAccentColors(
    val football: Color,
    val footballContainer: Color,
    val combat: Color,
    val combatContainer: Color,
    val gold: Color,
    val goldContainer: Color,
    val livePulse: Color,
    val cardElevated: Color,
    val subtleBorder: Color,
    val info: Color
)

val LocalSportColors = staticCompositionLocalOf {
    SportAccentColors(
        football = PitchGreen,
        footballContainer = PitchGreenContainer,
        combat = FightCrimson,
        combatContainer = FightCrimsonContainer,
        gold = ChampionGold,
        goldContainer = ChampionGoldContainer,
        livePulse = FightCrimson,
        cardElevated = ObsidianSurfaceElevated,
        subtleBorder = ObsidianOutlineSubtle,
        info = SkyBroadcast
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = PitchGreen,
    onPrimary = Color(0xFF002110),
    primaryContainer = PitchGreenContainer,
    onPrimaryContainer = PitchGreen,
    secondary = FightCrimson,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = FightCrimsonContainer,
    onSecondaryContainer = Color(0xFFFFB2BC),
    tertiary = ChampionGold,
    onTertiary = Color(0xFF281C00),
    tertiaryContainer = ChampionGoldContainer,
    onTertiaryContainer = ChampionGold,
    background = ObsidianBackground,
    onBackground = IceWhite,
    surface = ObsidianSurface,
    onSurface = IceWhite,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = SlateMuted,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    surfaceContainerLowest = Color(0xFF06080B),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceVariant,
    surfaceContainerHigh = ObsidianSurfaceElevated,
    surfaceContainerHighest = Color(0xFF263242)
)

private val LightColorScheme = lightColorScheme(
    primary = DaylightPitchGreen,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = DaylightPitchGreenContainer,
    onPrimaryContainer = Color(0xFF004D27),
    secondary = DaylightFightCrimson,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = DaylightFightCrimsonContainer,
    onSecondaryContainer = Color(0xFF7D0A1E),
    tertiary = DaylightChampionGold,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = DaylightChampionGoldContainer,
    onTertiaryContainer = Color(0xFF5D3F00),
    background = DaylightBackground,
    onBackground = DaylightTextPrimary,
    surface = DaylightSurface,
    onSurface = DaylightTextPrimary,
    surfaceVariant = DaylightSurfaceVariant,
    onSurfaceVariant = DaylightTextSecondary,
    outline = DaylightOutline,
    outlineVariant = DaylightOutlineSubtle,
    surfaceContainerLowest = DaylightSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = DaylightSurfaceVariant,
    surfaceContainerHigh = DaylightSurfaceElevated,
    surfaceContainerHighest = Color(0xFFD3DDE8)
)

private val DarkSportColors = SportAccentColors(
    football = PitchGreen,
    footballContainer = PitchGreenContainer,
    combat = FightCrimson,
    combatContainer = FightCrimsonContainer,
    gold = ChampionGold,
    goldContainer = ChampionGoldContainer,
    livePulse = FightCrimson,
    cardElevated = ObsidianSurfaceElevated,
    subtleBorder = ObsidianOutlineSubtle,
    info = SkyBroadcast
)

private val LightSportColors = SportAccentColors(
    football = DaylightPitchGreen,
    footballContainer = DaylightPitchGreenContainer,
    combat = DaylightFightCrimson,
    combatContainer = DaylightFightCrimsonContainer,
    gold = DaylightChampionGold,
    goldContainer = DaylightChampionGoldContainer,
    livePulse = DaylightFightCrimson,
    cardElevated = DaylightSurfaceElevated,
    subtleBorder = DaylightOutlineSubtle,
    info = Color(0xFF0284C7)
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CleanSportTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val sportColors = if (darkTheme) DarkSportColors else LightSportColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalSportColors provides sportColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

object SportTheme {
    val colors: SportAccentColors
        @Composable
        get() = LocalSportColors.current
}
