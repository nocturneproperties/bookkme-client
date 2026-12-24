package library.images.impl

import cnames.structs.__CFDictionary
import cnames.structs.__CFURL
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.useContents
import kotlinx.coroutines.withContext
import library.images.api.ImageProcessor
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.toByteArray
import platform.CoreFoundation.CFRelease
import platform.CoreFoundation.CFRetain
import platform.CoreFoundation.CFStringRef
import platform.CoreGraphics.CGImageRelease
import platform.CoreGraphics.CGRectMake
import platform.CoreGraphics.CGSizeMake
import platform.Foundation.CFBridgingRelease
import platform.Foundation.CFBridgingRetain
import platform.Foundation.NSData
import platform.Foundation.NSMutableDictionary
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.Foundation.setValue
import platform.ImageIO.CGImageSourceCopyPropertiesAtIndex
import platform.ImageIO.CGImageSourceCreateThumbnailAtIndex
import platform.ImageIO.CGImageSourceCreateWithURL
import platform.ImageIO.CGImageSourceRef
import platform.ImageIO.kCGImagePropertyPixelHeight
import platform.ImageIO.kCGImagePropertyPixelWidth
import platform.ImageIO.kCGImageSourceCreateThumbnailFromImageAlways
import platform.ImageIO.kCGImageSourceCreateThumbnailWithTransform
import platform.ImageIO.kCGImageSourceShouldCacheImmediately
import platform.ImageIO.kCGImageSourceThumbnailMaxPixelSize
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIGraphicsImageRendererFormat
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePNGRepresentation

@OptIn(ExperimentalForeignApi::class)
internal class IosImageProcessor : ImageProcessor {

    override suspend fun squareThumbnail(imageUri: String, maxSide: Int, maxBytes: Int): ByteArray {
        return withContext(DispatcherProvider.io) {
            val image = decodeSampled(imageUri, maxSide)
            val size = image.pixelSize()
            val crop = SquareCrop.of(size.first, size.second, maxSide)
            crop.render(image, size).encodeWithin(maxBytes)
        }
    }

    private fun decodeSampled(imageUri: String, maxSide: Int): UIImage {
        val source = openSource(imageUri) ?: throw ImageProcessor.Error.Unreadable()
        try {
            return thumbnail(source, maxSide)
        } finally {
            CFRelease(source)
        }
    }

    private fun openSource(imageUri: String): CGImageSourceRef? {
        val url = NSURL.URLWithString(imageUri) ?: return null
        val cfUrl = CFBridgingRetain(url)?.reinterpret<__CFURL>()
        val source = CGImageSourceCreateWithURL(cfUrl, null)
        CFRelease(cfUrl)
        return source
    }

    private fun thumbnail(source: CGImageSourceRef, maxSide: Int): UIImage {
        val size = source.pixelSize()
        val decodeSize = DecodeSize.of(size.first, size.second, maxSide)
        val options = CFBridgingRetain(thumbnailOptions(maxOf(decodeSize.width, decodeSize.height)))
            ?.reinterpret<__CFDictionary>()
        val cgImage = CGImageSourceCreateThumbnailAtIndex(source, 0u, options)
        CFRelease(options)
        if (cgImage == null) throw ImageProcessor.Error.Unreadable()

        try {
            return UIImage.imageWithCGImage(cgImage)
        } finally {
            CGImageRelease(cgImage)
        }
    }

    private fun CGImageSourceRef.pixelSize(): Pair<Int, Int> {
        val properties = CFBridgingRelease(CGImageSourceCopyPropertiesAtIndex(this, 0u, null))
            as? Map<*, *>
            ?: throw ImageProcessor.Error.Unreadable()
        val width = properties[kCGImagePropertyPixelWidth.name()].toIntOrNull()
        val height = properties[kCGImagePropertyPixelHeight.name()].toIntOrNull()
        if (width == null || height == null) throw ImageProcessor.Error.Unreadable()

        return width to height
    }

    private fun Any?.toIntOrNull(): Int? {
        return when (this) {
            is Number -> toInt()
            is NSNumber -> intValue
            else -> null
        }
    }

    private fun thumbnailOptions(maxPixelSize: Int): NSMutableDictionary {
        return NSMutableDictionary().apply {
            setValue(true, forKey = kCGImageSourceCreateThumbnailFromImageAlways.name())
            setValue(true, forKey = kCGImageSourceCreateThumbnailWithTransform.name())
            setValue(true, forKey = kCGImageSourceShouldCacheImmediately.name())
            setValue(maxPixelSize, forKey = kCGImageSourceThumbnailMaxPixelSize.name())
        }
    }

    private fun CFStringRef?.name(): String {
        return CFBridgingRelease(CFRetain(this)) as String
    }

    private fun UIImage.pixelSize(): Pair<Int, Int> {
        return size.useContents { (width * scale).toInt() to (height * scale).toInt() }
    }

    private fun UIImage.encodeWithin(maxBytes: Int): ByteArray {
        return ThumbnailEncoding.within(
            maxBytes = maxBytes,
            lossless = { UIImagePNGRepresentation(this).encoded() },
            lossy = { UIImageJPEGRepresentation(this, JPEG_QUALITY).encoded() },
        )
    }

    private fun NSData?.encoded(): ByteArray {
        return this?.toByteArray() ?: throw ImageProcessor.Error.Unreadable()
    }

    private fun SquareCrop.render(source: UIImage, size: Pair<Int, Int>): UIImage {
        val factor = targetSide.toDouble() / side
        val format = UIGraphicsImageRendererFormat.preferredFormat().apply { scale = 1.0 }
        val canvas = CGSizeMake(targetSide.toDouble(), targetSide.toDouble())
        return UIGraphicsImageRenderer(size = canvas, format = format).imageWithActions {
            source.drawInRect(
                CGRectMake(
                    -left * factor,
                    -top * factor,
                    size.first * factor,
                    size.second * factor,
                ),
            )
        }
    }

    companion object {
        private const val JPEG_QUALITY = 0.9
    }
}
