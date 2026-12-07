package me.bookk.feature.appointments.domain.impl.push

import kotlinx.datetime.LocalDate
import library.notifications.api.PushTarget
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class AppointmentDaySummaryPushHandlerTest {

    private class Fixture {
        val sut = AppointmentDaySummaryPushHandler()
    }

    private val businessId = Uuid.random()

    @Test
    fun `opens day summary pushes`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val types = fixture.sut.types

        then()
        assertEquals(setOf("appointment.employee_day_summary"), types)
    }

    @Test
    fun `opens the day of the summary in its business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(
            mapOf("businessId" to businessId.toString(), "date" to "2026-12-08"),
        )

        then()
        assertEquals(
            PushTarget.AppointmentDay(businessId = businessId, date = LocalDate(2026, 12, 8)),
            target,
        )
    }

    @Test
    fun `opens nothing without a date`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(mapOf("businessId" to businessId.toString()))

        then()
        assertNull(target)
    }

    @Test
    fun `opens nothing with a malformed date`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(
            mapOf("businessId" to businessId.toString(), "date" to "08.12.2026"),
        )

        then()
        assertNull(target)
    }

    @Test
    fun `opens nothing without business id`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val target = fixture.sut.target(mapOf("date" to "2026-12-08"))

        then()
        assertNull(target)
    }
}
