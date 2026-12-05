package me.bookk.feature.employees.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.employees.domain.api.entity.Employee
import kotlin.uuid.Uuid

interface GetEmployee {
    fun flow(id: Uuid): Flow<Employee?>

    suspend fun refresh(businessId: Uuid, id: Uuid)

    sealed interface Error {
        class NotFound :
            Throwable(),
            Error
    }
}
