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
    fun `exports every business and client guide`() = runUnitTest {
        given()
        val audiences = GuideAudience.entries

        whenn()
        val paths = audiences.flatMap { audience ->
            GuideCatalog.chapters(audience)
                .flatMap { it.guides }
                .map { audience.pathOf(it) }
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
}
