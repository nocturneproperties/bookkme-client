package me.bookk.feature.dashboard.presentation.factory

import me.bookk.feature.dashboard.presentation.ClientDashboardStateFactory
import me.bookk.feature.dashboard.presentation.screen.bookinglink.BookingLinkState
import me.bookk.feature.dashboard.presentation.screen.bookinglink.WebBookingLinkState
import me.bookk.feature.dashboard.presentation.screen.clienthome.ClientHomeState
import me.bookk.feature.dashboard.presentation.screen.clienthome.WebClientHomeState

internal class WebClientDashboardStateFactory : ClientDashboardStateFactory {
    override fun createClientHomeState(): ClientHomeState {
        return WebClientHomeState()
    }

    override fun createBookingLinkState(): BookingLinkState {
        return WebBookingLinkState()
    }
}
