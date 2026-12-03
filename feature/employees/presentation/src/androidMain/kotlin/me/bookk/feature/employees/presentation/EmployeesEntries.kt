package me.bookk.feature.employees.presentation

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.feature.employees.presentation.screen.edit.editEmployeeScreen
import me.bookk.feature.employees.presentation.screen.invite.inviteEmployeeScreen
import me.bookk.feature.employees.presentation.screen.list.employeeListScreen

fun EntryProviderScope<Any>.employeesEntries(navigation: EmployeesNavigation) {
    employeeListScreen(navigation)
    inviteEmployeeScreen(navigation)
    editEmployeeScreen(navigation)
}
