package library.encryption.impl

import library.encryption.api.SecretKeyRead
import library.encryption.api.SecretKeyStore
import okio.FileSystem
import okio.IOException
import okio.Path
import java.security.SecureRandom

internal class AndroidSecretKeyStore(
    private val directory: Path,
    private val fileSystem: FileSystem,
    private val wrapping: KeyWrapping,
) : SecretKeyStore {

    private val namesFailedThisStart = mutableSetOf<String>()

    override fun read(name: String): SecretKeyRead {
        return try {
            readStored(name)
        } catch (error: Exception) {
            afterFailedRead(name, error)
        }
    }

    override fun create(name: String, size: Int): ByteArray {
        val key = ByteArray(size).also { SecureRandom().nextBytes(it) }
        val wrapped = wrapping.wrap(key, wrappingKeyName = name)
        write(name, wrapped)
        clearFailedStarts(name)
        return key
    }

    private fun readStored(name: String): SecretKeyRead {
        val file = keyFile(name)
        if (!fileSystem.exists(file)) return SecretKeyRead.Missing

        val wrapped = fileSystem.read(file) { readByteArray() }
        val key = wrapping.unwrap(wrapped, wrappingKeyName = name) ?: return SecretKeyRead.Missing
        clearFailedStarts(name)
        return SecretKeyRead.Available(key)
    }

    private fun clearFailedStarts(name: String) {
        namesFailedThisStart.remove(name)
        fileSystem.delete(failedStartsFile(name), mustExist = false)
    }

    private fun afterFailedRead(name: String, error: Exception): SecretKeyRead {
        if (countFailedStart(name) >= FAILED_STARTS_BEFORE_LOST) return SecretKeyRead.Missing

        return SecretKeyRead.Unavailable(error)
    }

    private fun countFailedStart(name: String): Int {
        return try {
            countedFailedStarts(name)
        } catch (_: IOException) {
            0
        }
    }

    private fun countedFailedStarts(name: String): Int {
        val stored = failedStarts(name)
        if (!namesFailedThisStart.add(name)) return stored

        return storeFailedStarts(name, stored + 1)
    }

    private fun failedStarts(name: String): Int {
        val file = failedStartsFile(name)
        if (!fileSystem.exists(file)) return 0

        return fileSystem.read(file) { readUtf8() }.toIntOrNull() ?: 0
    }

    private fun storeFailedStarts(name: String, count: Int): Int {
        fileSystem.createDirectories(directory)
        fileSystem.write(failedStartsFile(name)) { writeUtf8(count.toString()) }
        return count
    }

    private fun write(name: String, wrapped: ByteArray) {
        val temporary = directory / "$name$KEY_FILE_SUFFIX$TEMPORARY_SUFFIX"
        fileSystem.createDirectories(directory)
        fileSystem.write(temporary) { write(wrapped) }
        fileSystem.atomicMove(temporary, keyFile(name))
    }

    private fun keyFile(name: String): Path {
        return directory / "$name$KEY_FILE_SUFFIX"
    }

    private fun failedStartsFile(name: String): Path {
        return directory / "$name$FAILED_STARTS_FILE_SUFFIX"
    }

    private companion object {
        const val KEY_FILE_SUFFIX = ".key"
        const val TEMPORARY_SUFFIX = ".tmp"
        const val FAILED_STARTS_FILE_SUFFIX = ".failed_starts"
        const val FAILED_STARTS_BEFORE_LOST = 3
    }
}
