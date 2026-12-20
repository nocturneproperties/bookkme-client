package me.bookk.feature.employees.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.api.entity.ExtraWorkDay
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveBusinessScheduleImplTest {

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
        val getBusinesses = mock<GetBusinesses>()
        val sut = ObserveBusinessScheduleImpl(getBusinesses)
    }

    @Test
    fun `tells the stored schedule of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val schedule = WorkingSchedule().copy(
            extraWorkDays = listOf(
                ExtraWorkDay(
                    date = LocalDate(2026, 12, 27),
                    workingTime = listOf(WorkHour(LocalTime(10, 0), LocalTime(16, 0))),
                ),
            ),
        )
        val business = stubBusiness(schedule = schedule)
        every { fixture.getBusinesses.flow(setOf(business.id)) } returns flowOf(listOf(business))

        whenn()
        val result = fixture.sut(business.id).first()

        then()
        assertEquals(schedule, result)
    }

    @Test
    fun `has no schedule while the business is not stored`() = runUnitTest {
        given()
        val fixture = Fixture()
        val businessId = Uuid.random()
        every { fixture.getBusinesses.flow(setOf(businessId)) } returns flowOf(emptyList())

        whenn()
        val result = fixture.sut(businessId).first()

        then()
        assertNull(result)
    }
}
