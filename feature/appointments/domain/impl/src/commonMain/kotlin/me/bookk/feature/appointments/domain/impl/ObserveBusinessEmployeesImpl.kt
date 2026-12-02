package me.bookk.feature.appointments.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.bookk.feature.appointments.domain.api.ObserveBusinessEmployees
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import me.bookk.feature.employees.domain.api.GetEmployees

internal class ObserveBusinessEmployeesImpl(
    private val getEmployees: GetEmployees,
) : ObserveBusinessEmployees {

    override fun invoke(): Flow<List<EmployeeSnapshot>> {
        return getEmployees.flow()
            .map { employees ->
                employees.map { EmployeeSnapshot(it.id, it.userId, it.fullName) }
            }
    }
}
