package me.bookk.feature.authorization.data.datasource

import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.data.BusinessServerError
import me.bookk.core.domain.entity.Error
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes

internal suspend fun <T> reportingDemoExpiry(request: suspend () -> T): T {
    return try {
        request()
    } catch (rejected: ClientRequestException) {
        throw rejected.toDemoExpired() ?: rejected
    }
}

private suspend fun ClientRequestException.toDemoExpired(): Error.BusinessError? {
    if (response.status != HttpStatusCode.Unauthorized) return null

    return runSuspendCatching { response.body<BusinessServerError>() }
        .getOrNull()
        ?.takeIf { it.errorCode == AuthErrorCodes.DEMO_EXPIRED }
        ?.let { Error.BusinessError(it.errorCode, it.message) }
}
