package com.arnotif.proultramax16.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ObsidianCanvas = Color(0xFF0B0D10)
val VaultSurface = Color(0xFF14181F)
val VaultSurfaceElevated = Color(0xFF1B202A)
val HairlineStroke = Color(0xFF262D3A)
val WarmCream = Color(0xFFF4F1EA)
val MutedSlate = Color(0xFF949CA9)
val SignalAmber = Color(0xFFF59E0B)
val SignalEmerald = Color(0xFF10B981)
val SignalCrimson = Color(0xFFEF4444)

private val ArDarkColorScheme = darkColorScheme(
    primary = SignalAmber,
    onPrimary = ObsidianCanvas,
    secondary = SignalEmerald,
    onSecondary = ObsidianCanvas,
    background = ObsidianCanvas,
    onBackground = WarmCream,
    surface = VaultSurface,
    onSurface = WarmCream,
    surfaceVariant = VaultSurfaceElevated,
    onSurfaceVariant = MutedSlate,
    outline = HairlineStroke,
    error = SignalCrimson
)

private val ArTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        letterSpacing = (-0.4).sp,
        color = WarmCream
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = WarmCream
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
        color = WarmCream
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        color = MutedSlate
    )
)

@Composable
fun ArNotificationTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ArDarkColorScheme,
        typography = ArTypography,
        content = content
    )
}
