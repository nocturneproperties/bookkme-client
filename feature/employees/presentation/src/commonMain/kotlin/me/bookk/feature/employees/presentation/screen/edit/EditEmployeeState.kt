package me.bookk.feature.employees.presentation.screen.edit

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.BooleanState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.QuantitySelectPickerState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.ViewState
import me.bookk.designsystem.uistate.schedule.ScheduleState
import me.bookk.designsystem.uistate.simple.BannerErrorState
import me.bookk.designsystem.uistate.simple.InfoLine
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing
import kotlin.uuid.Uuid

interface EditEmployeeState {
    val appBar: AppBarState
    val save: ButtonState
    val contacts: ListState<InfoLine>
    val labelField: TextFieldState
    val services: QuantitySelectPickerState<EmployeeServicePresentation>
    var onServicesPicked: (List<Uuid>) -> Unit
    val schedule: ScheduleState
    val scheduleFollowing: SingleSelectFieldState<SimplePickerPresentation<ScheduleFollowing>>
    val suspension: ButtonState
    val permissions: ListState<ResourcePermissionState>
    var isPermissionsVisible: Boolean
    var permissionsHint: StringDesc?
    var isContentVisible: Boolean

    val notifications: PresentationNotificationState

    var bannerError: BannerErrorState?
    val navigation: NavigationState<EditEmployeeDestinations>
}

interface ResourcePermissionState : ViewState {
    var title: StringDesc
    val canView: BooleanState
    val canUpdate: BooleanState
    val canDelete: BooleanState
}
