package me.bookk.feature.analytics.data.remote.api

import io.ktor.resources.Resource
import kotlinx.datetime.LocalDate
import kotlin.uuid.Uuid

object AnalyticsRouting {
    @Resource("api")
    class Api {
        @Resource("/appointments/analytics/{businessId}")
        class Business(
            val parent: Api = Api(),
            val businessId: Uuid,
        ) {
            @Resource("/days")
            class Days(
                val parent: Business,
                val from: LocalDate,
                val to: LocalDate,
            )

            @Resource("/visits")
            class Visits(
                val parent: Business,
                val since: String? = null,
            )
        }

        @Resource("/business/{businessId}/clients/bulk")
        class ClientsBulk(
            val parent: Api = Api(),
            val businessId: Uuid,
        )

        @Resource("/business/{businessId}/analytics/clients")
        class ClientCounts(
            val parent: Api = Api(),
            val businessId: Uuid,
            val from: LocalDate,
            val to: LocalDate,
        )
    }
}
