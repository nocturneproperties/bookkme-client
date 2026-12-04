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
    fun `exports every business guide`() = runUnitTest {
        given()
        val chapters = GuideCatalog.business

        whenn()
        val paths = chapters
            .flatMap { it.guides }
            .map { GuideAudience.BUSINESS.pathOf(it) }

        then()
        assertEquals(SiteBuildConfig.guidePaths, paths)
    }

    @Test
    fun `finds a business guide by its slug`() = runUnitTest {
        given()
        val slug = "create-an-appointment"

        whenn()
        val guide = GuideCatalog.findBusinessGuide(slug)

        then()
        assertEquals(slug, guide?.slug)
    }

    @Test
    fun `finds no guide for an unknown slug`() = runUnitTest {
        given()
        val slug = "make-coffee"

        whenn()
        val guide = GuideCatalog.findBusinessGuide(slug)

        then()
        assertNull(guide)
    }

    @Test
    fun `links only the referenced guides that are on the site`() = runUnitTest {
        given()
        val slugs = listOf(GuideSlugs.ADD_SERVICE, GuideSlugs.CREATE_APPOINTMENT)

        whenn()
        val guides = GuideCatalog.publishedBusinessGuides(slugs)

        then()
        assertEquals(listOf(GuideSlugs.CREATE_APPOINTMENT), guides.map { it.slug })
    }

    @Test
    fun `links no guide when none of the referenced guides is on the site`() = runUnitTest {
        given()
        val slugs = listOf(GuideSlugs.ADD_SERVICE, GuideSlugs.ADD_CLIENT)

        whenn()
        val guides = GuideCatalog.publishedBusinessGuides(slugs)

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
}
