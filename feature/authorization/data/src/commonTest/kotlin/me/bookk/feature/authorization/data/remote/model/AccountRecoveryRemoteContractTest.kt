package me.bookk.feature.authorization.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountRecoveryRemoteContractTest {
    @Test
    fun `recovery start request pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = AccountRecoveryStartRequestRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("email" to 1), fields)
    }

    @Test
    fun `recovery challenge request pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = AccountRecoveryChallengeRequestRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("verificationId" to 1, "code" to 2), fields)
    }

    @Test
    fun `recovery challenge pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = AccountRecoveryChallengeRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf(
                "requestId" to 1,
                "challenge" to 2,
                "challengeJson" to 3,
                "userHandle" to 4,
                "displayName" to 5,
            ),
            fields,
        )
    }

    @Test
    fun `recovery finish request pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = AccountRecoveryFinishRequestRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf("requestId" to 1, "publicKeyCredentialJson" to 2, "deviceInfo" to 3),
            fields,
        )
    }

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map {
            getElementName(it) to
                getElementAnnotations(it).filterIsInstance<ProtoNumber>().single().number
        }
    }
}
