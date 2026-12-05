package me.bookk.site.landing.clients

import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.site.landing.ChatMessage
import me.bookk.site.landing.ChatSample
import me.bookk.site.landing.Feature
import me.bookk.site.landing.KeyField
import me.bookk.site.resources.SiteRes

class Promise(
    val title: StringDesc,
    val description: StringDesc,
    val icon: ImageResource,
)

class SampleBooking(
    val business: StringDesc,
    val details: StringDesc,
    val status: StringDesc,
    val statusColor: ColorToken,
)

object ClientContent {
    val steps = listOf(
        Feature(
            SiteRes.strings.site_clients_step_link_title.desc(),
            SiteRes.strings.site_clients_step_link_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_clients_step_pick_title.desc(),
            SiteRes.strings.site_clients_step_pick_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_clients_step_confirm_title.desc(),
            SiteRes.strings.site_clients_step_confirm_description.desc(),
        ),
    )

    val telegramPoints = listOf(
        Feature(
            SiteRes.strings.site_clients_telegram_install_title.desc(),
            SiteRes.strings.site_clients_telegram_install_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_clients_telegram_signin_title.desc(),
            SiteRes.strings.site_clients_telegram_signin_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_clients_telegram_messages_title.desc(),
            SiteRes.strings.site_clients_telegram_messages_description.desc(),
        ),
    )

    val telegramChat = ChatSample(
        SiteRes.strings.site_app_name.desc(),
        SiteRes.strings.site_telegram_sample_bot.desc(),
        listOf(
            ChatMessage(SiteRes.strings.site_clients_telegram_sample_confirmed.desc()),
            ChatMessage(SiteRes.strings.site_clients_telegram_sample_reminder.desc()),
        ),
    )

    val sampleBookings = listOf(
        SampleBooking(
            SiteRes.strings.site_telegram_sample_business.desc(),
            SiteRes.strings.site_clients_bookings_sample_first_details.desc(),
            SiteRes.strings.site_clients_bookings_status_confirmed.desc(),
            ColorToken.Success,
        ),
        SampleBooking(
            SiteRes.strings.site_clients_bookings_sample_second_business.desc(),
            SiteRes.strings.site_clients_bookings_sample_second_details.desc(),
            SiteRes.strings.site_clients_bookings_status_waiting.desc(),
            ColorToken.SecondaryText,
        ),
        SampleBooking(
            SiteRes.strings.site_clients_bookings_sample_third_business.desc(),
            SiteRes.strings.site_clients_bookings_sample_third_details.desc(),
            SiteRes.strings.site_clients_bookings_status_confirmed.desc(),
            ColorToken.Success,
        ),
    )

    val keyFields = listOf(
        KeyField(
            SiteRes.strings.site_clients_keys_field_name.desc(),
            SiteRes.strings.site_clients_keys_cipher_name.desc(),
        ),
        KeyField(
            SiteRes.strings.site_clients_keys_field_email.desc(),
            SiteRes.strings.site_clients_keys_cipher_email.desc(),
        ),
        KeyField(
            SiteRes.strings.site_clients_keys_field_phone.desc(),
            SiteRes.strings.site_clients_keys_cipher_phone.desc(),
        ),
        KeyField(
            SiteRes.strings.site_clients_keys_field_notes.desc(),
            SiteRes.strings.site_clients_keys_cipher_notes.desc(),
        ),
    )

    val privacy = listOf(
        Feature(
            SiteRes.strings.site_privacy_passkeys_title.desc(),
            SiteRes.strings.site_privacy_passkeys_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_privacy_tracking_title.desc(),
            SiteRes.strings.site_clients_privacy_tracking_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_clients_privacy_retention_title.desc(),
            SiteRes.strings.site_clients_privacy_retention_description.desc(),
        ),
    )

    val promises = listOf(
        Promise(
            SiteRes.strings.site_clients_product_title.desc(),
            SiteRes.strings.site_clients_product_description.desc(),
            SiteRes.images.material_visibility_off,
        ),
        Promise(
            SiteRes.strings.site_clients_direct_title.desc(),
            SiteRes.strings.site_clients_direct_description.desc(),
            SiteRes.images.material_handshake,
        ),
    )
}
