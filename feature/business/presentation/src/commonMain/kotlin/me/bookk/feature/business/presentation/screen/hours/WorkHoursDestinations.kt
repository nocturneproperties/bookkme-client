package me.bookk.feature.business.presentation.screen.hours

import me.bookk.core.presentation.navigation.NavigationDestination

sealed class WorkHoursDestinations : NavigationDestination() {
    data object Back : WorkHoursDestinations()
}
