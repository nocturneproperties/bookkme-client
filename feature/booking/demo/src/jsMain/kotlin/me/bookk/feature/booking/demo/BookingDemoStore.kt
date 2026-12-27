package me.bookk.feature.booking.demo

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.TimeZone
import me.bookk.feature.booking.domain.api.entity.BookingBusiness
import me.bookk.feature.booking.domain.api.entity.BookingBusiness.Contact
import me.bookk.feature.booking.domain.api.entity.BookingBusiness.ContactKind
import me.bookk.feature.booking.domain.api.entity.BookingCatalog
import me.bookk.feature.booking.domain.api.entity.BookingPreparation
import me.bookk.feature.booking.domain.api.entity.BookingService
import me.bookk.feature.booking.domain.api.entity.BookingServiceGroup
import me.bookk.feature.booking.domain.api.entity.BookingSpecialist
import me.bookk.feature.booking.domain.api.entity.SentBooking
import kotlin.uuid.Uuid

internal class BookingDemoStore {
    val businessId: Uuid = Uuid.random()
    val timeZone: TimeZone = TimeZone.currentSystemDefault()
    val closedWeekdays: Set<DayOfWeek> = setOf(DayOfWeek.SUNDAY)
    val catalog = MutableStateFlow(
        BookingCatalog(businessName = null, groups = emptyList(), isOnlineBookingPaused = false),
    )
    val specialists = MutableStateFlow(emptyList<BookingSpecialist>())
    val preparation = MutableStateFlow(BookingPreparation(services = emptyList()))
    val business = MutableStateFlow<BookingBusiness?>(null)
    val sentBooking = MutableStateFlow<SentBooking?>(null)

    fun open(sample: BookingDemoSample) {
        catalog.value = BookingCatalog(
            businessName = sample.businessName,
            groups = sample.serviceGroups.map { it.toGroup() },
            isOnlineBookingPaused = false,
        )
        specialists.value = sample.specialists.map { it.toSpecialist() }
        preparation.value = BookingPreparation(services = emptyList())
        business.value = sample.toBusiness()
        sentBooking.value = null
    }

    private fun BookingDemoSample.ServiceGroup.toGroup(): BookingServiceGroup {
        return BookingServiceGroup(
            id = Uuid.random(),
            name = name,
            services = services.map {
                BookingService(Uuid.random(), it.name, it.duration, it.price)
            },
        )
    }

    private fun BookingDemoSample.Specialist.toSpecialist(): BookingSpecialist {
        return BookingSpecialist(Uuid.random(), name, lastName, label)
    }

    private fun BookingDemoSample.toBusiness(): BookingBusiness {
        return BookingBusiness(
            name = businessName,
            address = businessName,
            contacts = listOf(
                Contact(ContactKind.PHONE, SAMPLE_PHONE),
                Contact(ContactKind.INSTAGRAM, SAMPLE_HANDLE),
                Contact(ContactKind.TELEGRAM, SAMPLE_HANDLE),
            ),
        )
    }

    private companion object {
        const val SAMPLE_PHONE = "+12025550100"
        const val SAMPLE_HANDLE = "sample"
    }
}
