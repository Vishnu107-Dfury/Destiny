package com.viznu.destiny.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Theme — Crisp White, Warm Sand, Sunset Terracotta & Ocean Cobalt
val TerracottaPrimaryLight = Color(0xFFD65A31)
val OnTerracottaPrimaryLight = Color(0xFFFFFFFF)
val TerracottaContainerLight = Color(0xFFFDE4D8)
val OnTerracottaContainerLight = Color(0xFF5A1E0A)

val OceanSecondaryLight = Color(0xFF1E5F8A)
val OnOceanSecondaryLight = Color(0xFFFFFFFF)
val OceanContainerLight = Color(0xFFDCEBF7)
val OnOceanContainerLight = Color(0xFF0C2E45)

val SandBackgroundLight = Color(0xFFFAF5EC)
val PureWhiteSurfaceLight = Color(0xFFFFFFFF)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFFFFCF6)
val SurfaceContainerLight = Color(0xFFF4EDE0)
val SurfaceContainerHighLight = Color(0xFFEDE3D2)
val SurfaceContainerHighestLight = Color(0xFFE5DAC6)

val InkTextLight = Color(0xFF1A2126)
val SecondaryInkLight = Color(0xFF5D656B)
val OutlineSandLight = Color(0xFFD2C7B5)
val OutlineVariantSandLight = Color(0xFFE7DFD0)

// Tertiary (FINZO accent) — mascot pink #E8789F is for illustration/decoration only, never text
val FinzoTertiaryLight = Color(0xFFB85A7E)
val OnFinzoTertiaryLight = Color(0xFFFFFFFF)
val FinzoTertiaryContainerLight = Color(0xFFFCE2EB)
val OnFinzoTertiaryContainerLight = Color(0xFF4A182D)
val FinzoMascotPink = Color(0xFFE8789F)
val SunburstGold = Color(0xFFF2B84B)

// Dark Theme — Deep Slate, Warm Coral & Ocean Sky
val TerracottaPrimaryDark = Color(0xFFF29979)
val OnTerracottaPrimaryDark = Color(0xFF4A1907)
val TerracottaContainerDark = Color(0xFF6B2A14)
val OnTerracottaContainerDark = Color(0xFFFDE4D8)

val OceanSecondaryDark = Color(0xFF8EC5EA)
val OnOceanSecondaryDark = Color(0xFF0A2A40)
val OceanContainerDark = Color(0xFF164363)
val OnOceanContainerDark = Color(0xFFDCEBF7)

val SandBackgroundDark = Color(0xFF13171B)
val PureWhiteSurfaceDark = Color(0xFF1A2026)
val SurfaceContainerLowestDark = Color(0xFF0F1316)
val SurfaceContainerLowDark = Color(0xFF181E24)
val SurfaceContainerDark = Color(0xFF1E252C)
val SurfaceContainerHighDark = Color(0xFF252D35)
val SurfaceContainerHighestDark = Color(0xFF2D3640)

val InkTextDark = Color(0xFFF2EFE9)
val SecondaryInkDark = Color(0xFFABB3BA)
val OutlineSandDark = Color(0xFF454E57)
val OutlineVariantSandDark = Color(0xFF2B333B)

val FinzoTertiaryDark = Color(0xFFE8A4BC)
val OnFinzoTertiaryDark = Color(0xFF4A182D)
val FinzoTertiaryContainerDark = Color(0xFF632B42)
val OnFinzoTertiaryContainerDark = Color(0xFFFCE2EB)

// Error
val ErrorLight = Color(0xFFB3261E)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorDark = Color(0xFFF2B8B5)
val OnErrorDark = Color(0xFF601410)

@Immutable
data class DestinyExtendedColors(
    val ratingAmber: Color,
    val owedRed: Color,
    val settledGreen: Color,
    val participantBlue: Color,
    val personalExpenseSurface: Color,
    val finzoDecorationPink: Color,
    val mapWaterBlue: Color,
    val mapParkGreen: Color,
    val oceanAccent: Color
)

val LightDestinyExtendedColors = DestinyExtendedColors(
    ratingAmber = Color(0xFFE9A23B),
    owedRed = Color(0xFFB3261E),
    settledGreen = Color(0xFF2E7D4F),
    participantBlue = Color(0xFF2F5FA7),
    personalExpenseSurface = Color(0xFFFFFFFF),
    finzoDecorationPink = FinzoMascotPink,
    mapWaterBlue = Color(0xFFBBDDF2),
    mapParkGreen = Color(0xFFCDE3C8),
    oceanAccent = OceanSecondaryLight
)

val DarkDestinyExtendedColors = DestinyExtendedColors(
    ratingAmber = Color(0xFFF4C06B),
    owedRed = Color(0xFFF28B82),
    settledGreen = Color(0xFF6DD58C),
    participantBlue = Color(0xFF8AB4F8),
    personalExpenseSurface = Color(0xFF252D35),
    finzoDecorationPink = FinzoMascotPink,
    mapWaterBlue = Color(0xFF254457),
    mapParkGreen = Color(0xFF243D2C),
    oceanAccent = OceanSecondaryDark
)

val LocalDestinyExtendedColors = staticCompositionLocalOf { LightDestinyExtendedColors }

// Compatibility aliases
val PrimaryViolet = TerracottaPrimaryLight
val PrimaryVioletDeep = TerracottaPrimaryLight
val PrimaryVioletDim = TerracottaContainerLight
val ObsidianBackground = SandBackgroundLight
val ObsidianSurface = PureWhiteSurfaceLight
val ObsidianSurfaceContainer = SurfaceContainerLight
val ObsidianSurfaceContainerHigh = SurfaceContainerHighLight
val TextPrimary = InkTextLight
val TextSecondary = SecondaryInkLight
val TextMuted = SecondaryInkLight
val TertiaryEmerald = Color(0xFF2E7D4F)
val SuccessGreen = Color(0xFF2E7D4F)
val WarningOrange = Color(0xFFE9A23B)
