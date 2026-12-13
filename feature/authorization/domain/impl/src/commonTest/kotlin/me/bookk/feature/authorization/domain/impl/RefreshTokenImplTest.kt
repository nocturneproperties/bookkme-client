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
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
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

    private class Fixture {
        val dataSource = mock<AuthorizationDataSource>()
        val backgroundWork = FakeBackgroundWork()
        val sut = RefreshTokenImpl(dataSource, backgroundWork)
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

    @Test
    fun `refreshes and saves the tokens as work the app finishes in the background`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val newToken = TokenInfo("new-access", "new-refresh")
            val runningDuring = mutableListOf<Boolean>()
            everySuspend { fixture.dataSource.refreshToken("old-refresh") } calls {
                runningDuring += fixture.backgroundWork.isRunning
                newToken
            }
            everySuspend { fixture.dataSource.saveAuthorizationTokens(newToken) } calls {
                runningDuring += fixture.backgroundWork.isRunning
            }

            whenn()
            fixture.sut("old-refresh")

            then()
            assertEquals(listOf(true, true), runningDuring)
            assertEquals(listOf("bookkme-token-refresh"), fixture.backgroundWork.names)
        }

    @Test
    fun `returns new token info`() = runUnitTest {
        given()
        val fixture = Fixture()
        val refreshToken = "old-refresh"
        val newToken = TokenInfo("new-access", "new-refresh")
        everySuspend { fixture.dataSource.refreshToken(refreshToken) } returns newToken
        everySuspend { fixture.dataSource.saveAuthorizationTokens(newToken) } returns Unit

        whenn()
        val result = fixture.sut(refreshToken)

        then()
        assertEquals(newToken, result)
    }

    @Test
    fun `saves new tokens after refreshing`() = runUnitTest {
        given()
        val fixture = Fixture()
        val refreshToken = "old-refresh"
        val newToken = TokenInfo("new-access", "new-refresh")
        everySuspend { fixture.dataSource.refreshToken(refreshToken) } returns newToken
        everySuspend { fixture.dataSource.saveAuthorizationTokens(newToken) } returns Unit

        whenn()
        fixture.sut(refreshToken)

        then()
        verifySuspend { fixture.dataSource.saveAuthorizationTokens(newToken) }
    }

    @Test
    fun `returns null when the server rejects the refresh token`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.refreshToken(any()) } throws
            Error.Unauthorized(Exception())

        whenn()
        val result = fixture.sut("revoked-refresh")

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
        fixture.sut("revoked-refresh")

        then()
        verifySuspend(VerifyMode.not) { fixture.dataSource.saveAuthorizationTokens(any()) }
    }

    @Test
    fun `rethrows a server failure instead of reporting the token as rejected`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.dataSource.refreshToken(any()) } throws
            Error.InternalServerError(Exception())

        whenn()
        val failure = assertFailsWith<Error.InternalServerError> { fixture.sut("valid-refresh") }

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
        val failure = assertFailsWith<Error.NoConnectionError> { fixture.sut("valid-refresh") }

        then()
        assertEquals("No Connection Error", failure.error)
    }
}
