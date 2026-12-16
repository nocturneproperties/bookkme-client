package library.encryption.impl

internal interface KeyWrapping {
    fun wrap(key: ByteArray, wrappingKeyName: String): ByteArray

    fun unwrap(wrappedKey: ByteArray, wrappingKeyName: String): ByteArray?
}
