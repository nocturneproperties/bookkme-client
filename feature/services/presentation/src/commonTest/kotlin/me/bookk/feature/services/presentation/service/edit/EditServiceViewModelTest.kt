package me.bookk.feature.services.presentation.service.edit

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
import dev.mokkery.verify
import dev.mokkery.verifySuspend
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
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
import me.bookk.feature.services.domain.api.GetServicesPermissions
import me.bookk.feature.services.domain.api.entity.ServicesPermissions
import me.bookk.feature.services.domain.api.group.GetServiceGroups
import me.bookk.feature.services.domain.api.service.DeleteService
import me.bookk.feature.services.domain.api.service.EditService
import me.bookk.feature.services.domain.api.service.GetService
import me.bookk.feature.services.domain.api.service.GetServiceEmployees
import me.bookk.feature.services.domain.api.service.entity.Service
import me.bookk.feature.services.presentation.FakeServicesStateFactory
import me.bookk.feature.services.presentation.service.ServiceEmployeeOption
import me.bookk.feature.services.presentation.service.ServiceGroupOption
import me.bookk.feature.services.presentation.stubGroup
import me.bookk.feature.services.presentation.stubService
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

class EditServiceViewModelTest {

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
        permissions: ServicesPermissions = ServicesPermissions(canEdit = true, canDelete = true),
        cachedPermissions: ServicesPermissions? = null,
    ) {
        val group = stubGroup("Hair")
        val otherGroup = stubGroup("Nails", group.businessId)
        val service = stubService(group = group)
        val getService = mock<GetService> {
            everySuspend { invoke(any()) } returns service
        }
        val editService = mock<EditService>()
        val deleteService = mock<DeleteService>()
        val groups = MutableStateFlow(listOf(group, otherGroup))
        val getServiceGroups = mock<GetServiceGroups> {
            every { flow() } returns groups
            everySuspend { refresh(any()) } returns listOf(group, otherGroup)
        }
        val getServicesPermissions = mock<GetServicesPermissions> {
            everySuspend { invoke(any()) } returns permissions
            every { snapshot() } returns cachedPermissions
        }
        val anna = stubServiceEmployee("Anna Kowalska", serviceIds = setOf(service.id))
        val oleh = stubServiceEmployee("Oleh Shevchenko")
        val employees = MutableStateFlow(listOf(anna, oleh))
        val getServiceEmployees = mock<GetServiceEmployees> {
            every { flow(any()) } returns employees
            everySuspend { refresh(any()) } returns Unit
        }
        val errorMapper = FakeErrorMapper()
        val edited = Capture.slot<Service>()
        val employeeIds = Capture.slot<Set<Uuid>?>()

        fun stubSave() {
            everySuspend { editService(any(), capture(employeeIds)) } returns service
        }

        fun sut() = EditServiceViewModel(
            serviceId = service.id,
            getService = getService,
            editService = editService,
            deleteService = deleteService,
            getServiceGroups = getServiceGroups,
            getServicesPermissions = getServicesPermissions,
            getServiceEmployees = getServiceEmployees,
            stateFactory = FakeServicesStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun EditServiceViewModel.pickGroup(group: ServiceGroupOption) {
        (uiState.group as FakeSingleSelectFieldState<ServiceGroupOption>).pick(group)
    }

    @Test
    fun `shows save in the app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(DesignSystem.strings.action_save.desc(), sut.saveAction.contentDescription)
    }

    @Test
    fun `allows editing from cached permissions before the service loads`() = runUnitTest {
        given()
        val fixture =
            Fixture(cachedPermissions = ServicesPermissions(canEdit = true, canDelete = true))
        everySuspend { fixture.getService(any()) } calls { awaitCancellation() }

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.name.enabled)
        assertTrue(sut.saveAction.isVisible)
        assertTrue(sut.uiState.deleteButton.isVisible)
    }

    @Test
    fun `locks editing from cached permissions before the service loads`() = runUnitTest {
        given()
        val fixture =
            Fixture(cachedPermissions = ServicesPermissions(canEdit = false, canDelete = false))
        everySuspend { fixture.getService(any()) } calls { awaitCancellation() }

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.name.enabled)
        assertFalse(sut.saveAction.isVisible)
        assertFalse(sut.uiState.deleteButton.isVisible)
    }

    @Test
    fun `shows edit service title`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(ServicesRes.strings.services_edit_title.desc(), sut.uiState.appBar.title)
    }

    @Test
    fun `fills the form with the stored service`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(ServiceGroupOption(fixture.group), sut.uiState.group.selectedItem)
        assertEquals(
            "Hair".desc(),
            (sut.uiState.group.textField as FakeTextFieldState).lastUpdatedDesc,
        )
        assertEquals("Haircut", sut.uiState.name.text)
        assertEquals("30", sut.uiState.duration.text)
        assertEquals("100.00", sut.uiState.price.text)
        assertTrue(sut.uiState.available.isChecked)
    }

    @Test
    fun `explains online booking when service is visible to clients`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            ServicesRes.strings.services_create_visible_on_hint.desc(),
            sut.uiState.available.supportingTextRes,
        )
    }

    @Test
    fun `explains staff only booking when service is hidden from clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.available.onCheckedChange?.invoke(false)

        then()
        assertEquals(
            ServicesRes.strings.services_create_visible_off_hint.desc(),
            sut.uiState.available.supportingTextRes,
        )
    }

    @Test
    fun `enables save for the untouched stored service`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `refreshes groups of the service business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getServiceGroups.refresh(fixture.service.businessId) }
    }

    @Test
    fun `shows cached group options when groups cannot be refreshed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getServiceGroups.refresh(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(fixture.group, fixture.otherGroup),
            sut.uiState.group.options.map { it.domain },
        )
    }

    @Test
    fun `updates group options when cached groups change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        val newGroup = stubGroup("Massage", fixture.group.businessId)

        whenn()
        fixture.groups.value = listOf(fixture.group, newGroup)

        then()
        assertEquals(
            listOf(fixture.group, newGroup),
            sut.uiState.group.options.map { it.domain },
        )
    }

    @Test
    fun `saves edited fields through edit service`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editService(capture(fixture.edited), any()) } returns fixture.service
        val sut = fixture.sut()
        sut.pickGroup(ServiceGroupOption(fixture.otherGroup))
        (sut.uiState.name as FakeTextFieldState).type("Color")
        (sut.uiState.duration as FakeTextFieldState).type("45")
        (sut.uiState.price as FakeTextFieldState).type("12,5")
        sut.uiState.available.onCheckedChange?.invoke(false)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            fixture.service.copy(
                group = fixture.otherGroup,
                name = "Color",
                duration = 45.minutes,
                price = Money(1250L, Money.SupportedCurrency.UAH),
                isAvailable = false,
            ),
            fixture.edited.get(),
        )
    }

    @Test
    fun `navigates back after saving`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editService(any(), any()) } returns fixture.service
        val sut = fixture.sut()

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            listOf<EditServiceDestination>(EditServiceDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows mapped error and stays when saving fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editService(any(), any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.saveAction.onClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertEquals(emptyList(), sut.uiState.navigation.navigationDestination)
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `disables save when name is blank`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        (sut.uiState.name as FakeTextFieldState).type(" ")

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `disables save when duration is empty`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        (sut.uiState.duration as FakeTextFieldState).type("")

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `disables save when price is not a number`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        (sut.uiState.price as FakeTextFieldState).type("1.2.3")

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `locks the form and hides save for a user who cannot edit services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = false, canDelete = false))

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.saveAction.isVisible)
        assertFalse(sut.uiState.group.textField.enabled)
        assertFalse(sut.uiState.name.enabled)
        assertFalse(sut.uiState.duration.enabled)
        assertFalse(sut.uiState.price.enabled)
        assertFalse(sut.uiState.available.isEnabled)
        assertFalse(sut.uiState.employees.isEditable)
    }

    @Test
    fun `shows delete for a user who can delete services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = false, canDelete = true))

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.deleteButton.isVisible)
    }

    @Test
    fun `hides delete for a user who cannot delete services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = true, canDelete = false))

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.deleteButton.isVisible)
    }

    @Test
    fun `deletes service after confirmation and navigates back`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.deleteService(any()) } returns Unit
        val sut = fixture.sut()
        sut.uiState.deleteButton.onClick?.invoke()

        whenn()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>().tap(
            ActionType.NEGATIVE,
        )

        then()
        verifySuspend { fixture.deleteService(fixture.service) }
        assertEquals(
            listOf<EditServiceDestination>(EditServiceDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `plays success haptic when service is deleted`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.deleteService(any()) } returns Unit
        val sut = fixture.sut()
        sut.uiState.deleteButton.onClick?.invoke()

        whenn()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>().tap(
            ActionType.NEGATIVE,
        )

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when service deletion fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.deleteService(any()) } throws TestException()
        val sut = fixture.sut()
        sut.uiState.deleteButton.onClick?.invoke()

        whenn()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>().tap(
            ActionType.NEGATIVE,
        )

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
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
    fun `shows mapped error when the service cannot be loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getService(any()) } throws GetService.Error.NotFound()

        whenn()
        val sut = fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(GetService.Error.NotFound::class)
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<EditServiceDestination>(EditServiceDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `explains service validation failures`() = runUnitTest {
        listOf(
            EditService.Error.NameAlreadyExists() to ServicesRes.strings.services_name_exists_error,
            EditService.Error.InvalidName() to ServicesRes.strings.services_invalid_name_error,
            EditService.Error.GroupNotFound() to ServicesRes.strings.services_group_not_found_error,
            EditService.Error.InvalidPricePrecision() to
                ServicesRes.strings.services_price_precision_error,
            EditService.Error.EmployeeNotFound() to
                ServicesRes.strings.services_employee_not_found_error,
            EditService.Error.TooManyEmployees() to
                ServicesRes.strings.services_too_many_employees_error,
        ).forEach { (error, expected) ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.editService(any(), any()) } throws error
            val sut = fixture.sut()

            whenn()
            sut.saveAction.onClick()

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
            EditService.Error.InvalidBusinessCurrency(),
        ).forEach { error ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.editService(any(), any()) } throws error
            val sut = fixture.sut()

            whenn()
            sut.saveAction.onClick()

            then()
            fixture.errorMapper.assertMappedSingle(error::class)
        }
    }

    @Test
    fun `offers the employees of the service business in the employee picker`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        verify { fixture.getServiceEmployees.flow(fixture.service.businessId) }
        assertEquals(
            listOf(ServiceEmployeeOption(fixture.anna), ServiceEmployeeOption(fixture.oleh)),
            sut.uiState.employees.options,
        )
        assertTrue(sut.uiState.employees.isVisible)
    }

    @Test
    fun `shows the employees who provide the service as picked`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(ServiceEmployeeOption(fixture.anna)),
            sut.uiState.employees.selectedItems.map { it.item },
        )
    }

    @Test
    fun `shows who provides the service once the employees arrive`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.employees.value = emptyList()
        val sut = fixture.sut()

        whenn()
        fixture.employees.value = listOf(fixture.anna, fixture.oleh)

        then()
        assertEquals(
            listOf(ServiceEmployeeOption(fixture.anna)),
            sut.uiState.employees.selectedItems.map { it.item },
        )
    }

    @Test
    fun `keeps the picked employees when the employee list changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.employees.onItemsPicked(listOf(ServiceEmployeeOption(fixture.oleh)))

        whenn()
        val iryna = stubServiceEmployee("Iryna Bondar")
        fixture.employees.value = listOf(fixture.anna, fixture.oleh, iryna)

        then()
        assertEquals(
            listOf(ServiceEmployeeOption(fixture.anna), ServiceEmployeeOption(fixture.oleh)),
            sut.uiState.employees.selectedItems.map { it.item },
        )
    }

    @Test
    fun `hides the employee picker when nobody can be picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.employees.value = emptyList()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.employees.isVisible)
    }

    @Test
    fun `refreshes the employees of the service business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getServiceEmployees.refresh(fixture.service.businessId) }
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
    fun `keeps who provides the service when the picks are untouched`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        val sut = fixture.sut()

        whenn()
        sut.saveAction.onClick()

        then()
        assertNull(fixture.employeeIds.get())
    }

    @Test
    fun `saves exactly the picked employees as the ones who provide the service`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        val sut = fixture.sut()
        sut.uiState.employees.onItemsPicked(listOf(ServiceEmployeeOption(fixture.oleh)))
        sut.uiState.employees.onItemsRemoveRequested(listOf(ServiceEmployeeOption(fixture.anna)))

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(setOf(fixture.oleh.id), fixture.employeeIds.get())
    }

    @Test
    fun `keeps who provides the service when the picks end up the same`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        val sut = fixture.sut()
        sut.uiState.employees.onItemsPicked(listOf(ServiceEmployeeOption(fixture.oleh)))
        sut.uiState.employees.onItemsRemoveRequested(listOf(ServiceEmployeeOption(fixture.oleh)))

        whenn()
        sut.saveAction.onClick()

        then()
        assertNull(fixture.employeeIds.get())
    }

    @Test
    fun `keeps who provides the service when a provider arrives before any change`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        val sut = fixture.sut()
        val olehProvides = fixture.oleh.copy(serviceIds = setOf(fixture.service.id))
        fixture.employees.value = listOf(fixture.anna, olehProvides)

        whenn()
        sut.saveAction.onClick()

        then()
        assertNull(fixture.employeeIds.get())
    }

    @Test
    fun `offers only the employees the user may pick`() = runUnitTest {
        given()
        val fixture = Fixture()
        val own = stubServiceEmployee("Iryna Bondar", isCurrentUser = true)
        val lockedAnna = fixture.anna.copy(isPickable = false)
        fixture.employees.value = listOf(lockedAnna, own)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(listOf(ServiceEmployeeOption(own)), sut.uiState.employees.options)
        assertTrue(sut.uiState.employees.selectedItems.isEmpty())
    }

    @Test
    fun `keeps the providers the user may not change when they add themselves`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        val own = stubServiceEmployee("Iryna Bondar", isCurrentUser = true)
        fixture.employees.value = listOf(fixture.anna.copy(isPickable = false), own)
        val sut = fixture.sut()
        sut.uiState.employees.onItemsPicked(listOf(ServiceEmployeeOption(own)))

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(setOf(fixture.anna.id, own.id), fixture.employeeIds.get())
    }

    @Test
    fun `keeps the providers the user may not change when they remove themselves`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSave()
        val own = stubServiceEmployee(
            "Iryna Bondar",
            serviceIds = setOf(fixture.service.id),
            isCurrentUser = true,
        )
        fixture.employees.value = listOf(fixture.anna.copy(isPickable = false), own)
        val sut = fixture.sut()
        sut.uiState.employees.onItemsRemoveRequested(listOf(ServiceEmployeeOption(own)))

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(setOf(fixture.anna.id), fixture.employeeIds.get())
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

    private val EditServiceViewModel.saveAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single {
                it.contentDescription ==
                    DesignSystem.strings.action_save.desc()
            }
        }
}
