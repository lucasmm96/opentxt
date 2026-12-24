package com.opentxt.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * Remembers whether the first-run tutorial has already been shown.
 *
 * Shares [appDataStore] with the other repositories; see the note there about
 * why there can only be one instance for this file name.
 */
class OnboardingRepository(private val context: Context) {

    val hasSeenTutorial: Flow<Boolean> = context.appDataStore.data
        .catch { cause ->
            if (cause is IOException) emit(emptyPreferences()) else throw cause
        }
        .map { preferences -> preferences[KEY_SEEN_TUTORIAL] ?: false }

    suspend fun markTutorialSeen() {
        context.appDataStore.edit { preferences ->
            preferences[KEY_SEEN_TUTORIAL] = true
        }
    }

    private companion object {
        val KEY_SEEN_TUTORIAL = booleanPreferencesKey("has_seen_tutorial")
    }
}
