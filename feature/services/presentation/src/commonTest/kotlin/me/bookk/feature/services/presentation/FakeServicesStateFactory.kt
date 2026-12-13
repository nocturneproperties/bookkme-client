package me.bookk.feature.services.presentation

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
import me.bookk.designsystem.test.FakeSingleSelectFieldState
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.FakeViewState
import me.bookk.designsystem.uistate.simple.Action
import me.bookk.feature.services.presentation.group.ServiceGroupItem
import me.bookk.feature.services.presentation.group.list.ServiceGroupListDestination
import me.bookk.feature.services.presentation.group.list.ServiceGroupListState
import me.bookk.feature.services.presentation.service.ServiceEmployeeOption
import me.bookk.feature.services.presentation.service.ServiceGroupOption
import me.bookk.feature.services.presentation.service.add.AddServiceDestination
import me.bookk.feature.services.presentation.service.add.AddServiceState
import me.bookk.feature.services.presentation.service.edit.EditServiceDestination
import me.bookk.feature.services.presentation.service.edit.EditServiceState
import me.bookk.feature.services.presentation.service.list.ServiceListDestination
import me.bookk.feature.services.presentation.service.list.ServiceListState
import me.bookk.feature.services.presentation.service.select.SelectServicesDestination
import me.bookk.feature.services.presentation.service.select.SelectServicesSection
import me.bookk.feature.services.presentation.service.select.SelectServicesState

internal class FakeServicesStateFactory : ServicesStateFactory {
    override fun createServiceListState(): ServiceListState = FakeServiceListState()
    override fun createServiceState(): AddServiceState = FakeAddServiceState()
    override fun createServiceGroupListState(): ServiceGroupListState = FakeServiceGroupListState()
    override fun createEditServiceState(): EditServiceState = FakeEditServiceState()
    override fun createSelectServicesState(): SelectServicesState = FakeSelectServicesState()
}

internal class FakeServiceListState : ServiceListState {
    override val appBar = FakeAppBarState()
    override val searchField = FakeTextFieldState()
    override var groupsSection: Action = Action("".desc())
    override var groupsSummary: StringDesc? = null
    override val refreshState = FakeRefreshState()
    override val services = FakeListState<ServiceListState.ServiceGroupUI>()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<ServiceListDestination>()
}

internal class FakeAddServiceState :
    FakeViewState(),
    AddServiceState {
    override val appBar = FakeAppBarState()
    override val group = FakeSingleSelectFieldState<ServiceGroupOption>()
    override val name = FakeTextFieldState()
    override val duration = FakeTextFieldState()
    override val price = FakeTextFieldState()
    override val enabled = FakeBooleanState()
    override val employees = FakeQuantitySelectPickerState<ServiceEmployeeOption>()
    override val create = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AddServiceDestination>()
}

internal class FakeServiceGroupListState : ServiceGroupListState {
    override val appBar = FakeAppBarState()
    override val search = FakeTextFieldState()
    override val groups = FakeListState<ServiceGroupItem>()
    override val refreshState = FakeRefreshState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<ServiceGroupListDestination>()
}

internal class FakeEditServiceState : EditServiceState {
    override val appBar = FakeAppBarState()
    override val group = FakeSingleSelectFieldState<ServiceGroupOption>()
    override val name = FakeTextFieldState()
    override val duration = FakeTextFieldState()
    override val price = FakeTextFieldState()
    override val available = FakeBooleanState()
    override val employees = FakeQuantitySelectPickerState<ServiceEmployeeOption>()
    override val submit = FakeButtonState()
    override val deleteButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<EditServiceDestination>()
}

internal class FakeSelectServicesState : SelectServicesState {
    override val appBar = FakeAppBarState()
    override val searchField = FakeTextFieldState()
    override val refreshState = FakeRefreshState()
    override val sections = FakeListState<SelectServicesSection>()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<SelectServicesDestination>()
}
