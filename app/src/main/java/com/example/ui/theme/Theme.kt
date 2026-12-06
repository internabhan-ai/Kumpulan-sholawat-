package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class MajelisExtendedColors(
    val goldAccent: Color,
    val goldSubtle: Color,
    val goldBorder: Color,
    val headerStart: Color,
    val headerEnd: Color,
    val headerText: Color,
    val headerSubtext: Color,
    val cardElevated: Color,
    val arabicInk: Color,
    val adminBannerBg: Color,
    val adminBannerContent: Color
)

private val LightExtendedColors = MajelisExtendedColors(
    goldAccent = GoldLuxury,
    goldSubtle = GoldSoftTint,
    goldBorder = BorderCream,
    headerStart = EmeraldDeep,
    headerEnd = EmeraldRich,
    headerText = IvoryCream,
    headerSubtext = GoldSoftTint,
    cardElevated = PureAlabaster,
    arabicInk = InkDark,
    adminBannerBg = GoldSoftTint,
    adminBannerContent = EmeraldDeep
)

private val DarkExtendedColors = MajelisExtendedColors(
    goldAccent = GoldLuxury,
    goldSubtle = GoldNightSoft,
    goldBorder = BorderNightGold,
    headerStart = NightSurfaceEmerald,
    headerEnd = NightEmeraldDeep,
    headerText = IvoryWhite,
    headerSubtext = GoldLuxury,
    cardElevated = NightSurfaceEmerald,
    arabicInk = IvoryWhite,
    adminBannerBg = GoldNightSoft,
    adminBannerContent = GoldLuxury
)

val LocalMajelisColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = EmeraldDeep,
    onPrimary = IvoryCream,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldLuxury,
    onSecondary = InkDark,
    secondaryContainer = GoldSoftTint,
    onSecondaryContainer = GoldDeep,
    tertiary = EmeraldRich,
    onTertiary = PureAlabaster,
    background = IvoryCream,
    onBackground = InkDark,
    surface = PureAlabaster,
    onSurface = InkDark,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = OliveMuted,
    outline = GoldLuxury,
    outlineVariant = BorderCream,
    error = ErrorCrimson,
    onError = PureAlabaster
)

private val DarkColorScheme = darkColorScheme(
    primary = GoldLuxury,
    onPrimary = NightEmeraldDeep,
    primaryContainer = NightSurfaceElevated,
    onPrimaryContainer = IvoryWhite,
    secondary = EmeraldNightAccent,
    onSecondary = NightEmeraldDeep,
    secondaryContainer = GoldNightSoft,
    onSecondaryContainer = GoldLuxury,
    tertiary = GoldLuxury,
    onTertiary = NightCharcoal,
    background = NightEmeraldDeep,
    onBackground = IvoryWhite,
    surface = NightSurfaceEmerald,
    onSurface = IvoryWhite,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = SageSilver,
    outline = GoldLuxury,
    outlineVariant = BorderNightGold,
    error = ErrorCrimsonDark,
    onError = NightCharcoal
)

@Composable
fun MajelisSyairTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalMajelisColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
