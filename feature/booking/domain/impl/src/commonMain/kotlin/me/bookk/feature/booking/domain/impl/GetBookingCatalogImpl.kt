package me.bookk.feature.booking.domain.impl

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import me.bookk.feature.appointments.domain.api.GetBookingInfo
import me.bookk.feature.booking.domain.api.GetBookingCatalog
import me.bookk.feature.booking.domain.api.entity.BookingCatalog
import me.bookk.feature.booking.domain.api.entity.BookingServiceGroup
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.domain.api.service.GetBusinessServices
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.uuid.Uuid

internal class GetBookingCatalogImpl(
    private val getBusinesses: GetBusinesses,
    private val getBusinessServices: GetBusinessServices,
    private val getBookingInfo: GetBookingInfo,
) : GetBookingCatalog {

    override fun flow(businessId: Uuid): Flow<BookingCatalog> {
        return combine(
            getBusinesses.flow(setOf(businessId)),
            getBusinessServices.flow(businessId),
            isOnlineBookingPaused(businessId),
            ::catalog,
        ).distinctUntilChanged()
    }

    override suspend fun refresh(businessId: Uuid): BookingCatalog {
        return coroutineScope {
            val businesses = async { getBusinesses.refresh(setOf(businessId)) }
            val services = async { getBusinessServices.refresh(businessId) }
            val isPaused = async { refreshOnlineBookingPause(businessId) }
            catalog(businesses.await(), services.await(), isPaused.await())
        }
    }

    private fun isOnlineBookingPaused(businessId: Uuid): Flow<Boolean> {
        return getBookingInfo.flow(businessId).map { it?.onlineBookingPaused == true }
    }

    private suspend fun refreshOnlineBookingPause(businessId: Uuid): Boolean {
        return try {
            getBookingInfo.refresh(businessId).onlineBookingPaused
        } catch (error: GetBookingInfo.Error.AppointmentsNotEnabled) {
            false
        }
    }

    private fun catalog(
        businesses: List<Business>,
        services: List<Service>,
        isOnlineBookingPaused: Boolean,
    ): BookingCatalog {
        val business = businesses.firstOrNull()
        return BookingCatalog(
            businessName = business?.name,
            groups = services.bookable()
                .groupBy { it.group }
                .entries
                .sortedBy { it.key.createdAt }
                .map { (group, groupServices) -> group(group, groupServices) },
            isOnlineBookingPaused = isOnlineBookingPaused,
            isDemo = business?.isDemo == true,
        )
    }

    private fun group(group: ServiceGroup, services: List<Service>): BookingServiceGroup {
        return BookingServiceGroup(
            id = group.id,
            name = group.name,
            services = services.map { it.toBookingService() },
        )
    }
}
