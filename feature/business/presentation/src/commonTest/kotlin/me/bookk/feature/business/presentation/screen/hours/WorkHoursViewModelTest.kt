package me.bookk.feature.business.presentation.screen.hours

import dev.icerock.moko.resources.desc.desc
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.capture.Capture
import dev.mokkery.matcher.capture.capture
import dev.mokkery.matcher.capture.get
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.DayOfWeek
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
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.business.SetWorkHours
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.presentation.FakeBusinessStateFactory
import me.bookk.feature.business.presentation.stubBusiness
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WorkHoursViewModelTest {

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
        val business = MutableStateFlow<Business?>(null)
        val observeDashboardBusinessChanges = mock<ObserveDashboardBusinessChanges> {
            every { invoke() } returns business
        }
        val setWorkHours = mock<SetWorkHours>()
        val errorMapper = FakeErrorMapper()
        val savedDays = Capture.slot<Map<DayOfWeek, DayOfWeekSchedule>>()

        fun sutWith(business: Business): WorkHoursViewModel {
            this.business.value = business
            return WorkHoursViewModel(
                observeDashboardBusinessChanges = observeDashboardBusinessChanges,
                setWorkHours = setWorkHours,
                dateLocalizer = FakeDateLocalizer(),
                stateFactory = FakeBusinessStateFactory(),
                vmArgs = VmArgs(errorMapper),
            )
        }

        fun savesHours() {
            everySuspend { setWorkHours(any(), capture(savedDays)) } returns Unit
        }
    }

    @Test
    fun `titles the screen and explains the hours`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubBusiness())

        then()
        assertEquals(BusinessRes.strings.business_work_hours_title.desc(), sut.uiState.appBar.title)
        assertEquals(BusinessRes.strings.business_work_hours_note.desc(), sut.uiState.note)
    }

    @Test
    fun `shows save in the app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubBusiness())

        then()
        assertEquals(DesignSystem.strings.action_save.desc(), sut.saveAction.contentDescription)
    }

    @Test
    fun `shows the current work hours of the business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubBusiness())

        then()
        assertEquals(7, sut.uiState.schedule.list.items.size)
        assertTrue(sut.uiState.schedule.monday.isActive.isChecked)
    }

    @Test
    fun `lets the user save the hours as they are`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubBusiness())

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `saves the edited working days of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.savesHours()
        val business = stubBusiness()
        val sut = fixture.sutWith(business)
        sut.uiState.schedule.monday.isActive.onCheckedChange?.invoke(false)

        whenn()
        sut.saveAction.onClick()

        then()
        verifySuspend { fixture.setWorkHours(business.id, any()) }
        assertFalse(fixture.savedDays.get().getValue(DayOfWeek.MONDAY).isActive)
    }

    @Test
    fun `keeps the edited hours when the business changes meanwhile`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        val sut = fixture.sutWith(business)
        sut.uiState.schedule.monday.isActive.onCheckedChange?.invoke(false)

        whenn()
        fixture.business.value = business.copy(name = "Renamed")

        then()
        assertFalse(sut.uiState.schedule.monday.isActive.isChecked)
    }

    @Test
    fun `plays success haptic and goes back once the hours are saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.savesHours()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.saveAction.onClick()

        then()
        assertTrue(
            PresentationNotification.SuccessHaptic in
                sut.uiState.notifications.presentationNotification,
        )
        assertEquals(
            listOf<WorkHoursDestinations>(WorkHoursDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `does not play success haptic when saving the hours fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.setWorkHours(any(), any()) } throws TestException()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.saveAction.onClick()

        then()
        assertFalse(
            PresentationNotification.SuccessHaptic in
                sut.uiState.notifications.presentationNotification,
        )
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `explains that an active day needs work hours`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.setWorkHours(any(), any()) } throws
            SetWorkHours.Error.ActiveDayWithoutWorkHours()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.saveAction.onClick()

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            BusinessRes.strings.business_settings_active_day_without_work_hours_error.desc(),
            message.message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `explains that a work hour range cannot be empty`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.setWorkHours(any(), any()) } throws
            SetWorkHours.Error.EmptyWorkHourRange()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.saveAction.onClick()

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            BusinessRes.strings.business_settings_empty_work_hour_range_error.desc(),
            message.message,
        )
    }

    @Test
    fun `shows mapped error when saving fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.setWorkHours(any(), any()) } throws TestException()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.saveAction.onClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `stops the save loading when saving ends`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.setWorkHours(any(), any()) } throws TestException()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.saveAction.onClick()

        then()
        assertFalse(sut.saveAction.isLoading)
    }

    @Test
    fun `goes back from the app bar`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness())

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<WorkHoursDestinations>(WorkHoursDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    private val WorkHoursViewModel.saveAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single {
                it.contentDescription ==
                    DesignSystem.strings.action_save.desc()
            }
        }
}
