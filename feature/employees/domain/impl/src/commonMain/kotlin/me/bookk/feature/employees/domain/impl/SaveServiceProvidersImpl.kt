package me.bookk.feature.employees.domain.impl

import kotlinx.coroutines.flow.first
import me.bookk.feature.employees.domain.api.SaveServiceProviders
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.employees.domain.datasource.EmployeeDataSource
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.uuid.Uuid

internal class SaveServiceProvidersImpl(
    private val dataSource: EmployeeDataSource,
) : SaveServiceProviders {
    override suspend fun invoke(service: Service, employeeIds: Set<Uuid>) {
        val changed = dataSource.observeEmployeesDBChanges(service.businessId)
            .first()
            .mapNotNull { it.withService(service, provides = it.id in employeeIds) }
        if (changed.isNotEmpty()) {
            dataSource.saveEmployeesInDb(changed)
        }
    }

    private fun Employee.withService(service: Service, provides: Boolean): Employee? {
        val others = services.filterNot { it.id == service.id }
        val updated = copy(services = if (provides) others + service else others)
        return updated.takeIf { it != this }
    }
}
