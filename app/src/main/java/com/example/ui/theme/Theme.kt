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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AppThemeMode

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = GoldBurnished,
    onSecondary = GoldOnSecondary,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = GoldOnContainer,
    tertiary = IndigoLunar,
    onTertiary = IndigoOnTertiary,
    tertiaryContainer = IndigoContainer,
    onTertiaryContainer = IndigoOnContainer,
    background = ParchmentBg,
    onBackground = InkCharcoal,
    surface = ParchmentSurface,
    onSurface = InkCharcoal,
    surfaceVariant = ParchmentSurfaceLow,
    onSurfaceVariant = OliveMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = ParchmentSurfaceLow,
    surfaceContainer = ParchmentSurface,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    surfaceContainerHighest = ParchmentSurfaceHighest,
    outline = HairlineWarm,
    outlineVariant = HairlineSubtle,
    error = ErrorWarm,
    errorContainer = ErrorContainerWarm
)

private val DarkColorScheme = darkColorScheme(
    primary = JadeLuminous,
    onPrimary = JadeOnPrimary,
    primaryContainer = JadeContainer,
    onPrimaryContainer = JadeOnContainer,
    secondary = StarlightGold,
    onSecondary = StarlightOnSecondary,
    secondaryContainer = StarlightGoldContainer,
    onSecondaryContainer = StarlightOnGoldContainer,
    tertiary = MoonlightBlue,
    onTertiary = MoonlightOnTertiary,
    tertiaryContainer = MoonlightContainer,
    onTertiaryContainer = MoonlightOnContainer,
    background = MidnightForestBg,
    onBackground = StarlightIvory,
    surface = MidnightPineSurface,
    onSurface = StarlightIvory,
    surfaceVariant = MidnightSurfaceHigh,
    onSurfaceVariant = SageMuted,
    surfaceContainerLowest = MidnightForestBg,
    surfaceContainerLow = MidnightSurfaceLow,
    surfaceContainer = MidnightPineSurface,
    surfaceContainerHigh = MidnightSurfaceHigh,
    surfaceContainerHighest = MidnightSurfaceHighest,
    outline = DarkEmeraldOutline,
    outlineVariant = DarkHairlineSubtle
)

val HilalShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Immutable
data class HilalExtendedColors(
    val goldAccent: Color,
    val goldSoftBg: Color,
    val whiteDayTint: Color,
    val whiteDayBg: Color,
    val fridayTint: Color,
    val fridayBg: Color,
    val cardBorder: Color,
    val todayRing: Color
)

private val LightExtendedColors = HilalExtendedColors(
    goldAccent = GoldBurnished,
    goldSoftBg = GoldContainer,
    whiteDayTint = IndigoLunar,
    whiteDayBg = Color(0xFFE7EFF7),
    fridayTint = EmeraldDeep,
    fridayBg = Color(0xFFEAF4F0),
    cardBorder = Color(0xFFE4DCCB),
    todayRing = Color(0xFFD6A43A)
)

private val DarkExtendedColors = HilalExtendedColors(
    goldAccent = StarlightGold,
    goldSoftBg = StarlightGoldContainer,
    whiteDayTint = MoonlightBlue,
    whiteDayBg = Color(0xFF153046),
    fridayTint = JadeLuminous,
    fridayBg = Color(0xFF112A23),
    cardBorder = Color(0xFF213A32),
    todayRing = Color(0xFFEAC56C)
)

val LocalHilalColors = staticCompositionLocalOf { LightExtendedColors }

object HilalTheme {
    val extended: HilalExtendedColors
        @Composable get() = LocalHilalColors.current
}

@Composable
fun shouldUseDarkTheme(themeMode: AppThemeMode): Boolean {
    return when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }
}

@Composable
fun HilalCalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extended = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalHilalColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HilalTypography,
            shapes = HilalShapes,
            content = content
        )
    }
}
