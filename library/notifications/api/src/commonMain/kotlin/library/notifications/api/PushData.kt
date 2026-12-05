package library.notifications.api

import kotlin.uuid.Uuid

const val BUSINESS_ID_PUSH_KEY = "businessId"

fun Map<String, String>.pushUuid(key: String): Uuid? {
    return get(key)?.let { Uuid.parseOrNull(it) }
}
