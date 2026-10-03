package com.aistudio.coursecreator.aarif.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Obsidian Glossy Palette
val DarkBackground = Color(0xFF080C15)
val SurfaceDark = Color(0xFF0F172A)
val SurfaceGlossyCard = Color(0x331E293B)
val SurfaceCardHighlight = Color(0x25FFFFFF)
val FrostedBorder = Color(0x38FFFFFF)
val FrostedBorderGlow = Color(0x6000E5FF)

val NeonCyan = Color(0xFF00E5FF)
val AuroraViolet = Color(0xFF8B5CF6)
val ElectricBlue = Color(0xFF3B82F6)
val RadiantGold = Color(0xFFF59E0B)
val EmeraldSuccess = Color(0xFF10B981)
val CoralHot = Color(0xFFF43F5E)

val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

// Glossy Gradients
val GlossyCyanVioletGradient = Brush.linearGradient(
    colors = listOf(NeonCyan, AuroraViolet)
)

val GlossyBluePurpleGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF2563EB), Color(0xFF7C3AED))
)

val GlossyGoldenGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFFBBF24), Color(0xFFF59E0B))
)

val GlossyCardGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0x3D334155),
        Color(0x1F0F172A)
    )
)

val GlossyScreenGradient = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF0D1322),
        Color(0xFF080C15),
        Color(0xFF04060A)
    )
)
