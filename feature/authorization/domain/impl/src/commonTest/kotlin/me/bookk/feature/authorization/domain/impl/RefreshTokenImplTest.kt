package me.bookk.feature.authorization.domain.impl

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import library.device.api.BackgroundWork
import library.device.api.ExclusiveWork
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.GetTokenInfo
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class RefreshTokenImplTest {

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
        storedTokens: TokenInfo? = TokenInfo("old-access", "old-refresh"),
    ) {
        var storedTokens: TokenInfo? = storedTokens
        val getTokenInfo = mock<GetTokenInfo>()
        val dataSource = mock<AuthorizationDataSource>()
        val backgroundWork = FakeBackgroundWork()
        val exclusiveWork = FakeExclusiveWork()
        val sut = RefreshTokenImpl(getTokenInfo, dataSource, backgroundWork, exclusiveWork)

        init {
            everySuspend { getTokenInfo() } calls { currentTokens() }
        }

        private fun currentTokens(): TokenInfo? {
            return storedTokens
        }
    }

    private class FakeBackgroundWork : BackgroundWork {
        var isRunning = false
            private set
        val names = mutableListOf<String>()

        override suspend fun <T> finishEvenInBackground(name: String, block: suspend () -> T): T {
            names += name
            isRunning = true
            try {
                return block()
            } finally {
                isRunning = false
            }
        }
    }

    private class FakeExclusiveWork : ExclusiveWork {
        var isHeld = false
            private set
        val names = mutableListOf<String>()
        var whileWaiting: () -> Unit = {}

        override suspend fun <T> runExclusively(name: String, block: suspend () -> T): T {
            names += name
            whileWaiting()
            isHeld = true
            try {
                return block()
            } finally {
                isHeld = false
            }
        }
    }

    @Test
    fun `refreshes and saves the tokens holding the lock as work finished in the background`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val newToken = TokenInfo("new-access", "new-refresh")
            val heldDuring = mutableListOf<Pair<Boolean, Boolean>>()
            everySuspend { fixture.dataSource.refreshToken("old-refresh") } calls {
                heldDuring += fixture.exclusiveWork.isHeld to fixture.backgroundWork.isRunning
                newToken
            }
            everySuspend { fixture.dataSource.saveAuthorizationTokens(newToken) } calls {
                heldDuring += fixture.exclusiveWork.isHeld to fixture.backgroundWork.isRunning
            }

            whenn()
            val result = fixture.sut()

            then()
            assertEquals(newToken, result)
            assertEquals(listOf(true to true, true to true), heldDuring)
            assertEquals(listOf("bookkme-token-refresh"), fixture.exclusiveWork.names)
            assertEquals(listOf("bookkme-token-refresh"), fixture.backgroundWork.names)
        }

    @Test
    fun `refreshes from the cookie when no refresh token is stored`() = runUnitTest {
        given()
        val fixture = Fixture(storedTokens = TokenInfo("old-access", null))
        val newToken = TokenInfo("new-access", null)
        everySuspend { fixture.dataSource.refreshToken(null) } returns newToken
        everySuspend { fixture.dataSource.saveAuthorizationTokens(newToken) } returns Unit

        whenn()
        val result = fixture.sut()

        then()
        assertEquals(newToken, result)
        verifySuspend { fixture.dataSource.saveAuthorizationTokens(newToken) }
    }

    @Test
    fun `returns null without a request when no session is stored`() = runUnitTest {
        given()
        val fixture = Fixture(storedTokens = null)

        whenn()
        val result = fixture.sut()

        then()
        assertNull(result)
        verifySuspend(VerifyMode.not) { fixture.dataSource.refreshToken(any()) }
    }

    @Test
    fun `reuses the tokens another caller refreshed while this one waited for the lock`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val refreshedMeanwhile = TokenInfo("other-access", "other-refresh")
            fixture.exclusiveWork.whileWaiting = { fixture.storedTokens = refreshedMeanwhile }

            whenn()
            val result = fixture.sut()

            then()
            assertEquals(refreshedMeanwhile, result)
            verifySuspend(VerifyMode.not) { fixture.dataSource.refreshToken(any()) }
        }

    @Test
    fun `returns null without a request when the session ended while waiting for the lock`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.exclusiveWork.whileWaiting = { fixture.storedTokens = null }

            whenn()
            val result = fixture.sut()

            then()
            assertNull(result)
            verifySuspend(VerifyMode.not) { fixture.dataSource.refreshToken(any()) }
        }

    @Test
    fun `returns null when the server rejects the refresh token`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.refreshToken(any()) } throws
            Error.Unauthorized(Exception())

        whenn()
        val result = fixture.sut()

        then()
        assertNull(result)
    }

    @Test
    fun `keeps the stored tokens when the server rejects the refresh token`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.refreshToken(any()) } throws
            Error.Unauthorized(Exception())

        whenn()
        fixture.sut()

        then()
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveAuthorizationTokens(any()) }
    }

    @Test
    fun `remembers an ended demo and keeps its tokens`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.refreshToken(any()) } throws
            Error.BusinessError(AuthErrorCodes.DEMO_EXPIRED, "ended")
        everySuspend { fixture.dataSource.saveDemoEnded() } returns Unit

        whenn()
        val result = fixture.sut()

        then()
        assertNull(result)
        verifySuspend(VerifyMode.exactly(1)) { fixture.dataSource.saveDemoEnded() }
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveAuthorizationTokens(any()) }
    }

    @Test
    fun `does not take another refusal for an ended demo`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.refreshToken(any()) } throws
            Error.BusinessError(CONFLICT_CODE, "conflict")

        whenn()
        val failure = assertFailsWith<Error.BusinessError> { fixture.sut() }

        then()
        assertEquals(CONFLICT_CODE, failure.errorCode)
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveDemoEnded() }
    }

    @Test
    fun `rethrows a server failure instead of reporting the token as rejected`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.refreshToken(any()) } throws
            Error.InternalServerError(Exception())

        whenn()
        val failure = assertFailsWith<Error.InternalServerError> { fixture.sut() }

        then()
        assertEquals("Internal Server Error", failure.error)
    }

    @Test
    fun `rethrows a connection failure instead of reporting the token as rejected`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.refreshToken(any()) } throws
            Error.NoConnectionError(Exception())

        whenn()
        val failure = assertFailsWith<Error.NoConnectionError> { fixture.sut() }

        then()
        assertEquals("No Connection Error", failure.error)
    }

    private companion object {
        const val CONFLICT_CODE = 999
    }
}
