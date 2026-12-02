package com.opentxt.app.ui

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets

/**
 * How a document's bytes are encoded.
 *
 * The [bom] is remembered rather than discarded: a file that arrived with a byte
 * order mark has to go back with the same one, or saving would silently change
 * it. For UTF-16 the mark is also what distinguishes the two byte orders.
 */
enum class DocumentEncoding(val charset: Charset, val bom: ByteArray) {
    UTF_8(StandardCharsets.UTF_8, ByteArray(0)),
    UTF_8_BOM(StandardCharsets.UTF_8, byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())),
    UTF_16_LE(StandardCharsets.UTF_16LE, byteArrayOf(0xFF.toByte(), 0xFE.toByte())),
    UTF_16_BE(StandardCharsets.UTF_16BE, byteArrayOf(0xFE.toByte(), 0xFF.toByte())),
}

/** Outcome of reading a document from a stream. */
sealed interface DocumentRead {

    /**
     * The bytes were decoded and their encoding is known, so the text can be
     * written back to the same file without altering it.
     */
    data class Supported(val text: String, val encoding: DocumentEncoding) : DocumentRead

    /**
     * The bytes are not valid UTF-8 and carry no byte order mark, so the
     * original encoding cannot be determined. [text] is a best-effort rendering
     * for reading and editing only — it must never be written back over the
     * original file, because that would replace the user's encoding with UTF-8.
     */
    data class UnknownEncoding(val text: String) : DocumentRead

    /** The document is larger than the limit passed to [DocumentCodec.read]. */
    data object TooLarge : DocumentRead
}

/**
 * Turns a document's bytes into text and back, keeping the original encoding.
 *
 * Free of Android types so the encoding rules can be unit tested; the caller
 * supplies the stream.
 */
object DocumentCodec {

    /**
     * Largest document the editor will load.
     *
     * The whole document is held as a `String` in the editor buffer, mirrored in
     * the ViewModel and copied on every keystroke by the counter pass, so peak
     * memory runs several times the file size. 5 MiB keeps that peak around
     * 40–60 MB, which still fits the ~128 MB heap of a low-end device, while
     * staying far above any ordinary text file.
     */
    const val MAX_DOCUMENT_BYTES = 5 * 1024 * 1024

    private const val READ_CHUNK = 64 * 1024

    /**
     * Reads [stream] and decodes it.
     *
     * The limit is enforced while reading rather than from the document's
     * reported size, because providers are free to report no size at all — or a
     * stale one. Nothing beyond `limit` bytes is ever held.
     */
    fun read(stream: InputStream, limit: Int = MAX_DOCUMENT_BYTES): DocumentRead {
        val bytes = readAtMost(stream, limit) ?: return DocumentRead.TooLarge
        return decode(bytes)
    }

    /**
     * Decodes [bytes].
     *
     * A byte order mark decides the encoding on its own. Without one the only
     * encoding accepted is UTF-8: guessing between the legacy single-byte
     * encodings is not reliable, and a wrong guess corrupts the document. A file
     * that is not valid UTF-8 is therefore reported as [DocumentRead.UnknownEncoding]
     * and opened read-only, rendered with [decodeLegacy] so its bytes stay
     * recoverable through "save as".
     */
    fun decode(bytes: ByteArray): DocumentRead {
        val mark = detectBom(bytes)
        if (mark != null) {
            val (encoding, length) = mark
            val body = bytes.copyOfRange(length, bytes.size)
            val strict = decodeStrict(body, encoding.charset)
            return if (strict != null) {
                DocumentRead.Supported(strict, encoding)
            } else {
                // The mark says which encoding this is, but the body is malformed.
                // Show it with replacement characters rather than refusing outright,
                // and keep it read-only.
                DocumentRead.UnknownEncoding(decodeLenient(body, encoding.charset))
            }
        }
        val strict = decodeStrict(bytes, StandardCharsets.UTF_8)
        return if (strict != null) {
            DocumentRead.Supported(strict, DocumentEncoding.UTF_8)
        } else {
            DocumentRead.UnknownEncoding(decodeLegacy(bytes))
        }
    }

