package com.opentxt.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.opentxt.app.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * Stores UI preferences. The only thing persisted today is the theme choice —
 * documents themselves always live wherever SAF put them, never inside the app.
 *
 * Shares [appDataStore] with [RecentFilesRepository]; see the note there about
 * why there can only be one instance.
 */
class ThemeRepository(private val context: Context) {

    val themeMode: Flow<ThemeMode> = context.appDataStore.data
        .catch { cause ->
            // A corrupt preferences file should not take the app down; fall back
            // to defaults and let the next write repair it.
            if (cause is IOException) emit(emptyPreferences()) else throw cause
        }
        .map { preferences -> ThemeMode.fromStorage(preferences[KEY_THEME_MODE]) }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.appDataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = mode.storageValue
        }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
