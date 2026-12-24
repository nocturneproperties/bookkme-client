package me.bookk.feature.authorization.debug.data

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.elementNames
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class DebugSignInRemoteContractTest {

    @Test
    fun `sign-in request pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = SignInWithoutPasskeyRequestRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()
        val deviceFields = descriptor.getElementDescriptor(1).protoFields()

        then()
        assertEquals(listOf("email" to 1, "deviceInfo" to 2), fields)
        assertEquals(listOf("deviceUUID" to 1, "deviceName" to 2), deviceFields)
    }

    @Test
    fun `tokens pin the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = AuthTokensRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("accessToken" to 1, "refreshToken" to 2), fields)
    }

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return elementNames.mapIndexed { index, name ->
            name to getElementAnnotations(index).filterIsInstance<ProtoNumber>().single().number
        }
    }
}
