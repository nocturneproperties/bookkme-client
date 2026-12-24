package me.bookk.feature.authorization.domain.impl

import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoveryChallenge
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySession
import me.bookk.feature.authorization.domain.datasource.recovery.AccountRecoverySessionDataSource

internal class InMemoryAccountRecoverySessionDataSource : AccountRecoverySessionDataSource {
    var session: AccountRecoverySession? = null

    override fun get(): AccountRecoverySession? {
        return session
    }

    override fun save(session: AccountRecoverySession) {
        this.session = session
    }

    override fun clear() {
        session = null
    }
}

internal fun stubRecoveryChallenge(): AccountRecoveryChallenge {
    return AccountRecoveryChallenge(
        requestId = "recovery-id",
        displayName = "John Doe",
        jsonChallengeData = "{}",
        challenge = "chal",
        userHandle = "handle",
    )
}
