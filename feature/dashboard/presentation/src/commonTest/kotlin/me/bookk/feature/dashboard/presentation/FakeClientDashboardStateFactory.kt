package me.bookk.feature.dashboard.presentation

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.test.FakeAppBarState
import me.bookk.designsystem.test.FakeButtonState
import me.bookk.designsystem.test.FakeListState
import me.bookk.designsystem.test.FakeNavigationState
import me.bookk.designsystem.test.FakeNotificationState
import me.bookk.feature.dashboard.presentation.screen.bookinglink.BookingLinkPhase
import me.bookk.feature.dashboard.presentation.screen.bookinglink.BookingLinkState
import me.bookk.feature.dashboard.presentation.screen.clientbusinesses.ClientBusinessesDestinations
import me.bookk.feature.dashboard.presentation.screen.clientbusinesses.ClientBusinessesState
import me.bookk.feature.dashboard.presentation.screen.clienthome.ClientHomeDestinations
import me.bookk.feature.dashboard.presentation.screen.clienthome.ClientHomeState
import me.bookk.feature.dashboard.presentation.screen.clienthome.SavedBusinessItem
import me.bookk.feature.dashboard.presentation.screen.clienthome.UpcomingBookingItem

class FakeClientDashboardStateFactory : ClientDashboardStateFactory {
    override fun createClientHomeState(): ClientHomeState {
        return FakeClientHomeState()
    }

    override fun createClientBusinessesState(): ClientBusinessesState {
        return FakeClientBusinessesState()
    }

    override fun createBookingLinkState(): BookingLinkState {
        return FakeBookingLinkState()
    }
}

class FakeBookingLinkState : BookingLinkState {
    override var phase = BookingLinkPhase.READY
    override var linkName: StringDesc? = null
    override var telegramUrl = ""
}

class FakeClientHomeState : ClientHomeState {
    override var profileInitials: String? = null
    override var profilePhotoUrl: String? = null
    override val settingsButton = FakeButtonState()
    override val allBookingsButton = FakeButtonState()
    override val allBusinessesButton = FakeButtonState()
    override val upcoming = FakeListState<UpcomingBookingItem>()
    override val businesses = FakeListState<SavedBusinessItem>()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<ClientHomeDestinations>()
}

class FakeClientBusinessesState : ClientBusinessesState {
    override val appBar = FakeAppBarState()
    override val businesses = FakeListState<SavedBusinessItem>()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<ClientBusinessesDestinations>()
}
