package me.bookk.feature.booking.presentation.screen

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.booking.resources.BookingRes

data class DemoBusinessNotice(
    val title: StringDesc,
    val text: StringDesc,
)

internal fun demoBusinessNotice(isDemo: Boolean): DemoBusinessNotice? {
    if (!isDemo) return null

    return DemoBusinessNotice(
        title = BookingRes.strings.booking_demo_business_title.desc(),
        text = BookingRes.strings.booking_demo_business_text.desc(),
    )
}
