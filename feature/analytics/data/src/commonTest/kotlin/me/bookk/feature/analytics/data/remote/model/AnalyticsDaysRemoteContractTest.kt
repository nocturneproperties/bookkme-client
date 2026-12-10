package me.bookk.feature.analytics.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class AnalyticsDaysRemoteContractTest {

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map { index ->
            val number = getElementAnnotations(
                index,
            ).filterIsInstance<ProtoNumber>().single().number
            getElementName(index) to number
        }
    }

    @Test
    fun `AnalyticsDays field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsDaysRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("currency" to 1, "scale" to 2, "days" to 3), fields)
    }

    @Test
    fun `AnalyticsDay field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsDayRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf(
                "day" to 1,
                "employeeId" to 2,
                "completed" to 3,
                "cancelled" to 4,
                "noShow" to 5,
                "unresolved" to 6,
                "scheduled" to 7,
                "earned" to 8,
                "lost" to 9,
                "scheduledValue" to 10,
                "upsellValue" to 11,
                "upsellVisits" to 12,
                "bookedMinutes" to 13,
                "fromNow" to 14,
                "onlineCount" to 15,
                "lastMinuteCancellations" to 16,
                "leadTimeDays" to 17,
                "completedByHour" to 18,
                "services" to 19,
                "requests" to 20,
            ),
            fields,
        )
    }

    @Test
    fun `AnalyticsFromNow field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsFromNowRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("bookedMinutes" to 1, "scheduledValue" to 2, "scheduled" to 3), fields)
    }

    @Test
    fun `AnalyticsBucket field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsBucketRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("start" to 1, "count" to 2), fields)
    }

    @Test
    fun `AnalyticsServiceTotal field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsServiceTotalRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("serviceId" to 1, "completed" to 2, "revenue" to 3), fields)
    }

    @Test
    fun `AnalyticsRequestTotals field numbers match the backend schema`() = runUnitTest {
        given()
        val descriptor = AnalyticsRequestTotalsRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("created" to 1, "expired" to 6), fields)
    }
}
