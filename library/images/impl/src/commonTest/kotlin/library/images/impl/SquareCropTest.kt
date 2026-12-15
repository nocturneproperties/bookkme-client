package library.images.impl

import library.images.api.ImageProcessor
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SquareCropTest {

    @Test
    fun `crops the centre square of a landscape image and scales it down`() = runUnitTest {
        given()
        val width = 4000
        val height = 3000

        whenn()
        val crop = SquareCrop.of(width, height, maxSide = 256)

        then()
        assertEquals(SquareCrop(left = 500, top = 0, side = 3000, targetSide = 256), crop)
    }

    @Test
    fun `crops the centre square of a portrait image`() = runUnitTest {
        given()
        val width = 1080
        val height = 1920

        whenn()
        val crop = SquareCrop.of(width, height, maxSide = 256)

        then()
        assertEquals(SquareCrop(left = 0, top = 420, side = 1080, targetSide = 256), crop)
    }

    @Test
    fun `keeps a square image at the maximum size as it is`() = runUnitTest {
        given()
        val side = 256

        whenn()
        val crop = SquareCrop.of(side, side, maxSide = 256)

        then()
        assertEquals(SquareCrop(left = 0, top = 0, side = 256, targetSide = 256), crop)
    }

    @Test
    fun `never scales a smaller image up`() = runUnitTest {
        given()
        val width = 200
        val height = 100

        whenn()
        val crop = SquareCrop.of(width, height, maxSide = 256)

        then()
        assertEquals(SquareCrop(left = 50, top = 0, side = 100, targetSide = 100), crop)
    }

    @Test
    fun `rounds an odd margin down`() = runUnitTest {
        given()
        val width = 5
        val height = 2

        whenn()
        val crop = SquareCrop.of(width, height, maxSide = 256)

        then()
        assertEquals(SquareCrop(left = 1, top = 0, side = 2, targetSide = 2), crop)
    }

    @Test
    fun `rejects an image without pixels`() = runUnitTest {
        given()
        val width = 0
        val height = 100

        whenn()
        val result = runCatching { SquareCrop.of(width, height, maxSide = 256) }

        then()
        assertFailsWith<ImageProcessor.Error.Unreadable> { result.getOrThrow() }
    }
}
