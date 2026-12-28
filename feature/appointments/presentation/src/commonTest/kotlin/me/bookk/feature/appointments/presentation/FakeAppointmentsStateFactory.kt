package me.bookk.feature.appointments.presentation

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.test.FakeAppBarState
import me.bookk.designsystem.test.FakeBooleanState
import me.bookk.designsystem.test.FakeButtonState
import me.bookk.designsystem.test.FakeDatePickerFieldState
import me.bookk.designsystem.test.FakeDatePickerState
import me.bookk.designsystem.test.FakeDateRangePickerState
import me.bookk.designsystem.test.FakeDateTimePickerState
import me.bookk.designsystem.test.FakeFilterChipState
import me.bookk.designsystem.test.FakeListState
import me.bookk.designsystem.test.FakeMultiSelectPickerState
import me.bookk.designsystem.test.FakeNavigationState
import me.bookk.designsystem.test.FakeNotificationState
import me.bookk.designsystem.test.FakeQuantitySelectPickerState
import me.bookk.designsystem.test.FakeRefreshState
import me.bookk.designsystem.test.FakeSingleSelectFieldState
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.FakeTimePickerFieldState
import me.bookk.designsystem.test.FakeViewState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.WeekPages
import me.bookk.designsystem.uistate.simple.BannerErrorState
import me.bookk.designsystem.uistate.simple.InfoLine
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import me.bookk.feature.appointments.presentation.screen.create.AppointmentCreateDestination
import me.bookk.feature.appointments.presentation.screen.create.AppointmentCreateState
import me.bookk.feature.appointments.presentation.screen.create.ServicePickerPresentation
import me.bookk.feature.appointments.presentation.screen.details.AppointmentCompletionState
import me.bookk.feature.appointments.presentation.screen.details.AppointmentDetailsDestination
import me.bookk.feature.appointments.presentation.screen.details.AppointmentDetailsState
import me.bookk.feature.appointments.presentation.screen.details.PriceAdjustmentSectionState
import me.bookk.feature.appointments.presentation.screen.details.UIAppointmentStatus
import me.bookk.feature.appointments.presentation.screen.edit.AppointmentEditDestination
import me.bookk.feature.appointments.presentation.screen.edit.AppointmentEditState
import me.bookk.feature.appointments.presentation.screen.edit.EmployeePickerPresentation
import me.bookk.feature.appointments.presentation.screen.history.AppointmentHistoryDestinations
import me.bookk.feature.appointments.presentation.screen.history.AppointmentHistoryItemState
import me.bookk.feature.appointments.presentation.screen.history.AppointmentHistoryState
import me.bookk.feature.appointments.presentation.screen.history.ClientFilterState
import me.bookk.feature.appointments.presentation.screen.history.EmployeeFilterState
import me.bookk.feature.appointments.presentation.screen.history.HistoryPeriod
import me.bookk.feature.appointments.presentation.screen.history.PeriodFilterState
import me.bookk.feature.appointments.presentation.screen.history.StatusFilterState
import me.bookk.feature.appointments.presentation.screen.list.AppointmentItemState
import me.bookk.feature.appointments.presentation.screen.list.AppointmentListDestinations
import me.bookk.feature.appointments.presentation.screen.list.AppointmentListState
import me.bookk.feature.appointments.presentation.screen.list.DateInfo
import me.bookk.feature.appointments.presentation.screen.request.AppointmentRequestDestinations
import me.bookk.feature.appointments.presentation.screen.request.AppointmentRequestItemState
import me.bookk.feature.appointments.presentation.screen.request.AppointmentRequestState
import me.bookk.feature.appointments.presentation.screen.request.BlockedTimePresentation
import me.bookk.feature.appointments.presentation.screen.request.edit.AppointmentRequestEditDestination
import me.bookk.feature.appointments.presentation.screen.request.edit.AppointmentRequestEditState
import me.bookk.feature.appointments.presentation.screen.request.edit.BlockedTimeNoticePresentation
import me.bookk.feature.appointments.presentation.screen.settings.AppointmentSettingsDestination
import me.bookk.feature.appointments.presentation.screen.settings.AppointmentSettingsState
import me.bookk.feature.appointments.presentation.screen.settings.BookingLimitPresentation
import me.bookk.feature.appointments.presentation.screen.settings.MinNoticePresentation
import kotlin.uuid.Uuid

