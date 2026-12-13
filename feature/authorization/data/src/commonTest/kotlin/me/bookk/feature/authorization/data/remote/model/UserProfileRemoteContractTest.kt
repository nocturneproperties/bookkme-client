package me.bookk.feature.authorization.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class UserProfileRemoteContractTest {

    @Test
    fun `user profile uses the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = UserProfileRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf(
                "id" to 1,
                "firstName" to 2,
                "lastName" to 3,
                "email" to 4,
                "phone" to 5,
                "telegramUserId" to 6,
            ),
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
