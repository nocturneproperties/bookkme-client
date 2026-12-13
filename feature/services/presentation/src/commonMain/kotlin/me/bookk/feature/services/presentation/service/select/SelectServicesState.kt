package me.bookk.feature.services.presentation.service.select

import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.designsystem.uistate.TextFieldState

interface SelectServicesState {
    val appBar: AppBarState
    val searchField: TextFieldState
    val refreshState: RefreshState
    val sections: ListState<SelectServicesSection>

    val notifications: PresentationNotificationState
    val navigation: NavigationState<SelectServicesDestination>
}

class SelectServicesSection(
    val id: String,
    val name: String,
    val items: List<SelectableService>,
)

class SelectableService(
    val id: String,
    val title: String,
    val isSelected: Boolean,
    val onClick: () -> Unit,
)
