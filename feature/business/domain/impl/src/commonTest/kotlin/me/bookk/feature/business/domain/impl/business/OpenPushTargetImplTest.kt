package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import library.notifications.api.PendingPushTarget
import library.notifications.api.PushTarget
import library.notifications.api.PushTargetConsumer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.OpenPushTarget
import me.bookk.feature.business.domain.api.business.SwitchDashboardBusiness
import me.bookk.feature.business.domain.api.entity.UserBusinessInfo
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import me.bookk.feature.business.domain.impl.stubBusiness
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class OpenPushTargetImplTest {

    private class Fixture(
        dashboardId: Uuid?,
        businessIds: List<Uuid>,
    ) {
        val dataSource = mock<BusinessDataSource> {
            every { observeUserBusinessInfoInDb() } returns flowOf(
                UserBusinessInfo(
                    dashboardId = dashboardId,
                    businesses = businessIds.map { stubBusiness(id = it) },
                ),
            )
        }
        val switchDashboardBusiness = mock<SwitchDashboardBusiness> {
            everySuspend { invoke(any()) } returns Unit
        }
        val pendingTarget = PendingPushTarget()
        val sut = OpenPushTargetImpl(dataSource, switchDashboardBusiness, pendingTarget)
    }

    private val dashboardId = Uuid.random()
    private val otherId = Uuid.random()

    @Test
    fun `clears target once it is opened`() = runUnitTest {
        given()
        val fixture = Fixture(dashboardId, listOf(dashboardId))
        val target = PushTarget.AppointmentRequests(dashboardId)
        fixture.pendingTarget.open(target)

        whenn()
        fixture.sut(target)

        then()
        assertNull(fixture.pendingTarget.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `switches dashboard to business of target`() = runUnitTest {
        given()
        val fixture = Fixture(dashboardId, listOf(dashboardId, otherId))

        whenn()
        fixture.sut(PushTarget.AppointmentRequests(otherId))

        then()
        verifySuspend { fixture.switchDashboardBusiness(otherId) }
    }

    @Test
    fun `keeps dashboard business when target belongs to it`() = runUnitTest {
        given()
        val fixture = Fixture(dashboardId, listOf(dashboardId, otherId))

        whenn()
        fixture.sut(PushTarget.Appointment(dashboardId, Uuid.random()))

        then()
        verifySuspend(VerifyMode.not) { fixture.switchDashboardBusiness(any()) }
    }

    @Test
    fun `throws business unavailable when user no longer has business of target`() = runUnitTest {
        given()
        val fixture = Fixture(dashboardId, listOf(dashboardId))

        whenn()
        val result = runCatching { fixture.sut(PushTarget.Employee(otherId, Uuid.random())) }

        then()
        assertFailsWith<OpenPushTarget.Error.BusinessUnavailable> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.switchDashboardBusiness(any()) }
    }

    @Test
    fun `clears target of business user no longer has`() = runUnitTest {
        given()
        val fixture = Fixture(dashboardId, listOf(dashboardId))
        val target = PushTarget.BusinessDataExport(otherId)
        fixture.pendingTarget.open(target)

        whenn()
        runCatching { fixture.sut(target) }

        then()
        assertNull(fixture.pendingTarget.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `opens target without business on any dashboard business`() = runUnitTest {
        given()
        val fixture = Fixture(dashboardId = null, businessIds = emptyList())

        whenn()
        fixture.sut(PushTarget.PersonalDataExport)

        then()
        verifySuspend(VerifyMode.not) { fixture.switchDashboardBusiness(any()) }
    }

    @Test
    fun `switches dashboard to business of a day summary`() = runUnitTest {
        given()
        val fixture = Fixture(dashboardId, listOf(dashboardId, otherId))

        whenn()
        fixture.sut(PushTarget.AppointmentDay(otherId, LocalDate(2026, 12, 8)))

        then()
        verifySuspend { fixture.switchDashboardBusiness(otherId) }
    }

    @Test
    fun `leaves a day summary for the schedule once the dashboard opened it`() = runUnitTest {
        given()
        val fixture = Fixture(dashboardId, listOf(dashboardId))
        val target = PushTarget.AppointmentDay(dashboardId, LocalDate(2026, 12, 8))
        fixture.pendingTarget.open(target)

        whenn()
        fixture.sut(target)

        then()
        assertNull(fixture.pendingTarget.observe(PushTargetConsumer.DASHBOARD).first())
        assertEquals(target, fixture.pendingTarget.observe(PushTargetConsumer.SCHEDULE).first())
    }

    @Test
    fun `clears a day summary of business user no longer has`() = runUnitTest {
        given()
        val fixture = Fixture(dashboardId, listOf(dashboardId))
        val target = PushTarget.AppointmentDay(otherId, LocalDate(2026, 12, 8))
        fixture.pendingTarget.open(target)

        whenn()
        runCatching { fixture.sut(target) }

        then()
        assertNull(fixture.pendingTarget.observe(PushTargetConsumer.SCHEDULE).first())
    }

    @Test
    fun `clears a day summary when switching to its business fails`() = runUnitTest {
        given()
        val fixture = Fixture(dashboardId, listOf(dashboardId, otherId))
        everySuspend { fixture.switchDashboardBusiness(any()) } throws IllegalStateException()
        val target = PushTarget.AppointmentDay(otherId, LocalDate(2026, 12, 8))
        fixture.pendingTarget.open(target)

        whenn()
        val result = runCatching { fixture.sut(target) }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
        assertNull(fixture.pendingTarget.observe(PushTargetConsumer.SCHEDULE).first())
    }
}
