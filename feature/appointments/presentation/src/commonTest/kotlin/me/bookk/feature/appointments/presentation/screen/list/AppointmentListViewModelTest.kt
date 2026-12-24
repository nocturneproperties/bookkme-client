package me.bookk.feature.appointments.presentation.screen.list

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.domain.entity.BookingReference
import me.bookk.core.domain.pagination.Page
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.core.presentation.date.today
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.icon.add
import me.bookk.designsystem.resources.icon.calendar
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertEmpty
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.GetAppointmentsForBusiness
import me.bookk.feature.appointments.domain.api.GetAssignedAppointmentRequests
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.ObservePushedScheduleDay
import me.bookk.feature.appointments.domain.api.ResumeOnlineBooking
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.domain.api.entity.CurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.PriceAdjustment
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import me.bookk.feature.appointments.presentation.FakeAppointmentsStateFactory
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AppointmentListViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class Fixture {
        val businessId = Uuid.random()
        val employeeId = Uuid.random()
        val currentBusiness = MutableStateFlow<CurrentBusiness?>(
            CurrentBusiness(
                id = businessId,
                employeeId = employeeId,
                canViewAppointments = true,
            ),
        )
        val appointments = MutableStateFlow<List<Appointment>>(emptyList())
        val requests = MutableStateFlow<List<AppointmentRequest>>(emptyList())
        var cachedBusiness: CurrentBusiness? = null
        val observeCurrentBusiness = mock<ObserveCurrentBusiness> {
            every { invoke() } returns currentBusiness
            every { snapshot() } calls { cachedBusiness }
        }
        val getAppointmentsForBusiness = mock<GetAppointmentsForBusiness> {
            every { flow(any(), any()) } returns appointments
            everySuspend { refresh(any(), any(), any()) } returns emptyList()
        }
        val getAssignedAppointmentRequests = mock<GetAssignedAppointmentRequests> {
            every { flow(any()) } returns requests
            everySuspend { refresh(any()) } returns Page(emptyList(), nextCursor = null)
        }
        val settings = MutableStateFlow<AppointmentSettings?>(null)
        val getAppointmentSettings = mock<GetAppointmentSettings> {
            every { flow(any()) } returns settings
        }
        val resumeOnlineBooking = mock<ResumeOnlineBooking> {
            everySuspend { invoke(any()) } returns Unit
        }
        val errorMapper = FakeErrorMapper()
        val pushedScheduleDay = FakePushedScheduleDay()

        fun cacheSettings(onlineBookingPaused: Boolean, canEdit: Boolean = true) {
            settings.value = AppointmentSettings.stub(businessId).copy(
                onlineBookingPaused = onlineBookingPaused,
                permissions = ResourcePermission(view = true, update = canEdit),
            )
        }

        fun sut() = AppointmentListViewModel(
            observeCurrentBusiness = observeCurrentBusiness,
            getAppointmentsForBusiness = getAppointmentsForBusiness,
            getAssignedAppointmentRequests = getAssignedAppointmentRequests,
            observePushedScheduleDay = pushedScheduleDay,
            getAppointmentSettings = getAppointmentSettings,
            resumeOnlineBooking = resumeOnlineBooking,
            dateLocalizer = FakeDateLocalizer(),
            clock = FixedClock,
            stateFactory = FakeAppointmentsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )

        fun editableAppointment() = Appointment.stub(date = LocalDateTime(2026, 11, 21, 10, 0))
    }

    private object FixedClock : Clock {
        override fun now(): Instant = Instant.parse("2026-11-20T12:00:00Z")
    }

    @Test
    fun `hides new appointment from the cached business before it loads`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.cachedBusiness = CurrentBusiness(
            id = fixture.businessId,
            employeeId = fixture.employeeId,
            canViewAppointments = false,
        )
        fixture.currentBusiness.value = null

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(listOf(ImageDesc.calendar), sut.uiState.appBar.actions.items.map { it.icon })
    }

    @Test
    fun `refreshes todays appointments of the current employee on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend {
            fixture.getAppointmentsForBusiness.refresh(
                fixture.businessId,
                LocalDate.today(),
                fixture.employeeId,
            )
        }
    }

    @Test
    fun `observes cached appointments of the current employee`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verify { fixture.getAppointmentsForBusiness.flow(LocalDate.today(), fixture.employeeId) }
    }

    @Test
    fun `does not load appointments when the caller is not an employee of the current business`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.currentBusiness.value = CurrentBusiness(
                id = fixture.businessId,
                employeeId = null,
                canViewAppointments = true,
            )

            whenn()
            fixture.sut()

            then()
            verify(VerifyMode.not) { fixture.getAppointmentsForBusiness.flow(any(), any()) }
            verifySuspend(VerifyMode.not) {
                fixture.getAppointmentsForBusiness.refresh(any(), any(), any())
            }
        }

    @Test
    fun `shows an empty list when the caller is not an employee of the current business`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.currentBusiness.value = CurrentBusiness(
                id = fixture.businessId,
                employeeId = null,
                canViewAppointments = true,
            )

            whenn()
            val sut = fixture.sut()
            advanceUntilIdle()

            then()
            assertTrue(sut.uiState.appointments.items.isEmpty())
            assertFalse(sut.uiState.appointments.isInitialLoading)
        }

    @Test
    fun `shows the regular empty state when the caller can view appointments`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_list_empty.desc(),
            sut.uiState.appointments.emptyState?.label,
        )
    }

    @Test
    fun `shows the regular empty state before the current business is known`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.currentBusiness.value = null

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_list_empty.desc(),
            sut.uiState.appointments.emptyState?.label,
        )
    }

    private fun AppointmentListViewModel.actionDescriptions(): List<Any> {
        return uiState.appBar.actions.items.map { it.contentDescription }
    }

    @Test
    fun `shows the calendar icon on pick date and the add icon on new appointment`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        assertEquals(
            listOf(ImageDesc.calendar, ImageDesc.add),
            sut.uiState.appBar.actions.items.map { it.icon },
        )
    }

    @Test
    fun `offers new appointment action when the caller can view appointments`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        assertEquals(
            listOf<Any>(
                AppointmentsRes.strings.appointments_pick_date.desc(),
                DesignSystem.strings.action_new.desc(),
            ),
            sut.actionDescriptions(),
        )
    }

    @Test
    fun `hides new appointment action without permission to view appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.currentBusiness.value = CurrentBusiness(
            id = fixture.businessId,
            employeeId = fixture.employeeId,
            canViewAppointments = false,
        )

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        assertEquals(
            listOf<Any>(AppointmentsRes.strings.appointments_pick_date.desc()),
            sut.actionDescriptions(),
        )
    }

    @Test
    fun `restores create action after switching to a business with appointment access`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.currentBusiness.value = CurrentBusiness(
                id = fixture.businessId,
                employeeId = fixture.employeeId,
                canViewAppointments = false,
            )
            val sut = fixture.sut()
            advanceUntilIdle()

            whenn()
            fixture.currentBusiness.value = CurrentBusiness(
                id = Uuid.random(),
                employeeId = fixture.employeeId,
                canViewAppointments = true,
            )
            advanceUntilIdle()

            then()
            assertEquals(
                listOf<Any>(
                    AppointmentsRes.strings.appointments_pick_date.desc(),
                    DesignSystem.strings.action_new.desc(),
                ),
                sut.actionDescriptions(),
            )
        }

    @Test
    fun `shows no permission message when the caller cannot view appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.currentBusiness.value = CurrentBusiness(
            id = fixture.businessId,
            employeeId = fixture.employeeId,
            canViewAppointments = false,
        )

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_no_permission.desc(),
            sut.uiState.appointments.emptyState?.label,
        )
        assertTrue(sut.uiState.appointments.items.isEmpty())
        assertFalse(sut.uiState.appointments.isInitialLoading)
    }

    @Test
    fun `does not load appointments without permission to view them`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.currentBusiness.value = CurrentBusiness(
            id = fixture.businessId,
            employeeId = fixture.employeeId,
            canViewAppointments = false,
        )

        whenn()
        fixture.sut()
        advanceUntilIdle()

        then()
        verify(VerifyMode.not) { fixture.getAppointmentsForBusiness.flow(any(), any()) }
        verifySuspend(VerifyMode.not) {
            fixture.getAppointmentsForBusiness.refresh(any(), any(), any())
        }
    }

    @Test
    fun `restores empty state after switching to a business with appointment access`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.currentBusiness.value = CurrentBusiness(
                id = fixture.businessId,
                employeeId = fixture.employeeId,
                canViewAppointments = false,
            )
            val sut = fixture.sut()
            advanceUntilIdle()

            whenn()
            fixture.currentBusiness.value = CurrentBusiness(
                id = Uuid.random(),
                employeeId = fixture.employeeId,
                canViewAppointments = true,
            )
            advanceUntilIdle()

            then()
            assertEquals(
                AppointmentsRes.strings.appointments_list_empty.desc(),
                sut.uiState.appointments.emptyState?.label,
            )
        }

    @Test
    fun `loads the new employee's appointments when the current business changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val otherBusinessId = Uuid.random()
        val otherEmployeeId = Uuid.random()
        fixture.sut()

        whenn()
        fixture.currentBusiness.value = CurrentBusiness(
            id = otherBusinessId,
            employeeId = otherEmployeeId,
            canViewAppointments = true,
        )

        then()
        verifySuspend {
            fixture.getAppointmentsForBusiness.refresh(
                otherBusinessId,
                LocalDate.today(),
                otherEmployeeId,
            )
        }
        verify { fixture.getAppointmentsForBusiness.flow(LocalDate.today(), otherEmployeeId) }
    }

    @Test
    fun `refreshes requests of current business on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getAssignedAppointmentRequests.refresh(fixture.businessId) }
    }

    @Test
    fun `shows cached pending request count`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.requests.value = List(3) { AppointmentRequest.stub() }

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_requests_count.format(3),
            sut.uiState.requestsButton.text,
        )
    }

    @Test
    fun `ignores request count failure`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAssignedAppointmentRequests.refresh(any()) } throws
            TestException()

        whenn()
        val sut = fixture.sut()

        then()
        sut.uiState.notifications.assertEmpty()
    }

    @Test
    fun `renders cached appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointment = Appointment.stub(date = LocalDateTime(2030, 1, 1, 10, 0))
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.appointments.value = listOf(appointment)

        then()
        val item = sut.uiState.appointments.items.single()
        assertEquals(appointment.client.fullName, item.clientName)
        assertEquals("10:00", item.scheduledAt)
    }

    @Test
    fun `lists earlier appointments first`() = runUnitTest {
        given()
        val fixture = Fixture()
        val late = Appointment.stub(date = LocalDateTime(2030, 1, 1, 15, 30))
        val early = Appointment.stub(date = LocalDateTime(2030, 1, 1, 9, 0))
        val middle = Appointment.stub(date = LocalDateTime(2030, 1, 1, 12, 15))
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.appointments.value = listOf(late, early, middle)

        then()
        assertEquals(
            listOf("09:00", "12:15", "15:30"),
            sut.uiState.appointments.items.map { it.scheduledAt },
        )
    }

    @Test
    fun `shows booked services and their total for an appointment without adjustment`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val appointment = Appointment.stub()
                .copy(
                    services = listOf(service("Haircut", 100.0), service("Beard", 50.0)),
                )
            val sut = fixture.sut()
            advanceUntilIdle()

            whenn()
            fixture.appointments.value = listOf(appointment)

            then()
            val item = sut.uiState.appointments.items.single()
            assertEquals("Haircut, Beard", item.serviceName)
            assertEquals(Money(150.0, Money.SupportedCurrency.USD).toString(), item.earnings)
        }

    @Test
    fun `shows adjusted price for an appointment with a price adjustment`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointment = Appointment.stub()
            .copy(
                services = listOf(service("Haircut", 100.0)),
                priceAdjustment = PriceAdjustment(
                    additionalServices = emptyList(),
                    price = Money(80.0, Money.SupportedCurrency.USD),
                    reason = "Discount",
                ),
            )
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.appointments.value = listOf(appointment)

        then()
        val item = sut.uiState.appointments.items.single()
        assertEquals("Haircut", item.serviceName)
        assertEquals(Money(80.0, Money.SupportedCurrency.USD).toString(), item.earnings)
    }

    @Test
    fun `shows adjusted services instead of booked ones`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointment = Appointment.stub()
            .copy(
                services = listOf(service("Haircut", 100.0)),
                priceAdjustment = PriceAdjustment(
                    additionalServices =
                    listOf(service("Haircut", 100.0), service("Coloring", 200.0)),
                    price = Money(300.0, Money.SupportedCurrency.USD),
                    reason = null,
                ),
            )
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.appointments.value = listOf(appointment)

        then()
        val item = sut.uiState.appointments.items.single()
        assertEquals("Haircut, Coloring", item.serviceName)
        assertEquals(Money(300.0, Money.SupportedCurrency.USD).toString(), item.earnings)
    }

    @Test
    fun `marks completed appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointment = Appointment.stub().copy(status = AppointmentStatus.COMPLETED)
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.appointments.value = listOf(appointment)

        then()
        val mark = assertNotNull(sut.uiState.appointments.items.single().completedMark)
        assertEquals(AppointmentsRes.strings.appointments_status_completed.desc(), mark.label)
        assertEquals(ColorToken.Success, mark.color)
    }

    @Test
    fun `does not mark appointments that are not completed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointments = listOf(
            AppointmentStatus.SCHEDULED,
            AppointmentStatus.CANCELLED,
            AppointmentStatus.NO_SHOW,
            AppointmentStatus.UNRESOLVED,
        )
            .map { Appointment.stub().copy(status = it) }
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.appointments.value = appointments

        then()
        assertTrue(sut.uiState.appointments.items.all { it.completedMark == null })
    }

    private fun service(name: String, price: Double) = ServiceSnapshot.stub()
        .copy(
            name = name,
            price = Money(price, Money.SupportedCurrency.USD),
        )

    @Test
    fun `loads appointments for newly picked date`() = runUnitTest {
        given()
        val fixture = Fixture()
        val tomorrow = LocalDate.today().plus(1, DateTimeUnit.DAY)
        val sut = fixture.sut()

        whenn()
        sut.uiState.datePicker.onDatePicked?.invoke(tomorrow)

        then()
        verifySuspend {
            fixture.getAppointmentsForBusiness.refresh(
                fixture.businessId,
                tomorrow,
                fixture.employeeId,
            )
        }
        assertEquals(tomorrow, sut.uiState.datePicker.pickedDate)
        assertEquals(7, sut.uiState.weeks.current.size)
        assertTrue(sut.uiState.weeks.current.any { it.date == tomorrow })
    }

    @Test
    fun `shows the day of a pushed summary of the current business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val pushed = LocalDate.today().plus(1, DateTimeUnit.DAY)
        val sut = fixture.sut()

        whenn()
        fixture.pushedScheduleDay.push(fixture.businessId, pushed)

        then()
        assertEquals(pushed, sut.uiState.datePicker.pickedDate)
        assertEquals(pushed, sut.uiState.weeks.current.single { it.isSelected }.date)
        verifySuspend {
            fixture.getAppointmentsForBusiness.refresh(
                fixture.businessId,
                pushed,
                fixture.employeeId,
            )
        }
    }

    @Test
    fun `consumes the pushed day once it is shown`() = runUnitTest {
        given()
        val fixture = Fixture()
        val pushed = LocalDate.today().plus(1, DateTimeUnit.DAY)
        fixture.sut()

        whenn()
        fixture.pushedScheduleDay.push(fixture.businessId, pushed)

        then()
        assertEquals(listOf(fixture.businessId to pushed), fixture.pushedScheduleDay.consumed)
    }

    @Test
    fun `shows the pushed day once the dashboard switches to its business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val otherBusinessId = Uuid.random()
        val pushed = LocalDate.today().plus(2, DateTimeUnit.DAY)
        val sut = fixture.sut()
        fixture.pushedScheduleDay.push(otherBusinessId, pushed)

        whenn()
        fixture.currentBusiness.value = CurrentBusiness(
            id = otherBusinessId,
            employeeId = fixture.employeeId,
            canViewAppointments = true,
        )

        then()
        assertEquals(pushed, sut.uiState.datePicker.pickedDate)
    }

    @Test
    fun `keeps the picked day when the pushed day is of another business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.pushedScheduleDay.push(Uuid.random(), LocalDate.today().plus(1, DateTimeUnit.DAY))

        then()
        assertEquals(LocalDate.today(), sut.uiState.weeks.current.single { it.isSelected }.date)
        assertTrue(fixture.pushedScheduleDay.consumed.isEmpty())
    }

    @Test
    fun `does not reload when the same date is picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.datePicker.onDatePicked?.invoke(LocalDate.today())

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAppointmentsForBusiness.refresh(any(), any(), any())
        }
    }

    @Test
    fun `marks today in week strip`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(LocalDate.today(), sut.uiState.weeks.current.single { it.isToday }.date)
    }

    @Test
    fun `marks the picked day in week strip`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(LocalDate.today(), sut.uiState.weeks.current.single { it.isSelected }.date)
    }

    @Test
    fun `shows the weeks before and after the picked one with the same weekday picked`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val today = LocalDate.today()

            whenn()
            val weeks = fixture.sut().uiState.weeks

            then()
            val weekAgo = today.minus(7, DateTimeUnit.DAY)
            val weekLater = today.plus(7, DateTimeUnit.DAY)
            assertEquals(weekOf(weekAgo), weeks.previous.orEmpty().map { it.date })
            assertEquals(weekOf(weekLater), weeks.next.orEmpty().map { it.date })
            assertEquals(weekAgo, weeks.previous.orEmpty().single { it.isSelected }.date)
            assertEquals(weekLater, weeks.next.orEmpty().single { it.isSelected }.date)
        }

    @Test
    fun `moves the picked day a week forward on next week`() = runUnitTest {
        given()
        val fixture = Fixture()
        val weekLater = LocalDate.today().plus(7, DateTimeUnit.DAY)
        val sut = fixture.sut()

        whenn()
        sut.uiState.onNextWeek()

        then()
        assertEquals(weekLater, sut.uiState.datePicker.pickedDate)
        assertEquals(weekOf(weekLater), sut.uiState.weeks.current.map { it.date })
        verifySuspend {
            fixture.getAppointmentsForBusiness.refresh(
                fixture.businessId,
                weekLater,
                fixture.employeeId,
            )
        }
    }

    @Test
    fun `moves the picked day a week back on previous week`() = runUnitTest {
        given()
        val fixture = Fixture()
        val weekAgo = LocalDate.today().minus(7, DateTimeUnit.DAY)
        val sut = fixture.sut()

        whenn()
        sut.uiState.onPreviousWeek()

        then()
        assertEquals(weekAgo, sut.uiState.datePicker.pickedDate)
        assertEquals(weekOf(weekAgo), sut.uiState.weeks.current.map { it.date })
        verifySuspend {
            fixture.getAppointmentsForBusiness.refresh(
                fixture.businessId,
                weekAgo,
                fixture.employeeId,
            )
        }
    }

    private fun weekOf(date: LocalDate): List<LocalDate> {
        val start = date.startOfWeek()
        return (0 until 7).map { start.plus(it, DateTimeUnit.DAY) }
    }

    @Test
    fun `navigates to create appointment for current business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.appBar.actions.items[1].onClick()

        then()
        assertEquals(
            listOf<AppointmentListDestinations>(
                AppointmentListDestinations.CreateAppointment(fixture.businessId),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `opens date picker from app bar`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.actions.items[0].onClick()

        then()
        assertTrue(sut.uiState.datePicker.isDatePickerVisible)
    }

    @Test
    fun `opens requests on requests button click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.requestsButton.onClick?.invoke()

        then()
        assertEquals(
            listOf<AppointmentListDestinations>(AppointmentListDestinations.Requests),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `opens details as editable when the business may update appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.currentBusiness.value = fixture.currentBusiness.value?.copy(
            canUpdateAppointments = true,
        )
        val appointment = fixture.editableAppointment()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.appointments.value = listOf(appointment)

        whenn()
        sut.uiState.appointments.items.single().onItemClick()

        then()
        assertEquals(
            listOf<AppointmentListDestinations>(
                AppointmentListDestinations.AppointmentDetails(
                    appointment.id,
                    null,
                    canEdit = true,
                ),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `opens details as not editable for another employee without the update permission`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val appointment = fixture.editableAppointment()
            val sut = fixture.sut()
            advanceUntilIdle()
            fixture.appointments.value = listOf(appointment)

            whenn()
            sut.uiState.appointments.items.single().onItemClick()

            then()
            assertEquals(
                listOf<AppointmentListDestinations>(
                    AppointmentListDestinations.AppointmentDetails(
                        appointment.id,
                        null,
                        canEdit = false,
                    ),
                ),
                sut.uiState.navigation.navigationDestination,
            )
        }

    @Test
    fun `navigates to appointment details with its booking reference on item click`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val appointment = Appointment.stub().copy(reference = BookingReference(4829137))
            val sut = fixture.sut()
            advanceUntilIdle()
            fixture.appointments.value = listOf(appointment)

            whenn()
            sut.uiState.appointments.items.single().onItemClick()

            then()
            assertEquals(
                listOf<AppointmentListDestinations>(
                    AppointmentListDestinations.AppointmentDetails(
                        appointment.id,
                        4829137,
                        canEdit = false,
                    ),
                ),
                sut.uiState.navigation.navigationDestination,
            )
        }

    @Test
    fun `shows mapped error when appointment observation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getAppointmentsForBusiness.flow(any(), any()) } returns
            failOnceThenSuspend()

        whenn()
        fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `says online booking is paused while the current business paused it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cacheSettings(onlineBookingPaused = true)

        then()
        assertTrue(sut.uiState.isOnlineBookingPaused)
        assertEquals(
            AppointmentsRes.strings.appointments_online_booking_paused.desc(),
            sut.uiState.onlineBookingPausedText,
        )
    }

    @Test
    fun `says nothing about online booking while it is on`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cacheSettings(onlineBookingPaused = false)

        then()
        assertFalse(sut.uiState.isOnlineBookingPaused)
    }

    @Test
    fun `hides the paused notice once online booking is back on`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cacheSettings(onlineBookingPaused = true)

        whenn()
        fixture.cacheSettings(onlineBookingPaused = false)

        then()
        assertFalse(sut.uiState.isOnlineBookingPaused)
    }

    @Test
    fun `offers resume to people who may edit appointment settings`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cacheSettings(onlineBookingPaused = true, canEdit = true)

        then()
        assertTrue(sut.uiState.isResumeOnlineBookingVisible)
        assertEquals(
            AppointmentsRes.strings.appointments_online_booking_resume.desc(),
            sut.uiState.resumeOnlineBooking.text,
        )
    }

    @Test
    fun `hides resume from people who may not edit appointment settings`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cacheSettings(onlineBookingPaused = true, canEdit = false)

        then()
        assertFalse(sut.uiState.isResumeOnlineBookingVisible)
    }

    @Test
    fun `resumes online booking of the current business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cacheSettings(onlineBookingPaused = true)

        whenn()
        sut.uiState.resumeOnlineBooking.onClick?.invoke()

        then()
        verifySuspend { fixture.resumeOnlineBooking(fixture.businessId) }
        assertFalse(sut.uiState.resumeOnlineBooking.isLoading)
    }

    @Test
    fun `plays success haptic when online booking is resumed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cacheSettings(onlineBookingPaused = true)

        whenn()
        sut.uiState.resumeOnlineBooking.onClick?.invoke()

        then()
        assertEquals(
            listOf(PresentationNotification.SuccessHaptic),
            sut.uiState.notifications.presentationNotification,
        )
    }

    @Test
    fun `does not play success haptic when resuming online booking fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.resumeOnlineBooking(any()) } throws TestException()
        val sut = fixture.sut()
        fixture.cacheSettings(onlineBookingPaused = true)

        whenn()
        sut.uiState.resumeOnlineBooking.onClick?.invoke()

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.uiState.resumeOnlineBooking.isLoading)
    }
}

private class FakePushedScheduleDay : ObservePushedScheduleDay {
    private val pushed = MutableStateFlow<Pair<Uuid, LocalDate>?>(null)
    val consumed = mutableListOf<Pair<Uuid, LocalDate>>()

    fun push(businessId: Uuid, date: LocalDate) {
        pushed.value = businessId to date
    }

    override fun invoke(businessId: Uuid): Flow<LocalDate> {
        return pushed.filterNotNull()
            .filter { it.first == businessId }
            .map { it.second }
    }

    override fun consume(businessId: Uuid, date: LocalDate) {
        consumed += businessId to date
        pushed.compareAndSet(businessId to date, null)
    }
}
