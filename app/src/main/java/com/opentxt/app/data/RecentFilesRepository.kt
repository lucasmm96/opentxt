package com.opentxt.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.opentxt.app.model.RecentFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

/**
 * Stores the most recently opened files as a JSON array inside DataStore.
 *
 * JSON rather than a database because this is a list of at most ten entries
 * that is always read and written whole — a database would be a lot of moving
 * parts for one string.
 */
class RecentFilesRepository(private val context: Context) {

    val recentFiles: Flow<List<RecentFile>> = context.appDataStore.data
        .catch { cause ->
            if (cause is IOException) emit(emptyPreferences()) else throw cause
        }
        .map { preferences -> decode(preferences[KEY_RECENT_FILES]) }

    /** Moves [file] to the front, de-duplicating by URI and capping the list. */
    suspend fun record(file: RecentFile) {
        update { current -> listOf(file) + current.filterNot { it.uri == file.uri } }
    }

    suspend fun remove(uri: String) {
        update { current -> current.filterNot { it.uri == uri } }
    }

    /** Drops several entries at once — used to prune files that no longer exist. */
    suspend fun removeAll(uris: Set<String>) {
        if (uris.isEmpty()) return
        update { current -> current.filterNot { it.uri in uris } }
    }

    private suspend fun update(transform: (List<RecentFile>) -> List<RecentFile>) {
        context.appDataStore.edit { preferences ->
            val updated = transform(decode(preferences[KEY_RECENT_FILES])).take(MAX_ENTRIES)
            preferences[KEY_RECENT_FILES] = encode(updated)
        }
    }

    private fun encode(files: List<RecentFile>): String = runCatching {
        val array = JSONArray()
        files.forEach { file ->
            array.put(
                JSONObject()
                    .put(FIELD_URI, file.uri)
                    .put(FIELD_NAME, file.name)
                    .put(FIELD_OPENED, file.lastOpened),
            )
        }
        array.toString()
    }.getOrDefault("[]")

    /**
     * Tolerant on purpose: a truncated or hand-edited blob yields whatever
     * entries are still readable rather than crashing on launch.
     */
    private fun decode(raw: String?): List<RecentFile> {
        if (raw.isNullOrEmpty()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val uri = item.optString(FIELD_URI).takeIf { it.isNotEmpty() }
                    ?: return@mapNotNull null
                RecentFile(
                    uri = uri,
                    name = item.optString(FIELD_NAME),
                    lastOpened = item.optLong(FIELD_OPENED),
                )
            }
        }.getOrDefault(emptyList())
    }

    private companion object {
        val KEY_RECENT_FILES = stringPreferencesKey("recent_files")

        const val FIELD_URI = "uri"
        const val FIELD_NAME = "name"
        const val FIELD_OPENED = "lastOpened"

        const val MAX_ENTRIES = 10
    }
}
