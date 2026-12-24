package me.bookk.feature.services.presentation.service.add

import dev.icerock.moko.resources.desc.desc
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
import kotlinx.coroutines.flow.MutableStateFlow
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.feature.services.domain.api.GetBusinessCurrency
import me.bookk.feature.services.domain.api.group.GetServiceGroups
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.domain.api.service.CreateService
import me.bookk.feature.services.domain.api.service.GetServiceEmployees
import me.bookk.feature.services.domain.api.service.entity.Service
import me.bookk.feature.services.domain.api.service.entity.ServiceEmployee
import me.bookk.feature.services.presentation.FakeServicesStateFactory
import me.bookk.feature.services.presentation.service.ServiceEmployeeOption
import me.bookk.feature.services.presentation.service.ServiceGroupOption
import me.bookk.feature.services.presentation.stubGroup
import me.bookk.feature.services.presentation.stubServiceEmployee
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid

class AddServiceViewModelTest {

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
        val group = stubGroup("Hair", businessId)
        val groups = MutableStateFlow(listOf(group))
        val createService = mock<CreateService>()
        val getServiceGroups = mock<GetServiceGroups> {
            every { flow() } returns groups
            everySuspend { refresh(any()) } returns listOf(group)
        }
        val getBusinessCurrency = mock<GetBusinessCurrency> {
            everySuspend { invoke(any()) } returns Money.SupportedCurrency.UAH
        }
        val employees = MutableStateFlow(emptyList<ServiceEmployee>())
        val getServiceEmployees = mock<GetServiceEmployees> {
            every { flow(any()) } returns employees
            everySuspend { refresh(any()) } returns Unit
        }
        val errorMapper = FakeErrorMapper()
        val created = Capture.slot<Service>()
        val employeeIds = Capture.slot<Set<Uuid>>()

        fun sut() = AddServiceViewModel(
            businessId = businessId,
            createService = createService,
            getServiceGroups = getServiceGroups,
            getBusinessCurrency = getBusinessCurrency,
            getServiceEmployees = getServiceEmployees,
            stateFactory = FakeServicesStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    private fun AddServiceViewModel.pickGroup(group: ServiceGroup) {
        uiState.group.onItemPicked(ServiceGroupOption(group))
    }

    private fun AddServiceViewModel.fillValidForm(
        group: ServiceGroup = stubGroup(),
        duration: String = "30",
        price: String = "12,5",
    ) {
        pickGroup(group)
        (uiState.name as FakeTextFieldState).type("Haircut")
        (uiState.duration as FakeTextFieldState).type(duration)
        (uiState.price as FakeTextFieldState).type(price)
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
    fun `shows small app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(TopBarSize.SMALL, sut.uiState.appBar.size)
    }

    @Test
    fun `makes a new service available to clients by default`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.enabled.isChecked)
        assertEquals(
            ServicesRes.strings.services_create_visible_on_hint.desc(),
            sut.uiState.enabled.supportingTextRes,
        )
    }

    @Test
    fun `explains staff only booking when new service is hidden`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.enabled.onCheckedChange?.invoke(false)

        then()
        assertFalse(sut.uiState.enabled.isChecked)
        assertEquals(
            ServicesRes.strings.services_create_visible_off_hint.desc(),
            sut.uiState.enabled.supportingTextRes,
        )
    }

    @Test
    fun `picks groups on a screen`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(SingleSelectFieldState.PickerType.SCREEN, sut.uiState.group.pickerType)
    }

    @Test
    fun `shows the picked group`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.groups.value = listOf(fixture.group, stubGroup("Nails", fixture.businessId))
        val sut = fixture.sut()
        val brows = stubGroup("Brows", fixture.businessId)

        whenn()
        sut.pickGroup(brows)

        then()
        assertEquals("Brows", sut.uiState.group.textField.text)
        assertEquals(ServiceGroupOption(brows), sut.uiState.group.selectedItem)
    }

    @Test
    fun `refreshes groups of the business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getServiceGroups.refresh(fixture.businessId) }
    }

    @Test
    fun `preselects the only group of the business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("Hair", sut.uiState.group.textField.text)
    }

    @Test
    fun `preselects a group once it becomes the only one`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.groups.value = emptyList()
        val sut = fixture.sut()

        whenn()
        fixture.groups.value = listOf(fixture.group)

        then()
        assertEquals("Hair", sut.uiState.group.textField.text)
    }

    @Test
    fun `does not preselect a group when the business has several`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.groups.value = listOf(fixture.group, stubGroup("Nails", fixture.businessId))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("", sut.uiState.group.textField.text)
    }

    @Test
    fun `keeps the picked group when other groups change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val nails = stubGroup("Nails", fixture.businessId)
        fixture.groups.value = listOf(fixture.group, nails)
        val sut = fixture.sut()
        sut.pickGroup(nails)

