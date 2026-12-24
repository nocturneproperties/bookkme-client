package me.bookk.feature.authorization.domain.datasource.recovery

interface AccountRecoverySessionDataSource {
    fun get(): AccountRecoverySession?
    fun save(session: AccountRecoverySession)
    fun clear()
}
