package me.bookk.feature.services.domain.api.service

import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.uuid.Uuid

interface CreateService {
    suspend operator fun invoke(service: Service, employeeIds: Set<Uuid>): Service

    sealed interface Error {
        class NameAlreadyExists :
            Exception(),
            Error
        class InvalidName :
            Exception(),
            Error
        class GroupNotFound :
            Exception(),
            Error
        class InvalidPricePrecision :
            Exception(),
            Error
        class InvalidBusinessCurrency :
            Exception(),
            Error
        class ServicesLimitReached :
            Exception(),
            Error
        class EmployeeNotFound :
            Exception(),
            Error
        class TooManyEmployees :
            Exception(),
            Error
    }
}
