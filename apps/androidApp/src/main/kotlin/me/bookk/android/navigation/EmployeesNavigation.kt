package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.employees.presentation.EmployeesDestinations
import me.bookk.feature.employees.presentation.EmployeesNavigation

internal fun employeesNavigation(backStack: BackStack): EmployeesNavigation {
    return EmployeesNavigation(
        toInviteEmployee = { backStack.push(EmployeesDestinations.InviteEmployee(it)) },
        toEditEmployee = { id, name ->
            backStack.push(EmployeesDestinations.EditEmployee(id, name))
        },
        onBack = backStack::pop,
    )
}
