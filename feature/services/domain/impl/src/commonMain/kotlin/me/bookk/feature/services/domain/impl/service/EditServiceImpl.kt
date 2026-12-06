package me.bookk.feature.services.domain.impl.service

import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.employees.domain.api.SaveServiceProviders
import me.bookk.feature.services.domain.api.service.EditService
import me.bookk.feature.services.domain.api.service.entity.Service
import me.bookk.feature.services.domain.datasource.ServiceDataSource
import me.bookk.feature.services.domain.datasource.ServiceErrorCodes
import kotlin.uuid.Uuid

internal class EditServiceImpl(
    private val dataSource: ServiceDataSource,
    private val saveServiceProviders: SaveServiceProviders,
) : EditService {
    override suspend fun invoke(service: Service, employeeIds: Set<Uuid>?): Service {
        return runCatching {
            dataSource.editService(service.copy(name = service.name.trim()), employeeIds).also {
                dataSource.saveServiceInDB(it)
                if (employeeIds != null) saveServiceProviders(it, employeeIds)
            }
        }
            .onBusinessError {
                when (it.errorCode) {
                    ServiceErrorCodes.BUSINESS_SERVICE_EXISTS -> {
                        throw EditService.Error.NameAlreadyExists()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_NAME_VALIDATION_ERROR -> {
                        throw EditService.Error.InvalidName()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_GROUP_NOT_EXISTS -> {
                        throw EditService.Error.GroupNotFound()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_PRICE_PRECISION_INVALID -> {
                        throw EditService.Error.InvalidPricePrecision()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_BUSINESS_CURRENCY_INVALID -> {
                        throw EditService.Error.InvalidBusinessCurrency()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_EMPLOYEES_TOO_MANY -> {
                        throw EditService.Error.TooManyEmployees()
                    }

                    ServiceErrorCodes.BUSINESS_SERVICE_EMPLOYEE_NOT_EXISTS -> {
                        throw EditService.Error.EmployeeNotFound()
                    }
                }
            }
            .getOrThrow()
    }
}
