package library.notifications.api

import kotlinx.coroutines.flow.first
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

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

    private class FakeOpenedPushHandler(
        override val types: Set<String>,
        private val target: PushTarget?,
        private val error: Throwable? = null,
    ) : OpenedPushHandler {
        val opened = mutableListOf<Map<String, String>>()

        override fun target(data: Map<String, String>): PushTarget? {
            opened += data
            error?.let { throw it }
            return target
        }
    }

    private class Fixture(
        handlerError: Throwable? = null,
        requestTarget: PushTarget? = PushTarget.AppointmentRequests(Uuid.random()),
    ) {
        val notificationManager = FakeLocalNotificationManager()
        val resolvedHandler = FakeDataPushHandler("appointment.request_resolved", handlerError)
        val otherHandler = FakeDataPushHandler("other")
        val requestHandler = FakeOpenedPushHandler(
            types = setOf("appointment.request_created"),
            target = requestTarget,
            error = handlerError,
        )
        val otherOpenedHandler = FakeOpenedPushHandler(
            types = setOf("account.data_export_ready"),
            target = PushTarget.PersonalDataExport,
        )
        val pendingTarget = PendingPushTarget()
        val sut = PushRouter(
            notificationManager = notificationManager,
            handlers = listOf(otherHandler, resolvedHandler),
            openedHandlers = listOf(otherOpenedHandler, requestHandler),
            pendingTarget = pendingTarget,
        )
    }

    private val resolvedData = mapOf(
        "type" to "appointment.request_resolved",
        "appointmentRequestId" to "42",
    )

    private val requestCreatedData = mapOf(
        "type" to "appointment.request_created",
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
    fun `passes data of push with notification to handler of its type`() = runUnitTest {
        given()
        val fixture = Fixture()
        val notification = LocalNotification(id = "id", title = "title", body = "body")

        whenn()
        fixture.sut.route(notification = notification, data = resolvedData)

        then()
        assertEquals(listOf(resolvedData), fixture.resolvedHandler.handled)
        assertTrue(fixture.otherHandler.handled.isEmpty())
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

    @Test
    fun `passes opened push to handler of its type`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.open(requestCreatedData)

        then()
        assertEquals(listOf(requestCreatedData), fixture.requestHandler.opened)
        assertTrue(fixture.otherOpenedHandler.opened.isEmpty())
    }

    @Test
    fun `keeps target of opened push until it is shown`() = runUnitTest {
        given()
        val target = PushTarget.AppointmentRequests(Uuid.random())
        val fixture = Fixture(requestTarget = target)

        whenn()
        fixture.sut.open(requestCreatedData)

        then()
        assertEquals(target, fixture.pendingTarget.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `ignores opened push with unknown type`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.open(mapOf("type" to "account.dormancy_warning"))

        then()
        assertTrue(fixture.requestHandler.opened.isEmpty())
        assertTrue(fixture.otherOpenedHandler.opened.isEmpty())
        assertNull(fixture.pendingTarget.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `ignores opened push without type`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut.open(mapOf("appointmentRequestId" to "42"))

        then()
        assertNull(fixture.pendingTarget.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `keeps no target when handler finds none in opened push`() = runUnitTest {
        given()
        val fixture = Fixture(requestTarget = null)

        whenn()
        fixture.sut.open(requestCreatedData)

        then()
        assertNull(fixture.pendingTarget.observe(PushTargetConsumer.DASHBOARD).first())
    }

    @Test
    fun `completes when opened push handler fails`() = runUnitTest {
        given()
        val fixture = Fixture(handlerError = IllegalStateException("failed"))

        whenn()
        val result = runCatching { fixture.sut.open(requestCreatedData) }

        then()
        assertTrue(result.isSuccess)
        assertNull(fixture.pendingTarget.observe(PushTargetConsumer.DASHBOARD).first())
    }
}
