package me.bookk.feature.authorization.data.di

import me.bookk.feature.authorization.data.datasource.CommonCacheKeyDataSource
import me.bookk.feature.authorization.data.local.BrowserWebAuthn
import me.bookk.feature.authorization.data.local.JsPassKeyManager
import me.bookk.feature.authorization.data.local.WebAuthn
import me.bookk.feature.authorization.domain.datasource.cachekey.CacheKeyDataSource
import me.bookk.feature.authorization.domain.datasource.registration.PassKeyManager
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual fun authDataPlatformModule(): Module = module {
    factoryOf(::BrowserWebAuthn) bind WebAuthn::class
    factory { JsPassKeyManager(get(named("relyingParty")), get()) } bind PassKeyManager::class
    singleOf(::CommonCacheKeyDataSource) bind CacheKeyDataSource::class
}
