package me.bookk.feature.settings.presentation.passkey

import me.bookk.core.presentation.navigation.NavigationDestination

sealed class PasskeyNavigationDestination : NavigationDestination() {
    data object Back : PasskeyNavigationDestination()
    data object KeepDemo : PasskeyNavigationDestination()
}
