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
            screenshotPaths = listOf("/screenshots/business/en/light/tab-business.webp"),
        )

        assertEquals(
            """
            package me.bookk.site.config

            object SiteBuildConfig {
                const val ORIGIN = "https://bookkme.com"
                val pagePaths: List<String> = listOf("/", "/contact")
                val guidePaths: List<String> = listOf("/guides/create-an-appointment")
                val languages: List<String> = listOf("en", "uk", "pl")
                val screenshotPaths: List<String> = listOf("/screenshots/business/en/light/tab-business.webp")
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
            screenshotPaths = emptyList(),
        )

        assertEquals(
            "    const val ORIGIN = \"https://example.com/\\\$x\\\"\"",
            source.lines().single { "ORIGIN" in it },
        )
    }

    @Test
    fun `lists the webp screenshots under the directory as sorted site paths`() {
        val directory = createTempDirectory("screenshots").toFile()
        directory.resolve("business/en/light").mkdirs()
        directory.resolve("business/en/light/tab-settings.webp").writeText("")
        directory.resolve("business/en/light/tab-business.webp").writeText("")
        directory.resolve("business/en/light/notes.txt").writeText("")

        val paths = SiteBuildConfig.screenshotPaths(directory)

        assertEquals(
            listOf(
                "/screenshots/business/en/light/tab-business.webp",
                "/screenshots/business/en/light/tab-settings.webp",
            ),
            paths,
        )
    }
}
