package com.opentxt.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * Remembers whether the app has already been opened once before.
 *
 * The App Open ad is not shown on the very first launch — see
 * `ads/AppOpenAdManager.kt` — so this is the one bit of state that decides it.
 * Shares [appDataStore] with the other repositories; see the note there about
 * why there can only be one instance for this file name.
 */
class AdsRepository(private val context: Context) {

    val hasOpenedBefore: Flow<Boolean> = context.appDataStore.data
        .catch { cause ->
            if (cause is IOException) emit(emptyPreferences()) else throw cause
        }
        .map { preferences -> preferences[KEY_HAS_OPENED_BEFORE] ?: false }

    suspend fun hasOpenedBeforeNow(): Boolean = hasOpenedBefore.first()

    suspend fun markOpened() {
        context.appDataStore.edit { preferences ->
            preferences[KEY_HAS_OPENED_BEFORE] = true
        }
    }

    private companion object {
        val KEY_HAS_OPENED_BEFORE = booleanPreferencesKey("has_opened_before")
    }
}
