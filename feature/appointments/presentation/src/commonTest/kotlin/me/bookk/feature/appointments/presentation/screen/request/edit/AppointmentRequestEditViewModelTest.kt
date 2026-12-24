package me.bookk.feature.appointments.presentation.screen.request.edit

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.capture.Capture
import dev.mokkery.matcher.capture.capture
import dev.mokkery.matcher.capture.get
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import library.device.api.DeviceFacade
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.phone
import me.bookk.designsystem.resources.toStringDesc
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeSingleSelectFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.feature.appointments.domain.api.ApproveAppointmentRequest
import me.bookk.feature.appointments.domain.api.DeclineAppointmentRequest
import me.bookk.feature.appointments.domain.api.GetAppointmentOptions
import me.bookk.feature.appointments.domain.api.GetAppointmentRequest
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.ObserveAppointmentOptions
import me.bookk.feature.appointments.domain.api.ObserveBusinessEmployees
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.UpdateAppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequestStatus
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.ClientSnapshot
import me.bookk.feature.appointments.domain.api.entity.CurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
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

class AppointmentRequestEditViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class Fixture(
        canViewEmployees: Boolean = true,
        clientPhone: String? = "+48501234567",
        clientNote: String = "Window seat",
    ) {
        val businessId = Uuid.random()
        val haircut = service("Haircut", price = 10000L, minutes = 30)
        val coloring = service("Coloring", price = 5000L, minutes = 60)
        val manicure = service("Manicure", price = 8000L, minutes = 45)
        val repricedHaircut = haircut.copy(price = Money(12000L, Money.SupportedCurrency.UAH))
        val assignee = EmployeeSnapshot(Uuid.random(), Uuid.random(), "Anna")
        val colleague = EmployeeSnapshot(Uuid.random(), Uuid.random(), "Olha")
        val request = AppointmentRequest.stub(
            businessId = businessId,
            date = instantAt(LocalDateTime(2030, 1, 10, 14, 30)),
        ).copy(
            client = ClientSnapshot.stub().copy(fullName = "Oksana Melnyk", phone = clientPhone),
            employee = assignee,
            services = listOf(haircut, haircut, coloring),
            note = clientNote,
        )
        val stored = MutableStateFlow<AppointmentRequest?>(request)
        val getAppointmentRequest = mock<GetAppointmentRequest> {
            every { flow(any()) } returns stored
            everySuspend { refresh(any()) } returns Unit
        }
        val settings = MutableStateFlow<AppointmentSettings?>(
            AppointmentSettings.stub(businessId).copy(inBetweenBreakInMinutes = 15),
        )
        val getAppointmentSettings = mock<GetAppointmentSettings> {
            every { flow(any()) } returns settings
        }
        val options = MutableStateFlow(listOf(repricedHaircut, coloring, manicure))
        val observeAppointmentOptions = mock<ObserveAppointmentOptions> {
            every { invoke() } returns options
        }
        val getAppointmentOptions = mock<GetAppointmentOptions> {
            everySuspend { invoke(any()) } returns options.value
        }
        val observeCurrentBusiness = mock<ObserveCurrentBusiness> {
            every { snapshot() } returns null
            every { invoke() } returns MutableStateFlow(
                CurrentBusiness(
                    id = businessId,
                    employeeId = null,
                    canViewAppointments = true,
                    canViewEmployees = canViewEmployees,
                    canUpdateAppointments = true,
                ),
            )
        }
        val employees = MutableStateFlow(listOf(assignee, colleague))
        val observeBusinessEmployees = mock<ObserveBusinessEmployees> {
            every { invoke() } returns employees
        }
        val updates = Capture.slot<AppointmentRequest>()
        val updateAppointmentRequest = mock<UpdateAppointmentRequest> {
            everySuspend { invoke(capture(updates)) } calls {
                updates.get().also { stored.value = it }
            }
        }
        val approveAppointmentRequest = mock<ApproveAppointmentRequest> {
            everySuspend { invoke(any()) } calls {
                stored.value = null
                Appointment.stub()
            }
        }
        val declineAppointmentRequest = mock<DeclineAppointmentRequest> {
            everySuspend { invoke(any(), any(), any()) } returns Unit
        }
        val device = mock<DeviceFacade> {
            every { dial(any()) } returns Unit
        }
        val clock = object : Clock {
            override fun now(): Instant = instantAt(LocalDateTime(2030, 1, 1, 12, 0))
        }
        val errorMapper = FakeErrorMapper()

        fun sut() = AppointmentRequestEditViewModel(
            requestId = request.id,
            getAppointmentRequest = getAppointmentRequest,
            getAppointmentSettings = getAppointmentSettings,
            getAppointmentOptions = getAppointmentOptions,
            observeAppointmentOptions = observeAppointmentOptions,
            observeCurrentBusiness = observeCurrentBusiness,
            observeBusinessEmployees = observeBusinessEmployees,
            updateAppointmentRequest = updateAppointmentRequest,
            approveAppointmentRequest = approveAppointmentRequest,
            declineAppointmentRequest = declineAppointmentRequest,
            device = device,
            clock = clock,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = FakeAppointmentsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )

        fun blockAt(time: LocalTime): Appointment {
            val appointment = Appointment.stub(
                businessId = businessId,
                date = LocalDateTime(LocalDate(2030, 1, 10), time),
            ).copy(
                employee = assignee,
                client = ClientSnapshot.stub().copy(fullName = "Maria Shevchenko"),
            )
            stored.value = request.copy(conflicts = listOf(appointment))
            return appointment
        }

        private fun service(name: String, price: Long, minutes: Int): ServiceSnapshot {
            return ServiceSnapshot(
                Uuid.random(),
                name,
                Uuid.random(),
                "Hair",
                Money(price, Money.SupportedCurrency.UAH),
                minutes.minutes,
            )
        }

        fun instantAt(date: LocalDateTime): Instant {
            return date.toInstant(TimeZone.currentSystemDefault())
        }
    }

    private val AppointmentRequestEditViewModel.callAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single()
        }

    private fun AppointmentRequestEditViewModel.approve() {
        uiState.approveButton.onClick?.invoke()
    }

    private fun AppointmentRequestEditViewModel.selection(): List<Pair<ServiceSnapshot, Int>> {
        return uiState.servicePicker.selectedItems.map { it.item.item to it.quantity }
    }

    private fun AppointmentRequestEditViewModel.addOne(service: ServiceSnapshot) {
        val option = uiState.servicePicker.options.single { it.item.id == service.id }
        uiState.servicePicker.onQuantityIncreaseRequested(option)
    }

    private fun AppointmentRequestEditViewModel.removeOne(service: ServiceSnapshot) {
        val option = uiState.servicePicker.options.single { it.item.id == service.id }
        uiState.servicePicker.onQuantityDecreaseRequested(option)
    }

    private fun AppointmentRequestEditViewModel.pickEmployee(employee: EmployeeSnapshot) {
        val picker = uiState.employeePicker as FakeSingleSelectFieldState
        picker.pick(picker.options.single { it.domain == employee })
    }

    private fun AppointmentRequestEditViewModel.pickDate(date: LocalDate) {
        uiState.datePicker.datePicker.onDatePicked?.invoke(date)
    }

    private fun AppointmentRequestEditViewModel.pickTime(time: LocalTime) {
        uiState.timePicker.timePicker.onTimePicked?.invoke(time)
    }

    private fun AppointmentRequestEditViewModel.confirmDecline(reason: String) {
        uiState.declineButton.onClick?.invoke()
        uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.InputMessage>()
            .last()
            .onConfirm(reason)
    }

    private fun AppointmentRequestEditViewModel.messages(): List<Any?> {
        return uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.Message>()
            .map { it.message }
    }

    private fun AppointmentRequestEditViewModel.globalMessages(): List<Any?> {
        return uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.GlobalMessage>()
            .map { it.text }
    }

    private fun AppointmentRequestEditViewModel.hasSuccessHaptic(): Boolean {
        return uiState.notifications.presentationNotification.any {
            it is PresentationNotification.SuccessHaptic
        }
    }

    private fun AppointmentRequestEditViewModel.isClosed(): Boolean {
        return uiState.navigation.navigationDestination ==
            listOf<AppointmentRequestEditDestination>(AppointmentRequestEditDestination.Back)
    }

    @Test
    fun `prefills the client services employee date and time of the request`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals("Oksana Melnyk", state.clientField.text)
        assertTrue(state.clientField.readOnly)
        assertEquals(fixture.assignee, state.employeePicker.selectedItem?.domain)
        assertEquals(LocalDate(2030, 1, 10), state.datePicker.datePicker.pickedDate)
        assertEquals(LocalTime(14, 30), state.timePicker.timePicker.pickedTime)
    }

    @Test
    fun `opens the client's details when the client is tapped`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.onClientClick()

        then()
        assertEquals(
            listOf<AppointmentRequestEditDestination>(
                AppointmentRequestEditDestination.ClientDetails(
                    fixture.request.client.id,
                    "Oksana Melnyk",
                ),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `prefills the requested services with their quantities and stored prices`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(listOf(fixture.haircut to 2, fixture.coloring to 1), sut.selection())
    }

    @Test
    fun `totals the price and duration of the requested services`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_edit_total.format(120.minutes.toStringDesc()),
            sut.uiState.totalLabel,
        )
        assertEquals(
            Money(25000L, Money.SupportedCurrency.UAH).toString(),
            sut.uiState.totalPrice,
        )
    }

    @Test
    fun `adds a service to the total at its current price`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.addOne(fixture.manicure)

        then()
        assertEquals(
            Money(33000L, Money.SupportedCurrency.UAH).toString(),
            sut.uiState.totalPrice,
        )
    }

    @Test
    fun `shows the note the client wrote`() = runUnitTest {
        given()
        val fixture = Fixture(clientNote = "Window seat")

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("Window seat".desc(), sut.uiState.clientNote)
    }

    @Test
    fun `shows no note when the client wrote none`() = runUnitTest {
        given()
        val fixture = Fixture(clientNote = " ")

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.uiState.clientNote)
    }

    @Test
    fun `hides the employee without the permission to view employees`() = runUnitTest {
        given()
        val fixture = Fixture(canViewEmployees = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.employeePicker.isVisible)
    }

    @Test
    fun `calls the client from the top bar`() = runUnitTest {
        given()
        val fixture = Fixture(clientPhone = "+48501234567")
        val sut = fixture.sut()

        whenn()
        sut.callAction.onClick()

        then()
        assertTrue(sut.callAction.isVisible)
        assertEquals(ImageDesc.phone, sut.callAction.icon)
        verify { fixture.device.dial("+48501234567") }
    }

    @Test
    fun `offers no call when the client left no phone`() = runUnitTest {
        given()
        val fixtures = listOf(Fixture(clientPhone = null), Fixture(clientPhone = " "))

        whenn()
        val visible = fixtures.map { it.sut().callAction.isVisible }

        then()
        assertEquals(listOf(false, false), visible)
    }

    @Test
    fun `titles the screen and the buttons`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val state = fixture.sut().uiState

        then()
        assertEquals(AppointmentsRes.strings.appointments_request_title.desc(), state.appBar.title)
        assertEquals(DesignSystem.strings.action_approve.desc(), state.approveButton.text)
        assertEquals(
            AppointmentsRes.strings.appointments_request_decline_action.desc(),
            state.declineButton.text,
        )
        assertTrue(state.approveButton.isEnabled)
    }

    @Test
    fun `offers to save and approve after any change`() = runUnitTest {
        listOf<AppointmentRequestEditViewModel.(Fixture) -> Unit>(
            { addOne(it.haircut) },
            { addOne(it.manicure) },
            { removeOne(it.coloring) },
            { pickEmployee(it.colleague) },
            { pickDate(LocalDate(2030, 1, 11)) },
            { pickTime(LocalTime(15, 15)) },
        ).forEach { change ->
            given()
            val fixture = Fixture()
            val sut = fixture.sut()

            whenn()
            sut.change(fixture)

            then()
            assertEquals(
                AppointmentsRes.strings.appointments_request_save_and_approve.desc(),
                sut.uiState.approveButton.text,
            )
        }
    }

    @Test
    fun `offers to approve again once the change is taken back`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.pickTime(LocalTime(15, 15))
        sut.removeOne(fixture.haircut)

        whenn()
        sut.pickTime(LocalTime(14, 30))
        sut.addOne(fixture.haircut)

        then()
        assertEquals(
            DesignSystem.strings.action_approve.desc(),
            sut.uiState.approveButton.text,
        )
    }

    @Test
    fun `cannot approve without services`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.removeOne(fixture.haircut)
        sut.removeOne(fixture.haircut)
        sut.removeOne(fixture.coloring)

        then()
        assertFalse(sut.uiState.approveButton.isEnabled)
    }

    @Test
    fun `approves an unchanged request without saving it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.approve()

        then()
        verifySuspend { fixture.approveAppointmentRequest(fixture.request.id) }
        verifySuspend(VerifyMode.not) { fixture.updateAppointmentRequest(any()) }
    }

    @Test
    fun `saves the changed request before approving it`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.addOne(fixture.manicure)
        sut.pickEmployee(fixture.colleague)
        sut.pickDate(LocalDate(2030, 1, 11))
        sut.pickTime(LocalTime(15, 15))

        whenn()
        sut.approve()

        then()
        val edited = fixture.request.copy(
            services = listOf(
                fixture.haircut,
                fixture.haircut,
                fixture.coloring,
                fixture.manicure,
            ),
            employee = fixture.colleague,
            date = fixture.instantAt(LocalDateTime(2030, 1, 11, 15, 15)),
        )
        verifySuspend(VerifyMode.order) {
            fixture.updateAppointmentRequest(edited)
            fixture.approveAppointmentRequest(fixture.request.id)
        }
    }

    @Test
    fun `plays success haptic and closes after approving`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.approve()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.SuccessHaptic>()
        assertTrue(sut.isClosed())
    }

    @Test
    fun `does not play success haptic when approving fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.approve()

        then()
        assertFalse(sut.hasSuccessHaptic())
        assertFalse(sut.isClosed())
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows loading while approving`() = runUnitTest {
        given()
        val fixture = Fixture()
        val approval = CompletableDeferred<Appointment>()
        everySuspend { fixture.approveAppointmentRequest(any()) } calls { approval.await() }
        val sut = fixture.sut()

        whenn()
        sut.approve()

        then()
        assertTrue(sut.uiState.approveButton.isLoading)
        assertFalse(sut.uiState.approveButton.isEnabled)
        approval.complete(Appointment.stub())
    }

    @Test
    fun `does not approve when saving the change fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentRequest(any()) } throws TestException()
        val sut = fixture.sut()
        sut.pickTime(LocalTime(15, 15))

        whenn()
        sut.approve()

        then()
        verifySuspend(VerifyMode.not) { fixture.approveAppointmentRequest(any()) }
        assertFalse(sut.isClosed())
        assertEquals(
            AppointmentsRes.strings.appointments_request_save_and_approve.desc(),
            sut.uiState.approveButton.text,
        )
    }

    @Test
    fun `keeps the saved change and offers to approve again when only approving fails`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.approveAppointmentRequest(any()) } throws
                ApproveAppointmentRequest.Error.AppointmentExists()
            val sut = fixture.sut()
            sut.pickTime(LocalTime(15, 15))

            whenn()
            sut.approve()

            then()
            assertFalse(sut.isClosed())
            assertEquals(LocalTime(15, 15), sut.uiState.timePicker.timePicker.pickedTime)
            assertEquals(
                AppointmentsRes.strings.appointments_request_time_taken_error.desc(),
                sut.uiState.timePicker.textField.supportingTextRes,
            )
            assertEquals(
                DesignSystem.strings.action_approve.desc(),
                sut.uiState.approveButton.text,
            )
        }

    @Test
    fun `shows errors about the time under the date and time fields`() = runUnitTest {
        val strings = AppointmentsRes.strings
        val errors = listOf<Triple<Throwable, Boolean, StringResource>>(
            Triple(
                UpdateAppointmentRequest.Error.DateIsNotAllowed(),
                true,
                strings.appointments_create_date_error,
            ),
            Triple(
                ApproveAppointmentRequest.Error.DateNotAllowed(),
                true,
                strings.appointments_create_date_error,
            ),
            Triple(
                UpdateAppointmentRequest.Error.EmployeeDateIsNotAllowed(),
                true,
                strings.appointments_employee_date_error,
            ),
            Triple(
                ApproveAppointmentRequest.Error.EmployeeDateNotAllowed(),
                true,
                strings.appointments_employee_date_error,
            ),
            Triple(
                UpdateAppointmentRequest.Error.EmployeeLeaving(),
                true,
                strings.appointments_employee_leaving_error,
            ),
            Triple(
                ApproveAppointmentRequest.Error.EmployeeLeaving(),
                true,
                strings.appointments_employee_leaving_error,
            ),
            Triple(
                UpdateAppointmentRequest.Error.TimeIsNotAllowed(),
                false,
                strings.appointments_create_time_error,
            ),
            Triple(
                ApproveAppointmentRequest.Error.TimeNotAllowed(),
                false,
                strings.appointments_create_time_error,
            ),
            Triple(
                UpdateAppointmentRequest.Error.EmployeeTimeIsNotAllowed(),
                false,
                strings.appointments_employee_time_error,
            ),
            Triple(
                ApproveAppointmentRequest.Error.EmployeeTimeNotAllowed(),
                false,
                strings.appointments_employee_time_error,
            ),
            Triple(
                UpdateAppointmentRequest.Error.DateInPast(),
                false,
                strings.appointments_request_time_passed_error,
            ),
            Triple(
                ApproveAppointmentRequest.Error.DateInPast(),
                false,
                strings.appointments_request_time_passed_error,
            ),
            Triple(
                UpdateAppointmentRequest.Error.AppointmentOverlap(),
                false,
                strings.appointments_request_time_taken_error,
            ),
            Triple(
                ApproveAppointmentRequest.Error.AppointmentExists(),
                false,
                strings.appointments_request_time_taken_error,
            ),
        )
        errors.forEach { (error, onDate, message) ->
            given()
            val fixture = Fixture()
            val sut = fixture.sutRejectedWith(error)

            whenn()
            sut.approve()

            then()
            val field = if (onDate) {
                sut.uiState.datePicker.textField
            } else {
                sut.uiState.timePicker.textField
            }
            assertEquals(message.desc(), field.supportingTextRes)
            assertFalse(sut.uiState.approveButton.isEnabled)
            assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
        }
    }

    private fun Fixture.sutRejectedWith(error: Throwable): AppointmentRequestEditViewModel {
        if (error is UpdateAppointmentRequest.Error) {
            everySuspend { updateAppointmentRequest(any()) } throws error
        } else {
            everySuspend { approveAppointmentRequest(any()) } throws error
        }
        return sut().also {
            if (error is UpdateAppointmentRequest.Error) it.pickTime(LocalTime(15, 15))
        }
    }

    @Test
    fun `shows the hours of the day when the time is outside them`() = runUnitTest {
        val hours = listOf(
            WorkHour(LocalTime(10, 0), LocalTime(14, 0)),
            WorkHour(LocalTime(15, 0), LocalTime(18, 0)),
        )
        val business = AppointmentsRes.strings.appointments_business_hours_error
        val employee = AppointmentsRes.strings.appointments_employee_hours_error
        listOf<Pair<Throwable, StringResource>>(
            UpdateAppointmentRequest.Error.TimeIsNotAllowed(hours) to business,
            ApproveAppointmentRequest.Error.TimeNotAllowed(hours) to business,
            UpdateAppointmentRequest.Error.EmployeeTimeIsNotAllowed(hours) to employee,
            ApproveAppointmentRequest.Error.EmployeeTimeNotAllowed(hours) to employee,
        ).forEach { (error, message) ->
            given()
            val sut = Fixture().sutRejectedWith(error)

            whenn()
            sut.approve()

            then()
            assertEquals(
                message.format("10:00–14:00, 15:00–18:00"),
                sut.uiState.timePicker.textField.supportingTextRes,
            )
        }
    }

    @Test
    fun `can approve again once another time is picked after an error`() = runUnitTest {
        given()
        val sut = Fixture().sutRejectedWith(ApproveAppointmentRequest.Error.AppointmentExists())
        sut.approve()

        whenn()
        sut.pickTime(LocalTime(16, 0))

        then()
        assertNull(sut.uiState.timePicker.textField.supportingTextRes)
        assertTrue(sut.uiState.approveButton.isEnabled)
    }

    @Test
    fun `explains errors that are not about the time`() = runUnitTest {
        val strings = AppointmentsRes.strings
        listOf<Pair<Throwable, StringResource>>(
            UpdateAppointmentRequest.Error.InvalidServiceSelection() to
                strings.appointments_create_services_changed_error,
            UpdateAppointmentRequest.Error.ServiceNotFound() to
                strings.appointments_complete_service_not_found_error,
            UpdateAppointmentRequest.Error.EmployeeNotFound() to
                strings.appointments_employee_not_found_error,
            ApproveAppointmentRequest.Error.EmployeeNotFound() to
                strings.appointments_employee_not_found_error,
            UpdateAppointmentRequest.Error.EmployeeSuspended() to
                strings.appointments_details_employee_suspended_error,
            ApproveAppointmentRequest.Error.EmployeeSuspended() to
                strings.appointments_details_employee_suspended_error,
            UpdateAppointmentRequest.Error.ConcurrentModification() to
                strings.appointments_request_changed_error,
        ).forEach { (error, message) ->
            given()
            val sut = Fixture().sutRejectedWith(error)

            whenn()
            sut.approve()

            then()
            assertEquals(listOf<Any?>(message.desc()), sut.messages())
            assertFalse(sut.isClosed())
        }
    }

    @Test
    fun `refreshes the request and its services when they changed on the server`() = runUnitTest {
        listOf(
            UpdateAppointmentRequest.Error.ServiceNotFound(),
            UpdateAppointmentRequest.Error.ConcurrentModification(),
        ).forEach { error ->
            given()
            val fixture = Fixture()
            val sut = fixture.sutRejectedWith(error)

            whenn()
            sut.approve()

            then()
            verifySuspend(VerifyMode.exactly(2)) {
                fixture.getAppointmentRequest.refresh(fixture.request.id)
            }
            verifySuspend(VerifyMode.exactly(2)) {
                fixture.getAppointmentOptions(fixture.businessId)
            }
        }
    }

    @Test
    fun `closes with a message when the request is no longer pending`() = runUnitTest {
        listOf(
            UpdateAppointmentRequest.Error.AlreadyApproved(),
            UpdateAppointmentRequest.Error.AlreadyDeclined(),
            ApproveAppointmentRequest.Error.AlreadyApproved(),
            ApproveAppointmentRequest.Error.AlreadyDeclined(),
        ).forEach { error ->
            given()
            val sut = Fixture().sutRejectedWith(error)

            whenn()
            sut.approve()

            then()
            assertEquals(
                listOf<Any?>(AppointmentsRes.strings.appointments_request_handled_error.desc()),
                sut.globalMessages(),
            )
            assertTrue(sut.isClosed())
            assertFalse(sut.hasSuccessHaptic())
        }
    }

    @Test
    fun `closes with a message when a refresh finds the request already handled`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAppointmentRequest.refresh(any()) } calls {
            fixture.stored.value =
                fixture.request.copy(status = AppointmentRequestStatus.CANCELLED)
        }

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf<Any?>(AppointmentsRes.strings.appointments_request_handled_error.desc()),
            sut.globalMessages(),
        )
        assertTrue(sut.isClosed())
    }

    @Test
    fun `closes with a message when the request is not found`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAppointmentRequest.refresh(any()) } throws
            GetAppointmentRequest.Error.NotFound()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf<Any?>(AppointmentsRes.strings.appointments_request_unavailable_error.desc()),
            sut.globalMessages(),
        )
        assertTrue(sut.isClosed())
    }

    @Test
    fun `closes with a message when the edited request is not found`() = runUnitTest {
        given()
        val sut = Fixture().sutRejectedWith(UpdateAppointmentRequest.Error.RequestNotFound())

        whenn()
        sut.approve()

        then()
        assertEquals(
            listOf<Any?>(AppointmentsRes.strings.appointments_request_unavailable_error.desc()),
            sut.globalMessages(),
        )
        assertTrue(sut.isClosed())
    }

    @Test
    fun `refreshes the request and the services on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getAppointmentRequest.refresh(fixture.request.id) }
        verifySuspend { fixture.getAppointmentOptions(fixture.businessId) }
    }

    @Test
    fun `keeps the stored request on screen and shows one error when the refresh fails`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.getAppointmentRequest.refresh(any()) } throws TestException()
            everySuspend { fixture.getAppointmentOptions(any()) } throws TestException()

            whenn()
            val sut = fixture.sut()

            then()
            fixture.errorMapper.assertMappedSingle(TestException::class)
            assertEquals("Oksana Melnyk", sut.uiState.clientField.text)
            assertTrue(sut.uiState.approveButton.isEnabled)
        }

    @Test
    fun `shows the refreshed request while nothing is changed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.stored.value = fixture.request.copy(
            date = fixture.instantAt(LocalDateTime(2030, 1, 12, 9, 0)),
        )

        then()
        assertEquals(LocalDate(2030, 1, 12), sut.uiState.datePicker.datePicker.pickedDate)
        assertEquals(DesignSystem.strings.action_approve.desc(), sut.uiState.approveButton.text)
    }

    @Test
    fun `keeps offering other services and employees after the request is refreshed`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val sut = fixture.sut()

            whenn()
            fixture.stored.value = fixture.request.copy(services = listOf(fixture.haircut))

            then()
            assertEquals(
                listOf(fixture.haircut, fixture.coloring, fixture.manicure),
                sut.uiState.servicePicker.options.map { it.item },
            )
            assertEquals(
                listOf(fixture.assignee, fixture.colleague),
                sut.uiState.employeePicker.options.map { it.domain },
            )
        }

    @Test
    fun `keeps the picked values when the request is refreshed after a change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.pickTime(LocalTime(15, 15))

        whenn()
        fixture.stored.value = fixture.request.copy(
            date = fixture.instantAt(LocalDateTime(2030, 1, 12, 9, 0)),
        )

        then()
        assertEquals(LocalTime(15, 15), sut.uiState.timePicker.timePicker.pickedTime)
        assertEquals(
            AppointmentsRes.strings.appointments_request_save_and_approve.desc(),
            sut.uiState.approveButton.text,
        )
    }

    @Test
    fun `asks for a reason before declining`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.declineButton.onClick?.invoke()

        then()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.InputMessage>()
        assertEquals(AppointmentsRes.strings.appointments_request_decline.desc(), dialog.message)
        verifySuspend(VerifyMode.not) { fixture.declineAppointmentRequest(any(), any(), any()) }
    }

    @Test
    fun `declines the request with the entered reason and closes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.confirmDecline("Fully booked")

        then()
        verifySuspend {
            fixture.declineAppointmentRequest(
                fixture.request.id,
                fixture.businessId,
                "Fully booked",
            )
        }
        assertTrue(sut.isClosed())
    }

    @Test
    fun `plays success haptic when the request is declined`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.confirmDecline("Fully booked")

        then()
        assertTrue(sut.hasSuccessHaptic())
    }

    @Test
    fun `does not play success haptic when declining fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.declineAppointmentRequest(any(), any(), any()) } throws
            TestException()
        val sut = fixture.sut()

        whenn()
        sut.confirmDecline("Fully booked")

        then()
        assertFalse(sut.hasSuccessHaptic())
        assertFalse(sut.isClosed())
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `closes with a message when the declined request was already handled`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.declineAppointmentRequest(any(), any(), any()) } throws
            DeclineAppointmentRequest.Error.AlreadyApproved()
        val sut = fixture.sut()

        whenn()
        sut.confirmDecline("Fully booked")

        then()
        assertEquals(
            listOf<Any?>(AppointmentsRes.strings.appointments_request_handled_error.desc()),
            sut.globalMessages(),
        )
        assertTrue(sut.isClosed())
    }

    @Test
    fun `goes back on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertTrue(sut.isClosed())
    }

    private fun AppointmentRequestEditViewModel.assertBlocked() {
        assertNotNull(uiState.blockedTime)
        assertEquals(ValidationState.DEFAULT, uiState.datePicker.textField.validationState)
        assertEquals(ValidationState.DEFAULT, uiState.timePicker.textField.validationState)
        assertFalse(uiState.approveButton.isEnabled)
    }

    private fun AppointmentRequestEditViewModel.assertNotBlocked() {
        assertNull(uiState.blockedTime)
        assertEquals(ValidationState.DEFAULT, uiState.datePicker.textField.validationState)
        assertEquals(ValidationState.DEFAULT, uiState.timePicker.textField.validationState)
        assertTrue(uiState.approveButton.isEnabled)
    }

    @Test
    fun `cannot approve a request whose time is taken`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.blockAt(LocalTime(15, 0))

        whenn()
        val sut = fixture.sut()

        then()
        sut.assertBlocked()
        assertEquals(
            AppointmentsRes.strings.appointments_requests_blocked.desc(),
            sut.uiState.blockedTime?.title,
        )
    }

    @Test
    fun `shows the appointment that takes the time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointment = fixture.blockAt(LocalTime(15, 0))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_request_blocking_appointment.format(
                "15:00",
                "15:30",
                "Maria Shevchenko",
            ),
            sut.uiState.blockedTime?.appointment,
        )
        assertEquals(
            appointment.services.joinToString { it.name },
            sut.uiState.blockedTime?.services,
        )
    }

    @Test
    fun `asks to pick another time or employee when the time is taken`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.blockAt(LocalTime(15, 0))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_request_blocked_hint_employee.desc(),
            sut.uiState.blockedTime?.hint,
        )
    }

    @Test
    fun `asks to pick another time only when the employee cannot be seen`() = runUnitTest {
        given()
        val fixture = Fixture(canViewEmployees = false)
        fixture.blockAt(LocalTime(15, 0))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_request_blocked_hint.desc(),
            sut.uiState.blockedTime?.hint,
        )
    }

    @Test
    fun `asks to pick another time only once nobody else is on the team`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.blockAt(LocalTime(15, 0))
        val sut = fixture.sut()

        whenn()
        fixture.employees.value = listOf(fixture.assignee)

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_request_blocked_hint.desc(),
            sut.uiState.blockedTime?.hint,
        )
    }

    @Test
    fun `says the request is too close to an appointment right before or after it`() = runUnitTest {
        given()
        val neighbours = listOf(LocalTime(14, 0), LocalTime(16, 30))

        whenn()
        val blocked = neighbours.map { time ->
            val fixture = Fixture()
            fixture.blockAt(time)
            fixture.sut()
        }

        then()
        blocked.forEach { sut ->
            sut.assertBlocked()
            assertEquals(
                AppointmentsRes.strings.appointments_request_too_close.desc(),
                sut.uiState.blockedTime?.title,
            )
            assertEquals(
                AppointmentsRes.strings.appointments_request_break_hint.format(
                    15.minutes.toStringDesc(),
                ),
                sut.uiState.blockedTime?.hint,
            )
        }
    }

    @Test
    fun `marks the time as taken once the conflict is found`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.blockAt(LocalTime(15, 0))

        then()
        sut.assertBlocked()
    }

    @Test
    fun `can approve a blocked request after changing its time date or employee`() = runUnitTest {
        given()
        val changes = listOf<AppointmentRequestEditViewModel.(Fixture) -> Unit>(
            { pickTime(LocalTime(18, 0)) },
            { pickDate(LocalDate(2030, 1, 11)) },
            { pickEmployee(it.colleague) },
        )

        whenn()
        val changed = changes.map { change ->
            val fixture = Fixture()
            fixture.blockAt(LocalTime(15, 0))
            fixture.sut().also { it.change(fixture) }
        }

        then()
        changed.forEach { sut ->
            sut.assertNotBlocked()
            assertEquals(
                AppointmentsRes.strings.appointments_request_save_and_approve.desc(),
                sut.uiState.approveButton.text,
            )
        }
    }

    @Test
    fun `marks the time as taken again when the change is taken back`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.blockAt(LocalTime(15, 0))
        val sut = fixture.sut()
        sut.pickTime(LocalTime(18, 0))

        whenn()
        sut.pickTime(LocalTime(14, 30))

        then()
        sut.assertBlocked()
    }

    @Test
    fun `can approve a blocked request once its services end before the appointment`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.blockAt(LocalTime(16, 0))
            val sut = fixture.sut()

            whenn()
            sut.removeOne(fixture.coloring)

            then()
            sut.assertNotBlocked()
        }

    @Test
    fun `stays blocked when the services change and still overlap`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.blockAt(LocalTime(14, 30))
        val sut = fixture.sut()

        whenn()
        sut.removeOne(fixture.coloring)

        then()
        sut.assertBlocked()
    }

    @Test
    fun `can approve once the appointment no longer takes the time`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.blockAt(LocalTime(15, 0))
        val sut = fixture.sut()

        whenn()
        fixture.stored.value = fixture.request

        then()
        sut.assertNotBlocked()
    }

    @Test
    fun `keeps an error about the time when the break of the business updates`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.approveAppointmentRequest(any()) } throws
            ApproveAppointmentRequest.Error.DateInPast()
        val sut = fixture.sut()
        sut.approve()

        whenn()
        fixture.settings.value = fixture.settings.value?.copy(inBetweenBreakInMinutes = 30)

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_request_time_passed_error.desc(),
            sut.uiState.timePicker.textField.supportingTextRes,
        )
    }

    @Test
    fun `opens the appointment that takes the time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointment = fixture.blockAt(LocalTime(15, 0))
        val sut = fixture.sut()

        whenn()
        sut.uiState.blockedTime?.onClick?.invoke()

        then()
        assertEquals(
            listOf<AppointmentRequestEditDestination>(
                AppointmentRequestEditDestination.AppointmentDetails(
                    appointmentId = appointment.id,
                    reference = null,
                    canEdit = true,
                ),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }
}