    /** Serialises [text] back to bytes, re-emitting the original byte order mark. */
    fun encode(text: String, encoding: DocumentEncoding): ByteArray {
        val body = text.toByteArray(encoding.charset)
        if (encoding.bom.isEmpty()) return body
        return encoding.bom + body
    }

    /**
     * Renders bytes whose encoding could not be identified, for display only.
     *
     * The mapping is Windows-1252 laid over an ISO-8859-1 base. The two agree on
     * every byte except `0x80`–`0x9F`, where Windows-1252 holds the printable
     * characters that actually turn up in documents written on Windows — the
     * euro sign, curly quotes, en and em dashes — while ISO-8859-1 holds C1
     * controls. Using the Windows-1252 reading of that range is what makes
     * `café — “aspas”` in a legacy file come out as itself instead of as a run of
     * control characters.
     *
     * The mapping is deliberately total: it is built by hand rather than through
     * `Charset.forName("windows-1252")` so that the five positions Windows-1252
     * leaves undefined (`0x81`, `0x8D`, `0x8F`, `0x90`, `0x9D`) keep their
     * ISO-8859-1 control character instead of becoming U+FFFD. Every one of the
     * 256 byte values therefore maps to a distinct character, and "save as" can
     * reproduce the original bytes rather than quietly dropping the ones no
     * encoding claims.
     */
    private fun decodeLegacy(bytes: ByteArray): String = buildString(bytes.size) {
        for (byte in bytes) {
            val value = byte.toInt() and 0xFF
            append(if (value >= 0x80 && value <= 0x9F) WINDOWS_1252_HIGH[value - 0x80] else value.toChar())
        }
    }

    /** Returns the encoding and the mark's length, or `null` when there is none. */
    private fun detectBom(bytes: ByteArray): Pair<DocumentEncoding, Int>? = when {
        bytes.startsWith(0xEF, 0xBB, 0xBF) -> DocumentEncoding.UTF_8_BOM to 3
        bytes.startsWith(0xFF, 0xFE) -> DocumentEncoding.UTF_16_LE to 2
        bytes.startsWith(0xFE, 0xFF) -> DocumentEncoding.UTF_16_BE to 2
        else -> null
    }

    private fun ByteArray.startsWith(vararg prefix: Int): Boolean {
        if (size < prefix.size) return false
        for (index in prefix.indices) {
            if (this[index] != prefix[index].toByte()) return false
        }
        return true
    }

    /**
     * Reads at most [limit] bytes, returning `null` as soon as the stream turns
     * out to hold more. The excess is never buffered.
     */
    private fun readAtMost(stream: InputStream, limit: Int): ByteArray? {
        val collected = ByteArrayOutputStream(minOf(limit, READ_CHUNK))
        val chunk = ByteArray(READ_CHUNK)
        var total = 0
        while (true) {
            val read = stream.read(chunk)
            if (read < 0) break
            if (read == 0) continue
            total += read
            if (total > limit) return null
            collected.write(chunk, 0, read)
        }
        return collected.toByteArray()
    }

    private fun decodeStrict(bytes: ByteArray, charset: Charset): String? = try {
        decoder(charset, CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString()
    } catch (_: CharacterCodingException) {
        null
    }

    private fun decodeLenient(bytes: ByteArray, charset: Charset): String =
        decoder(charset, CodingErrorAction.REPLACE).decode(ByteBuffer.wrap(bytes)).toString()

    private fun decoder(charset: Charset, action: CodingErrorAction) = charset.newDecoder()
        .onMalformedInput(action)
        .onUnmappableCharacter(action)

    /**
     * Windows-1252's characters for `0x80`–`0x9F`, indexed from `0x80`.
     *
     * The five positions Windows-1252 leaves undefined keep their ISO-8859-1 C1
     * control, which is why they read `\u0081`, `\u008D`, `\u008F`, `\u0090` and
     * `\u009D` rather than U+FFFD.
     */
    private val WINDOWS_1252_HIGH = charArrayOf(
        '€', '\u0081', '‚', 'ƒ', '„', '…', '†', '‡',
        'ˆ', '‰', 'Š', '‹', 'Œ', '\u008D', 'Ž', '\u008F',
        '\u0090', '‘', '’', '“', '”', '•', '–', '—',
        '˜', '™', 'š', '›', 'œ', '\u009D', 'ž', 'Ÿ',
    )
}
