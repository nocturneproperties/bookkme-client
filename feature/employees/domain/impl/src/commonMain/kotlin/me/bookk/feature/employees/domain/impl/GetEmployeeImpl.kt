package me.bookk.feature.employees.domain.impl

import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.employees.domain.api.GetEmployee
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.employees.domain.datasource.EmployeeDataSource
import me.bookk.feature.employees.domain.datasource.EmployeeErrorCodes
import kotlin.uuid.Uuid

internal class GetEmployeeImpl(
    private val dataSource: EmployeeDataSource,
) : GetEmployee {
    override suspend fun invoke(businessId: Uuid, id: Uuid): Employee {
        return dataSource.getEmployeeFromDb(id) ?: fetchEmployee(businessId, id)
    }

    private suspend fun fetchEmployee(businessId: Uuid, id: Uuid): Employee {
        val employee = runSuspendCatching { dataSource.fetchEmployee(businessId, id) }
            .onBusinessError {
                if (it.errorCode == EmployeeErrorCodes.BUSINESS_EMPLOYEE_NOT_EXISTS) {
                    throw GetEmployee.Error.NotFound()
                }
            }
            .getOrThrow()
        dataSource.saveEmployeesInDb(listOf(employee))
        return employee
    }
}
