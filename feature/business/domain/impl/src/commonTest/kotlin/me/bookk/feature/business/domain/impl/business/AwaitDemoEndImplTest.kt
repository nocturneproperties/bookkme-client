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
import me.bookk.feature.business.domain.impl.stubBusiness
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AwaitDemoEndImplTest {

    private class Fixture {
        val dashboardBusiness = MutableStateFlow<Business?>(stubBusiness(isDemo = true))
        val refreshBusinessInfo = mock<RefreshBusinessInfo> {
            everySuspend { invoke(any()) } returns Unit
        }
        val observeDashboardBusinessChanges = mock<ObserveDashboardBusinessChanges> {
            every { invoke() } returns dashboardBusiness
        }
        val sut = AwaitDemoEndImpl(refreshBusinessInfo, observeDashboardBusinessChanges)

        fun stubRefresh(onAttempt: (Int) -> Unit) {
            var attempt = 0
            everySuspend { refreshBusinessInfo(any()) } calls {
                attempt++
                onAttempt(attempt)
            }
        }
    }

    @Test
    fun `refreshes until the business is no longer a demo`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefresh { attempt ->
            if (attempt == 3) fixture.dashboardBusiness.value = stubBusiness(isDemo = false)
        }

        whenn()
        fixture.sut()

        then()
        assertEquals(2_000, currentTime)
        verifySuspend(VerifyMode.exactly(3)) { fixture.refreshBusinessInfo(any()) }
    }

    @Test
    fun `returns after one refresh when there is no business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.dashboardBusiness.value = null

        whenn()
        fixture.sut()

        then()
        assertEquals(0, currentTime)
        verifySuspend(VerifyMode.exactly(1)) { fixture.refreshBusinessInfo(any()) }
    }

    @Test
    fun `tries again after a refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubRefresh { attempt ->
            if (attempt == 1) throw IllegalStateException()
            fixture.dashboardBusiness.value = stubBusiness(isDemo = false)
        }

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.exactly(2)) { fixture.refreshBusinessInfo(any()) }
    }

    @Test
    fun `gives up without an error when the business stays a demo`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.refreshBusinessInfo(any()) } throws IllegalStateException()

        whenn()
        fixture.sut()

        then()
        assertEquals(10_000, currentTime)
    }

    @Test
    fun `gives up when a refresh hangs`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.refreshBusinessInfo(any()) } calls { awaitCancellation() }

        whenn()
        fixture.sut()

        then()
        assertEquals(10_000, currentTime)
    }
}
