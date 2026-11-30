package library.notifications.api

import org.koin.core.component.KoinComponent
import org.koin.core.component.get

object NotificationBridge : KoinComponent {

    private val router: PushRouter by lazy {
        PushRouter(get(), getKoin().getAll())
    }

    fun receivePush(notification: LocalNotification?, data: Map<String, String>) {
        router.route(notification, data)
    }
}
