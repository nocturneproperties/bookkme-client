package me.bookk.feature.employees.presentation.screen.edit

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
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import library.device.api.DeviceFacade
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.employees.resources.EmployeesRes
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
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.designsystem.uistate.pickedGroups
import me.bookk.designsystem.uistate.schedule.DaySettingsState
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.DayOffRange
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.employees.domain.api.CanEditEmployees
import me.bookk.feature.employees.domain.api.GetAssignableServices
import me.bookk.feature.employees.domain.api.GetEmployee
import me.bookk.feature.employees.domain.api.IsBusinessOwner
import me.bookk.feature.employees.domain.api.ObserveBusinessSchedule
import me.bookk.feature.employees.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.employees.domain.api.SetEmployeeSuspension
import me.bookk.feature.employees.domain.api.UpdateEmployee
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.employees.presentation.FakeEmployeesStateFactory
import me.bookk.feature.employees.presentation.stubEmployee
import me.bookk.feature.employees.presentation.stubPermissions
import me.bookk.feature.employees.presentation.stubService
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

class EditEmployeeViewModelTest {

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
        val employee: Employee = stubEmployee(),
        isOwner: Boolean = false,
        canEdit: Boolean = true,
        isCurrentUserOwner: Boolean = true,
        cachedCanEdit: Boolean? = null,
    ) {
        val services = MutableStateFlow<List<Service>>(emptyList())
        val storedEmployee = MutableStateFlow<Employee?>(employee)
        val getEmployee = mock<GetEmployee> {
            every { flow(employee.id) } returns storedEmployee
            everySuspend { refresh(employee.businessId, employee.id) } returns Unit
        }
        val currentBusinessId = MutableStateFlow<Uuid?>(employee.businessId)
        val observeCurrentBusinessId = mock<ObserveCurrentBusinessId> {
            every { invoke() } returns currentBusinessId
        }
        val getAssignableServices = mock<GetAssignableServices> {
            every { flow() } returns services
            everySuspend { refresh(any()) } returns emptyList()
        }
        val isBusinessOwner = mock<IsBusinessOwner> {
            everySuspend { invoke(employee.userId, employee.businessId) } returns isOwner
            everySuspend { invoke(employee.businessId) } returns isCurrentUserOwner
        }
        val canEditEmployees = mock<CanEditEmployees> {
            everySuspend { invoke(employee.businessId) } returns canEdit
            every { snapshot() } returns cachedCanEdit
        }
        val businessSchedule = MutableStateFlow<WorkingSchedule?>(null)
        val observeBusinessSchedule = mock<ObserveBusinessSchedule> {
            every { invoke(employee.businessId) } returns businessSchedule
        }
        val updateEmployee = mock<UpdateEmployee>()
        val setEmployeeSuspension = mock<SetEmployeeSuspension>()
        val device = mock<DeviceFacade> {
            every { dial(any()) } returns Unit
            every { mail(any()) } returns Unit
        }
        val errorMapper = FakeErrorMapper()
        val updates = Capture.slot<Employee>()

        fun sut(name: String = "Passed Name") = EditEmployeeViewModel(
            employeeId = employee.id,
            name = name,
            getEmployee = getEmployee,
            observeCurrentBusinessId = observeCurrentBusinessId,
            getAssignableServices = getAssignableServices,
            isBusinessOwner = isBusinessOwner,
            canEditEmployees = canEditEmployees,
            observeBusinessSchedule = observeBusinessSchedule,
            updateEmployee = updateEmployee,
            setEmployeeSuspension = setEmployeeSuspension,
            device = device,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = FakeEmployeesStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )

        fun stubUpdateEcho() {
            everySuspend { updateEmployee(capture(updates)) } calls
                { (updated: Employee) ->
                    updated
                }
        }

        fun stubSuspensionResult(suspendedAt: Instant?) {
            everySuspend { setEmployeeSuspension(any(), any(), any()) } returns
                employee.copy(suspendedAt = suspendedAt)
        }
    }

    private fun EditEmployeeViewModel.confirmSuspensionDialog(actionType: ActionType) {
        uiState.suspension.onClick?.invoke()
        val dialog = uiState.notifications.assertSingle<PresentationNotification.Message>()
        uiState.notifications.removeFirst()
        dialog.tap(actionType)
    }

    private fun EditEmployeeViewModel.typeLabel(text: String) {
        (uiState.labelField as FakeTextFieldState).type(text)
    }

    private fun EditEmployeeViewModel.followingField(): FakeTextFieldState {
        return uiState.scheduleFollowing.textField as FakeTextFieldState
    }

    private fun EditEmployeeViewModel.pickedFollowing(): ScheduleFollowing? {
        return uiState.scheduleFollowing.selectedItem?.domain
    }

    private fun EditEmployeeViewModel.pickFollowing(following: ScheduleFollowing) {
        val field = uiState.scheduleFollowing as
            FakeSingleSelectFieldState<SimplePickerPresentation<ScheduleFollowing>>
        field.pick(field.options.first { it.domain == following })
    }

    private fun EditEmployeeViewModel.permissionRow(index: Int): ResourcePermissionState {
        return uiState.permissions.items[index]
    }

    @Test
    fun `shows passed name as title before employee loads`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storedEmployee.value = null

        whenn()
        val sut = fixture.sut(name = "Jane Doe")

        then()
        assertEquals("Jane Doe".desc(), sut.uiState.appBar.title)
    }

    @Test
    fun `shows employee full name as title`() = runUnitTest {
        given()
        val fixture = Fixture(stubEmployee(name = "Jane", lastName = "Doe"))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("Jane Doe".desc(), sut.uiState.appBar.title)
    }

    @Test
    fun `renders phone and email as info lines`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(fixture.employee.phone!!.desc(), fixture.employee.email!!.desc()),
            sut.uiState.contacts.items.map { it.value },
        )
    }

    @Test
    fun `dials the employee phone on phone line click`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.contacts.items.first().onClick?.invoke()

        then()
        verify { fixture.device.dial(fixture.employee.phone!!) }
    }

    @Test
    fun `selects the services the employee provides`() = runUnitTest {
        given()
        val service = stubService()
        val fixture = Fixture(stubEmployee(services = listOf(service)))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(listOf(service), sut.uiState.services.selectedItems.map { it.item.service })
    }

    @Test
    fun `shows a placeholder while the employee provides no services`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            EmployeesRes.strings.employees_edit_services_empty.desc(),
            sut.uiState.services.placeholder,
        )
    }

    @Test
    fun `shows the service duration in the app language`() = runUnitTest {
        given()
        val service = stubService().copy(duration = 90.minutes)

        whenn()
        val option = EmployeeServicePresentation(service)

        then()
        assertEquals(90.minutes.toStringDesc(), option.duration)
    }

    @Test
    fun `offers the business services as options`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        val services = listOf(stubService("Haircut"), stubService("Coloring"))

        whenn()
        fixture.services.value = services

        then()
        assertEquals(services, sut.uiState.services.options.map { it.service })
    }

    @Test
    fun `refreshes the services of the employee business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getAssignableServices.refresh(fixture.employee.businessId) }
    }

    @Test
    fun `renders a permission row per business resource with current grants`() = runUnitTest {
        given()
        val fixture = Fixture(
            stubEmployee(
                permissions =
                stubPermissions(clients = ResourcePermission(view = true, update = true)),
            ),
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(5, sut.uiState.permissions.items.size)
        val clients = sut.permissionRow(2)
        assertEquals(
            listOf(true, true, false),
            listOf(
                clients.canView.isChecked,
                clients.canUpdate.isChecked,
                clients.canDelete.isChecked,
            ),
        )
    }

    @Test
    fun `shows permissions without a hint for a regular employee`() = runUnitTest {
        given()
        val fixture = Fixture(isOwner = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.isPermissionsVisible)
        assertNull(sut.uiState.permissionsHint)
    }

    @Test
    fun `shows only the hint to a non-owner who can edit employees`() = runUnitTest {
        given()
        val fixture = Fixture(canEdit = true, isCurrentUserOwner = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.isPermissionsVisible)
        assertEquals(
            EmployeesRes.strings.employees_edit_permissions_owner_hint.desc(),
            sut.uiState.permissionsHint,
        )
    }

    @Test
    fun `shows only the hint to a non-owner who cannot edit employees`() = runUnitTest {
        given()
        val fixture = Fixture(canEdit = false, isCurrentUserOwner = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.isPermissionsVisible)
        assertEquals(
            EmployeesRes.strings.employees_edit_permissions_owner_hint.desc(),
            sut.uiState.permissionsHint,
        )
    }

    @Test
    fun `shows only the hint to a non-owner viewing the business owner`() = runUnitTest {
        given()
        val fixture = Fixture(isOwner = true, isCurrentUserOwner = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.isPermissionsVisible)
        assertEquals(
            EmployeesRes.strings.employees_edit_permissions_owner_hint.desc(),
            sut.uiState.permissionsHint,
        )
    }

    @Test
    fun `shows save for a user who can edit employees`() = runUnitTest {
        given()
        val fixture = Fixture(canEdit = true)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.saveAction.isVisible)
    }

    @Test
    fun `hides save for a user who cannot edit employees`() = runUnitTest {
        given()
        val fixture = Fixture(canEdit = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.saveAction.isVisible)
    }

    @Test
    fun `hides save while the employee is loading without cached permissions`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storedEmployee.value = null

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.saveAction.isVisible)
    }

    @Test
    fun `shows save from cached permissions while the employee is loading`() = runUnitTest {
        given()
        val fixture = Fixture(cachedCanEdit = true)
        fixture.storedEmployee.value = null

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.saveAction.isVisible)
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `hides save from cached permissions that forbid editing while the employee is loading`() =
        runUnitTest {
            given()
            val fixture = Fixture(cachedCanEdit = false)
            fixture.storedEmployee.value = null

            whenn()
            val sut = fixture.sut()

            then()
            assertFalse(sut.saveAction.isVisible)
        }

    @Test
    fun `drops the cached save when the loaded permissions forbid editing`() = runUnitTest {
        given()
        val fixture = Fixture(canEdit = false, cachedCanEdit = true)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.saveAction.isVisible)
    }

    @Test
    fun `keeps services and schedule editable for a user who can edit employees`() = runUnitTest {
        given()
        val fixture = Fixture(canEdit = true)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.services.isEditable)
        assertTrue(sut.uiState.schedule.isEditable)
        assertTrue(sut.uiState.schedule.dayOffs.isEditable)
        assertTrue(sut.uiState.schedule.monday.isActive.isEnabled)
    }

    @Test
    fun `makes services and schedule read-only for a user who cannot edit employees`() =
        runUnitTest {
            given()
            val fixture = Fixture(canEdit = false)

            whenn()
            val sut = fixture.sut()

            then()
            val monday = sut.uiState.schedule.monday
            assertFalse(sut.uiState.services.isEditable)
            assertFalse(sut.uiState.schedule.isEditable)
            assertFalse(sut.uiState.schedule.dayOffs.isEditable)
            assertFalse(monday.isActive.isEnabled)
            assertTrue(monday.intervals.isNotEmpty())
            assertTrue(
                monday.intervals.none {
                    it.timeFromPicker.textField.enabled || it.timeToPicker.textField.enabled
                },
            )
        }

    @Test
    fun `hides permissions and explains why for the business owner`() = runUnitTest {
        given()
        val fixture = Fixture(isOwner = true)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.isPermissionsVisible)
        assertEquals(
            EmployeesRes.strings.employees_edit_permissions_owner_hint.desc(),
            sut.uiState.permissionsHint,
        )
    }

    @Test
    fun `shows the content once the employee is loaded`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.isContentVisible)
    }

    @Test
    fun `keeps the content hidden while the employee is loading`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storedEmployee.value = null

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.isContentVisible)
    }

    @Test
    fun `keeps permissions hidden and hint empty while the employee is loading`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storedEmployee.value = null

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.isPermissionsVisible)
        assertNull(sut.uiState.permissionsHint)
    }

    @Test
    fun `keeps save disabled while nothing changed`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    private fun ResourcePermissionState.grants(): List<Boolean> {
        return listOf(canView.isChecked, canUpdate.isChecked, canDelete.isChecked)
    }

    private fun employeeWithEmployeesPermission(permission: ResourcePermission): Fixture {
        return Fixture(stubEmployee(permissions = stubPermissions(employees = permission)))
    }

    @Test
    fun `turns off edit and delete when view is turned off`() = runUnitTest {
        given()
        val sut = employeeWithEmployeesPermission(
            ResourcePermission(view = true, update = true, delete = true),
        )
            .sut()

        whenn()
        sut.permissionRow(1).canView.onCheckedChange?.invoke(false)

        then()
        assertEquals(listOf(false, false, false), sut.permissionRow(1).grants())
    }

    @Test
    fun `keeps edit and delete off when view is turned on`() = runUnitTest {
        given()
        val sut = employeeWithEmployeesPermission(ResourcePermission()).sut()

        whenn()
        sut.permissionRow(1).canView.onCheckedChange?.invoke(true)

        then()
        assertEquals(listOf(true, false, false), sut.permissionRow(1).grants())
    }

    @Test
    fun `turns on view when edit is turned on`() = runUnitTest {
        given()
        val sut = employeeWithEmployeesPermission(ResourcePermission()).sut()

        whenn()
        sut.permissionRow(1).canUpdate.onCheckedChange?.invoke(true)

        then()
        assertEquals(listOf(true, true, false), sut.permissionRow(1).grants())
    }

    @Test
    fun `turns off delete when edit is turned off`() = runUnitTest {
        given()
        val sut = employeeWithEmployeesPermission(
            ResourcePermission(view = true, update = true, delete = true),
        )
            .sut()

        whenn()
        sut.permissionRow(1).canUpdate.onCheckedChange?.invoke(false)

        then()
        assertEquals(listOf(true, false, false), sut.permissionRow(1).grants())
    }

    @Test
    fun `turns on view and edit when delete is turned on`() = runUnitTest {
        given()
        val sut = employeeWithEmployeesPermission(ResourcePermission()).sut()

        whenn()
        sut.permissionRow(1).canDelete.onCheckedChange?.invoke(true)

        then()
        assertEquals(listOf(true, true, true), sut.permissionRow(1).grants())
    }

    @Test
    fun `keeps view and edit on when delete is turned off`() = runUnitTest {
        given()
        val sut = employeeWithEmployeesPermission(
            ResourcePermission(view = true, update = true, delete = true),
        )
            .sut()

        whenn()
        sut.permissionRow(1).canDelete.onCheckedChange?.invoke(false)

        then()
        assertEquals(listOf(true, true, false), sut.permissionRow(1).grants())
    }

    @Test
    fun `enables save when a permission is toggled`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.permissionRow(1).canUpdate.onCheckedChange?.invoke(true)

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `disables save when a toggled permission is toggled back`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.permissionRow(1).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.permissionRow(1).canView.onCheckedChange?.invoke(false)

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save when a service is added`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        val service = stubService()
        fixture.services.value = listOf(service)

        whenn()
        sut.uiState.onServicesPicked(listOf(service.id))

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `removes services left unselected in the services picker`() = runUnitTest {
        given()
        val haircut = stubService("Haircut")
        val coloring = stubService("Coloring")
        val fixture = Fixture(stubEmployee(services = listOf(haircut, coloring)))
        fixture.services.value = listOf(haircut, coloring)
        val sut = fixture.sut()

        whenn()
        sut.uiState.onServicesPicked(listOf(coloring.id))

        then()
        assertEquals(listOf(coloring), sut.uiState.services.selectedItems.map { it.item.service })
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `ignores picked ids that are not assignable services`() = runUnitTest {
        given()
        val fixture = Fixture()
        val haircut = stubService("Haircut")
        fixture.services.value = listOf(haircut)
        val sut = fixture.sut()

        whenn()
        sut.uiState.onServicesPicked(listOf(Uuid.random(), haircut.id))

        then()
        assertEquals(listOf(haircut), sut.uiState.services.selectedItems.map { it.item.service })
    }

    @Test
    fun `shows employee services under their service group`() = runUnitTest {
        given()
        val haircut = stubService("Haircut", groupName = "Hair")
        val manicure = stubService("Manicure", groupName = "Nails")
        val fixture = Fixture(stubEmployee(services = listOf(manicure, haircut)))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf<StringDesc?>("Nails".desc(), "Hair".desc()),
            sut.uiState.services.pickedGroups().map { it.group?.name },
        )
    }

    @Test
    fun `opens the services picker with the employee services`() = runUnitTest {
        given()
        val haircut = stubService("Haircut")
        val coloring = stubService("Coloring")
        val fixture = Fixture(stubEmployee(services = listOf(coloring, haircut)))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(listOf(coloring.id, haircut.id), sut.uiState.services.pickedServiceIds())
    }

    @Test
    fun `enables save when a service is removed`() = runUnitTest {
        given()
        val fixture = Fixture(stubEmployee(services = listOf(stubService())))
        val sut = fixture.sut()

        whenn()
        sut.uiState.services.onItemsRemoveRequested(
            sut.uiState.services.selectedItems.map {
                it.item
            },
        )

        then()
        assertTrue(sut.uiState.services.selectedItems.isEmpty())
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save when a schedule day is toggled`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        val monday = sut.uiState.schedule.monday

        whenn()
        monday.isActive.onCheckedChange?.invoke(!monday.isActive.isChecked)

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `adds a nine to five interval when a day without hours is enabled`() = runUnitTest {
        given()
        val employee = stubEmployee(
            schedule = scheduleWithMonday(DayOfWeekSchedule.disabled(DayOfWeek.MONDAY)),
        )
        val sut = Fixture(employee = employee).sut()
        val monday = sut.uiState.schedule.monday

        whenn()
        monday.isActive.onCheckedChange?.invoke(true)

        then()
        assertEquals(listOf(LocalTime(9, 0) to LocalTime(17, 0)), monday.pickedIntervals())
    }

    @Test
    fun `keeps existing hours when a day with hours is enabled`() = runUnitTest {
        given()
        val hours = WorkHour(LocalTime(10, 0), LocalTime(14, 0))
        val employee = stubEmployee(
            schedule = scheduleWithMonday(
                DayOfWeekSchedule(DayOfWeek.MONDAY, listOf(hours), isActive = false),
            ),
        )
        val sut = Fixture(employee = employee).sut()
        val monday = sut.uiState.schedule.monday

        whenn()
        monday.isActive.onCheckedChange?.invoke(true)

        then()
        assertEquals(listOf(hours.from to hours.to), monday.pickedIntervals())
    }

    @Test
    fun `saves nine to five for a day enabled without hours`() = runUnitTest {
        given()
        val fixture = Fixture(
            employee = stubEmployee(
                schedule = scheduleWithMonday(DayOfWeekSchedule.disabled(DayOfWeek.MONDAY)),
            ),
        )
        fixture.stubUpdateEcho()
        val sut = fixture.sut()
        sut.uiState.schedule.monday.isActive.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        val saved = fixture.updates.get().schedule.monday
        assertTrue(saved.isActive)
        assertEquals(listOf(WorkHour(LocalTime(9, 0), LocalTime(17, 0))), saved.workingTime)
    }

    private fun scheduleWithMonday(monday: DayOfWeekSchedule): WorkingSchedule {
        val schedule = WorkingSchedule()
        return schedule.copy(days = schedule.days + (DayOfWeek.MONDAY to monday))
    }

    private fun DaySettingsState.pickedIntervals(): List<Pair<LocalTime?, LocalTime?>> {
        return intervals.map {
            it.timeFromPicker.timePicker.pickedTime to it.timeToPicker.timePicker.pickedTime
        }
    }

    @Test
    fun `saves edited services, schedule and permissions`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sut()
        val service = stubService()
        fixture.services.value = listOf(service)
        sut.uiState.onServicesPicked(listOf(service.id))
        sut.uiState.schedule.monday.isActive.onCheckedChange?.invoke(false)
        sut.permissionRow(4).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        val saved = fixture.updates.get()
        assertEquals(listOf(service), saved.services)
        assertFalse(saved.schedule.monday.isActive)
        assertEquals(ResourcePermission(view = true), saved.permissions.appointments)
        assertEquals(fixture.employee.id, saved.id)
    }

    @Test
    fun `navigates back after saving`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sut()
        sut.permissionRow(0).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            listOf<EditEmployeeDestinations>(EditEmployeeDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows success message after saving`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sut()
        sut.permissionRow(0).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            EmployeesRes.strings.employees_edit_updated.desc(),
            sut.uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.GlobalMessage>()
                .single()
                .text,
        )
    }

    @Test
    fun `stays on the screen when saving fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateEmployee(any()) } throws TestException()
        val sut = fixture.sut()
        sut.permissionRow(0).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `plays success haptic when employee is saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sut()
        sut.permissionRow(0).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when employee save fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateEmployee(any()) } throws TestException()
        val sut = fixture.sut()
        sut.permissionRow(0).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows message when a permission cannot be granted`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateEmployee(any()) } throws
            UpdateEmployee.Error.InsufficientGrant(TestException())
        val sut = fixture.sut()
        sut.permissionRow(0).canDelete.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `shows message when an active day has no work hours`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateEmployee(any()) } throws
            UpdateEmployee.Error.ActiveDayWithoutWorkHours(TestException())
        val sut = fixture.sut()
        sut.permissionRow(0).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows message when a work hour range starts and ends at the same time`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateEmployee(any()) } throws
            UpdateEmployee.Error.EmptyWorkHourRange(TestException())
        val sut = fixture.sut()
        sut.permissionRow(0).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            EmployeesRes.strings.employees_edit_error_empty_work_hour_range.desc(),
            message.message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows mapped error when save fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateEmployee(any()) } throws TestException()
        val sut = fixture.sut()
        sut.permissionRow(0).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows a large app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(TopBarSize.LARGE, sut.uiState.appBar.size)
    }

    @Test
    fun `refreshes the employee in the current business when opened`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend {
            fixture.getEmployee.refresh(fixture.employee.businessId, fixture.employee.id)
        }
    }

    @Test
    fun `refreshes a stored employee when opened`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storedEmployee.value = fixture.employee

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.getEmployee.refresh(any(), any()) }
    }

    @Test
    fun `shows the refreshed employee`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.storedEmployee.value = fixture.employee.copy(label = "Senior stylist")

        then()
        assertEquals("Senior stylist", sut.uiState.labelField.text)
    }

    @Test
    fun `keeps unsaved changes when the stored employee changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.typeLabel("Typed label")

        whenn()
        fixture.storedEmployee.value = fixture.employee.copy(label = "Senior stylist")

        then()
        assertEquals("Typed label", sut.uiState.labelField.text)
    }

    @Test
    fun `keeps showing the stored employee when the refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getEmployee.refresh(any(), any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.isContentVisible)
    }

    @Test
    fun `shows a retry banner instead of a dialog when the employee cannot be refreshed`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.getEmployee.refresh(any(), any()) } throws TestException()

            whenn()
            val sut = fixture.sut()

            then()
            assertNotNull(sut.uiState.bannerError)
            assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
        }

    @Test
    fun `shows a retry banner instead of a dialog when the services cannot be refreshed`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.getAssignableServices.refresh(any()) } throws TestException()

            whenn()
            val sut = fixture.sut()

            then()
            assertNotNull(sut.uiState.bannerError)
            assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
        }

    @Test
    fun `refreshes the employee and the services again from the retry banner`() = runUnitTest {
        given()
        val fixture = Fixture()
        var fails = true
        everySuspend { fixture.getEmployee.refresh(any(), any()) } calls {
            if (fails) throw TestException()
        }
        val sut = fixture.sut()
        fails = false

        whenn()
        assertNotNull(sut.uiState.bannerError).onRetryClick()

        then()
        assertNull(sut.uiState.bannerError)
        verifySuspend(VerifyMode.exactly(2)) {
            fixture.getEmployee.refresh(fixture.employee.businessId, fixture.employee.id)
        }
        verifySuspend { fixture.getAssignableServices.refresh(fixture.employee.businessId) }
    }

    @Test
    fun `says the employee was removed and goes back when it no longer exists`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getEmployee.refresh(any(), any()) } throws
            GetEmployee.Error.NotFound()

        whenn()
        val sut = fixture.sut()

        then()
        val message = sut.uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.GlobalMessage>()
            .single()
        assertEquals(EmployeesRes.strings.employees_edit_removed.desc(), message.text)
        assertEquals(
            listOf<EditEmployeeDestinations>(EditEmployeeDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `leaves the employee when the current business changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.currentBusinessId.value = Uuid.random()

        then()
        assertFalse(sut.uiState.isContentVisible)
        assertEquals(
            listOf<EditEmployeeDestinations>(EditEmployeeDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<EditEmployeeDestinations>(EditEmployeeDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `asks to confirm going back with unsaved changes`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = "Senior stylist"))
        val sut = fixture.sut()
        sut.typeLabel("Manager")

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        val confirmation =
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            EmployeesRes.strings.employees_edit_unsaved_changes_title.desc(),
            confirmation.title,
        )
        assertEquals(
            EmployeesRes.strings.employees_edit_unsaved_changes_message.desc(),
            confirmation.message,
        )
        assertNull(sut.uiState.navigation.navigationDestination.firstOrNull())
    }

    @Test
    fun `offers to keep editing or discard the unsaved changes`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = "Senior stylist"))
        val sut = fixture.sut()
        sut.typeLabel("Manager")

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        val confirmation =
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            listOf(
                EmployeesRes.strings.employees_edit_keep_editing.desc(),
                EmployeesRes.strings.employees_edit_unsaved_changes_discard.desc(),
            ),
            confirmation.buttons.map { it.text },
        )
    }

    @Test
    fun `goes back after discarding unsaved changes`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = "Senior stylist"))
        val sut = fixture.sut()
        sut.typeLabel("Manager")
        sut.uiState.appBar.onBackClick?.invoke()
        val confirmation =
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>()

        whenn()
        confirmation.tap(ActionType.NEGATIVE)

        then()
        assertEquals(
            listOf<EditEmployeeDestinations>(EditEmployeeDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `stays on screen when going back with unsaved changes is canceled`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = "Senior stylist"))
        val sut = fixture.sut()
        sut.typeLabel("Manager")
        sut.uiState.appBar.onBackClick?.invoke()
        val confirmation =
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>()

        whenn()
        confirmation.tap(ActionType.CANCEL)

        then()
        assertNull(sut.uiState.navigation.navigationDestination.firstOrNull())
        assertEquals("Manager", sut.uiState.labelField.text)
    }

    @Test
    fun `asks to confirm going back after a schedule mode is picked`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(scheduleFollowing = ScheduleFollowing.OWN))
        val sut = fixture.sut()
        sut.pickFollowing(ScheduleFollowing.FULL)

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertNull(sut.uiState.navigation.navigationDestination.firstOrNull())
    }

    @Test
    fun `shows suspend to the business owner viewing an active employee`() = runUnitTest {
        given()
        val fixture = Fixture(isOwner = false, isCurrentUserOwner = true)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.suspension.isVisible)
        assertEquals(
            EmployeesRes.strings.employees_edit_suspend.desc(),
            sut.uiState.suspension.text,
        )
    }

    @Test
    fun `shows reinstate to the business owner viewing a suspended employee`() = runUnitTest {
        given()
        val fixture = Fixture(stubEmployee(suspendedAt = Instant.fromEpochMilliseconds(1)))

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.suspension.isVisible)
        assertEquals(
            EmployeesRes.strings.employees_edit_reinstate.desc(),
            sut.uiState.suspension.text,
        )
    }

    @Test
    fun `hides suspension from a user who is not the business owner`() = runUnitTest {
        given()
        val fixture = Fixture(canEdit = true, isCurrentUserOwner = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.suspension.isVisible)
    }

    @Test
    fun `hides suspension on the business owner record`() = runUnitTest {
        given()
        val fixture = Fixture(isOwner = true, isCurrentUserOwner = true)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.suspension.isVisible)
    }

    @Test
    fun `hides suspension while the employee is loading`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.storedEmployee.value = null

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.suspension.isVisible)
    }

    @Test
    fun `asks for confirmation before suspending`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.suspension.onClick?.invoke()

        then()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(EmployeesRes.strings.employees_edit_suspend_dialog_title.desc(), dialog.title)
        verifySuspend(VerifyMode.not) { fixture.setEmployeeSuspension(any(), any(), any()) }
    }

    @Test
    fun `asks for confirmation before reinstating`() = runUnitTest {
        given()
        val fixture = Fixture(stubEmployee(suspendedAt = Instant.fromEpochMilliseconds(1)))
        val sut = fixture.sut()

        whenn()
        sut.uiState.suspension.onClick?.invoke()

        then()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            EmployeesRes.strings.employees_edit_reinstate_dialog_title.desc(),
            dialog.title,
        )
    }

    @Test
    fun `does not suspend when the confirmation is cancelled`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.confirmSuspensionDialog(ActionType.CANCEL)

        then()
        verifySuspend(VerifyMode.not) { fixture.setEmployeeSuspension(any(), any(), any()) }
    }

    @Test
    fun `suspends the employee once confirmed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSuspensionResult(Instant.fromEpochMilliseconds(1))
        val sut = fixture.sut()

        whenn()
        sut.confirmSuspensionDialog(ActionType.NEGATIVE)

        then()
        verifySuspend {
            fixture.setEmployeeSuspension(fixture.employee.businessId, fixture.employee.id, true)
        }
    }

    @Test
    fun `plays success haptic when employee suspension changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSuspensionResult(Instant.fromEpochMilliseconds(1))
        val sut = fixture.sut()

        whenn()
        sut.confirmSuspensionDialog(ActionType.NEGATIVE)

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when suspension fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.setEmployeeSuspension(any(), any(), any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.confirmSuspensionDialog(ActionType.NEGATIVE)

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `reinstates the suspended employee once confirmed`() = runUnitTest {
        given()
        val fixture = Fixture(stubEmployee(suspendedAt = Instant.fromEpochMilliseconds(1)))
        fixture.stubSuspensionResult(null)
        val sut = fixture.sut()

        whenn()
        sut.confirmSuspensionDialog(ActionType.POSITIVE)

        then()
        verifySuspend {
            fixture.setEmployeeSuspension(fixture.employee.businessId, fixture.employee.id, false)
        }
    }

    @Test
    fun `offers reinstate and reports success after suspending`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSuspensionResult(Instant.fromEpochMilliseconds(1))
        val sut = fixture.sut()

        whenn()
        sut.confirmSuspensionDialog(ActionType.NEGATIVE)

        then()
        assertEquals(
            EmployeesRes.strings.employees_edit_reinstate.desc(),
            sut.uiState.suspension.text,
        )
        val message = sut.uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.GlobalMessage>()
            .single()
        assertEquals(EmployeesRes.strings.employees_edit_suspended.desc(), message.text)
        assertFalse(sut.uiState.suspension.isLoading)
    }

    @Test
    fun `offers suspend again after reinstating`() = runUnitTest {
        given()
        val fixture = Fixture(stubEmployee(suspendedAt = Instant.fromEpochMilliseconds(1)))
        fixture.stubSuspensionResult(null)
        val sut = fixture.sut()

        whenn()
        sut.confirmSuspensionDialog(ActionType.POSITIVE)

        then()
        assertEquals(
            EmployeesRes.strings.employees_edit_suspend.desc(),
            sut.uiState.suspension.text,
        )
        val message = sut.uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.GlobalMessage>()
            .single()
        assertEquals(EmployeesRes.strings.employees_edit_reinstated.desc(), message.text)
    }

    @Test
    fun `keeps unsaved edits after suspending`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSuspensionResult(Instant.fromEpochMilliseconds(1))
        val sut = fixture.sut()
        sut.permissionRow(0).canView.onCheckedChange?.invoke(true)

        whenn()
        sut.confirmSuspensionDialog(ActionType.NEGATIVE)

        then()
        assertTrue(sut.permissionRow(0).canView.isChecked)
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `shows message when reinstating into a business with the maximum number of employees`() =
        runUnitTest {
            given()
            val fixture = Fixture(stubEmployee(suspendedAt = Instant.fromEpochMilliseconds(1)))
            everySuspend { fixture.setEmployeeSuspension(any(), any(), any()) } throws
                SetEmployeeSuspension.Error.EmployeesLimitReached(TestException())
            val sut = fixture.sut()

            whenn()
            sut.confirmSuspensionDialog(ActionType.POSITIVE)

            then()
            val message =
                sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
            assertEquals(
                EmployeesRes.strings.employees_edit_error_employees_limit.desc(),
                message.message,
            )
            assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
            assertEquals(
                EmployeesRes.strings.employees_edit_reinstate.desc(),
                sut.uiState.suspension.text,
            )
        }

    @Test
    fun `shows message when the business owner cannot be suspended`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.setEmployeeSuspension(any(), any(), any()) } throws
            SetEmployeeSuspension.Error.OwnerSuspensionNotAllowed(TestException())
        val sut = fixture.sut()

        whenn()
        sut.confirmSuspensionDialog(ActionType.NEGATIVE)

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            EmployeesRes.strings.employees_edit_error_owner_suspension.desc(),
            message.message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
        assertEquals(
            EmployeesRes.strings.employees_edit_suspend.desc(),
            sut.uiState.suspension.text,
        )
    }

    @Test
    fun `shows mapped error when suspension fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.setEmployeeSuspension(any(), any(), any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.confirmSuspensionDialog(ActionType.NEGATIVE)

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.uiState.suspension.isLoading)
    }

    @Test
    fun `fills the label from the employee`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = "Senior stylist"))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("Senior stylist", sut.uiState.labelField.text)
    }

    @Test
    fun `leaves the label empty for an employee without one`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = null))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("", sut.uiState.labelField.text)
    }

    @Test
    fun `keeps the label editable for a user who can edit employees`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = null), canEdit = true)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.labelField.isVisible)
        assertFalse(sut.uiState.labelField.readOnly)
    }

    @Test
    fun `shows the label read-only to a user who cannot edit employees`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = "Senior stylist"), canEdit = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.labelField.isVisible)
        assertTrue(sut.uiState.labelField.readOnly)
    }

    @Test
    fun `hides a missing label from a user who cannot edit employees`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = null), canEdit = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.labelField.isVisible)
    }

    @Test
    fun `enables save when the label is edited`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = "Senior stylist"))
        val sut = fixture.sut()

        whenn()
        sut.typeLabel("Manager")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `keeps save disabled when only spaces are added around the label`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = "Senior stylist"))
        val sut = fixture.sut()

        whenn()
        sut.typeLabel(" Senior stylist ")

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `saves the edited label`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = "Senior stylist"))
        fixture.stubUpdateEcho()
        val sut = fixture.sut()
        sut.typeLabel("Manager")

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals("Manager", fixture.updates.get().label)
    }

    @Test
    fun `plays success haptic when the label is saved`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(label = null))
        fixture.stubUpdateEcho()
        val sut = fixture.sut()
        sut.typeLabel("Manager")

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows an error on the label field when the label is too long`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.typeLabel("a".repeat(Employee.LABEL_MAX_LENGTH + 1))

        then()
        assertEquals(ValidationState.ERROR, sut.uiState.labelField.validationState)
        assertEquals(
            EmployeesRes.strings.employees_edit_label_too_long.format(Employee.LABEL_MAX_LENGTH),
            sut.uiState.labelField.supportingTextRes,
        )
    }

    @Test
    fun `disables save while the label is too long`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.typeLabel("a".repeat(Employee.LABEL_MAX_LENGTH + 1))

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `accepts a label of the maximum length`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.typeLabel("a".repeat(Employee.LABEL_MAX_LENGTH))

        then()
        assertEquals(ValidationState.DEFAULT, sut.uiState.labelField.validationState)
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `clears the label error once the label is short enough`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.typeLabel("a".repeat(Employee.LABEL_MAX_LENGTH + 1))

        whenn()
        sut.typeLabel("Manager")

        then()
        assertEquals(ValidationState.DEFAULT, sut.uiState.labelField.validationState)
        assertNull(sut.uiState.labelField.supportingTextRes)
    }

    @Test
    fun `offers the three ways to follow the business schedule`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            EmployeesRes.strings.employees_edit_schedule_following.desc(),
            sut.uiState.scheduleFollowing.textField.label,
        )
        assertEquals(
            listOf(
                EmployeesRes.strings.employees_edit_schedule_following_own.desc(),
                EmployeesRes.strings.employees_edit_schedule_following_working_week.desc(),
                EmployeesRes.strings.employees_edit_schedule_following_full.desc(),
            ),
            sut.uiState.scheduleFollowing.options.map { it.displayName },
        )
    }

    @Test
    fun `explains each way to follow the business schedule in the picker`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(
                EmployeesRes.strings.employees_edit_schedule_following_own_description.desc(),
                EmployeesRes.strings.employees_edit_schedule_following_working_week_description
                    .desc(),
                EmployeesRes.strings.employees_edit_schedule_following_full_description.desc(),
            ),
            sut.uiState.scheduleFollowing.options.map { it.subtitle },
        )
    }

    @Test
    fun `selects the own schedule for an employee who does not follow the business`() =
        runUnitTest {
            given()
            val fixture =
                Fixture(employee = stubEmployee(scheduleFollowing = ScheduleFollowing.OWN))

            whenn()
            val sut = fixture.sut()

            then()
            assertEquals(ScheduleFollowing.OWN, sut.pickedFollowing())
            assertEquals(
                EmployeesRes.strings.employees_edit_schedule_following_own.desc(),
                sut.followingField().lastUpdatedDesc,
            )
            assertNull(sut.followingField().supportingTextRes)
        }

    @Test
    fun `selects the business weekly hours for an employee who follows the working week`() =
        runUnitTest {
            given()
            val fixture = Fixture(
                employee = stubEmployee(scheduleFollowing = ScheduleFollowing.WORKING_WEEK),
            )

            whenn()
            val sut = fixture.sut()

            then()
            assertEquals(ScheduleFollowing.WORKING_WEEK, sut.pickedFollowing())
            assertEquals(
                EmployeesRes.strings.employees_edit_schedule_following_working_week.desc(),
                sut.followingField().lastUpdatedDesc,
            )
            assertEquals(
                EmployeesRes.strings.employees_edit_schedule_following_working_week_note.desc(),
                sut.followingField().supportingTextRes,
            )
        }

    @Test
    fun `selects the whole business schedule for an employee who follows all of it`() =
        runUnitTest {
            given()
            val fixture = Fixture(
                employee = stubEmployee(scheduleFollowing = ScheduleFollowing.FULL),
            )

            whenn()
            val sut = fixture.sut()

            then()
            assertEquals(ScheduleFollowing.FULL, sut.pickedFollowing())
            assertEquals(
                EmployeesRes.strings.employees_edit_schedule_following_full.desc(),
                sut.followingField().lastUpdatedDesc,
            )
            assertEquals(
                EmployeesRes.strings.employees_edit_schedule_following_full_note.desc(),
                sut.followingField().supportingTextRes,
            )
        }

    @Test
    fun `shows editable weekly hours and days off for an employee with their own schedule`() =
        runUnitTest {
            given()
            val fixture =
                Fixture(employee = stubEmployee(scheduleFollowing = ScheduleFollowing.OWN))

            whenn()
            val sut = fixture.sut()

            then()
            assertTrue(sut.uiState.schedule.isWeeklyHoursVisible)
            assertTrue(sut.uiState.schedule.isEditable)
            assertTrue(sut.uiState.schedule.dayOffs.isEditable)
        }

    @Test
    fun `hides the weekly hours and keeps days off editable while following the working week`() =
        runUnitTest {
            given()
            val fixture = Fixture(
                employee = stubEmployee(scheduleFollowing = ScheduleFollowing.WORKING_WEEK),
            )

            whenn()
            val sut = fixture.sut()

            then()
            assertFalse(sut.uiState.schedule.isWeeklyHoursVisible)
            assertTrue(sut.uiState.schedule.dayOffs.isEditable)
        }

    @Test
    fun `hides the weekly hours and shows days off read-only while following the whole schedule`() =
        runUnitTest {
            given()
            val fixture = Fixture(
                employee = stubEmployee(scheduleFollowing = ScheduleFollowing.FULL),
            )

            whenn()
            val sut = fixture.sut()

            then()
            assertFalse(sut.uiState.schedule.isWeeklyHoursVisible)
            assertFalse(sut.uiState.schedule.dayOffs.isEditable)
        }

    @Test
    fun `makes the whole schedule editable after switching to the own schedule`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(scheduleFollowing = ScheduleFollowing.FULL))
        val sut = fixture.sut()

        whenn()
        sut.pickFollowing(ScheduleFollowing.OWN)

        then()
        assertTrue(sut.uiState.schedule.isWeeklyHoursVisible)
        assertTrue(sut.uiState.schedule.isEditable)
        assertTrue(sut.uiState.schedule.monday.isActive.isEnabled)
        assertTrue(sut.uiState.schedule.dayOffs.isEditable)
        assertNull(sut.followingField().supportingTextRes)
    }

    @Test
    fun `keeps the schedule the employee had after switching to the own schedule`() = runUnitTest {
        given()
        val employee = stubEmployee(
            scheduleFollowing = ScheduleFollowing.FULL,
            schedule = WorkingSchedule().copy(
                dayOffs = listOf(DayOffRange(LocalDate(2027, 1, 4), LocalDate(2027, 1, 8))),
            ),
        )
        val fixture = Fixture(employee = employee)
        fixture.stubUpdateEcho()
        val sut = fixture.sut()
        sut.pickFollowing(ScheduleFollowing.OWN)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(employee.schedule, fixture.updates.get().schedule)
    }

    @Test
    fun `hides the weekly hours after switching to the business weekly hours`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(scheduleFollowing = ScheduleFollowing.OWN))
        val sut = fixture.sut()

        whenn()
        sut.pickFollowing(ScheduleFollowing.WORKING_WEEK)

        then()
        assertFalse(sut.uiState.schedule.isWeeklyHoursVisible)
        assertTrue(sut.uiState.schedule.dayOffs.isEditable)
        assertEquals(
            EmployeesRes.strings.employees_edit_schedule_following_working_week_note.desc(),
            sut.followingField().supportingTextRes,
        )
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `makes days off read-only after switching to the whole business schedule`() = runUnitTest {
        given()
        val fixture = Fixture(
            employee = stubEmployee(scheduleFollowing = ScheduleFollowing.WORKING_WEEK),
        )
        val sut = fixture.sut()

        whenn()
        sut.pickFollowing(ScheduleFollowing.FULL)

        then()
        assertFalse(sut.uiState.schedule.isWeeklyHoursVisible)
        assertFalse(sut.uiState.schedule.dayOffs.isEditable)
        assertEquals(
            EmployeesRes.strings.employees_edit_schedule_following_full_note.desc(),
            sut.followingField().supportingTextRes,
        )
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `saves the picked way to follow the business schedule`() = runUnitTest {
        given()
        val fixture = Fixture(employee = stubEmployee(scheduleFollowing = ScheduleFollowing.OWN))
        fixture.stubUpdateEcho()
        val sut = fixture.sut()
        sut.pickFollowing(ScheduleFollowing.FULL)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(ScheduleFollowing.FULL, fixture.updates.get().scheduleFollowing)
    }

    @Test
    fun `keeps save disabled when the stored mode is picked again`() = runUnitTest {
        given()
        val fixture = Fixture(
            employee = stubEmployee(scheduleFollowing = ScheduleFollowing.WORKING_WEEK),
        )
        val sut = fixture.sut()

        whenn()
        sut.pickFollowing(ScheduleFollowing.WORKING_WEEK)

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `disables the business schedule choice for a user who cannot edit employees`() =
        runUnitTest {
            given()
            val fixture = Fixture(canEdit = false)

            whenn()
            val sut = fixture.sut()

            then()
            assertFalse(sut.followingField().enabled)
        }

    @Test
    fun `keeps days off read-only for a follower when the user cannot edit employees`() =
        runUnitTest {
            given()
            val fixture = Fixture(
                employee = stubEmployee(scheduleFollowing = ScheduleFollowing.WORKING_WEEK),
                canEdit = false,
            )

            whenn()
            val sut = fixture.sut()

            then()
            assertFalse(sut.uiState.schedule.dayOffs.isEditable)
        }

    @Test
    fun `shows message when the business schedule changed while following it`() = runUnitTest {
        given()
        val fixture = Fixture(
            employee = stubEmployee(scheduleFollowing = ScheduleFollowing.WORKING_WEEK),
        )
        everySuspend { fixture.updateEmployee(any()) } throws
            UpdateEmployee.Error.ScheduleFollowsBusiness(TestException())
        val sut = fixture.sut()
        sut.uiState.labelField.onTextChanged?.invoke("Stylist")

        whenn()
        sut.saveAction.onClick()

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            EmployeesRes.strings.employees_edit_error_schedule_follows_business.desc(),
            message.message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    private val EditEmployeeViewModel.saveAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single {
                it.contentDescription ==
                    DesignSystem.strings.action_save.desc()
            }
        }
}
