package me.bookk.feature.appointments.presentation.screen.edit

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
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
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.toStringDesc
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeSingleSelectFieldState
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.tap
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.quantityOf
import me.bookk.feature.appointments.domain.api.CancelAppointment
import me.bookk.feature.appointments.domain.api.GetAppointment
import me.bookk.feature.appointments.domain.api.GetAppointmentOptions
import me.bookk.feature.appointments.domain.api.ObserveAppointmentOptions
import me.bookk.feature.appointments.domain.api.ObserveBusinessEmployees
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.UpdateAppointment
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.domain.api.entity.CurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import me.bookk.feature.appointments.presentation.FakeAppointmentsStateFactory
import me.bookk.feature.appointments.presentation.screen.create.ServicePickerPresentation
import me.bookk.feature.business.domain.api.entity.WorkHour
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AppointmentEditViewModelTest {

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
        status: AppointmentStatus = AppointmentStatus.SCHEDULED,
        canViewEmployees: Boolean = true,
    ) {
        val clock = object : Clock {
            override fun now(): Instant {
                return Instant.parse("2030-01-01T08:00:00Z")
            }
        }
        val businessId = Uuid.random()
        val haircut = ServiceSnapshot(
            Uuid.random(),
            "Haircut",
            Uuid.random(),
            "Hair",
            Money(10000L, Money.SupportedCurrency.UAH),
            30.minutes,
        )
        val coloring = ServiceSnapshot(
            Uuid.random(),
            "Coloring",
            Uuid.random(),
            "Color",
            Money(5000L, Money.SupportedCurrency.UAH),
            60.minutes,
        )
        val manicure = ServiceSnapshot(
            Uuid.random(),
            "Manicure",
            Uuid.random(),
            "Nails",
            Money(8000L, Money.SupportedCurrency.UAH),
            45.minutes,
        )
        val repricedHaircut = haircut.copy(price = Money(12000L, Money.SupportedCurrency.UAH))
        val assignee = EmployeeSnapshot(Uuid.random(), Uuid.random(), "Anna")
        val colleague = EmployeeSnapshot(Uuid.random(), Uuid.random(), "Olha")
        val appointment = Appointment.stub(
            businessId = businessId,
            date = LocalDateTime(2030, 1, 10, 14, 30),
        ).copy(
            status = status,
            employee = assignee,
            services = listOf(haircut, haircut, coloring),
            note = "Bring photos",
        )
        val stored = MutableStateFlow<Appointment?>(appointment)
        val getAppointment = mock<GetAppointment> {
            every { flow(any()) } returns stored
            everySuspend { refresh(any()) } returns Unit
        }
        val options = MutableStateFlow(listOf(repricedHaircut, coloring, manicure))
        val observeAppointmentOptions = mock<ObserveAppointmentOptions> {
            every { invoke() } returns options
        }
        val getAppointmentOptions = mock<GetAppointmentOptions> {
            everySuspend { invoke(any()) } returns options.value
        }
        var cachedBusiness: CurrentBusiness? = null
        val observeCurrentBusiness = mock<ObserveCurrentBusiness> {
            every { snapshot() } calls { cachedBusiness }
            every { invoke() } returns MutableStateFlow(
                CurrentBusiness(
                    id = businessId,
                    employeeId = null,
                    canViewAppointments = true,
                    canViewEmployees = canViewEmployees,
                ),
            )
        }
        val observeBusinessEmployees = mock<ObserveBusinessEmployees> {
            every { invoke() } returns MutableStateFlow(listOf(assignee, colleague))
        }
        val updates = Capture.slot<Appointment>()
        val updateAppointment = mock<UpdateAppointment> {
            everySuspend { invoke(capture(updates)) } calls { updates.get() }
        }
        val cancelAppointment = mock<CancelAppointment>()
        val errorMapper = FakeErrorMapper()

        fun sut() = AppointmentEditViewModel(
            appointmentId = appointment.id,
            getAppointment = getAppointment,
            getAppointmentOptions = getAppointmentOptions,
            observeAppointmentOptions = observeAppointmentOptions,
            observeCurrentBusiness = observeCurrentBusiness,
            observeBusinessEmployees = observeBusinessEmployees,
            updateAppointment = updateAppointment,
            cancelAppointment = cancelAppointment,
            dateLocalizer = FakeDateLocalizer(),
            clock = clock,
            stateFactory = FakeAppointmentsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    private fun AppointmentEditViewModel.option(
        service: ServiceSnapshot,
    ): ServicePickerPresentation {
        return uiState.servicePicker.options.single { it.item.id == service.id }
    }

    private fun AppointmentEditViewModel.selection(): List<Pair<ServiceSnapshot, Int>> {
        return uiState.servicePicker.selectedItems.map { it.item.item to it.quantity }
    }

    private fun AppointmentEditViewModel.pickEmployee(employee: EmployeeSnapshot) {
        val picker = uiState.employeePicker as FakeSingleSelectFieldState
        picker.pick(picker.options.single { it.domain == employee })
    }

    private fun AppointmentEditViewModel.pickDate(date: LocalDate) {
        uiState.datePicker.datePicker.onDatePicked?.invoke(date)
    }

    private fun AppointmentEditViewModel.notificationMessages() =
        uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.Message>()
            .map { it.message }

    private fun AppointmentEditViewModel.hasSuccessHaptic() =
        uiState.notifications.presentationNotification.any {
            it is PresentationNotification.SuccessHaptic
        }

    @Test
    fun `shows the employee picker from the cached business before it loads`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.cachedBusiness = CurrentBusiness(
            id = fixture.businessId,
            employeeId = null,
            canViewAppointments = true,
            canViewEmployees = true,
        )
        every { fixture.observeCurrentBusiness() } returns flow { awaitCancellation() }

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.employeePicker.isVisible)
    }

    @Test
    fun `prefills the booked services with their quantities`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(listOf(fixture.haircut to 2, fixture.coloring to 1), sut.selection())
    }

    @Test
    fun `keeps the stored price of a booked service`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(fixture.haircut.price.toString(), sut.option(fixture.haircut).price)
    }

    @Test
    fun `offers services that are not booked at their current price`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(fixture.manicure, sut.option(fixture.manicure).item)
    }

    @Test
    fun `keeps offering a booked service that is no longer offered`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.options.value = listOf(fixture.manicure)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(fixture.manicure, fixture.haircut, fixture.coloring),
            sut.uiState.servicePicker.options.map { it.item },
        )
        assertEquals(listOf(fixture.haircut to 2, fixture.coloring to 1), sut.selection())
    }

    @Test
    fun `refreshes appointment options of the business on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getAppointmentOptions(fixture.businessId) }
    }

    @Test
    fun `shows the client read-only`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(fixture.appointment.client.fullName, sut.uiState.clientField.text)
        assertTrue(sut.uiState.clientField.readOnly)
    }

    @Test
    fun `prefills date time and note`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(LocalDate(2030, 1, 10), sut.uiState.datePicker.datePicker.pickedDate)
        assertEquals(LocalTime(14, 30), sut.uiState.timePicker.timePicker.pickedTime)
        assertEquals("2030-01-10", sut.uiState.datePicker.textField.text)
        assertEquals("14:30", sut.uiState.timePicker.textField.text)
        assertEquals("Bring photos", sut.uiState.note.text)
    }

    @Test
    fun `prefills the assignee among the business employees`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val picker = sut.uiState.employeePicker
        assertTrue(picker.isVisible)
        assertEquals(listOf(fixture.assignee, fixture.colleague), picker.options.map { it.domain })
        assertEquals(fixture.assignee, picker.selectedItem?.domain)
        assertEquals("Anna", picker.textField.text)
    }

    @Test
    fun `opens the employee picker as a screen`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            SingleSelectFieldState.PickerType.SCREEN,
            sut.uiState.employeePicker.pickerType,
        )
    }

    @Test
    fun `hides the employee picker without the permission to view employees`() = runUnitTest {
        given()
        val fixture = Fixture(canViewEmployees = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.employeePicker.isVisible)
    }

    @Test
    fun `shows the total price and duration of the booked services`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(Money(25000L, Money.SupportedCurrency.UAH).toString(), sut.uiState.totalPrice)
        assertEquals(
            AppointmentsRes.strings.appointments_edit_total.format(120.minutes.toStringDesc()),
            sut.uiState.totalLabel,
        )
    }

    @Test
    fun `adds a new service to the total at its current price`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.onServicesPicked(
            listOf(fixture.haircut.id, fixture.coloring.id, fixture.manicure.id),
        )

        then()
        assertEquals(Money(33000L, Money.SupportedCurrency.UAH).toString(), sut.uiState.totalPrice)
    }

    @Test
    fun `updates the total when a quantity changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.servicePicker.onQuantityDecreaseRequested(sut.option(fixture.haircut))

        then()
        assertEquals(1, sut.uiState.servicePicker.quantityOf(sut.option(fixture.haircut)))
        assertEquals(Money(15000L, Money.SupportedCurrency.UAH).toString(), sut.uiState.totalPrice)
    }

    @Test
    fun `disables save when every service is removed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.servicePicker.onItemsRemoveRequested(
            listOf(sut.option(fixture.haircut), sut.option(fixture.coloring)),
        )

        then()
        assertFalse(sut.saveAction.isEnabled)
        assertEquals("", sut.uiState.totalPrice)
    }

    @Test
    fun `enables save once the appointment is loaded`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `saves the edited services employee date and note`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.servicePicker.onQuantityDecreaseRequested(sut.option(fixture.haircut))
        sut.uiState.onServicesPicked(
            listOf(fixture.haircut.id, fixture.coloring.id, fixture.manicure.id),
        )
        sut.pickEmployee(fixture.colleague)
        sut.pickDate(LocalDate(2030, 1, 11))
        sut.uiState.timePicker.timePicker.onTimePicked?.invoke(LocalTime(9, 0))
        (sut.uiState.note as FakeTextFieldState).type("Short this time")

        whenn()
        sut.saveAction.onClick()

        then()
        val saved = fixture.updates.get()
        assertEquals(fixture.appointment.id, saved.id)
        assertEquals(listOf(fixture.haircut, fixture.coloring, fixture.manicure), saved.services)
        assertEquals(fixture.colleague, saved.employee)
        assertEquals(LocalDateTime(2030, 1, 11, 9, 0), saved.date)
        assertEquals("Short this time", saved.note)
        assertEquals(fixture.appointment.client, saved.client)
    }

    @Test
    fun `plays success haptic and goes back after saving`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.saveAction.onClick()

        then()
        assertTrue(sut.hasSuccessHaptic())
        assertEquals(
            listOf<AppointmentEditDestination>(AppointmentEditDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `does not play success haptic when saving fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointment(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.saveAction.onClick()

        then()
        assertFalse(sut.hasSuccessHaptic())
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows loading on save while saving`() = runUnitTest {
        given()
        val fixture = Fixture()
        val pending = CompletableDeferred<Appointment>()
        everySuspend { fixture.updateAppointment(any()) } calls { pending.await() }
        val sut = fixture.sut()

        whenn()
        sut.saveAction.onClick()

        then()
        assertTrue(sut.saveAction.isLoading)
    }

    @Test
    fun `asks to confirm a new date of a completed appointment before saving`() = runUnitTest {
        given()
        val fixture = Fixture(status = AppointmentStatus.COMPLETED)
        val sut = fixture.sut()
        sut.pickDate(LocalDate(2030, 1, 11))

        whenn()
        sut.saveAction.onClick()

        then()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(AppointmentsRes.strings.appointments_edit_reopen_title.desc(), dialog.title)
        assertEquals(
            AppointmentsRes.strings.appointments_edit_reopen_message.desc(),
            dialog.message,
        )
        verifySuspend(VerifyMode.not) { fixture.updateAppointment(any()) }
    }

    @Test
    fun `saves a reopened appointment once confirmed`() = runUnitTest {
        given()
        val fixture = Fixture(status = AppointmentStatus.NO_SHOW)
        val sut = fixture.sut()
        sut.pickEmployee(fixture.colleague)
        sut.saveAction.onClick()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        sut.uiState.notifications.removeFirst()

        whenn()
        dialog.tap(ActionType.POSITIVE)

        then()
        assertEquals(fixture.colleague, fixture.updates.get().employee)
        assertTrue(sut.hasSuccessHaptic())
    }

    @Test
    fun `saves new services of a completed appointment without confirmation`() = runUnitTest {
        given()
        val fixture = Fixture(status = AppointmentStatus.COMPLETED)
        val sut = fixture.sut()
        sut.uiState.servicePicker.onQuantityDecreaseRequested(sut.option(fixture.haircut))

        whenn()
        sut.saveAction.onClick()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.updateAppointment(any()) }
    }

    @Test
    fun `saves a new date of a scheduled appointment without confirmation`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.pickDate(LocalDate(2030, 1, 11))

        whenn()
        sut.saveAction.onClick()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.updateAppointment(any()) }
    }

    @Test
    fun `shows schedule errors under the date and time fields`() = runUnitTest {
        listOf(
            UpdateAppointment.Error.DateIsNotAllowed() to
                (true to AppointmentsRes.strings.appointments_create_date_error),
            UpdateAppointment.Error.EmployeeDateIsNotAllowed() to
                (true to AppointmentsRes.strings.appointments_employee_date_error),
            UpdateAppointment.Error.TimeIsNotAllowed() to
                (false to AppointmentsRes.strings.appointments_create_time_error),
            UpdateAppointment.Error.EmployeeTimeIsNotAllowed() to
                (false to AppointmentsRes.strings.appointments_employee_time_error),
        ).forEach { (error, expected) ->
            given()
            val (onDate, message) = expected
            val fixture = Fixture()
            everySuspend { fixture.updateAppointment(any()) } throws error
            val sut = fixture.sut()

            whenn()
            sut.saveAction.onClick()

            then()
            val field = if (onDate) {
                sut.uiState.datePicker.textField
            } else {
                sut.uiState.timePicker.textField
            }
            assertEquals(message.desc(), field.supportingTextRes)
            assertFalse(sut.saveAction.isEnabled)
            assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
        }
    }

    @Test
    fun `shows the hours of the day under the time field when the time is outside them`() =
        runUnitTest {
            val hours = listOf(
                WorkHour(LocalTime(10, 0), LocalTime(14, 0)),
                WorkHour(LocalTime(15, 0), LocalTime(18, 0)),
            )
            listOf(
                UpdateAppointment.Error.TimeIsNotAllowed(hours) to
                    AppointmentsRes.strings.appointments_business_hours_error,
                UpdateAppointment.Error.EmployeeTimeIsNotAllowed(hours) to
                    AppointmentsRes.strings.appointments_employee_hours_error,
            ).forEach { (error, message) ->
                given()
                val fixture = Fixture()
                everySuspend { fixture.updateAppointment(any()) } throws error
                val sut = fixture.sut()

                whenn()
                sut.saveAction.onClick()

                then()
                assertEquals(
                    message.format("10:00–14:00, 15:00–18:00"),
                    sut.uiState.timePicker.textField.supportingTextRes,
                )
                assertFalse(sut.saveAction.isEnabled)
            }
        }

    @Test
    fun `clears a schedule error when another date is picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointment(any()) } throws
            UpdateAppointment.Error.DateIsNotAllowed()
        val sut = fixture.sut()
        sut.saveAction.onClick()

        whenn()
        sut.pickDate(LocalDate(2030, 1, 12))

        then()
        assertEquals(null, sut.uiState.datePicker.textField.supportingTextRes)
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `explains rejected edits`() = runUnitTest {
        listOf(
            UpdateAppointment.Error.DateInPast() to
                AppointmentsRes.strings.appointments_date_in_past_error,
            UpdateAppointment.Error.AppointmentOverlap() to
                AppointmentsRes.strings.appointments_create_overlap_error,
            UpdateAppointment.Error.InvalidServiceSelection() to
                AppointmentsRes.strings.appointments_create_services_changed_error,
            UpdateAppointment.Error.ServiceNotFound() to
                AppointmentsRes.strings.appointments_complete_service_not_found_error,
            UpdateAppointment.Error.EmployeeNotFound() to
                AppointmentsRes.strings.appointments_employee_not_found_error,
            UpdateAppointment.Error.EmployeeSuspended() to
                AppointmentsRes.strings.appointments_details_employee_suspended_error,
        ).forEach { (error, expected) ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.updateAppointment(any()) } throws error
            val sut = fixture.sut()

            whenn()
            sut.saveAction.onClick()

            then()
            assertEquals(listOf(expected.desc()), sut.notificationMessages())
            assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
            assertFalse(sut.hasSuccessHaptic())
        }
    }

    @Test
    fun `refreshes options when a selected service no longer exists`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointment(any()) } throws
            UpdateAppointment.Error.ServiceNotFound()
        val sut = fixture.sut()

        whenn()
        sut.saveAction.onClick()

        then()
        verifySuspend(VerifyMode.exactly(2)) { fixture.getAppointmentOptions(fixture.businessId) }
    }

    @Test
    fun `refreshes the appointment and goes back when it can no longer be edited`() = runUnitTest {
        listOf(
            UpdateAppointment.Error.EditWindowClosed() to
                AppointmentsRes.strings.appointments_edit_window_closed_error,
            UpdateAppointment.Error.AppointmentNotScheduled() to
                AppointmentsRes.strings.appointments_edit_window_closed_error,
            UpdateAppointment.Error.ConcurrentModification() to
                AppointmentsRes.strings.appointments_concurrent_modification_error,
        ).forEach { (error, expected) ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.updateAppointment(any()) } throws error
            val sut = fixture.sut()

            whenn()
            sut.saveAction.onClick()

            then()
            sut.assertClosedWith(expected)
            verifySuspend { fixture.getAppointment.refresh(fixture.appointment.id) }
        }
    }

    private fun AppointmentEditViewModel.assertClosedWith(expected: StringResource) {
        val message = uiState.notifications.assertSingle<PresentationNotification.GlobalMessage>()
        assertEquals(expected.desc(), message.text)
        assertEquals(PresentationNotification.GlobalMessage.State.ERROR, message.state)
        assertEquals(
            listOf<AppointmentEditDestination>(AppointmentEditDestination.Back),
            uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows cancel for a scheduled appointment that can still be cancelled`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.cancelButton.isVisible)
    }

    @Test
    fun `hides cancel for completed and no-show appointments`() = runUnitTest {
        given()
        val statuses = listOf(AppointmentStatus.COMPLETED, AppointmentStatus.NO_SHOW)

        whenn()
        val visible = statuses.map { Fixture(status = it).sut().uiState.cancelButton.isVisible }

        then()
        assertEquals(listOf(false, false), visible)
    }

    @Test
    fun `asks for a reason before cancelling`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.cancelButton.onClick?.invoke()

        then()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.InputMessage>()
        assertEquals(AppointmentsRes.strings.appointments_details_cancel.desc(), dialog.message)
        verifySuspend(VerifyMode.not) { fixture.cancelAppointment(any(), any(), any()) }
    }

    @Test
    fun `cancels the appointment with the entered reason`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.cancelAppointment(any(), any(), any()) } returns
            fixture.appointment.copy(status = AppointmentStatus.CANCELLED)
        val sut = fixture.sut()

        whenn()
        sut.confirmCancellation("Client is ill")

        then()
        verifySuspend {
            fixture.cancelAppointment(fixture.appointment.id, fixture.businessId, "Client is ill")
        }
    }

    @Test
    fun `plays success haptic and goes back when the appointment is cancelled`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.cancelAppointment(any(), any(), any()) } returns
            fixture.appointment.copy(status = AppointmentStatus.CANCELLED)
        val sut = fixture.sut()

        whenn()
        sut.confirmCancellation("reason")

        then()
        assertTrue(sut.hasSuccessHaptic())
        assertEquals(
            listOf<AppointmentEditDestination>(AppointmentEditDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `does not play success haptic when cancelling fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.cancelAppointment(any(), any(), any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.confirmCancellation("reason")

        then()
        assertFalse(sut.hasSuccessHaptic())
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `refreshes the appointment and goes back when it can no longer be cancelled`() =
        runUnitTest {
            listOf(
                CancelAppointment.Error.EditWindowClosed(),
                CancelAppointment.Error.AppointmentAlreadyCancelled(),
                CancelAppointment.Error.AppointmentAlreadyCompleted(),
                CancelAppointment.Error.AppointmentMarkedNoShow(),
            ).forEach { error ->
                given()
                val fixture = Fixture()
                everySuspend { fixture.cancelAppointment(any(), any(), any()) } throws error
                val sut = fixture.sut()

                whenn()
                sut.confirmCancellation("reason")

                then()
                sut.assertClosedWith(AppointmentsRes.strings.appointments_edit_window_closed_error)
                verifySuspend { fixture.getAppointment.refresh(fixture.appointment.id) }
            }
        }

    private fun AppointmentEditViewModel.confirmCancellation(reason: String) {
        uiState.cancelButton.onClick?.invoke()
        val dialog = uiState.notifications.assertSingle<PresentationNotification.InputMessage>()
        uiState.notifications.removeFirst()
        dialog.onConfirm(reason)
    }

    @Test
    fun `goes back on back click`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<AppointmentEditDestination>(AppointmentEditDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `titles the screen and the buttons`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_edit_title.desc(),
            sut.uiState.appBar.title,
        )
        assertEquals(DesignSystem.strings.action_save.desc(), sut.saveAction.contentDescription)
        assertEquals(
            AppointmentsRes.strings.appointments_edit_cancel.desc(),
            sut.uiState.cancelButton.text,
        )
    }

    private val AppointmentEditViewModel.saveAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single {
                it.contentDescription ==
                    DesignSystem.strings.action_save.desc()
            }
        }
}
