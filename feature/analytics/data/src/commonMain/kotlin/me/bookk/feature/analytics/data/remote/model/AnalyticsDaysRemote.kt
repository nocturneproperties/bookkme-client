package me.bookk.feature.analytics.data.remote.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import library.money.api.Money
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBucket
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFromNow
import me.bookk.feature.analytics.domain.api.entity.AnalyticsRequestTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsServiceTotal
import kotlin.uuid.Uuid

@Serializable
data class AnalyticsDaysRemote(
    @ProtoNumber(1) val currency: String,
    @ProtoNumber(2) val scale: Int = 0,
    @ProtoNumber(3) val days: List<AnalyticsDayRemote> = emptyList(),
) {
    fun toDomain(): List<AnalyticsDay> {
        val amounts = RemoteAmounts(Money.SupportedCurrency.fromCode(currency), scale)
        return days.map { it.toDomain(amounts) }
    }
}

@Serializable
data class AnalyticsDayRemote(
    @ProtoNumber(1) val day: LocalDate,
    @ProtoNumber(2) val employeeId: Uuid,
    @ProtoNumber(3) val completed: Int = 0,
    @ProtoNumber(4) val cancelled: Int = 0,
    @ProtoNumber(5) val noShow: Int = 0,
    @ProtoNumber(6) val unresolved: Int = 0,
    @ProtoNumber(7) val scheduled: Int = 0,
    @ProtoNumber(8) val earned: Long = 0,
    @ProtoNumber(9) val lost: Long = 0,
    @ProtoNumber(10) val scheduledValue: Long = 0,
    @ProtoNumber(11) val upsellValue: Long = 0,
    @ProtoNumber(12) val upsellVisits: Int = 0,
    @ProtoNumber(13) val bookedMinutes: Int = 0,
    @ProtoNumber(14) val fromNow: AnalyticsFromNowRemote? = null,
    @ProtoNumber(15) val onlineCount: Int = 0,
    @ProtoNumber(16) val lastMinuteCancellations: Int = 0,
    @ProtoNumber(17) val leadTimeDays: List<AnalyticsBucketRemote> = emptyList(),
    @ProtoNumber(18) val completedByHour: List<AnalyticsBucketRemote> = emptyList(),
    @ProtoNumber(19) val services: List<AnalyticsServiceTotalRemote> = emptyList(),
    @ProtoNumber(20) val requests: AnalyticsRequestTotalsRemote? = null,
) {
    internal fun toDomain(amounts: RemoteAmounts): AnalyticsDay {
        return AnalyticsDay(
            day = day,
            employeeId = employeeId,
            completed = completed,
            cancelled = cancelled,
            noShow = noShow,
            unresolved = unresolved,
            scheduled = scheduled,
            earned = amounts.money(earned),
            lost = amounts.money(lost),
            scheduledValue = amounts.money(scheduledValue),
            upsellValue = amounts.money(upsellValue),
            upsellVisits = upsellVisits,
            bookedMinutes = bookedMinutes,
            fromNow = fromNow?.toDomain(amounts),
            onlineCount = onlineCount,
            lastMinuteCancellations = lastMinuteCancellations,
            leadTimeDays = leadTimeDays.map { it.toDomain() },
            completedByHour = completedByHour.map { it.toDomain() },
            services = services.map { it.toDomain(amounts) },
            requests = requests?.toDomain(),
        )
    }
}

@Serializable
data class AnalyticsFromNowRemote(
    @ProtoNumber(1) val bookedMinutes: Int = 0,
    @ProtoNumber(2) val scheduledValue: Long = 0,
    @ProtoNumber(3) val scheduled: Int = 0,
) {
    internal fun toDomain(amounts: RemoteAmounts): AnalyticsFromNow {
        return AnalyticsFromNow(
            bookedMinutes = bookedMinutes,
            scheduledValue = amounts.money(scheduledValue),
            scheduled = scheduled,
        )
    }
}

@Serializable
data class AnalyticsBucketRemote(
    @ProtoNumber(1) val start: Int = 0,
    @ProtoNumber(2) val count: Int = 0,
) {
    fun toDomain(): AnalyticsBucket {
        return AnalyticsBucket(start = start, count = count)
    }
}

@Serializable
data class AnalyticsServiceTotalRemote(
    @ProtoNumber(1) val serviceId: Uuid,
    @ProtoNumber(2) val completed: Int = 0,
    @ProtoNumber(3) val revenue: Long = 0,
) {
    internal fun toDomain(amounts: RemoteAmounts): AnalyticsServiceTotal {
        return AnalyticsServiceTotal(
            serviceId = serviceId,
            completed = completed,
            revenue = amounts.money(revenue),
        )
    }
}

@Serializable
data class AnalyticsRequestTotalsRemote(
    @ProtoNumber(1) val created: Int = 0,
    @ProtoNumber(6) val expired: Int = 0,
) {
    fun toDomain(): AnalyticsRequestTotals {
        return AnalyticsRequestTotals(created = created, expired = expired)
    }
}
