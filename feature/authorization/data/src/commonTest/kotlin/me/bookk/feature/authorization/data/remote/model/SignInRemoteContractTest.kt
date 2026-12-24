package me.bookk.feature.authorization.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.data.dataSerializer
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SignInRemoteContractTest {
    @Test
    fun `sign in request pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = VerifyAuthRequest.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf(
                "requestId" to 1,
                "publicKeyCredentialJson" to 2,
                "deviceInfo" to 3,
                "cookieSession" to 4,
            ),
            fields,
        )
    }

    @Test
    fun `token response pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = TokenInfoResponse.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("accessToken" to 1, "refreshToken" to 2), fields)
    }

    @Test
    fun `reads a token response whose refresh token went into a cookie`() = runUnitTest {
        given()
        val bytes = dataSerializer.encodeToByteArray(
            AccessTokenOnlyRemote.serializer(),
            AccessTokenOnlyRemote("access"),
        )

        whenn()
        val result = dataSerializer.decodeFromByteArray(TokenInfoResponse.serializer(), bytes)

        then()
        assertEquals("access", result.accessToken)
        assertNull(result.refreshToken)
    }

    @Serializable
    private class AccessTokenOnlyRemote(
        @ProtoNumber(1) val accessToken: String,
    )

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map {
            getElementName(it) to
                getElementAnnotations(it).filterIsInstance<ProtoNumber>().single().number
        }
    }
}
