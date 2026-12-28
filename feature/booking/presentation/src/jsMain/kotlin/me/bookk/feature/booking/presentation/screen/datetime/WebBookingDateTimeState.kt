package me.bookk.feature.booking.presentation.screen.datetime

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import me.bookk.designsystem.uistate.WebAppBarState
import me.bookk.designsystem.uistate.WebButtonState
import me.bookk.designsystem.uistate.WebDatePickerState
import me.bookk.designsystem.uistate.WebListState
import me.bookk.designsystem.uistate.WebNavigationState
import me.bookk.designsystem.uistate.WebNotificationState
import me.bookk.designsystem.uistate.WeekPages
import me.bookk.feature.booking.presentation.screen.BookingTotal

internal class WebBookingDateTimeState : BookingDateTimeState {
    override val appBar = WebAppBarState()
    override var businessName: StringDesc? by mutableStateOf(null)
    override var specialistName: StringDesc? by mutableStateOf(null)
    override var monthTitle: StringDesc? by mutableStateOf(null)
    override val pickDateButton = WebButtonState()
    override val datePicker = WebDatePickerState()
    override var weeks: WeekPages<BookingDayItem> by mutableStateOf(WeekPages.empty())
    override var onPreviousWeek: () -> Unit = {}
    override var onNextWeek: () -> Unit = {}
    override var minNotice: StringDesc? by mutableStateOf(null)
    override val slots = WebListState<SlotGroupItem>()
    override var total: BookingTotal? by mutableStateOf(null)
    override val continueButton = WebButtonState()
    override val notifications = WebNotificationState()
    override val navigation = WebNavigationState<BookingDateTimeDestinations>()
}
