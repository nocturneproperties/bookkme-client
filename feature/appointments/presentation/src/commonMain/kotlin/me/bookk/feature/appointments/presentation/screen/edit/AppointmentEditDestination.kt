package me.bookk.feature.appointments.presentation.screen.edit

import me.bookk.core.presentation.navigation.NavigationDestination

sealed class AppointmentEditDestination : NavigationDestination() {
    data object Back : AppointmentEditDestination()
}
