package me.bookk.feature.analytics.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class AnalyticsClientNamesRemoteContractTest {

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map { index ->
            val number = getElementAnnotations(
                index,
            ).filterIsInstance<ProtoNumber>().single().number
            getElementName(index) to number
        }
    }

    @Test
    fun `ClientsByIdsRequest field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsClientsByIdsRequest.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("ids" to 1), fields)
    }

    @Test
    fun `ClientRemote name field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsClientNameRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("id" to 1, "name" to 2, "lastName" to 3), fields)
    }
}
