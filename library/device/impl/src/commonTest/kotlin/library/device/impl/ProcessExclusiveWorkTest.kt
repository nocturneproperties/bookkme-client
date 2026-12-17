package library.device.impl

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ProcessExclusiveWorkTest {

    private class Fixture {
        val sut = ProcessExclusiveWork()
    }

    @Test
    fun `runs work under the same name one at a time`() = runUnitTest {
        given()
        val fixture = Fixture()
        val firstMayFinish = CompletableDeferred<Unit>()
        val events = mutableListOf<String>()

        whenn()
        val first = launch {
            fixture.sut.runExclusively("refresh") {
                events += "first started"
                firstMayFinish.await()
                events += "first finished"
            }
        }
        val second = launch {
            fixture.sut.runExclusively("refresh") { events += "second started" }
        }
        runCurrent()
        firstMayFinish.complete(Unit)
        first.join()
        second.join()

        then()
        assertEquals(listOf("first started", "first finished", "second started"), events)
    }

    @Test
    fun `runs work under different names at once`() = runUnitTest {
        given()
        val fixture = Fixture()
        val firstMayFinish = CompletableDeferred<Unit>()
        val events = mutableListOf<String>()

        whenn()
        val first = launch {
            fixture.sut.runExclusively("refresh") {
                events += "first started"
                firstMayFinish.await()
            }
        }
        val second = launch {
            fixture.sut.runExclusively("upload") { events += "second started" }
        }
        runCurrent()
        val eventsBeforeFirstFinished = events.toList()
        firstMayFinish.complete(Unit)
        first.join()
        second.join()

        then()
        assertEquals(listOf("first started", "second started"), eventsBeforeFirstFinished)
    }

    @Test
    fun `lets the next work run after a failure`() = runUnitTest {
        given()
        val fixture = Fixture()
        assertFailsWith<IllegalStateException> {
            fixture.sut.runExclusively("refresh") { error("refresh failed") }
        }

        whenn()
        val result = fixture.sut.runExclusively("refresh") { "tokens" }

        then()
        assertEquals("tokens", result)
    }
}
