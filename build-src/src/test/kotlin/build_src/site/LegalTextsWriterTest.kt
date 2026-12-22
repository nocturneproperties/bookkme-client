package build_src.site

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals

class LegalTextsWriterTest {
    private val text = LegalText(
        document = "privacy",
        version = "2026-12-01",
        effectiveAt = "2026-12-01T00:00:00Z",
        language = "uk",
        markdown = "# Політика",
    )

    @Test
    fun `names each text file after its document, version, language and content`() {
        val path = LegalTextFiles.path(text)

        assertEquals("legal/privacy/2026-12-01/uk.${LegalTextFiles.hash(text.markdown)}.md", path)
    }

    @Test
    fun `gives a changed text a new file name`() {
        val changed =
            LegalText(text.document, text.version, text.effectiveAt, text.language, "# Інша")

        assertNotEquals(LegalTextFiles.path(text), LegalTextFiles.path(changed))
    }

    @Test
    fun `lists the url of every text instead of its markdown`() {
        val source = LegalTextsWriter.write(listOf(text))

        assertEquals(
            """
            package me.bookk.site.legal

            internal val publishedLegalTexts: List<PublishedLegalText> = listOf(
                PublishedLegalText(
                    document = "privacy",
                    version = "2026-12-01",
                    effectiveAt = "2026-12-01T00:00:00Z",
                    language = "uk",
                    url = "/${LegalTextFiles.path(text)}",
                ),
            )

            """.trimIndent(),
            source,
        )
        assertFalse("Політика" in source)
    }
}
