package com.opentxt.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchReplaceTest {

    @Test
    fun `counts literal occurrences`() {
        assertEquals(3, SearchReplace.count("foo bar foo baz foo", "foo", matchCase = true))
    }

    @Test
    fun `count respects case sensitivity`() {
        assertEquals(2, SearchReplace.count("Foo foo", "foo", matchCase = false))
        assertEquals(1, SearchReplace.count("Foo foo", "foo", matchCase = true))
    }

    @Test
    fun `blank query matches nothing and changes nothing`() {
        assertEquals(0, SearchReplace.count("abc", "", matchCase = false))
        assertEquals("abc", SearchReplace.replaceAll("abc", "", "X", matchCase = false))
    }

    @Test
    fun `replaces every occurrence`() {
        assertEquals(
            "bar bar",
            SearchReplace.replaceAll("foo foo", "foo", "bar", matchCase = true),
        )
    }

    @Test
    fun `replacement that contains the query does not cascade`() {
        // The runaway case: naively re-scanning from the start after each
        // replacement would never terminate here.
        assertEquals("aXaXaX", SearchReplace.replaceAll("aaa", "a", "aX", matchCase = true))
        assertEquals("aa", SearchReplace.replaceAll("a", "a", "aa", matchCase = true))
    }

    @Test
    fun `empty replacement deletes occurrences`() {
        assertEquals("bc", SearchReplace.replaceAll("abac", "a", "", matchCase = true))
    }

    @Test
    fun `matches are non-overlapping`() {
        assertEquals(2, SearchReplace.count("aaaa", "aa", matchCase = true))
        assertEquals("bb", SearchReplace.replaceAll("aaaa", "aa", "b", matchCase = true))
    }

    @Test
    fun `replace preserves text around matches`() {
        assertEquals(
            "one X two X three",
            SearchReplace.replaceAll("one and two and three", "and", "X", matchCase = true),
        )
    }

    @Test
    fun `case insensitive replacement keeps the replacement casing as given`() {
        assertEquals("X X", SearchReplace.replaceAll("Foo foo", "foo", "X", matchCase = false))
    }
}
