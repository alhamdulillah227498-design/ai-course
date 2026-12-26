package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

val LocalDarkTheme = staticCompositionLocalOf { false }

object AppColors {
    val isDark: Boolean
        @Composable get() = LocalDarkTheme.current

    val background: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0xFF090A14) else Color(0xFFF6F8FD)

    val surface: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0xD014162B) else Color(0xF7FFFFFF)

    val surfaceElevated: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0xE01E2038) else Color.White

    val surfaceVariant: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0xFF232542) else Color(0xFFEFF2F8)

    val textPrimary: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0xFFF8F9FA) else Color(0xFF1E272E)

    val textSecondary: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0xFFA4B0BE) else Color(0xFF57606F)

    val textMuted: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0xFF718093) else Color(0xFF8F9BB3)

    val border: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0x35818CF8) else Color(0x256366F1)

    val chipBg: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0x80222442) else Color(0x90F1F3F9)

    val divider: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0x25818CF8) else Color(0x206366F1)

    val headerBg: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0xE0101222) else Color(0xF0FFFFFF)

    val bottomNavBg: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0xD40C0E1A) else Color(0xEBFFFFFF)

    val cardBorder: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0x35818CF8) else Color(0x256366F1)

    val liquidGlassSurface: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0xC014162B) else Color(0xEEFFFFFF)

    val liquidGlassBorder: Color
        @Composable get() = if (LocalDarkTheme.current) Color(0x40818CF8) else Color(0x306366F1)
}

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8178FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2D235C),
    onPrimaryContainer = Color(0xFFE4E1FF),
    secondary = Color(0xFFA755F7),
    onSecondary = Color.White,
    tertiary = AccentGold,
    background = Color(0xFF0F0F1A),
    surface = Color(0xFF1A1A2E),
    onBackground = Color(0xFFF8F9FA),
    onSurface = Color(0xFFF8F9FA),
    surfaceVariant = Color(0xFF26263F),
    onSurfaceVariant = Color(0xFFA4B0BE),
    outline = Color(0xFF2D2D46),
    outlineVariant = Color(0xFF222238)
)

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFECEBFF),
    onPrimaryContainer = BrandDeepIndigo,
    secondary = BrandPurple,
    onSecondary = Color.White,
    tertiary = AccentCoral,
    background = Color(0xFFF6F8FB),
    surface = Color.White,
    onBackground = Color(0xFF1E272E),
    onSurface = Color(0xFF1E272E),
    surfaceVariant = Color(0xFFF1F3F9),
    onSurfaceVariant = Color(0xFF57606F),
    outline = Color(0xFFE5E7EB),
    outlineVariant = Color(0xFFEFF2F6)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

val ThemeSunIcon: androidx.compose.ui.graphics.vector.ImageVector = androidx.compose.ui.graphics.vector.ImageVector.Builder(
    name = "ThemeSun",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    addPath(
        pathData = androidx.compose.ui.graphics.vector.PathData {
            moveTo(12f, 7f)
            arcTo(5f, 5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 12f, 17f)
            arcTo(5f, 5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 12f, 7f)
            close()
            moveTo(12f, 1f)
            lineTo(12f, 4f)
            moveTo(12f, 20f)
            lineTo(12f, 23f)
            moveTo(1f, 12f)
            lineTo(4f, 12f)
            moveTo(20f, 12f)
            lineTo(23f, 12f)
            moveTo(4.22f, 4.22f)
            lineTo(6.34f, 6.34f)
            moveTo(17.66f, 17.66f)
            lineTo(19.78f, 19.78f)
            moveTo(4.22f, 19.78f)
            lineTo(6.34f, 17.66f)
            moveTo(17.66f, 6.34f)
            lineTo(19.78f, 4.22f)
        },
        stroke = androidx.compose.ui.graphics.SolidColor(Color(0xFFFFD166)),
        strokeLineWidth = 2f,
        strokeLineCap = androidx.compose.ui.graphics.StrokeCap.Round
    )
}.build()

val ThemeMoonIcon: androidx.compose.ui.graphics.vector.ImageVector = androidx.compose.ui.graphics.vector.ImageVector.Builder(
    name = "ThemeMoon",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    addPath(
        pathData = androidx.compose.ui.graphics.vector.PathData {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = false, 21f, 12f)
            arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 12f, 3f)
            close()
        },
        fill = androidx.compose.ui.graphics.SolidColor(Color(0xFFA5B4FC))
    )
}.build()
