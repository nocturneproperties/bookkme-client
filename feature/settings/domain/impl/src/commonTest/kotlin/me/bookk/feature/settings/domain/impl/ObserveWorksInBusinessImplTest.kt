package me.bookk.feature.settings.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.TimeZone
import library.money.api.Currency
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessPermissions
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class ObserveWorksInBusinessImplTest {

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
        val observeUserBusinessesChanges = mock<ObserveUserBusinessesChanges>()
        val sut = ObserveWorksInBusinessImpl(observeUserBusinessesChanges)

        fun stubBusinesses(vararg businesses: Business) {
            every { observeUserBusinessesChanges() } returns flowOf(businesses.toList())
        }
    }

    @Test
    fun `emits true when the user is an employee of a business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubBusinesses(stubBusiness(employeeId = null), stubBusiness(Uuid.random()))

        whenn()
        val result = fixture.sut().first()

        then()
        assertTrue(result)
    }

    @Test
    fun `emits false when the user has no business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubBusinesses()

        whenn()
        val result = fixture.sut().first()

        then()
        assertFalse(result)
    }

    @Test
    fun `emits false when the user is no employee of the stored businesses`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubBusinesses(stubBusiness(employeeId = null))

        whenn()
        val result = fixture.sut().first()

        then()
        assertFalse(result)
    }

    @Test
    fun `emits again only when the answer changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.observeUserBusinessesChanges() } returns flowOf(
            listOf(stubBusiness(Uuid.random())),
            listOf(stubBusiness(Uuid.random()), stubBusiness(Uuid.random())),
            emptyList(),
        )

        whenn()
        val emitted = fixture.sut().toList()

        then()
        assertEquals(listOf(true, false), emitted)
    }
}

private fun stubBusiness(employeeId: Uuid?) = Business(
    id = Uuid.random(),
    name = "Test Business",
    description = "",
    address = "",
    location = null,
    currency = Currency("USD"),
    timeZone = TimeZone.UTC,
    socials = emptyMap(),
    schedule = WorkingSchedule(),
    permissions = BusinessPermissions(
        business = ResourcePermission(),
        employees = ResourcePermission(),
        clients = ResourcePermission(),
        services = ResourcePermission(),
        appointments = ResourcePermission(),
    ),
    employeeId = employeeId,
)
