package build_src.web

import org.gradle.api.GradleException
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class WebStringsTest {
    private val root: File = Files.createTempDirectory("web-strings").toFile()

    @Test
    fun `merges the strings and plurals of every module into one file per language`() {
        val files = listOf(
            localization("mebookksiteresources_stringsJson_uk.json", """{"title":"Заголовок"}"""),
            localization("mebookkdesignsystem_stringsJson_uk.json", """{"action_add":"Додати"}"""),
            localization("mebookkdesignsystem_pluralsJson_uk.json", """{"days":"{ PLURAL }"}"""),
        )

        val strings = WebStrings.merge(files, languages = setOf("uk", "pl"))

        assertEquals(
            mapOf(
                "uk" to
                    mapOf("action_add" to "Додати", "days" to "{ PLURAL }", "title" to "Заголовок"),
            ),
            strings.languages,
        )
    }

    @Test
    fun `keeps the files without a language as the fallback`() {
        val files = listOf(
            localization("mebookksiteresources_stringsJson.json", """{"title":"Title"}"""),
            localization("mebookksiteresources_stringsJson_pl.json", """{"title":"Tytuł"}"""),
        )

        val strings = WebStrings.merge(files, languages = setOf("uk", "pl"))

        assertEquals(mapOf("title" to "Title"), strings.fallback)
        assertEquals(mapOf("pl" to mapOf("title" to "Tytuł")), strings.languages)
    }

    @Test
    fun `leaves out the languages the app is not translated into`() {
        val files = listOf(
            localization("mebookkdesignsystem_stringsJson_uk.json", """{"action_add":"Додати"}"""),
            localization(
                "mebookkdesignsystem_stringsJson_ru.json",
                """{"action_add":"Добавить"}""",
            ),
        )

        val strings = WebStrings.merge(files, languages = setOf("uk"))

        assertEquals(setOf("uk"), strings.languages.keys)
    }

    @Test
    fun `finds the languages of the app's own strings`() {
        val files = listOf(
            localization("mebookksiteresources_stringsJson.json", """{"title":"Title"}"""),
            localization("mebookksiteresources_stringsJson_pl.json", """{"title":"Tytuł"}"""),
            localization("mebookksiteresources_pluralsJson_uk.json", """{"days":"{ PLURAL }"}"""),
        )

        val languages = WebStrings.languagesOf(files)

        assertEquals(setOf("pl", "uk"), languages)
    }

    @Test
    fun `ignores files that are not moko string files`() {
        val files = listOf(
            localization("mebookksiteresources_stringsJson.json", """{"title":"Title"}"""),
            localization("manifest.json", """{"name":"BookkMe"}"""),
        )

        val strings = WebStrings.merge(files, languages = setOf("uk", "pl"))

        assertEquals(mapOf("title" to "Title"), strings.fallback)
        assertEquals(emptyMap(), strings.languages)
    }

    @Test
    fun `fails when two modules define the same key`() {
        val files = listOf(
            localization("mebookksiteresources_stringsJson.json", """{"title":"Site"}"""),
            localization("mebookkdesignsystem_stringsJson.json", """{"title":"Design"}"""),
        )

        assertFailsWith<GradleException> { WebStrings.merge(files, languages = setOf("uk", "pl")) }
    }

    @Test
    fun `writes the merged files as kotlin string literals`() {
        val strings = MergedWebStrings(
            fallback = mapOf("title" to "Pay \$5"),
            languages = mapOf("uk" to mapOf("title" to "«Так»")),
        )

        val source = WebStrings.kotlin("me.bookk.site", strings)

        assertEquals(
            """
            package me.bookk.site

            import me.bookk.designsystem.resources.WebStrings

            internal val webStrings: WebStrings = WebStrings(
                fallback = "{\"title\":\"Pay \${'$'}5\"}",
                languages = mapOf(
                    "uk" to "{\"title\":\"«Так»\"}",
                ),
            )

            """.trimIndent(),
            source,
        )
    }

    @Test
    fun `reads the localization files of klib archives and folders`() {
        val archive = root.resolve("designsystem.klib")
        ZipOutputStream(archive.outputStream()).use {
            it.putNextEntry(ZipEntry("$KLIB_LOCALIZATION/mebookkdesignsystem_stringsJson.json"))
            it.write("""{"action_add":"Add"}""".toByteArray())
            it.closeEntry()
            it.putNextEntry(ZipEntry("default/linkdata/module"))
            it.closeEntry()
        }
        val folder = root.resolve("booking")
        folder.resolve(KLIB_LOCALIZATION).mkdirs()
        folder.resolve("$KLIB_LOCALIZATION/mebookkbooking_stringsJson_uk.json").writeText("{}")
        val own = root.resolve("localization")
        own.mkdirs()
        own.resolve("mebookksiteresources_stringsJson.json").writeText("{}")

        val files = MokoLocalizationFiles.read(listOf(archive, folder, own))

        assertEquals(
            listOf(
                "mebookkdesignsystem_stringsJson.json",
                "mebookkbooking_stringsJson_uk.json",
                "mebookksiteresources_stringsJson.json",
            ),
            files.map { it.name },
        )
    }

    private fun localization(name: String, json: String): MokoLocalizationFile {
        return MokoLocalizationFile(name, json)
    }

    private companion object {
        const val KLIB_LOCALIZATION = "default/resources/moko-resources-js/localization"
    }
}
