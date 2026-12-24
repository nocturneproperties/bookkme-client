package me.bookk.feature.authorization.domain.impl

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LogOutImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture(
        actors: List<LogOutAction>,
        storedAccessToken: String? = "access",
    ) {
        val authorizationDataSource = mock<AuthorizationDataSource>()
        val sut = LogOutImpl(authorizationDataSource, actors)

        init {
            everySuspend { authorizationDataSource.getAccessToken() } returns storedAccessToken
            everySuspend { authorizationDataSource.signOutDevice() } returns Unit
        }
    }

    @Test
    fun `calls doOnLogOut on all actors`() = runUnitTest {
        given()
        val actor1 = mock<LogOutAction>()
        val actor2 = mock<LogOutAction>()
        everySuspend { actor1.doOnLogOut() } returns Unit
        everySuspend { actor2.doOnLogOut() } returns Unit
        val fixture = Fixture(listOf(actor1, actor2))

        whenn()
        fixture.sut()

        then()
        verifySuspend { actor1.doOnLogOut() }
        verifySuspend { actor2.doOnLogOut() }
    }

    @Test
    fun `clears all local data when its screen closes meanwhile`() = runUnitTest {
        given()
        lateinit var screen: Job
        var isRestCleared = false
        val closingActor = mock<LogOutAction>()
        val nextActor = mock<LogOutAction>()
        everySuspend { closingActor.doOnLogOut() } calls { screen.cancel() }
        everySuspend { nextActor.doOnLogOut() } calls {
            currentCoroutineContext().ensureActive()
            isRestCleared = true
        }
        val fixture = Fixture(listOf(closingActor, nextActor))

        whenn()
        screen = launch { fixture.sut() }
        screen.join()

        then()
        assertTrue(isRestCleared)
    }

    @Test
    fun `completes silently when actor throws`() = runUnitTest {
        given()
        val failingActor = mock<LogOutAction>()
        everySuspend { failingActor.doOnLogOut() } throws RuntimeException("disk error")
        val fixture = Fixture(listOf(failingActor))

        whenn()
        fixture.sut()

        then()
        verifySuspend { failingActor.doOnLogOut() }
    }

    @Test
    fun `signs the device out on the server with no other log-out actions`() = runUnitTest {
        given()
        val fixture = Fixture(emptyList())

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.authorizationDataSource.signOutDevice() }
    }

    @Test
    fun `signs the device out on the server before clearing local data`() = runUnitTest {
        given()
        val actor = mock<LogOutAction>()
        everySuspend { actor.doOnLogOut() } returns Unit
        val fixture = Fixture(listOf(actor))

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.order) {
            fixture.authorizationDataSource.signOutDevice()
            actor.doOnLogOut()
        }
    }

    @Test
    fun `clears local data when the server sign-out fails`() = runUnitTest {
        given()
        val actor = mock<LogOutAction>()
        everySuspend { actor.doOnLogOut() } returns Unit
        val fixture = Fixture(listOf(actor))
        everySuspend { fixture.authorizationDataSource.signOutDevice() } throws
            RuntimeException("401")

        whenn()
        fixture.sut()

        then()
        verifySuspend { actor.doOnLogOut() }
    }

    @Test
    fun `signs out a session whose refresh token is kept in a cookie`() = runUnitTest {
        given()
        val fixture = Fixture(emptyList())
        everySuspend { fixture.authorizationDataSource.getRefreshToken() } returns null

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.authorizationDataSource.signOutDevice() }
    }

    @Test
    fun `does not call the server when no session is stored`() = runUnitTest {
        given()
        val actor = mock<LogOutAction>()
        everySuspend { actor.doOnLogOut() } returns Unit
        val fixture = Fixture(listOf(actor), storedAccessToken = null)

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.not) { fixture.authorizationDataSource.signOutDevice() }
        verifySuspend { actor.doOnLogOut() }
    }

    @Test
    fun `signs the device out on the server once when two log-outs overlap`() = runUnitTest {
        given()
        var storedAccessToken: String? = "access"
        val serverAnswer = CompletableDeferred<Unit>()
        val actor = mock<LogOutAction>()
        everySuspend { actor.doOnLogOut() } calls { storedAccessToken = null }
        val fixture = Fixture(listOf(actor))
        everySuspend { fixture.authorizationDataSource.getAccessToken() } calls
            { storedAccessToken }
        everySuspend { fixture.authorizationDataSource.signOutDevice() } calls
            { serverAnswer.await() }

        whenn()
        val first = launch { fixture.sut() }
        val second = launch { fixture.sut() }
        runCurrent()
        serverAnswer.complete(Unit)
        joinAll(first, second)

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.authorizationDataSource.signOutDevice() }
    }
}
