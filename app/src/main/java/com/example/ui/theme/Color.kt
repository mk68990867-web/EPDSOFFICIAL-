package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Core Obsidian Midnight Surfaces
val ObsidianVoid = Color(0xFF090B12)
val ObsidianSurface = Color(0xFF101423)
val ObsidianElevated = Color(0xFF161C30)
val ObsidianCardGlass = Color(0xCC13192B)
val ObsidianCardGlassStrong = Color(0xE6171F36)
val ObsidianOutline = Color(0xFF28324F)
val GlassStrokeSoft = Color(0x38FFFFFF)
val GlassStrokeCyan = Color(0x6600E5FF)
val GlassStrokeViolet = Color(0x668B5CF6)

// Glowing Brand Accents
val ElectricCyan = Color(0xFF00E5FF)
val PlasmaViolet = Color(0xFF8B5CF6)
val NeonMagenta = Color(0xFFE879F9)
val DeepCyanContainer = Color(0xFF073242)
val DeepVioletContainer = Color(0xFF26174A)

// Semantic Status Colors
val EmeraldFree = Color(0xFF22C55E)
val EmeraldContainer = Color(0xFF0C2E1B)
val AmberPending = Color(0xFFF59E0B)
val AmberContainer = Color(0xFF332208)
val SkyInProgress = Color(0xFF38BDF8)
val SkyContainer = Color(0xFF092A3D)
val CoralError = Color(0xFFF43F5E)
val CoralContainer = Color(0xFF3B0E1A)

// Typography Neutrals
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFFA7B3CC)
val TextTertiary = Color(0xFF6F7E9E)

// Reusable Glowing Gradient Brushes
val BrandGradientBrush = Brush.linearGradient(
    colors = listOf(ElectricCyan, PlasmaViolet, NeonMagenta)
)

val BrandButtonGradientBrush = Brush.horizontalGradient(
    colors = listOf(ElectricCyan, PlasmaViolet)
)

val ProGlowGradientBrush = Brush.linearGradient(
    colors = listOf(PlasmaViolet, NeonMagenta, ElectricCyan)
)

val GlassBorderBrush = Brush.linearGradient(
    colors = listOf(GlassStrokeCyan, GlassStrokeSoft, GlassStrokeViolet)
)

val HeroScrimBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0x55090B12),
        Color(0xBB090B12),
        ObsidianVoid
    )
)

val CardAmbientGradientBrush = Brush.linearGradient(
    colors = listOf(Color(0x1A00E5FF), Color(0x148B5CF6), Color(0x0A090B12))
)

val GooglePaySurface = Color(0xFF1F2433)
val GooglePayBorder = Color(0xFF3B4563)
