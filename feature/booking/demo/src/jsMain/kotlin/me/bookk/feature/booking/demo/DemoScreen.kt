package me.bookk.feature.booking.demo

import me.bookk.feature.booking.domain.api.entity.SentBookingRequest

internal sealed interface DemoScreen {
    data object Services : DemoScreen

    data object Specialist : DemoScreen

    data object DateTime : DemoScreen

    data object Review : DemoScreen

    data class Sent(
        val request: SentBookingRequest,
    ) : DemoScreen
}
