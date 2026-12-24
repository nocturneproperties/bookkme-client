package me.bookk.feature.business.domain.impl.business

import kotlinx.datetime.DayOfWeek
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.feature.business.domain.api.business.SetWorkHours
import me.bookk.feature.business.domain.api.business.UpdateBusiness
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import kotlin.uuid.Uuid

internal class SetWorkHoursImpl(
    private val businessDataSource: BusinessDataSource,
    private val updateBusiness: UpdateBusiness,
) : SetWorkHours {

    override suspend fun invoke(businessId: Uuid, days: Map<DayOfWeek, DayOfWeekSchedule>) {
        val business = requireNotNull(businessDataSource.getBusinessById(businessId))
        saveBusinessHours(business, days)
    }

    private suspend fun saveBusinessHours(
        business: Business,
        days: Map<DayOfWeek, DayOfWeekSchedule>,
    ) {
        runSuspendCatching { updateBusiness(business.toUpdate(days)) }
            .getOrElse { throw it.toWorkHoursError() }
    }

    private fun Business.toUpdate(days: Map<DayOfWeek, DayOfWeekSchedule>): Business.Update {
        return Business.Update(
            id = id,
            name = name,
            description = description,
            address = address,
            location = location,
            currency = currency,
            socials = socials,
            schedule = schedule.copy(days = days),
            clientDataRetentionMonths = clientDataRetentionMonths,
        )
    }

    private fun Throwable.toWorkHoursError(): Throwable {
        return when (this) {
            is UpdateBusiness.Error.ActiveDayWithoutWorkHours -> {
                SetWorkHours.Error.ActiveDayWithoutWorkHours()
            }

            is UpdateBusiness.Error.EmptyWorkHourRange -> {
                SetWorkHours.Error.EmptyWorkHourRange()
            }

            else -> {
                this
            }
        }
    }
}
