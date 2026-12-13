package me.bookk.feature.analytics.data.mapping

import library.money.api.Money
import me.bookk.database.entity.AnalyticsBucketKind
import me.bookk.database.entity.AnalyticsDayBucketEntity
import me.bookk.database.entity.AnalyticsDayEntity
import me.bookk.database.entity.AnalyticsDayServiceEntity
import me.bookk.database.entity.AnalyticsFromNowColumns
import me.bookk.database.entity.AnalyticsRequestColumns
import me.bookk.database.entity.AnalyticsSyncedDayEntity
import me.bookk.database.relation.AnalyticsDayLocal
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBucket
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFromNow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsRequestTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsServiceTotal
import me.bookk.feature.analytics.domain.api.entity.AnalyticsSyncedDay
import kotlin.uuid.Uuid

internal fun AnalyticsDay.toLocal(businessId: Uuid): AnalyticsDayLocal {
    return AnalyticsDayLocal(
        entity = toEntity(businessId),
        buckets = bucketEntities(businessId),
        services = services.map {
            AnalyticsDayServiceEntity(
                businessId = businessId,
                employeeId = employeeId,
                day = day,
                serviceId = it.serviceId,
                completed = it.completed,
                revenue = it.revenue.value,
            )
        },
    )
}

internal fun AnalyticsDayLocal.toDomain(): AnalyticsDay {
    val currency = Money.SupportedCurrency.fromCode(entity.currency)
    return AnalyticsDay(
        day = entity.day,
        employeeId = entity.employeeId,
        completed = entity.completed,
        cancelled = entity.cancelled,
        noShow = entity.noShow,
        unresolved = entity.unresolved,
        scheduled = entity.scheduled,
        earned = Money(entity.earned, currency),
        lost = Money(entity.lost, currency),
        scheduledValue = Money(entity.scheduledValue, currency),
        upsellValue = Money(entity.upsellValue, currency),
        upsellVisits = entity.upsellVisits,
        bookedMinutes = entity.bookedMinutes,
        fromNow = entity.fromNow?.toDomain(currency),
        onlineCount = entity.onlineCount,
        lastMinuteCancellations = entity.lastMinuteCancellations,
        leadTimeDays = buckets(AnalyticsBucketKind.LEAD_TIME_DAYS),
        completedByHour = buckets(AnalyticsBucketKind.COMPLETED_BY_HOUR),
        services = services.map {
            AnalyticsServiceTotal(it.serviceId, it.completed, Money(it.revenue, currency))
        },
        requests = entity.requests?.let { AnalyticsRequestTotals(it.created, it.expired) },
    )
}

internal fun AnalyticsSyncedDay.toEntity(businessId: Uuid): AnalyticsSyncedDayEntity {
    return AnalyticsSyncedDayEntity(
        businessId = businessId,
        day = day,
        fetchedAt = fetchedAt,
        hasRequestData = hasRequestData,
    )
}

internal fun AnalyticsSyncedDayEntity.toDomain(): AnalyticsSyncedDay {
    return AnalyticsSyncedDay(
        day = day,
        fetchedAt = fetchedAt,
        hasRequestData = hasRequestData,
    )
}

private fun AnalyticsDay.toEntity(businessId: Uuid): AnalyticsDayEntity {
    return AnalyticsDayEntity(
        businessId = businessId,
        employeeId = employeeId,
        day = day,
        completed = completed,
        cancelled = cancelled,
        noShow = noShow,
        unresolved = unresolved,
        scheduled = scheduled,
        currency = earned.currencyType.code,
        earned = earned.value,
        lost = lost.value,
        scheduledValue = scheduledValue.value,
        upsellValue = upsellValue.value,
        upsellVisits = upsellVisits,
        bookedMinutes = bookedMinutes,
        onlineCount = onlineCount,
        lastMinuteCancellations = lastMinuteCancellations,
        fromNow = fromNow?.let {
            AnalyticsFromNowColumns(it.bookedMinutes, it.scheduledValue.value, it.scheduled)
        },
        requests = requests?.let {
            AnalyticsRequestColumns(it.created, it.expired)
        },
    )
}

private fun AnalyticsDay.bucketEntities(businessId: Uuid): List<AnalyticsDayBucketEntity> {
    val buckets = mapOf(
        AnalyticsBucketKind.LEAD_TIME_DAYS to leadTimeDays,
        AnalyticsBucketKind.COMPLETED_BY_HOUR to completedByHour,
    )
    return buckets.flatMap { (kind, kindBuckets) ->
        kindBuckets.map {
            AnalyticsDayBucketEntity(businessId, employeeId, day, kind, it.start, it.count)
        }
    }
}

private fun AnalyticsDayLocal.buckets(kind: AnalyticsBucketKind): List<AnalyticsBucket> {
    return buckets
        .filter { it.kind == kind }
        .sortedBy { it.start }
        .map { AnalyticsBucket(it.start, it.count) }
}

private fun AnalyticsFromNowColumns.toDomain(currency: Money.SupportedCurrency): AnalyticsFromNow {
    return AnalyticsFromNow(bookedMinutes, Money(scheduledValue, currency), scheduled)
}
