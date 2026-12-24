package library.images.impl

import library.images.api.ImageProcessor
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class DecodeSizeTest {

    @Test
    fun `decodes an 8k landscape photo with its short side at the maximum`() = runUnitTest {
        given()
        val width = 7680
        val height = 4320

        whenn()
        val size = DecodeSize.of(width, height, maxSide = 256)

        then()
        assertEquals(DecodeSize(width = 456, height = 256), size)
    }

    @Test
    fun `decodes a portrait photo with its short side at the maximum`() = runUnitTest {
        given()
        val width = 6000
        val height = 8000

        whenn()
        val size = DecodeSize.of(width, height, maxSide = 256)

        then()
        assertEquals(DecodeSize(width = 256, height = 342), size)
    }

    @Test
    fun `rounds the long side up so the square crop always fits`() = runUnitTest {
        given()
        val width = 1001
        val height = 1000

        whenn()
        val size = DecodeSize.of(width, height, maxSide = 256)

        then()
        assertEquals(DecodeSize(width = 257, height = 256), size)
    }

    @Test
    fun `keeps an image whose short side is below the maximum at full size`() = runUnitTest {
        given()
        val width = 200
        val height = 100

        whenn()
        val size = DecodeSize.of(width, height, maxSide = 256)

        then()
        assertEquals(DecodeSize(width = 200, height = 100), size)
    }

    @Test
    fun `rejects an image without pixels`() = runUnitTest {
        given()
        val width = 4000
        val height = 0

        whenn()
        val result = runCatching { DecodeSize.of(width, height, maxSide = 256) }

        then()
        assertFailsWith<ImageProcessor.Error.Unreadable> { result.getOrThrow() }
    }
}
