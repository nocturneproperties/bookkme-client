package me.bookk.feature.employees.domain.impl

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing
import me.bookk.feature.employees.domain.api.IsBusinessOwner
import me.bookk.feature.employees.domain.api.UpdateEmployee
import me.bookk.feature.employees.domain.api.UpdateEmployee.Error
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.employees.domain.datasource.EmployeeDataSource
import me.bookk.feature.employees.domain.datasource.EmployeeErrorCodes

internal class UpdateEmployeeImpl(
    private val dataSource: EmployeeDataSource,
    private val isBusinessOwner: IsBusinessOwner,
    private val getBusinesses: GetBusinesses,
) : UpdateEmployee {
    override suspend fun invoke(employee: Employee): Employee {
        return send(employee.withNormalizedLabel().withFollowedSchedule())
    }

    private fun Employee.withNormalizedLabel(): Employee {
        val normalized = label?.trim()?.takeIf { it.isNotEmpty() }
        if ((normalized?.length ?: 0) > Employee.LABEL_MAX_LENGTH) throw Error.LabelTooLong()
        return copy(label = normalized)
    }

    private suspend fun Employee.withFollowedSchedule(): Employee {
        if (scheduleFollowing == ScheduleFollowing.OWN) return this

        val business = getBusinesses.flow(setOf(businessId)).first().firstOrNull() ?: return this
        return copy(schedule = scheduleFollowing.scheduleFor(schedule, business.schedule))
    }

    private suspend fun send(employee: Employee): Employee {
        return runCatching {
            if (canUpdatePermissions(employee)) {
                sendUpdates(employee)
            } else {
                dataSource.updateEmployee(employee)
            }
        }
            .onBusinessError { error ->
                when (error.errorCode) {
                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_VALIDATION_ERROR -> {
                        throw Error.ValidationError(error)
                    }

                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_ACTIVE_DAY_WITHOUT_WORK_HOURS -> {
                        throw Error.ActiveDayWithoutWorkHours(error)
                    }

                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_EMPTY_WORK_HOUR_RANGE -> {
                        throw Error.EmptyWorkHourRange(error)
                    }

                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_INVALID_DAY_OFF_RANGE -> {
                        throw Error.InvalidDayOffRange(error)
                    }

                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_SCHEDULE_FOLLOWS_BUSINESS -> {
                        throw Error.ScheduleFollowsBusiness(error)
                    }

                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_EXTRA_WORK_DAY_WITHOUT_WORK_HOURS -> {
                        throw Error.ExtraWorkDayWithoutWorkHours(error)
                    }

                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_EXTRA_WORK_DAY_IN_PAST -> {
                        throw Error.ExtraWorkDayInPast(error)
                    }

                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_DUPLICATE_EXTRA_WORK_DAY -> {
                        throw Error.DuplicateExtraWorkDay(error)
                    }

                    EmployeeErrorCodes.BUSINESS_EMPLOYEE_EXTRA_WORK_DAYS_LIMIT_REACHED -> {
                        throw Error.ExtraWorkDaysLimitReached(error)
                    }

                    EmployeeErrorCodes.BUSINESS_INSUFFICIENT_GRANT_PERMISSION -> {
                        throw Error.InsufficientGrant(error)
                    }
                }
            }
            .getOrThrow()
            .also {
                dataSource.saveEmployeesInDb(listOf(it))
            }
    }

    private suspend fun canUpdatePermissions(employee: Employee): Boolean {
        return isBusinessOwner(employee.businessId) &&
            !isBusinessOwner(employee.userId, employee.businessId)
    }

    private suspend fun sendUpdates(employee: Employee) = coroutineScope {
        val profile = async { dataSource.updateEmployee(employee) }
        val permissions = async {
            dataSource.updateEmployeePermissions(
                employee.businessId,
                employee.id,
                employee.permissions,
            )
        }
        profile.await().copy(permissions = permissions.await().permissions)
    }
}
