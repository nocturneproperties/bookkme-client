package library.cache.impl.preferences.encrypted

import library.encryption.api.AuthenticatedCipher
import library.encryption.api.SecretKeyRead
import library.encryption.api.SecretKeyStore

internal class FakeSecretKeyStore(
    var stored: SecretKeyRead = SecretKeyRead.Missing,
) : SecretKeyStore {

    val readNames = mutableListOf<String>()
    val created = mutableListOf<Pair<String, Int>>()

    override fun read(name: String): SecretKeyRead {
        readNames += name
        return stored
    }

    override fun create(name: String, size: Int): ByteArray {
        created += name to size
        val key = ByteArray(size) { (it + CREATED_KEY_OFFSET).toByte() }
        stored = SecretKeyRead.Available(key)
        return key
    }

    companion object {
        const val CREATED_KEY_OFFSET = 100
    }
}

internal class FakeAuthenticatedCipher : AuthenticatedCipher {

    val sealedWith = mutableListOf<ByteArray>()

    override fun seal(key: ByteArray, plaintext: ByteArray, associatedData: ByteArray): ByteArray {
        sealedWith += key
        return key + associatedData + plaintext.masked()
    }

    override fun open(key: ByteArray, sealed: ByteArray, associatedData: ByteArray): ByteArray? {
        val header = key + associatedData
        if (!sealed.copyOf(header.size.coerceAtMost(sealed.size)).contentEquals(header)) return null

        return sealed.copyOfRange(header.size, sealed.size).masked()
    }
}

internal class FakePreferenceValueCipher : PreferenceValueCipher {

    var keyGeneration = 1
    var unavailable: Exception? = null

    override suspend fun seal(plaintext: ByteArray, associatedData: ByteArray): ByteArray {
        unavailable?.let { throw it }
        return header(associatedData) + plaintext.masked()
    }

    override suspend fun open(sealed: ByteArray, associatedData: ByteArray): ByteArray? {
        unavailable?.let { throw it }
        val header = header(associatedData)
        if (!sealed.copyOf(header.size.coerceAtMost(sealed.size)).contentEquals(header)) return null

        return sealed.copyOfRange(header.size, sealed.size).masked()
    }

    private fun header(associatedData: ByteArray): ByteArray {
        return byteArrayOf(keyGeneration.toByte()) + associatedData
    }
}

internal class FakeKeyUnavailableException : Exception("Keystore busy")

private fun ByteArray.masked(): ByteArray {
    return ByteArray(size) { (this[it].toInt() xor MASK).toByte() }
}

private const val MASK = 0x5A
