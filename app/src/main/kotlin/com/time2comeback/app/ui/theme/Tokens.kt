package com.time2comeback.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

object T2CSpacing {
    val xSmall = 4.dp
    val small = 8.dp
    val mediumSmall = 12.dp
    val medium = 16.dp
    val onboarding = 20.dp
    val large = 24.dp
    val xLarge = 32.dp
    val xxLarge = 48.dp
}

object T2CMotion {
    const val pageEnterMillis = 340
    const val pageExitMillis = 220
    const val pressMillis = 180
    val easeStandard = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
}

val LocalReduceMotion = staticCompositionLocalOf { false }
