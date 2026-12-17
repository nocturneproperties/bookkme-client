package me.bookk.feature.booking.presentation.screen

import dev.icerock.moko.resources.format
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.booking.resources.BookingRes
import me.bookk.designsystem.uistate.simple.EmptyState

internal fun onlineBookingPausedState(businessName: String): EmptyState {
    return EmptyState(
        image = DesignSystem.images.empty,
        label = BookingRes.strings.booking_online_booking_paused.format(businessName),
    )
}