internal class FakeAppointmentsStateFactory : AppointmentsStateFactory {
    override fun createAppointmentListState(): AppointmentListState = FakeAppointmentListState()
    override fun createAppointmentCreateState(): AppointmentCreateState =
        FakeAppointmentCreateState()
    override fun createAppointmentDetailsState(): AppointmentDetailsState =
        FakeAppointmentDetailsState()
    override fun createAppointmentEditState(): AppointmentEditState = FakeAppointmentEditState()
    override fun createAppointmentSettingsState(): AppointmentSettingsState =
        FakeAppointmentSettingsState()
    override fun createAppointmentHistoryState(): AppointmentHistoryState =
        FakeAppointmentHistoryState()
    override fun createAppointmentRequestState(): AppointmentRequestState =
        FakeAppointmentRequestState()
    override fun createAppointmentRequestEditState(): AppointmentRequestEditState {
        return FakeAppointmentRequestEditState()
    }
}

internal class FakeAppointmentListState : AppointmentListState {
    override val appBar = FakeAppBarState()
    override val requestsButton = FakeButtonState()
    override val datePicker = FakeDatePickerState()
    override var weeks: WeekPages<DateInfo> = WeekPages.empty()
    override var onPreviousWeek: () -> Unit = {}
    override var onNextWeek: () -> Unit = {}
    override val appointments = FakeListState<AppointmentItemState>()
    override val refresh = FakeRefreshState()
    override var isOnlineBookingPaused: Boolean = false
    override var onlineBookingPausedText: StringDesc = "".desc()
    override val resumeOnlineBooking = FakeButtonState()
    override var isResumeOnlineBookingVisible: Boolean = false
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AppointmentListDestinations>()
}

internal class FakeAppointmentCreateState : AppointmentCreateState {
    override val appBar = FakeAppBarState()
    override val clientField = FakeTextFieldState()
    override var isClientPickerVisible: Boolean = false
    override var onClientFieldClick: () -> Unit = {}
    override var onClientPicked: (Uuid) -> Unit = {}
    override val servicePicker = FakeQuantitySelectPickerState<ServicePickerPresentation>()
    override var onServicesPicked: (List<Uuid>) -> Unit = {}
    override var subtotalLabel: StringDesc = "".desc()
    override var subtotalPrice: String = ""
    override val datePicker = FakeDatePickerFieldState()
    override val timePicker = FakeTimePickerFieldState()
    override val note = FakeTextFieldState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AppointmentCreateDestination>()
}

internal class FakeAppointmentDetailsState : AppointmentDetailsState {
    override val appBar = FakeAppBarState()
    override var status: UIAppointmentStatus = UIAppointmentStatus("".desc(), ColorToken.ActionText)
    override var statusNote: StringDesc? = null
    override var clientNote: StringDesc? = null
    override val dateTimePicker = FakeDateTimePickerState()
    override val rescheduleButton = FakeButtonState()
    override val completeButton = FakeButtonState()
    override val completion = FakeAppointmentCompletionState()
    override val noShowButton = FakeButtonState()
    override val infoSections = FakeListState<InfoLine>()
    override val servicePicker = FakeQuantitySelectPickerState<ServicePickerPresentation>()
    override var totalLabel: StringDesc = "".desc()
    override var totalPrice: String = ""
    override var originalPrice: String? = null
    override val priceAdjustment = FakePriceAdjustmentSectionState()
    override var isContentVisible: Boolean = false
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AppointmentDetailsDestination>()
}

internal class FakeAppointmentEditState : AppointmentEditState {
    override val appBar = FakeAppBarState()
    override val clientField = FakeTextFieldState()
    override val servicePicker = FakeQuantitySelectPickerState<ServicePickerPresentation>()
    override var onServicesPicked: (List<Uuid>) -> Unit = {}
    override var totalLabel: StringDesc = "".desc()
    override var totalPrice: String = ""
    override val employeePicker = FakeSingleSelectFieldState<EmployeePickerPresentation>()
    override val datePicker = FakeDatePickerFieldState()
    override val timePicker = FakeTimePickerFieldState()
    override val note = FakeTextFieldState()
    override val cancelButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AppointmentEditDestination>()
}

internal class FakeAppointmentRequestEditState : AppointmentRequestEditState {
    override val appBar = FakeAppBarState()
    override val clientField = FakeTextFieldState()
    override var onClientClick: () -> Unit = {}
    override val servicePicker = FakeQuantitySelectPickerState<ServicePickerPresentation>()
    override var onServicesPicked: (List<Uuid>) -> Unit = {}
    override var totalLabel: StringDesc = "".desc()
    override var totalPrice: String = ""
    override val employeePicker = FakeSingleSelectFieldState<EmployeePickerPresentation>()
    override val datePicker = FakeDatePickerFieldState()
    override val timePicker = FakeTimePickerFieldState()
    override var blockedTime: BlockedTimeNoticePresentation? = null
    override var clientNote: StringDesc? = null
    override val approveButton = FakeButtonState()
    override val declineButton = FakeButtonState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AppointmentRequestEditDestination>()
}

