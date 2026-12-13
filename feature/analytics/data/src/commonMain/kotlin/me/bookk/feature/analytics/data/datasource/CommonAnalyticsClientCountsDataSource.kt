package me.bookk.feature.analytics.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.get
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import me.bookk.core.data.DataSource
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.database.dao.AnalyticsClientCountsDao
import me.bookk.feature.analytics.data.mapping.toDomain
import me.bookk.feature.analytics.data.mapping.toEntity
import me.bookk.feature.analytics.data.remote.api.AnalyticsRouting
import me.bookk.feature.analytics.data.remote.model.AnalyticsClientCountsRemote
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.datasource.AnalyticsClientCountsDataSource
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class CommonAnalyticsClientCountsDataSource(
    private val httpClient: HttpClient,
    private val analyticsClientCountsDao: AnalyticsClientCountsDao,
) : DataSource(),
    AnalyticsClientCountsDataSource,
    LogOutAction {

    override suspend fun fetchClientCounts(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): AnalyticsClientCounts = mapExceptions {
        httpClient.get(
            AnalyticsRouting.Api.ClientCounts(businessId = businessId, from = from, to = to),
        )
            .body<AnalyticsClientCountsRemote>()
            .toDomain()
    }

    override fun observeClientCountsInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<AnalyticsClientCounts?> {
        return analyticsClientCountsDao.observeCounts(businessId, from, to)
            .map { it?.toDomain() }
            .mapErrors()
    }

    override suspend fun getClientCountsFetchedAtInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Instant? = mapExceptions {
        analyticsClientCountsDao.getCounts(businessId, from, to)?.fetchedAt
    }

    override suspend fun saveClientCountsInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
        counts: AnalyticsClientCounts,
        fetchedAt: Instant,
    ) = mapExceptions {
        analyticsClientCountsDao.replaceCounts(counts.toEntity(businessId, from, to, fetchedAt))
    }

    override suspend fun doOnLogOut() {
        analyticsClientCountsDao.clear()
    }
}