        whenn()
        fixture.groups.value = listOf(nails, stubGroup("Brows", fixture.businessId))

        then()
        assertEquals("Nails", sut.uiState.group.textField.text)
    }

    @Test
    fun `shows the new name of the picked group`() = runUnitTest {
        given()
        val fixture = Fixture()
        val nails = stubGroup("Nails", fixture.businessId)
        fixture.groups.value = listOf(fixture.group, nails)
        val sut = fixture.sut()
        sut.pickGroup(nails)

        whenn()
        fixture.groups.value = listOf(fixture.group, nails.copy(name = "Nail art"))

        then()
        assertEquals("Nail art", sut.uiState.group.textField.text)
    }

    @Test
    fun `clears the picked group when it is deleted`() = runUnitTest {
        given()
        val fixture = Fixture()
        val nails = stubGroup("Nails", fixture.businessId)
        val brows = stubGroup("Brows", fixture.businessId)
        fixture.groups.value = listOf(fixture.group, nails, brows)
        val sut = fixture.sut()
        sut.pickGroup(nails)

        whenn()
        fixture.groups.value = listOf(fixture.group, brows)

        then()
        assertNull(sut.uiState.group.selectedItem)
        assertEquals("", sut.uiState.group.textField.text)
    }

    @Test
    fun `disables create when the picked group is deleted`() = runUnitTest {
        given()
        val fixture = Fixture()
        val nails = stubGroup("Nails", fixture.businessId)
        val brows = stubGroup("Brows", fixture.businessId)
        fixture.groups.value = listOf(fixture.group, nails, brows)
        val sut = fixture.sut()
        sut.fillValidForm(group = nails)

        whenn()
        fixture.groups.value = listOf(fixture.group, brows)

        then()
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `preselects the remaining group when the picked one is deleted`() = runUnitTest {
        given()
        val fixture = Fixture()
        val nails = stubGroup("Nails", fixture.businessId)
        fixture.groups.value = listOf(fixture.group, nails)
        val sut = fixture.sut()
        sut.pickGroup(nails)

        whenn()
        fixture.groups.value = listOf(fixture.group)

        then()
        assertEquals("Hair", sut.uiState.group.textField.text)
    }

    @Test
    fun `disables create until the form is complete`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        (sut.uiState.name as FakeTextFieldState).type("Haircut")

        then()
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `enables create when group name duration and price are valid`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.fillValidForm()

        then()
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `keeps only digits in duration`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        (sut.uiState.duration as FakeTextFieldState).type("4a5")

        then()
        assertEquals("45", sut.uiState.duration.text)
    }

    @Test
    fun `normalizes comma price to dot`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        (sut.uiState.price as FakeTextFieldState).type("12,50 грн")

        then()
        assertEquals("12.50", sut.uiState.price.text)
        assertTrue(sut.uiState.price.isValid)
    }

    @Test
    fun `marks unparseable price invalid`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        (sut.uiState.price as FakeTextFieldState).type("1.2.3")

        then()
        assertFalse(sut.uiState.price.isValid)
    }

    @Test
    fun `creates service with duration in minutes shown by the field suffix`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.createService(capture(fixture.created), capture(fixture.employeeIds))
        } calls
            { (service: Service) -> service }
        val sut = fixture.sut()
        sut.fillValidForm(duration = "30")

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(30.minutes, fixture.created.get().duration)
    }

    @Test
    fun `creates a staff only service when it is hidden`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.createService(capture(fixture.created), capture(fixture.employeeIds))
        } calls
            { (service: Service) -> service }
        val sut = fixture.sut()
        sut.fillValidForm(group = fixture.group, price = "12,5")
        sut.uiState.enabled.onCheckedChange?.invoke(false)

        whenn()
        sut.createAction.onClick()

        then()
        assertFalse(fixture.created.get().isAvailable)
    }

    @Test
    fun `creates service with picked group price and visibility then goes back`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.createService(capture(fixture.created), capture(fixture.employeeIds))
        } calls
            { (service: Service) -> service }
        val sut = fixture.sut()
        sut.fillValidForm(group = fixture.group, price = "12,5")

        whenn()
        sut.createAction.onClick()

        then()
        val service = fixture.created.get()
        assertEquals("Haircut", service.name)
        assertEquals(fixture.group, service.group)
        assertEquals(Money(12.5, Money.SupportedCurrency.UAH), service.price)
        assertTrue(service.isAvailable)
        assertEquals(
            listOf<AddServiceDestination>(AddServiceDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `plays success haptic when service is created`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createService(any(), any()) } calls { (service: Service) -> service }
        val sut = fixture.sut()
        sut.fillValidForm()

        whenn()
        sut.createAction.onClick()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.SuccessHaptic>()
    }

    @Test
    fun `does not play success haptic when service creation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createService(any(), any()) } throws TestException()
        val sut = fixture.sut()
        sut.fillValidForm()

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
    fun `does not create service without picked group`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.groups.value = listOf(fixture.group, stubGroup("Nails", fixture.businessId))
        val sut = fixture.sut()

        whenn()
        sut.createAction.onClick()

        then()
        verifySuspend(VerifyMode.not) { fixture.createService(any(), any()) }
    }

    @Test
    fun `shows mapped error when creation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createService(any(), any()) } throws TestException()
        val sut = fixture.sut()
        sut.fillValidForm()

        whenn()
        sut.createAction.onClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.createAction.isLoading)
    }

    @Test
    fun `keeps the screen quiet when groups cannot be refreshed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getServiceGroups.refresh(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `explains service validation failures`() = runUnitTest {
        listOf(
            CreateService.Error.NameAlreadyExists() to
                ServicesRes.strings.services_name_exists_error,
            CreateService.Error.InvalidName() to ServicesRes.strings.services_invalid_name_error,
            CreateService.Error.GroupNotFound() to
                ServicesRes.strings.services_group_not_found_error,
            CreateService.Error.InvalidPricePrecision() to
                ServicesRes.strings.services_price_precision_error,
            CreateService.Error.ServicesLimitReached() to
                ServicesRes.strings.services_limit_reached_error,
            CreateService.Error.EmployeeNotFound() to
                ServicesRes.strings.services_employee_not_found_error,
            CreateService.Error.TooManyEmployees() to
                ServicesRes.strings.services_too_many_employees_error,
        ).forEach { (error, expected) ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.createService(any(), any()) } throws error
            val sut = fixture.sut()
            sut.fillValidForm()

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

    @Test
    fun `keeps invalid business currency errors general`() = runUnitTest {
        listOf(
            CreateService.Error.InvalidBusinessCurrency(),
        ).forEach { error ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.createService(any(), any()) } throws error
            val sut = fixture.sut()
            sut.fillValidForm()

            whenn()
            sut.createAction.onClick()

            then()
            fixture.errorMapper.assertMappedSingle(error::class)
        }
    }

    @Test
    fun `offers the employees of the business in the employee picker`() = runUnitTest {
        given()
        val fixture = Fixture()
        val anna = stubServiceEmployee("Anna Kowalska")
        val oleh = stubServiceEmployee("Oleh Shevchenko")
        fixture.employees.value = listOf(anna, oleh)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(ServiceEmployeeOption(anna), ServiceEmployeeOption(oleh)),
            sut.uiState.employees.options,
        )
        assertTrue(sut.uiState.employees.isVisible)
    }

    @Test
    fun `titles the employee picker`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            ServicesRes.strings.services_employees_title.desc(),
            sut.uiState.employees.pickerTitle,
        )
        assertEquals(
            ServicesRes.strings.services_employees_add.desc(),
            sut.uiState.employees.addItemText,
        )
        assertEquals(
            ServicesRes.strings.services_employees_empty.desc(),
            sut.uiState.employees.placeholder,
        )
    }

    @Test
    fun `hides the employee picker when nobody can be picked`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.employees.isVisible)
    }

    @Test
    fun `refreshes the employees of the business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getServiceEmployees.refresh(fixture.businessId) }
    }

    @Test
    fun `keeps the screen quiet when employees cannot be refreshed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getServiceEmployees.refresh(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `creates service provided by the picked employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        val anna = stubServiceEmployee("Anna Kowalska")
        val oleh = stubServiceEmployee("Oleh Shevchenko")
        fixture.employees.value = listOf(anna, oleh)
        everySuspend {
            fixture.createService(capture(fixture.created), capture(fixture.employeeIds))
        } calls
            { (service: Service) -> service }
        val sut = fixture.sut()
        sut.fillValidForm()
        sut.uiState.employees.onItemsPicked(listOf(ServiceEmployeeOption(anna)))
        sut.uiState.employees.onItemsPicked(listOf(ServiceEmployeeOption(oleh)))

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(setOf(anna.id, oleh.id), fixture.employeeIds.get())
    }

    @Test
    fun `creates service without an employee removed from the picked ones`() = runUnitTest {
        given()
        val fixture = Fixture()
        val anna = stubServiceEmployee("Anna Kowalska")
        val oleh = stubServiceEmployee("Oleh Shevchenko")
        fixture.employees.value = listOf(anna, oleh)
        everySuspend {
            fixture.createService(capture(fixture.created), capture(fixture.employeeIds))
        } calls
            { (service: Service) -> service }
        val sut = fixture.sut()
        sut.fillValidForm()
        sut.uiState.employees.onItemsPicked(
            listOf(ServiceEmployeeOption(anna), ServiceEmployeeOption(oleh)),
        )
        sut.uiState.employees.onItemsRemoveRequested(listOf(ServiceEmployeeOption(anna)))

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(setOf(oleh.id), fixture.employeeIds.get())
    }

    @Test
    fun `creates service provided by nobody when no employee is picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.employees.value = listOf(stubServiceEmployee())
        everySuspend {
            fixture.createService(capture(fixture.created), capture(fixture.employeeIds))
        } calls
            { (service: Service) -> service }
        val sut = fixture.sut()
        sut.fillValidForm()

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(emptySet(), fixture.employeeIds.get())
    }

    @Test
    fun `picks the employee of the current user to provide the service`() = runUnitTest {
        given()
        val fixture = Fixture()
        val own = stubServiceEmployee("Anna Kowalska", isCurrentUser = true)
        fixture.employees.value = listOf(own, stubServiceEmployee("Oleh Shevchenko"))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(ServiceEmployeeOption(own)),
            sut.uiState.employees.selectedItems.map { it.item },
        )
    }

    @Test
    fun `picks the employee of the current user once the employees arrive`() = runUnitTest {
        given()
        val fixture = Fixture()
        val own = stubServiceEmployee("Anna Kowalska", isCurrentUser = true)
        val sut = fixture.sut()

        whenn()
        fixture.employees.value = listOf(own)

        then()
        assertEquals(
            listOf(ServiceEmployeeOption(own)),
            sut.uiState.employees.selectedItems.map { it.item },
        )
    }

    @Test
    fun `keeps the employee of the current user unpicked after it is removed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val own = stubServiceEmployee("Anna Kowalska", isCurrentUser = true)
        fixture.employees.value = listOf(own)
        val sut = fixture.sut()
        sut.uiState.employees.onItemsRemoveRequested(listOf(ServiceEmployeeOption(own)))

        whenn()
        fixture.employees.value = listOf(own, stubServiceEmployee("Oleh Shevchenko"))

        then()
        assertTrue(sut.uiState.employees.selectedItems.isEmpty())
    }

    @Test
    fun `creates service provided by the current user by default`() = runUnitTest {
        given()
        val fixture = Fixture()
        val own = stubServiceEmployee("Anna Kowalska", isCurrentUser = true)
        fixture.employees.value = listOf(own, stubServiceEmployee("Oleh Shevchenko"))
        everySuspend {
            fixture.createService(capture(fixture.created), capture(fixture.employeeIds))
        } calls { (service: Service) -> service }
        val sut = fixture.sut()
        sut.fillValidForm()

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(setOf(own.id), fixture.employeeIds.get())
    }

    @Test
    fun `does not pick the employee of the current user after someone else was picked`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val oleh = stubServiceEmployee("Oleh Shevchenko")
            fixture.employees.value = listOf(oleh)
            val sut = fixture.sut()
            sut.uiState.employees.onItemsPicked(listOf(ServiceEmployeeOption(oleh)))

            whenn()
            fixture.employees.value =
                listOf(oleh, stubServiceEmployee("Anna Kowalska", isCurrentUser = true))

            then()
            assertEquals(
                listOf(ServiceEmployeeOption(oleh)),
                sut.uiState.employees.selectedItems.map { it.item },
            )
        }

    @Test
    fun `offers only the employees the user may pick`() = runUnitTest {
        given()
        val fixture = Fixture()
        val own = stubServiceEmployee("Anna Kowalska", isCurrentUser = true)
        fixture.employees.value =
            listOf(own, stubServiceEmployee("Oleh Shevchenko", isPickable = false))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(listOf(ServiceEmployeeOption(own)), sut.uiState.employees.options)
    }

    @Test
    fun `picks employees on a separate screen`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(SingleSelectFieldState.PickerType.SCREEN, sut.uiState.employees.pickerType)
    }

    private val AddServiceViewModel.createAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single {
                it.contentDescription ==
                    DesignSystem.strings.action_create.desc()
            }
        }
}
