package me.bookk.feature.authorization.presentation.screen.demo

import me.bookk.core.presentation.navigation.NavigationDestination

sealed class DemoDestinations : NavigationDestination() {
    data object Back : DemoDestinations()
}
