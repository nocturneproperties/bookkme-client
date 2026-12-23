package me.bookk.feature.authorization.debug.di

import me.bookk.core.data.HttpClientType
import me.bookk.feature.authorization.debug.data.CommonDebugSignInDataSource
import me.bookk.feature.authorization.debug.domain.DebugSignInDataSource
import me.bookk.feature.authorization.debug.domain.SignInWithoutPasskey
import me.bookk.feature.authorization.debug.domain.SignInWithoutPasskeyImpl
import org.koin.core.module.dsl.factoryOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

internal fun debugSignInModule() = module {
    single {
        CommonDebugSignInDataSource(get(named(HttpClientType.NO_AUTH)))
    } bind DebugSignInDataSource::class
    factoryOf(::SignInWithoutPasskeyImpl) bind SignInWithoutPasskey::class
}
