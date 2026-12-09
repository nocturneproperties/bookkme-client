package me.bookk.feature.booking.demo

import library.money.api.Money
import kotlin.time.Duration

data class BookingDemoSample(
    val businessName: String,
    val serviceGroups: List<ServiceGroup>,
    val specialists: List<Specialist>,
) {
    data class ServiceGroup(
        val name: String,
        val services: List<Service>,
    )

    data class Service(
        val name: String,
        val duration: Duration,
        val price: Money,
    )

    data class Specialist(
        val name: String,
        val lastName: String,
        val label: String? = null,
    )
}
