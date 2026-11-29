package com.opentxt.app.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContract

/**
 * Read/write access to a URI the user picked is granted only to the Activity
 * that asked for it, and dies with it. That is fine for a one-shot open, but the
 * recents list has to be able to re-read a file days later, which needs a
 * *persistable* grant.
 *
 * The stock `ActivityResultContracts.OpenDocument` / `CreateDocument` build their
 * intents without `FLAG_GRANT_PERSISTABLE_URI_PERMISSION`, so
 * `takePersistableUriPermission` has nothing to take and the recents entry would
 * fail to open. These variants are the stock contracts plus that flag.
 */
object PersistableDocumentContracts {

    class OpenDocument : ActivityResultContract<Array<String>, Uri?>() {
        override fun createIntent(context: Context, input: Array<String>): Intent =
            Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*")
                .putExtra(Intent.EXTRA_MIME_TYPES, input)
                .addFlags(PERSISTABLE_FLAGS)

        override fun parseResult(resultCode: Int, intent: Intent?): Uri? =
            if (resultCode == Activity.RESULT_OK) intent?.data else null
    }

    class CreateDocument(private val mimeType: String) :
        ActivityResultContract<String, Uri?>() {
        override fun createIntent(context: Context, input: String): Intent =
            Intent(Intent.ACTION_CREATE_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType(mimeType)
                .putExtra(Intent.EXTRA_TITLE, input)
                .addFlags(PERSISTABLE_FLAGS)

        override fun parseResult(resultCode: Int, intent: Intent?): Uri? =
            if (resultCode == Activity.RESULT_OK) intent?.data else null
    }
}

private const val PERSISTABLE_FLAGS =
    Intent.FLAG_GRANT_READ_URI_PERMISSION or
        Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
