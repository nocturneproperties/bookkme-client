package me.bookk.feature.analytics.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class AnalyticsClientCountsRemoteContractTest {

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map { index ->
            val number = getElementAnnotations(
                index,
            ).filterIsInstance<ProtoNumber>().single().number
            getElementName(index) to number
        }
    }

    @Test
    fun `ClientAnalytics field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsClientCountsRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf("newOnline" to 1, "newByTeam" to 2, "withAccount" to 3, "withoutAccount" to 4),
            fields,
        )
    }
}
