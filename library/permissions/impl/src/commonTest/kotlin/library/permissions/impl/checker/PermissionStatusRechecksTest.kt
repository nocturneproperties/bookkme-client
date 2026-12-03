package library.permissions.impl.checker

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import library.permissions.api.PermissionStatus
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class PermissionStatusRechecksTest {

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
        var status = PermissionStatus.REQUESTABLE
        val sut = PermissionStatusRechecks { status }
    }

    @Test
    fun `emits the current status when observed`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.status = PermissionStatus.GRANTED
        val results = mutableListOf<PermissionStatus>()

        whenn()
        val job =
            launch(Dispatchers.Unconfined) { fixture.sut.observe().collect { results.add(it) } }

        then()
        job.cancel()
        assertEquals(listOf(PermissionStatus.GRANTED), results)
    }

    @Test
    fun `emits the changed status after a recheck`() = runUnitTest {
        given()
        val fixture = Fixture()
        val results = mutableListOf<PermissionStatus>()
        val job =
            launch(Dispatchers.Unconfined) { fixture.sut.observe().collect { results.add(it) } }
        fixture.status = PermissionStatus.DENIED

        whenn()
        fixture.sut.recheck()

        then()
        job.cancel()
        assertEquals(listOf(PermissionStatus.REQUESTABLE, PermissionStatus.DENIED), results)
    }

    @Test
    fun `does not repeat an unchanged status after a recheck`() = runUnitTest {
        given()
        val fixture = Fixture()
        val results = mutableListOf<PermissionStatus>()
        val job =
            launch(Dispatchers.Unconfined) { fixture.sut.observe().collect { results.add(it) } }

        whenn()
        fixture.sut.recheck()

        then()
        job.cancel()
        assertEquals(listOf(PermissionStatus.REQUESTABLE), results)
    }

    @Test
    fun `does not emit a status changed without a recheck`() = runUnitTest {
        given()
        val fixture = Fixture()
        val results = mutableListOf<PermissionStatus>()
        val job =
            launch(Dispatchers.Unconfined) { fixture.sut.observe().collect { results.add(it) } }

        whenn()
        fixture.status = PermissionStatus.GRANTED

        then()
        job.cancel()
        assertEquals(listOf(PermissionStatus.REQUESTABLE), results)
    }
}
