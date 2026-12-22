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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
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
    var lockServiceStatus by remember { mutableStateOf(SystemActions.getLockServiceStatus(context)) }
    var showLockSetupDialog by remember { mutableStateOf(false) }

    var timeText by remember { mutableStateOf("") }
    var dateText by remember { mutableStateOf("") }
    var batteryPercent by remember { mutableIntStateOf(SystemActions.getBatteryPercent(context)) }
    var nextAlarm by remember { mutableStateOf(SystemActions.getNextAlarmLabel(context)) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        lockServiceStatus = SystemActions.getLockServiceStatus(context)
    }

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
                        lockServiceStatus = SystemActions.getLockServiceStatus(context)
                        if (!SystemActions.tryLockScreen()) {
                            showLockSetupDialog = true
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
                        lockServiceStatus = lockServiceStatus,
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

                if (showLockSetupDialog) {
                    val isReconnecting =
                        lockServiceStatus == SystemActions.LockServiceStatus.ENABLED_NOT_CONNECTED
                    AlertDialog(
                        onDismissRequest = { showLockSetupDialog = false },
                        title = {
                            Text(
                                if (isReconnecting) "Reconnect Lock Helper"
                                else "Enable Double-Tap to Lock"
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isReconnecting) {
                                    Text(
                                        text = "GlassDeck Lock Helper is turned ON in Android Accessibility, but Android hasn't connected it yet. Open Accessibility, toggle it OFF and back ON once.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                } else {
                                    Text(
                                        text = "To lock the screen while keeping fingerprint/face unlock working, turn on 'GlassDeck Lock Helper' in Accessibility.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "1. On Android 13+, if the toggle is greyed out, tap 'App Info' → ⋮ (top-right) → Allow restricted settings.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "2. Tap 'Accessibility' → Installed apps → GlassDeck Lock Helper → Turn ON.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                showLockSetupDialog = false
                                SystemActions.openAccessibilitySettings(context)
                            }) {
                                Text("Accessibility")
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = {
                                showLockSetupDialog = false
                                SystemActions.openAppInfo(context)
                            }) {
                                Text("App Info")
                            }
                        }
                    )
                }
            }
        }
    }
}
