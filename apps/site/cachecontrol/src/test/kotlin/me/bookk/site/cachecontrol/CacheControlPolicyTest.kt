package me.bookk.site.cachecontrol

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CacheControlPolicyTest {
    @Test
    fun `keeps a versioned bundle for a year`() {
        val header = CacheControlPolicy.header(
            "/site.js",
            status = 200,
            hasVersion = true,
            contentType = "text/javascript",
        )

        assertEquals(CacheControlPolicy.IMMUTABLE, header)
    }

    @Test
    fun `keeps a versioned icon for a year`() {
        val header = CacheControlPolicy.header(
            "/moko/v2/images/material_add.svg",
            status = 200,
            hasVersion = true,
            contentType = "image/svg+xml",
        )

        assertEquals(CacheControlPolicy.IMMUTABLE, header)
    }

    @Test
    fun `keeps a file named after its content for a year`() {
        val header = CacheControlPolicy.header(
            "/legal/privacy/2026-12-01/uk.1a2b3c4d.md",
            status = 200,
            hasVersion = false,
            contentType = "text/markdown",
        )

        assertEquals(CacheControlPolicy.IMMUTABLE, header)
    }

    @Test
    fun `revalidates a bundle without a version`() {
        val header = CacheControlPolicy.header(
            "/site.js",
            status = 200,
            hasVersion = false,
            contentType = "text/javascript",
        )

        assertEquals(CacheControlPolicy.NO_CACHE, header)
    }

    @Test
    fun `keeps a page for five minutes`() {
        val header = CacheControlPolicy.header(
            "/uk/privacy",
            status = 200,
            hasVersion = false,
            contentType = "text/html",
        )

        assertEquals(CacheControlPolicy.PAGE_FIVE_MINUTES, header)
    }

    @Test
    fun `leaves stylesheets to the server`() {
        val header = CacheControlPolicy.header(
            "/site.css",
            status = 200,
            hasVersion = true,
            contentType = "text/css",
        )

        assertNull(header)
    }

    @Test
    fun `leaves other files to the default`() {
        val header = CacheControlPolicy.header(
            "/screenshots/en/home.webp",
            status = 200,
            hasVersion = false,
            contentType = "image/webp",
        )

        assertNull(header)
    }

    @Test
    fun `does not keep a refused versioned icon`() {
        val header = CacheControlPolicy.header(
            "/moko/v2/images/material_add.svg",
            status = 403,
            hasVersion = true,
            contentType = null,
        )

        assertNull(header)
    }

    @Test
    fun `does not keep a failed file named after its content`() {
        val header = CacheControlPolicy.header(
            "/legal/privacy/2026-12-01/uk.1a2b3c4d.md",
            status = 500,
            hasVersion = false,
            contentType = null,
        )

        assertNull(header)
    }

    @Test
    fun `keeps a versioned icon that has not changed for a year`() {
        val header = CacheControlPolicy.header(
            "/moko/v2/images/material_add.svg",
            status = 304,
            hasVersion = true,
            contentType = null,
        )

        assertEquals(CacheControlPolicy.IMMUTABLE, header)
    }

    @Test
    fun `keeps a page served in place of a missing versioned icon for five minutes`() {
        val header = CacheControlPolicy.header(
            "/moko/v2/images/missing.svg",
            status = 200,
            hasVersion = true,
            contentType = "text/html",
        )

        assertEquals(CacheControlPolicy.PAGE_FIVE_MINUTES, header)
    }
}
