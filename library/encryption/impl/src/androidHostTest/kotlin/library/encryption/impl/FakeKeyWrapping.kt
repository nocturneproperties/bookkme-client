package library.encryption.impl

internal class FakeKeyWrapping : KeyWrapping {

    var isLost = false
    var unwrapFailure: Exception? = null
    var wrapFailure: Exception? = null

    override fun wrap(key: ByteArray, wrappingKeyName: String): ByteArray {
        wrapFailure?.let { throw it }
        return wrappingKeyName.encodeToByteArray() + key.reversedArray()
    }

    override fun unwrap(wrappedKey: ByteArray, wrappingKeyName: String): ByteArray? {
        unwrapFailure?.let { throw it }
        if (isLost) return null
        return wrappedKey.copyOfRange(wrappingKeyName.length, wrappedKey.size).reversedArray()
    }
}
