package me.bookk.feature.appointments.presentation.screen.settings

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
import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.toStringDescWithDays
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeSingleSelectFieldState
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.designsystem.test.tap
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import me.bookk.feature.appointments.domain.api.UpdateAppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.ReminderOffset
import me.bookk.feature.appointments.presentation.FakeAppointmentsStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid

class AppointmentSettingsViewModelTest {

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
        val cached = MutableStateFlow<AppointmentSettings?>(null)
        val getAppointmentSettings = mock<GetAppointmentSettings> {
            every { flow(any()) } returns cached
            everySuspend { refresh(any()) } returns AppointmentSettings.stub(businessId)
        }
        val updateAppointmentSettings = mock<UpdateAppointmentSettings>()
        val errorMapper = FakeErrorMapper()
        val updates = Capture.slot<AppointmentSettings>()

        fun sut() = AppointmentSettingsViewModel(
            businessId = businessId,
            getAppointmentSettings = getAppointmentSettings,
            updateAppointmentSettings = updateAppointmentSettings,
            stateFactory = FakeAppointmentsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    @Test
    fun `refreshes settings of business on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getAppointmentSettings.refresh(fixture.businessId) }
    }

    @Test
    fun `renders cached settings`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
            .copy(
                automaticApproval = true,
                inBetweenBreakInMinutes = 15,
                appointmentNote = "Bring ID",
            )

        then()
        assertTrue(sut.uiState.automaticApproval.isChecked)
        assertEquals("15", sut.uiState.minimalBreak.text)
        assertEquals("Bring ID", sut.uiState.note.text)
    }

    @Test
    fun `keeps only digits in minimal break`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.minimalBreak.onTextChanged?.invoke("1a5")

        then()
        assertEquals("15", sut.uiState.minimalBreak.text)
    }

    @Test
    fun `saves edited settings over the loaded ones`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentSettings(capture(fixture.updates)) } calls
            { (s: AppointmentSettings) ->
                s
            }
        val loaded = AppointmentSettings.stub(fixture.businessId)
        val sut = fixture.sut()
        fixture.cached.value = loaded
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)
        (sut.uiState.minimalBreak as FakeTextFieldState).type("20")
        (sut.uiState.note as FakeTextFieldState).type("Bring ID")

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            loaded.copy(
                automaticApproval = true,
                inBetweenBreakInMinutes = 20,
                appointmentNote = "Bring ID",
            ),
            fixture.updates.get(),
        )
        sut.uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.GlobalMessage>()
            .single()
        assertFalse(sut.saveAction.isLoading)
    }

    @Test
    fun `plays success haptic when appointment settings are saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentSettings(capture(fixture.updates)) } calls
            { (s: AppointmentSettings) ->
                s
            }
        val loaded = AppointmentSettings.stub(fixture.businessId)
        val sut = fixture.sut()
        fixture.cached.value = loaded
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)
        (sut.uiState.minimalBreak as FakeTextFieldState).type("20")
        (sut.uiState.note as FakeTextFieldState).type("Bring ID")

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
    fun `does not play success haptic when appointment settings save fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentSettings(any()) } throws TestException()
        val sut = fixture.sut()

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
    fun `falls back to ten minute break when break is empty`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentSettings(capture(fixture.updates)) } calls
            { (s: AppointmentSettings) ->
                s
            }
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        (sut.uiState.minimalBreak as FakeTextFieldState).type("")

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(10, fixture.updates.get().inBetweenBreakInMinutes)
    }

    @Test
    fun `shows mapped error when save fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentSettings(any()) } throws TestException()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.saveAction.isLoading)
    }

    @Test
    fun `shows a retry banner instead of a dialog when the refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAppointmentSettings.refresh(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertNotNull(sut.uiState.bannerError)
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `refreshes again from the retry banner`() = runUnitTest {
        given()
        val fixture = Fixture()
        var fails = true
        everySuspend { fixture.getAppointmentSettings.refresh(any()) } calls {
            if (fails) throw TestException()
            AppointmentSettings.stub(fixture.businessId)
        }
        val sut = fixture.sut()
        fails = false

        whenn()
        assertNotNull(sut.uiState.bannerError).onRetryClick()

        then()
        assertNull(sut.uiState.bannerError)
        verifySuspend(VerifyMode.exactly(2)) {
            fixture.getAppointmentSettings.refresh(fixture.businessId)
        }
    }

    @Test
    fun `shows mapped error when settings observation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getAppointmentSettings.flow(any()) } returns failOnceThenSuspend()

        whenn()
        fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows save as the only app bar action`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val action = sut.uiState.appBar.actions.items.single()
        assertEquals(DesignSystem.strings.action_save.desc(), action.contentDescription)
        assertNull(action.icon)
        assertFalse(action.isEnabled)
    }

    @Test
    fun `closes the screen after settings are saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            listOf<AppointmentSettingsDestination>(AppointmentSettingsDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `stays on the screen when save fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentSettings(any()) } throws TestException()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `asks to discard unsaved changes on back`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        val strings = AppointmentsRes.strings
        val shown = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(strings.appointments_settings_unsaved_changes_title.desc(), shown.title)
        assertEquals(strings.appointments_settings_unsaved_changes_message.desc(), shown.message)
        assertEquals(
            listOf(
                strings.appointments_settings_keep_editing.desc(),
                strings.appointments_settings_unsaved_changes_discard.desc(),
            ),
            shown.buttons.map { it.text },
        )
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `goes back when unsaved changes are discarded`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)
        sut.uiState.appBar.onBackClick?.invoke()
        val shown = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()

        whenn()
        shown.tap(ActionType.NEGATIVE)

        then()
        assertEquals(
            listOf<AppointmentSettingsDestination>(AppointmentSettingsDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `stays on the screen when editing goes on`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)
        sut.uiState.appBar.onBackClick?.invoke()
        val shown = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()

        whenn()
        shown.tap(ActionType.CANCEL)

        then()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
        assertTrue(sut.uiState.automaticApproval.isChecked)
    }

    @Test
    fun `goes back without asking when the loaded settings are unchanged`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<AppointmentSettingsDestination>(AppointmentSettingsDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
        assertTrue(
            sut.uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.Message>()
                .isEmpty(),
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
            listOf<AppointmentSettingsDestination>(AppointmentSettingsDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `renders cached automatic completion`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cached.value =
            AppointmentSettings.stub(fixture.businessId).copy(automaticCompletion = false)

        then()
        assertFalse(sut.uiState.automaticCompletion.isChecked)
    }

    @Test
    fun `disables save when loaded settings are unchanged`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cached.value =
            AppointmentSettings.stub(fixture.businessId).copy(appointmentNote = "Bring ID")

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save when automatic approval is toggled`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)

        whenn()
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save when automatic completion is toggled`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)

        whenn()
        sut.uiState.automaticCompletion.onCheckedChange?.invoke(false)

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save when minimal break is edited`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)

        whenn()
        (sut.uiState.minimalBreak as FakeTextFieldState).type("25")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save when note is edited`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)

        whenn()
        (sut.uiState.note as FakeTextFieldState).type("Bring ID")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `disables save when edit is reverted`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        whenn()
        sut.uiState.automaticApproval.onCheckedChange?.invoke(false)

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `disables save after settings are saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentSettings(any()) } calls
            { (s: AppointmentSettings) ->
                s
            }
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `keeps save enabled when save of changed settings fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentSettings(any()) } throws TestException()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `saves toggled automatic completion`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentSettings(capture(fixture.updates)) } calls
            { (s: AppointmentSettings) ->
                s
            }
        val sut = fixture.sut()
        fixture.cached.value =
            AppointmentSettings.stub(fixture.businessId).copy(automaticCompletion = true)
        sut.uiState.automaticCompletion.onCheckedChange?.invoke(false)

        whenn()
        sut.saveAction.onClick()

        then()
        assertFalse(fixture.updates.get().automaticCompletion)
    }

    private fun Fixture.stubSaveEcho() {
        everySuspend { updateAppointmentSettings(capture(updates)) } calls
            { (s: AppointmentSettings) -> s }
    }

    private fun AppointmentSettings.withReminders(vararg offsets: ReminderOffset) =
        copy(clientReminders = offsets.toList())

    @Test
    fun `renders cached client reminder times`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
            .withReminders(ReminderOffset.ONE_HOUR, ReminderOffset.ONE_DAY)

        then()
        assertTrue(sut.uiState.reminderOneHour.isChecked)
        assertFalse(sut.uiState.reminderTwoHours.isChecked)
        assertTrue(sut.uiState.reminderOneDay.isChecked)
        assertFalse(sut.uiState.reminderTwoDays.isChecked)
    }

    @Test
    fun `disables the other reminder times once two are chosen`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
            .withReminders(ReminderOffset.ONE_DAY)

        whenn()
        sut.uiState.reminderTwoHours.onCheckedChange?.invoke(true)

        then()
        assertFalse(sut.uiState.reminderOneHour.isEnabled)
        assertTrue(sut.uiState.reminderTwoHours.isEnabled)
        assertTrue(sut.uiState.reminderOneDay.isEnabled)
        assertFalse(sut.uiState.reminderTwoDays.isEnabled)
    }

    @Test
    fun `enables every reminder time again when one of two is unchecked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
            .withReminders(ReminderOffset.ONE_HOUR, ReminderOffset.ONE_DAY)

        whenn()
        sut.uiState.reminderOneHour.onCheckedChange?.invoke(false)

        then()
        assertTrue(sut.uiState.reminderOneHour.isEnabled)
        assertTrue(sut.uiState.reminderTwoHours.isEnabled)
        assertTrue(sut.uiState.reminderOneDay.isEnabled)
        assertTrue(sut.uiState.reminderTwoDays.isEnabled)
    }

    @Test
    fun `enables save when a reminder time is toggled`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)

        whenn()
        sut.uiState.reminderTwoDays.onCheckedChange?.invoke(true)

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `saves the chosen reminder times`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
            .withReminders(ReminderOffset.ONE_DAY)
        sut.uiState.reminderTwoDays.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            listOf(ReminderOffset.ONE_DAY, ReminderOffset.TWO_DAYS),
            fixture.updates.get().clientReminders,
        )
    }

    @Test
    fun `saves no client reminders when every time is unchecked`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
            .withReminders(ReminderOffset.ONE_DAY)
        sut.uiState.reminderOneDay.onCheckedChange?.invoke(false)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(emptyList(), fixture.updates.get().clientReminders)
    }

    @Test
    fun `keeps the loaded reminder times when other settings are saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
            .withReminders(ReminderOffset.TWO_HOURS, ReminderOffset.TWO_DAYS)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            listOf(ReminderOffset.TWO_HOURS, ReminderOffset.TWO_DAYS),
            fixture.updates.get().clientReminders,
        )
    }

    @Test
    fun `shows the client reminders error when backend rejects the times`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateAppointmentSettings(any()) } throws
            UpdateAppointmentSettings.Error.ClientRemindersInvalid()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.reminderOneHour.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            listOf<PresentationNotification>(
                PresentationNotification.GlobalMessage(
                    text = AppointmentsRes.strings.appointments_settings_reminders_invalid.desc(),
                    state = PresentationNotification.GlobalMessage.State.ERROR,
                ),
            ),
            sut.uiState.notifications.presentationNotification,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `labels the reminder times`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(
                AppointmentsRes.strings.appointments_settings_reminder_one_hour.desc(),
                AppointmentsRes.strings.appointments_settings_reminder_two_hours.desc(),
                AppointmentsRes.strings.appointments_settings_reminder_one_day.desc(),
                AppointmentsRes.strings.appointments_settings_reminder_two_days.desc(),
            ),
            listOf(
                sut.uiState.reminderOneHour.text,
                sut.uiState.reminderTwoHours.text,
                sut.uiState.reminderOneDay.text,
                sut.uiState.reminderTwoDays.text,
            ),
        )
    }

    @Test
    fun `labels the online booking pause and says what it changes`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_settings_pause_online_booking.desc(),
            sut.uiState.pauseOnlineBooking.text,
        )
        assertEquals(
            AppointmentsRes.strings.appointments_settings_pause_online_booking_footer.desc(),
            sut.uiState.pauseOnlineBooking.supportingTextRes,
        )
    }

    @Test
    fun `renders the cached online booking pause`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cached.value =
            AppointmentSettings.stub(fixture.businessId).copy(onlineBookingPaused = true)

        then()
        assertTrue(sut.uiState.pauseOnlineBooking.isChecked)
    }

    @Test
    fun `enables save when online booking is paused`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)

        whenn()
        sut.uiState.pauseOnlineBooking.onCheckedChange?.invoke(true)

        then()
        assertTrue(sut.uiState.pauseOnlineBooking.isChecked)
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `saves the online booking pause`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cached.value = AppointmentSettings.stub(fixture.businessId)
        sut.uiState.pauseOnlineBooking.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertTrue(fixture.updates.get().onlineBookingPaused)
    }

    @Test
    fun `saves online booking back on when the pause is switched off`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cached.value =
            AppointmentSettings.stub(fixture.businessId).copy(onlineBookingPaused = true)
        sut.uiState.pauseOnlineBooking.onCheckedChange?.invoke(false)

        whenn()
        sut.saveAction.onClick()

        then()
        assertFalse(fixture.updates.get().onlineBookingPaused)
    }

    private fun Fixture.cacheBookingLimit(maxBookingDaysAhead: Int) {
        cached.value =
            AppointmentSettings.stub(businessId).copy(maxBookingDaysAhead = maxBookingDaysAhead)
    }

    private val AppointmentSettingsViewModel.bookingLimitPicker
        get() = uiState.bookingLimit as FakeSingleSelectFieldState<BookingLimitPresentation>

    private fun AppointmentSettingsViewModel.bookingLimit(days: Int): BookingLimitPresentation {
        return uiState.bookingLimit.options.single { it.domain == days }
    }

    @Test
    fun `labels the booking limit and says what it changes`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val strings = AppointmentsRes.strings
        val picker = sut.uiState.bookingLimit
        assertEquals(strings.appointments_settings_booking_limit.desc(), picker.textField.label)
        assertEquals(strings.appointments_settings_booking_limit.desc(), picker.pickerTitle)
        assertEquals(
            strings.appointments_settings_booking_limit_footer.desc(),
            picker.textField.supportingTextRes,
        )
    }

    @Test
    fun `offers booking limits from one week to two years`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cacheBookingLimit(730)

        then()
        val strings = AppointmentsRes.strings
        assertEquals(
            listOf(
                7 to strings.appointments_settings_booking_limit_one_week.desc(),
                14 to strings.appointments_settings_booking_limit_two_weeks.desc(),
                30 to strings.appointments_settings_booking_limit_one_month.desc(),
                60 to strings.appointments_settings_booking_limit_two_months.desc(),
                90 to strings.appointments_settings_booking_limit_three_months.desc(),
                180 to strings.appointments_settings_booking_limit_six_months.desc(),
                365 to strings.appointments_settings_booking_limit_one_year.desc(),
                730 to strings.appointments_settings_booking_limit_two_years.desc(),
            ),
            sut.uiState.bookingLimit.options.map { it.domain to it.displayName },
        )
    }

    @Test
    fun `renders the cached booking limit`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cacheBookingLimit(60)

        then()
        val picker = sut.bookingLimitPicker
        assertEquals(60, picker.selectedItem?.domain)
        assertEquals(
            AppointmentsRes.strings.appointments_settings_booking_limit_two_months.desc(),
            picker.textField.lastUpdatedDesc,
        )
    }

    @Test
    fun `shows a booking limit set elsewhere as days ahead`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cacheBookingLimit(45)

        then()
        val picker = sut.bookingLimitPicker
        val daysAhead = AppointmentsRes.strings.appointments_settings_booking_limit_days.format(45)
        assertEquals(45, picker.selectedItem?.domain)
        assertEquals(daysAhead, picker.textField.lastUpdatedDesc)
        assertEquals(
            listOf(7, 14, 30, 45, 60, 90, 180, 365, 730),
            picker.options.map { it.domain },
        )
    }

    @Test
    fun `enables save when another booking limit is picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cacheBookingLimit(730)

        whenn()
        sut.bookingLimitPicker.pick(sut.bookingLimit(30))

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_settings_booking_limit_one_month.desc(),
            sut.bookingLimitPicker.textField.lastUpdatedDesc,
        )
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `saves the picked booking limit`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cacheBookingLimit(730)
        sut.bookingLimitPicker.pick(sut.bookingLimit(14))

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(14, fixture.updates.get().maxBookingDaysAhead)
    }

    @Test
    fun `keeps a booking limit set elsewhere when other settings are saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cacheBookingLimit(45)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(45, fixture.updates.get().maxBookingDaysAhead)
    }

    private fun Fixture.cacheMinNotice(minutes: Int) {
        cached.value =
            AppointmentSettings.stub(businessId).copy(minBookingNoticeMinutes = minutes)
    }

    private val AppointmentSettingsViewModel.minNoticePicker
        get() = uiState.minNotice as FakeSingleSelectFieldState<MinNoticePresentation>

    private fun AppointmentSettingsViewModel.minNotice(minutes: Int): MinNoticePresentation {
        return uiState.minNotice.options.single { it.domain == minutes }
    }

    @Test
    fun `labels the minimum notice and says what it changes`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val strings = AppointmentsRes.strings
        val picker = sut.uiState.minNotice
        assertEquals(strings.appointments_settings_min_notice.desc(), picker.textField.label)
        assertEquals(strings.appointments_settings_min_notice.desc(), picker.pickerTitle)
        assertEquals(
            strings.appointments_settings_min_notice_footer.desc(),
            picker.textField.supportingTextRes,
        )
    }

    @Test
    fun `offers minimum notices from none to one week`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cacheMinNotice(0)

        then()
        val strings = AppointmentsRes.strings
        assertEquals(
            listOf(
                0 to strings.appointments_settings_min_notice_none.desc(),
                30 to strings.appointments_settings_min_notice_thirty_minutes.desc(),
                60 to strings.appointments_settings_min_notice_one_hour.desc(),
                120 to strings.appointments_settings_min_notice_two_hours.desc(),
                240 to strings.appointments_settings_min_notice_four_hours.desc(),
                720 to strings.appointments_settings_min_notice_twelve_hours.desc(),
                1440 to strings.appointments_settings_min_notice_one_day.desc(),
                2880 to strings.appointments_settings_min_notice_two_days.desc(),
                4320 to strings.appointments_settings_min_notice_three_days.desc(),
                10080 to strings.appointments_settings_min_notice_one_week.desc(),
            ),
            sut.uiState.minNotice.options.map { it.domain to it.displayName },
        )
    }

    @Test
    fun `renders the cached minimum notice`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cacheMinNotice(120)

        then()
        val picker = sut.minNoticePicker
        assertEquals(120, picker.selectedItem?.domain)
        assertEquals(
            AppointmentsRes.strings.appointments_settings_min_notice_two_hours.desc(),
            picker.textField.lastUpdatedDesc,
        )
    }

    @Test
    fun `shows a minimum notice set elsewhere in days hours and minutes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.cacheMinNotice(1530)

        then()
        val picker = sut.minNoticePicker
        assertEquals(1530, picker.selectedItem?.domain)
        assertEquals(1530.minutes.toStringDescWithDays(), picker.textField.lastUpdatedDesc)
        assertEquals(
            listOf(0, 30, 60, 120, 240, 720, 1440, 1530, 2880, 4320, 10080),
            picker.options.map { it.domain },
        )
    }

    @Test
    fun `enables save when another minimum notice is picked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.cacheMinNotice(0)

        whenn()
        sut.minNoticePicker.pick(sut.minNotice(60))

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_settings_min_notice_one_hour.desc(),
            sut.minNoticePicker.textField.lastUpdatedDesc,
        )
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `saves the picked minimum notice`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cacheMinNotice(0)
        sut.minNoticePicker.pick(sut.minNotice(120))

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(120, fixture.updates.get().minBookingNoticeMinutes)
    }

    @Test
    fun `saves no minimum notice after there was one`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cacheMinNotice(120)
        sut.minNoticePicker.pick(sut.minNotice(0))

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(0, fixture.updates.get().minBookingNoticeMinutes)
    }

    @Test
    fun `keeps a minimum notice set elsewhere when other settings are saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubSaveEcho()
        val sut = fixture.sut()
        fixture.cacheMinNotice(1530)
        sut.uiState.automaticApproval.onCheckedChange?.invoke(true)

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(1530, fixture.updates.get().minBookingNoticeMinutes)
    }

    @Test
    fun `says the notice is longer than the booking window when backend rejects it`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.updateAppointmentSettings(any()) } throws
                UpdateAppointmentSettings.Error.MinBookingNoticeInvalid()
            val sut = fixture.sut()
            fixture.cacheMinNotice(0)
            sut.minNoticePicker.pick(sut.minNotice(10080))

            whenn()
            sut.saveAction.onClick()

            then()
            assertEquals(
                listOf<PresentationNotification>(
                    PresentationNotification.GlobalMessage(
                        text = AppointmentsRes.strings.appointments_settings_min_notice_invalid
                            .desc(),
                        state = PresentationNotification.GlobalMessage.State.ERROR,
                    ),
                ),
                sut.uiState.notifications.presentationNotification,
            )
            assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
        }

    private val AppointmentSettingsViewModel.saveAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single()
        }
}
