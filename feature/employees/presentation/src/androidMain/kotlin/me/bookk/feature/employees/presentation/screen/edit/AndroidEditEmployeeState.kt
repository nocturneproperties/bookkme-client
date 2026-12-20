package me.bookk.feature.employees.presentation.screen.edit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidBooleanState
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidListState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.AndroidQuantitySelectPickerState
import me.bookk.designsystem.uistate.AndroidSingleSelectFieldState
import me.bookk.designsystem.uistate.AndroidTextFieldState
import me.bookk.designsystem.uistate.AndroidViewState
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
import me.bookk.designsystem.uistate.schedule.AndroidScheduleState
import me.bookk.designsystem.uistate.schedule.ScheduleState
import me.bookk.designsystem.uistate.simple.BannerErrorState
import me.bookk.designsystem.uistate.simple.InfoLine
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing
import kotlin.uuid.Uuid

internal class AndroidEditEmployeeState : EditEmployeeState {
    override val appBar: AppBarState = AndroidAppBarState()
    override val save: ButtonState = AndroidButtonState()
    override val contacts: ListState<InfoLine> = AndroidListState()
    override val labelField: TextFieldState = AndroidTextFieldState()
    override val services: QuantitySelectPickerState<EmployeeServicePresentation> =
        AndroidQuantitySelectPickerState()
    override var onServicesPicked: (List<Uuid>) -> Unit = {}
    override val schedule: ScheduleState = AndroidScheduleState()
    override val scheduleFollowing:
        SingleSelectFieldState<SimplePickerPresentation<ScheduleFollowing>> =
        AndroidSingleSelectFieldState()
    override val suspension: ButtonState = AndroidButtonState(isVisible = false)
    override val permissions: ListState<ResourcePermissionState> = AndroidListState()
    override var isPermissionsVisible: Boolean by mutableStateOf(false)
    override var permissionsHint: StringDesc? by mutableStateOf(null)
    override var isContentVisible: Boolean by mutableStateOf(false)
    override val notifications: PresentationNotificationState = AndroidNotificationState()
    override var bannerError: BannerErrorState? by mutableStateOf(null)
    override val navigation: NavigationState<EditEmployeeDestinations> = AndroidNavigationState()
}

internal class AndroidResourcePermissionState :
    AndroidViewState(),
    ResourcePermissionState {
    override var title: StringDesc by mutableStateOf("".desc())
    override val canView: BooleanState = AndroidBooleanState()
    override val canUpdate: BooleanState = AndroidBooleanState()
    override val canDelete: BooleanState = AndroidBooleanState()
}
