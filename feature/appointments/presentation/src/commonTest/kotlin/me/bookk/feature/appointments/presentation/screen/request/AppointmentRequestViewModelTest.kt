package me.bookk.feature.appointments.presentation.screen.request

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.calls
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
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import library.money.api.Money
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.domain.entity.BookingReference
import me.bookk.core.domain.pagination.Page
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.resources.toStringDesc
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.feature.appointments.domain.api.ApproveAppointmentRequest
import me.bookk.feature.appointments.domain.api.DeclineAppointmentRequest
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.GetAssignedAppointmentRequests
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.ClientSnapshot
import me.bookk.feature.appointments.domain.api.entity.CurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import me.bookk.feature.appointments.presentation.FakeAppointmentsStateFactory
import me.bookk.feature.business.domain.api.entity.WorkHour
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

class AppointmentRequestViewModelTest {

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
        val requests = MutableStateFlow<List<AppointmentRequest>>(emptyList())
        val getAssignedAppointmentRequests = mock<GetAssignedAppointmentRequests> {
            every { flow(any()) } returns requests
            everySuspend { refresh(any()) } returns Page(emptyList(), nextCursor = null)
        }
        val approveAppointmentRequest = mock<ApproveAppointmentRequest>()
        val declineAppointmentRequest = mock<DeclineAppointmentRequest>()
        val settings = MutableStateFlow<AppointmentSettings?>(
            AppointmentSettings.stub(businessId).copy(inBetweenBreakInMinutes = 15),
        )
        val getAppointmentSettings = mock<GetAppointmentSettings> {
            every { flow(any()) } returns settings
            everySuspend { refresh(any()) } returns AppointmentSettings.stub(businessId)
        }
        val currentBusiness = MutableStateFlow<CurrentBusiness?>(business(businessId))
        val observeCurrentBusiness = mock<ObserveCurrentBusiness> {
            every { invoke() } returns currentBusiness
        }
        val clock = object : Clock {
            override fun now(): Instant = instantAt(LocalDateTime(2030, 1, 1, 12, 0))
        }
        val errorMapper = FakeErrorMapper()

        fun sut() = AppointmentRequestViewModel(
            getAssignedAppointmentRequests = getAssignedAppointmentRequests,
            getAppointmentSettings = getAppointmentSettings,
            approveAppointmentRequest = approveAppointmentRequest,
            declineAppointmentRequest = declineAppointmentRequest,
            observeCurrentBusiness = observeCurrentBusiness,
            clock = clock,
            stateFactory = FakeAppointmentsStateFactory(),
            dateLocalizer = FakeDateLocalizer(),
            vmArgs = VmArgs(errorMapper),
        )

        fun business(id: Uuid, canUpdateAppointments: Boolean = true): CurrentBusiness {
            return CurrentBusiness(
                id = id,
                employeeId = null,
                canViewAppointments = true,
                canUpdateAppointments = canUpdateAppointments,
            )
        }

        fun requestAt(hour: Int): AppointmentRequest {
            return AppointmentRequest.stub(
                businessId = businessId,
                date = instantAt(LocalDateTime(2030, 1, 2, hour, 0)),
            )
        }

        fun AppointmentRequest.blockedAt(hour: Int, minute: Int): AppointmentRequest {
            val appointment = Appointment.stub(
                businessId = businessId,
                date = LocalDateTime(2030, 1, 2, hour, minute),
            ).copy(
                employee = employee,
                client = ClientSnapshot.stub().copy(fullName = "Maria Shevchenko"),
                reference = BookingReference(4829137),
            )
            return copy(conflicts = listOf(appointment))
        }

        fun approvesEveryRequest() {
            everySuspend { approveAppointmentRequest(any()) } calls {
                requests.value = emptyList()
                Appointment.stub()
            }
        }

        fun declinesEveryRequest() {
            everySuspend { declineAppointmentRequest(any(), any(), any()) } calls {
                requests.value = emptyList()
            }
        }

