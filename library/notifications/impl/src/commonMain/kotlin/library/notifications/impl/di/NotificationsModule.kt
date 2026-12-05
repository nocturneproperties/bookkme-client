package library.notifications.impl.di

import library.notifications.api.PendingPushTarget
import me.bookk.core.domain.logout.LogOutAction
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.binds
import org.koin.dsl.module

internal expect fun platformNotificationsModule(): Module

fun notificationsModule() = module {
    includes(platformNotificationsModule())
    singleOf(::PendingPushTarget) binds arrayOf(PendingPushTarget::class, LogOutAction::class)
}
