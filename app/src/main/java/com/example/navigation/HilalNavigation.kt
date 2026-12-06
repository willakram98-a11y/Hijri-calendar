package com.example.navigation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.model.HijriDate
import com.example.ui.components.shareFormattedDate
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ConverterScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.HilalTheme
import com.example.viewmodel.CalendarViewModel
import kotlinx.coroutines.launch

const val ROUTE_CALENDAR = "calendar"
const val ROUTE_CONVERTER = "converter"
const val ROUTE_EVENTS = "events"
const val ROUTE_SETTINGS = "settings"

enum class HilalDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    CALENDAR(
        route = ROUTE_CALENDAR,
        labelRes = R.string.nav_calendar,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_tab_calendar"
    ),
    CONVERTER(
        route = ROUTE_CONVERTER,
        labelRes = R.string.nav_converter,
        selectedIcon = Icons.Filled.SwapHoriz,
        unselectedIcon = Icons.Outlined.SwapHoriz,
        testTag = "nav_tab_converter"
    ),
    EVENTS(
        route = ROUTE_EVENTS,
        labelRes = R.string.nav_events,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_tab_events"
    ),
    SETTINGS(
        route = ROUTE_SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_tab_settings"
    )
}

@Composable
fun HilalCalendarApp(viewModel: CalendarViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_CALENDAR

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.date_copied_snackbar)

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshTodayIfNeeded()
    }

    val copyToClipboard: (String) -> Unit = { text ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("hilal_date", text))
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(copiedMessage)
        }
    }

    val shareDate: (String) -> Unit = { text ->
        shareFormattedDate(context, text)
    }

    val navigateToTab: (String) -> Unit = { route ->
        if (route != currentRoute) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val openDateInCalendar: (HijriDate) -> Unit = { date ->
        viewModel.openHijriDateInCalendar(date)
        navigateToTab(ROUTE_CALENDAR)
    }

    // Enforce authentic Arabic RTL layout across all devices/emulators
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 700.dp

            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.statusBarsPadding()
                    ) {
                        Spacer(modifier = Modifier.weight(0.3f))
                        HilalDestination.entries.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    VerticalDivider(color = HilalTheme.extended.cardBorder)

                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        contentWindowInsets = WindowInsets.safeDrawing,
                        modifier = Modifier.weight(1f)
                    ) { innerPadding ->
                        HilalNavHost(
                            navController = navController,
                            uiState = uiState,
                            contentPadding = innerPadding,
                            viewModel = viewModel,
                            onOpenDateInCalendar = openDateInCalendar,
                            onCopyDate = copyToClipboard,
                            onShareDate = shareDate
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            HilalDestination.entries.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    HilalNavHost(
                        navController = navController,
                        uiState = uiState,
                        contentPadding = innerPadding,
                        viewModel = viewModel,
                        onOpenDateInCalendar = openDateInCalendar,
                        onCopyDate = copyToClipboard,
                        onShareDate = shareDate
                    )
                }
            }
        }
    }
}

@Composable
private fun HilalNavHost(
    navController: androidx.navigation.NavHostController,
    uiState: com.example.viewmodel.CalendarUiState,
    contentPadding: PaddingValues,
    viewModel: CalendarViewModel,
    onOpenDateInCalendar: (HijriDate) -> Unit,
    onCopyDate: (String) -> Unit,
    onShareDate: (String) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = ROUTE_CALENDAR
    ) {
        composable(ROUTE_CALENDAR) {
            CalendarScreen(
                uiState = uiState,
                contentPadding = contentPadding,
                onNavigateMonth = viewModel::navigateMonth,
                onSelectMonthYear = viewModel::selectMonthYear,
                onSelectDay = viewModel::selectDay,
                onJumpToToday = viewModel::jumpToToday,
                onCopyDate = onCopyDate,
                onShareDate = onShareDate
            )
        }
        composable(ROUTE_CONVERTER) {
            ConverterScreen(
                uiState = uiState,
                contentPadding = contentPadding,
                onSetDirection = viewModel::setConversionDirection,
                onSwapDirection = viewModel::swapConversionDirection,
                onUpdateHijri = viewModel::updateConverterHijri,
                onUpdateGregorian = viewModel::updateConverterGregorian,
                onResetToToday = viewModel::resetConverterToToday,
                onOpenInCalendar = onOpenDateInCalendar,
                onCopyDate = onCopyDate,
                onShareDate = onShareDate
            )
        }
        composable(ROUTE_EVENTS) {
            EventsScreen(
                uiState = uiState,
                contentPadding = contentPadding,
                onStepYear = viewModel::stepEventsYear,
                onSelectCategory = viewModel::selectEventCategory,
                onOpenInCalendar = onOpenDateInCalendar
            )
        }
        composable(ROUTE_SETTINGS) {
            SettingsScreen(
                uiState = uiState,
                contentPadding = contentPadding,
                onSetHijriAdjustment = viewModel::setHijriAdjustment,
                onSetCalculationMethod = viewModel::setCalculationMethod,
                onSetNumeralStyle = viewModel::setNumeralStyle,
                onSetGregorianMonthStyle = viewModel::setGregorianMonthStyle,
                onSetWeekStartDay = viewModel::setWeekStartDay,
                onSetShowGregorianInGrid = viewModel::setShowGregorianInGrid,
                onSetHighlightWhiteDays = viewModel::setHighlightWhiteDays,
                onSetThemeMode = viewModel::setThemeMode,
                onResetDefaults = viewModel::resetPreferences
            )
        }
    }
}
