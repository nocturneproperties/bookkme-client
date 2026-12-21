package library.images.impl

internal object ThumbnailEncoding {
    fun within(maxBytes: Int, lossless: () -> ByteArray, lossy: () -> ByteArray): ByteArray {
        val encoded = lossless()
        if (encoded.size <= maxBytes) return encoded

        return lossy()
    }
}
