package me.bookk.feature.authorization.domain.impl

import me.bookk.core.domain.fetch.SignInAction
import me.bookk.feature.authorization.domain.datasource.cachekey.CacheKeyDataSource

internal class UnlockClientDatabase(
    private val cacheKeyDataSource: CacheKeyDataSource,
) : SignInAction {
    override suspend fun doOnSignIn() {
        val key = cacheKeyDataSource.getCacheKey()
        cacheKeyDataSource.unlockDatabase(key)
    }
}
