package me.bookk.feature.authorization.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class DemoUpgradeRemoteContractTest {
    @Test
    fun `demo upgrade start request pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = DemoUpgradeStartRequestRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("name" to 1, "email" to 2, "refreshToken" to 3), fields)
    }

    @Test
    fun `demo upgrade finish request pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = DemoUpgradeFinishRequestRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf(
                "requestId" to 1,
                "publicKeyCredentialJson" to 2,
                "verificationId" to 3,
                "emailCode" to 4,
                "name" to 5,
                "refreshToken" to 6,
            ),
            fields,
        )
    }

    @Test
    fun `only the refresh token can be left out`() = runUnitTest {
        given()
        val descriptors = listOf(
            DemoUpgradeStartRequestRemote.serializer().descriptor,
            DemoUpgradeFinishRequestRemote.serializer().descriptor,
        )

        whenn()
        val optional = descriptors.map { it.optionalFields() }

        then()
        assertEquals(listOf(listOf("refreshToken"), listOf("refreshToken")), optional)
    }

    private fun SerialDescriptor.optionalFields(): List<String> {
        return (0 until elementsCount).filter(::isElementOptional).map(::getElementName)
    }

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map {
            getElementName(it) to
                getElementAnnotations(it).filterIsInstance<ProtoNumber>().single().number
        }
    }
}
