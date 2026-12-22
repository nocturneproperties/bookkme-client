package me.bookk.feature.appointments.presentation.screen.create

import dev.icerock.moko.resources.desc.StringDesc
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.presentation.VmArgs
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
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.designsystem.uistate.pickedGroups
import me.bookk.designsystem.uistate.quantityOf
import me.bookk.feature.appointments.domain.api.CreateAppointment
import me.bookk.feature.appointments.domain.api.GetAppointmentOptions
import me.bookk.feature.appointments.domain.api.GetClientSnapshot
import me.bookk.feature.appointments.domain.api.ObserveAppointmentOptions
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentDraft
import me.bookk.feature.appointments.domain.api.entity.ClientSnapshot
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import me.bookk.feature.appointments.presentation.FakeAppointmentsStateFactory
import me.bookk.feature.business.domain.api.entity.WorkHour
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid

class AppointmentCreateViewModelTest {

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
        val client = ClientSnapshot.stub()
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
        val options = MutableStateFlow(listOf(haircut, coloring))
        val observeAppointmentOptions = mock<ObserveAppointmentOptions> {
            every { invoke() } returns options
        }
        val getAppointmentOptions = mock<GetAppointmentOptions> {
            everySuspend { invoke(any()) } returns options.value
        }
        val getClientSnapshot = mock<GetClientSnapshot> {
            everySuspend { invoke(client.id) } returns client
        }
        val createAppointment = mock<CreateAppointment>()
        val errorMapper = FakeErrorMapper()
        val drafts = Capture.slot<AppointmentDraft>()

