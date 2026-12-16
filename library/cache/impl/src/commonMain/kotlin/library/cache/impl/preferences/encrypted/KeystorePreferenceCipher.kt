package library.cache.impl.preferences.encrypted

import library.encryption.api.AuthenticatedCipher
import library.encryption.api.SecretKeyRead
import library.encryption.api.SecretKeyStore

internal class KeystorePreferenceCipher(
    private val keyStore: SecretKeyStore,
    private val cipher: AuthenticatedCipher,
) : PreferenceValueCipher {

    private val key by lazy { storedKey() ?: keyStore.create(KEY_NAME, KEY_SIZE) }

    override suspend fun seal(plaintext: ByteArray, associatedData: ByteArray): ByteArray {
        return cipher.seal(key, plaintext, associatedData)
    }

    override suspend fun open(sealed: ByteArray, associatedData: ByteArray): ByteArray? {
        return cipher.open(key, sealed, associatedData)
    }

    private fun storedKey(): ByteArray? {
        return when (val read = keyStore.read(KEY_NAME)) {
            is SecretKeyRead.Available -> read.key.takeIf { it.size == KEY_SIZE }
            SecretKeyRead.Missing -> null
            is SecretKeyRead.Unavailable -> throw PreferencesKeyUnavailableException(read.cause)
        }
    }

    private companion object {
        const val KEY_NAME = "preferences"
        const val KEY_SIZE = 32
    }
}

class PreferencesKeyUnavailableException(
    cause: Throwable,
) : Exception(cause)
