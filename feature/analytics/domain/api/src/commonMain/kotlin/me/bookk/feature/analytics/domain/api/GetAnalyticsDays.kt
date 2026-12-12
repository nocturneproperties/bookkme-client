package me.bookk.feature.analytics.domain.api

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDays
import kotlin.uuid.Uuid

interface GetAnalyticsDays {
    fun flow(businessId: Uuid, from: LocalDate, to: LocalDate): Flow<AnalyticsDays>
    suspend fun refresh(businessId: Uuid, from: LocalDate, to: LocalDate, force: Boolean)

    sealed interface Error {
        class AccessDenied : Exception()
    }
}
