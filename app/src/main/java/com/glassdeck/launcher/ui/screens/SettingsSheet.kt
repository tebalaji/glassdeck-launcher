package com.glassdeck.launcher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.glassdeck.launcher.data.LauncherFont
import com.glassdeck.launcher.data.LauncherState
import com.glassdeck.launcher.data.SwipeDownAction
import com.glassdeck.launcher.system.SystemActions
import com.glassdeck.launcher.ui.components.GlassCard
import com.glassdeck.launcher.ui.components.GlassPill
import com.glassdeck.launcher.ui.theme.LocalGlassTokens
import kotlin.math.roundToInt

@Composable
fun SettingsSheet(
    state: LauncherState,
    lockServiceStatus: SystemActions.LockServiceStatus,
    onFrostChange: (Float) -> Unit,
    onOrbsToggle: (Boolean) -> Unit,
    onColumnsChange: (Int) -> Unit,
    onFontChange: (LauncherFont) -> Unit,
    onSwipeDownChange: (SwipeDownAction) -> Unit,
    onUnhideAll: () -> Unit,
    onOpenDefaultLauncherPicker: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onResetAll: () -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalGlassTokens.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xDE070F1E))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Launcher Settings",
                style = MaterialTheme.typography.titleLarge,
                color = tokens.primaryText
            )
            GlassPill(modifier = Modifier.clickable { onClose() }) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.primaryText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }

        // Liquid Glass Surface Card
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Liquid Glass Appearance",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.primaryText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Glass Frost Opacity",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.secondaryText
                    )
                    Text(
                        text = "${(state.glassFrost * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.accentCyan
                    )
                }

                Slider(
                    value = state.glassFrost,
                    onValueChange = onFrostChange,
                    valueRange = 0.08f..0.40f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ambient Light Orbs",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.primaryText
                        )
                        Text(
                            text = "Subtle glowing orbs behind glass cards",
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.secondaryText
                        )
                    }
                    Switch(
                        checked = state.showAmbientOrbs,
                        onCheckedChange = onOrbsToggle
                    )
                }
            }
        }

        // Layout & Typography
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Layout & Typography",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.primaryText
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Favorites Columns",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.secondaryText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(3, 4, 5).forEach { cols ->
                            GlassPill(
                                selected = state.gridColumns == cols,
                                modifier = Modifier.clickable { onColumnsChange(cols) }
                            ) {
                                Text(
                                    text = "$cols",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.primaryText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Font Style",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.secondaryText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LauncherFont.entries.forEach { font ->
                            GlassPill(
                                selected = state.fontStyle == font,
                                modifier = Modifier.clickable { onFontChange(font) }
                            ) {
                                Text(
                                    text = font.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.primaryText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Swipe Down Gesture",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.secondaryText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SwipeDownAction.entries.forEach { action ->
                            GlassPill(
                                selected = state.swipeDownAction == action,
                                modifier = Modifier.clickable { onSwipeDownChange(action) }
                            ) {
                                Text(
                                    text = action.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tokens.primaryText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // System Controls
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "System & Setup",
                    style = MaterialTheme.typography.titleMedium,
                    color = tokens.primaryText
                )

                SettingsActionButton(
                    title = "Set as Default Home Launcher",
                    subtitle = "Open Android's Home app picker",
                    onClick = onOpenDefaultLauncherPicker
                )
                val lockSubtitle = when (lockServiceStatus) {
                    SystemActions.LockServiceStatus.ACTIVE ->
                        "Active — double-tap the clock or empty space to lock"
                    SystemActions.LockServiceStatus.ENABLED_NOT_CONNECTED ->
                        "Enabled, waiting to connect — toggle Off & On in Accessibility"
                    SystemActions.LockServiceStatus.DISABLED ->
                        "Not enabled — tap to open Accessibility settings"
                }
                SettingsActionButton(
                    title = "Double-Tap to Lock Helper",
                    subtitle = lockSubtitle,
                    onClick = onOpenAccessibilitySettings
                )
                SettingsActionButton(
                    title = "Restore Hidden Apps (${state.hiddenApps.size})",
                    subtitle = "Unhide every app in the App Drawer",
                    onClick = onUnhideAll
                )
                SettingsActionButton(
                    title = "Android System Settings",
                    subtitle = "Open device settings",
                    onClick = onOpenSystemSettings
                )
                Spacer(modifier = Modifier.height(2.dp))
                GlassPill(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onResetAll() }
                ) {
                    Text(
                        text = "Reset Launcher Layout",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFCA5A5),
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsActionButton(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        cornerRadius = 16.dp,
        alphaMultiplier = 0.72f
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.primaryText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = tokens.secondaryText
            )
        }
    }
}
