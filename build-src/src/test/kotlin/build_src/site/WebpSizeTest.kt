package build_src.site

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class WebpSizeTest {
    @Test
    fun `reads the canvas size of an extended webp`() {
        val file = webp("VP8X", ByteArray(4) + littleEndian24(803) + littleEndian24(167))

        val size = WebpSize.read(file)

        assertEquals(ScreenshotSize(804, 168), size)
    }

    @Test
    fun `reads the frame size of a lossy webp`() {
        val frame =
            byteArrayOf(0, 0, 0, 0x9d.toByte(), 0x01, 0x2a) + littleEndian16(804) +
                littleEndian16(336)
        val file = webp("VP8 ", frame)

        val size = WebpSize.read(file)

        assertEquals(ScreenshotSize(804, 336), size)
    }

    @Test
    fun `reads the image size of a lossless webp`() {
        val bits = (516 - 1) or ((392 - 1) shl 14)
        val file = webp("VP8L", byteArrayOf(0x2f) + littleEndian32(bits))

        val size = WebpSize.read(file)

        assertEquals(ScreenshotSize(516, 392), size)
    }

    @Test
    fun `fails on a file that is not a webp`() {
        val file = createTempDirectory("webp").toFile().resolve("image.webp")
        file.writeBytes("not an image at all, just text".toByteArray())

        assertFailsWith<IllegalArgumentException> { WebpSize.read(file) }
    }

    private fun webp(chunk: String, payload: ByteArray): java.io.File {
        val body = chunk.toByteArray() + littleEndian32(payload.size) + payload
        val bytes =
            "RIFF".toByteArray() + littleEndian32(body.size + 4) + "WEBP".toByteArray() + body
        val file = createTempDirectory("webp").toFile().resolve("image.webp")
        file.writeBytes(bytes)
        return file
    }

    private fun littleEndian16(value: Int): ByteArray {
        return byteArrayOf(value.toByte(), (value shr 8).toByte())
    }

    private fun littleEndian24(value: Int): ByteArray {
        return littleEndian16(value) + byteArrayOf((value shr 16).toByte())
    }

    private fun littleEndian32(value: Int): ByteArray {
        return littleEndian24(value) + byteArrayOf((value shr 24).toByte())
    }
}
