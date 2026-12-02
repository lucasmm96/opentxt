package com.opentxt.app.ui

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets

class DocumentWriterTest {

    private val content = "conteúdo do documento".toByteArray(StandardCharsets.UTF_8)

    // --------------------------------------------------------------- failures

    @Test
    fun `reports failure when the provider will not open the document for writing`() {
        assertFalse(DocumentWriter.write(content, openOutput = { null }, openInput = { null }))
    }

    @Test
    fun `reports failure when the write throws`() {
        val full = object : OutputStream() {
            override fun write(b: Int) = throw IOException("no space left on device")
        }

        assertFalse(DocumentWriter.write(content, openOutput = { full }, openInput = { null }))
    }

    @Test
    fun `reports failure when the write throws on flush`() {
        // A provider that only discovers it cannot keep the data when the buffer
        // is flushed must not be reported as a successful save.
        val sink = ByteArrayOutputStream()
        val failingOnFlush = object : OutputStream() {
            override fun write(b: Int) = sink.write(b)
            override fun write(b: ByteArray, off: Int, len: Int) = sink.write(b, off, len)
            override fun flush() = throw IOException("provider went away")
        }

        assertFalse(DocumentWriter.write(content, openOutput = { failingOnFlush }, openInput = { null }))
    }

    @Test
    fun `reports failure when the document is left truncated`() {
        val truncated = content.copyOf(content.size / 2)

        assertFalse(
            DocumentWriter.write(
                content,
                openOutput = { ByteArrayOutputStream() },
                openInput = { ByteArrayInputStream(truncated) },
            ),
        )
    }

    @Test
    fun `reports failure when the previous longer content is left behind`() {
        val withTail = content + "conteúdo antigo".toByteArray(StandardCharsets.UTF_8)

        assertFalse(
            DocumentWriter.write(
                content,
                openOutput = { ByteArrayOutputStream() },
                openInput = { ByteArrayInputStream(withTail) },
            ),
        )
    }

    @Test
    fun `reports failure when the written content differs by a single byte`() {
        val corrupted = content.copyOf()
        corrupted[0] = (corrupted[0] + 1).toByte()

        assertFalse(
            DocumentWriter.write(
                content,
                openOutput = { ByteArrayOutputStream() },
                openInput = { ByteArrayInputStream(corrupted) },
            ),
        )
    }

    // ---------------------------------------------------------------- success

    @Test
    fun `reports success when the document reads back identical`() {
        val sink = ByteArrayOutputStream()

        assertTrue(
            DocumentWriter.write(
                content,
                openOutput = { sink },
                openInput = { ByteArrayInputStream(sink.toByteArray()) },
            ),
        )
        assertArrayEquals(content, sink.toByteArray())
    }

    @Test
    fun `an empty document is written and confirmed`() {
        val sink = ByteArrayOutputStream()

        assertTrue(
            DocumentWriter.write(
                ByteArray(0),
                openOutput = { sink },
                openInput = { ByteArrayInputStream(sink.toByteArray()) },
            ),
        )
    }

    // ------------------------------------------------------- unverifiable reads

    @Test
    fun `a document that cannot be read back is still reported as saved`() {
        // The write itself succeeded. Reporting a failure here would tell the
        // user a save failed when it did not.
        assertTrue(
            DocumentWriter.write(
                content,
                openOutput = { ByteArrayOutputStream() },
                openInput = { throw IOException("provider refused the read") },
            ),
        )
    }

    @Test
    fun `a provider that cannot hand back a stream is still reported as saved`() {
        assertTrue(
            DocumentWriter.write(
                content,
                openOutput = { ByteArrayOutputStream() },
                openInput = { null },
            ),
        )
    }

    @Test
    fun `a failure while reading the document back is still reported as saved`() {
        val unreadable = object : InputStream() {
            override fun read(): Int = throw IOException("stream broke")
        }

        assertTrue(
            DocumentWriter.write(
                content,
                openOutput = { ByteArrayOutputStream() },
                openInput = { unreadable },
            ),
        )
    }
}
