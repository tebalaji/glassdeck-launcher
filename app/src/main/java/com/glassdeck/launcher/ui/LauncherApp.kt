package com.glassdeck.launcher.ui

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.glassdeck.launcher.data.AgendaEvent
import com.glassdeck.launcher.data.AppInfo
import com.glassdeck.launcher.data.AppRepository
import com.glassdeck.launcher.data.CalendarHelper
import com.glassdeck.launcher.data.LauncherPreferences
import com.glassdeck.launcher.data.SwipeDownAction
import com.glassdeck.launcher.system.SystemActions
import com.glassdeck.launcher.ui.components.AmbientGlassOrbs
import com.glassdeck.launcher.ui.screens.AppDrawerSheet
import com.glassdeck.launcher.ui.screens.DashboardScreen
import com.glassdeck.launcher.ui.screens.SettingsSheet
import com.glassdeck.launcher.ui.theme.LiquidGlassTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ActiveOverlay {
    NONE, DRAWER, SETTINGS
}

@Composable
fun LauncherApp(
    appRefreshTick: Int,
    homeResetTick: Int
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { AppRepository(context) }
    val preferences = remember { LauncherPreferences(context) }
    val state by preferences.state.collectAsStateWithLifecycle()

    var installedApps by remember { mutableStateOf<List<AppInfo>>(emptyList()) }
    var agendaEvents by remember { mutableStateOf<List<AgendaEvent>>(emptyList()) }
    var hasCalendarPermission by remember { mutableStateOf(CalendarHelper.hasCalendarPermission(context)) }
    var overlay by remember { mutableStateOf(ActiveOverlay.NONE) }
    var focusSearchOnOpen by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }

    var timeText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }
    var batteryPercent by remember { mutableIntStateOf(SystemActions.getBatteryPercent(context)) }
    var nextAlarm by remember { mutableStateOf(SystemActions.getNextAlarmLabel(context)) }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCalendarPermission = granted
        if (granted) {
            scope.launch { agendaEvents = CalendarHelper.loadUpcomingEvents(context) }
        } else {
            Toast.makeText(context, "Calendar permission declined", Toast.LENGTH_SHORT).show()
        }
    }

    // Load apps whenever package list changes
    LaunchedEffect(appRefreshTick) {
        val loaded = repository.loadInstalledApps()
        installedApps = loaded
        preferences.seedDefaultFavoritesIfEmpty(loaded.map { it.packageName })
    }

    // Return to dashboard when Home button is pressed while already inside launcher
    LaunchedEffect(homeResetTick) {
        overlay = ActiveOverlay.NONE
        focusSearchOnOpen = false
    }

    // Refresh clock, battery, next alarm, and agenda periodically
    LaunchedEffect(hasCalendarPermission) {
        val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        while (true) {
            val now = Date()
            timeText = timeFmt.format(now)
            dateText = dateFmt.format(now)
            batteryPercent = SystemActions.getBatteryPercent(context)
            nextAlarm = SystemActions.getNextAlarmLabel(context)
            if (hasCalendarPermission) {
                agendaEvents = CalendarHelper.loadUpcomingEvents(context)
            }
            delay(30_000L)
        }
    }

    val favoriteApps = remember(installedApps, state.favorites, state.hiddenApps) {
        installedApps.filter { it.packageName in state.favorites && it.packageName !in state.hiddenApps }
    }

    BackHandler(enabled = overlay != ActiveOverlay.NONE) {
        overlay = ActiveOverlay.NONE
        focusSearchOnOpen = false
    }

    LiquidGlassTheme(
        fontStyle = state.fontStyle,
        frostAlpha = state.glassFrost
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x46050B18))
        ) {
            if (state.showAmbientOrbs) {
                AmbientGlassOrbs()
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
            ) {
                DashboardScreen(
                    timeText = timeText,
                    dateText = dateText,
                    batteryPercent = batteryPercent,
                    nextAlarm = nextAlarm,
                    agendaEvents = agendaEvents,
                    hasCalendarPermission = hasCalendarPermission,
                    quickNote = state.quickNote,
                    favoriteApps = favoriteApps,
                    gridColumns = state.gridColumns,
                    torchEnabled = torchEnabled,
                    onNoteChange = preferences::setQuickNote,
                    onLaunchApp = { app -> repository.launchApp(app) },
                    onUnpinApp = { app -> preferences.toggleFavorite(app.packageName) },
                    onOpenAppInfo = { app -> repository.openAppInfo(app.packageName) },
                    onOpenDrawer = { focusSearch ->
                        focusSearchOnOpen = focusSearch
                        overlay = ActiveOverlay.DRAWER
                    },
                    onSwipeDown = {
                        when (state.swipeDownAction) {
                            SwipeDownAction.SEARCH -> {
                                focusSearchOnOpen = true
                                overlay = ActiveOverlay.DRAWER
                            }
                            SwipeDownAction.NOTIFICATIONS -> {
                                if (!SystemActions.expandNotifications(context)) {
                                    focusSearchOnOpen = true
                                    overlay = ActiveOverlay.DRAWER
                                }
                            }
                        }
                    },
                    onOpenSettings = { overlay = ActiveOverlay.SETTINGS },
                    onOpenClock = { SystemActions.openClockApp(context) },
                    onOpenCalendar = { SystemActions.openCalendarApp(context) },
                    onRequestCalendarPermission = {
                        calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                    },
                    onToggleTorch = {
                        val next = !torchEnabled
                        if (SystemActions.toggleTorch(context, next)) {
                            torchEnabled = next
                        } else {
                            Toast.makeText(context, "Flashlight unavailable", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onOpenWifi = { SystemActions.openWifiPanel(context) },
                    onOpenFocus = { SystemActions.openSoundOrFocusSettings(context) },
                    onLockScreen = {
                        if (!SystemActions.tryLockScreen()) {
                            Toast.makeText(
                                context,
                                "Enable 'GlassDeck Lock Helper' in Settings → Accessibility",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                )

                AnimatedVisibility(
                    visible = overlay == ActiveOverlay.DRAWER,
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut()
                ) {
                    AppDrawerSheet(
                        apps = installedApps,
                        favorites = state.favorites,
                        hiddenApps = state.hiddenApps,
                        customCategories = state.customCategories,
                        userFolders = state.userFolders,
                        focusSearchOnOpen = focusSearchOnOpen,
                        onLaunchApp = { app ->
                            repository.launchApp(app)
                            overlay = ActiveOverlay.NONE
                        },
                        onToggleFavorite = { app -> preferences.toggleFavorite(app.packageName) },
                        onHideApp = { app -> preferences.hideApp(app.packageName) },
                        onAssignCategory = { app, cat -> preferences.setAppCategory(app.packageName, cat) },
                        onAddFolder = { folder -> preferences.addFolder(folder) },
                        onOpenAppInfo = { app -> repository.openAppInfo(app.packageName) },
                        onUninstallApp = { app -> repository.uninstallApp(app.packageName) },
                        onClose = {
                            focusSearchOnOpen = false
                            overlay = ActiveOverlay.NONE
                        }
                    )
                }

                AnimatedVisibility(
                    visible = overlay == ActiveOverlay.SETTINGS,
                    enter = slideInVertically { it / 3 } + fadeIn(),
                    exit = slideOutVertically { it / 3 } + fadeOut()
                ) {
                    SettingsSheet(
                        state = state,
                        onFrostChange = preferences::setGlassFrost,
                        onOrbsToggle = preferences::setShowAmbientOrbs,
                        onColumnsChange = preferences::setGridColumns,
                        onFontChange = preferences::setFontStyle,
                        onSwipeDownChange = preferences::setSwipeDownAction,
                        onUnhideAll = {
                            preferences.unhideAllApps()
                            Toast.makeText(context, "Hidden apps restored", Toast.LENGTH_SHORT).show()
                        },
                        onOpenDefaultLauncherPicker = { SystemActions.openDefaultLauncherPicker(context) },
                        onOpenAccessibilitySettings = { SystemActions.openAccessibilitySettings(context) },
                        onOpenSystemSettings = { SystemActions.openSystemSettings(context) },
                        onResetAll = {
                            preferences.resetAll()
                            preferences.seedDefaultFavoritesIfEmpty(installedApps.map { it.packageName })
                            Toast.makeText(context, "Layout reset", Toast.LENGTH_SHORT).show()
                        },
                        onClose = { overlay = ActiveOverlay.NONE }
                    )
                }
            }
        }
    }
}
