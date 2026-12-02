package com.opentxt.app.ui

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.nio.ByteBuffer
import java.nio.charset.Charset
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets

class DocumentCodecTest {

    // ------------------------------------------------------------------ utf-8

    @Test
    fun `reads a plain utf-8 document`() {
        val result = read("café — opentxt".toByteArray(StandardCharsets.UTF_8))

        assertTrue(result is DocumentRead.Supported)
        val supported = result as DocumentRead.Supported
        assertEquals("café — opentxt", supported.text)
        assertEquals(DocumentEncoding.UTF_8, supported.encoding)
    }

    @Test
    fun `an empty document is read as empty utf-8`() {
        val result = read(ByteArray(0)) as DocumentRead.Supported

        assertEquals("", result.text)
        assertEquals(DocumentEncoding.UTF_8, result.encoding)
    }

    @Test
    fun `writing utf-8 back reproduces the original bytes`() {
        val original = "café — opentxt\nlinha 2".toByteArray(StandardCharsets.UTF_8)

        assertRoundTrip(original)
    }

    // -------------------------------------------------------------------- bom

    @Test
    fun `a utf-8 byte order mark stays out of the text and comes back on write`() {
        val original = bytes(0xEF, 0xBB, 0xBF) + "olá".toByteArray(StandardCharsets.UTF_8)

        val read = read(original) as DocumentRead.Supported
        assertEquals("olá", read.text)
        assertEquals(DocumentEncoding.UTF_8_BOM, read.encoding)
        assertArrayEquals(original, DocumentCodec.encode(read.text, read.encoding))
    }

    @Test
    fun `reads utf-16 little endian with a byte order mark`() {
        val original = bytes(0xFF, 0xFE) + "olá mundo".toByteArray(StandardCharsets.UTF_16LE)

        assertRoundTrip(original, DocumentEncoding.UTF_16_LE, "olá mundo")
    }

    @Test
    fun `reads utf-16 big endian with a byte order mark`() {
        val original = bytes(0xFE, 0xFF) + "olá mundo".toByteArray(StandardCharsets.UTF_16BE)

        assertRoundTrip(original, DocumentEncoding.UTF_16_BE, "olá mundo")
    }

    @Test
    fun `the two utf-16 byte orders are not confused with each other`() {
        val text = "ab"
        val littleEndian = bytes(0xFF, 0xFE) + text.toByteArray(StandardCharsets.UTF_16LE)
        val bigEndian = bytes(0xFE, 0xFF) + text.toByteArray(StandardCharsets.UTF_16BE)

        assertEquals(DocumentEncoding.UTF_16_LE, (read(littleEndian) as DocumentRead.Supported).encoding)
        assertEquals(DocumentEncoding.UTF_16_BE, (read(bigEndian) as DocumentRead.Supported).encoding)
    }

    // ------------------------------------------------------ unknown encodings

    @Test
    fun `a document that is not valid utf-8 is reported as an unknown encoding`() {
        // 0xE9 is 'é' in Latin-1 and, on its own, is not a valid UTF-8 sequence.
        val latin1 = bytes(0x63, 0x61, 0x66, 0xE9)

        val result = read(latin1)
        assertTrue(result is DocumentRead.UnknownEncoding)
        // Every byte maps to a character, so the content is still recoverable
        // through "save as" instead of being replaced by U+FFFD.
        assertEquals("café", (result as DocumentRead.UnknownEncoding).text)
    }

    @Test
    fun `a truncated utf-8 sequence is reported as an unknown encoding`() {
        // 'á' in UTF-8 is 0xC3 0xA1; keep only the lead byte.
        val truncated = bytes(0x61, 0xC3)

        assertTrue(read(truncated) is DocumentRead.UnknownEncoding)
    }

    @Test
    fun `a utf-16 document with a malformed body is not reported as supported`() {
        // The mark promises UTF-16LE, but an odd number of body bytes cannot be.
        val malformed = bytes(0xFF, 0xFE, 0x41)

        assertTrue(read(malformed) is DocumentRead.UnknownEncoding)
    }

    @Test
    fun `an unknown encoding never claims an encoding to write back`() {
        val result = read(bytes(0x63, 0x61, 0x66, 0xE9))

        // The ViewModel keys "may overwrite in place" off Supported alone.
        assertTrue(result !is DocumentRead.Supported)
    }

    // -------------------------------------------------- legacy (windows-1252)

