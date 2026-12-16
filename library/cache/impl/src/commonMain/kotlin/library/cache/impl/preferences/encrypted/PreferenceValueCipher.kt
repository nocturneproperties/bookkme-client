package library.cache.impl.preferences.encrypted

internal interface PreferenceValueCipher {
    suspend fun seal(plaintext: ByteArray, associatedData: ByteArray): ByteArray

    suspend fun open(sealed: ByteArray, associatedData: ByteArray): ByteArray?
}
