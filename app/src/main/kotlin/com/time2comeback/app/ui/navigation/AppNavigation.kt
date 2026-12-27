package com.time2comeback.app.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import com.time2comeback.app.R
import com.time2comeback.app.ui.components.T2CCard
import com.time2comeback.app.ui.screens.AboutScreen
import com.time2comeback.app.ui.screens.ApiKeyScreen
import com.time2comeback.app.ui.screens.HomeScreen
import com.time2comeback.app.ui.screens.OnboardingScreen
import com.time2comeback.app.ui.screens.PlannerScreen
import com.time2comeback.app.ui.screens.ProfileScreen
import com.time2comeback.app.ui.screens.SettingsScreen
import com.time2comeback.app.ui.screens.TutorScreen
import com.time2comeback.app.ui.screens.UnavailableDestinationScreen
import com.time2comeback.app.ui.state.AppUiState
import com.time2comeback.app.ui.state.AppViewModel
import com.time2comeback.app.ui.state.PlannerViewModel
import com.time2comeback.app.ui.state.TutorViewModel
import com.time2comeback.app.ui.theme.LocalReduceMotion
import com.time2comeback.app.ui.theme.LocalT2CExtendedColors
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(
    state: AppUiState,
    viewModel: AppViewModel,
    windowSizeClass: WindowSizeClass
) {
    val navController = rememberNavController()
    val startDestination = remember {
        if (state.profile?.onboarded == true) AppDestination.HOME.route else AppDestination.ONBOARDING.route
    }
    var showMore by rememberSaveable { mutableStateOf(false) }
    val navEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navEntry?.destination?.route ?: startDestination
    val compact = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact
    val reduceMotion = LocalReduceMotion.current
    val duration = if (reduceMotion) 0 else 340

    if (compact) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(appBackdrop())
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            containerColor = Color.Transparent,
            bottomBar = {
                if (currentRoute != AppDestination.ONBOARDING.route) {
                    T2CBottomNavigation(
                        currentRoute = currentRoute,
                        onSelect = { destination ->
                            if (destination == AppDestination.MORE) showMore = true
                            else navController.navigateTopLevel(destination)
                        }
                    )
                }
            }
        ) { padding ->
            T2CNavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(padding),
                state = state,
                viewModel = viewModel,
                transitionDuration = duration
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxSize().background(appBackdrop()).windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            T2CNavigationRail(
                currentRoute = currentRoute,
                onSelect = { destination ->
                    if (destination == AppDestination.MORE) showMore = true
                    else navController.navigateTopLevel(destination)
                }
            )
            Scaffold(modifier = Modifier.weight(1f), contentWindowInsets = WindowInsets(0, 0, 0, 0), containerColor = Color.Transparent) { padding ->
                T2CNavHost(
                    navController = navController,
                    startDestination = startDestination,
                    modifier = Modifier.padding(padding),
                    state = state,
                    viewModel = viewModel,
                    transitionDuration = duration
                )
            }
        }
    }

    if (showMore) {
        MoreSheet(
            onDismiss = { showMore = false },
            onSelect = { destination ->
                showMore = false
                navController.navigate(destination.route) {
                    launchSingleTop = true
                }
            }
        )
    }
}

