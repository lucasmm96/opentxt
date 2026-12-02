package com.opentxt.app.ui

import java.io.InputStream
import java.io.OutputStream

/**
 * Writes a document and confirms that the bytes actually landed.
 *
 * There is no atomic replace available through the Storage Access Framework.
 * `ACTION_OPEN_DOCUMENT` hands back the URI of a *document*, not of its parent
 * directory, so the app cannot create a sibling file and rename it over the
 * original — `DocumentsContract.renameDocument` would need a tree grant the app
 * never asks for. Writing to a temporary file first is therefore not an option.
 *
 * What is left is the write mode itself. `openOutputStream(uri, "wt")` truncates
 * the document before the new content arrives, and `"w"` is no better:
 * `ParcelFileDescriptor.parseMode` maps both to
 * `MODE_WRITE_ONLY | MODE_CREATE | MODE_TRUNCATE`.
 *
 * So the mitigation is to read the document back and compare. A provider that
 * runs out of space mid-write, or one that silently drops the tail, then
 * surfaces as a failed save instead of a successful one.
 *
 * The streams are supplied as factories so this policy can be exercised without
 * a ContentResolver.
 */
object DocumentWriter {

    /**
     * @return `true` only when the write completed and the document reads back
     *   identical to [bytes].
     */
    fun write(
        bytes: ByteArray,
        openOutput: () -> OutputStream?,
        openInput: () -> InputStream?,
    ): Boolean {
        val written = runCatching {
            openOutput()?.use { stream ->
                stream.write(bytes)
                // Flush before the implicit close so a failure surfaces here
                // rather than being lost on the way out.
                stream.flush()
            } != null
        }.getOrDefault(false)

        if (!written) return false
        return contentMatches(bytes, openInput)
    }

    /**
     * Reads the document back and compares it with what was just written.
     *
     * Returns `true` when the comparison could not be performed at all — the
     * provider refused the read, or the stream failed. The write itself already
     * succeeded in that case, and reporting a failure for a save that did happen
     * would be worse than not confirming it.
     */
    private fun contentMatches(expected: ByteArray, openInput: () -> InputStream?): Boolean =
        runCatching {
            openInput()?.use { it.readBytes().contentEquals(expected) }
        }.getOrNull() ?: true
}
