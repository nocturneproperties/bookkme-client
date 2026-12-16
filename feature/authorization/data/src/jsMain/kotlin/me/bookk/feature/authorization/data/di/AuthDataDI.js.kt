package me.bookk.feature.authorization.data.di

import me.bookk.feature.authorization.data.datasource.CommonCacheKeyDataSource
import me.bookk.feature.authorization.data.local.JsPassKeyManager
import me.bookk.feature.authorization.domain.datasource.cachekey.CacheKeyDataSource
import me.bookk.feature.authorization.domain.datasource.registration.PassKeyManager
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual fun authDataPlatformModule(): Module = module {
    factoryOf(::JsPassKeyManager) bind PassKeyManager::class
    singleOf(::CommonCacheKeyDataSource) bind CacheKeyDataSource::class
}
