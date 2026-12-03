package library.notifications.api

interface OpenedPushHandler {
    val types: Set<String>

    fun target(data: Map<String, String>): PushTarget?
}
