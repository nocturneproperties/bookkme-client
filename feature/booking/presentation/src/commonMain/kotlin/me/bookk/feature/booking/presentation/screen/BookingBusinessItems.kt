package me.bookk.feature.booking.presentation.screen

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.desc.image.asImageDesc
import library.device.api.DeviceFacade
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.booking.resources.BookingRes
import me.bookk.core.config.ClientAppUrl
import me.bookk.designsystem.resources.icon.chat
import me.bookk.designsystem.resources.icon.directions
import me.bookk.designsystem.resources.icon.phone
import me.bookk.feature.booking.domain.api.entity.BookingBusiness
import me.bookk.feature.booking.domain.api.entity.BookingBusiness.Contact
import me.bookk.feature.booking.domain.api.entity.BookingBusiness.ContactKind

internal class BookingBusinessItems(
    private val clientAppUrl: ClientAppUrl,
    private val device: DeviceFacade,
) {

    fun item(business: BookingBusiness): BookingBusinessItem {
        return BookingBusinessItem(
            name = business.name.desc(),
            description = business.description.takeIf { it.isNotEmpty() }?.desc(),
            initials = initialsOf(business.name),
            logoUrl = business.logoPath?.let { "${clientAppUrl.value}$it" },
            navigate = business.openMap()?.let { navigateAction(it) },
            contacts = business.contacts.mapNotNull { it.toAction() },
        )
    }

    private fun initialsOf(name: String): String {
        return name.split(' ')
            .mapNotNull { word -> word.firstOrNull { it.isLetterOrDigit() } }
            .take(INITIALS_COUNT)
            .joinToString("") { it.uppercase() }
    }

    private fun BookingBusiness.openMap(): (() -> Unit)? {
        val location = location
        return when {
            location != null -> {
                { device.openMapAt(location.lat, location.lng) }
            }

            address.isNotEmpty() -> {
                { device.openMapFor(address) }
            }

            else -> {
                null
            }
        }
    }

    private fun navigateAction(onClick: () -> Unit): BookingBusinessAction {
        return BookingBusinessAction(
            icon = ImageDesc.directions,
            label = BookingRes.strings.booking_details_navigate.desc(),
            onClick = onClick,
        )
    }

    private fun Contact.toAction(): BookingBusinessAction? {
        val open = opener() ?: return null
        return BookingBusinessAction(kind.icon(), kind.label(), open)
    }

    private fun Contact.opener(): (() -> Unit)? {
        return when (kind) {
            ContactKind.PHONE -> phoneNumberOf(value)?.let { { device.dial(it) } }
            ContactKind.INSTAGRAM -> linkOpener(instagramLinkOf(value))
            ContactKind.TELEGRAM -> linkOpener(telegramLinkOf(value))
            ContactKind.VIBER -> linkOpener(viberLinkOf(value))
            ContactKind.WHATSAPP -> linkOpener(whatsAppLinkOf(value))
        }
    }

    private fun linkOpener(url: String?): (() -> Unit)? {
        return url?.let { { device.openUrlPreview(it) } }
    }

    private fun ContactKind.icon(): ImageDesc {
        return when (this) {
            ContactKind.PHONE -> ImageDesc.phone
            ContactKind.INSTAGRAM -> DesignSystem.images.instagram.asImageDesc()
            ContactKind.TELEGRAM -> DesignSystem.images.telegram.asImageDesc()
            ContactKind.VIBER -> DesignSystem.images.viber.asImageDesc()
            ContactKind.WHATSAPP -> ImageDesc.chat
        }
    }

    private fun ContactKind.label(): StringDesc {
        val strings = BookingRes.strings
        return when (this) {
            ContactKind.PHONE -> strings.booking_details_call.desc()
            ContactKind.INSTAGRAM -> strings.booking_details_instagram.desc()
            ContactKind.TELEGRAM -> strings.booking_details_telegram.desc()
            ContactKind.VIBER -> strings.booking_details_viber.desc()
            ContactKind.WHATSAPP -> strings.booking_details_whatsapp.desc()
        }
    }

    private companion object {
        const val INITIALS_COUNT = 2
    }
}
