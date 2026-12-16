package me.bookk.feature.authorization.data.mapping

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.datasource.authorization.SignInData
import kotlin.test.Test
import kotlin.test.assertEquals

class SignInMapperTest {
    private val signIn = SignInData(
        requestId = "request",
        deviceInfo = SignInData.DeviceInfo("00000000-0000-0000-0000-000000000001", "Device"),
        publicKeyCredentialJson = "{}",
    )

    @Test
    fun `asks for a cookie session when the refresh token is kept in a cookie`() = runUnitTest {
        given()
        val data = signIn

        whenn()
        val result = data.toRemote(cookieSession = true)

        then()
        assertEquals(true, result.cookieSession)
    }

    @Test
    fun `asks for the refresh token in the body otherwise`() = runUnitTest {
        given()
        val data = signIn

        whenn()
        val result = data.toRemote(cookieSession = false)

        then()
        assertEquals(false, result.cookieSession)
    }
}
