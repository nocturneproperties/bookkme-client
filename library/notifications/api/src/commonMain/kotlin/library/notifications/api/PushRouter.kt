package library.notifications.api

import me.bookk.core.Logger

private const val PUSH_TYPE_KEY = "type"

class PushRouter(
    private val notificationManager: LocalNotificationManager,
    private val handlers: List<DataPushHandler>,
) {

    private val logger = Logger.create("PushRouter")

    fun route(notification: LocalNotification?, data: Map<String, String>) {
        if (notification != null) {
            notificationManager.show(notification)
        } else {
            handleData(data)
        }
    }

    private fun handleData(data: Map<String, String>) {
        handlers.firstOrNull { it.type == data[PUSH_TYPE_KEY] }?.let { handler ->
            runCatching { handler.handle(data) }.onFailure { logger.e(it) }
        }
    }
}
