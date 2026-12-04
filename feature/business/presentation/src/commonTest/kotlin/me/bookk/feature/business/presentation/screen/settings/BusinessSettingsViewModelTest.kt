package me.bookk.feature.business.presentation.screen.settings

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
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
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import library.device.api.DeviceFacade
import library.money.api.Currency
import library.money.api.Money
import me.bookk.android.feature.business.resources.BusinessRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.add
import me.bookk.designsystem.resources.icon.phone
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.designsystem.test.tap
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.business.UpdateBusiness
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.DayOffRange
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.presentation.FakeBusinessStateFactory
import me.bookk.feature.business.presentation.screen.settings.state.BusinessSettingsDestination
import me.bookk.feature.business.presentation.stubBusiness
import me.bookk.feature.business.presentation.stubPermissions
import me.bookk.feature.business.presentation.stubWorkingSchedule
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BusinessSettingsViewModelTest {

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
        val deviceFacade = mock<DeviceFacade> {
            every { openMapAt(any(), any()) } returns Unit
        }
        val updateBusiness = mock<UpdateBusiness>()
        val observeDashboardBusinessChanges = mock<ObserveDashboardBusinessChanges> {
            every { invoke() } returns business
        }
        val errorMapper = FakeErrorMapper()
        val updates = Capture.slot<Business.Update>()
        val stateFactory = FakeBusinessStateFactory()

        fun sut() = BusinessSettingsViewModel(
            deviceFacade = deviceFacade,
            updateBusiness = updateBusiness,
            observeDashboardBusinessChanges = observeDashboardBusinessChanges,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = stateFactory,
            vmArgs = VmArgs(errorMapper),
        )

        fun sutWith(business: Business): BusinessSettingsViewModel {
            this.business.value = business
            return sut()
        }

        fun stubUpdateEcho() {
            everySuspend { updateBusiness(capture(updates)) } calls
                { (update: Business.Update) ->
                    stubBusiness(id = update.id, name = update.name, schedule = update.schedule)
                        .copy(clientDataRetentionMonths = update.clientDataRetentionMonths ?: 36)
                }
        }
    }

    private fun socialBusiness() = stubBusiness(
        name = "Salon",
        socials = mapOf(
            Business.SocialKind.INSTAGRAM to
                Business.Social(Business.SocialKind.INSTAGRAM, "insta"),
            Business.SocialKind.PHONE to Business.Social(Business.SocialKind.PHONE, "+380"),
        ),
    )

    @Test
    fun `renders business details`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(socialBusiness())

        then()
        assertEquals("Salon", sut.uiState.name.text)
        assertEquals("insta", sut.uiState.instagram.text)
        assertEquals("+380", sut.uiState.phone.text)
        assertEquals("", sut.uiState.telegram.text)
        assertEquals(Money.SupportedCurrency.USD, sut.uiState.currency.selectedItem?.domainValue)
    }

    @Test
    fun `renders seven schedule days`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubBusiness())

        then()
        assertEquals(7, sut.uiState.schedule.list.items.size)
    }

    @Test
    fun `marks blank name invalid and disables save`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness())

        whenn()
        sut.onNameChanged("   ")

        then()
        assertFalse(sut.uiState.name.isValid)
        assertEquals(ValidationState.ERROR, sut.uiState.name.validationState)
        assertFalse(sut.uiState.save.isEnabled)
    }

    @Test
    fun `enables save when name changes`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness(name = "Old"))

        whenn()
        sut.onNameChanged("New")

        then()
        assertTrue(sut.uiState.save.isEnabled)
    }

    @Test
    fun `disables save when name is changed back to the original`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness(name = "Old"))
        sut.onNameChanged("New")

        whenn()
        sut.onNameChanged("Old")

        then()
        assertFalse(sut.uiState.save.isEnabled)
    }

    @Test
    fun `uses phone input type for business phone`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(InputType.PHONE, sut.uiState.phone.inputType)
    }

    @Test
    fun `keeps only digits and leading plus in phone`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness())

        whenn()
        sut.onPhoneChanged("+38 (050) 1")

        then()
        assertEquals("+380501", sut.uiState.phone.text)
    }

    @Test
    fun `saves trimmed fields and socials`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sutWith(stubBusiness(name = "Old"))
        sut.onNameChanged("New ")
        sut.onDescriptionChanged("  About us  ")
        sut.onInstagramChanged("insta")

        whenn()
        sut.onSaveClick()

        then()
        val update = fixture.updates.get()
        assertEquals("New", update.name)
        assertEquals("About us", update.description)
        assertEquals("insta", update.socials[Business.SocialKind.INSTAGRAM]?.value)
        assertEquals(Currency("USD"), update.currency)
    }

    @Test
    fun `shows success message and stops loading after save`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.onSaveClick()

        then()
        sut.uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.GlobalMessage>()
            .single()
        assertFalse(sut.uiState.save.isLoading)
    }

    @Test
    fun `plays success haptic when business settings are saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.onSaveClick()

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when business settings save fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateBusiness(any()) } throws TestException()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.onSaveClick()

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `saves changed location`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sutWith(stubBusiness())
        sut.onLocationChanged(50.0, 30.0)

        whenn()
        sut.onSaveClick()

        then()
        assertEquals("50.0, 30.0", sut.uiState.location.text)
        assertEquals(Business.Location(50.0, 30.0), fixture.updates.get().location)
    }

    @Test
    fun `saves deactivated day`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sutWith(stubBusiness())
        sut.uiState.schedule.monday.isActive.onCheckedChange?.invoke(false)

        whenn()
        sut.onSaveClick()

        then()
        assertFalse(fixture.updates.get().schedule.monday.isActive)
    }

    @Test
    fun `enables save after toggling a day`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness())
        val initial = sut.uiState.schedule.monday.isActive.isChecked

        whenn()
        sut.uiState.schedule.monday.isActive.onCheckedChange?.invoke(!initial)

        then()
        assertTrue(sut.uiState.save.isEnabled)
    }

    @Test
    fun `shows the add icon on adding working time and day offs`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubBusiness())

        then()
        assertEquals(
            listOf(ImageDesc.add, ImageDesc.add),
            listOf(
                sut.uiState.schedule.monday.addTimeButton.icon,
                sut.uiState.schedule.dayOffs.addItemButton.icon,
            ),
        )
    }

    @Test
    fun `shows the phone icon in the phone field`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sutWith(stubBusiness())

        then()
        assertEquals(ImageDesc.phone, fixture.stateFactory.businessSettingsInitData?.phoneIcon)
    }

    @Test
    fun `adds empty interval on add time click`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness())
        val before = sut.uiState.schedule.monday.intervals.size

        whenn()
        sut.uiState.schedule.monday.addTimeButton.onClick?.invoke()

        then()
        assertEquals(before + 1, sut.uiState.schedule.monday.intervals.size)
    }

    @Test
    fun `saves picked working time of a new interval`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val schedule = stubWorkingSchedule().let {
            it.copy(
                days = it.days +
                    (
                        DayOfWeek.MONDAY to
                            it.monday.copy(workingTime = emptyList(), isActive = true)
                        ),
            )
        }
        val sut = fixture.sutWith(stubBusiness(schedule = schedule))
        sut.uiState.schedule.monday.addTimeButton.onClick?.invoke()
        val interval = sut.uiState.schedule.monday.intervals.single()
        interval.timeFromPicker.timePicker.onTimePicked?.invoke(LocalTime(10, 0))
        interval.timeToPicker.timePicker.onTimePicked?.invoke(LocalTime(18, 0))

        whenn()
        sut.onSaveClick()

        then()
        assertEquals(
            listOf(WorkHour(LocalTime(10, 0), LocalTime(18, 0))),
            fixture.updates.get().schedule.monday.workingTime,
        )
    }

    @Test
    fun `removes interval on delete`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness())
        sut.uiState.schedule.monday.addTimeButton.onClick?.invoke()
        val added = sut.uiState.schedule.monday.intervals.last()
        val before = sut.uiState.schedule.monday.intervals.size

        whenn()
        sut.uiState.schedule.monday.onDeleteInterval(added)

        then()
        assertEquals(before - 1, sut.uiState.schedule.monday.intervals.size)
    }

    @Test
    fun `adds picked date range as day off and resets pickers`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness())
        val start = LocalDate(2030, 1, 10)
        val end = LocalDate(2030, 1, 12)
        sut.uiState.schedule.dateRange.startDate.datePicker.onDatePicked?.invoke(start)
        sut.uiState.schedule.dateRange.endDate.datePicker.onDatePicked?.invoke(end)

        whenn()
        sut.uiState.schedule.dateRange.onDateRangeSelected()

        then()
        val dayOff = sut.uiState.schedule.dayOffs.selectedItems.single()
        assertEquals(start, dayOff.dateFrom)
        assertEquals(end, dayOff.dateTo)
        assertEquals(null, sut.uiState.schedule.dateRange.startDate.datePicker.pickedDate)
        assertEquals(null, sut.uiState.schedule.dateRange.endDate.datePicker.pickedDate)
        assertTrue(sut.uiState.save.isEnabled)
    }

    @Test
    fun `limits end date to picked start date`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness())
        val start = LocalDate(2030, 1, 10)

        whenn()
        sut.uiState.schedule.dateRange.startDate.datePicker.onDatePicked?.invoke(start)

        then()
        assertEquals(start, sut.uiState.schedule.dateRange.endDate.datePicker.minDate)
    }

    @Test
    fun `ignores date range selection without end date`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness())
        sut.uiState.schedule.dateRange.startDate.datePicker.onDatePicked?.invoke(
            LocalDate(2030, 1, 10),
        )

        whenn()
        sut.uiState.schedule.dateRange.onDateRangeSelected()

        then()
        assertTrue(sut.uiState.schedule.dayOffs.selectedItems.isEmpty())
    }

    @Test
    fun `removes day off`() = runUnitTest {
        given()
        val dayOff = DayOffRange(LocalDate(2030, 1, 10), LocalDate(2030, 1, 12))
        val sut = Fixture()
            .sutWith(
                stubBusiness(schedule = stubWorkingSchedule().copy(dayOffs = listOf(dayOff))),
            )
        val rendered = sut.uiState.schedule.dayOffs.selectedItems.toList()

        whenn()
        sut.uiState.schedule.dayOffs.onItemsRemoveRequested(rendered)

        then()
        assertTrue(sut.uiState.schedule.dayOffs.selectedItems.isEmpty())
        assertTrue(sut.uiState.save.isEnabled)
    }

    @Test
    fun `shows message when active day has no work hours`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.ActiveDayWithoutWorkHours()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.onSaveClick()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows message when a work hour range starts and ends at the same time`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.EmptyWorkHourRange()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.onSaveClick()

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            BusinessRes.strings.business_settings_empty_work_hour_range_error.desc(),
            message.message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows message when day off range is invalid`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.InvalidDayOffRange()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.onSaveClick()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows mapped error when save fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateBusiness(any()) } throws TestException()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.onSaveClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.uiState.save.isLoading)
    }

    @Test
    fun `opens map at business location`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(stubBusiness())
        sut.onLocationChanged(50.0, 30.0)

        whenn()
        sut.onTestLocationClick()

        then()
        verify { fixture.deviceFacade.openMapAt(50.0, 30.0) }
    }

    @Test
    fun `does not open map without location`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(stubBusiness())

        whenn()
        sut.onTestLocationClick()

        then()
        verify(VerifyMode.not) { fixture.deviceFacade.openMapAt(any(), any()) }
    }

    @Test
    fun `shows mapped error when business observation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.observeDashboardBusinessChanges() } returns failOnceThenSuspend()

        whenn()
        fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    private fun BusinessSettingsViewModel.editableFields() = with(uiState) {
        listOf(
            name.enabled,
            description.enabled,
            address.enabled,
            phone.enabled,
            instagram.enabled,
            telegram.enabled,
            viber.enabled,
            currency.textField.enabled,
            clientDataRetentionMonths.enabled,
            photo.isEnabled,
            schedule.isEditable,
        )
    }

    private fun editableBusiness() = stubBusiness(
        permissions =
        stubPermissions(business = ResourcePermission(view = true, update = true)),
    )

    private fun readOnlyBusiness() = stubBusiness(
        permissions = stubPermissions(business = ResourcePermission(view = true)),
    )

    @Test
    fun `hides save while the business is loading`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.save.isVisible)
    }

    @Test
    fun `shows save and unlocks every field with business edit permission`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(editableBusiness())

        then()
        assertTrue(sut.uiState.save.isVisible)
        assertTrue(sut.editableFields().all { it })
    }

    @Test
    fun `hides save and locks every field without business edit permission`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(readOnlyBusiness())

        then()
        assertFalse(sut.uiState.save.isVisible)
        assertTrue(sut.editableFields().none { it })
    }

    @Test
    fun `locks every field when business edit permission is revoked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(editableBusiness())

        whenn()
        fixture.business.value = readOnlyBusiness()

        then()
        assertFalse(sut.uiState.save.isVisible)
        assertTrue(sut.editableFields().none { it })
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness())

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertNotNull(
            sut.uiState.navigation.navigationDestination.singleOrNull {
                it == BusinessSettingsDestination.Back
            },
        )
    }

    @Test
    fun `asks to confirm going back with unsaved changes`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness(name = "Old"))
        sut.onNameChanged("New")

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        val confirmation =
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(
            BusinessRes.strings.business_settings_unsaved_changes_title.desc(),
            confirmation.title,
        )
        assertEquals(
            BusinessRes.strings.business_settings_unsaved_changes_message.desc(),
            confirmation.message,
        )
        assertNull(sut.uiState.navigation.navigationDestination.firstOrNull())
    }

    @Test
    fun `asks to confirm going back with unsaved invalid changes`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness(name = "Old"))
        sut.onNameChanged("   ")

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertNull(sut.uiState.navigation.navigationDestination.firstOrNull())
    }

    @Test
    fun `goes back after discarding unsaved changes`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness(name = "Old"))
        sut.onNameChanged("New")
        sut.uiState.appBar.onBackClick?.invoke()
        val confirmation =
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>()

        whenn()
        confirmation.tap(ActionType.NEGATIVE)

        then()
        assertEquals(
            listOf<BusinessSettingsDestination>(BusinessSettingsDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `stays on screen when going back with unsaved changes is canceled`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubBusiness(name = "Old"))
        sut.onNameChanged("New")
        sut.uiState.appBar.onBackClick?.invoke()
        val confirmation =
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>()

        whenn()
        confirmation.tap(ActionType.CANCEL)

        then()
        assertNull(sut.uiState.navigation.navigationDestination.firstOrNull())
        assertEquals("New", sut.uiState.name.text)
    }

    @Test
    fun `goes back without confirmation after changes are saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sutWith(stubBusiness(name = "Old"))
        sut.onNameChanged("New")
        sut.onSaveClick()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.Message
            },
        )
        assertEquals(
            listOf<BusinessSettingsDestination>(BusinessSettingsDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `goes back without confirmation while the business is loading`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.Message
            },
        )
        assertEquals(
            listOf<BusinessSettingsDestination>(BusinessSettingsDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `explains why currency cannot be changed`() = runUnitTest {
        listOf(
            UpdateBusiness.Error.CurrencyLocked() to
                BusinessRes.strings.business_settings_currency_locked_error,
        ).forEach { (error, expected) ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.updateBusiness(any()) } throws error
            val sut = fixture.sutWith(stubBusiness())

            whenn()
            sut.onSaveClick()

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
    fun `keeps internal business settings errors general`() = runUnitTest {
        listOf(
            UpdateBusiness.Error.InvalidCurrency(),
        ).forEach { error ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.updateBusiness(any()) } throws error
            val sut = fixture.sutWith(stubBusiness())

            whenn()
            sut.onSaveClick()

            then()
            fixture.errorMapper.assertMappedSingle(error::class)
        }
    }

    @Test
    fun `renders the stored retention period with its units and explanation`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 48))

        then()
        val retention = sut.uiState.clientDataRetentionMonths
        assertEquals("48", retention.text)
        assertEquals(
            BusinessRes.strings.business_settings_retention_months.desc(),
            retention.suffix,
        )
        assertEquals(
            BusinessRes.strings.business_settings_retention_explanation.desc(),
            retention.supportingTextRes,
        )
        assertNotNull(retention.onTextChanged)
        assertFalse(sut.uiState.save.isEnabled)
    }

    @Test
    fun `renders the default retention period without unsaved changes`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(editableBusiness())

        then()
        assertEquals("36", sut.uiState.clientDataRetentionMonths.text)
        assertTrue(sut.uiState.clientDataRetentionMonths.isValid)
        assertFalse(sut.uiState.save.isEnabled)
    }

    @Test
    fun `accepts both retention boundaries and enables saving`() = runUnitTest {
        listOf("12", "120").forEach { months ->
            given()
            val fixture = Fixture()
            val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))

            whenn()
            sut.changeRetention(months)

            then()
            assertEquals(months, sut.uiState.clientDataRetentionMonths.text)
            assertTrue(sut.uiState.clientDataRetentionMonths.isValid)
            assertTrue(sut.uiState.save.isEnabled)
        }
    }

    @Test
    fun `rejects empty noninteger and out of range retention periods`() = runUnitTest {
        listOf("", "11", "121", "0", "-12", "12.5", "abc", "999999999999", "+12", " 12 ")
            .forEach { months ->
                given()
                val fixture = Fixture()
                val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))

                whenn()
                sut.changeRetention(months)

                then()
                assertEquals(months, sut.uiState.clientDataRetentionMonths.text)
                assertFalse(sut.uiState.clientDataRetentionMonths.isValid)
                assertEquals(
                    ValidationState.ERROR,
                    sut.uiState.clientDataRetentionMonths.validationState,
                )
                assertEquals(
                    BusinessRes.strings.business_settings_retention_error.desc(),
                    sut.uiState.clientDataRetentionMonths.supportingTextRes,
                )
                assertFalse(sut.uiState.save.isEnabled)
            }
    }

    @Test
    fun `restores retention guidance after correcting invalid input`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))
        sut.changeRetention("11")

        whenn()
        sut.changeRetention("60")

        then()
        assertTrue(sut.uiState.clientDataRetentionMonths.isValid)
        assertEquals(ValidationState.DEFAULT, sut.uiState.clientDataRetentionMonths.validationState)
        assertEquals(
            BusinessRes.strings.business_settings_retention_explanation.desc(),
            sut.uiState.clientDataRetentionMonths.supportingTextRes,
        )
        assertTrue(sut.uiState.save.isEnabled)
    }

    @Test
    fun `disables saving when the original retention period is restored`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))
        sut.changeRetention("60")

        whenn()
        sut.changeRetention("36")

        then()
        assertFalse(sut.uiState.save.isEnabled)
    }

    @Test
    fun `submits the selected retention period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))
        sut.changeRetention("60")

        whenn()
        sut.onSaveClick()

        then()
        assertEquals(60, fixture.updates.get().clientDataRetentionMonths)
        assertFalse(sut.uiState.save.isEnabled)
    }

    @Test
    fun `keeps default retention when saving unrelated changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sutWith(editableBusiness())
        sut.onNameChanged("New name")

        whenn()
        sut.onSaveClick()

        then()
        assertEquals(36, fixture.updates.get().clientDataRetentionMonths)
    }

    @Test
    fun `can change the default retention period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sutWith(editableBusiness())
        sut.changeRetention("24")

        whenn()
        sut.onSaveClick()

        then()
        assertEquals(24, fixture.updates.get().clientDataRetentionMonths)
        assertFalse(sut.uiState.save.isEnabled)
    }

    @Test
    fun `asks before discarding a retention change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))
        sut.changeRetention("60")

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `asks before discarding an invalid retention change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))
        sut.changeRetention("")

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `shows retention rejection inline without a success haptic`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.InvalidRetentionPeriod()
        val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))
        sut.changeRetention("60")

        whenn()
        sut.onSaveClick()

        then()
        assertEquals("60", sut.uiState.clientDataRetentionMonths.text)
        assertFalse(sut.uiState.clientDataRetentionMonths.isValid)
        assertEquals(
            BusinessRes.strings.business_settings_retention_error.desc(),
            sut.uiState.clientDataRetentionMonths.supportingTextRes,
        )
        assertFalse(sut.uiState.save.isEnabled)
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `plays success haptic when retention is saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUpdateEcho()
        val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))
        sut.changeRetention("60")

        whenn()
        sut.onSaveClick()

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `refreshes retention and clears validation when the business changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))
        sut.changeRetention("121")

        whenn()
        fixture.business.value = editableBusiness().copy(clientDataRetentionMonths = 72)

        then()
        assertEquals("72", sut.uiState.clientDataRetentionMonths.text)
        assertTrue(sut.uiState.clientDataRetentionMonths.isValid)
        assertEquals(ValidationState.DEFAULT, sut.uiState.clientDataRetentionMonths.validationState)
        assertFalse(sut.uiState.save.isEnabled)
    }

    @Test
    fun `does not enable save or submit twice while retention is being saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        val result = CompletableDeferred<Business>()
        everySuspend { fixture.updateBusiness(any()) } calls { result.await() }
        val sut = fixture.sutWith(editableBusiness().copy(clientDataRetentionMonths = 36))
        sut.changeRetention("60")
        sut.onSaveClick()

        whenn()
        sut.changeRetention("72")
        sut.onSaveClick()

        then()
        assertTrue(sut.uiState.save.isLoading)
        assertFalse(sut.uiState.save.isEnabled)
        verifySuspend(VerifyMode.exactly(1)) { fixture.updateBusiness(any()) }
        result.complete(editableBusiness().copy(clientDataRetentionMonths = 60))
        assertTrue(sut.uiState.save.isEnabled)
    }

    private fun BusinessSettingsViewModel.changeRetention(text: String) {
        requireNotNull(uiState.clientDataRetentionMonths.onTextChanged)(text)
    }
}
