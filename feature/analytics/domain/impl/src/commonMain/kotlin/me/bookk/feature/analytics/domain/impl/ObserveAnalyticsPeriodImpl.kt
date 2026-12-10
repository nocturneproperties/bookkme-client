package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.domain.datasource.AnalyticsPeriodDataSource
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import kotlin.time.Clock
import kotlin.uuid.Uuid

internal class ObserveAnalyticsPeriodImpl(
    private val dataSource: AnalyticsPeriodDataSource,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val clock: Clock,
) : ObserveAnalyticsPeriod {

    override fun flow(businessId: Uuid): Flow<AnalyticsPeriodSelection> {
        return combine(
            dataSource.observePeriod(businessId),
            businessTimeZone(businessId),
        ) { period, timeZone ->
            val today = clock.todayIn(timeZone)
            AnalyticsPeriodSelection(period ?: AnalyticsPeriod.Month.of(today), today)
        }.distinctUntilChanged()
    }

    private fun businessTimeZone(businessId: Uuid): Flow<TimeZone> {
        return getAppointmentSettings.flow(businessId)
            .map { it?.timeZone ?: TimeZone.currentSystemDefault() }
            .distinctUntilChanged()
    }
}
