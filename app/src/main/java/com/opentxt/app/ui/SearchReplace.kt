package com.opentxt.app.ui

/**
 * Literal (non-regex) search and replace over plain text.
 *
 * Kept free of Android and Compose types so the logic stays obviously correct
 * and is trivial to unit test.
 */
object SearchReplace {

    /** Number of non-overlapping occurrences of [query] in [text]. */
    fun count(text: String, query: String, matchCase: Boolean): Int {
        if (query.isEmpty()) return 0
        var total = 0
        var index = indexOf(text, query, 0, matchCase)
        while (index >= 0) {
            total++
            index = indexOf(text, query, index + query.length, matchCase)
        }
        return total
    }

    /**
     * Replaces every occurrence of [query]. Matches are consumed left to right
     * and never re-scanned, so a [replacement] that contains [query] cannot
     * loop forever or cascade.
     */
    fun replaceAll(text: String, query: String, replacement: String, matchCase: Boolean): String {
        if (query.isEmpty()) return text
        val builder = StringBuilder(text.length)
        var index = 0
        while (true) {
            val found = indexOf(text, query, index, matchCase)
            if (found < 0) break
            builder.append(text, index, found)
            builder.append(replacement)
            index = found + query.length
        }
        builder.append(text, index, text.length)
        return builder.toString()
    }

    private fun indexOf(text: String, query: String, start: Int, matchCase: Boolean): Int =
        if (matchCase) {
            text.indexOf(query, start)
        } else {
            text.indexOf(query, start, ignoreCase = true)
        }
}
