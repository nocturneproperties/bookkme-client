package me.bookk.feature.booking.domain.api.entity

data class BookingBusiness(
    val name: String,
    val description: String = "",
    val logoPath: String? = null,
    val address: String = "",
    val location: Location? = null,
    val contacts: List<Contact> = emptyList(),
) {
    data class Location(
        val lat: Double,
        val lng: Double,
    )

    data class Contact(
        val kind: ContactKind,
        val value: String,
    )

    enum class ContactKind {
        PHONE,
        INSTAGRAM,
        TELEGRAM,
        VIBER,
        WHATSAPP,
    }
}
