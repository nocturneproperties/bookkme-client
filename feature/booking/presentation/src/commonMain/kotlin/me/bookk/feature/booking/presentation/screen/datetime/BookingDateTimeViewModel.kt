package me.bookk.feature.booking.presentation.screen.datetime

import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.booking.resources.BookingRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.uistate.simple.EmptyState
import me.bookk.designsystem.uistate.simple.ErrorState
import me.bookk.feature.booking.domain.api.GetBookingPreparation
import me.bookk.feature.booking.domain.api.GetBookingSlots
import me.bookk.feature.booking.domain.api.GetBookingTimetable
import me.bookk.feature.booking.domain.api.SetBookingSlot
import me.bookk.feature.booking.domain.api.entity.BookingDay
import me.bookk.feature.booking.domain.api.entity.BookingPreparation
import me.bookk.feature.booking.domain.api.entity.BookingSlot
import me.bookk.feature.booking.domain.api.entity.BookingTimetable
import me.bookk.feature.booking.presentation.BookingStateFactory
import me.bookk.feature.booking.presentation.screen.fullName
import me.bookk.feature.booking.presentation.screen.onlineBookingPausedState
import org.koin.core.annotation.InjectedParam
import kotlin.time.Clock
import kotlin.uuid.Uuid

class BookingDateTimeViewModel(
    @InjectedParam private val businessId: Uuid,
    private val getBookingTimetable: GetBookingTimetable,
    private val getBookingPreparation: GetBookingPreparation,
    private val getBookingSlots: GetBookingSlots,
    private val setBookingSlot: SetBookingSlot,
    private val clock: Clock,
    dateLocalizer: DateLocalizer,
    stateFactory: BookingStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    private val weekStrip = BookingWeekStrip(dateLocalizer)
    private val slotGroups = BookingSlotGroups(dateLocalizer)
    private val slotTotal = BookingSlotTotal(dateLocalizer)

    private var timetable: BookingTimetable? = null
    private var preparation: BookingPreparation? = null
    private var week: Map<LocalDate, BookingDay> = emptyMap()

    val uiState: BookingDateTimeState = stateFactory.createBookingDateTimeState().setup()

    init {
        observeBooking()
        refreshTimetable()
    }

    private fun BookingDateTimeState.setup() = apply {
        appBar.onBackClick = weakVMClosure {
            it.uiState.navigation.push(BookingDateTimeDestinations.Back)
        }
        pickDateButton.text = BookingRes.strings.booking_date_time_pick_date.desc()
        pickDateButton.onClick = weakVMClosure { it.uiState.datePicker.isDatePickerVisible = true }
        datePicker.onDatePicked = weakVMClosure { viewModel, date: LocalDate ->
            viewModel.showDate(date)
        }
        onPreviousWeek = weakVMClosure { it.showPreviousWeek() }
        onNextWeek = weakVMClosure { it.showNextWeek() }
        continueButton.onClick = weakVMClosure { it.saveSlotAndContinue() }
        renderContinueButton(null)
    }

    private fun observeBooking() {
        combine(
            getBookingTimetable.flow(businessId),
            getBookingPreparation.flow(businessId),
            ::Pair,
        )
            .flowOn(DispatcherProvider.io)
            .safeOnEach { (timetable, preparation) -> renderBooking(timetable, preparation) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun refreshTimetable() {
        launch(
            key = REFRESH_TIMETABLE_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { if (timetable == null) showSlotsLoading() },
            call = { getBookingTimetable.refresh(businessId) },
            onError = { showTimetableError(it) },
        )
    }

    private fun showTimetableError(error: Throwable) {
        when {
            error is GetBookingTimetable.Error.BusinessNotFound -> leaveBooking()
            timetable == null -> showSlotsError(error) { it.refreshTimetable() }
            else -> handleError(error)
        }
    }

    private fun renderBooking(timetable: BookingTimetable, preparation: BookingPreparation) {
        val isSlotForgotten = this.preparation?.slotStart != null && preparation.isMissingOnlyTime
        this.timetable = timetable
        this.preparation = preparation
        uiState.businessName = timetable.businessName.desc()
        uiState.specialistName = timetable.specialist?.fullName()?.desc()
        val picked = uiState.datePicker.pickedDate
        when {
            picked == null -> showOpeningDate(timetable)
            isSlotForgotten -> showWeek(picked, DayChoice.PICKED)
            else -> showDate(picked)
        }
    }

    private fun showOpeningDate(timetable: BookingTimetable) {
        when (val approvedDate = approvedDate(timetable)) {
            null -> showWeek(today(timetable), DayChoice.FIRST_FREE_UPCOMING)
            else -> showWeek(approvedDate, DayChoice.PICKED)
        }
    }

    private fun showDate(date: LocalDate) {
        if (timetable == null) return
        val shownWeekStart = uiState.datePicker.pickedDate?.startOfWeek()
        when (date.startOfWeek()) {
            shownWeekStart -> {
                uiState.datePicker.pickedDate = date
                renderPickedDate()
            }

            else -> {
                showWeek(date, DayChoice.PICKED)
            }
        }
    }

    private fun showNextWeek() {
        val timetable = timetable ?: return
        uiState.datePicker.pickedDate?.nextWeekDate(lastBookableDay(timetable))?.let {
            showWeek(it, DayChoice.FIRST_FREE_IN_WEEK)
        }
    }

    private fun showPreviousWeek() {
        val timetable = timetable ?: return
        uiState.datePicker.pickedDate?.previousWeekDate(today(timetable))?.let {
            showWeek(it, DayChoice.FIRST_FREE_IN_WEEK)
        }
    }

    private fun showWeek(date: LocalDate, dayChoice: DayChoice) {
        uiState.datePicker.pickedDate = date
        loadWeek(date, dayChoice)
        renderPickedDate()
    }

    private fun loadWeek(date: LocalDate, dayChoice: DayChoice) {
        val timetable = timetable ?: return
        val today = today(timetable)
        launch(
            key = LOAD_WEEK_KEY,
            launchBehaviour = LaunchBehaviour.DropOldest,
            launchIn = DispatcherProvider.io,
            onStart = {
                week = emptyMap()
                showSlotsLoading()
            },
            call = {
                weekWithFreeDay(timetable, date.startOfWeek(), today, dayChoice.searchedWeeks)
            },
            onComplete = { showLoadedWeek(it, dayChoice, today) },
            onError = { showWeekError(it) { viewModel -> viewModel.loadWeek(date, dayChoice) } },
        )
    }

    private suspend fun weekWithFreeDay(
        timetable: BookingTimetable,
        firstWeekStart: LocalDate,
        today: LocalDate,
        searchedWeeks: Int,
    ): List<BookingDay> {
        val firstWeek = weekDays(timetable, firstWeekStart)
        if (firstWeek.firstFreeDayFrom(today) != null) return firstWeek
        val lastBookableDay = timetable.lastBookableDay(today)
        for (offset in 1 until searchedWeeks) {
            val laterWeekStart = firstWeekStart.plus(offset, DateTimeUnit.WEEK)
            if (laterWeekStart > lastBookableDay) break
            val laterWeek = weekDays(timetable, laterWeekStart)
            if (laterWeek.firstFreeDayFrom(today) != null) return laterWeek
        }
        return firstWeek
    }

    private suspend fun weekDays(
        timetable: BookingTimetable,
        weekStart: LocalDate,
    ): List<BookingDay> {
        val dates = weekStart.weekDates()
        return getBookingSlots(businessId, timetable, dates.first(), dates.last())
    }

    private fun showSlotsLoading() {
        uiState.slots.clear()
        uiState.slots.errorState = null
        uiState.slots.isInitialLoading = true
    }

    private fun showLoadedWeek(days: List<BookingDay>, dayChoice: DayChoice, today: LocalDate) {
        week = days.associateBy { it.date }
        uiState.slots.isInitialLoading = false
        if (dayChoice != DayChoice.PICKED) {
            days.firstFreeDayFrom(today)?.let { uiState.datePicker.pickedDate = it }
        }
        renderPickedDate()
    }

    private fun showWeekError(error: Throwable, retry: (BookingDateTimeViewModel) -> Unit) {
        when (error) {
            is GetBookingSlots.Error.SelectionInvalid -> {
                leaveBooking()
            }

            is GetBookingSlots.Error.BookingUnavailable -> {
                showNoBooking(bookingUnavailableState(businessName()))
            }

            is GetBookingSlots.Error.OnlineBookingPaused -> {
                showNoBooking(onlineBookingPausedState(businessName()))
            }

            else -> {
                showSlotsError(error, retry)
            }
        }
    }

    private fun showNoBooking(emptyState: EmptyState) {
        uiState.slots.isInitialLoading = false
        uiState.slots.emptyState = emptyState
        uiState.slots.clear()
    }

    private fun showSlotsError(error: Throwable, retry: (BookingDateTimeViewModel) -> Unit) {
        val description = error.description()
        uiState.slots.isInitialLoading = false
        uiState.slots.errorState = ErrorState(
            title = description.title,
            subtitle = description.message,
            onRetryClick = weakVMClosure { retry(it) },
        )
    }

    private fun leaveBooking() {
        uiState.navigation.push(BookingDateTimeDestinations.Leave)
    }

    private fun renderPickedDate() {
        val timetable = timetable ?: return
        val date = uiState.datePicker.pickedDate ?: return
        renderWeekStrip(date, bookableDays(timetable))
        val day = week[date]
        uiState.minNotice = day?.let { timetable.noticeOn(it, clock.now()) }
        when (day) {
            null -> renderSelection(date, null)
            else -> renderSlots(day, selectedSlot(day))
        }
    }

    private fun renderWeekStrip(date: LocalDate, bookable: ClosedRange<LocalDate>) {
        uiState.monthTitle = weekStrip.monthTitle(date)
        uiState.datePicker.minDate = bookable.start
        uiState.datePicker.maxDate = bookable.endInclusive
        uiState.weeks = weekStrip.weeks(
            picked = date,
            bookable = bookable,
            week = week,
            onDayClick = weakVMClosure { viewModel, day: LocalDate -> viewModel.showDate(day) },
        )
    }

    private fun renderSlots(day: BookingDay, selected: BookingSlot?) {
        uiState.slots.emptyState = day.noSlotsState(businessName())
        uiState.slots.replace(
            slotGroups.groups(
                slots = day.slots,
                selected = selected,
                onSlotClick = weakVMClosure { viewModel, slot: BookingSlot ->
                    viewModel.selectSlot(slot)
                },
            ),
        )
        renderSelection(day.date, selected)
    }

    private fun selectSlot(slot: BookingSlot) {
        val day = pickedDay() ?: return
        renderSlots(day, slot)
    }

    private fun renderSelection(date: LocalDate, slot: BookingSlot?) {
        uiState.renderContinueButton(slot)
        uiState.total = slotTotal.total(preparation?.services.orEmpty(), date, slot)
    }

    private fun BookingDateTimeState.renderContinueButton(slot: BookingSlot?) {
        continueButton.isEnabled = slot != null
        continueButton.text = when (slot) {
            null -> BookingRes.strings.booking_date_time_pick_time.desc()
            else -> DesignSystem.strings.action_continue.desc()
        }
    }

    private fun saveSlotAndContinue() {
        val slot = pickedDay()?.let { selectedSlot(it) } ?: return
        launch(
            key = SAVE_SLOT_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            call = { setBookingSlot(businessId, slot.start) },
            onComplete = {
                uiState.navigation.push(BookingDateTimeDestinations.Review(businessId))
            },
            onError = { uiState.notifications.add(it.notification()) },
        )
    }

    private fun selectedSlot(day: BookingDay): BookingSlot? {
        return day.slots.shownAsSelectedIn(uiState.slots)
            ?: day.slots.firstOrNull { it.start == preparation?.slotStart }
    }

    private fun pickedDay(): BookingDay? {
        return week[uiState.datePicker.pickedDate]
    }

    private fun approvedDate(timetable: BookingTimetable): LocalDate? {
        val approvedDate = preparation?.slotStart?.toLocalDateTime(timetable.timeZone)?.date
        return approvedDate?.takeIf { it in bookableDays(timetable) }
    }

    private fun bookableDays(timetable: BookingTimetable): ClosedRange<LocalDate> {
        return today(timetable)..lastBookableDay(timetable)
    }

    private fun lastBookableDay(timetable: BookingTimetable): LocalDate {
        return timetable.lastBookableDay(today(timetable))
    }

    private fun today(timetable: BookingTimetable): LocalDate {
        return clock.now().toLocalDateTime(timetable.timeZone).date
    }

    private fun businessName(): String {
        return timetable?.businessName.orEmpty()
    }

    private companion object {
        const val REFRESH_TIMETABLE_KEY = "refreshTimetable"
        const val LOAD_WEEK_KEY = "loadWeek"
        const val SAVE_SLOT_KEY = "saveSlot"
    }

    private enum class DayChoice(
        val searchedWeeks: Int,
    ) {
        PICKED(searchedWeeks = 1),
        FIRST_FREE_IN_WEEK(searchedWeeks = 1),
        FIRST_FREE_UPCOMING(searchedWeeks = 8),
    }
}
