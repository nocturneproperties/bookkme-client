package me.bookk.feature.booking.presentation.screen

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.image.ImageDesc

data class BookingBusinessItem(
    val name: StringDesc,
    val description: StringDesc?,
    val initials: String,
    val logoUrl: String?,
    val navigate: BookingBusinessAction?,
    val contacts: List<BookingBusinessAction>,
)

data class BookingBusinessAction(
    val icon: ImageDesc,
    val label: StringDesc,
    val onClick: () -> Unit,
)
