package me.bookk.feature.authorization.debug.domain

import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import library.device.api.DeviceFacade
import me.bookk.core.domain.entity.Error
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.InitialAppDataFetch
import me.bookk.feature.authorization.domain.api.IsUserLoggedIn
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.datasource.device.DeviceDataSource
import me.bookk.feature.authorization.domain.entity.TokenInfo
import kotlin.test.Test
import kotlin.test.assertFailsWith

class SignInWithoutPasskeyImplTest {

    private class Fixture(
        isLoggedIn: Boolean = false,
    ) {
        val tokenInfo = TokenInfo("access", "refresh")
        val isUserLoggedIn = mock<IsUserLoggedIn> {
            everySuspend { invoke() } returns isLoggedIn
        }
        val deviceDataSource = mock<DeviceDataSource> {
            everySuspend { getOrCreateDeviceUUID() } returns "device-uuid"
        }
        val deviceFacade = mock<DeviceFacade> {
            every { getDeviceName() } returns "iPhone 17"
        }
        val debugSignInDataSource = mock<DebugSignInDataSource> {
            everySuspend { signIn(any(), any()) } returns tokenInfo
        }
        val authorizationDataSource = mock<AuthorizationDataSource> {
            everySuspend { saveAuthorizationTokens(any()) } returns Unit
            everySuspend { invalidateClientTokens() } returns Unit
            everySuspend { setAuthorizationStatus(any()) } returns Unit
        }
        val initialAppDataFetch = mock<InitialAppDataFetch> {
            everySuspend { rawFetch() } returns Unit
        }
        val sut = SignInWithoutPasskeyImpl(
            isUserLoggedIn,
            deviceDataSource,
            deviceFacade,
            debugSignInDataSource,
            authorizationDataSource,
            initialAppDataFetch,
        )
    }

    @Test
    fun `signs in with the email and this device`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut("owner@example.com")

        then()
        verifySuspend {
            fixture.debugSignInDataSource.signIn(
                "owner@example.com",
                matches({ "this device" }) {
                    it.deviceUUID == "device-uuid" && it.deviceName == "iPhone 17"
                },
            )
        }
    }

    @Test
    fun `fetches the app data with the new tokens before signing in`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut("owner@example.com")

        then()
        verifySuspend(VerifyMode.order) {
            fixture.authorizationDataSource.saveAuthorizationTokens(fixture.tokenInfo)
            fixture.authorizationDataSource.invalidateClientTokens()
            fixture.initialAppDataFetch.rawFetch()
            fixture.authorizationDataSource.setAuthorizationStatus(true)
        }
    }

    @Test
    fun `keeps the current session when already signed in`() = runUnitTest {
        given()
        val fixture = Fixture(isLoggedIn = true)

        whenn()
        fixture.sut("owner@example.com")

        then()
        verifySuspend(VerifyMode.exactly(0)) { fixture.debugSignInDataSource.signIn(any(), any()) }
        verifySuspend(VerifyMode.exactly(0)) {
            fixture.authorizationDataSource.saveAuthorizationTokens(any())
        }
    }

    @Test
    fun `stays signed out when the server rejects the sign-in`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.debugSignInDataSource.signIn(any(), any()) } throws
            Error.BusinessError(2, "Invalid email format")

        whenn()
        assertFailsWith<Error.BusinessError> { fixture.sut("not an email") }

        then()
        verifySuspend(VerifyMode.exactly(0)) {
            fixture.authorizationDataSource.setAuthorizationStatus(any())
        }
    }
}
