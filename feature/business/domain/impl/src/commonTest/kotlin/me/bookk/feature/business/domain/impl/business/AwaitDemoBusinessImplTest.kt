package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.currentTime
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.business.RefreshBusinessInfo
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.business.domain.impl.stubBusiness
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AwaitDemoBusinessImplTest {

    private class Fixture {
        val dashboardBusiness = MutableStateFlow<Business?>(null)
        val isPluginEnabled = MutableStateFlow<Boolean?>(null)
        val refreshBusinessInfo = mock<RefreshBusinessInfo> {
            everySuspend { invoke(any()) } returns Unit
        }
        val observeDashboardBusinessChanges = mock<ObserveDashboardBusinessChanges> {
            every { invoke() } returns dashboardBusiness
        }
        val isAppointmentsPluginEnabled = mock<IsAppointmentsPluginEnabled> {
            every { flow(any()) } returns isPluginEnabled
        }
        val sut = AwaitDemoBusinessImpl(
            refreshBusinessInfo,
            observeDashboardBusinessChanges,
            isAppointmentsPluginEnabled,
        )

        fun stubArrival(onAttempt: (Int) -> Unit) {
            var attempt = 0
            everySuspend { refreshBusinessInfo(any()) } calls {
                attempt++
                onAttempt(attempt)
            }
        }
    }

    private val demoBusiness = stubBusiness(isDemo = true)

    @Test
    fun `returns at once when the sample business is already complete`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dashboardBusiness.value = demoBusiness
        fixture.isPluginEnabled.value = true

        whenn()
        fixture.sut(hasSampleData = true)

        then()
        assertEquals(0, currentTime)
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.refreshBusinessInfo(applyDashboardIdFromRemote = true)
        }
    }

    @Test
    fun `keeps refreshing until the sample business arrives`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubArrival { attempt ->
            if (attempt == 3) {
                fixture.dashboardBusiness.value = demoBusiness
                fixture.isPluginEnabled.value = true
            }
        }

        whenn()
        fixture.sut(hasSampleData = true)

        then()
        assertEquals(2_000, currentTime)
        verifySuspend(VerifyMode.exactly(3)) {
            fixture.refreshBusinessInfo(applyDashboardIdFromRemote = true)
        }
    }

    @Test
    fun `keeps refreshing until the appointments of the sample business are enabled`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.stubArrival { attempt ->
                fixture.dashboardBusiness.value = demoBusiness
                fixture.isPluginEnabled.value = attempt == 2
            }

            whenn()
            fixture.sut(hasSampleData = true)

            then()
            verifySuspend(VerifyMode.exactly(2)) { fixture.refreshBusinessInfo(any()) }
        }

    @Test
    fun `tries again after a refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubArrival { attempt ->
            if (attempt == 1) throw IllegalStateException()
            fixture.dashboardBusiness.value = demoBusiness
            fixture.isPluginEnabled.value = true
        }

        whenn()
        fixture.sut(hasSampleData = true)

        then()
        verifySuspend(VerifyMode.exactly(2)) { fixture.refreshBusinessInfo(any()) }
    }

    @Test
    fun `gives up without an error when the sample business does not arrive in time`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.refreshBusinessInfo(any()) } throws IllegalStateException()

            whenn()
            fixture.sut(hasSampleData = true)

            then()
            assertEquals(10_000, currentTime)
        }

    @Test
    fun `gives up when a refresh hangs`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.refreshBusinessInfo(any()) } calls { awaitCancellation() }

        whenn()
        fixture.sut(hasSampleData = true)

        then()
        assertEquals(10_000, currentTime)
    }

    @Test
    fun `does not wait for the appointments of a business without sample data`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dashboardBusiness.value = demoBusiness
        fixture.isPluginEnabled.value = false

        whenn()
        fixture.sut(hasSampleData = false)

        then()
        assertEquals(0, currentTime)
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.refreshBusinessInfo(applyDashboardIdFromRemote = true)
        }
    }

    @Test
    fun `keeps refreshing until a business without sample data exists`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubArrival { attempt ->
            if (attempt == 2) fixture.dashboardBusiness.value = demoBusiness
        }

        whenn()
        fixture.sut(hasSampleData = false)

        then()
        assertEquals(1_000, currentTime)
        verifySuspend(VerifyMode.exactly(2)) { fixture.refreshBusinessInfo(any()) }
    }
}
