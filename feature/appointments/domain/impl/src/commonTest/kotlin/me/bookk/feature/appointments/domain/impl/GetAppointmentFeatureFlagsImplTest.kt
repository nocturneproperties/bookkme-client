package me.bookk.feature.appointments.domain.impl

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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.appointments.domain.api.entity.AppointmentFeatureFlag
import me.bookk.feature.appointments.domain.datasource.AppointmentFeatureFlagDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class GetAppointmentFeatureFlagsImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val enabled = setOf(AppointmentFeatureFlag.BOOKING_SUBSCRIPTION)

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture {
        val dataSource = mock<AppointmentFeatureFlagDataSource> {
            everySuspend { saveEnabledFlags(any()) } returns Unit
        }
        val sut = GetAppointmentFeatureFlagsImpl(dataSource)
    }

    @Test
    fun `emits the stored flags`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.dataSource.observeStoredEnabledFlags() } returns flowOf(enabled)

        whenn()
        val flags = fixture.sut.flow().first()

        then()
        assertEquals(enabled, flags)
    }

    @Test
    fun `stores and returns the flags the server has on`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getEnabledFlags() } returns enabled

        whenn()
        val flags = fixture.sut.refresh()

        then()
        assertEquals(enabled, flags)
        verifySuspend { fixture.dataSource.saveEnabledFlags(enabled) }
    }

    @Test
    fun `keeps the stored flags when the refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getEnabledFlags() } throws
            IllegalStateException("offline")

        whenn()
        val result = runCatching { fixture.sut.refresh() }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveEnabledFlags(any()) }
    }

    @Test
    fun `refreshes the flags with the public data`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.getEnabledFlags() } returns enabled

        whenn()
        fixture.sut.doOnPublicDataFetch()

        then()
        verifySuspend { fixture.dataSource.saveEnabledFlags(enabled) }
    }
}