    @Test
    fun `a legacy document renders windows-1252 punctuation, not control characters`() {
        // "café — “aspas” €" as Windows-1252 bytes.
        val legacy = bytes(
            0x63, 0x61, 0x66, 0xE9, 0x20, 0x97, 0x20,
            0x93, 0x61, 0x73, 0x70, 0x61, 0x73, 0x94, 0x20, 0x80,
        )

        val result = read(legacy)
        assertTrue(result is DocumentRead.UnknownEncoding)
        assertEquals("café — “aspas” €", (result as DocumentRead.UnknownEncoding).text)
    }

    @Test
    fun `the euro sign and the typographic marks come from the 0x80 range`() {
        assertEquals("€", legacyText(0x80))
        assertEquals("‘", legacyText(0x91))
        assertEquals("’", legacyText(0x92))
        assertEquals("“", legacyText(0x93))
        assertEquals("”", legacyText(0x94))
        assertEquals("–", legacyText(0x96))
        assertEquals("—", legacyText(0x97))
    }

    @Test
    fun `bytes windows-1252 leaves undefined keep their control character`() {
        // 0x81, 0x8D, 0x8F, 0x90 and 0x9D have no character in Windows-1252.
        // Keeping the ISO-8859-1 control preserves the byte instead of dropping
        // it as U+FFFD, so "save as" can still reproduce the original.
        for (value in intArrayOf(0x81, 0x8D, 0x8F, 0x90, 0x9D)) {
            assertEquals(value.toChar().toString(), legacyText(value))
        }
    }

    @Test
    fun `the legacy mapping matches the reference windows-1252 charset`() {
        val reference = Charset.forName("windows-1252")

        for (value in 0x80..0x9F) {
            val expected = reference.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE)
                .decode(ByteBuffer.wrap(byteArrayOf(value.toByte())))
                .toString()

            assertEquals(
                if (expected == "�") value.toChar().toString() else expected,
                legacyText(value),
            )
        }
    }

    @Test
    fun `a legacy document survives save as utf-8`() {
        val legacy = bytes(0x63, 0x61, 0x66, 0xE9, 0x20, 0x97, 0x20, 0x80)

        val decoded = (read(legacy) as DocumentRead.UnknownEncoding).text
        // "Save as" always writes UTF-8; the rescued text has to read back whole.
        val rewritten = DocumentCodec.encode(decoded, DocumentEncoding.UTF_8)

        assertEquals("café — €", (read(rewritten) as DocumentRead.Supported).text)
    }

    // ------------------------------------------------------------ size limits

    @Test
    fun `reads a document exactly at the limit`() {
        val limit = 16

        val result = read(ByteArray(limit) { 'a'.code.toByte() }, limit)
        assertTrue(result is DocumentRead.Supported)
        assertEquals(limit, (result as DocumentRead.Supported).text.length)
    }

    @Test
    fun `refuses a document one byte over the limit`() {
        val limit = 16

        assertEquals(DocumentRead.TooLarge, read(ByteArray(limit + 1) { 'a'.code.toByte() }, limit))
    }

    @Test
    fun `the size limit is enforced from the stream alone`() {
        // Nothing tells the codec how long the document is — the way a provider
        // that reports no size arrives — so the limit has to come from the read.
        assertEquals(
            DocumentRead.TooLarge,
            DocumentCodec.read(ByteArrayInputStream(ByteArray(64)), limit = 16),
        )
    }

    @Test
    fun `an ordinary document is well inside the default limit`() {
        val result = read(ByteArray(1024 * 1024) { 'a'.code.toByte() })

        assertTrue(result is DocumentRead.Supported)
    }

    @Test
    fun `the default limit is five mebibytes`() {
        assertEquals(5 * 1024 * 1024, DocumentCodec.MAX_DOCUMENT_BYTES)
    }

    // ---------------------------------------------------------------- helpers

    private fun bytes(vararg values: Int) = ByteArray(values.size) { values[it].toByte() }

    private fun read(
        bytes: ByteArray,
        limit: Int = DocumentCodec.MAX_DOCUMENT_BYTES,
    ): DocumentRead = DocumentCodec.read(ByteArrayInputStream(bytes), limit)

    /** Renders a single byte that no supported encoding claims. */
    private fun legacyText(value: Int): String =
        (read(bytes(value)) as DocumentRead.UnknownEncoding).text

    /** Reads [original] and asserts the bytes survive a decode/encode round trip. */
    private fun assertRoundTrip(
        original: ByteArray,
        expectedEncoding: DocumentEncoding = DocumentEncoding.UTF_8,
        expectedText: String? = null,
    ) {
        val read = read(original) as DocumentRead.Supported
        assertEquals(expectedEncoding, read.encoding)
        expectedText?.let { assertEquals(it, read.text) }
        assertArrayEquals(original, DocumentCodec.encode(read.text, read.encoding))
    }
}
