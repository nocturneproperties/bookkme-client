package me.bookk.feature.settings.presentation.demobanner

import me.bookk.core.presentation.navigation.NavigationDestination

sealed class DemoBannerDestinations : NavigationDestination() {
    data object KeepDemo : DemoBannerDestinations()
}
