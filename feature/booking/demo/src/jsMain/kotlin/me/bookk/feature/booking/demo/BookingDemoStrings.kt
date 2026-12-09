package me.bookk.feature.booking.demo

import dev.icerock.moko.resources.provider.RemoteJsStringLoader
import me.bookk.android.feature.booking.resources.BookingRes

fun bookingDemoStringsLoader(): RemoteJsStringLoader {
    return BookingRes.stringsLoader
}
