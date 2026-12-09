package me.bookk.feature.dashboard.presentation.screen.bookinglink

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc

internal class WebBookingLinkState : BookingLinkState {
    override var phase: BookingLinkPhase by mutableStateOf(BookingLinkPhase.LOADING)
    override var linkName: StringDesc? by mutableStateOf(null)
    override var telegramUrl: String by mutableStateOf("")
}
