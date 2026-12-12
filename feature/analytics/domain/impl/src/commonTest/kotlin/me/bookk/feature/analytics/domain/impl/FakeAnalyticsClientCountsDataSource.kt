package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.datasource.AnalyticsClientCountsDataSource
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal class FakeAnalyticsClientCountsDataSource : AnalyticsClientCountsDataSource {
    data class Key(
        val businessId: Uuid,
        val from: LocalDate,
        val to: LocalDate,
    )

    class Stored(
        val counts: AnalyticsClientCounts,
        val fetchedAt: Instant,
    )

    val fetches = mutableListOf<Key>()
    var remoteCounts: () -> AnalyticsClientCounts = { AnalyticsClientCounts(0, 0, 0, 0) }
    private val stored = MutableStateFlow<Map<Key, Stored>>(emptyMap())

    fun stored(key: Key): Stored? {
        return stored.value[key]
    }

    fun store(key: Key, counts: AnalyticsClientCounts, fetchedAt: Instant) {
        stored.value += key to Stored(counts, fetchedAt)
    }

    override suspend fun fetchClientCounts(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): AnalyticsClientCounts {
        fetches += Key(businessId, from, to)
        return remoteCounts()
    }

    override fun observeClientCountsInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Flow<AnalyticsClientCounts?> {
        return stored.map { it[Key(businessId, from, to)]?.counts }
    }

    override suspend fun getClientCountsFetchedAtInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
    ): Instant? {
        return stored.value[Key(businessId, from, to)]?.fetchedAt
    }

    override suspend fun saveClientCountsInDb(
        businessId: Uuid,
        from: LocalDate,
        to: LocalDate,
        counts: AnalyticsClientCounts,
        fetchedAt: Instant,
    ) {
        store(Key(businessId, from, to), counts, fetchedAt)
    }
}
