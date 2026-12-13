package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsSyncedDay
import me.bookk.feature.analytics.domain.datasource.AnalyticsDayDataSource
import kotlin.uuid.Uuid

internal class FakeAnalyticsDayDataSource : AnalyticsDayDataSource {
    data class Fetch(
        val businessId: Uuid,
        val from: LocalDate,
        val to: LocalDate,
    )

    val fetches = mutableListOf<Fetch>()
    var remoteDays: List<AnalyticsDay> = emptyList()
    var fetchErrors: Map<LocalDate, Throwable> = emptyMap()
    private val days = MutableStateFlow<List<AnalyticsDay>>(emptyList())
    private val syncedDays = MutableStateFlow<List<AnalyticsSyncedDay>>(emptyList())

    val storedDays: List<AnalyticsDay>
        get() {
            return days.value
        }

    val storedSyncedDays: List<AnalyticsSyncedDay>
        get() {
            return syncedDays.value
        }

    fun store(days: List<AnalyticsDay>, syncedDays: List<AnalyticsSyncedDay>) {
        this.days.value = days
        this.syncedDays.value = syncedDays
    }

    override suspend fun fetchDays(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): List<AnalyticsDay> {
        fetches += Fetch(businessId, from, to)
        fetchErrors[from]?.let { throw it }
        return remoteDays.filter { it.day in from..to }
    }

    override fun observeDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<AnalyticsDay>> {
        return days.map { stored -> stored.filter { it.day in from..to } }
    }

    override fun observeSyncedDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<List<AnalyticsSyncedDay>> {
        return syncedDays.map { stored -> stored.filter { it.day in from..to } }
    }

    override suspend fun getSyncedDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): List<AnalyticsSyncedDay> {
        return syncedDays.value.filter { it.day in from..to }
    }

    override suspend fun replaceDaysInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
        days: List<AnalyticsDay>,
        syncedDays: List<AnalyticsSyncedDay>,
    ) {
        this.days.value = this.days.value.filterNot { it.day in from..to } + days
        this.syncedDays.value = this.syncedDays.value.filterNot { it.day in from..to } + syncedDays
    }
}
