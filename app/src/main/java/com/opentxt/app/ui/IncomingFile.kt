package com.opentxt.app.ui

import android.net.Uri

/**
 * A file handed to us by another app through `ACTION_VIEW` / `ACTION_EDIT`.
 *
 * [token] increments per delivered intent so that re-opening the *same* file a
 * second time still counts as a new request and re-reads it from disk.
 */
data class IncomingFile(
    val uri: Uri,
    val token: Int,
)
