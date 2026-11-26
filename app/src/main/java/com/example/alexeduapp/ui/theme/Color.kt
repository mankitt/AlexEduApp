package com.example.alexeduapp.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Matches the launcher and the Android splash screen.
private val LauncherNavy = Color(0xFF153C56)

internal val LightTimesTablesColors = lightColorScheme(
    primary = LauncherNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCE5F3),
    onPrimaryContainer = Color(0xFF102F45),
    inversePrimary = Color(0xFFA9D7F2),
    secondary = Color(0xFF365C50),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCEBDE),
    onSecondaryContainer = Color(0xFF153B31),
    tertiary = Color(0xFF755822),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFBE6B3),
    onTertiaryContainer = Color(0xFF493506),
    background = Color(0xFFF8F7F3),
    onBackground = Color(0xFF162935),
    surface = Color(0xFFFFFCF5),
    onSurface = Color(0xFF162935),
    surfaceVariant = Color(0xFFE1E8EB),
    onSurfaceVariant = Color(0xFF3D515C),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F8F4),
    surfaceContainer = Color(0xFFEEF2F1),
    surfaceContainerHigh = Color(0xFFE9EEEE),
    surfaceContainerHighest = Color(0xFFE3E9EA),
    surfaceTint = LauncherNavy,
    inverseSurface = Color(0xFF263844),
    inverseOnSurface = Color(0xFFF0F5F7),
    outline = Color(0xFF5F7480),
    outlineVariant = Color(0xFFB5C3CA)
)

internal val DarkTimesTablesColors = darkColorScheme(
    primary = Color(0xFFA9D7F2),
    onPrimary = LauncherNavy,
    primaryContainer = LauncherNavy,
    onPrimaryContainer = Color(0xFFD3EFFF),
    inversePrimary = LauncherNavy,
    secondary = Color(0xFFA6D4C1),
    onSecondary = Color(0xFF133B30),
    secondaryContainer = Color(0xFF234B3F),
    onSecondaryContainer = Color(0xFFC2EBDB),
    tertiary = Color(0xFFF3CB82),
    onTertiary = Color(0xFF402D05),
    tertiaryContainer = Color(0xFF594119),
    onTertiaryContainer = Color(0xFFFFE5AF),
    background = Color(0xFF111B22),
    onBackground = Color(0xFFE1EDF3),
    surface = Color(0xFF15232D),
    onSurface = Color(0xFFE1EDF3),
    surfaceVariant = Color(0xFF344650),
    onSurfaceVariant = Color(0xFFC0D0D9),
    surfaceContainerLowest = Color(0xFF0E171D),
    surfaceContainerLow = Color(0xFF182731),
    surfaceContainer = Color(0xFF1C2D38),
    surfaceContainerHigh = Color(0xFF243540),
    surfaceContainerHighest = Color(0xFF2E414D),
    surfaceTint = Color(0xFFA9D7F2),
    inverseSurface = Color(0xFFE1EDF3),
    inverseOnSurface = Color(0xFF223641),
    outline = Color(0xFF91A6B2),
    outlineVariant = Color(0xFF435963)
)
