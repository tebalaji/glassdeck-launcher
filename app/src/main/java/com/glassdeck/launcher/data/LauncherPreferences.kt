package com.glassdeck.launcher.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class LauncherFont(val label: String) {
    MODERN("Modern"),
    SERIF("Serif"),
    MONO("Mono")
}

enum class SwipeDownAction(val label: String) {
    SEARCH("App Search"),
    NOTIFICATIONS("Notifications")
}

data class LauncherState(
    val favorites: Set<String> = emptySet(),
    val hiddenApps: Set<String> = emptySet(),
    val customCategories: Map<String, String> = emptyMap(),
    val userFolders: Set<String> = emptySet(),
    val quickNote: String = "",
    val gridColumns: Int = 4,
    val fontStyle: LauncherFont = LauncherFont.MODERN,
    val glassFrost: Float = 0.20f,
    val swipeDownAction: SwipeDownAction = SwipeDownAction.SEARCH,
    val showAmbientOrbs: Boolean = true
)

class LauncherPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("glassdeck_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(readState())
    val state: StateFlow<LauncherState> = _state.asStateFlow()

    private fun readState(): LauncherState {
        val favorites = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
        val hidden = prefs.getStringSet(KEY_HIDDEN, emptySet())?.toSet() ?: emptySet()
        val folders = prefs.getStringSet(KEY_USER_FOLDERS, emptySet())?.toSet() ?: emptySet()
        val rawCats = prefs.getString(KEY_CUSTOM_CATS, "").orEmpty()
        val customCats = if (rawCats.isBlank()) {
            emptyMap()
        } else {
            rawCats.split("\n")
                .mapNotNull { line ->
                    val idx = line.indexOf('=')
                    if (idx > 0 && idx < line.lastIndex) {
                        line.substring(0, idx) to line.substring(idx + 1)
                    } else null
                }
                .toMap()
        }
        val note = prefs.getString(KEY_QUICK_NOTE, "").orEmpty()
        val cols = prefs.getInt(KEY_GRID_COLUMNS, 4).coerceIn(3, 5)
        val font = runCatching {
            LauncherFont.valueOf(prefs.getString(KEY_FONT_STYLE, LauncherFont.MODERN.name)!!)
        }.getOrDefault(LauncherFont.MODERN)
        val frost = prefs.getFloat(KEY_GLASS_FROST, 0.20f).coerceIn(0.08f, 0.40f)
        val swipe = runCatching {
            SwipeDownAction.valueOf(prefs.getString(KEY_SWIPE_DOWN, SwipeDownAction.SEARCH.name)!!)
        }.getOrDefault(SwipeDownAction.SEARCH)
        val orbs = prefs.getBoolean(KEY_AMBIENT_ORBS, true)

        return LauncherState(
            favorites = favorites,
            hiddenApps = hidden,
            customCategories = customCats,
            userFolders = folders,
            quickNote = note,
            gridColumns = cols,
            fontStyle = font,
            glassFrost = frost,
            swipeDownAction = swipe,
            showAmbientOrbs = orbs
        )
    }

    private fun save(update: (LauncherState) -> LauncherState) {
        val next = update(_state.value)
        _state.value = next
        val encodedCats = next.customCategories.entries.joinToString("\n") { "${it.key}=${it.value}" }
        prefs.edit()
            .putStringSet(KEY_FAVORITES, next.favorites)
            .putStringSet(KEY_HIDDEN, next.hiddenApps)
            .putStringSet(KEY_USER_FOLDERS, next.userFolders)
            .putString(KEY_CUSTOM_CATS, encodedCats)
            .putString(KEY_QUICK_NOTE, next.quickNote)
            .putInt(KEY_GRID_COLUMNS, next.gridColumns)
            .putString(KEY_FONT_STYLE, next.fontStyle.name)
            .putFloat(KEY_GLASS_FROST, next.glassFrost)
            .putString(KEY_SWIPE_DOWN, next.swipeDownAction.name)
            .putBoolean(KEY_AMBIENT_ORBS, next.showAmbientOrbs)
            .apply()
    }

    fun toggleFavorite(packageName: String) = save { s ->
        val nextFavs = if (packageName in s.favorites) {
            s.favorites - packageName
        } else {
            s.favorites + packageName
        }
        s.copy(favorites = nextFavs, hiddenApps = s.hiddenApps - packageName)
    }

    fun seedDefaultFavoritesIfEmpty(availablePackages: List<String>) {
        if (_state.value.favorites.isEmpty() && availablePackages.isNotEmpty()) {
            val preferred = listOf("dialer", "phone", "message", "sms", "camera", "chrome", "browser", "calendar", "gmail", "mail", "map", "music", "photos", "whatsapp")
            val picked = mutableSetOf<String>()
            for (hint in preferred) {
                val match = availablePackages.firstOrNull { it.lowercase().contains(hint) && it !in picked }
                if (match != null) picked.add(match)
                if (picked.size >= 8) break
            }
            if (picked.size < 4) {
                availablePackages.take(8 - picked.size).forEach { picked.add(it) }
            }
            save { it.copy(favorites = picked) }
        }
    }

    fun hideApp(packageName: String) = save { s ->
        s.copy(hiddenApps = s.hiddenApps + packageName, favorites = s.favorites - packageName)
    }

    fun unhideAllApps() = save { it.copy(hiddenApps = emptySet()) }

    fun setAppCategory(packageName: String, category: String) = save { s ->
        val clean = category.trim()
        if (clean.isEmpty()) return@save s
        s.copy(
            customCategories = s.customCategories + (packageName to clean),
            userFolders = s.userFolders + clean
        )
    }

    fun addFolder(folderName: String) = save { s ->
        val clean = folderName.trim()
        if (clean.isEmpty()) s else s.copy(userFolders = s.userFolders + clean)
    }

    fun setQuickNote(note: String) = save { it.copy(quickNote = note) }
    fun setGridColumns(columns: Int) = save { it.copy(gridColumns = columns.coerceIn(3, 5)) }
    fun setFontStyle(font: LauncherFont) = save { it.copy(fontStyle = font) }
    fun setGlassFrost(frost: Float) = save { it.copy(glassFrost = frost.coerceIn(0.08f, 0.40f)) }
    fun setSwipeDownAction(action: SwipeDownAction) = save { it.copy(swipeDownAction = action) }
    fun setShowAmbientOrbs(show: Boolean) = save { it.copy(showAmbientOrbs = show) }

    fun resetAll() {
        prefs.edit().clear().apply()
        _state.value = LauncherState()
    }

    private companion object {
        const val KEY_FAVORITES = "favorites"
        const val KEY_HIDDEN = "hidden_apps"
        const val KEY_USER_FOLDERS = "user_folders"
        const val KEY_CUSTOM_CATS = "custom_categories"
        const val KEY_QUICK_NOTE = "quick_note"
        const val KEY_GRID_COLUMNS = "grid_columns"
        const val KEY_FONT_STYLE = "font_style"
        const val KEY_GLASS_FROST = "glass_frost"
        const val KEY_SWIPE_DOWN = "swipe_down_action"
        const val KEY_AMBIENT_ORBS = "ambient_orbs"
    }
}
