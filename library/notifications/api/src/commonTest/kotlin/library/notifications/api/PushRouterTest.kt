package library.notifications.api

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PushRouterTest {

    private class FakeLocalNotificationManager : LocalNotificationManager {
        val shown = mutableListOf<LocalNotification>()

        override fun show(notification: LocalNotification) {
            shown += notification
        }

        override fun cancel(id: String) {
        }

        override fun cancelAll() {
        }
    }

    private class FakeDataPushHandler(
        override val type: String,
        private val error: Throwable? = null,
    ) : DataPushHandler {
        val handled = mutableListOf<Map<String, String>>()

        override fun handle(data: Map<String, String>) {
            handled += data
            error?.let { throw it }
        }
    }

    private class Fixture(
        handlerError: Throwable? = null,
    ) {
        val notificationManager = FakeLocalNotificationManager()
        val resolvedHandler = FakeDataPushHandler("appointment_request_resolved", handlerError)
        val otherHandler = FakeDataPushHandler("other")
        val sut = PushRouter(notificationManager, listOf(otherHandler, resolvedHandler))
    }

    private val resolvedData = mapOf(
        "type" to "appointment_request_resolved",
        "appointmentRequestId" to "42",
    )

    @Test
    fun `passes data push to handler of its type`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.route(notification = null, data = resolvedData)

        then()
        assertEquals(listOf(resolvedData), fixture.resolvedHandler.handled)
        assertTrue(fixture.otherHandler.handled.isEmpty())
    }

    @Test
    fun `shows nothing for data push`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.route(notification = null, data = resolvedData)

        then()
        assertTrue(fixture.notificationManager.shown.isEmpty())
    }

    @Test
    fun `ignores data push with unknown type`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.route(notification = null, data = mapOf("type" to "unknown"))

        then()
        assertTrue(fixture.resolvedHandler.handled.isEmpty())
        assertTrue(fixture.otherHandler.handled.isEmpty())
        assertTrue(fixture.notificationManager.shown.isEmpty())
    }

    @Test
    fun `ignores data push without type`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.route(notification = null, data = mapOf("appointmentRequestId" to "42"))

        then()
        assertTrue(fixture.resolvedHandler.handled.isEmpty())
        assertTrue(fixture.otherHandler.handled.isEmpty())
    }

    @Test
    fun `shows push with notification`() = runUnitTest {
        given()
        val fixture = Fixture()
        val notification = LocalNotification(id = "id", title = "title", body = "body")

        whenn()
        fixture.sut.route(notification = notification, data = resolvedData)

        then()
        assertEquals(listOf(notification), fixture.notificationManager.shown)
    }

    @Test
    fun `does not pass push with notification to handler`() = runUnitTest {
        given()
        val fixture = Fixture()
        val notification = LocalNotification(id = "id", title = "title", body = "body")

        whenn()
        fixture.sut.route(notification = notification, data = resolvedData)

        then()
        assertTrue(fixture.resolvedHandler.handled.isEmpty())
    }

    @Test
    fun `completes when handler fails`() = runUnitTest {
        given()
        val fixture = Fixture(handlerError = IllegalStateException("failed"))

        whenn()
        val result = runCatching { fixture.sut.route(notification = null, data = resolvedData) }

        then()
        assertTrue(result.isSuccess)
    }
}
