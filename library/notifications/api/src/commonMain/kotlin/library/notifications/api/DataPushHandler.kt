package library.notifications.api

interface DataPushHandler {
    val type: String

    fun handle(data: Map<String, String>)
}
