package me.bookk.android.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import me.bookk.feature.employees.presentation.EmployeesDestinations
import me.bookk.feature.employees.presentation.EmployeesNavigation

@Composable
fun rememberEmployeesNavigation(controller: NavController) = remember(controller) {
    EmployeesNavigation(
        toInviteEmployee = { controller.navigate(EmployeesDestinations.InviteEmployee(it)) },
        toEditEmployee = { id, name ->
            controller.navigate(EmployeesDestinations.EditEmployee(id, name))
        },
        onBack = { controller.popBackStack() },
    )
}
