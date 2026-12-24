package me.bookk.feature.employees.presentation.screen.edit

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.designsystem.components.ObserveNavigation
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.feature.employees.presentation.EmployeesDestinations
import me.bookk.feature.employees.presentation.EmployeesNavigation
import me.bookk.feature.employees.presentation.LocalNavigation
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

internal fun EntryProviderScope<Any>.editEmployeeScreen(navigation: EmployeesNavigation) {
    entry<EmployeesDestinations.EditEmployee> { route ->
        val viewModel: EditEmployeeViewModel = koinViewModel {
            parametersOf(route.id, route.name)
        }
        CompositionLocalProvider(LocalNavigation provides navigation) {
            ObserveNotifications(viewModel.uiState.notifications)
            BackHandler { viewModel.uiState.appBar.onBackClick?.invoke() }
            SendLifecycleEventsTo(viewModel)
            EditEmployeeScreen(viewModel.uiState, navigation.servicesPicker)
        }
        ObserveNavigation(viewModel.uiState.navigation) {
            when (it) {
                EditEmployeeDestinations.Back -> navigation.onBack()
            }
        }
    }
}
