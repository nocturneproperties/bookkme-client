package me.bookk.feature.employees.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import kotlin.uuid.Uuid

interface ObserveBusinessSchedule {
    operator fun invoke(businessId: Uuid): Flow<WorkingSchedule?>
}
