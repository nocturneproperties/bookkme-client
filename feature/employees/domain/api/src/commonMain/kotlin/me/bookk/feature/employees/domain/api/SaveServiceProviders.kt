package me.bookk.feature.employees.domain.api

import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.uuid.Uuid

interface SaveServiceProviders {
    suspend operator fun invoke(service: Service, employeeIds: Set<Uuid>)
}
