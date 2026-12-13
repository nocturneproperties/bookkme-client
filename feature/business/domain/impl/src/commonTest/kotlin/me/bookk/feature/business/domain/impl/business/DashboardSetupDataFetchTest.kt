package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.business.RefreshBusinessInfo
import me.bookk.feature.business.domain.api.business.RefreshDashboardSetupStatus
import me.bookk.feature.business.domain.impl.stubBusiness
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardSetupDataFetchTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture {
        val refreshBusinessInfo = mock<RefreshBusinessInfo> {
            everySuspend { invoke(any()) } returns Unit
        }
        val observeDashboardBusinessChanges = mock<ObserveDashboardBusinessChanges>()
        val refreshDashboardSetupStatus = mock<RefreshDashboardSetupStatus> {
            everySuspend { invoke(any()) } returns Unit
        }
        val sut = DashboardSetupDataFetch(
            refreshBusinessInfo,
            observeDashboardBusinessChanges,
            refreshDashboardSetupStatus,
        )
    }

    @Test
    fun `adopts the server's dashboard business when the fetch follows a sign-in`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.observeDashboardBusinessChanges() } returns flowOf(null)

        whenn()
        fixture.sut.doOnDataFetch(isSignIn = true)

        then()
        verifySuspend { fixture.refreshBusinessInfo(applyDashboardIdFromRemote = true) }
    }

    @Test
    fun `keeps the local dashboard business when the fetch follows an app start`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.observeDashboardBusinessChanges() } returns flowOf(null)

        whenn()
        fixture.sut.doOnDataFetch(isSignIn = false)

        then()
        verifySuspend { fixture.refreshBusinessInfo(applyDashboardIdFromRemote = false) }
    }

    @Test
    fun `refreshes the setup data of the dashboard business after the businesses`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        every { fixture.observeDashboardBusinessChanges() } returns flowOf(business)

        whenn()
        fixture.sut.doOnDataFetch(isSignIn = true)

        then()
        verifySuspend(VerifyMode.order) {
            fixture.refreshBusinessInfo(applyDashboardIdFromRemote = true)
            fixture.refreshDashboardSetupStatus(business.id)
        }
    }

    @Test
    fun `refreshes no setup data without a dashboard business`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.observeDashboardBusinessChanges() } returns flowOf(null)

        whenn()
        fixture.sut.doOnDataFetch(isSignIn = true)

        then()
        verifySuspend(VerifyMode.not) { fixture.refreshDashboardSetupStatus(any()) }
    }

    @Test
    fun `refreshes no setup data when the businesses cannot be refreshed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.refreshBusinessInfo(any()) } throws IllegalStateException()
        every { fixture.observeDashboardBusinessChanges() } returns flowOf(stubBusiness())

        whenn()
        assertFailsWith<IllegalStateException> { fixture.sut.doOnDataFetch(isSignIn = true) }

        then()
        verifySuspend(VerifyMode.not) { fixture.refreshDashboardSetupStatus(any()) }
    }
}
