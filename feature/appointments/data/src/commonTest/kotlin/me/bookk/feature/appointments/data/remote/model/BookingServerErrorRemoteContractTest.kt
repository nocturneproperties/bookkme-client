package me.bookk.feature.appointments.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class BookingServerErrorRemoteContractTest {

    private fun SerialDescriptor.wireFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map {
            getElementName(it) to
                getElementAnnotations(it).filterIsInstance<ProtoNumber>().single().number
        }
    }

    @Test
    fun `booking error wire fields match the backend schema`() = runUnitTest {
        given()
        val descriptor = BookingServerErrorRemote.serializer().descriptor

        whenn()
        val fields = descriptor.wireFields()

        then()
        assertEquals(
            listOf(
                "errorCode" to 1,
                "message" to 2,
                "conflicts" to 3,
                "breakMinutes" to 4,
                "workingHours" to 5,
            ),
            fields,
        )
    }

    @Test
    fun `conflict wire fields match the backend schema`() = runUnitTest {
        given()
        val descriptor = TimeSlotRemote.serializer().descriptor

        whenn()
        val fields = descriptor.wireFields()

        then()
        assertEquals(listOf("start" to 1, "end" to 2), fields)
    }
}
