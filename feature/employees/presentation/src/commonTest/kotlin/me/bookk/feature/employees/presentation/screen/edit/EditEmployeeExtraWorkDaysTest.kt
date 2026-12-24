package me.bookk.feature.employees.presentation.screen.edit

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import library.device.api.DeviceFacade
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.employees.resources.EmployeesRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.designsystem.uistate.schedule.ExtraWorkDayEditorState
import me.bookk.designsystem.uistate.schedule.ExtraWorkDayItem
import me.bookk.designsystem.uistate.schedule.ExtraWorkDaysState
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.DayOffRange
import me.bookk.feature.business.domain.api.entity.ExtraWorkDay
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
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EditEmployeeExtraWorkDaysTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private val sunday = LocalDate(2030, 1, 6)
    private val nextSunday = LocalDate(2030, 1, 13)

    private class Fixture(
        val employee: Employee,
        private val canEdit: Boolean = true,
        business: WorkingSchedule? = null,
    ) {
        val businessSchedule = MutableStateFlow(business)
        val updateEmployee = mock<UpdateEmployee>()
        val errorMapper = FakeErrorMapper()
        val updates = Capture.slot<Employee>()

        fun sut(): EditEmployeeViewModel {
            return EditEmployeeViewModel(
                employeeId = employee.id,
                name = "Passed Name",
                getEmployee = mock<GetEmployee> {
                    every { flow(employee.id) } returns MutableStateFlow<Employee?>(employee)
                    everySuspend { refresh(employee.businessId, employee.id) } returns Unit
                },
                observeCurrentBusinessId = mock<ObserveCurrentBusinessId> {
                    every { invoke() } returns flowOf(employee.businessId)
                },
                getAssignableServices = mock<GetAssignableServices> {
                    every { flow() } returns flowOf(emptyList())
                    everySuspend { refresh(any()) } returns emptyList()
                },
                isBusinessOwner = mock<IsBusinessOwner> {
                    everySuspend { invoke(employee.userId, employee.businessId) } returns false
                    everySuspend { invoke(employee.businessId) } returns true
                },
                canEditEmployees = mock<CanEditEmployees> {
                    everySuspend { invoke(employee.businessId) } returns canEdit
                    every { snapshot() } returns null
                },
                observeBusinessSchedule = mock<ObserveBusinessSchedule> {
                    every { invoke(employee.businessId) } returns businessSchedule
                },
                updateEmployee = updateEmployee,
                setEmployeeSuspension = mock<SetEmployeeSuspension>(),
                device = mock<DeviceFacade>(),
                dateLocalizer = FakeDateLocalizer(),
                stateFactory = FakeEmployeesStateFactory(),
                vmArgs = VmArgs(errorMapper),
            )
        }

        fun stubUpdateEcho() {
            everySuspend { updateEmployee(capture(updates)) } calls
                { (updated: Employee) -> updated }
        }
    }

    private fun extraDay(date: LocalDate, from: Int = 10, to: Int = 16): ExtraWorkDay {
        return ExtraWorkDay(date, listOf(WorkHour(LocalTime(from, 0), LocalTime(to, 0))))
    }

    private fun weekdaysOnly(
        vararg extraWorkDays: ExtraWorkDay,
        dayOffs: List<DayOffRange> = emptyList(),
    ): WorkingSchedule {
        return WorkingSchedule(
            days = DayOfWeek.entries.associateWith {
                DayOfWeekSchedule.default(it).copy(isActive = it != DayOfWeek.SUNDAY)
            },
            dayOffs = dayOffs,
            extraWorkDays = extraWorkDays.toList(),
        )
    }

    private fun employee(
        vararg extraWorkDays: ExtraWorkDay,
        following: ScheduleFollowing = ScheduleFollowing.OWN,
    ): Employee {
        return stubEmployee(schedule = weekdaysOnly(*extraWorkDays), scheduleFollowing = following)
    }

    private val EditEmployeeViewModel.extraDays: ExtraWorkDaysState
        get() {
            return uiState.schedule.extraWorkDays
        }

    private val EditEmployeeViewModel.editor: ExtraWorkDayEditorState
        get() {
            return extraDays.editor
        }

    private fun EditEmployeeViewModel.row(date: LocalDate): ExtraWorkDayItem {
        return extraDays.rows.single { it.date == date }
    }

    private fun EditEmployeeViewModel.addExtraDay(date: LocalDate) {
        extraDays.addButton.onClick?.invoke()
        editor.date.datePicker.onDatePicked?.invoke(date)
        editor.saveButton.onClick?.invoke()
    }

    private fun EditEmployeeViewModel.pickFollowing(following: ScheduleFollowing) {
        val field = uiState.scheduleFollowing
        field.onItemPicked(field.options.single { it.domain == following })
    }

    @Test
    fun `lists the extra working days of the employee sorted by date`() = runUnitTest {
        given()
        val fixture = Fixture(employee(extraDay(nextSunday, 9, 13), extraDay(sunday)))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf("2030-01-06".desc(), "2030-01-13".desc()),
            sut.extraDays.rows.map { it.title },
        )
        assertEquals(
            listOf("10:00–16:00".desc(), "09:00–13:00".desc()),
            sut.extraDays.rows.map { it.hours },
        )
    }

    @Test
    fun `adds an extra working day`() = runUnitTest {
        given()
        val sut = Fixture(employee()).sut()

        whenn()
        sut.addExtraDay(sunday)

        then()
        assertEquals("2030-01-06".desc(), sut.extraDays.rows.single().title)
        assertEquals("09:00–17:00".desc(), sut.extraDays.rows.single().hours)
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `edits an extra working day`() = runUnitTest {
        given()
        val sut = Fixture(employee(extraDay(sunday))).sut()
        sut.row(sunday).onClick?.invoke()
        val interval = sut.editor.daySettings.intervals.single()

        whenn()
        interval.timeFromPicker.timePicker.onTimePicked?.invoke(LocalTime(12, 0))
        sut.editor.saveButton.onClick?.invoke()

        then()
        assertEquals("12:00–16:00".desc(), sut.extraDays.rows.single().hours)
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `removes an extra working day`() = runUnitTest {
        given()
        val sut = Fixture(employee(extraDay(sunday))).sut()

        whenn()
        sut.row(sunday).onRemoveClick?.invoke()

        then()
        assertTrue(sut.extraDays.rows.isEmpty())
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `shows an error for a date that already has an extra working day`() = runUnitTest {
        given()
        val sut = Fixture(employee(extraDay(sunday))).sut()
        sut.extraDays.addButton.onClick?.invoke()

        whenn()
        sut.editor.date.datePicker.onDatePicked?.invoke(sunday)

        then()
        assertEquals(ValidationState.ERROR, sut.editor.date.textField.validationState)
        assertEquals(
            DesignSystem.strings.schedule_extra_work_day_duplicate.desc(),
            sut.editor.date.textField.supportingTextRes,
        )
        assertFalse(sut.editor.saveButton.isEnabled)
    }

    @Test
    fun `extra working days can not be changed without permission to edit employees`() =
        runUnitTest {
            given()
            val fixture = Fixture(employee(extraDay(sunday)), canEdit = false)

            whenn()
            val sut = fixture.sut()

            then()
            assertFalse(sut.extraDays.isEditable)
            assertNull(sut.row(sunday).onClick)
            assertNull(sut.row(sunday).onRemoveClick)
        }

    @Test
    fun `extra working days can not be changed while the whole business schedule is followed`() =
        runUnitTest {
            given()
            val fixture = Fixture(employee(extraDay(sunday), following = ScheduleFollowing.FULL))

            whenn()
            val sut = fixture.sut()

            then()
            assertFalse(sut.extraDays.isEditable)
            assertNull(sut.row(sunday).onClick)
            assertNull(sut.row(sunday).onRemoveClick)
        }

    @Test
    fun `extra working days can be changed while only the weekly hours are followed`() =
        runUnitTest {
            given()
            val fixture =
                Fixture(employee(extraDay(sunday), following = ScheduleFollowing.WORKING_WEEK))

            whenn()
            val sut = fixture.sut()

            then()
            assertTrue(sut.extraDays.isEditable)
            assertTrue(sut.row(sunday).onClick != null)
        }

    @Test
    fun `locks the extra working days when the whole business schedule is picked`() = runUnitTest {
        given()
        val sut = Fixture(employee(extraDay(sunday))).sut()

        whenn()
        sut.pickFollowing(ScheduleFollowing.FULL)

        then()
        assertFalse(sut.extraDays.isEditable)
        assertNull(sut.row(sunday).onRemoveClick)
    }

    @Test
    fun `explains special hours and that the business must be open too`() = runUnitTest {
        given()
        val fixture = Fixture(employee())

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(
                DesignSystem.strings.schedule_extra_work_days_note.desc(),
                EmployeesRes.strings.employees_edit_extra_work_days_note.desc(),
            ),
            sut.extraDays.notes,
        )
    }

    @Test
    fun `tells a weekly hours follower that business special hours are not copied`() = runUnitTest {
        given()
        val fixture = Fixture(employee(following = ScheduleFollowing.WORKING_WEEK))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(
                DesignSystem.strings.schedule_extra_work_days_note.desc(),
                EmployeesRes.strings.employees_edit_extra_work_days_note.desc(),
                EmployeesRes.strings.employees_edit_extra_work_days_working_week_note.desc(),
            ),
            sut.extraDays.notes,
        )
    }

    @Test
    fun `explains the whole business schedule only under the mode`() = runUnitTest {
        given()
        val fixture = Fixture(employee(following = ScheduleFollowing.FULL))

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.extraDays.notes.isEmpty())
        assertEquals(
            EmployeesRes.strings.employees_edit_schedule_following_full_note.desc(),
            sut.uiState.scheduleFollowing.textField.supportingTextRes,
        )
    }

    @Test
    fun `changes the notes with the picked mode`() = runUnitTest {
        given()
        val sut = Fixture(employee()).sut()

        whenn()
        sut.pickFollowing(ScheduleFollowing.WORKING_WEEK)

        then()
        assertEquals(3, sut.extraDays.notes.size)
    }

    @Test
    fun `warns about an extra working day the business is closed on`() = runUnitTest {
        given()
        val fixture = Fixture(employee(extraDay(sunday)), business = weekdaysOnly())

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            EmployeesRes.strings.employees_edit_extra_work_day_business_closed.desc(),
            sut.row(sunday).notice,
        )
    }

    @Test
    fun `warns about an extra working day inside a business day off`() = runUnitTest {
        given()
        val monday = LocalDate(2030, 1, 7)
        val business = weekdaysOnly(dayOffs = listOf(DayOffRange(monday, monday)))
        val fixture = Fixture(employee(extraDay(monday)), business = business)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            EmployeesRes.strings.employees_edit_extra_work_day_business_closed.desc(),
            sut.row(monday).notice,
        )
    }

    @Test
    fun `warns about hours outside the business hours of that day`() = runUnitTest {
        given()
        val business = weekdaysOnly(extraDay(sunday, 10, 14))
        val fixture = Fixture(employee(extraDay(sunday, 10, 16)), business = business)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            EmployeesRes.strings.employees_edit_extra_work_day_outside_business_hours.desc(),
            sut.row(sunday).notice,
        )
    }

    @Test
    fun `does not warn when the business is open for the whole extra working day`() = runUnitTest {
        given()
        val business = weekdaysOnly(extraDay(sunday, 9, 18))
        val fixture = Fixture(employee(extraDay(sunday, 10, 16)), business = business)

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.row(sunday).notice)
    }

    @Test
    fun `warns a weekly hours follower too`() = runUnitTest {
        given()
        val fixture = Fixture(
            employee(extraDay(sunday), following = ScheduleFollowing.WORKING_WEEK),
            business = weekdaysOnly(),
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            EmployeesRes.strings.employees_edit_extra_work_day_business_closed.desc(),
            sut.row(sunday).notice,
        )
    }

    @Test
    fun `does not warn while the whole business schedule is followed`() = runUnitTest {
        given()
        val fixture = Fixture(
            employee(extraDay(sunday), following = ScheduleFollowing.FULL),
            business = weekdaysOnly(),
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.row(sunday).notice)
    }

    @Test
    fun `does not warn while the business schedule is not stored`() = runUnitTest {
        given()
        val fixture = Fixture(employee(extraDay(sunday)), business = null)

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.row(sunday).notice)
    }

    @Test
    fun `warns about a day that is not saved yet`() = runUnitTest {
        given()
        val sut = Fixture(employee(), business = weekdaysOnly()).sut()

        whenn()
        sut.addExtraDay(sunday)

        then()
        assertEquals(
            EmployeesRes.strings.employees_edit_extra_work_day_business_closed.desc(),
            sut.row(sunday).notice,
        )
    }

    @Test
    fun `drops the warning once the business opens that day`() = runUnitTest {
        given()
        val fixture = Fixture(employee(extraDay(sunday)), business = weekdaysOnly())
        val sut = fixture.sut()

        whenn()
        fixture.businessSchedule.value = weekdaysOnly(extraDay(sunday))

        then()
        assertNull(sut.row(sunday).notice)
    }

    @Test
    fun `save sends the extra working days`() = runUnitTest {
        given()
        val fixture = Fixture(employee(extraDay(nextSunday)))
        fixture.stubUpdateEcho()
        val sut = fixture.sut()
        sut.addExtraDay(sunday)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            listOf(extraDay(sunday, 9, 17), extraDay(nextSunday)),
            fixture.updates.get().schedule.extraWorkDays,
        )
    }

    @Test
    fun `has nothing to save while the extra working days are unchanged`() = runUnitTest {
        given()
        val fixture = Fixture(employee(extraDay(nextSunday), extraDay(sunday)))

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `explains the limit of extra working days`() = runUnitTest {
        given()
        val fixture = Fixture(employee())
        everySuspend { fixture.updateEmployee(any()) } throws
            UpdateEmployee.Error.ExtraWorkDaysLimitReached(IllegalStateException())
        val sut = fixture.sut()
        sut.addExtraDay(sunday)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            DesignSystem.strings.schedule_extra_work_days_error_limit.desc(),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `explains an extra working day in the past refused by the backend`() = runUnitTest {
        given()
        val fixture = Fixture(employee())
        everySuspend { fixture.updateEmployee(any()) } throws
            UpdateEmployee.Error.ExtraWorkDayInPast(IllegalStateException())
        val sut = fixture.sut()
        sut.addExtraDay(sunday)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            DesignSystem.strings.schedule_extra_work_day_error_in_past.desc(),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
    }

    @Test
    fun `explains an extra working day without hours refused by the backend`() = runUnitTest {
        given()
        val fixture = Fixture(employee())
        everySuspend { fixture.updateEmployee(any()) } throws
            UpdateEmployee.Error.ExtraWorkDayWithoutWorkHours(IllegalStateException())
        val sut = fixture.sut()
        sut.addExtraDay(sunday)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            DesignSystem.strings.schedule_extra_work_day_error_no_hours.desc(),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
    }

    @Test
    fun `explains a repeated extra working day refused by the backend`() = runUnitTest {
        given()
        val fixture = Fixture(employee())
        everySuspend { fixture.updateEmployee(any()) } throws
            UpdateEmployee.Error.DuplicateExtraWorkDay(IllegalStateException())
        val sut = fixture.sut()
        sut.addExtraDay(sunday)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            DesignSystem.strings.schedule_extra_work_day_duplicate.desc(),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
    }

    private val EditEmployeeViewModel.saveAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single {
                it.contentDescription ==
                    DesignSystem.strings.action_save.desc()
            }
        }
}
