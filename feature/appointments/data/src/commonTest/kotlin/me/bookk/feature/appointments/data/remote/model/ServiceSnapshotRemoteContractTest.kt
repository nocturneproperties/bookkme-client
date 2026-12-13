package me.bookk.feature.appointments.data.remote.model

import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class ServiceSnapshotRemoteContractTest {
    @Test
    fun `service snapshot carries the group name at wire number six`() = runUnitTest {
        given()
        val descriptor = ServiceSnapshotRemote.serializer().descriptor

        whenn()
        val fields = (0 until descriptor.elementsCount).map {
            descriptor.getElementName(it) to
                descriptor.getElementAnnotations(it).filterIsInstance<ProtoNumber>().single().number
        }

        then()
        assertEquals(
            listOf(
                "id" to 1,
                "name" to 2,
                "groupId" to 3,
                "price" to 4,
                "duration" to 5,
                "groupName" to 6,
            ),
            fields,
        )
    }
}
