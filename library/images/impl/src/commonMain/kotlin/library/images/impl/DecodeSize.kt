package library.images.impl

import library.images.api.ImageProcessor

internal data class DecodeSize(
    val width: Int,
    val height: Int,
) {
    companion object {
        fun of(width: Int, height: Int, maxSide: Int): DecodeSize {
            if (width <= 0 || height <= 0) throw ImageProcessor.Error.Unreadable()

            val shortSide = minOf(width, height)
            if (shortSide <= maxSide) return DecodeSize(width, height)

            return DecodeSize(
                width = scaledUp(width, maxSide, shortSide),
                height = scaledUp(height, maxSide, shortSide),
            )
        }

        private fun scaledUp(side: Int, maxSide: Int, shortSide: Int): Int {
            return ((side.toLong() * maxSide + shortSide - 1) / shortSide).toInt()
        }
    }
}
