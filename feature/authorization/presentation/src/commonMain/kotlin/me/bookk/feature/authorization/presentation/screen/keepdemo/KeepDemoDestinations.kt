package me.bookk.feature.authorization.presentation.screen.keepdemo

import me.bookk.core.presentation.navigation.NavigationDestination
import me.bookk.feature.authorization.domain.api.StartDemoUpgrade

sealed class KeepDemoDestinations : NavigationDestination() {
    data object Back : KeepDemoDestinations()

    data class VerifyEmail(
        val pendingDemoUpgrade: StartDemoUpgrade.PendingDemoUpgrade,
    ) : KeepDemoDestinations()
}
