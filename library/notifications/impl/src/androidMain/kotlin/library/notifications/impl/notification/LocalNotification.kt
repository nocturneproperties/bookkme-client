package library.notifications.impl.notification

import com.google.firebase.messaging.RemoteMessage
import library.notifications.api.LocalNotification
import kotlin.uuid.Uuid

internal fun RemoteMessage.asLocalNotification(): LocalNotification? {
    return notification?.let {
        pushNotification(
            tag = it.tag,
            messageId = messageId,
            title = it.title,
            body = it.body,
            data = data,
        )
    }
}

internal fun pushNotification(
    tag: String?,
    messageId: String?,
    title: String?,
    body: String?,
    data: Map<String, String>,
): LocalNotification? {
    return title?.let {
        LocalNotification(
            id = tag ?: messageId ?: Uuid.random().toString(),
            title = it,
            body = body.orEmpty(),
            data = data,
        )
    }
}
