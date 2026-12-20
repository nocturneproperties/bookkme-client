package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.business.domain.api.business.SetWorkHours
import me.bookk.feature.business.domain.api.business.UpdateBusiness
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import me.bookk.feature.business.domain.impl.stubBusiness
import me.bookk.feature.business.domain.impl.stubDayOff
import me.bookk.feature.business.domain.impl.stubDaySchedule
import me.bookk.feature.business.domain.impl.stubExtraWorkDay
import me.bookk.feature.business.domain.impl.stubWorkingSchedule
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFailsWith

@OptIn(ExperimentalCoroutinesApi::class)
class SetWorkHoursImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class UpdateFailure : Exception()

    private class Fixture {
        val businessDataSource = mock<BusinessDataSource>()
        val updateBusiness = mock<UpdateBusiness>()
        val sut = SetWorkHoursImpl(businessDataSource, updateBusiness)
    }

    private val saturdayOnly: Map<DayOfWeek, DayOfWeekSchedule> = DayOfWeek.entries.associateWith {
        stubDaySchedule(
            dayOfWeek = it,
            workingTime = listOf(WorkHour(LocalTime(10, 0), LocalTime(14, 0))),
            isActive = it == DayOfWeek.SATURDAY,
        )
    }

    private fun business(): Business {
        return stubBusiness(
            schedule = stubWorkingSchedule(
                dayOffs = listOf(stubDayOff()),
                extraWorkDays = listOf(stubExtraWorkDay()),
            ),
        ).copy(
            description = "About",
            address = "Main street 1",
            clientDataRetentionMonths = 60,
        )
    }

    private fun Fixture.stub(business: Business) {
        everySuspend { businessDataSource.getBusinessById(business.id) } returns business
        everySuspend { updateBusiness(any()) } calls { (update: Business.Update) ->
            business.copy(schedule = update.schedule, isScheduleSet = true)
        }
    }

    @Test
    fun `saves the new working days and keeps the rest of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = business()
        fixture.stub(business)

        whenn()
        fixture.sut(business.id, saturdayOnly)

        then()
        verifySuspend {
            fixture.updateBusiness(
                Business.Update(
                    id = business.id,
                    name = business.name,
                    description = business.description,
                    address = business.address,
                    location = business.location,
                    currency = business.currency,
                    socials = business.socials,
                    schedule = business.schedule.copy(days = saturdayOnly),
                    clientDataRetentionMonths = business.clientDataRetentionMonths,
                ),
            )
        }
    }

    @Test
    fun `keeps the days off and extra work days of the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = business()
        fixture.stub(business)

        whenn()
        fixture.sut(business.id, saturdayOnly)

        then()
        verifySuspend {
            fixture.updateBusiness(
                matches {
                    it.schedule.dayOffs == listOf(stubDayOff()) &&
                        it.schedule.extraWorkDays == listOf(stubExtraWorkDay())
                },
            )
        }
    }

    @Test
    fun `sends only the business update`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = business()
        fixture.stub(business)

        whenn()
        fixture.sut(business.id, saturdayOnly)

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.updateBusiness(any()) }
    }

    @Test
    fun `throws ActiveDayWithoutWorkHours when an active day has no hours`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = business()
        fixture.stub(business)
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.ActiveDayWithoutWorkHours()

        whenn()
        val result = runCatching { fixture.sut(business.id, saturdayOnly) }

        then()
        assertFailsWith<SetWorkHours.Error.ActiveDayWithoutWorkHours> { result.getOrThrow() }
    }

    @Test
    fun `throws EmptyWorkHourRange when a range starts and ends at the same time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = business()
        fixture.stub(business)
        everySuspend { fixture.updateBusiness(any()) } throws
            UpdateBusiness.Error.EmptyWorkHourRange()

        whenn()
        val result = runCatching { fixture.sut(business.id, saturdayOnly) }

        then()
        assertFailsWith<SetWorkHours.Error.EmptyWorkHourRange> { result.getOrThrow() }
    }

    @Test
    fun `rethrows other failures of the business update`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = business()
        fixture.stub(business)
        everySuspend { fixture.updateBusiness(any()) } throws UpdateFailure()

        whenn()
        val result = runCatching { fixture.sut(business.id, saturdayOnly) }

        then()
        assertFailsWith<UpdateFailure> { result.getOrThrow() }
    }
}
