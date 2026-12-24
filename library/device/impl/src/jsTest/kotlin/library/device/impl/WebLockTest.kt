package library.device.impl

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.await
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.js.Promise
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class WebLockTest {

    private class FakeLockManager : LockManager {
        val requestedNames = mutableListOf<String>()
        val grants = mutableListOf<() -> Unit>()
        val releases = mutableListOf<Promise<Unit>>()
        var released = 0

        override fun <T> request(name: String, callback: (Any?) -> Promise<T>): Promise<T> {
            requestedNames += name
            return Promise { resolve, reject ->
                grants += {
                    val held = callback(null)
                    releases += held.then(
                        {
                            released++
                            resolve(it)
                        },
                        {
                            released++
                            reject(it)
                        },
                    )
                }
            }
        }

        fun grantNext() {
            grants.removeAt(0).invoke()
        }
    }

    @Test
    fun `runs the block only once the lock is granted`() = runUnitTest {
        given()
        val locks = FakeLockManager()
        var ran = false

        whenn()
        val job = launch { locks.withLock("refresh") { ran = true } }
        runCurrent()
        val ranBeforeGrant = ran
        locks.grantNext()
        job.join()

        then()
        assertEquals(listOf("refresh"), locks.requestedNames)
        assertEquals(false, ranBeforeGrant)
        assertTrue(ran)
    }

    @Test
    fun `releases the lock after the block`() = runUnitTest {
        given()
        val locks = FakeLockManager()

        whenn()
        val result = CompletableDeferred<String>()
        launch { result.complete(locks.withLock("refresh") { "tokens" }) }
        runCurrent()
        locks.grantNext()
        val value = result.await()
        locks.releases.single().await()

        then()
        assertEquals("tokens", value)
        assertEquals(1, locks.released)
    }

    @Test
    fun `releases the lock when the block fails`() = runUnitTest {
        given()
        val locks = FakeLockManager()
        val failure = CompletableDeferred<Throwable>()

        whenn()
        launch {
            failure.complete(
                assertFailsWith<IllegalStateException> {
                    locks.withLock("refresh") { error("refresh failed") }
                },
            )
        }
        runCurrent()
        locks.grantNext()
        failure.await()
        locks.releases.single().await()

        then()
        assertEquals(1, locks.released)
    }

    @Test
    fun `releases a lock granted after the caller gave up waiting`() = runUnitTest {
        given()
        val locks = FakeLockManager()
        var ran = false

        whenn()
        val job = launch { locks.withLock("refresh") { ran = true } }
        runCurrent()
        job.cancelAndJoin()
        locks.grantNext()
        locks.releases.single().await()

        then()
        assertEquals(false, ran)
        assertEquals(1, locks.released)
    }
}