internal class FakeAppointmentCompletionState : AppointmentCompletionState {
    override var isSheetVisible: Boolean = false
    override var title: StringDesc = "".desc()
    override val servicePicker = FakeQuantitySelectPickerState<ServicePickerPresentation>()
    override var onServicesPicked: (List<Uuid>) -> Unit = {}
    override var servicesHint: StringDesc = "".desc()
    override val price = FakeTextFieldState()
    override val note = FakeTextFieldState()
    override val confirmButton = FakeButtonState()
}

internal class FakePriceAdjustmentSectionState : PriceAdjustmentSectionState {
    override var isVisible: Boolean = false
    override var reasonTitle: StringDesc = "".desc()
    override var reason: StringDesc? = null
    override val servicePicker = FakeQuantitySelectPickerState<ServicePickerPresentation>()
}

internal class FakeAppointmentSettingsState : AppointmentSettingsState {
    override val appBar = FakeAppBarState()
    override val automaticApproval = FakeBooleanState()
    override val automaticCompletion = FakeBooleanState()
    override val pauseOnlineBooking = FakeBooleanState()
    override val bookingLimit = FakeSingleSelectFieldState<BookingLimitPresentation>()
    override val minNotice = FakeSingleSelectFieldState<MinNoticePresentation>()
    override val note = FakeTextFieldState()
    override val minimalBreak = FakeTextFieldState()
    override val reminderOneHour = FakeBooleanState()
    override val reminderTwoHours = FakeBooleanState()
    override val reminderOneDay = FakeBooleanState()
    override val reminderTwoDays = FakeBooleanState()
    override val notifications = FakeNotificationState()
    override var bannerError: BannerErrorState? = null
    override val navigation = FakeNavigationState<AppointmentSettingsDestination>()
}

internal class FakeAppointmentHistoryState : AppointmentHistoryState {
    override val appBar = FakeAppBarState()
    override val searchField = FakeTextFieldState()
    override val statusFilter = FakeStatusFilterState()
    override val periodFilter = FakePeriodFilterState()
    override val clientFilter = FakeClientFilterState()
    override val employeeFilter = FakeEmployeeFilterState()
    override val appointments = FakeListState<AppointmentHistoryItemState>()
    override val refresh = FakeRefreshState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AppointmentHistoryDestinations>()
}

internal class FakeAppointmentRequestState : AppointmentRequestState {
    override val appBar = FakeAppBarState()
    override val requests = FakeListState<AppointmentRequestItemState>()
    override val refresh = FakeRefreshState()
    override val notifications = FakeNotificationState()
    override val navigation = FakeNavigationState<AppointmentRequestDestinations>()

    override fun createAppointmentRequestItemState(): AppointmentRequestItemState {
        return FakeAppointmentRequestItemState()
    }
}

internal class FakeAppointmentRequestItemState :
    FakeViewState(),
    AppointmentRequestItemState {
    override var isFirst: Boolean = false
    override var isLast: Boolean = false
    override var clientName: String = ""
    override var schedule: StringDesc = "".desc()
    override var scheduleColor: ColorToken = ColorToken.PrimaryText
    override var total: StringDesc = "".desc()
    override var note: String? = null
    override var services: String = ""
    override var blockedTime: BlockedTimePresentation? = null
    override var onClick: () -> Unit = {}
    override val approveButton = FakeButtonState()
    override val changeTimeButton = FakeButtonState()
    override val declineButton = FakeButtonState()
}

internal class FakeStatusFilterState : StatusFilterState {
    override val chip = FakeFilterChipState()
    override val picker = FakeMultiSelectPickerState<SimplePickerPresentation<AppointmentStatus>>()
}

internal class FakePeriodFilterState : PeriodFilterState {
    override val chip = FakeFilterChipState()
    override val picker = FakeSingleSelectFieldState<SimplePickerPresentation<HistoryPeriod>>()
    override val customRange = FakeDateRangePickerState()
}

internal class FakeClientFilterState : ClientFilterState {
    override val chip = FakeFilterChipState()
    override var isPickerVisible = false
    override var onClientPicked: (Uuid) -> Unit = {}
}

internal class FakeEmployeeFilterState : EmployeeFilterState {
    override val chip = FakeFilterChipState()
    override val picker = FakeSingleSelectFieldState<SimplePickerPresentation<EmployeeSnapshot?>>()
}
