package me.bookk.feature.clients.presentation.details

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidBooleanState
import me.bookk.designsystem.uistate.AndroidListState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidRefreshState
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.simple.Action
import me.bookk.designsystem.uistate.simple.InfoLine

internal class AndroidClientDetailsState : ClientDetailsState {
    override val appBar: AppBarState = AndroidAppBarState()
    override val infoSections: ListState<InfoLine> = AndroidListState()
    override var activity: List<Action> by mutableStateOf(emptyList())
    override val suspension: BooleanState = AndroidBooleanState()
    override val refresh = AndroidRefreshState()
    override val notifications: PresentationNotificationState = AndroidNotificationState()
    override val navigation: NavigationState<ClientDetailsDestination> = AndroidNavigationState()
}
