package me.bookk.feature.services.presentation.group.list

import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.feature.services.presentation.group.ServiceGroupItem

interface ServiceGroupListState {
    val appBar: AppBarState
    val search: TextFieldState
    val groups: ListState<ServiceGroupItem>
    val refreshState: RefreshState
    val notifications: PresentationNotificationState
    val navigation: NavigationState<ServiceGroupListDestination>
}
