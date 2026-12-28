package me.bookk.feature.dashboard.presentation.screen.clientbusinesses

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import me.bookk.android.feature.dashboard.resources.DashboardRes
import me.bookk.core.config.ClientAppUrl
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
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.feature.appointments.domain.api.GetSavedBusinesses
import me.bookk.feature.appointments.domain.api.entity.SavedBusiness
import me.bookk.feature.dashboard.presentation.FakeClientDashboardStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ClientBusinessesViewModelTest {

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
        val businesses = MutableStateFlow<List<SavedBusiness>>(emptyList())
        val getSavedBusinesses = mock<GetSavedBusinesses> {
            every { flow() } returns businesses
            everySuspend { refresh() } returns emptyList()
        }
        val errorMapper = FakeErrorMapper()

        fun sut() = ClientBusinessesViewModel(
            getSavedBusinesses = getSavedBusinesses,
            clientAppUrl = ClientAppUrl("https://app.bookkme.test"),
            stateFactory = FakeClientDashboardStateFactory(),
            dateLocalizer = FakeDateLocalizer(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    private fun business(name: String, lastVisitAt: Instant? = null, logoPath: String? = null) =
        SavedBusiness(
            id = Uuid.random(),
            name = name,
            isEnabled = true,
            savedAt = Instant.fromEpochMilliseconds(0),
            lastVisitAt = lastVisitAt,
            logoPath = logoPath,
        )

    @Test
    fun `lists every saved business in the saved order`() = runUnitTest {
        given()
        val fixture = Fixture()
        val names = listOf("Lumen", "Form", "Dental", "Barber", "Lina", "Calm")
        fixture.businesses.value = names.map { business(it) }

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(names, sut.uiState.businesses.items.map { it.name })
    }

    @Test
    fun `renders a business with its initials, logo and last visit`() = runUnitTest {
        given()
        val fixture = Fixture()
        val lastVisitAt = LocalDate(2026, 11, 12).atStartOfDayIn(TimeZone.currentSystemDefault())
        fixture.businesses.value =
            listOf(business("Studio Lumen", lastVisitAt, logoPath = "/logo?version=v1"))

        whenn()
        val sut = fixture.sut()

        then()
        val item = sut.uiState.businesses.items.single()
        assertEquals("SL", item.initials)
        assertEquals("https://app.bookkme.test/logo?version=v1", item.logoUrl)
        assertEquals(
            DashboardRes.strings.dashboard_client_home_last_visit.format("2026-11-12"),
            item.subtitle,
        )
    }

    @Test
    fun `opens the services of a tapped business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = business("Studio Lumen")
        fixture.businesses.value = listOf(business)
        val sut = fixture.sut()

        whenn()
        sut.uiState.businesses.items.single().onClick()

        then()
        assertEquals(
            listOf<ClientBusinessesDestinations>(
                ClientBusinessesDestinations.Services(business.id),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `goes back from the app bar`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<ClientBusinessesDestinations>(ClientBusinessesDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `refreshes the businesses once on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.getSavedBusinesses.refresh() }
    }

    @Test
    fun `keeps loading while nothing is cached and the refresh runs`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getSavedBusinesses.refresh() } calls { awaitCancellation() }

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.businesses.isInitialLoading)
    }

    @Test
    fun `says there is nothing to book yet once the list loads empty`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.businesses.isInitialLoading)
        assertEquals(
            DashboardRes.strings.dashboard_client_home_empty_title.desc(),
            sut.uiState.businesses.emptyState?.label,
        )
    }

    @Test
    fun `keeps cached businesses and shows a banner when the refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.businesses.value = listOf(business("Studio Lumen"))
        everySuspend { fixture.getSavedBusinesses.refresh() } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(1, sut.uiState.businesses.items.size)
        assertNotNull(sut.uiState.businesses.bannerError)
    }

    @Test
    fun `shows the businesses flow failure as a notification`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getSavedBusinesses.flow() } returns failOnceThenSuspend()

        whenn()
        val sut = fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        sut.uiState.notifications.assertSingle<PresentationNotification>()
    }
}
