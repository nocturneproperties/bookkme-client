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

class WebExclusiveWorkTest {

    private class Fixture {
        val sut = WebExclusiveWork(locks = null)
    }

    @Test
    fun `runs work under the same name one at a time in a browser without Web Locks`() =
        runUnitTest {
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
}
