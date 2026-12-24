package me.bookk.feature.authorization.domain.impl.di

import me.bookk.core.domain.fetch.SignInAction
import me.bookk.feature.authorization.domain.impl.UnlockClientDatabase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

fun authWebDomainModule(): Module {
    return module {
        factoryOf(::UnlockClientDatabase) bind SignInAction::class
    }
}
