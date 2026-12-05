package me.bookk.feature.business.domain.api.business

import kotlinx.datetime.DayOfWeek
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import kotlin.uuid.Uuid

interface SetWorkHours {
    suspend operator fun invoke(businessId: Uuid, days: Map<DayOfWeek, DayOfWeekSchedule>)

    sealed interface Error {
        class ActiveDayWithoutWorkHours :
            Exception(),
            Error
        class EmptyWorkHourRange :
            Exception(),
            Error
    }
}
