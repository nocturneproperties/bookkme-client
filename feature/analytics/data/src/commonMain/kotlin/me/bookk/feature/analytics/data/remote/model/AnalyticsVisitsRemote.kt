package me.bookk.feature.analytics.data.remote.model

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import library.money.api.Money
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisit
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitChanges
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitStatus
import kotlin.uuid.Uuid

private val DAY_DELTA_ORIGIN = LocalDate(1970, 1, 1)

@Serializable
data class AnalyticsVisitsRemote(
    @ProtoNumber(1) val currency: String,
    @ProtoNumber(2) val scale: Int = 0,
    @ProtoNumber(3) val full: Boolean = false,
    @ProtoNumber(4) val visitsFrom: LocalDate? = null,
    @ProtoNumber(5) val syncToken: String,
    @ProtoNumber(6) val employeeIds: List<Uuid> = emptyList(),
    @ProtoNumber(7) val clients: List<AnalyticsClientVisitsRemote> = emptyList(),
    @ProtoNumber(8) val scheduledClientIds: List<Uuid> = emptyList(),
) {
    fun toDomain(): AnalyticsVisitChanges {
        val amounts = RemoteAmounts(Money.SupportedCurrency.fromCode(currency), scale)
        return AnalyticsVisitChanges(
            replacesFrom = if (full) null else visitsFrom,
            syncToken = syncToken,
            visits = clients.flatMap { it.toDomain(employeeIds, amounts) },
            scheduledClientIds = scheduledClientIds.toSet(),
        )
    }
}

@Serializable
data class AnalyticsClientVisitsRemote(
    @ProtoNumber(1) val clientId: Uuid,
    @ProtoNumber(2) val visits: List<AnalyticsVisitRemote> = emptyList(),
) {
    internal fun toDomain(employeeIds: List<Uuid>, amounts: RemoteAmounts): List<AnalyticsVisit> {
        val days = visits
            .runningFold(DAY_DELTA_ORIGIN) { day, visit ->
                day.plus(visit.dayDelta, DateTimeUnit.DAY)
            }
            .drop(1)
        return visits.zip(days) { visit, day ->
            AnalyticsVisit(
                clientId = clientId,
                day = day,
                employeeId = employeeIds[visit.employee],
                status = visit.status.toDomain(),
                finalPrice = amounts.money(visit.finalPrice),
                hasAccount = visit.hasAccount,
            )
        }
    }
}

@Serializable
data class AnalyticsVisitRemote(
    @ProtoNumber(1) val dayDelta: Int = 0,
    @ProtoNumber(2) val employee: Int = 0,
    @ProtoNumber(3) val status: AnalyticsVisitStatusRemote = AnalyticsVisitStatusRemote.SCHEDULED,
    @ProtoNumber(4) val finalPrice: Long = 0,
    @ProtoNumber(5) val hasAccount: Boolean = false,
)

@Serializable
enum class AnalyticsVisitStatusRemote {
    SCHEDULED,
    COMPLETED,
    CANCELLED,
    NO_SHOW,
    UNRESOLVED,
    ;

    fun toDomain(): AnalyticsVisitStatus {
        return when (this) {
            SCHEDULED -> AnalyticsVisitStatus.SCHEDULED
            COMPLETED -> AnalyticsVisitStatus.COMPLETED
            CANCELLED -> AnalyticsVisitStatus.CANCELLED
            NO_SHOW -> AnalyticsVisitStatus.NO_SHOW
            UNRESOLVED -> AnalyticsVisitStatus.UNRESOLVED
        }
    }
}
