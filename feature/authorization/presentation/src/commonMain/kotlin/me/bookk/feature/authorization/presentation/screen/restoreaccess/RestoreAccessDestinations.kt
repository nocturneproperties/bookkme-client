package me.bookk.feature.authorization.presentation.screen.restoreaccess

import me.bookk.core.presentation.navigation.NavigationDestination
import me.bookk.feature.authorization.domain.api.StartAccountRecovery

sealed class RestoreAccessDestinations : NavigationDestination() {
    data object Back : RestoreAccessDestinations()

    data class EnterCode(
        val pendingRecovery: StartAccountRecovery.PendingRecovery,
    ) : RestoreAccessDestinations()
}
