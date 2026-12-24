package me.bookk.feature.authorization.domain.impl

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.authorization.domain.api.KeepBusinessAccessCached
import me.bookk.feature.business.domain.api.business.CacheBusinessAccess

internal class KeepBusinessAccessCachedImpl(
    private val cacheBusinessAccess: CacheBusinessAccess,
) : KeepBusinessAccessCached {

    override fun invoke(): Flow<*> {
        return cacheBusinessAccess()
    }
}
