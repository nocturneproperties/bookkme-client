package me.bookk.feature.clients.presentation

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.test.FakeAppBarState
import me.bookk.designsystem.test.FakeBooleanState
import me.bookk.designsystem.test.FakeButtonState
import me.bookk.designsystem.test.FakeListState
import me.bookk.designsystem.test.FakeNavigationState
import me.bookk.designsystem.test.FakeNotificationState
import me.bookk.designsystem.test.FakeQuantitySelectPickerState
import me.bookk.designsystem.test.FakeRefreshState
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.simple.Action
import me.bookk.designsystem.uistate.simple.InfoLine
import me.bookk.feature.clients.domain.api.entity.ClientImportEntry
import me.bookk.feature.clients.presentation.create.CreateClientDestination
import me.bookk.feature.clients.presentation.create.CreateClientState
import me.bookk.feature.clients.presentation.details.ClientDetailsDestination
import me.bookk.feature.clients.presentation.details.ClientDetailsState
import me.bookk.feature.clients.presentation.edit.EditClientDestination
import me.bookk.feature.clients.presentation.edit.EditClientState
import me.bookk.feature.clients.presentation.list.ClientListItem
import me.bookk.feature.clients.presentation.list.ClientsListDestination
import me.bookk.feature.clients.presentation.list.ClientsListState
import me.bookk.feature.clients.presentation.select.SelectClientDestination
import me.bookk.feature.clients.presentation.select.SelectClientState

internal class FakeClientsStateFactory : ClientsStateFactory {
    override fun createClientsListState(): ClientsListState = FakeClientsListState()
    override fun createClientState(): CreateClientState = FakeCreateClientState()
    override fun createClientDetailsState(): ClientDetailsState = FakeClientDetailsState()
    override fun createEditClientState(): EditClientState = FakeEditClientState()
    override fun createSelectClientState(): SelectClientState = FakeSelectClientState()
}

internal class FakeClientsListState : ClientsListState {
    override val appBar = FakeAppBarState()
    override val searchField = FakeTextFieldState()
    override val clientsList = FakeListState<ClientListItem>()
    override val refreshState = FakeRefreshState()
    override val contactsPicker =
        FakeQuantitySelectPickerState<SimplePickerPresentation<ClientImportEntry>>()
    override var isContactsPickerVisible: Boolean = false
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<ClientsListDestination>()
}

internal class FakeCreateClientState : CreateClientState {
    override val appBar = FakeAppBarState()
    override val name = FakeTextFieldState()
    override val lastName = FakeTextFieldState()
    override val phone = FakeTextFieldState()
    override val email = FakeTextFieldState()
    override var contactFooter: StringDesc = "".desc()
    override val telegram = FakeTextFieldState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<CreateClientDestination>()
}

internal class FakeClientDetailsState : ClientDetailsState {
    override val appBar = FakeAppBarState()
    override val infoSections = FakeListState<InfoLine>()
    override var activity: List<Action> = emptyList()
    override val suspension = FakeBooleanState()
    override val refresh = FakeRefreshState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<ClientDetailsDestination>()
}

internal class FakeEditClientState : EditClientState {
    override val appBar = FakeAppBarState()
    override var isAttachedInfoVisible: Boolean = false
    override var attachedInfoText: StringDesc = "".desc()
    override val name = FakeTextFieldState()
    override val lastName = FakeTextFieldState()
    override val phone = FakeTextFieldState()
    override val email = FakeTextFieldState()
    override var contactFooter: StringDesc? = null
    override var isTelegramVisible: Boolean = false
    override val telegram = FakeTextFieldState()
    override val description = FakeTextFieldState()
    override val deleteButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<EditClientDestination>()
}

internal class FakeSelectClientState : SelectClientState {
    override val appBar = FakeAppBarState()
    override val searchField = FakeTextFieldState()
    override val clients = FakeListState<ClientListItem>()
    override val refreshState = FakeRefreshState()
    override val addClientButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<SelectClientDestination>()
}
