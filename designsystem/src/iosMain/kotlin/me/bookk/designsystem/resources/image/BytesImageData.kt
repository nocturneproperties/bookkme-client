package me.bookk.designsystem.resources.image

import me.bookk.core.toNSData
import platform.Foundation.NSData

fun BytesImageDesc.toNSData(): NSData {
    return bytes.toNSData()
}
