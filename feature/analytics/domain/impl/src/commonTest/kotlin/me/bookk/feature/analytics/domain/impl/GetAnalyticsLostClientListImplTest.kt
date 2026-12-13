package me.bookk.feature.analytics.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.analytics.domain.api.GetAnalyticsClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClientList
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsViewer
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsQuery
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsViewer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.uuid.Uuid

class GetAnalyticsLostClientListImplTest {

    private val today = LocalDate(2026, 12, 10)
    private val december = AnalyticsPeriod.Month(2026, Month.DECEMBER)
    private val november = AnalyticsPeriod.Month(2026, Month.NOVEMBER)
    private val employeeScope = AnalyticsScope.Employee(stubEmployeeId)
    private val owner = AnalyticsViewer(AnalyticsScope.Business, isOwner = true)
    private val employee = AnalyticsViewer(employeeScope, isOwner = false)
    private val anna = AnalyticsLostClient(Uuid.random(), "Anna Koval", LocalDate(2026, 8, 14), 6)
    private val boris = AnalyticsLostClient(Uuid.random(), null, LocalDate(2026, 9, 2), 3)

    private inner class Fixture {
        val selection = MutableStateFlow(AnalyticsPeriodSelection(december, today))
        val observeAnalyticsPeriod = mock<ObserveAnalyticsPeriod> {
            every { flow(stubBusinessId) } returns selection
        }
        val getAnalyticsViewer = mock<GetAnalyticsViewer> {
            everySuspend { invoke(stubBusinessId) } returns owner
        }
        val getAnalyticsClients = mock<GetAnalyticsClients> {
            everySuspend { refresh(any(), any()) } returns Unit
        }
        val getAnalyticsLostClients = mock<GetAnalyticsLostClients> {
            every { flow(any()) } returns MutableStateFlow(emptyList())
            everySuspend { refresh(any()) } returns Unit
        }
        val sut = GetAnalyticsLostClientListImpl(
            observeAnalyticsPeriod = observeAnalyticsPeriod,
            getAnalyticsViewer = getAnalyticsViewer,
            getAnalyticsClients = getAnalyticsClients,
            getAnalyticsLostClients = getAnalyticsLostClients,
        )

        fun lostClients(query: AnalyticsClientsQuery, clients: List<AnalyticsLostClient>) {
            every { getAnalyticsLostClients.flow(query) } returns MutableStateFlow(clients)
        }
    }

    @Test
    fun `emits every lost client of the business in the shown period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.lostClients(
            AnalyticsClientsQuery(stubBusinessId, december, AnalyticsScope.Business),
            listOf(anna, boris),
        )

        whenn()
        val result = fixture.sut.flow(stubBusinessId, employeeId = null).first()

        then()
        assertEquals(listOf(anna, boris), result)
    }

    @Test
    fun `emits the lost clients of the employee that was opened`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.lostClients(
            AnalyticsClientsQuery(stubBusinessId, december, employeeScope),
            listOf(anna),
        )

        whenn()
        val result = fixture.sut.flow(stubBusinessId, stubEmployeeId).first()

        then()
        assertEquals(listOf(anna), result)
    }

    @Test
    fun `emits the viewer's own lost clients when an employee opens the list`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsViewer(stubBusinessId) } returns employee
        fixture.lostClients(
            AnalyticsClientsQuery(stubBusinessId, december, employeeScope),
            listOf(boris),
        )

        whenn()
        val result = fixture.sut.flow(stubBusinessId, employeeId = null).first()

        then()
        assertEquals(listOf(boris), result)
    }

    @Test
    fun `emits the lost clients of a newly picked period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.lostClients(
            AnalyticsClientsQuery(stubBusinessId, december, AnalyticsScope.Business),
            listOf(anna),
        )
        fixture.lostClients(
            AnalyticsClientsQuery(stubBusinessId, november, AnalyticsScope.Business),
            listOf(boris),
        )
        val emissions = mutableListOf<List<AnalyticsLostClient>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            fixture.sut.flow(stubBusinessId, employeeId = null).toList(emissions)
        }

        whenn()
        fixture.selection.value = AnalyticsPeriodSelection(november, today)

        then()
        assertEquals(listOf(listOf(anna), listOf(boris)), emissions)
    }

    @Test
    fun `syncs the visits before naming the lost clients`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(stubBusinessId, employeeId = null, december, force = true)

        then()
        verifySuspend(VerifyMode.order) {
            fixture.getAnalyticsClients.refresh(stubBusinessId, true)
            fixture.getAnalyticsLostClients.refresh(
                AnalyticsClientsQuery(stubBusinessId, december, AnalyticsScope.Business),
            )
        }
    }

    @Test
    fun `names the lost clients of the employee that was opened`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.refresh(stubBusinessId, stubEmployeeId, november, force = false)

        then()
        verifySuspend {
            fixture.getAnalyticsLostClients.refresh(
                AnalyticsClientsQuery(stubBusinessId, november, employeeScope),
            )
        }
    }

    @Test
    fun `throws access denied when the visits are not allowed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsClients.refresh(any(), any()) } throws
            GetAnalyticsClients.Error.AccessDenied()

        whenn()
        val result = runCatching {
            fixture.sut.refresh(stubBusinessId, employeeId = null, december, force = false)
        }

        then()
        assertFailsWith<GetAnalyticsLostClientList.Error.AccessDenied> { result.getOrThrow() }
    }

    @Test
    fun `does not name the lost clients when the visits fail to sync`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAnalyticsClients.refresh(any(), any()) } throws
            IllegalStateException("offline")

        whenn()
        val result = runCatching {
            fixture.sut.refresh(stubBusinessId, employeeId = null, december, force = false)
        }

        then()
        assertFailsWith<IllegalStateException> { result.getOrThrow() }
        verifySuspend(VerifyMode.not) { fixture.getAnalyticsLostClients.refresh(any()) }
    }
}
