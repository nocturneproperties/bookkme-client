package me.bookk.feature.authorization.data.datasource

import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySession
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySessionDataSource

internal class InMemoryAccountRecoverySessionDataSource :
    AccountRecoverySessionDataSource,
    LogOutAction {

    private val session = MutableStateFlow<AccountRecoverySession?>(null)

    override fun get(): AccountRecoverySession? {
        return session.value
    }

    override fun save(session: AccountRecoverySession) {
        this.session.value = session
    }

    override fun clear() {
        session.value = null
    }

    override suspend fun doOnLogOut() {
        clear()
    }
}
