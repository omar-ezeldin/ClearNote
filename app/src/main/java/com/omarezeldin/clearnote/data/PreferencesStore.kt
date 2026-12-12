package com.omarezeldin.clearnote.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserPreferences(
    val themeMode: AppThemeMode = AppThemeMode.WARM_PAPER,
    val fontSize: FontSizePreset = FontSizePreset.NORMAL,
    val layoutMode: LayoutMode = LayoutMode.LIST,
    val sortOrder: SortOrder = SortOrder.UPDATED_DESC,
    val autoCheckUpdates: Boolean = true,
    val lastUpdateCheckMs: Long = 0L
)

class PreferencesStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _preferences = MutableStateFlow(readPreferences())
    val preferences: StateFlow<UserPreferences> = _preferences.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.key).apply()
        _preferences.value = _preferences.value.copy(themeMode = mode)
    }

    fun setFontSize(preset: FontSizePreset) {
        prefs.edit().putString(KEY_FONT_SIZE, preset.key).apply()
        _preferences.value = _preferences.value.copy(fontSize = preset)
    }

    fun setLayoutMode(mode: LayoutMode) {
        prefs.edit().putString(KEY_LAYOUT, mode.key).apply()
        _preferences.value = _preferences.value.copy(layoutMode = mode)
    }

    fun setSortOrder(order: SortOrder) {
        prefs.edit().putString(KEY_SORT_ORDER, order.key).apply()
        _preferences.value = _preferences.value.copy(sortOrder = order)
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_UPDATE, enabled).apply()
        _preferences.value = _preferences.value.copy(autoCheckUpdates = enabled)
    }

    fun setLastUpdateCheckMs(timestampMs: Long) {
        prefs.edit().putLong(KEY_LAST_UPDATE_CHECK, timestampMs).apply()
        _preferences.value = _preferences.value.copy(lastUpdateCheckMs = timestampMs)
    }

    private fun readPreferences(): UserPreferences {
        return UserPreferences(
            themeMode = AppThemeMode.fromKey(prefs.getString(KEY_THEME, null)),
            fontSize = FontSizePreset.fromKey(prefs.getString(KEY_FONT_SIZE, null)),
            layoutMode = LayoutMode.fromKey(prefs.getString(KEY_LAYOUT, null)),
            sortOrder = SortOrder.fromKey(prefs.getString(KEY_SORT_ORDER, null)),
            autoCheckUpdates = prefs.getBoolean(KEY_AUTO_UPDATE, true),
            lastUpdateCheckMs = prefs.getLong(KEY_LAST_UPDATE_CHECK, 0L)
        )
    }

    companion object {
        private const val PREFS_NAME = "clearnote_prefs"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_FONT_SIZE = "font_size"
        private const val KEY_LAYOUT = "layout_mode"
        private const val KEY_SORT_ORDER = "sort_order"
        private const val KEY_AUTO_UPDATE = "auto_check_updates"
        private const val KEY_LAST_UPDATE_CHECK = "last_update_check_ms"
    }
}
