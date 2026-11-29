package com.opentxt.app.model

/**
 * How the app picks between the light and dark colour schemes.
 *
 * [storageValue] is the stable string written to DataStore — never rename it
 * without a migration, or existing installs fall back to [SYSTEM].
 */
enum class ThemeMode(val storageValue: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system"),
    ;

    companion object {
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}
