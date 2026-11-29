package com.opentxt.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

/**
 * The one DataStore for the whole process.
 *
 * This must remain the *only* `preferencesDataStore` delegate for this file
 * name — creating a second one for the same file throws at runtime — so every
 * repository shares this instance instead of declaring its own.
 */
internal val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings",
)
