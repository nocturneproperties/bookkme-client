package me.bookk.designsystem.resources.image

import dev.icerock.moko.resources.desc.image.ImageDesc

class BytesImageDesc(
    val bytes: ByteArray,
) : ImageDesc {

    override fun equals(other: Any?): Boolean {
        return other is BytesImageDesc && bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        return bytes.contentHashCode()
    }
}
