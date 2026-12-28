package me.bookk.feature.booking.presentation.screen.datetime

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.booking.resources.BookingRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.toStringDesc
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.feature.booking.domain.api.GetBookingPreparation
import me.bookk.feature.booking.domain.api.GetBookingSlots
import me.bookk.feature.booking.domain.api.GetBookingTimetable
import me.bookk.feature.booking.domain.api.SetBookingSlot
import me.bookk.feature.booking.domain.api.entity.BookingDay
import me.bookk.feature.booking.domain.api.entity.BookingPreparation
import me.bookk.feature.booking.domain.api.entity.BookingPreparation.PreparedService
import me.bookk.feature.booking.domain.api.entity.BookingService
import me.bookk.feature.booking.domain.api.entity.BookingSlot
import me.bookk.feature.booking.domain.api.entity.BookingSpecialist
import me.bookk.feature.booking.domain.api.entity.BookingTimetable
import me.bookk.feature.booking.presentation.FakeBookingStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

class BookingDateTimeViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private val businessId = Uuid.random()
    private val kyiv = TimeZone.of("Europe/Kyiv")
    private val today = LocalDate(2026, 11, 24)
    private val tomorrow = LocalDate(2026, 11, 25)
    private val nextWeekDay = LocalDate(2026, 12, 3)
    private val haircut = BookingService(
        id = Uuid.random(),
        name = "Haircut",
        duration = 45.minutes,
        price = Money(90_000, Money.SupportedCurrency.UAH),
    )
    private val andrii = BookingSpecialist(Uuid.random(), "Andrii", "Koval")

    private inner class FakeGetBookingSlots : GetBookingSlots {
        val requests = mutableListOf<Pair<LocalDate, LocalDate>>()
        var free: Map<LocalDate, List<LocalTime>> = mapOf(
            today to listOf(LocalTime(9, 15), LocalTime(13, 0), LocalTime(18, 15)),
            tomorrow to listOf(LocalTime(10, 30)),
        )
        var closed: Set<LocalDate> = emptySet()
        var error: Throwable? = null
        var pending: CompletableDeferred<Unit>? = null

        override suspend fun invoke(
            businessId: Uuid,
            timetable: BookingTimetable,
            from: LocalDate,
            to: LocalDate,
        ): List<BookingDay> {
            requests += from to to
            pending?.await()
            error?.let { throw it }
            return generateSequence(from) { it.plus(1, DateTimeUnit.DAY) }
                .takeWhile { it <= to }
                .map { day(it) }
                .toList()
        }

        private fun day(date: LocalDate): BookingDay {
            return BookingDay(
                date = date,
                slots = free[date].orEmpty().map { slot(date, it) },
                isBusinessClosed = date in closed,
            )
        }
    }

    private val studio = BookingTimetable("Studio Lumen", kyiv, andrii)

    private inner class Fixture(
        savedTimetable: BookingTimetable? = studio,
    ) {
        val timetable = MutableStateFlow(savedTimetable)
        val preparation = MutableStateFlow(
            BookingPreparation(listOf(PreparedService(haircut, 1)), andrii.id),
        )
        val getBookingTimetable = mock<GetBookingTimetable> {
            every { flow(businessId) } returns timetable.filterNotNull()
            everySuspend { refresh(businessId) } returns Unit
        }
        val getBookingPreparation = mock<GetBookingPreparation> {
            every { flow(businessId) } returns preparation
        }
        val getBookingSlots = FakeGetBookingSlots()
        val setBookingSlot = mock<SetBookingSlot> {
            everySuspend { invoke(any(), any()) } returns Unit
        }
        val clock = object : Clock {
            override fun now(): Instant {
                return today.atTime(LocalTime(10, 0)).toInstant(kyiv)
            }
        }
        val errorMapper = FakeErrorMapper()

        fun sut(): BookingDateTimeViewModel {
            return BookingDateTimeViewModel(
                businessId = businessId,
                getBookingTimetable = getBookingTimetable,
                getBookingPreparation = getBookingPreparation,
                getBookingSlots = getBookingSlots,
                setBookingSlot = setBookingSlot,
                clock = clock,
                dateLocalizer = FakeDateLocalizer(),
                stateFactory = FakeBookingStateFactory(),
                vmArgs = VmArgs(errorMapper),
            )
        }
    }

    private fun slot(date: LocalDate, time: LocalTime): BookingSlot {
        return BookingSlot(date.atTime(time).toInstant(kyiv), time)
    }

    private fun weekOf(date: LocalDate): List<LocalDate> {
        val start = date.startOfWeek()
        return (0 until 7).map { start.plus(it, DateTimeUnit.DAY) }
    }

    private fun BookingDateTimeState.day(date: LocalDate): BookingDayItem {
        return weeks.current.first { it.id == date.toString() }
    }

    private fun BookingDateTimeState.slotItems(): List<SlotItem> {
        return slots.items.flatMap { it.slots }
    }

    private fun BookingDateTimeState.slotItem(time: LocalTime): SlotItem {
        return slotItems().first { it.time == time.toString().desc() }
    }

    @Test
    fun `shows the business and the specialist above the title`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals("Studio Lumen".desc(), state.businessName)
        assertEquals("Andrii Koval".desc(), state.specialistName)
    }

    @Test
    fun `shows the week of today from the locale's first day`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(weekOf(today).map { it.toString() }, state.weeks.current.map { it.id })
        assertEquals(today.toString().desc(), state.monthTitle)
        assertTrue(state.day(today).isSelected)
    }

    @Test
    fun `asks for the free times of the shown week`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        val week = weekOf(today)
        assertEquals(listOf(week.first() to week.last()), fixture.getBookingSlots.requests)
    }

    @Test
    fun `marks today and disables the days before it`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertTrue(state.day(today).isToday)
        val past = weekOf(today).filter { it < today }.map { state.day(it) }
        assertTrue(past.none { it.isEnabled || it.isClosed })
    }

    @Test
    fun `shows the weekday on today's tile like on the other days`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(today.toString().desc(), state.day(today).weekday)
    }

    @Test
    fun `strikes through and disables the days the business is closed on`() = runUnitTest {
        given()
        val fixture = Fixture()
        val closedDay = weekOf(today).last()
        fixture.getBookingSlots.closed = setOf(closedDay)

        whenn()
        val state = fixture.sut().uiState

        then()
        assertTrue(state.day(closedDay).isClosed)
        assertFalse(state.day(closedDay).isEnabled)
        assertTrue(state.day(tomorrow).isEnabled)
        assertFalse(state.day(tomorrow).isClosed)
    }

    @Test
    fun `keeps fully booked days tappable without striking them through`() = runUnitTest {
        given()
        val fixture = Fixture()
        val fullyBookedDay = weekOf(today).last()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertTrue(state.day(fullyBookedDay).isEnabled)
        assertFalse(state.day(fullyBookedDay).isClosed)
    }

    @Test
    fun `groups the free times into morning, afternoon and evening`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(
            listOf(
                BookingRes.strings.booking_date_time_morning.desc(),
                BookingRes.strings.booking_date_time_afternoon.desc(),
                BookingRes.strings.booking_date_time_evening.desc(),
            ),
            state.slots.items.map { it.title },
        )
        assertEquals(
            listOf(listOf("09:15".desc()), listOf("13:00".desc()), listOf("18:15".desc())),
            state.slots.items.map { group -> group.slots.map { it.time } },
        )
    }

    @Test
    fun `opens on the first day with free times when today has none`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.free = mapOf(tomorrow to listOf(LocalTime(10, 30)))

        whenn()
        val state = fixture.sut().uiState

        then()
        assertTrue(state.day(tomorrow).isSelected)
        assertEquals(listOf("10:30".desc()), state.slotItems().map { it.time })
    }

    @Test
    fun `opens on today when it has free times`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(today, state.datePicker.pickedDate)
        assertEquals(1, fixture.getBookingSlots.requests.size)
    }

    @Test
    fun `opens on the first free day of a later week when this week is full`() = runUnitTest {
        given()
        val fixture = Fixture()
        val freeDay = today.plus(2, DateTimeUnit.WEEK).plus(1, DateTimeUnit.DAY)
        fixture.getBookingSlots.free = mapOf(freeDay to listOf(LocalTime(11, 0)))

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(freeDay, state.datePicker.pickedDate)
        assertEquals(weekOf(freeDay).map { it.toString() }, state.weeks.current.map { it.id })
        assertEquals(freeDay.toString().desc(), state.monthTitle)
        assertEquals(listOf("11:00".desc()), state.slotItems().map { it.time })
        assertEquals(
            (0 until 3).map { weekOf(today.plus(it, DateTimeUnit.WEEK)) }
                .map { it.first() to it.last() },
            fixture.getBookingSlots.requests,
        )
    }

    @Test
    fun `stays on today when no day is free within eight weeks`() = runUnitTest {
        given()
        val fixture = Fixture()
        val tooLate = today.plus(8, DateTimeUnit.WEEK)
        fixture.getBookingSlots.free = mapOf(tooLate to listOf(LocalTime(11, 0)))

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(today, state.datePicker.pickedDate)
        assertEquals(weekOf(today).map { it.toString() }, state.weeks.current.map { it.id })
        assertTrue(state.day(tomorrow).isEnabled)
        assertEquals(8, fixture.getBookingSlots.requests.size)
        assertTrue(state.slots.items.isEmpty())
        assertEquals(
            BookingRes.strings.booking_date_time_no_slots.desc(),
            state.slots.emptyState?.label,
        )
    }

    private fun limitedTo(days: Int): BookingTimetable {
        return studio.copy(maxBookingDaysAhead = days)
    }

    @Test
    fun `stops looking for the first free day at the last bookable day`() = runUnitTest {
        given()
        val fixture = Fixture(savedTimetable = limitedTo(10))
        val pastLimit = today.plus(3, DateTimeUnit.WEEK)
        fixture.getBookingSlots.free = mapOf(pastLimit to listOf(LocalTime(11, 0)))

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(today, state.datePicker.pickedDate)
        assertEquals(
            (0 until 2).map { weekOf(today.plus(it, DateTimeUnit.WEEK)) }
                .map { it.first() to it.last() },
            fixture.getBookingSlots.requests,
        )
    }

    @Test
    fun `limits the date picker to the last bookable day`() = runUnitTest {
        given()
        val fixture = Fixture(savedTimetable = limitedTo(60))

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(today.plus(60, DateTimeUnit.DAY), state.datePicker.maxDate)
    }

    @Test
    fun `limits the date picker to two years ahead by default`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(today.plus(730, DateTimeUnit.DAY), state.datePicker.maxDate)
    }

    @Test
    fun `shows the week of the last bookable day as the next one`() = runUnitTest {
        given()
        val fixture = Fixture(savedTimetable = limitedTo(7))

        whenn()
        val state = fixture.sut().uiState

        then()
        assertNotNull(state.weeks.next)
    }

    @Test
    fun `cannot go past the week of the last bookable day`() = runUnitTest {
        given()
        val fixture = Fixture(savedTimetable = limitedTo(7))
        val state = fixture.sut().uiState

        whenn()
        state.onNextWeek()
        state.onNextWeek()

        then()
        val lastBookableDay = today.plus(7, DateTimeUnit.DAY)
        assertNull(state.weeks.next)
        assertEquals(
            weekOf(lastBookableDay).map {
                it.toString()
            },
            state.weeks.current.map { it.id },
        )
        assertEquals(2, fixture.getBookingSlots.requests.size)
    }

    @Test
    fun `cannot go past the week two years ahead by default`() = runUnitTest {
        given()
        val fixture = Fixture()
        val lastBookableDay = today.plus(730, DateTimeUnit.DAY)
        val state = fixture.sut().uiState

        whenn()
        state.datePicker.onDatePicked?.invoke(lastBookableDay)

        then()
        assertNull(state.weeks.next)
    }

    @Test
    fun `can go to the week of the last bookable day from the week before`() = runUnitTest {
        given()
        val fixture = Fixture()
        val weekBeforeLimit = today.plus(730, DateTimeUnit.DAY).minus(1, DateTimeUnit.WEEK)
        val state = fixture.sut().uiState

        whenn()
        state.datePicker.onDatePicked?.invoke(weekBeforeLimit)

        then()
        assertNotNull(state.weeks.next)
    }

    @Test
    fun `picks the last bookable day on next week when the same weekday is past it`() =
        runUnitTest {
            given()
            val fixture = Fixture(savedTimetable = limitedTo(7))
            fixture.getBookingSlots.free = emptyMap()
            val state = fixture.sut().uiState
            state.datePicker.onDatePicked?.invoke(today.plus(2, DateTimeUnit.DAY))

            whenn()
            state.onNextWeek()

            then()
            assertEquals(today.plus(7, DateTimeUnit.DAY), state.datePicker.pickedDate)
        }

    @Test
    fun `disables the days after the last bookable day`() = runUnitTest {
        given()
        val fixture = Fixture(savedTimetable = limitedTo(7))
        val lastBookableDay = today.plus(7, DateTimeUnit.DAY)
        fixture.getBookingSlots.free = weekOf(lastBookableDay).associateWith {
            listOf(LocalTime(11, 0))
        }
        val state = fixture.sut().uiState

        whenn()
        state.onNextWeek()

        then()
        assertTrue(state.day(lastBookableDay).isEnabled)
        assertFalse(state.day(lastBookableDay.plus(1, DateTimeUnit.DAY)).isEnabled)
    }

    @Test
    fun `keeps the approved day when it has no free times left`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.preparation.value = fixture.preparation.value.copy(
            slotStart = slot(nextWeekDay, LocalTime(16, 0)).start,
        )
        fixture.getBookingSlots.free =
            mapOf(nextWeekDay.plus(1, DateTimeUnit.DAY) to listOf(LocalTime(9, 0)))

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(nextWeekDay, state.datePicker.pickedDate)
        assertEquals(1, fixture.getBookingSlots.requests.size)
        assertTrue(state.slots.items.isEmpty())
    }

    @Test
    fun `picks the first free day of the next week on next week`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.free = mapOf(
            today to listOf(LocalTime(9, 15)),
            nextWeekDay to listOf(LocalTime(11, 0)),
        )
        val state = fixture.sut().uiState

        whenn()
        state.onNextWeek()

        then()
        assertEquals(nextWeekDay, state.datePicker.pickedDate)
        assertTrue(state.day(nextWeekDay).isSelected)
        assertEquals(listOf("11:00".desc()), state.slotItems().map { it.time })
    }

    @Test
    fun `keeps the same weekday on next week when that week is full`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.free = mapOf(today to listOf(LocalTime(9, 15)))
        val state = fixture.sut().uiState

        whenn()
        state.onNextWeek()

        then()
        assertEquals(today.plus(1, DateTimeUnit.WEEK), state.datePicker.pickedDate)
        assertEquals(2, fixture.getBookingSlots.requests.size)
    }

    @Test
    fun `picks the first free day of the previous week on previous week`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.free = mapOf(tomorrow to listOf(LocalTime(10, 30)))
        val state = fixture.sut().uiState
        state.datePicker.onDatePicked?.invoke(nextWeekDay)

        whenn()
        state.onPreviousWeek()

        then()
        assertEquals(tomorrow, state.datePicker.pickedDate)
        assertEquals(listOf("10:30".desc()), state.slotItems().map { it.time })
    }

    @Test
    fun `says the business is closed on a closed day`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.closed = setOf(tomorrow)
        fixture.getBookingSlots.free = mapOf(today to listOf(LocalTime(9, 15)))
        val state = fixture.sut().uiState

        whenn()
        state.datePicker.onDatePicked?.invoke(tomorrow)

        then()
        assertTrue(state.slots.items.isEmpty())
        assertEquals(
            BookingRes.strings.booking_date_time_closed.format("Studio Lumen"),
            state.slots.emptyState?.label,
        )
    }

    @Test
    fun `says there are no free times on an open day with none left`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.free = mapOf(today to listOf(LocalTime(9, 15)))
        val state = fixture.sut().uiState

        whenn()
        state.day(tomorrow).onClick()

        then()
        assertTrue(state.slots.items.isEmpty())
        assertEquals(
            BookingRes.strings.booking_date_time_no_slots.desc(),
            state.slots.emptyState?.label,
        )
    }

    @Test
    fun `shows the notice on today`() = runUnitTest {
        given()
        val fixture = Fixture(studio.copy(minBookingNoticeMinutes = 120))

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(noticeInHours(2), state.minNotice)
    }

    @Test
    fun `shows no notice when the business has none`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertTrue(state.day(today).isSelected)
        assertNull(state.minNotice)
    }

    @Test
    fun `hides the notice on a day after it and shows it again on today`() = runUnitTest {
        given()
        val fixture = Fixture(studio.copy(minBookingNoticeMinutes = 120))
        val state = fixture.sut().uiState

        whenn()
        state.day(tomorrow).onClick()
        val onTomorrow = state.minNotice
        state.day(today).onClick()

        then()
        assertNull(onTomorrow)
        assertEquals(noticeInHours(2), state.minNotice)
    }

    @Test
    fun `hides the notice on a day that starts exactly when it ends`() = runUnitTest {
        given()
        val fixture = Fixture(studio.copy(minBookingNoticeMinutes = 14 * 60))
        val state = fixture.sut().uiState

        whenn()
        state.day(tomorrow).onClick()

        then()
        assertNull(state.minNotice)
    }

    @Test
    fun `shows the notice on a later day it reaches into`() = runUnitTest {
        given()
        val fixture = Fixture(studio.copy(minBookingNoticeMinutes = 14 * 60 + 1))
        val state = fixture.sut().uiState

        whenn()
        state.day(tomorrow).onClick()

        then()
        assertNotNull(state.minNotice)
    }

    @Test
    fun `shows the notice on a day inside it that has no free times`() = runUnitTest {
        given()
        val fixture = Fixture(studio.copy(minBookingNoticeMinutes = 2 * 24 * 60))
        fixture.getBookingSlots.free = mapOf(nextWeekDay to listOf(LocalTime(11, 0)))
        val state = fixture.sut().uiState

        whenn()
        state.datePicker.onDatePicked?.invoke(tomorrow)

        then()
        assertTrue(state.slots.items.isEmpty())
        assertEquals(
            BookingRes.plurals.booking_date_time_notice_days.format(2, 2),
            state.minNotice,
        )
    }

    @Test
    fun `counts the day in the business's time zone`() = runUnitTest {
        given()
        val fixture = Fixture(
            studio.copy(
                timeZone = TimeZone.of("Asia/Tokyo"),
                minBookingNoticeMinutes = 8 * 60,
            ),
        )
        val state = fixture.sut().uiState

        whenn()
        state.day(tomorrow).onClick()

        then()
        assertEquals(noticeInHours(8), state.minNotice)
    }

    @Test
    fun `names the notice in minutes, hours or days`() = runUnitTest {
        given()
        val notices = listOf(30, 60, 90, 1440, 10080)

        whenn()
        val shown = notices.map {
            Fixture(studio.copy(minBookingNoticeMinutes = it)).sut().uiState.minNotice
        }

        then()
        assertEquals(
            listOf(
                BookingRes.plurals.booking_date_time_notice_minutes.format(30, 30),
                noticeInHours(1),
                BookingRes.strings.booking_date_time_notice.format(90.minutes.toStringDesc()),
                BookingRes.plurals.booking_date_time_notice_days.format(1, 1),
                BookingRes.plurals.booking_date_time_notice_days.format(7, 7),
            ),
            shown,
        )
    }

    @Test
    fun `hides the notice on a day the business is closed on`() = runUnitTest {
        given()
        val fixture = Fixture(studio.copy(minBookingNoticeMinutes = 2 * 24 * 60))
        fixture.getBookingSlots.closed = setOf(tomorrow)
        val state = fixture.sut().uiState

        whenn()
        state.datePicker.onDatePicked?.invoke(tomorrow)

        then()
        assertNull(state.minNotice)
    }

    @Test
    fun `shows the notice only once the free times are loaded`() = runUnitTest {
        given()
        val fixture = Fixture(studio.copy(minBookingNoticeMinutes = 120))
        val pending = CompletableDeferred<Unit>()
        fixture.getBookingSlots.pending = pending
        val state = fixture.sut().uiState
        val whileLoading = state.minNotice

        whenn()
        pending.complete(Unit)

        then()
        assertNull(whileLoading)
        assertEquals(noticeInHours(2), state.minNotice)
    }

    @Test
    fun `hides the notice when the next week fails to load`() = runUnitTest {
        given()
        val fixture = Fixture(studio.copy(minBookingNoticeMinutes = 10080))
        val state = fixture.sut().uiState
        val onToday = state.minNotice
        fixture.getBookingSlots.error = TestException()

        whenn()
        state.onNextWeek()

        then()
        assertNotNull(onToday)
        assertNull(state.minNotice)
    }

    private fun noticeInHours(hours: Int): StringDesc {
        return BookingRes.plurals.booking_date_time_notice_hours.format(hours, hours)
    }

    @Test
    fun `opens the date picker from today on`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        state.pickDateButton.onClick?.invoke()

        then()
        assertEquals(
            BookingRes.strings.booking_date_time_pick_date.desc(),
            state.pickDateButton.text,
        )
        assertTrue(state.datePicker.isDatePickerVisible)
        assertEquals(today, state.datePicker.minDate)
        assertEquals(today, state.datePicker.pickedDate)
    }

    @Test
    fun `shows the week of a picked date and asks for its free times`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.free = mapOf(nextWeekDay to listOf(LocalTime(11, 0)))
        val state = fixture.sut().uiState

        whenn()
        state.datePicker.onDatePicked?.invoke(nextWeekDay)

        then()
        val week = weekOf(nextWeekDay)
        assertEquals(week.map { it.toString() }, state.weeks.current.map { it.id })
        assertEquals(week.first() to week.last(), fixture.getBookingSlots.requests.last())
        assertTrue(state.day(nextWeekDay).isSelected)
        assertEquals(nextWeekDay, state.datePicker.pickedDate)
        assertEquals(listOf("11:00".desc()), state.slotItems().map { it.time })
    }

    @Test
    fun `shows the next week beside the picked one with the same weekday picked`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val weeks = fixture.sut().uiState.weeks

        then()
        val weekLater = today.plus(7, DateTimeUnit.DAY)
        val next = weeks.next.orEmpty()
        assertEquals(weekOf(weekLater).map { it.toString() }, next.map { it.id })
        assertEquals(weekLater.toString(), next.single { it.isSelected }.id)
    }

    @Test
    fun `disables every day until the week's free times are loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.pending = CompletableDeferred()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertTrue(state.weeks.current.none { it.isEnabled })
    }

    @Test
    fun `enables the free days once the week's free times are loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        val pending = CompletableDeferred<Unit>()
        fixture.getBookingSlots.pending = pending
        val state = fixture.sut().uiState

        whenn()
        pending.complete(Unit)

        then()
        assertTrue(state.day(today).isEnabled)
        assertTrue(state.day(tomorrow).isEnabled)
    }

    @Test
    fun `disables the days of the next week until its free times are loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState
        fixture.getBookingSlots.pending = CompletableDeferred()

        whenn()
        state.onNextWeek()

        then()
        assertTrue(state.weeks.current.none { it.isEnabled })
    }

    @Test
    fun `cannot go to the week before the current one`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertNull(state.weeks.previous)
    }

    @Test
    fun `moves the picked day a week forward on next week and asks for its free times`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val weekLater = today.plus(7, DateTimeUnit.DAY)
            fixture.getBookingSlots.free = mapOf(
                today to listOf(LocalTime(9, 15)),
                weekLater to listOf(LocalTime(11, 0)),
            )
            val state = fixture.sut().uiState

            whenn()
            state.onNextWeek()

            then()
            val week = weekOf(weekLater)
            assertEquals(weekLater, state.datePicker.pickedDate)
            assertEquals(week.map { it.toString() }, state.weeks.current.map { it.id })
            assertEquals(week.first() to week.last(), fixture.getBookingSlots.requests.last())
            assertEquals(listOf("11:00".desc()), state.slotItems().map { it.time })
        }

    @Test
    fun `shows the week before once a later week is shown`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        state.onNextWeek()

        then()
        val previous = state.weeks.previous.orEmpty()
        assertEquals(weekOf(today).map { it.toString() }, previous.map { it.id })
        assertEquals(today.toString(), previous.single { it.isSelected }.id)
    }

    @Test
    fun `moves the picked day a week back on previous week`() = runUnitTest {
        given()
        val fixture = Fixture()
        val weekEarlier = nextWeekDay.minus(7, DateTimeUnit.DAY)
        fixture.getBookingSlots.free = mapOf(weekEarlier to listOf(LocalTime(11, 0)))
        val state = fixture.sut().uiState
        state.datePicker.onDatePicked?.invoke(nextWeekDay)

        whenn()
        state.onPreviousWeek()

        then()
        assertEquals(weekEarlier, state.datePicker.pickedDate)
        assertEquals(weekOf(weekEarlier).map { it.toString() }, state.weeks.current.map { it.id })
        val week = weekOf(weekEarlier)
        assertEquals(week.first() to week.last(), fixture.getBookingSlots.requests.last())
    }

    @Test
    fun `picks today on previous week when the same weekday has passed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState
        state.datePicker.onDatePicked?.invoke(LocalDate(2026, 11, 30))

        whenn()
        state.onPreviousWeek()

        then()
        assertEquals(today, state.datePicker.pickedDate)
        assertNull(state.weeks.previous)
    }

    @Test
    fun `keeps a picked date that has no free times`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.free = mapOf(today to listOf(LocalTime(9, 15)))
        val state = fixture.sut().uiState

        whenn()
        state.datePicker.onDatePicked?.invoke(nextWeekDay)

        then()
        assertTrue(state.day(nextWeekDay).isSelected)
        assertTrue(state.slots.items.isEmpty())
    }

    @Test
    fun `asks for the week's free times once while picking days within it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        state.day(tomorrow).onClick()

        then()
        assertEquals(1, fixture.getBookingSlots.requests.size)
        assertTrue(state.day(tomorrow).isSelected)
        assertEquals(listOf("10:30".desc()), state.slotItems().map { it.time })
    }

    @Test
    fun `keeps Continue disabled until a time is picked`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertFalse(state.continueButton.isEnabled)
        assertEquals(
            BookingRes.strings.booking_date_time_pick_time.desc(),
            state.continueButton.text,
        )
        assertTrue(state.slotItems().none { it.isSelected })
    }

    @Test
    fun `selects a picked time and shows it with the price in the total bar`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        state.slotItem(LocalTime(13, 0)).onClick()

        then()
        assertEquals(
            listOf("13:00".desc()),
            state.slotItems().filter {
                it.isSelected
            }.map { it.time },
        )
        assertTrue(state.continueButton.isEnabled)
        assertEquals(DesignSystem.strings.action_continue.desc(), state.continueButton.text)
        assertEquals(
            BookingRes.strings.booking_date_time_summary.format(today.toString(), "13:00"),
            state.total?.summary,
        )
        assertEquals(
            Money(90_000, Money.SupportedCurrency.UAH).toString().desc(),
            state.total?.price,
        )
    }

    @Test
    fun `shows the services in the total bar until a time is picked`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        val total = assertNotNull(state.total)
        assertEquals(Money(90_000, Money.SupportedCurrency.UAH).toString().desc(), total.price)
        assertTrue(
            total.summary !=
                BookingRes.strings.booking_date_time_summary.format(today.toString(), "13:00"),
        )
    }

    @Test
    fun `forgets the picked time when another day is picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState
        state.slotItem(LocalTime(13, 0)).onClick()

        whenn()
        state.day(tomorrow).onClick()

        then()
        assertTrue(state.slotItems().none { it.isSelected })
        assertFalse(state.continueButton.isEnabled)
    }

    @Test
    fun `keeps the picked day and time when the booking data changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState
        state.day(tomorrow).onClick()
        state.slotItem(LocalTime(10, 30)).onClick()

        whenn()
        fixture.timetable.value = studio.copy(businessName = "Studio Lumen Two")

        then()
        assertEquals(1, fixture.getBookingSlots.requests.size)
        assertTrue(state.day(tomorrow).isSelected)
        assertEquals(
            listOf("10:30".desc()),
            state.slotItems().filter {
                it.isSelected
            }.map { it.time },
        )
        assertTrue(state.continueButton.isEnabled)
    }

    @Test
    fun `loads the free times of the picked day again once its approved time is forgotten`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val approved = fixture.preparation.value.copy(
                slotStart = slot(today, LocalTime(13, 0)).start,
            )
            fixture.preparation.value = approved
            val state = fixture.sut().uiState
            fixture.getBookingSlots.free = mapOf(
                today to listOf(LocalTime(18, 15)),
                tomorrow to listOf(LocalTime(10, 30)),
            )

            whenn()
            fixture.preparation.value = approved.copy(slotStart = null)

            then()
            assertEquals(2, fixture.getBookingSlots.requests.size)
            assertTrue(state.day(today).isSelected)
            assertEquals(listOf("18:15".desc()), state.slotItems().map { it.time })
        }

    @Test
    fun `asks for another time once the approved one is forgotten`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState
        state.slotItem(LocalTime(13, 0)).onClick()
        val approved = fixture.preparation.value.copy(
            slotStart = slot(today, LocalTime(13, 0)).start,
        )
        fixture.preparation.value = approved

        whenn()
        fixture.preparation.value = approved.copy(slotStart = null)

        then()
        assertTrue(state.slotItems().none { it.isSelected })
        assertFalse(state.continueButton.isEnabled)
        assertEquals(
            BookingRes.strings.booking_date_time_pick_time.desc(),
            state.continueButton.text,
        )
    }

    @Test
    fun `does not load the free times again once the whole booking is forgotten`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.preparation.value = fixture.preparation.value.copy(
            slotStart = slot(today, LocalTime(13, 0)).start,
        )
        fixture.sut()

        whenn()
        fixture.preparation.value = BookingPreparation(services = emptyList())

        then()
        assertEquals(1, fixture.getBookingSlots.requests.size)
    }

    @Test
    fun `restores the approved day and time`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.preparation.value = fixture.preparation.value.copy(
            slotStart = slot(tomorrow, LocalTime(10, 30)).start,
        )

        whenn()
        val state = fixture.sut().uiState

        then()
        assertTrue(state.day(tomorrow).isSelected)
        assertEquals(
            listOf("10:30".desc()),
            state.slotItems().filter {
                it.isSelected
            }.map { it.time },
        )
        assertTrue(state.continueButton.isEnabled)
    }

    @Test
    fun `leaves out an approved time that is no longer free`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.preparation.value = fixture.preparation.value.copy(
            slotStart = slot(tomorrow, LocalTime(16, 0)).start,
        )

        whenn()
        val state = fixture.sut().uiState

        then()
        assertTrue(state.day(tomorrow).isSelected)
        assertTrue(state.slotItems().none { it.isSelected })
        assertFalse(state.continueButton.isEnabled)
    }

    @Test
    fun `saves the picked time and opens the review`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState
        state.slotItem(LocalTime(13, 0)).onClick()

        whenn()
        state.continueButton.onClick?.invoke()

        then()
        verifySuspend { fixture.setBookingSlot(businessId, slot(today, LocalTime(13, 0)).start) }
        assertEquals(
            listOf<BookingDateTimeDestinations>(BookingDateTimeDestinations.Review(businessId)),
            state.navigation.navigationDestination,
        )
    }

    @Test
    fun `stays on the step when saving the time fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.setBookingSlot(any(), any()) } throws TestException()
        val state = fixture.sut().uiState
        state.slotItem(LocalTime(13, 0)).onClick()

        whenn()
        state.continueButton.onClick?.invoke()

        then()
        assertTrue(state.navigation.navigationDestination.isEmpty())
        fixture.errorMapper.assertMappedSingle(TestException::class)
        state.notifications.assertSingle<PresentationNotification.GlobalMessage>()
    }

    @Test
    fun `shows a failed load inline and loads again on retry`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.error = TestException()
        val state = fixture.sut().uiState
        val error = assertNotNull(state.slots.errorState)
        fixture.getBookingSlots.error = null

        whenn()
        error.onRetryClick()

        then()
        assertEquals(2, fixture.getBookingSlots.requests.size)
        assertNull(state.slots.errorState)
        assertEquals(
            listOf("09:15", "13:00", "18:15").map {
                it.desc()
            },
            state.slotItems().map { it.time },
        )
        assertTrue(state.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `says the business takes no online bookings when booking is unavailable`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.error = GetBookingSlots.Error.BookingUnavailable()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertNull(state.slots.errorState)
        assertFalse(state.slots.isInitialLoading)
        assertEquals(
            BookingRes.strings.booking_date_time_unavailable.format("Studio Lumen"),
            state.slots.emptyState?.label,
        )
    }

    @Test
    fun `says the business is not taking online bookings when it paused them`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.error = GetBookingSlots.Error.OnlineBookingPaused()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertNull(state.slots.errorState)
        assertFalse(state.slots.isInitialLoading)
        assertTrue(state.slots.items.isEmpty())
        assertEquals(
            BookingRes.strings.booking_online_booking_paused.format("Studio Lumen"),
            state.slots.emptyState?.label,
        )
    }

    @Test
    fun `refreshes the business and its specialists when the screen opens`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getBookingTimetable.refresh(businessId) }
    }

    @Test
    fun `waits for the refreshed business when none is saved`() = runUnitTest {
        given()
        val fixture = Fixture(savedTimetable = null)
        val state = fixture.sut().uiState

        whenn()
        fixture.timetable.value = studio

        then()
        assertEquals(1, fixture.getBookingSlots.requests.size)
        assertEquals(
            listOf("09:15", "13:00", "18:15").map {
                it.desc()
            },
            state.slotItems().map { it.time },
        )
    }

    @Test
    fun `shows a failed refresh inline when no business is saved and retries it`() = runUnitTest {
        given()
        val fixture = Fixture(savedTimetable = null)
        everySuspend { fixture.getBookingTimetable.refresh(businessId) } throws TestException()
        val state = fixture.sut().uiState
        val error = assertNotNull(state.slots.errorState)
        everySuspend { fixture.getBookingTimetable.refresh(businessId) } returns Unit

        whenn()
        error.onRetryClick()
        fixture.timetable.value = studio

        then()
        assertFalse(state.slots.isInitialLoading)
        verifySuspend(VerifyMode.exactly(2)) { fixture.getBookingTimetable.refresh(businessId) }
        assertNull(state.slots.errorState)
        assertEquals(3, state.slotItems().size)
    }

    @Test
    fun `keeps the saved business on screen when its refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getBookingTimetable.refresh(businessId) } throws TestException()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertNull(state.slots.errorState)
        assertEquals(3, state.slotItems().size)
        assertTrue(state.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `leaves the booking when the business is not found`() = runUnitTest {
        given()
        val fixture = Fixture(savedTimetable = null)
        everySuspend { fixture.getBookingTimetable.refresh(businessId) } throws
            GetBookingTimetable.Error.BusinessNotFound()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(
            listOf<BookingDateTimeDestinations>(BookingDateTimeDestinations.Leave),
            state.navigation.navigationDestination,
        )
    }

    @Test
    fun `leaves the booking when the picked services or specialist are missing`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.getBookingSlots.error = GetBookingSlots.Error.SelectionInvalid()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(
            listOf<BookingDateTimeDestinations>(BookingDateTimeDestinations.Leave),
            state.navigation.navigationDestination,
        )
        assertNull(state.slots.errorState)
    }

    @Test
    fun `goes back from the native back button`() = runUnitTest {
        given()
        val fixture = Fixture()
        val state = fixture.sut().uiState

        whenn()
        state.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<BookingDateTimeDestinations>(BookingDateTimeDestinations.Back),
            state.navigation.navigationDestination,
        )
        verifySuspend(VerifyMode.exactly(0)) { fixture.setBookingSlot(any(), any()) }
    }
}
