package com.glassdeck.launcher.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.glassdeck.launcher.data.AppInfo
import com.glassdeck.launcher.ui.components.AppIconImage
import com.glassdeck.launcher.ui.components.GlassCard
import com.glassdeck.launcher.ui.components.GlassPill
import com.glassdeck.launcher.ui.theme.LocalGlassTokens
import kotlinx.coroutines.launch

@Composable
fun AppDrawerSheet(
    apps: List<AppInfo>,
    favorites: Set<String>,
    hiddenApps: Set<String>,
    customCategories: Map<String, String>,
    userFolders: Set<String>,
    focusSearchOnOpen: Boolean,
    onLaunchApp: (AppInfo) -> Unit,
    onToggleFavorite: (AppInfo) -> Unit,
    onHideApp: (AppInfo) -> Unit,
    onAssignCategory: (AppInfo, String) -> Unit,
    onAddFolder: (String) -> Unit,
    onOpenAppInfo: (AppInfo) -> Unit,
    onUninstallApp: (AppInfo) -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var assignTargetApp by remember { mutableStateOf<AppInfo?>(null) }

    val focusRequester = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(focusSearchOnOpen) {
        if (focusSearchOnOpen) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val visibleApps = remember(apps, hiddenApps) {
        apps.filterNot { it.packageName in hiddenApps }
    }

    val effectiveCategory: (AppInfo) -> String = remember(customCategories) {
        { app -> customCategories[app.packageName] ?: app.defaultCategory }
    }

    val categories = remember(visibleApps, userFolders, customCategories) {
        val detected = visibleApps.map(effectiveCategory).toSortedSet()
        listOf("All") + (detected + userFolders).toSortedSet()
    }

    val filteredApps = remember(visibleApps, selectedCategory, query, customCategories) {
        val q = query.trim().lowercase()
        visibleApps
            .filter { selectedCategory == "All" || effectiveCategory(it) == selectedCategory }
            .filter {
                q.isEmpty() ||
                    it.label.lowercase().contains(q) ||
                    effectiveCategory(it).lowercase().contains(q)
            }
            .sortedBy { it.label.lowercase() }
    }

    val letterIndexMap = remember(filteredApps) {
        val map = linkedMapOf<String, Int>()
        filteredApps.forEachIndexed { idx, app ->
            map.putIfAbsent(app.sortLetter, idx)
        }
        map
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD8081020))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "App Drawer",
                style = MaterialTheme.typography.titleLarge,
                color = tokens.primaryText
            )
            GlassPill(modifier = Modifier.clickable { onClose() }) {
                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.primaryText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Instant Search Bar
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 50.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = tokens.secondaryText,
                    modifier = Modifier.size(18.dp)
                )
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = tokens.primaryText),
                    cursorBrush = SolidColor(tokens.accentCyan),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    decorationBox = { inner ->
                        Box {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Instant search ${visibleApps.size} apps…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = tokens.secondaryText
                                )
                            }
                            inner()
                        }
                    }
                )
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = tokens.secondaryText,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { query = "" }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Category / Folder Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            categories.forEach { category ->
                GlassPill(
                    selected = category == selectedCategory,
                    modifier = Modifier.clickable { selectedCategory = category }
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.primaryText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            GlassPill(
                modifier = Modifier.clickable { showNewFolderDialog = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add folder",
                        tint = tokens.accentCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Folder",
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.accentCyan
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Main App List + Alphabet Scrubber Rail
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (filteredApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No apps match \"$query\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.secondaryText
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                        DrawerAppRow(
                            app = app,
                            category = effectiveCategory(app),
                            isFavorite = app.packageName in favorites,
                            onLaunch = { onLaunchApp(app) },
                            onToggleFavorite = { onToggleFavorite(app) },
                            onHide = { onHideApp(app) },
                            onMoveFolder = { assignTargetApp = app },
                            onAppInfo = { onOpenAppInfo(app) },
                            onUninstall = { onUninstallApp(app) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(24.dp)) }
                }
            }

            if (letterIndexMap.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .width(24.dp)
                        .fillMaxHeight()
                        .padding(start = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    letterIndexMap.forEach { (letter, index) ->
                        Text(
                            text = letter,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.secondaryText,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable {
                                    scope.launch {
                                        listState.animateScrollToItem(index)
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        var folderInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("Create folder / category") },
            text = {
                OutlinedTextField(
                    value = folderInput,
                    onValueChange = { folderInput = it },
                    placeholder = { Text("e.g. Travel, Reading, Focus") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = folderInput.trim()
                    if (clean.isNotEmpty()) {
                        onAddFolder(clean)
                        selectedCategory = clean
                    }
                    showNewFolderDialog = false
                }) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    assignTargetApp?.let { target ->
        var newFolder by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { assignTargetApp = null },
            title = { Text("Move ${target.label}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.filter { it != "All" }.forEach { cat ->
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onAssignCategory(target, cat)
                                    assignTargetApp = null
                                }
                                .padding(vertical = 8.dp, horizontal = 8.dp)
                        )
                    }
                    OutlinedTextField(
                        value = newFolder,
                        onValueChange = { newFolder = it },
                        placeholder = { Text("Or new folder name") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = newFolder.trim()
                    if (clean.isNotEmpty()) {
                        onAssignCategory(target, clean)
                    }
                    assignTargetApp = null
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { assignTargetApp = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppRow(
    app: AppInfo,
    category: String,
    isFavorite: Boolean,
    onLaunch: () -> Unit,
    onToggleFavorite: () -> Unit,
    onHide: () -> Unit,
    onMoveFolder: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit
) {
    val tokens = LocalGlassTokens.current
    var menuOpen by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onLaunch,
                    onLongClick = { menuOpen = true }
                ),
            cornerRadius = 18.dp,
            alphaMultiplier = 0.85f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppIconImage(
                    drawable = app.icon,
                    contentDescription = app.label,
                    modifier = Modifier.size(40.dp),
                    cornerRadius = 12.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.primaryText,
                        maxLines = 1
                    )
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.secondaryText
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = if (isFavorite) "Unpin" else "Pin",
                    tint = if (isFavorite) tokens.accentAmber else tokens.secondaryText,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onToggleFavorite() }
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Rounded.VisibilityOff,
                    contentDescription = "Hide",
                    tint = tokens.secondaryText,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onHide() }
                )
            }
        }

        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = { menuOpen = false }
        ) {
            DropdownMenuItem(
                text = { Text(if (isFavorite) "Unpin favorite" else "Pin to dashboard") },
                onClick = { menuOpen = false; onToggleFavorite() }
            )
            DropdownMenuItem(
                text = { Text("Move to folder") },
                onClick = { menuOpen = false; onMoveFolder() }
            )
            DropdownMenuItem(
                text = { Text("Hide app") },
                onClick = { menuOpen = false; onHide() }
            )
            DropdownMenuItem(
                text = { Text("App info") },
                onClick = { menuOpen = false; onAppInfo() }
            )
            DropdownMenuItem(
                text = { Text("Uninstall") },
                onClick = { menuOpen = false; onUninstall() }
            )
        }
    }
}
