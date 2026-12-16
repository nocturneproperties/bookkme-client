package library.encryption.api

interface SecretKeyStore {
    fun read(name: String): SecretKeyRead

    @Throws(Exception::class)
    fun create(name: String, size: Int): ByteArray
}

sealed interface SecretKeyRead {
    class Available(
        val key: ByteArray,
    ) : SecretKeyRead

    data object Missing : SecretKeyRead

    class Unavailable(
        val cause: Throwable,
    ) : SecretKeyRead
}
