package library.images.impl

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import androidx.core.graphics.scale
import androidx.core.net.toUri
import kotlinx.coroutines.withContext
import library.images.api.ImageProcessor
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.coroutine.runSuspendCatching
import java.io.ByteArrayOutputStream

internal class AndroidImageProcessor(
    private val context: Context,
) : ImageProcessor {

    override suspend fun squareThumbnail(imageUri: String, maxSide: Int, maxBytes: Int): ByteArray {
        return withContext(DispatcherProvider.io) {
            val bitmap = decodeSampled(imageUri, maxSide)
            val crop = SquareCrop.of(bitmap.width, bitmap.height, maxSide)
            crop.applyTo(bitmap).encodeWithin(maxBytes)
        }
    }

    private fun decodeSampled(imageUri: String, maxSide: Int): Bitmap {
        return runSuspendCatching {
            val source = ImageDecoder.createSource(context.contentResolver, imageUri.toUri())
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val size = DecodeSize.of(info.size.width, info.size.height, maxSide)
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.setTargetSize(size.width, size.height)
            }
        }.getOrElse { throw ImageProcessor.Error.Unreadable() }
    }

    private fun SquareCrop.applyTo(bitmap: Bitmap): Bitmap {
        val square = Bitmap.createBitmap(bitmap, left, top, side, side)
        return square.scale(targetSide, targetSide)
    }

    private fun Bitmap.encodeWithin(maxBytes: Int): ByteArray {
        return ThumbnailEncoding.within(
            maxBytes = maxBytes,
            lossless = { encode(Bitmap.CompressFormat.PNG, PNG_QUALITY) },
            lossy = { encode(Bitmap.CompressFormat.JPEG, JPEG_QUALITY) },
        )
    }

    private fun Bitmap.encode(format: Bitmap.CompressFormat, quality: Int): ByteArray {
        return ByteArrayOutputStream().use { stream ->
            compress(format, quality, stream)
            stream.toByteArray()
        }
    }

    companion object {
        private const val PNG_QUALITY = 100
        private const val JPEG_QUALITY = 90
    }
}
