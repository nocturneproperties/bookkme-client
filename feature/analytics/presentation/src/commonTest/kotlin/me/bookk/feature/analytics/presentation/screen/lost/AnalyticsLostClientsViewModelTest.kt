package me.bookk.feature.analytics.presentation.screen.lost

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.plus
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClientList
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.presentation.FakeAnalyticsStateFactory
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsArgs
import me.bookk.feature.analytics.presentation.screen.lost.AnalyticsLostClientsDestinations.Back
import me.bookk.feature.analytics.presentation.screen.lost.AnalyticsLostClientsDestinations.Client
import me.bookk.feature.analytics.presentation.stubMonth
import me.bookk.feature.analytics.presentation.stubToday
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class AnalyticsLostClientsViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()
    private val businessId = Uuid.random()
    private val employeeId = Uuid.random()
    private val anna = AnalyticsLostClient(Uuid.random(), "Anna Koval", LocalDate(2026, 8, 14), 6)
    private val boris = AnalyticsLostClient(Uuid.random(), null, LocalDate(2026, 9, 2), 3)

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private inner class Fixture(
        val args: AnalyticsClientsArgs = AnalyticsClientsArgs(businessId, null, null),
    ) {
        val selection = MutableStateFlow(AnalyticsPeriodSelection(stubMonth, stubToday))
        val clients = MutableStateFlow(listOf(anna, boris))
        val observeAnalyticsPeriod = mock<ObserveAnalyticsPeriod> {
            every { flow(businessId) } returns selection
        }
        val getAnalyticsLostClientList = mock<GetAnalyticsLostClientList> {
            every { flow(businessId, args.employeeId) } returns clients
            everySuspend { refresh(any(), any(), any(), any()) } returns Unit
        }

        fun sut() = AnalyticsLostClientsViewModel(
            args = args,
            observeAnalyticsPeriod = observeAnalyticsPeriod,
            getAnalyticsLostClientList = getAnalyticsLostClientList,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = FakeAnalyticsStateFactory(),
            vmArgs = VmArgs(FakeErrorMapper()),
        )
    }

    private fun employeeArgs(): AnalyticsClientsArgs {
        return AnalyticsClientsArgs(businessId, employeeId, "Olena Kovalenko")
    }

    @Test
    fun `titles the screen lost clients`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_clients_lost_title.desc(),
            sut.uiState.appBar.title,
        )
    }

    @Test
    fun `shows the period under the title`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(stubMonth.start.toString().desc(), sut.uiState.appBar.subtitle)
    }

    @Test
    fun `shows the employee's name and the period under the title`() = runUnitTest {
        given()
        val fixture = Fixture(employeeArgs())

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_name_and_period.format(
                "Olena Kovalenko",
                stubMonth.start.toString().desc(),
            ),
            sut.uiState.appBar.subtitle,
        )
    }

    @Test
    fun `lists every lost client with their last visit`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(
                AnalyticsRes.strings.analytics_last_visit.format("2026-08-14", 6),
                AnalyticsRes.strings.analytics_last_visit.format("2026-09-02", 3),
            ),
            sut.uiState.clients.items.map { it.details },
        )
        assertFalse(sut.uiState.clients.isInitialLoading)
    }

    @Test
    fun `shows a lost client without a name yet without one`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(listOf("Anna Koval".desc(), null), sut.uiState.clients.items.map { it.name })
    }

    @Test
    fun `opens a lost client`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.clients.items.first().onClick()

        then()
        assertEquals(
            listOf<AnalyticsLostClientsDestinations>(Client(anna.clientId, "Anna Koval")),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `explains an empty list`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.clients.value = emptyList()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.clients.items.isEmpty())
        assertEquals(
            AnalyticsRes.strings.analytics_lost_empty.desc(),
            sut.uiState.clients.emptyState?.label,
        )
    }

    @Test
    fun `refreshes the shown period of the employee on open`() = runUnitTest {
        given()
        val fixture = Fixture(employeeArgs())

        whenn()
        fixture.sut()

        then()
        verifySuspend {
            fixture.getAnalyticsLostClientList.refresh(businessId, employeeId, stubMonth, false)
        }
    }

    @Test
    fun `refreshes a newly picked period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut()
        val november = AnalyticsPeriod.Month(2026, Month.NOVEMBER)

        whenn()
        fixture.selection.value = AnalyticsPeriodSelection(november, stubToday)

        then()
        verifySuspend {
            fixture.getAnalyticsLostClientList.refresh(businessId, null, november, false)
        }
    }

    @Test
    fun `does not refresh again when a new day keeps the shown period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut()

        whenn()
        fixture.selection.value =
            AnalyticsPeriodSelection(stubMonth, stubToday.plus(1, DateTimeUnit.DAY))

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAnalyticsLostClientList.refresh(any(), any(), any(), any())
        }
    }

    @Test
    fun `forces the refresh on pull`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.refresh.onRefresh()

        then()
        verifySuspend {
            fixture.getAnalyticsLostClientList.refresh(businessId, null, stubMonth, true)
        }
        assertFalse(sut.uiState.refresh.isRefreshing)
    }

    @Test
    fun `shows the refresh failed strip beside the cached clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.getAnalyticsLostClientList.refresh(any(), any(), any(), any())
        } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            DesignSystem.strings.error_refresh_failed.desc(),
            sut.uiState.clients.bannerError?.text,
        )
        assertEquals(2, sut.uiState.clients.items.size)
    }

    @Test
    fun `shows access denied in the error strip when the clients are not allowed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.getAnalyticsLostClientList.refresh(any(), any(), any(), any())
        } throws GetAnalyticsLostClientList.Error.AccessDenied()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_error_access_denied.desc(),
            sut.uiState.clients.bannerError?.text,
        )
    }

    @Test
    fun `clears the error strip after a refresh succeeds`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.getAnalyticsLostClientList.refresh(any(), any(), any(), false)
        } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.uiState.refresh.onRefresh()

        then()
        assertNull(sut.uiState.clients.bannerError)
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<AnalyticsLostClientsDestinations>(Back),
            sut.uiState.navigation.navigationDestination,
        )
    }
}
