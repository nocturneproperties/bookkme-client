package me.bookk.feature.authorization.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.get
import me.bookk.core.data.DataSource
import me.bookk.database.DatabaseUnlocker
import me.bookk.feature.authorization.data.remote.api.AuthRouting.Api.Auth
import me.bookk.feature.authorization.data.remote.model.CacheKeyRemote
import me.bookk.feature.authorization.domain.datasource.cachekey.CacheKeyDataSource

internal class CommonCacheKeyDataSource(
    private val httpClient: HttpClient,
    private val databaseUnlocker: DatabaseUnlocker,
) : DataSource(),
    CacheKeyDataSource {

    override suspend fun getCacheKey() = mapExceptions {
        httpClient.get(Auth.CacheKey()).body<CacheKeyRemote>().key
    }

    override suspend fun unlockDatabase(key: ByteArray) {
        databaseUnlocker.unlock(key)
    }
}
