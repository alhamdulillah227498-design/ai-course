package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Primary Gradient & Brand Colors
val BrandPrimary = Color(0xFF6C63FF)
val BrandPurple = Color(0xFF8A2BE2)
val BrandDeepIndigo = Color(0xFF4B0082)
val BrandDarkSidebar = Color(0xFF1A1A2E)

// Accents
val AccentCoral = Color(0xFFFF6B6B)
val AccentCoralDark = Color(0xFFEE5D5D)
val AccentSuccess = Color(0xFF00B894)
val AccentGold = Color(0xFFFFD166)

// Background & Neutral Colors - Dark mode adaptive
val BackgroundLight: Color
    @Composable get() = if (LocalDarkTheme.current) Color(0xFF0F0F1A) else Color(0xFFF4F7FC)

val CardBackgroundLight: Color
    @Composable get() = if (LocalDarkTheme.current) Color(0xFF1E1E2F) else Color(0xFFFFFFFF)

val TextMain: Color
    @Composable get() = if (LocalDarkTheme.current) Color(0xFFF1F5F9) else Color(0xFF1E293B)

val TextSecondary: Color
    @Composable get() = if (LocalDarkTheme.current) Color(0xFF94A3B8) else Color(0xFF64748B)

val TextMuted: Color
    @Composable get() = if (LocalDarkTheme.current) Color(0xFF64748B) else Color(0xFF94A3B8)

val BorderLight: Color
    @Composable get() = if (LocalDarkTheme.current) Color(0xFF2D2D44) else Color(0xFFEFF0F6)

// Dark Theme Variants
val DarkBackground = Color(0xFF12121E)
val DarkSurface = Color(0xFF1E1E2F)
val DarkBorder = Color(0xFF2D2D44)
