package me.bookk.feature.booking.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import me.bookk.feature.booking.domain.api.GetBookingBusiness
import me.bookk.feature.booking.domain.api.entity.BookingBusiness
import me.bookk.feature.booking.domain.api.entity.BookingBusiness.Contact
import me.bookk.feature.booking.domain.api.entity.BookingBusiness.ContactKind
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.Business.SocialKind
import kotlin.uuid.Uuid

internal class GetBookingBusinessImpl(
    private val getBusinesses: GetBusinesses,
) : GetBookingBusiness {

    override fun flow(businessId: Uuid): Flow<BookingBusiness?> {
        return getBusinesses.flow(setOf(businessId))
            .map { businesses -> businesses.firstOrNull()?.toBookingBusiness() }
            .distinctUntilChanged()
    }

    override suspend fun refresh(businessId: Uuid) {
        getBusinesses.refresh(setOf(businessId))
    }

    private fun Business.toBookingBusiness(): BookingBusiness {
        return BookingBusiness(
            name = name,
            description = description.trim(),
            logoPath = logoPath,
            address = address.trim(),
            location = location?.let { BookingBusiness.Location(it.lat, it.lng) },
            contacts = SocialKind.entries.mapNotNull { contact(it) },
        )
    }

    private fun Business.contact(kind: SocialKind): Contact? {
        val value = socials[kind]?.value?.trim()?.takeIf { it.isNotEmpty() }
        return value?.let { Contact(kind.toContactKind(), it) }
    }

    private fun SocialKind.toContactKind(): ContactKind {
        return when (this) {
            SocialKind.PHONE -> ContactKind.PHONE
            SocialKind.INSTAGRAM -> ContactKind.INSTAGRAM
            SocialKind.TELEGRAM -> ContactKind.TELEGRAM
            SocialKind.VIBER -> ContactKind.VIBER
            SocialKind.WHATSAPP -> ContactKind.WHATSAPP
        }
    }
}
