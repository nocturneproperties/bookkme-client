package build_src.sqlcipher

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

class SqlCipherArchiveCacheTest {

    private val root = createTempDirectory("bookkme-sqlcipher-cache").toFile()
    private val directory = root.resolve("sqlcipher/4.22.0")
    private val archive = zip(SLICE_FILE to "slice", INFO_FILE to "info")

    @AfterTest
    fun tearDown() {
        root.deleteRecursively()
    }

    @Test
    fun `installs the verified archive into the cache directory`() {
        cache(archive).install { it.writeBytes(archive) }

        assertEquals("slice", directory.resolve(SLICE_FILE).readText())
        assertEquals("info", directory.resolve(INFO_FILE).readText())
    }

    @Test
    fun `does not download again once the slice binaries are installed`() {
        cache(archive).install { it.writeBytes(archive) }
        var downloads = 0

        cache(archive).install { downloads++ }

        assertEquals(0, downloads)
    }

    @Test
    fun `reinstalls when the cache directory is empty`() {
        directory.mkdirs()

        cache(archive).install { it.writeBytes(archive) }

        assertEquals("slice", directory.resolve(SLICE_FILE).readText())
    }

    @Test
    fun `reinstalls when a slice binary is missing`() {
        cache(archive).install { it.writeBytes(archive) }
        directory.resolve(SLICE_FILE).delete()

        cache(archive).install { it.writeBytes(archive) }

        assertEquals("slice", directory.resolve(SLICE_FILE).readText())
    }

    @Test
    fun `rejects an archive with another checksum and caches nothing`() {
        val tampered = zip(SLICE_FILE to "tampered", INFO_FILE to "info")

        assertFailsWith<IllegalStateException> {
            cache(archive).install { it.writeBytes(tampered) }
        }

        assertFalse(directory.exists())
        assertNoStagingLeft()
    }

    @Test
    fun `rejects an archive without a slice binary and caches nothing`() {
        val sliceless = zip(INFO_FILE to "info")

        assertFailsWith<IllegalStateException> {
            cache(sliceless).install { it.writeBytes(sliceless) }
        }

        assertFalse(directory.exists())
        assertNoStagingLeft()
    }

    @Test
    fun `refuses an archive entry outside the cache directory`() {
        val escaping = zip("../escaped" to "outside", SLICE_FILE to "slice")

        assertFailsWith<IllegalStateException> {
            cache(escaping).install { it.writeBytes(escaping) }
        }

        assertFalse(root.walk().any { it.name == "escaped" })
        assertFalse(directory.exists())
    }

    private fun cache(archive: ByteArray): SqlCipherArchiveCache {
        return SqlCipherArchiveCache(directory, sha256(archive), listOf(SLICE_FILE))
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
        const val INFO_FILE = "SQLCipher.xcframework/Info.plist"
        const val SLICE_FILE = "SQLCipher.xcframework/ios-arm64/SQLCipher.framework/SQLCipher"
    }
}
