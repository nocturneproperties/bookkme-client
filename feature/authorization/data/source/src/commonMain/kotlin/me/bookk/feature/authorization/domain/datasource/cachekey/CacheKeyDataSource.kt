package me.bookk.feature.authorization.domain.datasource.cachekey

interface CacheKeyDataSource {
    suspend fun getCacheKey(): ByteArray
    suspend fun unlockDatabase(key: ByteArray)
}
