package me.bookk.feature.dashboard.presentation.screen.clientbusinesses

import me.bookk.designsystem.uistate.WebAppBarState
import me.bookk.designsystem.uistate.WebListState
import me.bookk.designsystem.uistate.WebNavigationState
import me.bookk.designsystem.uistate.WebNotificationState
import me.bookk.feature.dashboard.presentation.screen.clienthome.SavedBusinessItem

internal class WebClientBusinessesState : ClientBusinessesState {
    override val appBar = WebAppBarState()
    override val businesses = WebListState<SavedBusinessItem>()
    override val notifications = WebNotificationState()
    override val navigation = WebNavigationState<ClientBusinessesDestinations>()
}
