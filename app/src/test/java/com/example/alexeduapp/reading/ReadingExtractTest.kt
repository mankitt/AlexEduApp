package com.example.alexeduapp.reading

import org.junit.Assert.assertEquals
import org.junit.Test

class ReadingExtractTest {
    @Test
    fun duplicateMediaWikiMathStaysInline() {
        val extract = """
            It is often represented by symbols such as

                ×

                {\displaystyle \times }

            or

                ⋅

                {\displaystyle \cdot }

            .
        """.trimIndent()

        assertEquals(
            "It is often represented by symbols such as × or ·.",
            formatReadingExtract(extract)
        )
    }

    @Test
    fun mathMarkupWithoutRenderedSymbolUsesUnicode() {
        val extract = """Write {\displaystyle \times } between two factors."""

        assertEquals("Write × between two factors.", formatReadingExtract(extract))
    }

    @Test
    fun plainProseAndInlineMathStayReadable() {
        val extract = "  Multiply 3 × 4 to find the total.  "

        assertEquals("Multiply 3 × 4 to find the total.", formatReadingExtract(extract))
    }
}
