package me.bookk.feature.business.presentation.screen.settings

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
import library.images.api.ImageProcessor
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.business.resources.BusinessRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.designsystem.uistate.schedule.ExtraWorkDayEditorState
import me.bookk.designsystem.uistate.schedule.ExtraWorkDayItem
import me.bookk.designsystem.uistate.schedule.ExtraWorkDaysState
import me.bookk.feature.business.domain.api.business.GetBusinessLogo
import me.bookk.feature.business.domain.api.business.GetCachedBusinessAccess
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.business.UpdateBusiness
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.ExtraWorkDay
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.business.presentation.FakeBusinessStateFactory
import me.bookk.feature.business.presentation.stubBusiness
import me.bookk.feature.business.presentation.stubPermissions
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BusinessSettingsExtraWorkDaysTest {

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

    private class Fixture {
        val business = MutableStateFlow<Business?>(null)
        val updateBusiness = mock<UpdateBusiness>()
        val errorMapper = FakeErrorMapper()
        val updates = Capture.slot<Business.Update>()

        fun sutWith(business: Business): BusinessSettingsViewModel {
            this.business.value = business
            return BusinessSettingsViewModel(
                deviceFacade = mock<DeviceFacade>(),
                updateBusiness = updateBusiness,
                imageProcessor = mock<ImageProcessor>(),
                getBusinessLogo = mock<GetBusinessLogo> {
                    every { flow(any()) } returns flowOf(null)
                    everySuspend { refresh(any()) } returns Unit
                },
                observeDashboardBusinessChanges = mock<ObserveDashboardBusinessChanges> {
                    every { invoke() } returns this@Fixture.business
                },
                getCachedBusinessAccess = mock<GetCachedBusinessAccess> {
                    every { invoke() } returns null
                },
                dateLocalizer = FakeDateLocalizer(),
                stateFactory = FakeBusinessStateFactory(),
                vmArgs = VmArgs(errorMapper),
            )
        }

        fun stubUpdateEcho(permissions: Business) {
            everySuspend { updateBusiness(capture(updates)) } calls
                { (update: Business.Update) ->
                    permissions.copy(schedule = update.schedule)
                }
        }
    }

    private fun extraDay(date: LocalDate, from: Int = 10, to: Int = 16): ExtraWorkDay {
        return ExtraWorkDay(date, listOf(WorkHour(LocalTime(from, 0), LocalTime(to, 0))))
    }

    private fun weekdaysOnly(extraWorkDays: List<ExtraWorkDay> = emptyList()): WorkingSchedule {
        return WorkingSchedule(
            days = DayOfWeek.entries.associateWith {
                DayOfWeekSchedule.default(it).copy(isActive = it != DayOfWeek.SUNDAY)
            },
            dayOffs = emptyList(),
            extraWorkDays = extraWorkDays,
        )
    }

    private fun business(vararg extraWorkDays: ExtraWorkDay, canEdit: Boolean = true): Business {
        return stubBusiness(
            schedule = weekdaysOnly(extraWorkDays.toList()),
            permissions = stubPermissions(
                business = ResourcePermission(view = true, update = canEdit),
            ),
        )
    }

    private val BusinessSettingsViewModel.extraDays: ExtraWorkDaysState
        get() {
            return uiState.schedule.extraWorkDays
        }

    private val BusinessSettingsViewModel.editor: ExtraWorkDayEditorState
        get() {
            return extraDays.editor
        }

    private val BusinessSettingsViewModel.saveAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single()
        }

    private val BusinessSettingsViewModel.messages: List<PresentationNotification.Message>
        get() {
            return uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.Message>()
        }

    private fun BusinessSettingsViewModel.row(date: LocalDate): ExtraWorkDayItem {
        return extraDays.rows.single { it.date == date }
    }

    private fun BusinessSettingsViewModel.addExtraDay(date: LocalDate) {
        extraDays.addButton.onClick?.invoke()
        editor.date.datePicker.onDatePicked?.invoke(date)
        editor.saveButton.onClick?.invoke()
    }

    @Test
    fun `lists the extra working days with their date and hours`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(business(extraDay(nextSunday, 9, 13), extraDay(sunday)))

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
    fun `lists every time range of an extra working day on its own line`() = runUnitTest {
        given()
        val fixture = Fixture()
        val split = ExtraWorkDay(
            sunday,
            listOf(
                WorkHour(LocalTime(9, 0), LocalTime(12, 0)),
                WorkHour(LocalTime(13, 0), LocalTime(17, 0)),
            ),
        )

        whenn()
        val sut = fixture.sutWith(business(split))

        then()
        assertEquals(
            "09:00–12:00\n13:00–17:00".desc(),
            sut.extraDays.rows.single().hours,
        )
    }

    @Test
    fun `explains what different hours do and who gets them`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(business())

        then()
        assertEquals(
            listOf(
                DesignSystem.strings.schedule_extra_work_days_note.desc(),
                BusinessRes.strings.business_settings_extra_work_days_note.desc(),
            ),
            sut.extraDays.notes,
        )
    }

    @Test
    fun `opens a new extra working day without a date and from nine to five`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(business())

        whenn()
        sut.extraDays.addButton.onClick?.invoke()

        then()
        val interval = sut.editor.daySettings.intervals.single()
        assertTrue(sut.editor.isVisible)
        assertNull(sut.editor.date.datePicker.pickedDate)
        assertEquals(LocalTime(9, 0), interval.timeFromPicker.timePicker.pickedTime)
        assertEquals(LocalTime(17, 0), interval.timeToPicker.timePicker.pickedTime)
        assertFalse(sut.editor.saveButton.isEnabled)
    }

    @Test
    fun `adds an extra working day and closes the sheet`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(business(extraDay(nextSunday)))

        whenn()
        sut.addExtraDay(sunday)

        then()
        assertEquals(listOf(sunday, nextSunday), sut.extraDays.rows.map { it.date })
        assertEquals("2030-01-06".desc(), sut.row(sunday).title)
        assertEquals("09:00–17:00".desc(), sut.row(sunday).hours)
        assertFalse(sut.editor.isVisible)
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `adds another time range to the extra working day`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(business())
        sut.extraDays.addButton.onClick?.invoke()
        sut.editor.date.datePicker.onDatePicked?.invoke(sunday)

        whenn()
        sut.editor.daySettings.addTimeButton.onClick?.invoke()
        val added = sut.editor.daySettings.intervals.last()
        added.timeFromPicker.timePicker.onTimePicked?.invoke(LocalTime(18, 0))
        added.timeToPicker.timePicker.onTimePicked?.invoke(LocalTime(20, 0))
        sut.editor.saveButton.onClick?.invoke()

        then()
        assertEquals("09:00–17:00\n18:00–20:00".desc(), sut.row(sunday).hours)
    }

    @Test
    fun `can not save an extra working day without a time range`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(business())
        sut.extraDays.addButton.onClick?.invoke()
        sut.editor.date.datePicker.onDatePicked?.invoke(sunday)

        whenn()
        sut.editor.daySettings.onDeleteInterval(sut.editor.daySettings.intervals.single())

        then()
        assertFalse(sut.editor.saveButton.isEnabled)
    }

    @Test
    fun `edits the hours of an extra working day`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(business(extraDay(sunday)))
        sut.row(sunday).onClick?.invoke()
        val interval = sut.editor.daySettings.intervals.single()

        whenn()
        interval.timeToPicker.timePicker.onTimePicked?.invoke(LocalTime(14, 0))
        sut.editor.saveButton.onClick?.invoke()

        then()
        assertEquals("10:00–14:00".desc(), sut.extraDays.rows.single().hours)
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `opens an extra working day with its date and hours`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(business(extraDay(sunday)))

        whenn()
        sut.row(sunday).onClick?.invoke()

        then()
        val interval = sut.editor.daySettings.intervals.single()
        assertEquals(sunday, sut.editor.date.datePicker.pickedDate)
        assertEquals(LocalTime(10, 0), interval.timeFromPicker.timePicker.pickedTime)
        assertEquals(LocalTime(16, 0), interval.timeToPicker.timePicker.pickedTime)
        assertTrue(sut.editor.saveButton.isEnabled)
    }

    @Test
    fun `moves an extra working day to another date`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(business(extraDay(sunday)))
        sut.row(sunday).onClick?.invoke()

        whenn()
        sut.editor.date.datePicker.onDatePicked?.invoke(nextSunday)
        sut.editor.saveButton.onClick?.invoke()

        then()
        assertEquals(listOf(nextSunday), sut.extraDays.rows.map { it.date })
    }

    @Test
    fun `removes an extra working day`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(business(extraDay(sunday), extraDay(nextSunday)))

        whenn()
        sut.row(sunday).onRemoveClick?.invoke()

        then()
        assertEquals(listOf(nextSunday), sut.extraDays.rows.map { it.date })
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `shows an error for a date that already has an extra working day`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(business(extraDay(sunday)))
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
    fun `clears the date error after another date is picked`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(business(extraDay(sunday)))
        sut.extraDays.addButton.onClick?.invoke()
        sut.editor.date.datePicker.onDatePicked?.invoke(sunday)

        whenn()
        sut.editor.date.datePicker.onDatePicked?.invoke(nextSunday)

        then()
        assertEquals(ValidationState.DEFAULT, sut.editor.date.textField.validationState)
        assertNull(sut.editor.date.textField.supportingTextRes)
        assertTrue(sut.editor.saveButton.isEnabled)
    }

    @Test
    fun `shows the date error when an edited day is moved onto another extra working day`() =
        runUnitTest {
            given()
            val sut = Fixture().sutWith(business(extraDay(sunday), extraDay(nextSunday)))
            sut.row(sunday).onClick?.invoke()

            whenn()
            sut.editor.date.datePicker.onDatePicked?.invoke(nextSunday)

            then()
            assertEquals(ValidationState.ERROR, sut.editor.date.textField.validationState)
            assertFalse(sut.editor.saveButton.isEnabled)
        }

    @Test
    fun `extra working days can not be changed without permission to edit the business`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            val sut = fixture.sutWith(business(extraDay(sunday), canEdit = false))

            then()
            assertFalse(sut.extraDays.isEditable)
            assertNull(sut.row(sunday).onClick)
            assertNull(sut.row(sunday).onRemoveClick)
        }

    @Test
    fun `save sends the extra working days`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = business(extraDay(nextSunday))
        fixture.stubUpdateEcho(business)
        val sut = fixture.sutWith(business)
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
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(business(extraDay(sunday)))

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `shows no notice on the extra working days of the business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(business(extraDay(sunday)))

        then()
        assertNull(sut.row(sunday).notice)
    }

    @Test
    fun `explains an extra working day without hours refused by the backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.ExtraWorkDayWithoutWorkHours()
        val sut = fixture.sutWith(business())

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            DesignSystem.strings.schedule_extra_work_day_error_no_hours.desc(),
            sut.messages.single().message,
        )
    }

    @Test
    fun `explains an extra working day in the past refused by the backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.ExtraWorkDayInPast()
        val sut = fixture.sutWith(business())

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            DesignSystem.strings.schedule_extra_work_day_error_in_past.desc(),
            sut.messages.single().message,
        )
    }

    @Test
    fun `explains a repeated extra working day refused by the backend`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.DuplicateExtraWorkDay()
        val sut = fixture.sutWith(business())

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            DesignSystem.strings.schedule_extra_work_day_duplicate.desc(),
            sut.messages.single().message,
        )
    }

    @Test
    fun `explains the limit of extra working days`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.ExtraWorkDaysLimitReached()
        val sut = fixture.sutWith(business())

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            DesignSystem.strings.schedule_extra_work_days_error_limit.desc(),
            sut.messages.single().message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }
}
