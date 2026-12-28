package com.northfield.cornerbell.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val DarkBackground = Color(0xFF0D0D0F)
val DarkSurfaceLow = Color(0xFF151519)
val DarkSurface = Color(0xFF1B1B21)
val DarkSurfaceHigh = Color(0xFF24242C)
val DarkSurfaceHighest = Color(0xFF2E2E38)
val DarkOnSurface = Color(0xFFF5F2EE)
val DarkOnSurfaceVariant = Color(0xFFB8B4AE)
val DarkOutline = Color(0xFF42424E)

val RingsideCrimson = Color(0xFFDC2626)
val RingsideCrimsonBright = Color(0xFFF87171)
val RingsideCrimsonDeep = Color(0xFF2A0404)
val CornerGold = Color(0xFFFACC15)
val CornerGoldTextLight = Color(0xFF714B00)
val CornerGoldDeep = Color(0xFF181300)
val CornerGoldContainerDark = Color(0xFF3B2F04)
val CornerGoldOnContainerDark = Color(0xFFFDE68A)

val RestEmeraldDark = Color(0xFF4ADE80)
val RestEmeraldLight = Color(0xFF15803D)

val LightBackground = Color(0xFFFAF8F6)
val LightSurfaceLow = Color(0xFFF3EFEA)
val LightSurface = Color(0xFFECE6DF)
val LightSurfaceHigh = Color(0xFFE4DDD4)
val LightSurfaceHighest = Color(0xFFDAD2C7)
val LightOnSurface = Color(0xFF141210)
val LightOnSurfaceVariant = Color(0xFF534E48)
val LightOutline = Color(0xFF8A837A)
val LightPrimary = Color(0xFF991B1B)
val LightPrimaryContainer = Color(0xFFFDE8E8)
val LightOnPrimaryContainer = Color(0xFF7F1D1D)

val CornerBellDarkColorScheme = darkColorScheme(
    primary = RingsideCrimsonBright,
    onPrimary = RingsideCrimsonDeep,
    primaryContainer = RingsideCrimson,
    onPrimaryContainer = Color.White,
    secondary = CornerGold,
    onSecondary = CornerGoldDeep,
    secondaryContainer = CornerGoldContainerDark,
    onSecondaryContainer = CornerGoldOnContainerDark,
    tertiary = RestEmeraldDark,
    onTertiary = Color(0xFF04210E),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkBackground,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = DarkSurfaceHighest,
    outline = DarkOutline,
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A),
)

val CornerBellLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = CornerGoldTextLight,
    onSecondary = Color.White,
    secondaryContainer = CornerGold,
    onSecondaryContainer = CornerGoldDeep,
    tertiary = RestEmeraldLight,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightBackground,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurface,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = LightSurfaceHighest,
    outline = LightOutline,
    error = Color(0xFFB91C1C),
    onError = Color.White,
)
