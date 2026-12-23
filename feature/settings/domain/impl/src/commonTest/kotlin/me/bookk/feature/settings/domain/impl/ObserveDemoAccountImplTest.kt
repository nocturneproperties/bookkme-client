package me.bookk.feature.settings.domain.impl

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.ObserveDemo
import me.bookk.feature.authorization.domain.entity.Demo
import me.bookk.feature.settings.domain.api.entity.DemoAccount
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class ObserveDemoAccountImplTest {

    private class Fixture(
        demo: Demo?,
    ) {
        val observeDemo = mock<ObserveDemo> { every { invoke() } returns flowOf(demo) }
        val sut = ObserveDemoAccountImpl(observeDemo)
    }

    private val endsAt = Instant.parse("2026-12-31T10:00:00Z")
    private val erasedAt = Instant.parse("2027-01-07T10:00:00Z")

    @Test
    fun `returns the dates of the demo`() = runUnitTest {
        given()
        val fixture = Fixture(
            Demo(endsAt, erasedAt, hasEnded = false),
        )

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(DemoAccount(endsAt, erasedAt), result)
    }

    @Test
    fun `returns nothing for a regular account`() = runUnitTest {
        given()
        val fixture = Fixture(demo = null)

        whenn()
        val result = fixture.sut().first()

        then()
        assertNull(result)
    }

    @Test
    fun `counts the days left by the calendar and stops at zero`() = runUnitTest {
        given()
        val account = DemoAccount(endsAt, erasedAt)
        val days = listOf(22, 30, 31).map { LocalDate(2026, 12, it) } + LocalDate(2027, 1, 2)

        whenn()
        val result = days.map { account.daysLeft(it, TimeZone.UTC) }

        then()
        assertEquals(listOf(9, 1, 0, 0), result)
    }
}
