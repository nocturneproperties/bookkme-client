package me.bookk.feature.analytics.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.post
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.bookk.core.data.DataSource
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.database.dao.AnalyticsClientNameDao
import me.bookk.feature.analytics.data.mapping.toDomain
import me.bookk.feature.analytics.data.mapping.toEntity
import me.bookk.feature.analytics.data.remote.api.AnalyticsRouting
import me.bookk.feature.analytics.data.remote.model.AnalyticsClientNameRemote
import me.bookk.feature.analytics.data.remote.model.AnalyticsClientsByIdsRequest
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import me.bookk.feature.analytics.domain.datasource.AnalyticsClientNameDataSource
import kotlin.uuid.Uuid

internal class CommonAnalyticsClientNameDataSource(
    private val httpClient: HttpClient,
    private val analyticsClientNameDao: AnalyticsClientNameDao,
) : DataSource(),
    AnalyticsClientNameDataSource,
    LogOutAction {

    override suspend fun fetchClientNames(
        businessId: Uuid,
        clientIds: List<Uuid>,
    ): Map<Uuid, AnalyticsClientName.Named> = mapExceptions {
        httpClient.post(AnalyticsRouting.Api.ClientsBulk(businessId = businessId)) {
            setBody(AnalyticsClientsByIdsRequest(clientIds))
        }
            .body<List<AnalyticsClientNameRemote>>()
            .associate { it.id to it.toDomain() }
    }

    override fun observeClientNamesInDb(businessId: Uuid): Flow<Map<Uuid, AnalyticsClientName>> {
        return analyticsClientNameDao.observeNames(businessId)
            .map { names -> names.associate { it.clientId to it.toDomain() } }
            .mapErrors()
    }

    override suspend fun saveClientNamesInDb(
        businessId: Uuid,
        names: Map<Uuid, AnalyticsClientName>,
    ) = mapExceptions {
        analyticsClientNameDao.replaceNames(
            businessId,
            names.map { (clientId, name) -> name.toEntity(businessId, clientId) },
        )
    }

    override suspend fun doOnLogOut() {
        analyticsClientNameDao.clear()
    }
}
