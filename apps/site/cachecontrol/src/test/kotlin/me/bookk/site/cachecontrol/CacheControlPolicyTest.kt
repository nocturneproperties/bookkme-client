package me.bookk.site.cachecontrol

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CacheControlPolicyTest {
    @Test
    fun `keeps a versioned bundle for a year`() {
        val header = CacheControlPolicy.header(
            "/site.js",
            hasVersion = true,
            contentType = "text/javascript",
        )

        assertEquals(CacheControlPolicy.IMMUTABLE, header)
    }

    @Test
    fun `keeps a versioned icon for a year`() {
        val header = CacheControlPolicy.header(
            "/moko/images/material_add.svg",
            hasVersion = true,
            contentType = "image/svg+xml",
        )

        assertEquals(CacheControlPolicy.IMMUTABLE, header)
    }

    @Test
    fun `keeps a file named after its content for a year`() {
        val header = CacheControlPolicy.header(
            "/legal/privacy/2026-12-01/uk.1a2b3c4d.md",
            hasVersion = false,
            contentType = "text/markdown",
        )

        assertEquals(CacheControlPolicy.IMMUTABLE, header)
    }

    @Test
    fun `revalidates a bundle without a version`() {
        val header = CacheControlPolicy.header(
            "/site.js",
            hasVersion = false,
            contentType = "text/javascript",
        )

        assertEquals(CacheControlPolicy.NO_CACHE, header)
    }

    @Test
    fun `keeps a page for five minutes`() {
        val header = CacheControlPolicy.header(
            "/uk/privacy",
            hasVersion = false,
            contentType = "text/html",
        )

        assertEquals(CacheControlPolicy.PAGE_FIVE_MINUTES, header)
    }

    @Test
    fun `leaves stylesheets to the server`() {
        val header = CacheControlPolicy.header(
            "/site.css",
            hasVersion = true,
            contentType = "text/css",
        )

        assertNull(header)
    }

    @Test
    fun `leaves other files to the default`() {
        val header = CacheControlPolicy.header(
            "/screenshots/en/home.webp",
            hasVersion = false,
            contentType = "image/webp",
        )

        assertNull(header)
    }
}
