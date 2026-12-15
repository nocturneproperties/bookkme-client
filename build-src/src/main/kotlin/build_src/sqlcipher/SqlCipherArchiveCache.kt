package build_src.sqlcipher

import java.io.File
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.security.MessageDigest
import java.util.zip.ZipInputStream

class SqlCipherArchiveCache(
    private val directory: File,
    private val sha256: String,
    private val requiredFiles: List<String>,
) {

    fun install(download: (archive: File) -> Unit) {
        withInstallLock { installIfMissing(download) }
    }

    private fun withInstallLock(action: () -> Unit) {
        val lockFile = directory.parentFile.apply { mkdirs() }.resolve(LOCK_NAME)
        FileChannel.open(
            lockFile.toPath(),
            StandardOpenOption.CREATE,
            StandardOpenOption.WRITE,
        ).use { channel ->
            channel.lock().use { action() }
        }
    }

    private fun installIfMissing(download: (archive: File) -> Unit) {
        if (hasRequiredFiles(directory)) return

        directory.deleteRecursively()
        withStagingDirectory { staging -> installThrough(staging, download) }
    }

    private fun hasRequiredFiles(root: File): Boolean {
        return requiredFiles.all { root.resolve(it).isFile }
    }

    private fun withStagingDirectory(action: (File) -> Unit) {
        val staging = Files.createTempDirectory(
            directory.parentFile.toPath(),
            STAGING_PREFIX,
        ).toFile()
        try {
            action(staging)
        } finally {
            staging.deleteRecursively()
        }
    }

    private fun installThrough(staging: File, download: (archive: File) -> Unit) {
        val archive = staging.resolve(ARCHIVE_NAME)
        download(archive)
        verifyChecksum(archive)
        val content = unzip(archive, staging.resolve(CONTENT_NAME))
        verifyRequiredFiles(content)
        publish(content)
    }

    private fun verifyChecksum(archive: File) {
        val actual = MessageDigest.getInstance("SHA-256")
            .digest(archive.readBytes())
            .joinToString("") { "%02x".format(it) }
        check(actual == sha256) { "SQLCipher archive checksum $actual does not match $sha256" }
    }

    private fun unzip(archive: File, target: File): File {
        ZipInputStream(archive.inputStream()).use { input ->
            generateSequence { input.nextEntry }.forEach { entry ->
                val file = entryFile(target, entry.name)
                if (entry.isDirectory) {
                    file.mkdirs()
                } else {
                    file.parentFile.mkdirs()
                    file.outputStream().use { input.copyTo(it) }
                }
            }
        }
        return target
    }

    private fun entryFile(target: File, name: String): File {
        val file = target.resolve(name).normalize()
        check(file.toPath().startsWith(target.toPath())) {
            "SQLCipher archive entry $name is outside the archive"
        }
        return file
    }

    private fun verifyRequiredFiles(content: File) {
        val missing = requiredFiles.filterNot { content.resolve(it).isFile }
        check(missing.isEmpty()) { "SQLCipher archive has no $missing" }
    }

    private fun publish(content: File) {
        Files.move(content.toPath(), directory.toPath(), StandardCopyOption.ATOMIC_MOVE)
    }

    private companion object {
        const val ARCHIVE_NAME = "SQLCipher.xcframework.zip"
        const val CONTENT_NAME = "content"
        const val LOCK_NAME = ".install.lock"
        const val STAGING_PREFIX = ".staging-"
    }
}
