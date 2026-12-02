package me.bookk.feature.employees.presentation.screen.invite

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.employees.presentation.EmployeesDestinations
import me.bookk.feature.employees.presentation.EmployeesNavigation
import me.bookk.feature.employees.presentation.LocalNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.inviteEmployeeScreen(navigation: EmployeesNavigation) {
    entry<EmployeesDestinations.InviteEmployee> { route ->
        val viewModel: InviteEmployeeViewModel = koinViewModel { parametersOf(route.businessId) }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            InviteEmployeeScreen(viewModel.uiState)
            ObserveNotifications(viewModel.uiState.notifications)
            ObserveNavigation(viewModel.uiState.navigation) {
                when (it) {
                    InviteEmployeeDestinations.Back -> navigation.onBack()
                }
            }
        }
    }
}
