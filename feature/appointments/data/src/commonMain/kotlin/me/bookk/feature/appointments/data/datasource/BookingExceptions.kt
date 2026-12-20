package me.bookk.feature.appointments.data.datasource

import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.data.DataSource
import me.bookk.feature.appointments.data.remote.model.BookingServerErrorRemote
import me.bookk.feature.appointments.domain.api.entity.BookingError

internal suspend fun <T> DataSource.mapBookingExceptions(action: suspend () -> T): T =
    mapExceptions {
        try {
            action()
        } catch (e: ResponseException) {
            throw e.response.bookingError() ?: e
        }
    }

private suspend fun HttpResponse.bookingError(): BookingError? {
    if (!isBookingErrorBody()) return null

    return runSuspendCatching { body<BookingServerErrorRemote>() }.getOrNull()?.toDomain()
}

private fun HttpResponse.isBookingErrorBody(): Boolean {
    return status == HttpStatusCode.UnprocessableEntity &&
        contentType()?.match(ContentType.Application.ProtoBuf) == true
}
