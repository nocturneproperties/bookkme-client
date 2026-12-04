package me.bookk.feature.business.presentation.screen.hours

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.uistate.AndroidAppBarState
import me.bookk.designsystem.uistate.AndroidButtonState
import me.bookk.designsystem.uistate.AndroidNavigationState
import me.bookk.designsystem.uistate.AndroidNotificationState
import me.bookk.designsystem.uistate.schedule.AndroidScheduleState

internal class AndroidWorkHoursState : WorkHoursState {
    override val appBar = AndroidAppBarState()
    override var note: StringDesc by mutableStateOf("".desc())
    override val schedule = AndroidScheduleState()
    override val save = AndroidButtonState()
    override val notifications = AndroidNotificationState()
    override val navigation = AndroidNavigationState<WorkHoursDestinations>()
}
