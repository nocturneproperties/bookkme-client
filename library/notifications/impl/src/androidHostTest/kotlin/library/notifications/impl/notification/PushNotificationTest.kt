package library.notifications.impl.notification

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class PushNotificationTest {

    @Test
    fun `keeps title, body and data of push`() = runUnitTest {
        given()
        val data = mapOf("appointmentRequestId" to "42")

        whenn()
        val result = pushNotification(
            tag = null,
            messageId = "message",
            title = "New request",
            body = "Tomorrow at 10:00",
            data = data,
        )

        then()
        assertEquals("New request", result?.title)
        assertEquals("Tomorrow at 10:00", result?.body)
        assertEquals(data, result?.data)
    }

    @Test
    fun `identifies push by its tag`() = runUnitTest {
        given()
        val tag = "appointment_request:42"

        whenn()
        val result = pushNotification(
            tag = tag,
            messageId = "message",
            title = "title",
            body = "body",
            data = emptyMap(),
        )

        then()
        assertEquals(tag, result?.id)
    }

    @Test
    fun `identifies untagged push by its message id`() = runUnitTest {
        given()
        val messageId = "message"

        whenn()
        val result = pushNotification(
            tag = null,
            messageId = messageId,
            title = "title",
            body = "body",
            data = emptyMap(),
        )

        then()
        assertEquals(messageId, result?.id)
    }

    @Test
    fun `identifies push without tag and message id`() = runUnitTest {
        given()

        whenn()
        val result = pushNotification(
            tag = null,
            messageId = null,
            title = "title",
            body = "body",
            data = emptyMap(),
        )

        then()
        assertNotNull(result?.id)
    }

    @Test
    fun `shows nothing for push without title`() = runUnitTest {
        given()

        whenn()
        val result = pushNotification(
            tag = null,
            messageId = "message",
            title = null,
            body = "body",
            data = emptyMap(),
        )

        then()
        assertNull(result)
    }
}
