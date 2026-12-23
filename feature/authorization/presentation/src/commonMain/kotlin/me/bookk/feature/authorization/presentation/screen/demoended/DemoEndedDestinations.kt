package me.bookk.feature.authorization.presentation.screen.demoended

import me.bookk.core.presentation.navigation.NavigationDestination

sealed class DemoEndedDestinations : NavigationDestination() {
    data object KeepDemo : DemoEndedDestinations()
}
