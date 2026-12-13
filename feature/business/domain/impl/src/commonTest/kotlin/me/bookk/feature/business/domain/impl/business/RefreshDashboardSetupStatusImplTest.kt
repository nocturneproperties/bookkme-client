package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.link.GetBusinessLink
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.business.domain.impl.stubNotificationSettings
import me.bookk.feature.services.domain.api.service.GetServices
import me.bookk.feature.settings.domain.api.GetNotificationSettings
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class RefreshDashboardSetupStatusImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class RefreshFailure : Exception()

    private class Fixture {
        val isAppointmentsPluginEnabled = mock<IsAppointmentsPluginEnabled> {
            everySuspend { refresh(any()) } returns true
        }
        val getServices = mock<GetServices> {
            everySuspend { refresh(any()) } returns emptyList()
        }
        val getNotificationSettings = mock<GetNotificationSettings> {
            everySuspend { refresh() } returns stubNotificationSettings()
        }
        val getBusinessLink = mock<GetBusinessLink> {
            everySuspend { refresh(any()) } returns Unit
        }
        val sut =
            RefreshDashboardSetupStatusImpl(
                isAppointmentsPluginEnabled,
                getServices,
                getNotificationSettings,
                getBusinessLink,
            )
    }

    @Test
    fun `refreshes every setup step of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val businessId = Uuid.random()

        whenn()
        fixture.sut(businessId)

        then()
        verifySuspend {
            fixture.isAppointmentsPluginEnabled.refresh(businessId)
            fixture.getServices.refresh(businessId)
            fixture.getNotificationSettings.refresh()
            fixture.getBusinessLink.refresh(businessId)
        }
    }

    @Test
    fun `still refreshes the remaining steps when plugin refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val businessId = Uuid.random()
        everySuspend { fixture.isAppointmentsPluginEnabled.refresh(any()) } throws RefreshFailure()

        whenn()
        runCatching { fixture.sut(businessId) }

        then()
        verifySuspend {
            fixture.getServices.refresh(businessId)
            fixture.getNotificationSettings.refresh()
            fixture.getBusinessLink.refresh(businessId)
        }
    }

    @Test
    fun `rethrows the refresh failure after refreshing the rest`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getServices.refresh(any()) } throws RefreshFailure()

        whenn()
        val result = runCatching { fixture.sut(Uuid.random()) }

        then()
        assertFailsWith<RefreshFailure> { result.getOrThrow() }
    }

    @Test
    fun `rethrows the notification settings refresh failure`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getNotificationSettings.refresh() } throws RefreshFailure()

        whenn()
        val result = runCatching { fixture.sut(Uuid.random()) }

        then()
        assertFailsWith<RefreshFailure> { result.getOrThrow() }
    }

    @Test
    fun `rethrows the booking link refresh failure`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getBusinessLink.refresh(any()) } throws RefreshFailure()

        whenn()
        val result = runCatching { fixture.sut(Uuid.random()) }

        then()
        assertFailsWith<RefreshFailure> { result.getOrThrow() }
    }

    @Test
    fun `starts every refresh without waiting for the others to finish`() = runUnitTest {
        given()
        val fixture = Fixture()
        val businessId = Uuid.random()
        val pluginResponse = CompletableDeferred<Boolean>()
        everySuspend { fixture.isAppointmentsPluginEnabled.refresh(any()) } calls
            { pluginResponse.await() }

        whenn()
        val refresh = backgroundScope.launch(testDispatcher) { fixture.sut(businessId) }

        then()
        verifySuspend {
            fixture.getServices.refresh(businessId)
            fixture.getNotificationSettings.refresh()
            fixture.getBusinessLink.refresh(businessId)
        }
        refresh.cancel()
    }
}
