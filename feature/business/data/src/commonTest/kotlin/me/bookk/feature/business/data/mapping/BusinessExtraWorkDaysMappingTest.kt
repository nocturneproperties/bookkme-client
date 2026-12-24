package me.bookk.feature.business.data.mapping

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import library.money.api.Currency
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.relation.BusinessLocal
import me.bookk.feature.business.data.remote.model.ScheduleRemote
import me.bookk.feature.business.data.remote.model.toRemote
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessPermissions
import me.bookk.feature.business.domain.api.entity.ExtraWorkDay
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.uuid.Uuid

class BusinessExtraWorkDaysMappingTest {
    private val sunday = ExtraWorkDay(
        date = LocalDate(2026, 12, 27),
        workingTime = listOf(
            WorkHour(LocalTime(10, 0), LocalTime(12, 0)),
            WorkHour(LocalTime(13, 0), LocalTime(16, 0)),
        ),
    )
    private val saturday = ExtraWorkDay(
        date = LocalDate(2026, 12, 19),
        workingTime = listOf(WorkHour(LocalTime(9, 0), LocalTime(14, 0))),
    )

    private fun business(extraWorkDays: List<ExtraWorkDay>): Business {
        val permissions = ResourcePermission(false, false, false)
        return Business(
            id = Uuid.parse("00000000-0000-0000-0000-000000000001"),
            name = "Business",
            description = "",
            address = "",
            location = null,
            currency = Currency("USD"),
            timeZone = TimeZone.UTC,
            socials = emptyMap(),
            schedule = WorkingSchedule(emptyMap(), emptyList(), extraWorkDays),
            permissions = BusinessPermissions(
                permissions,
                permissions,
                permissions,
                permissions,
                permissions,
            ),
        )
    }

    private fun Business.restoredFromDatabase(): Business {
        return BusinessLocal(
            entity = toLocal(),
            daySchedules = toDayScheduleEntities(),
            workHours = toWorkHourEntities(),
            dayOffs = toDayOffEntities(),
            extraWorkDays = toExtraWorkDayEntities(),
        ).toDomain()
    }

    @Test
    fun `cached business keeps its extra work days with their hours`() = runUnitTest {
        given()
        val business = business(listOf(saturday, sunday))

        whenn()
        val restored = business.restoredFromDatabase()

        then()
        assertEquals(listOf(saturday, sunday), restored.schedule.extraWorkDays)
    }

    @Test
    fun `cached extra work days come back ordered by date`() = runUnitTest {
        given()
        val business = business(listOf(sunday, saturday))

        whenn()
        val restored = business.restoredFromDatabase()

        then()
        assertEquals(listOf(saturday, sunday), restored.schedule.extraWorkDays)
    }

    @Test
    fun `cached business without extra work days has none`() = runUnitTest {
        given()
        val business = business(emptyList())

        whenn()
        val restored = business.restoredFromDatabase()

        then()
        assertEquals(emptyList(), restored.schedule.extraWorkDays)
    }

    @Test
    fun `sends and reads back the extra work days of the schedule`() = runUnitTest {
        given()
        val schedule = business(listOf(saturday, sunday)).schedule
        val bytes = dataSerializer.encodeToByteArray(
            ScheduleRemote.serializer(),
            schedule.toRemote(),
        )

        whenn()
        val restored = dataSerializer.decodeFromByteArray(ScheduleRemote.serializer(), bytes)

        then()
        assertEquals(listOf(saturday, sunday), restored.toDomain().extraWorkDays)
    }
}
