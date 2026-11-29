package com.opentxt.app.model

/**
 * A document the user opened or saved before.
 *
 * [uri] is stored as a string rather than a [android.net.Uri] so it can go
 * straight into DataStore; parse it where it is used.
 */
data class RecentFile(
    val uri: String,
    val name: String,
    /** Epoch millis of the last time this file was opened or written. */
    val lastOpened: Long,
)
