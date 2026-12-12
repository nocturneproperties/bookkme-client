package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import me.bookk.feature.analytics.domain.api.GetAnalyticsLostClients
import me.bookk.feature.analytics.domain.api.GetAnalyticsVisits
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientName
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientsQuery
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.appointments.domain.api.GetAppointmentSettings
import kotlin.time.Clock
import kotlin.uuid.Uuid

internal class GetAnalyticsLostClientsImpl(
    private val getAnalyticsVisits: GetAnalyticsVisits,
    private val getAppointmentSettings: GetAppointmentSettings,
    private val clientNames: AnalyticsClientNames,
    private val clock: Clock,
) : GetAnalyticsLostClients {

    override fun flow(query: AnalyticsClientsQuery): Flow<List<AnalyticsLostClient>> {
        return combine(
            lostClients(query),
            clientNames.flow(query.businessId),
        ) { lostClients, names ->
            lostClients.named(names)
        }
    }

    override suspend fun refresh(query: AnalyticsClientsQuery) {
        val lostClients = lostClients(query).first()
        clientNames.resolve(query.businessId, lostClients.map { it.clientId })
    }

    private fun lostClients(query: AnalyticsClientsQuery): Flow<List<AnalyticsLostClient>> {
        return getAnalyticsVisits
            .clientCalculation(query.businessId, query.scope, getAppointmentSettings, clock)
            .map { it.calculation.lostClients(query.period) }
    }

    private fun List<AnalyticsLostClient>.named(
        names: Map<Uuid, AnalyticsClientName>,
    ): List<AnalyticsLostClient> {
        return mapNotNull { lostClient ->
            when (val name = names[lostClient.clientId]) {
                AnalyticsClientName.Removed -> null
                is AnalyticsClientName.Named -> lostClient.copy(name = name.fullName)
                null -> lostClient
            }
        }
    }
}
