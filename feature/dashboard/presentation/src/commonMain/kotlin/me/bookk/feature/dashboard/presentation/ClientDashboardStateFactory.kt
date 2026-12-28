package me.bookk.feature.dashboard.presentation

import me.bookk.feature.dashboard.presentation.screen.bookinglink.BookingLinkState
import me.bookk.feature.dashboard.presentation.screen.clientbusinesses.ClientBusinessesState
import me.bookk.feature.dashboard.presentation.screen.clienthome.ClientHomeState

interface ClientDashboardStateFactory {
    fun createClientHomeState(): ClientHomeState

    fun createClientBusinessesState(): ClientBusinessesState

    fun createBookingLinkState(): BookingLinkState
}
