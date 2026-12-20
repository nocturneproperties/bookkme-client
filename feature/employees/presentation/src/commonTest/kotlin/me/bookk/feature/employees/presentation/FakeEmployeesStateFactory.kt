package me.bookk.feature.employees.presentation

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
import me.bookk.designsystem.test.FakeScheduleState
import me.bookk.designsystem.test.FakeSingleSelectFieldState
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.FakeViewState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.simple.BannerErrorState
import me.bookk.designsystem.uistate.simple.InfoLine
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing
import me.bookk.feature.employees.presentation.screen.edit.EditEmployeeDestinations
import me.bookk.feature.employees.presentation.screen.edit.EditEmployeeState
import me.bookk.feature.employees.presentation.screen.edit.EmployeeServicePresentation
import me.bookk.feature.employees.presentation.screen.edit.ResourcePermissionState
import me.bookk.feature.employees.presentation.screen.invite.InvitationItem
import me.bookk.feature.employees.presentation.screen.invite.InviteEmployeeDestinations
import me.bookk.feature.employees.presentation.screen.invite.InviteEmployeeState
import me.bookk.feature.employees.presentation.screen.list.EmployeeListDestinations
import me.bookk.feature.employees.presentation.screen.list.EmployeeListState
import me.bookk.feature.employees.presentation.screen.list.EmployeeSection
import kotlin.uuid.Uuid

internal class FakeEmployeesStateFactory : EmployeesStateFactory {
    override fun createEmployeeListState(): EmployeeListState = FakeEmployeeListState()
    override fun createInviteEmployeeState(): InviteEmployeeState = FakeInviteEmployeeState()
    override fun createEditEmployeeState(): EditEmployeeState = FakeEditEmployeeState()
    override fun createResourcePermissionState(): ResourcePermissionState =
        FakeResourcePermissionState()
}

internal class FakeEmployeeListState : EmployeeListState {
    override val appBar = FakeAppBarState()
    override val searchField = FakeTextFieldState()
    override val employeesList = FakeListState<EmployeeSection>()
    override val refreshState = FakeRefreshState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<EmployeeListDestinations>()
}

internal class FakeInviteEmployeeState : InviteEmployeeState {
    override val appBar = FakeAppBarState()
    override var descriptionText: StringDesc = "".desc()
    override val generateCodeButton = FakeButtonState()
    override var invitationsHeader: StringDesc = "".desc()
    override val invitationsList = FakeListState<InvitationItem>()
    override val refreshState = FakeRefreshState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<InviteEmployeeDestinations>()
}

internal class FakeEditEmployeeState : EditEmployeeState {
    override val appBar = FakeAppBarState()
    override val save = FakeButtonState()
    override val contacts = FakeListState<InfoLine>()
    override val labelField = FakeTextFieldState()
    override val services = FakeQuantitySelectPickerState<EmployeeServicePresentation>()
    override var onServicesPicked: (List<Uuid>) -> Unit = {}
    override val schedule = FakeScheduleState()
    override val scheduleFollowing =
        FakeSingleSelectFieldState<SimplePickerPresentation<ScheduleFollowing>>()
    override val suspension = FakeButtonState()
    override val permissions = FakeListState<ResourcePermissionState>()
    override var isPermissionsVisible: Boolean = false
    override var permissionsHint: StringDesc? = null
    override var isContentVisible: Boolean = false
    override val notifications = FakeNotificationState()
    override var bannerError: BannerErrorState? = null
    override val navigation = FakeNavigationState<EditEmployeeDestinations>()
}

internal class FakeResourcePermissionState :
    FakeViewState(),
    ResourcePermissionState {
    override var title: StringDesc = "".desc()
    override val canView = FakeBooleanState()
    override val canUpdate = FakeBooleanState()
    override val canDelete = FakeBooleanState()
}
