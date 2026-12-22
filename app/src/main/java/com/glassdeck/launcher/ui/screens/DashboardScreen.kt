package com.glassdeck.launcher.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glassdeck.launcher.data.AgendaEvent
import com.glassdeck.launcher.data.AppInfo
import com.glassdeck.launcher.ui.components.AppIconImage
import com.glassdeck.launcher.ui.components.GlassCard
import com.glassdeck.launcher.ui.components.GlassPill
import com.glassdeck.launcher.ui.theme.LocalGlassTokens

@Composable
fun DashboardScreen(
    timeText: String,
    dateText: String,
    batteryPercent: Int,
    nextAlarm: String,
    agendaEvents: List<AgendaEvent>,
    hasCalendarPermission: Boolean,
    quickNote: String,
    favoriteApps: List<AppInfo>,
    gridColumns: Int,
    torchEnabled: Boolean,
    onNoteChange: (String) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onUnpinApp: (AppInfo) -> Unit,
    onOpenAppInfo: (AppInfo) -> Unit,
    onOpenDrawer: (focusSearch: Boolean) -> Unit,
    onSwipeDown: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenClock: () -> Unit,
    onOpenCalendar: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onToggleTorch: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenFocus: () -> Unit,
    onLockScreen: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    var dragAccum by remember { mutableFloatStateOf(0f) }
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { onLockScreen() }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { dragAccum = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            dragAccum += dragAmount
                        },
                        onDragEnd = {
                            if (dragAccum < -95f) {
                                onOpenDrawer(false)
                            } else if (dragAccum > 95f && scrollState.value == 0) {
                                onSwipeDown()
                            }
                            dragAccum = 0f
                        }
                    )
                }
                .verticalScroll(scrollState)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = { onLockScreen() }
                    )
                }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero At-a-Glance Clock Card (single-tap opens Clock, double-tap locks screen)
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { onOpenClock() },
                            onDoubleTap = { onLockScreen() }
                        )
                    },
                cornerRadius = 28.dp
            ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayLarge,
                            color = tokens.primaryText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = dateText.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = tokens.secondaryText,
                            letterSpacing = 1.1.sp
                        )
                    }

                    GlassPill(modifier = Modifier.padding(top = 4.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BatteryChargingFull,
                                contentDescription = "Battery",
                                tint = tokens.accentEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$batteryPercent%",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.primaryText
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.16f))
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(tokens.accentEmerald)
                        )
                        Text(
                            text = "Double-tap clock or space to lock · Swipe up",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.secondaryText
                        )
                    }
                    Text(
                        text = nextAlarm,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.accentCyan
                    )
                }
            }
        }

        // Instant Search Pill
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenDrawer(true) },
            cornerRadius = 50.dp,
            alphaMultiplier = 0.9f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = tokens.secondaryText,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Search apps, folders, or tools…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.secondaryText,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = tokens.primaryText,
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .clickable { onOpenSettings() }
                )
            }
        }

        // Agenda + Quick Note Dual Productivity Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Calendar Card
            GlassCard(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 136.dp)
                    .clickable {
                        if (hasCalendarPermission) onOpenCalendar()
                        else onRequestCalendarPermission()
                    },
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "AGENDA",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.accentCyan,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        )
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Calendar",
                            tint = tokens.accentCyan,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    if (!hasCalendarPermission) {
                        Text(
                            text = "Tap to allow Calendar access and preview upcoming events.",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.secondaryText
                        )
                    } else if (agendaEvents.isEmpty()) {
                        Text(
                            text = "Clear schedule for the next 48 hours.",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.secondaryText
                        )
                    } else {
                        agendaEvents.take(2).forEachIndexed { idx, event ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(2.5.dp)
                                        .height(26.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (idx == 0) tokens.accentCyan else tokens.accentViolet)
                                )
                                Column {
                                    Text(
                                        text = event.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tokens.primaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = event.timeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = tokens.secondaryText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Note Card
            GlassCard(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 136.dp),
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "QUICK NOTE",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.accentAmber,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.8.sp
                        )
                        if (quickNote.isNotEmpty()) {
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.secondaryText,
                                modifier = Modifier.clickable { onNoteChange("") }
                            )
                        }
                    }

                    BasicTextField(
                        value = quickNote,
                        onValueChange = onNoteChange,
                        textStyle = MaterialTheme.typography.labelMedium.copy(color = tokens.primaryText),
                        cursorBrush = SolidColor(tokens.accentAmber),
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 72.dp),
                        decorationBox = { inner ->
                            Box {
                                if (quickNote.isEmpty()) {
                                    Text(
                                        text = "Jot a quick thought…",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = tokens.secondaryText.copy(alpha = 0.6f)
                                    )
                                }
                                inner()
                            }
                        }
                    )
                }
            }
        }

        // Quick Actions Row
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Rounded.Wifi,
                    label = "Wi-Fi",
                    active = false,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenWifi
                )
                QuickActionTile(
                    icon = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    label = "Torch",
                    active = torchEnabled,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleTorch
                )
                QuickActionTile(
                    icon = Icons.Rounded.DarkMode,
                    label = "Focus",
                    active = false,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenFocus
                )
                QuickActionTile(
                    icon = Icons.Rounded.Lock,
                    label = "Lock",
                    active = false,
                    modifier = Modifier.weight(1f),
                    onClick = onLockScreen
                )
            }
        }

        // Pinned Favorites Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 28.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pinned Favorites",
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.primaryText
                    )
                    Text(
                        text = "Edit in Drawer",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.secondaryText,
                        modifier = Modifier.clickable { onOpenDrawer(false) }
                    )
                }

                if (favoriteApps.isEmpty()) {
                    Text(
                        text = "Pin your essential apps from the App Drawer to keep them right here.",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.secondaryText,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp)
                    )
                } else {
                    val rows = favoriteApps.chunked(gridColumns.coerceIn(3, 5))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowApps ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowApps.forEach { app ->
                                    FavoriteAppTile(
                                        app = app,
                                        modifier = Modifier.weight(1f),
                                        onLaunch = { onLaunchApp(app) },
                                        onUnpin = { onUnpinApp(app) },
                                        onAppInfo = { onOpenAppInfo(app) }
                                    )
                                }
                                repeat(gridColumns - rowApps.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bottom All Apps Pill
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            GlassPill(
                modifier = Modifier.clickable { onOpenDrawer(false) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = null,
                        tint = tokens.primaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "All Apps & Folders",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.primaryText
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bg = if (active) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.10f)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) Color(0xFFFDE68A) else Color.White,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoriteAppTile(
    app: AppInfo,
    modifier: Modifier = Modifier,
    onLaunch: () -> Unit,
    onUnpin: () -> Unit,
    onAppInfo: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .combinedClickable(
                    onClick = onLaunch,
                    onLongClick = { menuOpen = true }
                )
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            AppIconImage(
                drawable = app.icon,
                contentDescription = app.label,
                modifier = Modifier.size(50.dp),
                cornerRadius = 15.dp
            )
            Text(
                text = app.label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false }
        ) {
            DropdownMenuItem(
                text = { Text("Unpin from dashboard") },
                onClick = {
                    menuOpen = false
                    onUnpin()
                }
            )
            DropdownMenuItem(
                text = { Text("App info") },
                onClick = {
                    menuOpen = false
                    onAppInfo()
                }
            )
        }
    }
}
