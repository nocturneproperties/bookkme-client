package me.bookk.designsystem.uistate

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class WeekSwipeTest {

    private class Fixture {
        val width = 400f
        val allWeeks = WeekSwipe(WeekPages(listOf(1), current = listOf(2), next = listOf(3)))
        val noPreviousWeek = WeekSwipe(WeekPages(null, current = listOf(2), next = listOf(3)))
        val noNextWeek = WeekSwipe(WeekPages(listOf(1), current = listOf(2), next = null))
    }

    @Test
    fun `follows a drag towards an existing week`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val offset = fixture.allWeeks.offset(translation = -100f, fixture.width)

        then()
        assertEquals(-100f, offset)
    }

    @Test
    fun `resists a drag towards a missing week`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val offset = fixture.noPreviousWeek.offset(translation = 100f, fixture.width)

        then()
        assertEquals(30f, offset, absoluteTolerance = 0.001f)
    }

    @Test
    fun `stops a drag one week away`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val offset = fixture.allWeeks.offset(translation = -600f, fixture.width)

        then()
        assertEquals(-400f, offset)
    }

    @Test
    fun `settles on the next week past a quarter of the width`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val settled = fixture.allWeeks.settledOffset(
            offset = -101f,
            velocity = 0f,
            fixture.width,
        )

        then()
        assertEquals(-400f, settled)
    }

    @Test
    fun `settles on the previous week past a quarter of the width`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val settled = fixture.allWeeks.settledOffset(
            offset = 101f,
            velocity = 0f,
            fixture.width,
        )

        then()
        assertEquals(400f, settled)
    }

    @Test
    fun `settles on the next week after a fast flick`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val settled = fixture.allWeeks.settledOffset(
            offset = -20f,
            velocity = -700f,
            fixture.width,
        )

        then()
        assertEquals(-400f, settled)
    }

    @Test
    fun `springs back after a short slow drag`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val settled = fixture.allWeeks.settledOffset(
            offset = -90f,
            velocity = -100f,
            fixture.width,
        )

        then()
        assertEquals(0f, settled)
    }

    @Test
    fun `springs back when flicked against a long drag`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val settled = fixture.allWeeks.settledOffset(
            offset = -150f,
            velocity = 700f,
            fixture.width,
        )

        then()
        assertEquals(0f, settled)
    }

    @Test
    fun `never settles on a missing week`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val settled = fixture.noNextWeek.settledOffset(
            offset = -200f,
            velocity = -1000f,
            fixture.width,
        )

        then()
        assertEquals(0f, settled)
    }

    @Test
    fun `continues a fast release at the finger's speed`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val millis = fixture.allWeeks.settleMillis(
            offset = -100f,
            target = -400f,
            velocity = -6000f,
        )

        then()
        assertEquals(200, millis)
    }

    @Test
    fun `slides for at most 400 ms after a slow release`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val millis = fixture.allWeeks.settleMillis(offset = -100f, target = -400f, velocity = -100f)

        then()
        assertEquals(400, millis)
    }

    @Test
    fun `slides for at most 400 ms when released away from the rest position`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val millis = fixture.allWeeks.settleMillis(offset = -80f, target = 0f, velocity = -2000f)

        then()
        assertEquals(400, millis)
    }

    @Test
    fun `slides for at least 150 ms after a very fast release`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val millis = fixture.allWeeks.settleMillis(
            offset = -100f,
            target = -400f,
            velocity = -100_000f,
        )

        then()
        assertEquals(150, millis)
    }

    @Test
    fun `does not slide when already at rest`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val millis = fixture.allWeeks.settleMillis(offset = 0f, target = 0f, velocity = 0f)

        then()
        assertEquals(0, millis)
    }
}
