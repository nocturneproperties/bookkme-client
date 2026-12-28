package me.bookk.feature.dashboard.presentation.screen.clientbusinesses

import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.feature.dashboard.presentation.screen.clienthome.SavedBusinessItem

interface ClientBusinessesState {
    val appBar: AppBarState
    val businesses: ListState<SavedBusinessItem>
    val notifications: PresentationNotificationState
    val navigation: NavigationState<ClientBusinessesDestinations>
}
