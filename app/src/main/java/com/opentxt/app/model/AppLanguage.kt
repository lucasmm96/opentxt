package com.opentxt.app.model

/**
 * The language the app's own interface is shown in, chosen inside the app and
 * independent of the device locale.
 *
 * [storageValue] is the stable string written to storage — never rename it
 * without a migration, or existing installs fall back to [SYSTEM].
 *
 * [languageTag] is the BCP-47 tag handed to `Configuration.setLocale`. It maps
 * onto the resource folders the app ships: `pt-BR` selects `values-pt`, `es`
 * selects `values-es`, and `en` falls through to the base `values`. [SYSTEM]
 * carries no tag, because it means "whatever the device is set to".
 */
enum class AppLanguage(val storageValue: String, val languageTag: String?) {
    SYSTEM("system", null),
    PT_BR("pt-BR", "pt-BR"),
    ES("es", "es"),
    EN("en", "en"),
    ;

    companion object {
        fun fromStorage(value: String?): AppLanguage =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}
