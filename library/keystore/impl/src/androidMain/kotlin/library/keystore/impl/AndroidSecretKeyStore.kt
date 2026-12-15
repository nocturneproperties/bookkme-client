package library.keystore.impl

import library.keystore.api.SecretKeyRead
import library.keystore.api.SecretKeyStore
import okio.FileSystem
import okio.Path
import java.security.SecureRandom

internal class AndroidSecretKeyStore(
    private val directory: Path,
    private val fileSystem: FileSystem,
    private val wrapping: KeyWrapping,
) : SecretKeyStore {

    override fun read(name: String): SecretKeyRead {
        return try {
            readStored(name)
        } catch (error: Exception) {
            SecretKeyRead.Unavailable(error)
        }
    }

    override fun create(name: String, size: Int): ByteArray {
        val key = ByteArray(size).also { SecureRandom().nextBytes(it) }
        val wrapped = wrapping.wrap(key, wrappingKeyName = name)
        write(name, wrapped)
        return key
    }

    private fun readStored(name: String): SecretKeyRead {
        val file = keyFile(name)
        if (!fileSystem.exists(file)) return SecretKeyRead.Missing

        val wrapped = fileSystem.read(file) { readByteArray() }
        return wrapping.unwrap(wrapped, wrappingKeyName = name)?.let {
            SecretKeyRead.Available(it)
        } ?: SecretKeyRead.Missing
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

    private companion object {
        const val KEY_FILE_SUFFIX = ".key"
        const val TEMPORARY_SUFFIX = ".tmp"
    }
}
