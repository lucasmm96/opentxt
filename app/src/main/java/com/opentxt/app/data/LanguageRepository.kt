package com.opentxt.app.data

import android.content.Context
import androidx.core.content.edit
import com.opentxt.app.model.AppLanguage

/**
 * Stores the language the app shows its own interface in.
 *
 * This is the one preference kept in [android.content.SharedPreferences] rather
 * than in [appDataStore]. It has to be read *synchronously* from
 * `Activity.attachBaseContext`, before the Activity's resources exist and long
 * before a DataStore `Flow` can emit — reading DataStore there would mean
 * blocking the main thread on disk I/O during cold start.
 *
 * Writes go through [SharedPreferences.edit]`().apply()`, which updates the
 * in-memory map immediately, so a read in the same process — such as the one
 * `recreate()` triggers — always sees the new value.
 */
class LanguageRepository(private val context: Context) {

    /** The stored choice. Safe to call from the main thread during startup. */
    fun current(): AppLanguage =
        AppLanguage.fromStorage(preferences().getString(KEY_LANGUAGE, null))

    /** Records [language]. It takes effect when the Activity is next created. */
    fun set(language: AppLanguage) {
        preferences().edit { putString(KEY_LANGUAGE, language.storageValue) }
    }

    private fun preferences() = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    private companion object {
        const val FILE_NAME = "language"
        const val KEY_LANGUAGE = "app_language"
    }
}