        private fun instantAt(date: LocalDateTime): Instant {
            return date.toInstant(TimeZone.currentSystemDefault())
        }
    }

    private suspend fun kotlinx.coroutines.test.TestScope.presentedSutWith(
        fixture: Fixture,
        vararg requests: AppointmentRequest,
    ): AppointmentRequestViewModel {
        val sut = fixture.sut()
        sut.onViewPresented()
        advanceUntilIdle()
        fixture.requests.value = requests.toList()
        return sut
    }

    @Test
    fun `refreshes requests of current business when created`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getAssignedAppointmentRequests.refresh(fixture.businessId) }
    }

    @Test
    fun `reloads requests of the new business when the business changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val otherBusinessId = Uuid.random()
        fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.currentBusiness.value = fixture.business(otherBusinessId)
        advanceUntilIdle()

        then()
        verifySuspend { fixture.getAssignedAppointmentRequests.refresh(otherBusinessId) }
    }

    @Test
    fun `does not reload requests when the screen is presented again`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        sut.onViewPresented()
        sut.onViewPresented()
        advanceUntilIdle()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAssignedAppointmentRequests.refresh(fixture.businessId)
        }
    }

    @Test
    fun `offers more requests when the first page has more`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAssignedAppointmentRequests.refresh(any()) } returns
            Page(listOf(AppointmentRequest.stub()), nextCursor = "after-1")

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        assertNotNull(sut.uiState.requests.loadMore)
    }

    @Test
    fun `offers no more requests when the first page is the last`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.uiState.requests.loadMore)
    }

    @Test
    fun `loads the page after the first one for the current business at the end of the list`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.getAssignedAppointmentRequests.refresh(any()) } returns
                Page(listOf(AppointmentRequest.stub()), nextCursor = "after-1")
            everySuspend { fixture.getAssignedAppointmentRequests.loadMore(any(), any()) } returns
                Page(emptyList(), nextCursor = null)
            val sut = fixture.sut()
            advanceUntilIdle()

            whenn()
            sut.uiState.requests.loadMore?.invoke()

            then()
            verifySuspend {
                fixture.getAssignedAppointmentRequests.loadMore(fixture.businessId, "after-1")
            }
            assertNull(sut.uiState.requests.loadMore)
        }

    private fun service(name: String, minutes: Int, group: String = "Hair"): ServiceSnapshot {
        return ServiceSnapshot(
            Uuid.random(),
            name,
            Uuid.fromLongs(0L, group.hashCode().toLong()),
            group,
            Money(1000L, Money.SupportedCurrency.UAH),
            minutes.minutes,
        )
    }

    private fun client(fullName: String): ClientSnapshot {
        return ClientSnapshot.stub().copy(fullName = fullName)
    }

    @Test
    fun `renders the client and the services of a request`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = AppointmentRequest.stub().copy(
            client = client("Anna Kowalska"),
            services = listOf(service("Haircut", 45), service("Coloring", 90)),
        )

        whenn()
        val sut = presentedSutWith(fixture, request)

        then()
        val item = sut.uiState.requests.items.single()
        assertEquals(request.id.toString(), item.id)
        assertEquals("Anna Kowalska", item.clientName)
        assertEquals("Hair: Haircut, Coloring", item.services)
    }

    @Test
    fun `lists the services of each group on a line of their own`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = AppointmentRequest.stub().copy(
            services = listOf(
                service("Haircut", 45, group = "Hair"),
                service("Manicure", 60, group = "Nails"),
                service("Coloring", 90, group = "Hair"),
            ),
        )

        whenn()
        val sut = presentedSutWith(fixture, request)

        then()
        assertEquals(
            "Hair: Haircut, Coloring\nNails: Manicure",
            sut.uiState.requests.items.single().services,
        )
    }

    @Test
    fun `lists services without a group name by their names only`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = AppointmentRequest.stub().copy(
            services = listOf(
                service("Haircut", 45, group = ""),
                service("Coloring", 90, group = ""),
            ),
        )

        whenn()
        val sut = presentedSutWith(fixture, request)

        then()
        assertEquals("Haircut, Coloring", sut.uiState.requests.items.single().services)
    }

    @Test
    fun `renders the total price and length on one line`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = AppointmentRequest.stub().copy(
            services = listOf(service("Haircut", 45), service("Coloring", 90)),
        )

        whenn()
        val sut = presentedSutWith(fixture, request)

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_request_total.format(
                request.total,
                135.minutes.toStringDesc(),
            ),
            sut.uiState.requests.items.single().total,
        )
    }

    @Test
    fun `shows the note only on a request the client left one with`() = runUnitTest {
        given()
        val fixture = Fixture()
        val withNote = AppointmentRequest.stub().copy(note = "Window")
        val withoutNote = AppointmentRequest.stub().copy(note = " ")

        whenn()
        val sut = presentedSutWith(fixture, withNote, withoutNote)

        then()
        assertEquals(listOf("Window", null), sut.uiState.requests.items.map { it.note })
    }

    @Test
    fun `renders date with start and end time of all services`() = runUnitTest {
        given()
        val fixture = Fixture()
        val start = LocalDateTime(2030, 1, 2, 14, 0)
        val request = AppointmentRequest.stub().copy(
            date = start.toInstant(TimeZone.currentSystemDefault()),
            services = listOf(service("Haircut", 45), service("Coloring", 90)),
        )

        whenn()
        val sut = presentedSutWith(fixture, request)

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_request_schedule.format(
                "2030-01-02",
                "14:00",
                "16:15",
            ),
            sut.uiState.requests.items.single().schedule,
        )
    }

    @Test
    fun `shows requests title`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub(), AppointmentRequest.stub())

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_requests.desc(),
            sut.uiState.appBar.title,
        )
    }

    @Test
    fun `navigates back on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<AppointmentRequestDestinations>(AppointmentRequestDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `opens the tapped request`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = AppointmentRequest.stub()
        val sut = presentedSutWith(fixture, request)

        whenn()
        sut.uiState.requests.items.single().onClick()

        then()
        assertEquals(
            listOf<AppointmentRequestDestinations>(
                AppointmentRequestDestinations.Request(request.id),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `says the request was already handled when it is approved again`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws
            ApproveAppointmentRequest.Error.AlreadyDeclined()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_request_handled_error.desc(),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
    }

    @Test
    fun `says the request was already handled when it is declined again`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.declineAppointmentRequest(any(), any(), any()) } throws
            DeclineAppointmentRequest.Error.AlreadyApproved()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())
        sut.uiState.requests.items.single().declineButton.onClick?.invoke()

        whenn()
        sut.uiState.notifications.assertSingle<PresentationNotification.InputMessage>()
            .onConfirm("Busy")

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_request_handled_error.desc(),
            sut.uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.Message>()
                .single()
                .message,
        )
    }

    @Test
    fun `says the employee leaves before the requested time`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws
            ApproveAppointmentRequest.Error.EmployeeLeaving()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_employee_leaving_error.desc(),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
    }

    @Test
    fun `removes request after approval`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = AppointmentRequest.stub()
        fixture.approvesEveryRequest()
        val sut = presentedSutWith(fixture, request)

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        verifySuspend { fixture.approveAppointmentRequest(request.id) }
        assertTrue(sut.uiState.requests.items.isEmpty())
    }

    @Test
    fun `plays success haptic when request is approved`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = AppointmentRequest.stub()
        everySuspend { fixture.approveAppointmentRequest(any()) } returns Appointment.stub()
        val sut = presentedSutWith(fixture, request)

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when approval fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws TestException()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows message when approved slot overlaps`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws
            ApproveAppointmentRequest.Error.AppointmentExists()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(1, sut.uiState.requests.items.size)
        assertFalse(sut.uiState.requests.items.single().approveButton.isLoading)
    }

    @Test
    fun `shows message when request is in the past`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws
            ApproveAppointmentRequest.Error.DateInPast()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
    }

    @Test
    fun `shows message when requested date is not allowed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws
            ApproveAppointmentRequest.Error.DateNotAllowed()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
    }

    @Test
    fun `says the requested time is outside the business hours when no hours come back`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.approveAppointmentRequest(any()) } throws
                ApproveAppointmentRequest.Error.TimeNotAllowed()
            val sut = presentedSutWith(fixture, AppointmentRequest.stub())

            whenn()
            sut.uiState.requests.items.single().approveButton.onClick?.invoke()

            then()
            val message =
                sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
            assertEquals(
                AppointmentsRes.strings.appointments_create_time_error.desc(),
                message.message,
            )
        }

    @Test
    fun `shows the business hours of the day when the requested time is outside them`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.approveAppointmentRequest(any()) } throws
                ApproveAppointmentRequest.Error.TimeNotAllowed(
                    listOf(WorkHour(LocalTime(10, 0), LocalTime(16, 0))),
                )
            val sut = presentedSutWith(fixture, AppointmentRequest.stub())

            whenn()
            sut.uiState.requests.items.single().approveButton.onClick?.invoke()

            then()
            val message =
                sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
            assertEquals(
                AppointmentsRes.strings.appointments_business_hours_error.format("10:00–16:00"),
                message.message,
            )
        }

    @Test
    fun `shows the employee hours of the day when the requested time is outside them`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.approveAppointmentRequest(any()) } throws
                ApproveAppointmentRequest.Error.EmployeeTimeNotAllowed(
                    listOf(
                        WorkHour(LocalTime(9, 0), LocalTime(12, 0)),
                        WorkHour(LocalTime(13, 0), LocalTime(17, 0)),
                    ),
                )
            val sut = presentedSutWith(fixture, AppointmentRequest.stub())

            whenn()
            sut.uiState.requests.items.single().approveButton.onClick?.invoke()

            then()
            val message =
                sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
            assertEquals(
                AppointmentsRes.strings.appointments_employee_hours_error
                    .format("09:00–12:00, 13:00–17:00"),
                message.message,
            )
        }

    @Test
    fun `shows employee day message when employee does not work on requested date`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws
            ApproveAppointmentRequest.Error.EmployeeDateNotAllowed()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            AppointmentsRes.strings.appointments_employee_date_error.desc(),
            message.message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows employee hours message when requested time is outside employee hours`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.approveAppointmentRequest(any()) } throws
                ApproveAppointmentRequest.Error.EmployeeTimeNotAllowed()
            val sut = presentedSutWith(fixture, AppointmentRequest.stub())

            whenn()
            sut.uiState.requests.items.single().approveButton.onClick?.invoke()

            then()
            val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
            assertEquals(
                AppointmentsRes.strings.appointments_employee_time_error.desc(),
                message.message,
            )
            assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
        }

    @Test
    fun `shows suspended message when requested employee is suspended`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws
            ApproveAppointmentRequest.Error.EmployeeSuspended()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            AppointmentsRes.strings.appointments_details_employee_suspended_error.desc(),
            message.message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows not found message when requested employee was removed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws
            ApproveAppointmentRequest.Error.EmployeeNotFound()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            AppointmentsRes.strings.appointments_employee_not_found_error.desc(),
            message.message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows mapped error when approval fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws TestException()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())

        whenn()
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `declines request with entered reason and removes it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = AppointmentRequest.stub(businessId = fixture.businessId)
        fixture.declinesEveryRequest()
        val sut = presentedSutWith(fixture, request)
        sut.uiState.requests.items.single().declineButton.onClick?.invoke()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.InputMessage>()

        whenn()
        dialog.onConfirm("Fully booked")

        then()
        verifySuspend {
            fixture.declineAppointmentRequest(request.id, fixture.businessId, "Fully booked")
        }
        assertTrue(sut.uiState.requests.items.isEmpty())
    }

    @Test
    fun `plays success haptic when request is declined`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = AppointmentRequest.stub()
        everySuspend { fixture.declineAppointmentRequest(any(), any(), any()) } returns Unit
        val sut = presentedSutWith(fixture, request)
        sut.uiState.requests.items.single().declineButton.onClick?.invoke()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.InputMessage>()

        whenn()
        dialog.onConfirm("Fully booked")

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when decline fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.declineAppointmentRequest(any(), any(), any()) } throws
            TestException()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())
        sut.uiState.requests.items.single().declineButton.onClick?.invoke()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.InputMessage>()
        sut.uiState.notifications.removeFirst()

        whenn()
        dialog.onConfirm("reason")

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows mapped error when decline fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.declineAppointmentRequest(any(), any(), any()) } throws
            TestException()
        val sut = presentedSutWith(fixture, AppointmentRequest.stub())
        sut.uiState.requests.items.single().declineButton.onClick?.invoke()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.InputMessage>()
        sut.uiState.notifications.removeFirst()

        whenn()
        dialog.onConfirm("reason")

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertEquals(1, sut.uiState.requests.items.size)
    }

    @Test
    fun `shows mapped error when request observation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getAssignedAppointmentRequests.flow(any()) } returns failOnceThenSuspend()

        whenn()
        fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `refreshes the break of the business with its requests`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getAppointmentSettings.refresh(fixture.businessId) }
    }

    @Test
    fun `keeps the stored requests on screen when the break fails to refresh`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.requests.value = listOf(fixture.requestAt(hour = 14))
        everySuspend { fixture.getAppointmentSettings.refresh(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        assertEquals(1, sut.uiState.requests.items.size)
        assertNull(sut.uiState.requests.bannerError)
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `lists blocked and free requests together in the order they come`() = runUnitTest {
        given()
        val fixture = Fixture()
        val first = fixture.requestAt(hour = 10)
        val blocked = with(fixture) { requestAt(hour = 14).blockedAt(14, 0) }
        val last = fixture.requestAt(hour = 16)

        whenn()
        val sut = presentedSutWith(fixture, first, blocked, last)

        then()
        val items = sut.uiState.requests.items
        assertEquals(listOf(first, blocked, last).map { it.id.toString() }, items.map { it.id })
        assertEquals(listOf(true, false, false), items.map { it.isFirst })
        assertEquals(listOf(false, false, true), items.map { it.isLast })
    }

    @Test
    fun `can approve a request again once its appointment has moved away`() = runUnitTest {
        given()
        val fixture = Fixture()
        val request = fixture.requestAt(hour = 14)
        val sut = presentedSutWith(fixture, with(fixture) { request.blockedAt(14, 0) })

        whenn()
        fixture.requests.value = listOf(with(fixture) { request.blockedAt(17, 0) })

        then()
        val item = sut.uiState.requests.items.single()
        assertNull(item.blockedTime)
        assertTrue(item.approveButton.isVisible)
        assertFalse(item.changeTimeButton.isVisible)
    }

    @Test
    fun `offers to change the time of a blocked request in place of approving it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val waiting = fixture.requestAt(hour = 10)
        val blocked = with(fixture) { requestAt(hour = 14).blockedAt(14, 0) }

        whenn()
        val sut = presentedSutWith(fixture, waiting, blocked)

        then()
        val (waitingItem, blockedItem) = sut.uiState.requests.items
        assertFalse(blockedItem.approveButton.isVisible)
        assertTrue(blockedItem.changeTimeButton.isVisible)
        assertEquals(ColorToken.Error, blockedItem.scheduleColor)
        assertTrue(waitingItem.approveButton.isVisible)
        assertFalse(waitingItem.changeTimeButton.isVisible)
        assertEquals(ColorToken.PrimaryText, waitingItem.scheduleColor)
        assertNull(waitingItem.blockedTime)
    }

    @Test
    fun `opens a blocked request to change its time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val blocked = with(fixture) { requestAt(hour = 14).blockedAt(14, 0) }
        val sut = presentedSutWith(fixture, blocked)

        whenn()
        sut.uiState.requests.items.single().changeTimeButton.onClick?.invoke()

        then()
        assertEquals(
            listOf<AppointmentRequestDestinations>(
                AppointmentRequestDestinations.Request(blocked.id),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `tells the booked time with the client and services of the appointment holding it`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val blocked = with(fixture) { requestAt(hour = 14).blockedAt(14, 15) }

            whenn()
            val sut = presentedSutWith(fixture, blocked)

            then()
            val blockedTime = sut.uiState.requests.items.single().blockedTime
            assertEquals(
                AppointmentsRes.strings.appointments_blocked_taken.format("14:15", "14:45"),
                blockedTime?.title,
            )
            assertEquals(
                AppointmentsRes.strings.appointments_blocked_client.format(
                    "Maria Shevchenko",
                    "Service Name",
                ),
                blockedTime?.details,
            )
        }

    @Test
    fun `tells the break needed after an appointment that ends too close`() = runUnitTest {
        given()
        val fixture = Fixture()
        val blocked = with(fixture) { requestAt(hour = 14).blockedAt(13, 30) }

        whenn()
        val sut = presentedSutWith(fixture, blocked)

        then()
        val blockedTime = sut.uiState.requests.items.single().blockedTime
        assertEquals(
            AppointmentsRes.strings.appointments_blocked_until.format("14:00"),
            blockedTime?.title,
        )
        assertEquals(
            AppointmentsRes.strings.appointments_blocked_break.format(
                "Maria Shevchenko",
                15.minutes.toStringDesc(),
            ),
            blockedTime?.details,
        )
    }

    @Test
    fun `tells when the next appointment starts too close after the request`() = runUnitTest {
        given()
        val fixture = Fixture()
        val blocked = with(fixture) { requestAt(hour = 14).blockedAt(14, 40) }

        whenn()
        val sut = presentedSutWith(fixture, blocked)

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_blocked_from.format("14:40"),
            sut.uiState.requests.items.single().blockedTime?.title,
        )
    }

    @Test
    fun `names the services of a close appointment while the break is unknown`() = runUnitTest {
        given()
        val fixture = Fixture()
        val blocked = with(fixture) { requestAt(hour = 14).blockedAt(13, 30) }
        fixture.settings.value = null

        whenn()
        val sut = presentedSutWith(fixture, blocked)

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_blocked_client.format(
                "Maria Shevchenko",
                "Service Name",
            ),
            sut.uiState.requests.items.single().blockedTime?.details,
        )
    }

    @Test
    fun `opens the appointment holding the time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val blocked = with(fixture) { requestAt(hour = 14).blockedAt(14, 0) }
        val sut = presentedSutWith(fixture, blocked)

        whenn()
        sut.uiState.requests.items.single().blockedTime?.onClick?.invoke()

        then()
        assertEquals(
            listOf<AppointmentRequestDestinations>(
                AppointmentRequestDestinations.AppointmentDetails(
                    appointmentId = blocked.conflicts.single().id,
                    reference = 4829137,
                    canEdit = true,
                ),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `opens the appointment read only without the permission to change it`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.currentBusiness.value =
            fixture.business(fixture.businessId, canUpdateAppointments = false)
        val blocked = with(fixture) { requestAt(hour = 14).blockedAt(14, 0) }
        val sut = presentedSutWith(fixture, blocked)

        whenn()
        sut.uiState.requests.items.single().blockedTime?.onClick?.invoke()

        then()
        val destination = sut.uiState.navigation.navigationDestination.single()
        assertFalse((destination as AppointmentRequestDestinations.AppointmentDetails).canEdit)
    }

    @Test
    fun `keeps showing that a request is being approved when the list updates`() = runUnitTest {
        given()
        val fixture = Fixture()
        val approved = fixture.requestAt(hour = 10)
        everySuspend { fixture.approveAppointmentRequest(any()) } calls {
            CompletableDeferred<Appointment>().await()
        }
        val sut = presentedSutWith(fixture, approved)
        sut.uiState.requests.items.single().approveButton.onClick?.invoke()

        whenn()
        fixture.requests.value = listOf(approved, fixture.requestAt(hour = 14))

        then()
        assertTrue(sut.uiState.requests.items.first().approveButton.isLoading)
    }
}
