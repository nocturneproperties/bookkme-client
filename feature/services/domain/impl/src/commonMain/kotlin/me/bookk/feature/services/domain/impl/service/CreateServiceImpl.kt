package me.bookk.feature.services.domain.impl.service

import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.employees.domain.api.SaveServiceProviders
import me.bookk.feature.services.domain.api.service.CreateService
import me.bookk.feature.services.domain.api.service.entity.Service
import me.bookk.feature.services.domain.datasource.ServiceDataSource
import me.bookk.feature.services.domain.datasource.ServiceErrorCodes
import kotlin.uuid.Uuid

internal class CreateServiceImpl(
    private val dataSource: ServiceDataSource,
    private val saveServiceProviders: SaveServiceProviders,
) : CreateService {
    override suspend fun invoke(service: Service, employeeIds: Set<Uuid>): Service {
        return runCatching {
            dataSource.createService(
                service.copy(name = service.name.trim()),
                employeeIds.takeIf { it.isNotEmpty() },
            ).also {
                dataSource.saveServiceInDB(it)
                if (employeeIds.isNotEmpty()) saveServiceProviders(it, employeeIds)
            }
        }
            .onBusinessError {
                when (it.errorCode) {
                    ServiceErrorCodes.BUSINESS_SERVICE_EXISTS -> {
                        throw CreateService.Error.NameAlreadyExists()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_NAME_VALIDATION_ERROR -> {
                        throw CreateService.Error.InvalidName()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_GROUP_NOT_EXISTS -> {
                        throw CreateService.Error.GroupNotFound()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_PRICE_PRECISION_INVALID -> {
                        throw CreateService.Error.InvalidPricePrecision()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_BUSINESS_CURRENCY_INVALID -> {
                        throw CreateService.Error.InvalidBusinessCurrency()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICES_LIMIT_REACHED -> {
                        throw CreateService.Error.ServicesLimitReached()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_EMPLOYEES_TOO_MANY -> {
                        throw CreateService.Error.TooManyEmployees()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_EMPLOYEE_NOT_EXISTS -> {
                        throw CreateService.Error.EmployeeNotFound()
                    }
                }
            }
            .getOrThrow()
    }
}
