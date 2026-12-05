package me.bookk.feature.business.presentation.screen.hours

import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ButtonState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.schedule.ScheduleState

interface WorkHoursState {
    val appBar: AppBarState
    var note: StringDesc
    val schedule: ScheduleState
    val save: ButtonState
    val notifications: PresentationNotificationState
    val navigation: NavigationState<WorkHoursDestinations>
}
