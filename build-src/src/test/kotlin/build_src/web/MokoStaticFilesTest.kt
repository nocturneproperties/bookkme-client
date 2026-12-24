package build_src.web

import org.gradle.api.GradleException
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MokoStaticFilesTest {
    private val root: File = Files.createTempDirectory("moko-static").toFile()

    @Test
    fun `reads the images of klib archives, klib folders and the app's own folder`() {
        val archive = root.resolve("designsystem.klib")
        ZipOutputStream(archive.outputStream()).use {
            it.putNextEntry(ZipEntry("$KLIB_RESOURCES/images/material_add.svg"))
            it.write("<svg/>".toByteArray())
            it.closeEntry()
            it.putNextEntry(ZipEntry("$KLIB_RESOURCES/localization/strings.json"))
            it.closeEntry()
        }
        val klibFolder = root.resolve("booking")
        klibFolder.resolve("$KLIB_RESOURCES/images").mkdirs()
        klibFolder.resolve("$KLIB_RESOURCES/images/empty.svg").writeText("<svg/>")
        val own = root.resolve("images")
        own.mkdirs()
        own.resolve("logo.svg").writeText("<svg/>")

        val files = MokoResourceFiles("images").read(listOf(archive, klibFolder, own))

        assertEquals(listOf("material_add.svg", "empty.svg", "logo.svg"), files.map { it.name })
    }

    @Test
    fun `keeps one copy of an image two modules ship unchanged`() {
        val files = listOf(file("empty.svg", "<svg/>"), file("empty.svg", "<svg/>"))

        val served = MokoStaticFiles.distinct(files)

        assertEquals(listOf("empty.svg"), served.map { it.name })
    }

    @Test
    fun `fails when two modules ship different images under one name`() {
        val files = listOf(file("empty.svg", "<svg/>"), file("empty.svg", "<svg id=\"b\"/>"))

        assertFailsWith<GradleException> { MokoStaticFiles.distinct(files) }
    }

    private fun file(name: String, content: String): MokoResourceFile {
        return MokoResourceFile(name, content.toByteArray())
    }

    private companion object {
        const val KLIB_RESOURCES = "default/resources/moko-resources-js"
    }
}
