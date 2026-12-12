package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.Error
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.analytics.domain.api.GetAnalyticsVisits
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisitChanges
import me.bookk.feature.analytics.domain.api.entity.AnalyticsVisits
import me.bookk.feature.analytics.domain.datasource.AnalyticsErrorCodes
import me.bookk.feature.analytics.domain.datasource.AnalyticsVisitDataSource
import kotlin.time.Clock
import kotlin.uuid.Uuid

internal class GetAnalyticsVisitsImpl(
    private val dataSource: AnalyticsVisitDataSource,
    private val clock: Clock,
) : GetAnalyticsVisits {

    override fun flow(businessId: Uuid): Flow<AnalyticsVisits> {
        return combine(
            dataSource.observeVisitsInDb(businessId),
            dataSource.observeScheduledClientIdsInDb(businessId),
            dataSource.observeVisitSyncInDb(businessId),
        ) { visits, scheduledClientIds, sync ->
            AnalyticsVisits(visits, scheduledClientIds, isSynced = sync != null)
        }
    }

    override suspend fun refresh(businessId: Uuid, force: Boolean) {
        val now = clock.now()
        val sync = dataSource.getVisitSyncInDb(businessId)
        if (sync != null && !sync.needsFetch(now, force)) return

        val changes = fetch(businessId, sync?.syncToken)
        dataSource.saveVisitChangesInDb(businessId, changes, now)
    }

    private suspend fun fetch(businessId: Uuid, since: String?): AnalyticsVisitChanges {
        val result = runSuspendCatching { dataSource.fetchVisits(businessId, since) }
        if (since != null && result.isSyncTokenRejected()) return fetch(businessId, since = null)

        return result
            .onBusinessError {
                if (it.errorCode == AnalyticsErrorCodes.ANALYTICS_ACCESS_DENIED) {
                    throw GetAnalyticsVisits.Error.AccessDenied()
                }
            }
            .getOrThrow()
    }
}

private fun Result<*>.isSyncTokenRejected(): Boolean {
    val error = exceptionOrNull() as? Error.BusinessError
    return error?.errorCode == AnalyticsErrorCodes.ANALYTICS_SYNC_TOKEN_INVALID
}
