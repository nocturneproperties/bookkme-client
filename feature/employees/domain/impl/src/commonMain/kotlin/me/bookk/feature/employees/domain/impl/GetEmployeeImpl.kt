package me.bookk.feature.employees.domain.impl

import kotlinx.coroutines.flow.Flow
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

    override fun flow(id: Uuid): Flow<Employee?> {
        return dataSource.observeEmployeeInDb(id)
    }

    override suspend fun refresh(businessId: Uuid, id: Uuid) {
        val employee = runSuspendCatching { dataSource.fetchEmployee(businessId, id) }
            .onBusinessError {
                if (it.errorCode == EmployeeErrorCodes.BUSINESS_EMPLOYEE_NOT_EXISTS) {
                    dataSource.deleteEmployeesInDb(listOf(id))
                    throw GetEmployee.Error.NotFound()
                }
            }
            .getOrThrow()
        dataSource.saveEmployeesInDb(listOf(employee))
    }
}
