package me.bookk.site.guides

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class GuideSearchTest {

    private val texts = mutableMapOf<StringDesc, String>()

    private val guides = listOf(
        stubGuide("create", title = "Create an appointment", summary = "Book a client yourself."),
        stubGuide("reschedule", title = "Reschedule", summary = "Move an appointment."),
        stubGuide("add-client", title = "Add a client", summary = "Save their phone number."),
    )

    @Test
    fun `finds a guide by a word from its title`() = runUnitTest {
        given()
        val query = "reschedule"

        whenn()
        val found = GuideSearch.find(guides, query, ::text)

        then()
        assertEquals(listOf("reschedule"), found.map { it.slug })
    }

    @Test
    fun `finds a guide by a word from its summary`() = runUnitTest {
        given()
        val query = "phone"

        whenn()
        val found = GuideSearch.find(guides, query, ::text)

        then()
        assertEquals(listOf("add-client"), found.map { it.slug })
    }

    @Test
    fun `ignores the case of the query and the texts`() = runUnitTest {
        given()
        val query = "CREATE"

        whenn()
        val found = GuideSearch.find(guides, query, ::text)

        then()
        assertEquals(listOf("create"), found.map { it.slug })
    }

    @Test
    fun `finds only guides that contain every word of the query`() = runUnitTest {
        given()
        val query = "client phone"

        whenn()
        val found = GuideSearch.find(guides, query, ::text)

        then()
        assertEquals(listOf("add-client"), found.map { it.slug })
    }

    @Test
    fun `lists guides matched by their title before guides matched by their summary`() =
        runUnitTest {
            given()
            val query = "appointment"

            whenn()
            val found = GuideSearch.find(guides.reversed(), query, ::text)

            then()
            assertEquals(listOf("create", "reschedule"), found.map { it.slug })
        }

    @Test
    fun `finds nothing for a word no guide contains`() = runUnitTest {
        given()
        val query = "coffee"

        whenn()
        val found = GuideSearch.find(guides, query, ::text)

        then()
        assertEquals(emptyList(), found)
    }

    @Test
    fun `finds nothing for a blank query`() = runUnitTest {
        given()
        val query = "   "

        whenn()
        val found = GuideSearch.find(guides, query, ::text)

        then()
        assertEquals(emptyList(), found)
    }

    private fun text(desc: StringDesc): String {
        return texts.getValue(desc)
    }

    private fun stubGuide(slug: String, title: String, summary: String): Guide {
        val titleDesc = title.desc()
        val summaryDesc = summary.desc()
        texts[titleDesc] = title
        texts[summaryDesc] = summary
        return Guide(
            slug = slug,
            title = titleDesc,
            summary = summaryDesc,
            steps = listOf(GuideStep("step".desc())),
            goodToKnow = emptyList(),
            problems = emptyList(),
        )
    }
}
