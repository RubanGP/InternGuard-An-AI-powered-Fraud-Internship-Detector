package com.application.scamsense.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.application.scamsense.model.RiskLevel

// Risk colours are used ONLY to show risk, so colour always means something.
val Mint = Color(0xFF3FB27F)    // low risk
val Amber = Color(0xFFF5A524)   // medium risk
val Rose = Color(0xFFE5484D)    // high risk and destructive actions

// Everything else is warm and neutral.
val Ink = Color(0xFF121110)       // background
val Panel = Color(0xFF1B1A18)     // cards and sheets
val Raised = Color(0xFF26241F)    // fields and switches
val Hairline = Color(0xFF38342F)  // 1 dp borders and dividers
val Paper = Color(0xFFF2EEE8)     // main text
val Dim = Color(0xFFA39E95)       // secondary text

val DarkColors = darkColorScheme(
    primary = Paper, onPrimary = Ink,
    secondary = Dim, onSecondary = Ink,
    background = Ink, onBackground = Paper,
    surface = Panel, onSurface = Paper,
    surfaceVariant = Raised, onSurfaceVariant = Dim,
    surfaceContainerLowest = Ink, surfaceContainerLow = Panel, surfaceContainer = Panel,
    surfaceContainerHigh = Panel, surfaceContainerHighest = Raised,
    outline = Hairline, outlineVariant = Hairline,
    error = Rose, onError = Paper
)

fun RiskLevel.color(): Color = when (this) {
    RiskLevel.LOW -> Mint
    RiskLevel.MEDIUM -> Amber
    RiskLevel.HIGH -> Rose
}