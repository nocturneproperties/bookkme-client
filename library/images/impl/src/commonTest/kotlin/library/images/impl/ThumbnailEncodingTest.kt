package library.images.impl

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse

class ThumbnailEncodingTest {

    @Test
    fun `keeps the lossless image when it fits the size limit`() = runUnitTest {
        given()
        var isLossyEncoded = false

        whenn()
        val encoded = ThumbnailEncoding.within(
            maxBytes = 3,
            lossless = { byteArrayOf(1, 2, 3) },
            lossy = {
                isLossyEncoded = true
                byteArrayOf(9)
            },
        )

        then()
        assertContentEquals(byteArrayOf(1, 2, 3), encoded)
        assertFalse(isLossyEncoded)
    }

    @Test
    fun `falls back to the lossy image when the lossless one is over the size limit`() =
        runUnitTest {
            given()
            val lossless = byteArrayOf(1, 2, 3, 4)

            whenn()
            val encoded = ThumbnailEncoding.within(
                maxBytes = 3,
                lossless = { lossless },
                lossy = { byteArrayOf(9) },
            )

            then()
            assertContentEquals(byteArrayOf(9), encoded)
        }
}
