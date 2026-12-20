package me.bookk.feature.employees.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.employees.domain.api.ObserveBusinessSchedule
import kotlin.uuid.Uuid

internal class ObserveBusinessScheduleImpl(
    private val getBusinesses: GetBusinesses,
) : ObserveBusinessSchedule {

    override fun invoke(businessId: Uuid): Flow<WorkingSchedule?> {
        return getBusinesses.flow(setOf(businessId)).map { it.firstOrNull()?.schedule }
    }
}
