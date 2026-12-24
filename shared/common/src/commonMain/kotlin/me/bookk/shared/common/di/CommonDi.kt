package me.bookk.shared.common.di

import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import me.bookk.core.Logger
import me.bookk.core.config.AppStartFetchInterval
import me.bookk.core.config.ClientAppUrl
import me.bookk.core.config.SiteUrl
import me.bookk.core.config.TelegramBot
import me.bookk.core.coroutine.createApplicationScope
import me.bookk.core.presentation.di.presentationCoreModule
import me.bookk.core.presentation.error.ErrorMapper
import me.bookk.shared.common.BuildKonfig
import me.bookk.shared.common.ErrorMapperImpl
import me.bookk.shared.common.LoggerImpl
import me.bookk.shared.common.relyingPartyOf
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

fun initLogging() {
    if (BuildKonfig.DEBUG) Napier.base(DebugAntilog())
    Logger.initFactory { LoggerImpl(it) }
}

fun commonModule(): Module {
    return module {
        single<ErrorMapper> { ErrorMapperImpl() }
        single<CoroutineScope> { createApplicationScope() }
        single { appStartFetchInterval() }
        single { SiteUrl(BuildKonfig.SITE_URL) }
        single { ClientAppUrl(BuildKonfig.CLIENT_APP_URL) }
        single { TelegramBot(BuildKonfig.TELEGRAM_BOT_USERNAME) }
        single<String>(named("relyingParty")) { relyingPartyOf(BuildKonfig.BASE_URL) }
        includes(
            presentationCoreModule(),
            networkModule(),
        )
    }
}

private fun appStartFetchInterval(): AppStartFetchInterval {
    return AppStartFetchInterval(if (BuildKonfig.DEBUG) Duration.ZERO else 30.minutes)
}
