package me.bookk.feature.appointments.presentation.screen.history

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import library.money.api.Money
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.domain.entity.BookingReference
import me.bookk.core.domain.pagination.Page
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.uistate.MultiSelectPickerState
import me.bookk.designsystem.uistate.SimplePickerPresentation
import me.bookk.designsystem.uistate.SingleSelectFieldState
import me.bookk.feature.appointments.domain.api.GetAppointmentHistory
import me.bookk.feature.appointments.domain.api.GetClientSnapshot
import me.bookk.feature.appointments.domain.api.ObserveBusinessEmployees
import me.bookk.feature.appointments.domain.api.ObserveCurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentHistoryFilter
import me.bookk.feature.appointments.domain.api.entity.AppointmentHistoryQuery
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.domain.api.entity.ClientSnapshot
import me.bookk.feature.appointments.domain.api.entity.CurrentBusiness
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import me.bookk.feature.appointments.domain.api.entity.PriceAdjustment
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import me.bookk.feature.appointments.presentation.FakeAppointmentsStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

class AppointmentHistoryViewModelTest {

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
        clientId: Uuid? = null,
        unresolvedOnly: Boolean = false,
        from: LocalDate? = null,
        to: LocalDate? = null,
    ) {
        val businessId = Uuid.random()
        val args = AppointmentHistoryArgs(businessId, clientId, unresolvedOnly, from, to)
        val appointments = MutableStateFlow<List<Appointment>>(emptyList())
        val getAppointmentHistory = mock<GetAppointmentHistory> {
            every { flow(any()) } calls { (query: AppointmentHistoryQuery) ->
                appointments.matching(query.search)
            }
            everySuspend { refresh(any()) } returns Page(emptyList(), nextCursor = null)
        }
        val currentBusiness = MutableStateFlow<CurrentBusiness?>(
            CurrentBusiness(businessId, employeeId = null, canViewAppointments = true),
        )
        val observeCurrentBusiness = mock<ObserveCurrentBusiness> {
            every { invoke() } returns currentBusiness
        }
        val employees = MutableStateFlow<List<EmployeeSnapshot>>(emptyList())
        val observeBusinessEmployees = mock<ObserveBusinessEmployees> {
            every { invoke() } returns employees
        }
        val getClientSnapshot = mock<GetClientSnapshot>()
        val errorMapper = FakeErrorMapper()

        fun sut() = AppointmentHistoryViewModel(
            args = args,
            getAppointmentHistory = getAppointmentHistory,
            observeCurrentBusiness = observeCurrentBusiness,
            observeBusinessEmployees = observeBusinessEmployees,
            getClientSnapshot = getClientSnapshot,
            dateLocalizer = FakeDateLocalizer(),
            clock = FixedClock,
            stateFactory = FakeAppointmentsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )

        fun filtered(filter: AppointmentHistoryFilter): AppointmentHistoryQuery {
            return AppointmentHistoryQuery(businessId, filter = filter)
        }

        fun canViewEmployees() {
            currentBusiness.value = currentBusiness.value?.copy(canViewEmployees = true)
        }

        fun stubClient(id: Uuid, name: String) {
            everySuspend { getClientSnapshot(id) } returns
                ClientSnapshot.stub().copy(id = id, fullName = name)
        }
    }

    private object FixedClock : Clock {
        override fun now(): Instant = Instant.parse("2026-11-20T12:00:00Z")
    }

    private fun <T> SingleSelectFieldState<SimplePickerPresentation<T>>.pickOption(value: T) {
        onItemPicked(options.single { it.domain == value })
    }

    private fun <T> MultiSelectPickerState<SimplePickerPresentation<T>>.toggleOption(value: T) {
        onItemToggled(options.single { it.domain == value })
    }

    @Test
    fun `loads the first page of the business history on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend {
            fixture.getAppointmentHistory.refresh(AppointmentHistoryQuery(fixture.businessId))
        }
    }

    @Test
    fun `lists the appointments the history flow emits`() = runUnitTest {
        given()
        val fixture = Fixture()
        val newer = Appointment.stub()
        val older = Appointment.stub()
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.appointments.value = listOf(newer, older)

        then()
        assertEquals(listOf(newer.id, older.id), sut.uiState.appointments.items.map { it.id })
    }

    @Test
    fun `offers more appointments when the first page has more`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAppointmentHistory.refresh(any()) } returns
            Page(listOf(Appointment.stub()), nextCursor = "after-1")

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        assertNotNull(sut.uiState.appointments.loadMore)
    }

    @Test
    fun `loads the next page of the current search at the end of the list`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAppointmentHistory.refresh(any()) } returns
            Page(listOf(Appointment.stub()), nextCursor = "after-1")
        everySuspend { fixture.getAppointmentHistory.loadMore(any(), any()) } returns
            Page(emptyList(), nextCursor = null)
        val sut = fixture.sut()
        (sut.uiState.searchField as FakeTextFieldState).type("anna")
        advanceUntilIdle()

        whenn()
        sut.uiState.appointments.loadMore?.invoke()

        then()
        verifySuspend {
            fixture.getAppointmentHistory.loadMore(
                AppointmentHistoryQuery(fixture.businessId, "anna"),
                "after-1",
            )
        }
    }

    @Test
    fun `shows the appointments the flow finds for the typed search at once`() = runUnitTest {
        given()
        val fixture = Fixture()
        val anna = Appointment.stub().copy(client = ClientSnapshot.stub().copy(fullName = "Anna"))
        val olga = Appointment.stub().copy(client = ClientSnapshot.stub().copy(fullName = "Olga"))
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.appointments.value = listOf(anna, olga)

        whenn()
        (sut.uiState.searchField as FakeTextFieldState).type("ann")

        then()
        assertEquals(listOf(anna.id), sut.uiState.appointments.items.map { it.id })
    }

    @Test
    fun `searches the server by the trimmed query after a pause`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        (sut.uiState.searchField as FakeTextFieldState).type("  anna ")
        advanceUntilIdle()

        then()
        verifySuspend {
            fixture.getAppointmentHistory.refresh(
                AppointmentHistoryQuery(fixture.businessId, "anna"),
            )
        }
    }

    @Test
    fun `does not search the server before the pause elapses`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        (sut.uiState.searchField as FakeTextFieldState).type("anna")
        advanceTimeBy(100)

        then()
        verifySuspend(VerifyMode.not) {
            fixture.getAppointmentHistory.refresh(
                AppointmentHistoryQuery(fixture.businessId, "anna"),
            )
        }
    }

    @Test
    fun `pull to refresh reloads the first page of the current search`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        (sut.uiState.searchField as FakeTextFieldState).type("anna")
        advanceUntilIdle()

        whenn()
        sut.uiState.refresh.onRefresh()
        advanceUntilIdle()

        then()
        verifySuspend(VerifyMode.exactly(2)) {
            fixture.getAppointmentHistory.refresh(
                AppointmentHistoryQuery(fixture.businessId, "anna"),
            )
        }
        assertFalse(sut.uiState.refresh.isRefreshing)
    }

    @Test
    fun `shows adjusted services and price for an adjusted appointment`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointment = Appointment.stub().copy(
            priceAdjustment = PriceAdjustment(
                additionalServices = listOf(ServiceSnapshot.stub().copy(name = "Coloring")),
                price = Money(250.0, Money.SupportedCurrency.USD),
                reason = null,
            ),
        )
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.appointments.value = listOf(appointment)

        then()
        val item = sut.uiState.appointments.items.single()
        assertEquals("Coloring", item.serviceName)
        assertEquals(Money(250.0, Money.SupportedCurrency.USD).toString(), item.earnings)
    }

    @Test
    fun `opens details from history as editable when the business may update appointments`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.currentBusiness.value = fixture.currentBusiness.value?.copy(
                canUpdateAppointments = true,
            )
            val appointment = Appointment.stub(date = LocalDateTime(2026, 11, 21, 10, 0))
            val sut = fixture.sut()
            advanceUntilIdle()
            fixture.appointments.value = listOf(appointment)

            whenn()
            sut.uiState.appointments.items.single().onItemClick()

            then()
            assertEquals(
                listOf<AppointmentHistoryDestinations>(
                    AppointmentHistoryDestinations.AppointmentDetails(
                        appointment.id,
                        null,
                        canEdit = true,
                    ),
                ),
                sut.uiState.navigation.navigationDestination,
            )
        }

    @Test
    fun `opens details from history as not editable for another employee without the update permission`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val appointment = Appointment.stub(date = LocalDateTime(2026, 11, 21, 10, 0))
            val sut = fixture.sut()
            advanceUntilIdle()
            fixture.appointments.value = listOf(appointment)

            whenn()
            sut.uiState.appointments.items.single().onItemClick()

            then()
            assertEquals(
                listOf<AppointmentHistoryDestinations>(
                    AppointmentHistoryDestinations.AppointmentDetails(
                        appointment.id,
                        null,
                        canEdit = false,
                    ),
                ),
                sut.uiState.navigation.navigationDestination,
            )
        }

    @Test
    fun `navigates to details with its booking reference on item click`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointment = Appointment.stub().copy(reference = BookingReference(4829137))
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.appointments.value = listOf(appointment)

        whenn()
        sut.uiState.appointments.items.single().onItemClick()

        then()
        assertEquals(
            listOf<AppointmentHistoryDestinations>(
                AppointmentHistoryDestinations.AppointmentDetails(
                    appointment.id,
                    4829137,
                    canEdit = false,
                ),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows a full screen error when the first page cannot be loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAppointmentHistory.refresh(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertNotNull(sut.uiState.appointments.errorState)
        assertTrue(sut.uiState.appointments.items.isEmpty())
    }

    @Test
    fun `shows every filter chip by its name and inactive on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val strings = AppointmentsRes.strings
        assertEquals(
            strings.appointments_history_filter_status.desc(),
            sut.uiState.statusFilter.chip.text,
        )
        assertEquals(
            strings.appointments_history_filter_period.desc(),
            sut.uiState.periodFilter.chip.text,
        )
        assertEquals(
            strings.appointments_history_filter_client.desc(),
            sut.uiState.clientFilter.chip.text,
        )
        assertFalse(sut.uiState.statusFilter.chip.isApplied)
        assertFalse(sut.uiState.periodFilter.chip.isApplied)
        assertFalse(sut.uiState.clientFilter.chip.isApplied)
    }

    @Test
    fun `status chip opens a sheet with every status unselected`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.statusFilter.chip.onClick?.invoke()

        then()
        val sheet = sut.uiState.statusFilter.picker
        assertTrue(sut.uiState.statusFilter.picker.isPickerVisible)
        assertEquals(AppointmentStatus.entries, sheet.options.map { it.domain })
        assertTrue(sheet.selectedItems.isEmpty())
    }

    @Test
    fun `selecting statuses marks them in the sheet before they are applied`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.statusFilter.chip.onClick?.invoke()

        whenn()
        sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.NO_SHOW)

        then()
        assertEquals(
            listOf(AppointmentStatus.NO_SHOW),
            sut.uiState.statusFilter.picker.selectedItems.map { it.domain },
        )
        verifySuspend(VerifyMode.exactly(1)) { fixture.getAppointmentHistory.refresh(any()) }
    }

    @Test
    fun `selecting a marked status again unmarks it`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.statusFilter.chip.onClick?.invoke()
        sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.NO_SHOW)
        sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.CANCELLED)

        whenn()
        sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.NO_SHOW)

        then()
        assertEquals(
            listOf(AppointmentStatus.CANCELLED),
            sut.uiState.statusFilter.picker.selectedItems.map { it.domain },
        )
    }

    @Test
    fun `showing results loads the history of the picked statuses and closes the sheet`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val sut = fixture.sut()
            sut.uiState.statusFilter.chip.onClick?.invoke()
            sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.NO_SHOW)
            sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.COMPLETED)

            whenn()
            sut.uiState.statusFilter.picker.applyButton.onClick?.invoke()
            advanceUntilIdle()

            then()
            val statuses = setOf(AppointmentStatus.COMPLETED, AppointmentStatus.NO_SHOW)
            verifySuspend {
                fixture.getAppointmentHistory.refresh(
                    fixture.filtered(AppointmentHistoryFilter(statuses = statuses)),
                )
            }
            verify {
                fixture.getAppointmentHistory.flow(
                    AppointmentHistoryQuery(
                        fixture.businessId,
                        search = "",
                        filter = AppointmentHistoryFilter(statuses = statuses),
                    ),
                )
            }
            assertFalse(sut.uiState.statusFilter.picker.isPickerVisible)
        }

    @Test
    fun `status chip shows the first applied status and how many more`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.statusFilter.chip.onClick?.invoke()
        sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.NO_SHOW)
        sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.COMPLETED)

        whenn()
        sut.uiState.statusFilter.picker.applyButton.onClick?.invoke()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_history_filter_more.format(
                AppointmentsRes.strings.appointments_status_completed.desc(),
                1,
            ),
            sut.uiState.statusFilter.chip.text,
        )
        assertTrue(sut.uiState.statusFilter.chip.isApplied)
    }

    @Test
    fun `status chip shows the only applied status by its name`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.statusFilter.chip.onClick?.invoke()
        sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.CANCELLED)

        whenn()
        sut.uiState.statusFilter.picker.applyButton.onClick?.invoke()

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_status_cancelled.desc(),
            sut.uiState.statusFilter.chip.text,
        )
    }

    @Test
    fun `closing the status sheet without showing results keeps the applied statuses`() =
        runUnitTest {
            given()
            val sut = Fixture().sut()
            sut.uiState.statusFilter.chip.onClick?.invoke()
            sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.CANCELLED)
            sut.uiState.statusFilter.picker.isPickerVisible = false

            whenn()
            sut.uiState.statusFilter.chip.onClick?.invoke()

            then()
            assertTrue(sut.uiState.statusFilter.picker.selectedItems.isEmpty())
            assertFalse(sut.uiState.statusFilter.chip.isApplied)
        }

    @Test
    fun `reset unselects every status in the sheet`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.statusFilter.chip.onClick?.invoke()
        sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.CANCELLED)

        whenn()
        sut.uiState.statusFilter.picker.resetButton.onClick?.invoke()

        then()
        assertTrue(sut.uiState.statusFilter.picker.selectedItems.isEmpty())
    }

    @Test
    fun `clearing the status chip loads the history without statuses`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.statusFilter.chip.onClick?.invoke()
        sut.uiState.statusFilter.picker.toggleOption(AppointmentStatus.CANCELLED)
        sut.uiState.statusFilter.picker.applyButton.onClick?.invoke()
        advanceUntilIdle()

        whenn()
        sut.uiState.statusFilter.chip.onClear?.invoke()
        advanceUntilIdle()

        then()
        verifySuspend(VerifyMode.exactly(2)) {
            fixture.getAppointmentHistory.refresh(AppointmentHistoryQuery(fixture.businessId))
        }
        assertFalse(sut.uiState.statusFilter.chip.isApplied)
    }

    @Test
    fun `period sheet applies the last 30 days up to today at once`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.periodFilter.chip.onClick?.invoke()

        whenn()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.LAST_30_DAYS)
        advanceUntilIdle()

        then()
        verifySuspend {
            fixture.getAppointmentHistory.refresh(
                fixture.filtered(
                    AppointmentHistoryFilter(from = LocalDate(2026, 10, 22), to = TODAY),
                ),
            )
        }
        assertEquals(
            AppointmentsRes.strings.appointments_history_period_last_30_days.desc(),
            sut.uiState.periodFilter.chip.text,
        )
    }

    @Test
    fun `period sheet applies this month from its first day up to today`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.periodFilter.chip.onClick?.invoke()

        whenn()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.THIS_MONTH)
        advanceUntilIdle()

        then()
        verifySuspend {
            fixture.getAppointmentHistory.refresh(
                fixture.filtered(
                    AppointmentHistoryFilter(from = LocalDate(2026, 11, 1), to = TODAY),
                ),
            )
        }
    }

    @Test
    fun `period chip opens the period sheet`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.periodFilter.chip.onClick?.invoke()

        then()
        assertTrue(sut.uiState.periodFilter.picker.isPickerVisible)
    }

    @Test
    fun `custom period opens the date range picker instead of the sheet`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.periodFilter.chip.onClick?.invoke()

        whenn()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.CUSTOM)

        then()
        assertTrue(sut.uiState.periodFilter.customRange.isPickerVisible)
    }

    @Test
    fun `labels the dates of the custom period`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val range = sut.uiState.periodFilter.customRange
        assertEquals(DesignSystem.strings.common_from.desc(), range.startDate.textField.label)
        assertEquals(DesignSystem.strings.common_to.desc(), range.endDate.textField.label)
    }

    @Test
    fun `period picker marks all time on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(HistoryPeriod.ALL_TIME, sut.uiState.periodFilter.picker.selectedItem?.domain)
    }

    @Test
    fun `period picker marks the applied period`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.periodFilter.chip.onClick?.invoke()

        whenn()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.THIS_MONTH)

        then()
        assertEquals(
            HistoryPeriod.THIS_MONTH,
            sut.uiState.periodFilter.picker.selectedItem?.domain,
        )
    }

    @Test
    fun `custom period keeps the applied period marked until dates are picked`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.periodFilter.chip.onClick?.invoke()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.LAST_30_DAYS)
        sut.uiState.periodFilter.chip.onClick?.invoke()

        whenn()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.CUSTOM)

        then()
        assertEquals(
            HistoryPeriod.LAST_30_DAYS,
            sut.uiState.periodFilter.picker.selectedItem?.domain,
        )
    }

    @Test
    fun `picked custom dates mark the custom period`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.periodFilter.chip.onClick?.invoke()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.CUSTOM)
        val range = sut.uiState.periodFilter.customRange
        range.startDate.datePicker.onDatePicked?.invoke(LocalDate(2026, 11, 1))
        range.endDate.datePicker.onDatePicked?.invoke(LocalDate(2026, 11, 15))

        whenn()
        range.onDateRangeSelected()

        then()
        assertEquals(HistoryPeriod.CUSTOM, sut.uiState.periodFilter.picker.selectedItem?.domain)
    }

    @Test
    fun `picked custom dates load the history between them`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.periodFilter.chip.onClick?.invoke()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.CUSTOM)
        val range = sut.uiState.periodFilter.customRange
        range.startDate.datePicker.onDatePicked?.invoke(LocalDate(2026, 11, 1))
        range.endDate.datePicker.onDatePicked?.invoke(LocalDate(2026, 11, 15))

        whenn()
        range.onDateRangeSelected()
        advanceUntilIdle()

        then()
        verifySuspend {
            fixture.getAppointmentHistory.refresh(
                fixture.filtered(
                    AppointmentHistoryFilter(
                        from = LocalDate(2026, 11, 1),
                        to = LocalDate(2026, 11, 15),
                    ),
                ),
            )
        }
        assertEquals(
            AppointmentsRes.strings.appointments_history_period_range.format(
                "2026-11-01",
                "2026-11-15",
            ),
            sut.uiState.periodFilter.chip.text,
        )
    }

    @Test
    fun `custom period keeps the end on or after the picked start`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.periodFilter.chip.onClick?.invoke()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.CUSTOM)

        whenn()
        sut.uiState.periodFilter.customRange.startDate.datePicker.onDatePicked?.invoke(
            LocalDate(2026, 11, 5),
        )

        then()
        assertEquals(
            LocalDate(2026, 11, 5),
            sut.uiState.periodFilter.customRange.endDate.datePicker.minDate,
        )
    }

    @Test
    fun `all time clears the period`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.periodFilter.chip.onClick?.invoke()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.LAST_30_DAYS)

        whenn()
        sut.uiState.periodFilter.chip.onClick?.invoke()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.ALL_TIME)

        then()
        assertFalse(sut.uiState.periodFilter.chip.isApplied)
        assertEquals(
            AppointmentsRes.strings.appointments_history_filter_period.desc(),
            sut.uiState.periodFilter.chip.text,
        )
    }

    @Test
    fun `client chip opens the client picker`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.clientFilter.chip.onClick?.invoke()

        then()
        assertTrue(sut.uiState.clientFilter.isPickerVisible)
    }

    @Test
    fun `picked client loads their history and shows their name on the chip`() = runUnitTest {
        given()
        val fixture = Fixture()
        val clientId = Uuid.random()
        fixture.stubClient(clientId, "Olena Marchenko")
        val sut = fixture.sut()
        sut.uiState.clientFilter.chip.onClick?.invoke()

        whenn()
        sut.uiState.clientFilter.onClientPicked(clientId)
        advanceUntilIdle()

        then()
        verifySuspend {
            fixture.getAppointmentHistory.refresh(
                fixture.filtered(AppointmentHistoryFilter(clientId = clientId)),
            )
        }
        assertFalse(sut.uiState.clientFilter.isPickerVisible)
        assertEquals("Olena Marchenko".desc(), sut.uiState.clientFilter.chip.text)
        assertTrue(sut.uiState.clientFilter.chip.isApplied)
    }

    @Test
    fun `opened for a client loads only that client's history`() = runUnitTest {
        given()
        val clientId = Uuid.random()
        val fixture = Fixture(clientId)
        fixture.stubClient(clientId, "Olena Marchenko")

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        verifySuspend(VerifyMode.not) {
            fixture.getAppointmentHistory.refresh(AppointmentHistoryQuery(fixture.businessId))
        }
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAppointmentHistory.refresh(
                fixture.filtered(AppointmentHistoryFilter(clientId = clientId)),
            )
        }
        assertEquals("Olena Marchenko".desc(), sut.uiState.clientFilter.chip.text)
    }

    @Test
    fun `opened for a date range loads only that range`() = runUnitTest {
        given()
        val fixture = Fixture(
            unresolvedOnly = true,
            from = LocalDate(2026, 12, 7),
            to = LocalDate(2026, 12, 13),
        )

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAppointmentHistory.refresh(
                fixture.filtered(
                    AppointmentHistoryFilter(
                        statuses = setOf(AppointmentStatus.UNRESOLVED),
                        from = LocalDate(2026, 12, 7),
                        to = LocalDate(2026, 12, 13),
                    ),
                ),
            )
        }
        assertEquals(HistoryPeriod.CUSTOM, sut.uiState.periodFilter.picker.selectedItem?.domain)
        assertEquals(
            AppointmentsRes.strings.appointments_history_period_range.format(
                "2026-12-07",
                "2026-12-13",
            ),
            sut.uiState.periodFilter.chip.text,
        )
        assertTrue(sut.uiState.periodFilter.chip.isApplied)
    }

    @Test
    fun `opened for a date range prefills the custom range picker`() = runUnitTest {
        given()
        val fixture = Fixture(from = LocalDate(2026, 12, 7), to = LocalDate(2026, 12, 13))

        whenn()
        val sut = fixture.sut()

        then()
        val range = sut.uiState.periodFilter.customRange
        assertEquals(LocalDate(2026, 12, 7), range.startDate.datePicker.pickedDate)
        assertEquals(LocalDate(2026, 12, 13), range.endDate.datePicker.pickedDate)
        assertEquals(LocalDate(2026, 12, 7), range.endDate.datePicker.minDate)
        assertEquals(LocalDate(2026, 12, 13), range.startDate.datePicker.maxDate)
    }

    @Test
    fun `opened for unresolved appointments loads only those`() = runUnitTest {
        given()
        val fixture = Fixture(unresolvedOnly = true)

        whenn()
        val sut = fixture.sut()
        advanceUntilIdle()

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAppointmentHistory.refresh(
                fixture.filtered(
                    AppointmentHistoryFilter(statuses = setOf(AppointmentStatus.UNRESOLVED)),
                ),
            )
        }
        assertEquals(
            AppointmentsRes.strings.appointments_status_unresolved.desc(),
            sut.uiState.statusFilter.chip.text,
        )
        assertTrue(sut.uiState.statusFilter.chip.isApplied)
    }

    @Test
    fun `clearing a preselected client loads the whole history`() = runUnitTest {
        given()
        val clientId = Uuid.random()
        val fixture = Fixture(clientId)
        fixture.stubClient(clientId, "Olena Marchenko")
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        sut.uiState.clientFilter.chip.onClear?.invoke()
        advanceUntilIdle()

        then()
        verifySuspend {
            fixture.getAppointmentHistory.refresh(AppointmentHistoryQuery(fixture.businessId))
        }
        assertFalse(sut.uiState.clientFilter.chip.isApplied)
    }

    @Test
    fun `hides the employee chip without permission to view employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.employees.value = listOf(EmployeeSnapshot.stub(), EmployeeSnapshot.stub())

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.employeeFilter.chip.isVisible)
    }

    @Test
    fun `hides the employee chip when the business has a single employee`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.canViewEmployees()
        fixture.employees.value = listOf(EmployeeSnapshot.stub())

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.employeeFilter.chip.isVisible)
    }

    @Test
    fun `shows the employee chip with permission to view several employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.canViewEmployees()
        fixture.employees.value = listOf(EmployeeSnapshot.stub(), EmployeeSnapshot.stub())

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.employeeFilter.chip.isVisible)
    }

    @Test
    fun `picked employee loads their history and shows their name on the chip`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.canViewEmployees()
        val anna = EmployeeSnapshot.stub().copy(fullName = "Anna Kowalska")
        fixture.employees.value = listOf(anna, EmployeeSnapshot.stub())
        val sut = fixture.sut()
        sut.uiState.employeeFilter.chip.onClick?.invoke()

        whenn()
        sut.uiState.employeeFilter.picker.pickOption(anna)
        advanceUntilIdle()

        then()
        verifySuspend {
            fixture.getAppointmentHistory.refresh(
                fixture.filtered(AppointmentHistoryFilter(employeeId = anna.id)),
            )
        }
        assertEquals("Anna Kowalska".desc(), sut.uiState.employeeFilter.chip.text)
    }

    @Test
    fun `employee chip opens the picker with every employee after all employees`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.canViewEmployees()
        val anna = EmployeeSnapshot.stub().copy(fullName = "Anna Kowalska")
        val bob = EmployeeSnapshot.stub().copy(fullName = "Bob Nowak")
        fixture.employees.value = listOf(anna, bob)
        val sut = fixture.sut()

        whenn()
        sut.uiState.employeeFilter.chip.onClick?.invoke()

        then()
        val picker = sut.uiState.employeeFilter.picker
        assertTrue(sut.uiState.employeeFilter.picker.isPickerVisible)
        assertEquals(listOf(null, anna, bob), picker.options.map { it.domain })
        assertEquals(null, picker.selectedItem?.domain)
    }

    @Test
    fun `renamed picked employee shows the new name on the chip`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.canViewEmployees()
        val anna = EmployeeSnapshot.stub().copy(fullName = "Anna Kowalska")
        val bob = EmployeeSnapshot.stub()
        fixture.employees.value = listOf(anna, bob)
        val sut = fixture.sut()
        sut.uiState.employeeFilter.picker.pickOption(anna)

        whenn()
        fixture.employees.value = listOf(anna.copy(fullName = "Anna Nowak"), bob)

        then()
        assertEquals("Anna Nowak".desc(), sut.uiState.employeeFilter.chip.text)
    }

    @Test
    fun `shows the filtered empty label while a filter is applied`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.uiState.periodFilter.chip.onClick?.invoke()

        whenn()
        sut.uiState.periodFilter.picker.pickOption(HistoryPeriod.THIS_MONTH)

        then()
        assertEquals(
            AppointmentsRes.strings.appointments_history_filtered_empty.desc(),
            sut.uiState.appointments.emptyState?.label,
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
            listOf<AppointmentHistoryDestinations>(AppointmentHistoryDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }
}

private val TODAY = LocalDate(2026, 11, 20)

private fun MutableStateFlow<List<Appointment>>.matching(search: String?): Flow<List<Appointment>> {
    return map { appointments ->
        appointments.filter {
            search.isNullOrBlank() || it.client.fullName.contains(search.trim(), ignoreCase = true)
        }
    }
}
