package me.bookk.feature.settings.domain.impl

import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.settings.domain.api.LogOutAccount

internal class LogOutAccountImpl(
    private val logOut: LogOut,
) : LogOutAccount {
    override suspend fun invoke() {
        logOut()
    }
}
