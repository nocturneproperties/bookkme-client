package me.bookk.feature.authorization.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.elementNames
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DemoStartRemoteContractTest {
    @Test
    fun `demo start request pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = DemoStartRequestRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf(
                "deviceInfo" to 1,
                "acceptedDocuments" to 2,
                "timeZone" to 3,
                "businessKind" to 4,
            ),
            fields,
        )
    }

    @Test
    fun `demo start device info pins the backend wire numbers`() = runUnitTest {
        given()
        val descriptor = DemoStartRequestRemote.serializer().descriptor.getElementDescriptor(0)

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("deviceUUID" to 1, "deviceName" to 2), fields)
    }

    @Test
    fun `accepted documents are always part of a demo start`() = runUnitTest {
        given()
        val descriptor = DemoStartRequestRemote.serializer().descriptor

        whenn()
        val index = descriptor.getElementIndex("acceptedDocuments")

        then()
        assertFalse(descriptor.isElementOptional(index))
        assertFalse(descriptor.getElementDescriptor(index).isNullable)
    }

    @Test
    fun `business kind can be left out`() = runUnitTest {
        given()
        val descriptor = DemoStartRequestRemote.serializer().descriptor

        whenn()
        val index = descriptor.getElementIndex("businessKind")

        then()
        assertTrue(descriptor.isElementOptional(index))
        assertTrue(descriptor.getElementDescriptor(index).isNullable)
    }

    @Test
    fun `business kinds keep the backend order because the wire carries their position`() =
        runUnitTest {
            given()
            val descriptor = DemoBusinessKindRemote.serializer().descriptor

            whenn()
            val kinds = descriptor.elementNames.toList()

            then()
            assertEquals(
                listOf("GENERAL", "BEAUTY", "FITNESS", "TUTORING", "HEALTH", "EMPTY"),
                kinds,
            )
        }

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map {
            getElementName(it) to
                getElementAnnotations(it).filterIsInstance<ProtoNumber>().single().number
        }
    }
}
