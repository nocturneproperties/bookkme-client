package me.bookk.feature.booking.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.booking.domain.api.entity.BookingBusiness
import kotlin.uuid.Uuid

interface GetBookingBusiness {
    fun flow(businessId: Uuid): Flow<BookingBusiness?>
    suspend fun refresh(businessId: Uuid)
}
