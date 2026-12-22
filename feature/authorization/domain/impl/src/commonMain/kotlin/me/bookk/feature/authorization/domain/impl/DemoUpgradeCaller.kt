package me.bookk.feature.authorization.domain.impl

import kotlinx.coroutines.flow.first
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.Error
import me.bookk.feature.authorization.domain.datasource.AuthErrorCodes
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource

internal class DemoUpgradeCaller(
    private val authorizationDataSource: AuthorizationDataSource,
) {
    suspend fun <T> request(send: suspend (refreshToken: String?) -> T): T {
        if (isDemoEnded()) return sendForEndedDemo(send)

        return runSuspendCatching { send(null) }
            .getOrElse { resendIfDemoEnded(it, send) }
    }

    private suspend fun <T> resendIfDemoEnded(
        error: Throwable,
        send: suspend (refreshToken: String?) -> T,
    ): T {
        if (error !is Error.Unauthorized || !isDemoEnded()) throw error

        return sendForEndedDemo(send)
    }

    private suspend fun <T> sendForEndedDemo(send: suspend (refreshToken: String?) -> T): T {
        return runSuspendCatching { send(authorizationDataSource.getRefreshToken()) }
            .getOrElse { throw it.asDemoOverWhenUnknown() }
    }

    private fun Throwable.asDemoOverWhenUnknown(): Throwable {
        return if (this is Error.Unauthorized) {
            Error.BusinessError(AuthErrorCodes.DEMO_EXPIRED, message.orEmpty())
        } else {
            this
        }
    }

    private suspend fun isDemoEnded(): Boolean {
        return authorizationDataSource.isDemoEndedFlow().first()
    }
}
