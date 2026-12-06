package me.bookk.feature.services.domain.impl.service

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.employees.domain.api.GetEmployees
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.services.domain.api.service.GetServiceEmployees
import me.bookk.feature.services.domain.api.service.entity.ServiceEmployee
import kotlin.uuid.Uuid

internal class GetServiceEmployeesImpl(
    private val observeUserBusinessesChanges: ObserveUserBusinessesChanges,
    private val getEmployees: GetEmployees,
) : GetServiceEmployees {

    override fun flow(businessId: Uuid): Flow<List<ServiceEmployee>> {
        return observeAccess(businessId)
            .flatMapLatest { access -> observeEmployees(businessId, access) }
    }

    override suspend fun refresh(businessId: Uuid) {
        if (observeAccess(businessId).first() is Access.Employees) {
            getEmployees.refresh(businessId)
        }
    }

    private fun observeAccess(businessId: Uuid): Flow<Access> {
        return observeUserBusinessesChanges()
            .map { businesses -> businesses.firstOrNull { it.id == businessId }.toAccess() }
            .distinctUntilChanged()
    }

    private fun observeEmployees(businessId: Uuid, access: Access): Flow<List<ServiceEmployee>> {
        return when (access) {
            is Access.Employees -> {
                getEmployees.flow().map { employees ->
                    employees
                        .filter { it.businessId == businessId }
                        .map { it.toServiceEmployee(access) }
                }
            }

            Access.Nobody -> {
                flowOf(emptyList())
            }
        }
    }

    private fun Business?.toAccess(): Access {
        val employees = this?.permissions?.employees
        val employeeId = this?.employeeId
        return when {
            employees?.update == true -> Access.Employees(employeeId, canAssignOthers = true)

            employees?.view == true && employeeId != null -> Access.Employees(
                employeeId,
                canAssignOthers = false,
            )

            else -> Access.Nobody
        }
    }

    private fun Employee.toServiceEmployee(access: Access.Employees): ServiceEmployee {
        val isCurrentUser = id == access.ownEmployeeId
        return ServiceEmployee(
            id = id,
            fullName = fullName,
            label = label,
            serviceIds = services.map { it.id }.toSet(),
            isCurrentUser = isCurrentUser,
            isPickable = access.canAssignOthers || isCurrentUser,
        )
    }

    private sealed interface Access {
        data class Employees(
            val ownEmployeeId: Uuid?,
            val canAssignOthers: Boolean,
        ) : Access

        data object Nobody : Access
    }
}
