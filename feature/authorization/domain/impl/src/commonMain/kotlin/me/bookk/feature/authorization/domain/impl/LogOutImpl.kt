package me.bookk.feature.authorization.domain.impl

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource

internal class LogOutImpl(
    private val authorizationDataSource: AuthorizationDataSource,
    private val logOutActors: List<LogOutAction>,
) : LogOut {
    private val mutex = Mutex()

    override suspend fun invoke() {
        mutex.withLock {
            signOutStoredSession()
            withContext(NonCancellable) { clearLocalData() }
        }
    }

    private suspend fun signOutStoredSession() {
        val hasSession = runCatching {
            authorizationDataSource.getAccessToken() != null
        }.getOrDefault(false)
        if (hasSession) {
            runCatching { authorizationDataSource.signOutDevice() }
        }
    }

    private suspend fun clearLocalData() {
        logOutActors.forEach {
            runCatching { it.doOnLogOut() }
        }
    }
}
