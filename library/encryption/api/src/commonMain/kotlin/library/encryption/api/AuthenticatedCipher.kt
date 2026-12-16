package library.encryption.api

interface AuthenticatedCipher {
    @Throws(Exception::class)
    fun seal(key: ByteArray, plaintext: ByteArray, associatedData: ByteArray): ByteArray

    fun open(key: ByteArray, sealed: ByteArray, associatedData: ByteArray): ByteArray?
}
