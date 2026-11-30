package me.bookk.feature.clients.domain.datasource

object ClientErrorCodes {
    private const val BASE = 200000

    const val CLIENT_EXISTS = BASE + 4
    const val ACTION_CONFIRMATION_INVALID = BASE + 40
    const val CLIENT_VALIDATION_ERROR = BASE + 5
    const val CLIENT_NOT_EXISTS = BASE + 6
    const val CLIENT_MISSING_CONTACT_INFO = BASE + 25
    const val CLIENTS_LIMIT_REACHED = BASE + 46
}
