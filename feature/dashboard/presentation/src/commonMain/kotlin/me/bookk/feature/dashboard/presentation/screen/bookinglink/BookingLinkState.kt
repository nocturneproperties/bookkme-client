package me.bookk.feature.dashboard.presentation.screen.bookinglink

import dev.icerock.moko.resources.desc.StringDesc

interface BookingLinkState {
    var phase: BookingLinkPhase
    var linkName: StringDesc?
    var telegramUrl: String
}

enum class BookingLinkPhase {
    LOADING,
    READY,
    NOT_FOUND,
}
