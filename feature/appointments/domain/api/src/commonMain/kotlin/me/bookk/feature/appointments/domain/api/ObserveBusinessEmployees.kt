package me.bookk.feature.appointments.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot

interface ObserveBusinessEmployees {
    operator fun invoke(): Flow<List<EmployeeSnapshot>>
}
