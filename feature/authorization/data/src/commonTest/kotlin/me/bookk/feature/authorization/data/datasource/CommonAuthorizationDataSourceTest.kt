package me.bookk.feature.authorization.data.datasource

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import library.cache.api.PreferenceProvider
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CommonAuthorizationDataSourceTest {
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
        writesBeforeCrash: Int = Int.MAX_VALUE,
    ) {
        val preferences = FakePreferences(writesBeforeCrash)
        val provider = mock<PreferenceProvider>()
        var requestCount = 0
        val client = HttpClient(
            MockEngine {
                requestCount++
                respond(ByteArray(0), HttpStatusCode.NoContent)
            },
        )

        init {
            every { provider.getEncrypted("authorization_prefs") } returns preferences
        }

        val sut = CommonAuthorizationDataSource(client, client, provider, mock())

        suspend fun storedTokens(): TokenInfo? {
            val access = sut.getAccessToken() ?: return null
            val refresh = sut.getRefreshToken() ?: return null
            return TokenInfo(access, refresh)
        }
    }

    @Test
    fun `keeps the new access and refresh token together when the app dies after one write`() =
        runUnitTest {
            given()
            val fixture = Fixture(writesBeforeCrash = 3)
            fixture.sut.saveAuthorizationTokens(TokenInfo("old access", "old refresh"))
            val rotated = TokenInfo("new access", "new refresh")

            whenn()
            runCatching { fixture.sut.saveAuthorizationTokens(rotated) }

            then()
            assertEquals(rotated, fixture.storedTokens())
        }

    @Test
    fun `clears the stored session without calling the server`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.saveAuthorizationTokens(TokenInfo("access", "refresh"))

        whenn()
        fixture.sut.doOnLogOut()

        then()
        assertNull(fixture.storedTokens())
        assertEquals(0, fixture.requestCount)
    }

    @Test
    fun `keeps the session when its demo ended`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.saveAuthorizationTokens(TokenInfo("access", "refresh"))
        val before = fixture.sut.isDemoEndedFlow().first()

        whenn()
        fixture.sut.saveDemoEnded()

        then()
        assertFalse(before)
        assertTrue(fixture.sut.isDemoEndedFlow().first())
        assertEquals(TokenInfo("access", "refresh"), fixture.storedTokens())
    }

    @Test
    fun `new tokens end the wait for a decision about the demo in the same write`() = runUnitTest {
        given()
        val fixture = Fixture(writesBeforeCrash = 3)
        fixture.sut.saveAuthorizationTokens(TokenInfo("access", "refresh"))
        fixture.sut.saveDemoEnded()

        whenn()
        fixture.sut.saveAuthorizationTokens(TokenInfo("kept access", "kept refresh"))

        then()
        assertFalse(fixture.sut.isDemoEndedFlow().first())
        assertEquals(TokenInfo("kept access", "kept refresh"), fixture.storedTokens())
    }

    @Test
    fun `clearing the end of the demo keeps the session`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.saveAuthorizationTokens(TokenInfo("access", "refresh"))
        fixture.sut.saveDemoEnded()

        whenn()
        fixture.sut.clearDemoEnded()

        then()
        assertFalse(fixture.sut.isDemoEndedFlow().first())
        assertEquals(TokenInfo("access", "refresh"), fixture.storedTokens())
    }

    @Test
    fun `logging out forgets that the demo ended`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut.saveDemoEnded()

        whenn()
        fixture.sut.doOnLogOut()

        then()
        assertFalse(fixture.sut.isDemoEndedFlow().first())
    }
}
