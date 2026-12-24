package me.bookk.feature.appointments.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import me.bookk.feature.appointments.domain.api.GetSavedBusinesses
import me.bookk.feature.appointments.domain.api.entity.SavedBusiness
import me.bookk.feature.appointments.domain.api.entity.SavedBusinessEntry
import me.bookk.feature.appointments.domain.datasource.ClientBookingDataSource
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.api.entity.Business
import kotlin.uuid.Uuid

internal class GetSavedBusinessesImpl(
    private val dataSource: ClientBookingDataSource,
    private val getBusinesses: GetBusinesses,
) : GetSavedBusinesses {

    override fun flow(): Flow<List<SavedBusiness>> {
        return dataSource.observeSavedBusinesses().flatMapLatest { entries ->
            getBusinesses.flow(entries.businessIds())
                .map { businesses -> entries.toSavedBusinesses(businesses) }
        }
    }

    override suspend fun refresh(): List<SavedBusiness> {
        val entries = dataSource.getSavedBusinesses()
        val businesses = getBusinesses.refresh(entries.businessIds())
        dataSource.saveSavedBusinessesInDb(entries)
        return entries.toSavedBusinesses(businesses)
    }

    private fun List<SavedBusinessEntry>.businessIds(): Set<Uuid> {
        return map { it.businessId }.toSet()
    }

    private fun List<SavedBusinessEntry>.toSavedBusinesses(
        businesses: List<Business>,
    ): List<SavedBusiness> {
        val businessesById = businesses.associateBy { it.id }
        return map {
            val business = businessesById[it.businessId]
            SavedBusiness(
                id = it.businessId,
                name = business?.name.orEmpty(),
                isEnabled = it.isEnabled,
                savedAt = it.savedAt,
                lastVisitAt = it.lastVisitAt,
                logoPath = business?.logoPath,
            )
        }
    }
}
