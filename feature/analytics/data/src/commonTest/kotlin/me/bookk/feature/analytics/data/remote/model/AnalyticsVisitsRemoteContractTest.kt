package me.bookk.feature.analytics.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class AnalyticsVisitsRemoteContractTest {

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map { index ->
            val number = getElementAnnotations(
                index,
            ).filterIsInstance<ProtoNumber>().single().number
            getElementName(index) to number
        }
    }

    @Test
    fun `AnalyticsVisits field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsVisitsRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf(
                "currency" to 1,
                "scale" to 2,
                "full" to 3,
                "visitsFrom" to 4,
                "syncToken" to 5,
                "employeeIds" to 6,
                "clients" to 7,
                "scheduledClientIds" to 8,
            ),
            fields,
        )
    }

    @Test
    fun `AnalyticsClientVisits field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsClientVisitsRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("clientId" to 1, "visits" to 2), fields)
    }

    @Test
    fun `AnalyticsVisit field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsVisitRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf(
                "dayDelta" to 1,
                "employee" to 2,
                "status" to 3,
                "finalPrice" to 4,
                "hasAccount" to 5,
            ),
            fields,
        )
    }

    @Test
    fun `visit statuses keep the backend's ordinal order`() = runUnitTest {
        given()
        val entries = AnalyticsVisitStatusRemote.entries

        whenn()
        val ordinals = entries.map { it.name to it.ordinal }

        then()
        assertEquals(
            listOf(
                "SCHEDULED" to 0,
                "COMPLETED" to 1,
                "CANCELLED" to 2,
                "NO_SHOW" to 3,
                "UNRESOLVED" to 4,
            ),
            ordinals,
        )
    }
}