@Composable
private fun T2CNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier,
    state: AppUiState,
    viewModel: AppViewModel,
    transitionDuration: Int
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.fillMaxSize(),
        enterTransition = {
            fadeIn(tween(transitionDuration)) + slideInVertically(tween(transitionDuration)) { if (transitionDuration == 0) 0 else it / 28 }
        },
        exitTransition = {
            fadeOut(tween(if (transitionDuration == 0) 0 else 220)) + slideOutVertically(tween(if (transitionDuration == 0) 0 else 220)) { if (transitionDuration == 0) 0 else -it / 40 }
        },
        popEnterTransition = { fadeIn(tween(transitionDuration)) },
        popExitTransition = { fadeOut(tween(if (transitionDuration == 0) 0 else 220)) }
    ) {
        composable(AppDestination.ONBOARDING.route) {
            OnboardingScreen(viewModel = viewModel) {
                navController.navigate(AppDestination.HOME.route) {
                    popUpTo(AppDestination.ONBOARDING.route) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
        composable(AppDestination.HOME.route) {
            HomeScreen(state = state, onNavigate = { destination -> navController.navigate(destination.route) }, viewModel = viewModel)
        }
        composable(AppDestination.PLANNER.route) {
            PlannerScreen(viewModel = hiltViewModel<PlannerViewModel>())
        }
        composable(AppDestination.TUTOR.route) {
            TutorScreen(
                state = state,
                viewModel = hiltViewModel<TutorViewModel>(),
                onConfigureKey = { navController.navigate(AppDestination.API_KEY.route) }
            )
        }
        composable(AppDestination.SETTINGS.route) {
            SettingsScreen(
                state = state,
                viewModel = viewModel,
                onProfile = { navController.navigate(AppDestination.PROFILE.route) },
                onApi = { navController.navigate(AppDestination.API_KEY.route) }
            )
        }
        composable(AppDestination.API_KEY.route) {
            ApiKeyScreen(state = state, viewModel = viewModel)
        }
        composable(AppDestination.PROFILE.route) {
            ProfileScreen(state = state, viewModel = viewModel)
        }
        composable(AppDestination.ABOUT.route) { AboutScreen() }
        composable(AppDestination.SYLLABUS.route) {
            HomeScreen(state = state, onNavigate = { destination -> navController.navigate(destination.route) }, viewModel = viewModel)
        }
        AppDestination.entries
            .filterNot {
                it in setOf(
                    AppDestination.ONBOARDING,
                    AppDestination.HOME,
                    AppDestination.PLANNER,
                    AppDestination.TUTOR,
                    AppDestination.SETTINGS,
                    AppDestination.API_KEY,
                    AppDestination.PROFILE,
                    AppDestination.ABOUT,
                    AppDestination.SYLLABUS
                )
            }
            .forEach { destination ->
                composable(destination.route) {
                    UnavailableDestinationScreen(
                        title = stringResource(destination.labelRes),
                        onHome = { navController.navigateTopLevel(AppDestination.HOME) }
                    )
                }
            }
    }
}

private fun NavHostController.navigateTopLevel(destination: AppDestination) {
    navigate(destination.route) {
        popUpTo(AppDestination.HOME.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun T2CBottomNavigation(currentRoute: String, onSelect: (AppDestination) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(34.dp)),
        shape = RoundedCornerShape(34.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 7.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BottomItem(AppDestination.HOME, currentRoute, Icons.Outlined.Home, onSelect)
            BottomItem(AppDestination.PLANNER, currentRoute, Icons.Outlined.CalendarMonth, onSelect)
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                val selected = currentRoute == AppDestination.TUTOR.route
                val colors = LocalT2CExtendedColors.current.ctaGradient
                Column(
                    modifier = Modifier.clip(CircleShape).clickable { onSelect(AppDestination.TUTOR) }
                        .background(Brush.linearGradient(colors), CircleShape)
                        .size(48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = stringResource(R.string.nav_tutor), tint = MaterialTheme.colorScheme.onPrimary)
                }
                if (selected) {
                    Text(
                        stringResource(R.string.nav_tutor),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(top = 51.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            BottomItem(AppDestination.LIBRARY, currentRoute, Icons.Outlined.Bookmarks, onSelect)
            BottomMoreItem(onSelect)
        }
    }
}

@Composable
private fun RowScope.BottomItem(
    destination: AppDestination,
    currentRoute: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onSelect: (AppDestination) -> Unit
) {
    val selected = currentRoute == destination.route
    Column(
        modifier = Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(20.dp))
            .clickable { onSelect(destination) }.padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = stringResource(destination.labelRes), tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(21.dp))
        Text(stringResource(destination.labelRes), fontSize = 11.sp, maxLines = 1, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun RowScope.BottomMoreItem(onSelect: (AppDestination) -> Unit) {
    Column(
        modifier = Modifier.weight(1f).height(56.dp).clip(RoundedCornerShape(20.dp))
            .clickable { onSelect(AppDestination.MORE) }.padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Outlined.MoreHoriz, contentDescription = stringResource(R.string.nav_more), tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(21.dp))
        Text(stringResource(R.string.nav_more), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun T2CNavigationRail(currentRoute: String, onSelect: (AppDestination) -> Unit) {
    NavigationRail(
        modifier = Modifier.width(82.dp),
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    ) {
        Spacer(Modifier.height(20.dp))
        listOf(
            AppDestination.HOME to Icons.Outlined.Home,
            AppDestination.PLANNER to Icons.Outlined.CalendarMonth,
            AppDestination.TUTOR to Icons.Outlined.AutoAwesome,
            AppDestination.LIBRARY to Icons.Outlined.Bookmarks
        ).forEach { (destination, icon) ->
            NavigationRailItem(
                selected = currentRoute == destination.route,
                onClick = { onSelect(destination) },
                icon = { Icon(icon, contentDescription = stringResource(destination.labelRes)) },
                label = { Text(stringResource(destination.labelRes), fontSize = 11.sp) },
                alwaysShowLabel = true
            )
        }
        NavigationRailItem(
            selected = false,
            onClick = { onSelect(AppDestination.MORE) },
            icon = { Icon(Icons.Outlined.MoreHoriz, contentDescription = stringResource(R.string.nav_more)) },
            label = { Text(stringResource(R.string.nav_more), fontSize = 11.sp) },
            alwaysShowLabel = true
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun MoreSheet(onDismiss: () -> Unit, onSelect: (AppDestination) -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text(stringResource(R.string.more_sheet_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(R.string.more_sheet_body),
                modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            LazyColumn(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                items(moreDestinationItems) { destination ->
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp).clip(RoundedCornerShape(16.dp))
                            .clickable {
                                scope.launch {
                                    sheetState.hide()
                                    onSelect(destination)
                                }
                            }.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                                Text("✦", color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(destination.labelRes), style = MaterialTheme.typography.titleSmall)
                            if (!destination.implemented) {
                                Text(
                                    stringResource(R.string.feature_unavailable_tag),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun appBackdrop(): Brush {
    val colors = LocalT2CExtendedColors.current
    return Brush.radialGradient(
        colors = listOf(colors.waterOrbShade.copy(alpha = 0.24f), MaterialTheme.colorScheme.background),
        radius = 1_250f
    )
}
