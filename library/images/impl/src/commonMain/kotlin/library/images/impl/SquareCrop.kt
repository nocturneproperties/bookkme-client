package library.images.impl

import library.images.api.ImageProcessor

internal data class SquareCrop(
    val left: Int,
    val top: Int,
    val side: Int,
    val targetSide: Int,
) {
    companion object {
        fun of(width: Int, height: Int, maxSide: Int): SquareCrop {
            if (width <= 0 || height <= 0) throw ImageProcessor.Error.Unreadable()

            val side = minOf(width, height)
            return SquareCrop(
                left = (width - side) / 2,
                top = (height - side) / 2,
                side = side,
                targetSide = minOf(side, maxSide),
            )
        }
    }
}
