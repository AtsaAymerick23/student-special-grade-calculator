package com.ictu.gradecalc.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ─── Brand Palette ─────────────────────────────────────────────────────────────
object IC {
    val Navy      = Color(0xFF0B1F4B)   // Headers, primary buttons, nav
    val Gold      = Color(0xFFC9A227)   // Highlights, borders, badges
    val Orange    = Color(0xFFE67E22)   // Secondary buttons, warnings
    val Cream     = Color(0xFFF5F1E6)   // App background
    val White     = Color(0xFFFFFFFF)   // Cards, tables
    val ErrorRed  = Color(0xFFD64545)   // Validation errors
    val Success   = Color(0xFF2E8B57)   // Success states

    // Grade badge colours
    val GradeA    = Color(0xFFC9A227)   // Gold
    val GradeB    = Color(0xFF0B1F4B)   // Navy
    val GradeC    = Color(0xFFE67E22)   // Orange
    val GradeD    = Color(0xFFA0785A)   // Light Brown
    val GradeF    = Color(0xFFD64545)   // Red

    // Soft tints
    val NavySoft  = Color(0xFF1A3566)
    val GoldLight = Color(0xFFF5E5A0)
    val GoldDim   = Color(0x40C9A227)
    val Surface   = Color(0xFFF0EDE5)
    val SubText   = Color(0xFF6B7280)

    // Icon tints
    val IconNavy   = Navy
    val IconGold   = Gold
    val IconOrange = Orange
    val IconRed    = ErrorRed
}

/** Maps a letter grade to its brand background colour. */
fun gradeColor(grade: String): Color = when (grade) {
    "A"        -> IC.GradeA
    "B", "B+"  -> IC.GradeB
    "C", "C+"  -> IC.GradeC
    "D", "D+"  -> IC.GradeD
    else       -> IC.GradeF
}

// ─── Material 3 Colour Scheme ──────────────────────────────────────────────────
private val ICTUColorScheme = lightColorScheme(
    primary             = IC.Navy,
    onPrimary           = IC.White,
    primaryContainer    = IC.NavySoft,
    onPrimaryContainer  = IC.White,
    secondary           = IC.Gold,
    onSecondary         = IC.Navy,
    secondaryContainer  = IC.GoldLight,
    onSecondaryContainer= IC.Navy,
    tertiary            = IC.Orange,
    onTertiary          = IC.White,
    background          = IC.Cream,
    onBackground        = IC.Navy,
    surface             = IC.White,
    onSurface           = IC.Navy,
    surfaceVariant      = IC.Surface,
    onSurfaceVariant    = IC.SubText,
    error               = IC.ErrorRed,
    onError             = IC.White,
    outline             = IC.Gold,
    outlineVariant      = IC.GoldDim
)

// ─── Typography ────────────────────────────────────────────────────────────────
val ICTUTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 0.5.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp
    )
)

// ─── Theme Composable ──────────────────────────────────────────────────────────
@Composable
fun ICTUTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ICTUColorScheme,
        typography  = ICTUTypography,
        content     = content
    )
}