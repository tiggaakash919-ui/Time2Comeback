package com.time2comeback.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import com.time2comeback.app.ui.navigation.AppNavigation
import com.time2comeback.app.ui.state.AppUiState
import com.time2comeback.app.ui.state.AppViewModel
import com.time2comeback.app.ui.theme.AppLocaleProvider
import com.time2comeback.app.ui.theme.LocalReduceMotion
import com.time2comeback.app.ui.theme.LocalT2CExtendedColors
import com.time2comeback.app.ui.theme.Time2ComebackTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val windowSizeClass = calculateWindowSizeClass(this@MainActivity)
            Time2ComebackRoot(windowSizeClass = windowSizeClass)
        }
    }
}

@Composable
private fun Time2ComebackRoot(
    windowSizeClass: WindowSizeClass,
    appViewModel: AppViewModel = hiltViewModel()
) {
    val state by appViewModel.state.collectAsStateWithLifecycle()
    val reduceMotion = state.preferences.reduceMotion
    val darkTheme = when (state.preferences.themeMode) {
        com.time2comeback.app.domain.repository.ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        com.time2comeback.app.domain.repository.ThemeMode.DARK -> true
        com.time2comeback.app.domain.repository.ThemeMode.LIGHT -> false
    }
    var splashElapsed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(if (reduceMotion) 200 else 900)
        splashElapsed = true
    }

    Time2ComebackTheme(darkTheme = darkTheme, reduceMotion = reduceMotion) {
        AppLocaleProvider(state.preferences.uiLanguage) {
            val showSplash = !splashElapsed || state.isLoading
            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(tween(if (reduceMotion) 0 else 220)),
                exit = fadeOut(tween(if (reduceMotion) 0 else 180))
            ) {
                SplashScreen()
            }
            if (!showSplash) {
                AppNavigation(
                    state = state,
                    viewModel = appViewModel,
                    windowSizeClass = windowSizeClass
                )
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    val colors = LocalT2CExtendedColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(colors.waterOrbShade.copy(alpha = 0.6f), MaterialTheme.colorScheme.background),
                    radius = 1_100f
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(28.dp)
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(com.time2comeback.app.R.drawable.ic_t2c_mark),
                contentDescription = stringResource(com.time2comeback.app.R.string.app_name),
                modifier = Modifier
                    .size(98.dp)
                    .shadow(20.dp, RoundedCornerShape(30.dp))
            )
            Text(
                text = stringResource(com.time2comeback.app.R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(com.time2comeback.app.R.string.tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp
            )
        }
    }
}
