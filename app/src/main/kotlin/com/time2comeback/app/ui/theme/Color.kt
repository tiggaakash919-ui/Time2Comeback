package com.time2comeback.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val Time2ComebackLightColorScheme = lightColorScheme(
    primary = Color(0xFF085CA3),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8E6FF),
    onPrimaryContainer = Color(0xFF0B2E6B),
    secondary = Color(0xFF0A6C8C),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF5B4CC4),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFEDF2FA),
    onBackground = Color(0xFF0D1830),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0D1830),
    surfaceVariant = Color(0xFFF1F5FC),
    onSurfaceVariant = Color(0xFF51607D),
    surfaceContainer = Color(0xFFF7F9FD),
    surfaceContainerHigh = Color(0xFFF1F5FC),
    outline = Color(0xFF8A9BB6),
    outlineVariant = Color(0xFFD3DFEE),
    error = Color(0xFFBF2A3D),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD9),
    onErrorContainer = Color(0xFF410006)
)

val Time2ComebackDarkColorScheme = darkColorScheme(
    primary = Color(0xFF35D9F2),
    onPrimary = Color(0xFF06101F),
    primaryContainer = Color(0xFF123E4B),
    onPrimaryContainer = Color(0xFFC7F3FF),
    secondary = Color(0xFF4FD3EE),
    onSecondary = Color(0xFF06101F),
    tertiary = Color(0xFFA99CF5),
    onTertiary = Color(0xFF161238),
    background = Color(0xFF080F20),
    onBackground = Color(0xFFF4F7FF),
    surface = Color(0xFF111C31),
    onSurface = Color(0xFFF4F7FF),
    surfaceVariant = Color(0xFF172333),
    onSurfaceVariant = Color(0xFF94A4C2),
    surfaceContainer = Color(0xFF111C31),
    surfaceContainerHigh = Color(0xFF172333),
    outline = Color(0xFF355070),
    outlineVariant = Color(0xFF233A54),
    error = Color(0xFFFF7B86),
    onError = Color(0xFF111C31),
    errorContainer = Color(0xFF5C1920),
    onErrorContainer = Color(0xFFFFDAD9)
)

@Immutable
data class T2CExtendedColors(
    val success: Color,
    val warning: Color,
    val glassTint: Color,
    val waterOrb: Color,
    val waterOrbShade: Color,
    val ctaGradient: List<Color>
)

val LocalT2CExtendedColors = staticCompositionLocalOf {
    T2CExtendedColors(
        success = Color(0xFF09754F),
        warning = Color(0xFF8A5600),
        glassTint = Color(0x94FFFFFF),
        waterOrb = Color(0xFF35D9F2),
        waterOrbShade = Color(0xFF085CA3),
        ctaGradient = listOf(Color(0xFF086C9F), Color(0xFF265CD1), Color(0xFF464ED4))
    )
}
