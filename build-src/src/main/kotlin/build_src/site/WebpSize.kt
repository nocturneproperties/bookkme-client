package build_src.site

import java.io.File

data class ScreenshotSize(
    val width: Int,
    val height: Int,
)

object WebpSize {
    fun read(file: File): ScreenshotSize {
        val header = file.inputStream().use { it.readNBytes(HEADER_BYTES) }
        require(isWebp(header)) { "${file.path} is not a WebP image" }
        val chunk = header.ascii(CHUNK_OFFSET, 4)
        require(header.size >= CHUNK_HEADER_BYTES.getOrElse(chunk) { Int.MAX_VALUE }) {
            "${file.path} has no readable WebP size"
        }
        return when (chunk) {
            "VP8X" -> extendedSize(header)
            "VP8 " -> lossySize(header)
            else -> losslessSize(header)
        }
    }

    private fun isWebp(header: ByteArray): Boolean {
        return header.size >= CHUNK_OFFSET + 4 && header.ascii(0, 4) == "RIFF" &&
            header.ascii(8, 4) == "WEBP"
    }

    private fun extendedSize(header: ByteArray): ScreenshotSize {
        return ScreenshotSize(header.littleEndian(24, 3) + 1, header.littleEndian(27, 3) + 1)
    }

    private fun lossySize(header: ByteArray): ScreenshotSize {
        return ScreenshotSize(
            header.littleEndian(26, 2) and DIMENSION_MASK,
            header.littleEndian(28, 2) and DIMENSION_MASK,
        )
    }

    private fun losslessSize(header: ByteArray): ScreenshotSize {
        val bits = header.littleEndian(21, 4)
        return ScreenshotSize((bits and DIMENSION_MASK) + 1, ((bits shr 14) and DIMENSION_MASK) + 1)
    }

    private fun ByteArray.ascii(offset: Int, length: Int): String {
        return String(this, offset, length, Charsets.US_ASCII)
    }

    private fun ByteArray.littleEndian(offset: Int, length: Int): Int {
        return (0 until length).sumOf { (this[offset + it].toInt() and 0xff) shl (8 * it) }
    }

    private const val HEADER_BYTES = 30
    private const val CHUNK_OFFSET = 12
    private const val DIMENSION_MASK = 0x3fff
    private val CHUNK_HEADER_BYTES = mapOf("VP8X" to 30, "VP8 " to 30, "VP8L" to 25)
}
