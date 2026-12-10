package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate
import kotlinx.datetime.toLocalDateTime
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.date.days
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.analytics.domain.api.GetAnalyticsDays
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDays
import me.bookk.feature.analytics.domain.api.entity.AnalyticsSyncedDay
import me.bookk.feature.analytics.domain.datasource.AnalyticsDayDataSource
import me.bookk.feature.analytics.domain.datasource.AnalyticsErrorCodes
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class GetAnalyticsDaysImpl(
    private val dataSource: AnalyticsDayDataSource,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val clock: Clock,
) : GetAnalyticsDays {

    override fun flow(businessId: Uuid, from: LocalDate, to: LocalDate): Flow<AnalyticsDays> {
        return combine(
            dataSource.observeDaysInDb(businessId, from, to),
            dataSource.observeSyncedDaysInDb(businessId, from, to),
            ::AnalyticsDays,
        )
    }

    override suspend fun refresh(businessId: Uuid, from: LocalDate, to: LocalDate, force: Boolean) {
        val now = clock.now()
        val timeZone = getAppointmentSettings.businessTimeZone(businessId).first()
        val today = now.toLocalDateTime(timeZone).date
        val synced = dataSource.getSyncedDaysInDb(businessId, from, to).associateBy { it.day }
        (from..to).days()
            .filter { synced[it]?.needsFetch(now, force, timeZone) ?: true }
            .toRequestRanges(MAX_DAYS_PER_REQUEST)
            .forEach { fetchAndSave(businessId, it, now, today) }
    }

    private suspend fun fetchAndSave(
        businessId: Uuid,
        range: ClosedRange<LocalDate>,
        now: Instant,
        today: LocalDate,
    ) {
        val rows = fetch(businessId, range)
        val rowsByDay = rows.groupBy { it.day }
        val syncedDays = range.days().map {
            AnalyticsSyncedDay.fetched(it, rowsByDay[it].orEmpty(), now, today)
        }
        dataSource.replaceDaysInDb(businessId, range.start, range.endInclusive, rows, syncedDays)
    }

    private suspend fun fetch(businessId: Uuid, range: ClosedRange<LocalDate>): List<AnalyticsDay> {
        return runSuspendCatching {
            dataSource.fetchDays(businessId, range.start, range.endInclusive)
        }
            .onBusinessError {
                if (it.errorCode == AnalyticsErrorCodes.ANALYTICS_ACCESS_DENIED) {
                    throw GetAnalyticsDays.Error.AccessDenied()
                }
            }
            .getOrThrow()
    }

    private companion object {
        const val MAX_DAYS_PER_REQUEST = 92
    }
}

private fun List<LocalDate>.toRequestRanges(maxDays: Int): List<ClosedRange<LocalDate>> {
    val first = firstOrNull() ?: return emptyList()
    return (first..last()).days()
        .chunked(maxDays)
        .map { it.first()..it.last() }
}
