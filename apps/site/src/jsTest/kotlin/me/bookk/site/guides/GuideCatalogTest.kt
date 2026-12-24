package me.bookk.site.guides

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.site.config.SiteBuildConfig
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GuideCatalogTest {

    @Test
    fun `exports every business and client chapter and guide`() = runUnitTest {
        given()
        val audiences = GuideAudience.entries

        whenn()
        val paths = audiences.flatMap { audience ->
            val chapters = GuideCatalog.chapters(audience)
            chapters.map { audience.pathOf(it) } +
                chapters.flatMap { it.guides }.map { audience.pathOf(it) }
        }

        then()
        assertEquals(SiteBuildConfig.guidePaths, paths)
    }

    @Test
    fun `finds a business guide by its slug`() = runUnitTest {
        given()
        val slug = "create-an-appointment"

        whenn()
        val guide = GuideCatalog.findGuide(GuideAudience.BUSINESS, slug)

        then()
        assertEquals(slug, guide?.slug)
    }

    @Test
    fun `finds no guide for an unknown slug`() = runUnitTest {
        given()
        val slug = "make-coffee"

        whenn()
        val guide = GuideCatalog.findGuide(GuideAudience.BUSINESS, slug)

        then()
        assertNull(guide)
    }

    @Test
    fun `links only the referenced guides that are on the site`() = runUnitTest {
        given()
        val slugs = listOf("not-a-guide", GuideSlugs.CREATE_APPOINTMENT)

        whenn()
        val guides = GuideCatalog.publishedGuides(GuideAudience.BUSINESS, slugs)

        then()
        assertEquals(listOf(GuideSlugs.CREATE_APPOINTMENT), guides.map { it.slug })
    }

    @Test
    fun `links no guide when none of the referenced guides is on the site`() = runUnitTest {
        given()
        val slugs = listOf("not-a-guide", "another-missing-guide")

        whenn()
        val guides = GuideCatalog.publishedGuides(GuideAudience.BUSINESS, slugs)

        then()
        assertEquals(emptyList<String>(), guides.map { it.slug })
    }

    @Test
    fun `places a business guide under the guides path`() = runUnitTest {
        given()
        val guide = stubGuide("add-a-client")

        whenn()
        val path = GuideAudience.BUSINESS.pathOf(guide)

        then()
        assertEquals("/guides/add-a-client", path)
    }

    @Test
    fun `finds a client guide by its slug`() = runUnitTest {
        given()
        val slug = ClientGuideSlugs.BOOK_VISIT

        whenn()
        val guide = GuideCatalog.findGuide(GuideAudience.CLIENTS, slug)

        then()
        assertEquals(slug, guide?.slug)
    }

    @Test
    fun `finds no client guide for a business guide's slug`() = runUnitTest {
        given()
        val slug = GuideSlugs.CREATE_APPOINTMENT

        whenn()
        val guide = GuideCatalog.findGuide(GuideAudience.CLIENTS, slug)

        then()
        assertNull(guide)
    }

    @Test
    fun `links a client guide only to client guides`() = runUnitTest {
        given()
        val slugs = listOf(GuideSlugs.CREATE_APPOINTMENT, ClientGuideSlugs.OPEN_BOOKING_LINK)

        whenn()
        val guides = GuideCatalog.publishedGuides(GuideAudience.CLIENTS, slugs)

        then()
        assertEquals(listOf(ClientGuideSlugs.OPEN_BOOKING_LINK), guides.map { it.slug })
    }

    @Test
    fun `places a client guide under the client guides path`() = runUnitTest {
        given()
        val guide = stubGuide("book-a-visit")

        whenn()
        val path = GuideAudience.CLIENTS.pathOf(guide)

        then()
        assertEquals("/guides/clients/book-a-visit", path)
    }

    @Test
    fun `finds the chapter of a client guide among the client chapters`() = runUnitTest {
        given()
        val guide = ClientBookingGuides.bookVisit

        whenn()
        val chapter = GuideCatalog.chapterOf(GuideAudience.CLIENTS, guide)

        then()
        assertEquals("booking", chapter?.id)
    }

    @Test
    fun `finds no business chapter for a client guide`() = runUnitTest {
        given()
        val guide = ClientBookingGuides.bookVisit

        whenn()
        val chapter = GuideCatalog.chapterOf(GuideAudience.BUSINESS, guide)

        then()
        assertNull(chapter)
    }

    @Test
    fun `keeps guide slugs unique within each audience`() = runUnitTest {
        given()
        val audiences = GuideAudience.entries

        whenn()
        val repeated = audiences.flatMap { audience ->
            GuideCatalog.chapters(audience)
                .flatMap { it.guides }
                .groupBy { it.slug }
                .filterValues { it.size > 1 }
                .keys
        }

        then()
        assertEquals(emptyList<String>(), repeated)
    }

    @Test
    fun `places a business chapter under the chapters path`() = runUnitTest {
        given()
        val chapter = stubChapter(id = "appointments")

        whenn()
        val path = GuideAudience.BUSINESS.pathOf(chapter)

        then()
        assertEquals("/guides/chapters/appointments", path)
    }

    @Test
    fun `places a client chapter under the client chapters path`() = runUnitTest {
        given()
        val chapter = stubChapter(id = "booking")

        whenn()
        val path = GuideAudience.CLIENTS.pathOf(chapter)

        then()
        assertEquals("/guides/clients/chapters/booking", path)
    }

    @Test
    fun `finds a chapter by its id within the audience`() = runUnitTest {
        given()
        val id = "booking"

        whenn()
        val chapter = GuideCatalog.findChapter(GuideAudience.CLIENTS, id)

        then()
        assertEquals(id, chapter?.id)
    }

    @Test
    fun `finds no chapter for an id of the other audience`() = runUnitTest {
        given()
        val id = "team"

        whenn()
        val chapter = GuideCatalog.findChapter(GuideAudience.CLIENTS, id)

        then()
        assertNull(chapter)
    }

    @Test
    fun `picks at most six everyday tasks for each audience`() = runUnitTest {
        given()
        val audiences = GuideAudience.entries

        whenn()
        val tooMany = audiences.filter { GuideCatalog.everydayTasks(it).size > 6 }

        then()
        assertEquals(emptyList(), tooMany)
    }

    @Test
    fun `picks everyday tasks only from the guides of their audience`() = runUnitTest {
        given()
        val audiences = GuideAudience.entries

        whenn()
        val strangers = audiences.flatMap { audience ->
            GuideCatalog.everydayTasks(audience)
                .map { it.guide }
                .filter { GuideCatalog.chapterOf(audience, it) == null }
                .map { it.slug }
        }

        then()
        assertEquals(emptyList(), strangers)
    }
}
