package me.bookk.feature.appointments.domain.api

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

interface ObservePushedScheduleDay {
    operator fun invoke(businessId: Uuid): Flow<LocalDate>

    fun consume(businessId: Uuid, date: LocalDate)
}