        fun sut() = AppointmentCreateViewModel(
            businessId = businessId,
            getAppointmentOptions = getAppointmentOptions,
            observeAppointmentOptions = observeAppointmentOptions,
            getClientSnapshot = getClientSnapshot,
            createAppointment = createAppointment,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = FakeAppointmentsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    private fun AppointmentCreateViewModel.fillValidForm(client: ClientSnapshot) {
        uiState.onClientPicked(client.id)
        uiState.onServicesPicked(listOf(uiState.servicePicker.options.first().item.id))
        uiState.datePicker.datePicker.onDatePicked?.invoke(LocalDate(2030, 1, 10))
        uiState.timePicker.timePicker.onTimePicked?.invoke(LocalTime(14, 30))
    }

    @Test
    fun `shows create in the app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(DesignSystem.strings.action_create.desc(), sut.createAction.contentDescription)
    }

    @Test
    fun `loads services as picker options`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(fixture.haircut, fixture.coloring),
            sut.uiState.servicePicker.options.map { it.item },
        )
    }

    @Test
    fun `refreshes appointment options of business on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getAppointmentOptions(fixture.businessId) }
    }

    @Test
    fun `updates service options when observed options change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.options.value = listOf(fixture.coloring)

        then()
        assertEquals(listOf(fixture.coloring), sut.uiState.servicePicker.options.map { it.item })
    }

    @Test
    fun `updates selected service details and subtotal from observed options`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)
        val updated = fixture.haircut.copy(
            name = "Updated haircut",
            price = Money(12000L, Money.SupportedCurrency.UAH),
            duration = 45.minutes,
        )

        whenn()
        fixture.options.value = listOf(updated)

        then()
        assertEquals(listOf(updated), sut.uiState.servicePicker.selectedItems.map { it.item.item })
        assertEquals(updated.price.toString(), sut.uiState.subtotalPrice)
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `removes missing selections and recalculates subtotal`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)
        sut.uiState.onServicesPicked(listOf(fixture.haircut.id, fixture.coloring.id))

        whenn()
        fixture.options.value = listOf(fixture.coloring)

        then()
        assertEquals(
            listOf(fixture.coloring),
            sut.uiState.servicePicker.selectedItems.map { it.item.item },
        )
        assertEquals(fixture.coloring.price.toString(), sut.uiState.subtotalPrice)
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `disables creation and clears subtotal when all selections disappear`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        fixture.options.value = listOf(fixture.coloring)

        then()
        assertTrue(sut.uiState.servicePicker.selectedItems.isEmpty())
        assertEquals("", sut.uiState.subtotalPrice)
        assertEquals("".desc(), sut.uiState.subtotalLabel)
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `preserves other form fields when service options change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)
        sut.uiState.note.text = "Window seat"

        whenn()
        fixture.options.value =
            listOf(fixture.haircut.copy(duration = 45.minutes))

        then()
        assertEquals(fixture.client.fullName, sut.uiState.clientField.text)
        assertEquals(LocalDate(2030, 1, 10), sut.uiState.datePicker.datePicker.pickedDate)
        assertEquals(LocalTime(14, 30), sut.uiState.timePicker.timePicker.pickedTime)
        assertEquals("Window seat", sut.uiState.note.text)
        verifySuspend(VerifyMode.exactly(0)) { fixture.createAppointment(any()) }
    }

    @Test
    fun `keeps creation disabled while refreshed services arrive during a pending booking`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val result = CompletableDeferred<Appointment>()
            everySuspend { fixture.createAppointment(any()) } calls { result.await() }
            val sut = fixture.sut()
            sut.fillValidForm(fixture.client)
            sut.createAction.onClick()

            whenn()
            fixture.options.value =
                listOf(fixture.haircut.copy(duration = 45.minutes))

            then()
            assertTrue(sut.createAction.isLoading)
            assertFalse(sut.createAction.isEnabled)
            result.completeExceptionally(CreateAppointment.Error.DurationChanged())
            assertFalse(sut.createAction.isLoading)
            assertTrue(sut.createAction.isEnabled)
        }

    @Test
    fun `does not retry booking automatically after refreshed services and a quote rejection`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val updated = fixture.haircut.copy(price = Money(12000L, Money.SupportedCurrency.UAH))
            everySuspend { fixture.createAppointment(any()) } calls {
                fixture.options.value = listOf(updated)
                throw CreateAppointment.Error.PriceChanged()
            }
            val sut = fixture.sut()
            sut.fillValidForm(fixture.client)

            whenn()
            sut.createAction.onClick()

            then()
            assertEquals(updated.price.toString(), sut.uiState.subtotalPrice)
            assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
            assertEquals(
                AppointmentsRes.strings.appointments_create_price_changed_error.desc(),
                sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
            )
            verifySuspend(VerifyMode.exactly(1)) { fixture.createAppointment(any()) }
        }

    @Test
    fun `submits refreshed selected services on the next explicit booking attempt`() = runUnitTest {
        given()
        val fixture = Fixture()
        val updated = fixture.haircut.copy(price = Money(12000L, Money.SupportedCurrency.UAH))
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)
        fixture.options.value = listOf(updated)
        everySuspend { fixture.createAppointment(capture(fixture.drafts)) } returns
            Appointment.stub()

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(listOf(updated), fixture.drafts.get().services)
    }

    @Test
    fun `shows mapped error when options observation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.observeAppointmentOptions() } returns failOnceThenSuspend()

        whenn()
        fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `picks services on a chooser screen`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(SingleSelectFieldState.PickerType.SCREEN, sut.uiState.servicePicker.pickerType)
    }

    @Test
    fun `shows a placeholder while no services are picked`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_create_services_empty.desc(),
            sut.uiState.servicePicker.placeholder,
        )
    }

    @Test
    fun `enables create only when client services date and time are picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.fillValidForm(fixture.client)

        then()
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `keeps create disabled without time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.onClientPicked(fixture.client.id)
        sut.uiState.onServicesPicked(listOf(sut.uiState.servicePicker.options.first().item.id))
        sut.uiState.datePicker.datePicker.onDatePicked?.invoke(LocalDate(2030, 1, 10))

        then()
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `sums subtotal of picked services`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.onServicesPicked(sut.uiState.servicePicker.options.map { it.item.id })

        then()
        assertEquals(
            (fixture.haircut.price + fixture.coloring.price).toString(),
            sut.uiState.subtotalPrice,
        )
    }

    @Test
    fun `clears subtotal when all services are removed`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.onServicesPicked(sut.uiState.servicePicker.options.map { it.item.id })

        whenn()
        sut.uiState.servicePicker.onItemsRemoveRequested(
            sut.uiState.servicePicker.selectedItems.map { it.item },
        )

        then()
        assertEquals("", sut.uiState.subtotalPrice)
        assertEquals("".desc(), sut.uiState.subtotalLabel)
    }

    @Test
    fun `keeps the quantity of a service that stays picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        val haircut = sut.uiState.servicePicker.options.first()
        sut.uiState.onServicesPicked(listOf(fixture.haircut.id))
        sut.uiState.servicePicker.onQuantityIncreaseRequested(haircut)

        whenn()
        sut.uiState.onServicesPicked(listOf(fixture.haircut.id, fixture.coloring.id))

        then()
        assertEquals(
            listOf(fixture.haircut.id to 2, fixture.coloring.id to 1),
            sut.uiState.servicePicker.selectedItems.map { it.item.item.id to it.quantity },
        )
    }

    @Test
    fun `removes services left unselected in the services picker`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.onServicesPicked(listOf(fixture.haircut.id, fixture.coloring.id))

        whenn()
        sut.uiState.onServicesPicked(listOf(fixture.coloring.id))

        then()
        assertEquals(
            listOf(fixture.coloring),
            sut.uiState.servicePicker.selectedItems.map { it.item.item },
        )
        assertEquals(fixture.coloring.price.toString(), sut.uiState.subtotalPrice)
    }

    @Test
    fun `ignores picked ids that are not service options`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.onServicesPicked(listOf(Uuid.random(), fixture.haircut.id))

        then()
        assertEquals(
            listOf(fixture.haircut),
            sut.uiState.servicePicker.selectedItems.map { it.item.item },
        )
    }

    @Test
    fun `shows picked services under their service group`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.options.value = listOf(fixture.haircut, fixture.coloring)
        val sut = fixture.sut()

        whenn()
        sut.uiState.onServicesPicked(listOf(fixture.coloring.id, fixture.haircut.id))

        then()
        assertEquals(
            listOf<StringDesc?>("Color".desc(), "Hair".desc()),
            sut.uiState.servicePicker.pickedGroups().map { it.group?.name },
        )
    }

    @Test
    fun `opens the services picker with the picked services`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.onServicesPicked(listOf(fixture.coloring.id, fixture.haircut.id))

        then()
        assertEquals(
            listOf(fixture.coloring.id, fixture.haircut.id),
            sut.uiState.servicePicker.pickedServiceIds(),
        )
    }

    @Test
    fun `lets the quantity of picked services change`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.servicePicker.isQuantityEditable)
    }

    @Test
    fun `adds one more of a picked service when its quantity is increased`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        val haircut = sut.uiState.servicePicker.options.first()
        sut.uiState.onServicesPicked(listOf(haircut.item.id))

        whenn()
        sut.uiState.servicePicker.onQuantityIncreaseRequested(haircut)

        then()
        assertEquals(2, sut.uiState.servicePicker.quantityOf(haircut))
    }

    @Test
    fun `removes a service when its quantity is decreased from one`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        val haircut = sut.uiState.servicePicker.options.first()
        sut.uiState.onServicesPicked(listOf(haircut.item.id))

        whenn()
        sut.uiState.servicePicker.onQuantityDecreaseRequested(haircut)

        then()
        assertTrue(sut.uiState.servicePicker.selectedItems.isEmpty())
        assertEquals("", sut.uiState.subtotalPrice)
    }

    @Test
    fun `names a single service in the subtotal`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        val haircut = sut.uiState.servicePicker.options.first()

        whenn()
        sut.uiState.onServicesPicked(listOf(haircut.item.id))

        then()
        assertEquals(
            AppointmentsRes.plurals.appointments_create_subtotal.format(1, 1),
            sut.uiState.subtotalLabel,
        )
    }

    @Test
    fun `shows the service duration in the app language`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = fixture.haircut.copy(duration = 90.minutes)

        whenn()
        val option = ServicePickerPresentation(service)

        then()
        assertEquals(90.minutes.toStringDesc(), option.duration)
    }

    @Test
    fun `counts quantities in the subtotal`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        val haircut = sut.uiState.servicePicker.options.first()
        sut.uiState.onServicesPicked(sut.uiState.servicePicker.options.map { it.item.id })

        whenn()
        sut.uiState.servicePicker.onQuantityIncreaseRequested(haircut)

        then()
        assertEquals(
            (fixture.haircut.price + fixture.haircut.price + fixture.coloring.price).toString(),
            sut.uiState.subtotalPrice,
        )
        assertEquals(
            AppointmentsRes.plurals.appointments_create_subtotal.format(3, 3),
            sut.uiState.subtotalLabel,
        )
    }

    @Test
    fun `disables create when the last service quantity is decreased away`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        sut.uiState.servicePicker.onQuantityDecreaseRequested(
            sut.uiState.servicePicker.options.first(),
        )

        then()
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `creates appointment draft with a service repeated by its quantity`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(capture(fixture.drafts)) } returns
            Appointment.stub()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)
        sut.uiState.servicePicker.onQuantityIncreaseRequested(
            sut.uiState.servicePicker.options.first(),
        )

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(listOf(fixture.haircut, fixture.haircut), fixture.drafts.get().services)
    }

    @Test
    fun `creates appointment draft from picked values and goes back`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(capture(fixture.drafts)) } returns
            Appointment.stub()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)
        sut.uiState.note.text = "Window seat"

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(
            AppointmentDraft(
                businessId = fixture.businessId,
                client = fixture.client,
                services = listOf(fixture.haircut),
                date = LocalDateTime(2030, 1, 10, 14, 30),
                note = "Window seat",
            ),
            fixture.drafts.get(),
        )
        assertEquals(
            listOf<AppointmentCreateDestination>(AppointmentCreateDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `plays success haptic when appointment is created`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } returns Appointment.stub()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        sut.createAction.onClick()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.SuccessHaptic>()
    }

    @Test
    fun `does not play success haptic when appointment creation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } throws TestException()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        sut.createAction.onClick()

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `opens the client picker when the client field is tapped`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.onClientFieldClick()

        then()
        assertTrue(sut.uiState.isClientPickerVisible)
    }

    @Test
    fun `shows the picked client and closes the client picker`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.onClientFieldClick()

        whenn()
        sut.uiState.onClientPicked(fixture.client.id)

        then()
        assertEquals(fixture.client.fullName, sut.uiState.clientField.text)
        assertFalse(sut.uiState.isClientPickerVisible)
    }

    @Test
    fun `shows an error and keeps creation disabled when the picked client cannot be read`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val missingId = Uuid.random()
            everySuspend { fixture.getClientSnapshot(missingId) } throws TestException()
            val sut = fixture.sut()

            whenn()
            sut.uiState.onClientPicked(missingId)

            then()
            fixture.errorMapper.assertMappedSingle(TestException::class)
            assertEquals("", sut.uiState.clientField.text)
            assertFalse(sut.createAction.isEnabled)
        }

    @Test
    fun `does not create without picked client`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.createAction.onClick()

        then()
        verifySuspend(VerifyMode.not) { fixture.createAppointment(any()) }
    }

    @Test
    fun `shows message when appointment overlaps`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } throws
            CreateAppointment.Error.AppointmentOverlap()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        sut.createAction.onClick()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
    }

    @Test
    fun `explains employee requirement when caller is not an employee`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } throws
            CreateAppointment.Error.NotAnEmployee()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        sut.createAction.onClick()

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            AppointmentsRes.strings.appointments_create_not_employee_error.desc(),
            message.message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `marks date field invalid when date is not allowed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } throws
            CreateAppointment.Error.DateIsNotAllowed()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(ValidationState.ERROR, sut.uiState.datePicker.textField.validationState)
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `marks time field invalid when time is not allowed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } throws
            CreateAppointment.Error.TimeIsNotAllowed()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(ValidationState.ERROR, sut.uiState.timePicker.textField.validationState)
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `marks date field with employee day error when employee does not work that day`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.createAppointment(any()) } throws
                CreateAppointment.Error.EmployeeDateIsNotAllowed()
            val sut = fixture.sut()
            sut.fillValidForm(fixture.client)

            whenn()
            sut.createAction.onClick()

            then()
            assertEquals(ValidationState.ERROR, sut.uiState.datePicker.textField.validationState)
            assertEquals(
                AppointmentsRes.strings.appointments_employee_date_error.desc(),
                sut.uiState.datePicker.textField.supportingTextRes,
            )
            assertFalse(sut.createAction.isEnabled)
        }

    @Test
    fun `marks time field with employee hours error when time is outside employee hours`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.createAppointment(any()) } throws
                CreateAppointment.Error.EmployeeTimeIsNotAllowed()
            val sut = fixture.sut()
            sut.fillValidForm(fixture.client)

            whenn()
            sut.createAction.onClick()

            then()
            assertEquals(ValidationState.ERROR, sut.uiState.timePicker.textField.validationState)
            assertEquals(
                AppointmentsRes.strings.appointments_employee_time_error.desc(),
                sut.uiState.timePicker.textField.supportingTextRes,
            )
            assertFalse(sut.createAction.isEnabled)
        }

    @Test
    fun `shows the business hours of the day when the time is outside them`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } throws
            CreateAppointment.Error.TimeIsNotAllowed(
                listOf(
                    WorkHour(LocalTime(10, 0), LocalTime(14, 0)),
                    WorkHour(LocalTime(15, 0), LocalTime(18, 0)),
                ),
            )
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_business_hours_error
                .format("10:00–14:00, 15:00–18:00"),
            sut.uiState.timePicker.textField.supportingTextRes,
        )
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `shows the employee hours of the day when the time is outside them`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } throws
            CreateAppointment.Error.EmployeeTimeIsNotAllowed(
                listOf(
                    WorkHour(LocalTime(10, 0), LocalTime(14, 0)),
                    WorkHour(LocalTime(15, 0), LocalTime(18, 0)),
                ),
            )
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_employee_hours_error
                .format("10:00–14:00, 15:00–18:00"),
            sut.uiState.timePicker.textField.supportingTextRes,
        )
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `clears employee day error when a new date is picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } throws
            CreateAppointment.Error.EmployeeDateIsNotAllowed()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)
        sut.createAction.onClick()

        whenn()
        sut.uiState.datePicker.datePicker.onDatePicked?.invoke(LocalDate(2030, 1, 2))

        then()
        assertEquals(ValidationState.DEFAULT, sut.uiState.datePicker.textField.validationState)
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `clears date and time errors when a new time is picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } throws
            CreateAppointment.Error.TimeIsNotAllowed()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)
        sut.createAction.onClick()

        whenn()
        sut.uiState.timePicker.timePicker.onTimePicked?.invoke(LocalTime(15, 0))

        then()
        assertEquals(ValidationState.DEFAULT, sut.uiState.timePicker.textField.validationState)
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `shows mapped error when creation fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createAppointment(any()) } throws TestException()
        val sut = fixture.sut()
        sut.fillValidForm(fixture.client)

        whenn()
        sut.createAction.onClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.createAction.isLoading)
    }

    @Test
    fun `keeps the screen quiet when options cannot be refreshed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAppointmentOptions(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `explains appointment creation failures`() = runUnitTest {
        listOf(
            CreateAppointment.Error.PriceChanged() to
                AppointmentsRes.strings.appointments_create_price_changed_error,
            CreateAppointment.Error.DurationChanged() to
                AppointmentsRes.strings.appointments_create_duration_changed_error,
            CreateAppointment.Error.ServicesChanged() to
                AppointmentsRes.strings.appointments_create_services_changed_error,
            CreateAppointment.Error.ServiceNotFound() to
                AppointmentsRes.strings.appointments_complete_service_not_found_error,
            CreateAppointment.Error.EmptyServices() to
                AppointmentsRes.strings.appointments_create_empty_services_error,
            CreateAppointment.Error.DateInPast() to
                AppointmentsRes.strings.appointments_date_in_past_error,
            CreateAppointment.Error.OfferAlreadyUsed() to
                AppointmentsRes.strings.appointments_create_offer_used_error,
            CreateAppointment.Error.EmployeeNotFound() to
                AppointmentsRes.strings.appointments_employee_not_found_error,
            CreateAppointment.Error.ClientNotFound() to
                AppointmentsRes.strings.appointments_client_not_found_error,
            CreateAppointment.Error.EmployeeSuspended() to
                AppointmentsRes.strings.appointments_details_employee_suspended_error,
        ).forEach { (error, expected) ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.createAppointment(any()) } throws error
            val sut = fixture.sut()
            sut.fillValidForm(fixture.client)

            whenn()
            sut.createAction.onClick()

            then()
            assertEquals(
                listOf(expected.desc()),
                sut.uiState.notifications.presentationNotification
                    .filterIsInstance<PresentationNotification.Message>()
                    .map { it.message },
            )
            assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
            assertTrue(
                sut.uiState.notifications.presentationNotification.none {
                    it is PresentationNotification.SuccessHaptic
                },
            )
        }
    }

    private val AppointmentCreateViewModel.createAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single {
                it.contentDescription ==
                    DesignSystem.strings.action_create.desc()
            }
        }
}
