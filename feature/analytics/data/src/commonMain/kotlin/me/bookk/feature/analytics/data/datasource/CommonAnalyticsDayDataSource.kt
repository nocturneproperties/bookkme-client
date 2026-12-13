package me.bookk.feature.analytics.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.get
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import me.bookk.core.data.DataSource
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.database.dao.AnalyticsDayDao
import me.bookk.feature.analytics.data.mapping.toDomain
import me.bookk.feature.analytics.data.mapping.toEntity
import me.bookk.feature.analytics.data.mapping.toLocal
import me.bookk.feature.analytics.data.remote.api.AnalyticsRouting
import me.bookk.feature.analytics.data.remote.model.AnalyticsDaysRemote
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsSyncedDay
import me.bookk.feature.analytics.domain.datasource.AnalyticsDayDataSource
import kotlin.uuid.Uuid

internal class CommonAnalyticsDayDataSource(
    private val httpClient: HttpClient,
    private val analyticsDayDao: AnalyticsDayDao,
) : DataSource(),
    AnalyticsDayDataSource,
    LogOutAction {

    override suspend fun fetchDays(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): List<AnalyticsDay> = mapExceptions {
        val business = AnalyticsRouting.Api.Business(businessId = businessId)
        httpClient.get(AnalyticsRouting.Api.Business.Days(business, from, to))
            .body<AnalyticsDaysRemote>()
            .toDomain()
    }

    override fun observeDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<AnalyticsDay>> {
        return analyticsDayDao.observeDays(businessId, from, to)
            .map { days -> days.map { it.toDomain() } }
            .mapErrors()
    }

    override fun observeSyncedDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<AnalyticsSyncedDay>> {
        return analyticsDayDao.observeSyncedDays(businessId, from, to)
            .map { days -> days.map { it.toDomain() } }
            .mapErrors()
    }

    override suspend fun getSyncedDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): List<AnalyticsSyncedDay> = mapExceptions {
        analyticsDayDao.getSyncedDays(businessId, from, to).map { it.toDomain() }
    }

    override suspend fun replaceDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
        days: List<AnalyticsDay>,
        syncedDays: List<AnalyticsSyncedDay>,
    ) = mapExceptions {
        analyticsDayDao.replaceRange(
            businessId = businessId,
            from = from,
            to = to,
            days = days.map { it.toLocal(businessId) },
            syncedDays = syncedDays.map { it.toEntity(businessId) },
        )
    }

    override suspend fun doOnLogOut() {
        analyticsDayDao.clear()
    }
}
