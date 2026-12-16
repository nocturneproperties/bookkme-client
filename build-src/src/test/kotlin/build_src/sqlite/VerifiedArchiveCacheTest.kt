package build_src.sqlite

import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class VerifiedArchiveCacheTest {

    private val root = createTempDirectory("bookkme-archive-cache").toFile()
    private val directory = root.resolve("archives/1.0.0")
    private val archive = zip(REQUIRED_FILE to "required", OTHER_FILE to "info")

    @AfterTest
    fun tearDown() {
        root.deleteRecursively()
    }

    @Test
    fun `installs the verified archive into the cache directory`() {
        cache(archive).install { it.writeBytes(archive) }

        assertEquals("required", directory.resolve(REQUIRED_FILE).readText())
        assertEquals("info", directory.resolve(OTHER_FILE).readText())
    }

    @Test
    fun `does not download again once the required files are installed`() {
        cache(archive).install { it.writeBytes(archive) }
        var downloads = 0

        cache(archive).install { downloads++ }

        assertEquals(0, downloads)
    }

    @Test
    fun `reinstalls when the cache directory is empty`() {
        directory.mkdirs()

        cache(archive).install { it.writeBytes(archive) }

        assertEquals("required", directory.resolve(REQUIRED_FILE).readText())
    }

    @Test
    fun `reinstalls when a required file is missing`() {
        cache(archive).install { it.writeBytes(archive) }
        directory.resolve(REQUIRED_FILE).delete()

        cache(archive).install { it.writeBytes(archive) }

        assertEquals("required", directory.resolve(REQUIRED_FILE).readText())
    }

    @Test
    fun `rejects an archive with another checksum and caches nothing`() {
        val tampered = zip(REQUIRED_FILE to "tampered", OTHER_FILE to "info")

        assertFailsWith<IllegalStateException> {
            cache(archive).install { it.writeBytes(tampered) }
        }

        assertFalse(directory.exists())
        assertNoStagingLeft()
    }

    @Test
    fun `rejects an archive without a required file and caches nothing`() {
        val incomplete = zip(OTHER_FILE to "info")

        assertFailsWith<IllegalStateException> {
            cache(incomplete).install { it.writeBytes(incomplete) }
        }

        assertFalse(directory.exists())
        assertNoStagingLeft()
    }

    @Test
    fun `refuses an archive entry outside the cache directory`() {
        val escaping = zip("../escaped" to "outside", REQUIRED_FILE to "required")

        assertFailsWith<IllegalStateException> {
            cache(escaping).install { it.writeBytes(escaping) }
        }

        assertFalse(root.walk().any { it.name == "escaped" })
        assertFalse(directory.exists())
    }

    private fun cache(archive: ByteArray): VerifiedArchiveCache {
        return VerifiedArchiveCache(directory, sha256(archive), listOf(REQUIRED_FILE))
    }

    private fun assertNoStagingLeft() {
        assertTrue(directory.parentFile.listFiles().orEmpty().none { it.isDirectory })
    }

    private fun zip(vararg entries: Pair<String, String>): ByteArray {
        val file = File.createTempFile("archive", ".zip", root)
        ZipOutputStream(file.outputStream()).use { output ->
            entries.forEach { (name, content) ->
                output.putNextEntry(ZipEntry(name))
                output.write(content.encodeToByteArray())
                output.closeEntry()
            }
        }
        return file.readBytes().also { file.delete() }
    }

    private fun sha256(bytes: ByteArray): String {
        return MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString("") { "%02x".format(it) }
    }

    private companion object {
        const val OTHER_FILE = "bundle/README.txt"
        const val REQUIRED_FILE = "bundle/lib/library.bin"
    }
}
