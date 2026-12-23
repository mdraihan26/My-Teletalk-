package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TeletalkDarkColorScheme = darkColorScheme(
    primary = TeletalkGreenBright,
    onPrimary = Color(0xFF0A2406),
    primaryContainer = Color(0xFF1F4B18),
    onPrimaryContainer = Color(0xFFCFF2C2),
    secondary = Color(0xFF9CD48B),
    onSecondary = Color(0xFF0F2D0B),
    secondaryContainer = Color(0xFF23381F),
    onSecondaryContainer = Color(0xFFD6EFC9),
    tertiary = TeleplanMinutes,
    onTertiary = Color(0xFF261900),
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = Color(0xFF090F08),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = Color(0xFF22301F),
    surfaceContainerHighest = Color(0xFF2A3B27),
    outline = DividerDark,
    outlineVariant = Color(0xFF233020),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF3E0003)
)

private val TeletalkLightColorScheme = lightColorScheme(
    primary = TeletalkGreen,
    onPrimary = SurfaceWhite,
    primaryContainer = TeletalkGreenContainer,
    onPrimaryContainer = TeletalkGreenDeep,
    secondary = AlljobsEmerald,
    onSecondary = SurfaceWhite,
    secondaryContainer = TeletalkGreenSoft,
    onSecondaryContainer = TeletalkGreenDeep,
    tertiary = TeleplanMinutes,
    onTertiary = Color(0xFF261900),
    background = TeletalkMintSurface,
    onBackground = TextPrimaryLight,
    surface = SurfaceWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = TeletalkMintVariant,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = SurfaceWhite,
    surfaceContainerLow = Color(0xFFF8FBF6),
    surfaceContainer = TeletalkMintSurface,
    surfaceContainerHigh = TeletalkMintVariant,
    surfaceContainerHighest = Color(0xFFE0EAD9),
    outline = Color(0xFF95A890),
    outlineVariant = DividerLight,
    error = AlertRed,
    onError = SurfaceWhite
)

val TeletalkShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyTeletalkTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    languageCode: String = "en",
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) TeletalkDarkColorScheme else TeletalkLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildAppTypography(languageCode),
        shapes = TeletalkShapes,
        content = content
    )
}
