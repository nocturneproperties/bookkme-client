package me.bookk.feature.appointments.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.feature.appointments.presentation.screen.create.appointmentCreateScreen
import me.bookk.feature.appointments.presentation.screen.details.appointmentDetailsScreen
import me.bookk.feature.appointments.presentation.screen.edit.appointmentEditScreen
import me.bookk.feature.appointments.presentation.screen.history.appointmentHistoryScreen
import me.bookk.feature.appointments.presentation.screen.list.appointmentRequestListScreen
import me.bookk.feature.appointments.presentation.screen.request.appointmentRequestsScreen
import me.bookk.feature.appointments.presentation.screen.request.edit.appointmentRequestEditScreen
import me.bookk.feature.appointments.presentation.screen.settings.appointmentSettingsScreen

fun EntryProviderScope<Any>.appointmentsEntries(navigation: AppointmentNavigation) {
    appointmentRequestListScreen(navigation)
    appointmentCreateScreen(navigation)
    appointmentDetailsScreen(navigation)
    appointmentEditScreen(navigation)
    appointmentRequestsScreen(navigation)
    appointmentRequestEditScreen(navigation)
    appointmentSettingsScreen(navigation)
    appointmentHistoryScreen(navigation)
}
