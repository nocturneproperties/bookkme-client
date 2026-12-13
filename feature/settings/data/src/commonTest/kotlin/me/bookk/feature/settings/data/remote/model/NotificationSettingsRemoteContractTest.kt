package me.bookk.feature.settings.data.remote.model

import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationSettingsRemoteContractTest {

    private fun SerialDescriptor.protoFields(): List<Pair<String, Int>> {
        return (0 until elementsCount).map { i ->
            val number = getElementAnnotations(i).filterIsInstance<ProtoNumber>().single().number
            getElementName(i) to number
        }
    }

    @Test
    fun `NotificationSettings carries the personal and business groups`() = runUnitTest {
        given()
        val descriptor = NotificationSettingsRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(
            listOf("id" to 1, "userId" to 2, "channels" to 4, "personal" to 5, "business" to 6),
            fields,
        )
    }

    @Test
    fun `NotificationSettingsUpdate carries the personal and business groups`() = runUnitTest {
        given()
        val descriptor = UpdateNotificationSettingsRequestRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("id" to 1, "channels" to 3, "personal" to 4, "business" to 5), fields)
    }

    @Test
    fun `PersonalNotifications field order matches the backend schema`() = runUnitTest {
        given()
        val descriptor = PersonalNotificationsRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("appointments" to 1, "reminders" to 2), fields)
    }

    @Test
    fun `BusinessNotifications field order matches the backend schema`() = runUnitTest {
        given()
        val descriptor = BusinessNotificationsRemote.serializer().descriptor

        whenn()
        val fields = descriptor.protoFields()

        then()
        assertEquals(listOf("appointments" to 1, "reminders" to 2, "schedule" to 3), fields)
    }
}
