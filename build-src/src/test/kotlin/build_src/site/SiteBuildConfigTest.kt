package build_src.site

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals

class SiteBuildConfigTest {
    @Test
    fun `writes the origin, page paths, guide paths and languages as a kotlin object`() {
        val source = SiteBuildConfig.kotlin(
            origin = "https://bookkme.com",
            pagePaths = listOf("/", "/contact"),
            guidePaths = listOf("/guides/create-an-appointment"),
            languages = listOf("en", "uk", "pl"),
            screenshotSizes = mapOf(
                "/screenshots/business/en/light/tab-business.webp" to ScreenshotSize(804, 168),
            ),
        )

        assertEquals(
            """
            package me.bookk.site.config

            object SiteBuildConfig {
                const val ORIGIN = "https://bookkme.com"
                val pagePaths: List<String> = listOf("/", "/contact")
                val guidePaths: List<String> = listOf("/guides/create-an-appointment")
                val languages: List<String> = listOf("en", "uk", "pl")
                val screenshotSizes: Map<String, Pair<Int, Int>> = mapOf("/screenshots/business/en/light/tab-business.webp" to Pair(804, 168))
            }

            """.trimIndent(),
            source,
        )
    }

    @Test
    fun `escapes kotlin string templates and quotes`() {
        val source = SiteBuildConfig.kotlin(
            origin = "https://example.com/\$x\"",
            pagePaths = emptyList(),
            guidePaths = emptyList(),
            languages = emptyList(),
            screenshotSizes = emptyMap(),
        )

        assertEquals(
            "    const val ORIGIN = \"https://example.com/\\\$x\\\"\"",
            source.lines().single { "ORIGIN" in it },
        )
    }

    @Test
    fun `lists the webp screenshots under the directory as sorted site paths with their sizes`() {
        val directory = createTempDirectory("screenshots").toFile()
        directory.resolve("business/en/light").mkdirs()
        directory.resolve("business/en/light/tab-settings.webp").writeBytes(extendedWebp(804, 168))
        directory.resolve("business/en/light/tab-business.webp").writeBytes(extendedWebp(804, 170))
        directory.resolve("business/en/light/notes.txt").writeText("")

        val sizes = SiteBuildConfig.screenshotSizes(directory)

        assertEquals(
            listOf(
                "/screenshots/business/en/light/tab-business.webp" to ScreenshotSize(804, 170),
                "/screenshots/business/en/light/tab-settings.webp" to ScreenshotSize(804, 168),
            ),
            sizes.toList(),
        )
    }

    private fun extendedWebp(width: Int, height: Int): ByteArray {
        val canvas = ByteArray(4) + littleEndian24(width - 1) + littleEndian24(height - 1)
        val body = "VP8X".toByteArray() + littleEndian24(canvas.size) + byteArrayOf(0) + canvas
        return "RIFF".toByteArray() + littleEndian24(body.size + 4) + byteArrayOf(0) +
            "WEBP".toByteArray() +
            body
    }

    private fun littleEndian24(value: Int): ByteArray {
        return byteArrayOf(value.toByte(), (value shr 8).toByte(), (value shr 16).toByte())
    }
}
