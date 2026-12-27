package com.time2comeback.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun Time2ComebackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) {
        darkExtendedColors()
    } else {
        lightExtendedColors()
    }
    CompositionLocalProvider(
        LocalT2CExtendedColors provides colors,
        LocalReduceMotion provides reduceMotion
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) Time2ComebackDarkColorScheme else Time2ComebackLightColorScheme,
            typography = Time2ComebackTypography,
            shapes = Time2ComebackShapes,
            content = content
        )
    }
}

private fun darkExtendedColors() = T2CExtendedColors(
    success = androidx.compose.ui.graphics.Color(0xFF3FDCA0),
    warning = androidx.compose.ui.graphics.Color(0xFFFFC45C),
    glassTint = androidx.compose.ui.graphics.Color(0x94203150),
    waterOrb = androidx.compose.ui.graphics.Color(0xFF35D9F2),
    waterOrbShade = androidx.compose.ui.graphics.Color(0xFF2860C8),
    ctaGradient = listOf(
        androidx.compose.ui.graphics.Color(0xFF0B7096),
        androidx.compose.ui.graphics.Color(0xFF2860C8),
        androidx.compose.ui.graphics.Color(0xFF4D59DB)
    )
)

private fun lightExtendedColors() = T2CExtendedColors(
    success = androidx.compose.ui.graphics.Color(0xFF09754F),
    warning = androidx.compose.ui.graphics.Color(0xFF8A5600),
    glassTint = androidx.compose.ui.graphics.Color(0x94FFFFFF),
    waterOrb = androidx.compose.ui.graphics.Color(0xFF0A6C8C),
    waterOrbShade = androidx.compose.ui.graphics.Color(0xFF085CA3),
    ctaGradient = listOf(
        androidx.compose.ui.graphics.Color(0xFF086C9F),
        androidx.compose.ui.graphics.Color(0xFF265CD1),
        androidx.compose.ui.graphics.Color(0xFF464ED4)
    )
)
