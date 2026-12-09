package me.bookk.site.landing.clients

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.site.landing.BookingChannel
import me.bookk.site.landing.BusinessSample
import me.bookk.site.landing.ChannelContent
import me.bookk.site.landing.ChannelPoint
import me.bookk.site.landing.ChannelSamples
import me.bookk.site.landing.ChannelScene
import me.bookk.site.landing.ChannelsIntro
import me.bookk.site.landing.ChatSample
import me.bookk.site.landing.EmailSample
import me.bookk.site.landing.Feature
import me.bookk.site.landing.KeyField
import me.bookk.site.landing.MiniAppSample
import me.bookk.site.landing.RequestSample
import me.bookk.site.landing.SignInSample
import me.bookk.site.landing.business.TryLink
import me.bookk.site.resources.SiteRes

class SampleBooking(
    val business: StringDesc,
    val details: StringDesc,
    val status: StringDesc,
    val statusColor: ColorToken,
)

object ClientContent {
    val firstChannel = BookingChannel.TELEGRAM

    val channelsIntro = ChannelsIntro(
        title = SiteRes.strings.site_clients_channels_title.desc(),
        subtitle = SiteRes.strings.site_clients_channels_subtitle.desc(),
        switchLabel = SiteRes.strings.site_clients_channels_label.desc(),
    )

    val channels = listOf(
        ChannelContent(
            BookingChannel.TELEGRAM,
            SiteRes.strings.site_clients_channels_telegram.desc(),
            listOf(
                ChannelPoint(
                    Feature(
                        SiteRes.strings.site_clients_telegram_instagram_title.desc(),
                        SiteRes.strings.site_clients_telegram_instagram_description.desc(),
                    ),
                    ChannelScene.INSTAGRAM,
                ),
                ChannelPoint(
                    Feature(
                        SiteRes.strings.site_clients_telegram_install_title.desc(),
                        SiteRes.strings.site_clients_telegram_install_description.desc(),
                    ),
                    ChannelScene.MINI_APP,
                ),
                ChannelPoint(
                    Feature(
                        SiteRes.strings.site_clients_telegram_signin_title.desc(),
                        SiteRes.strings.site_clients_telegram_signin_description.desc(),
                    ),
                    ChannelScene.SIGN_IN,
                ),
                ChannelPoint(
                    Feature(
                        SiteRes.strings.site_clients_telegram_messages_title.desc(),
                        SiteRes.strings.site_clients_telegram_messages_description.desc(),
                    ),
                    ChannelScene.BOT_CHAT,
                ),
            ),
        ),
        ChannelContent(
            BookingChannel.BROWSER,
            SiteRes.strings.site_clients_channels_browser.desc(),
            listOf(
                ChannelPoint(
                    Feature(
                        SiteRes.strings.site_clients_browser_device_title.desc(),
                        SiteRes.strings.site_clients_browser_device_description.desc(),
                    ),
                    ChannelScene.BROWSER_BOOKING,
                ),
                ChannelPoint(
                    Feature(
                        SiteRes.strings.site_clients_telegram_install_title.desc(),
                        SiteRes.strings.site_clients_browser_install_description.desc(),
                    ),
                    ChannelScene.REQUEST_SENT,
                ),
                ChannelPoint(
                    Feature(
                        SiteRes.strings.site_clients_browser_email_title.desc(),
                        SiteRes.strings.site_clients_browser_email_description.desc(),
                    ),
                    ChannelScene.EMAIL,
                ),
            ),
        ),
    )

    val channelSamples = ChannelSamples(
        business = BusinessSample(
            name = SiteRes.strings.site_telegram_sample_business.desc(),
            bio = SiteRes.strings.site_clients_channels_sample_bio.desc(),
            linkPrefix = TryLink.prefix,
            linkName = SiteRes.strings.site_clients_demo_beauty_link.desc(),
        ),
        chat = ChatSample(
            SiteRes.strings.site_app_name.desc(),
            SiteRes.strings.site_telegram_sample_bot.desc(),
            listOf(
                SiteRes.strings.site_clients_telegram_sample_confirmed.desc(),
                SiteRes.strings.site_clients_telegram_sample_reminder.desc(),
            ),
        ),
        miniApp = MiniAppSample(
            closeLabel = SiteRes.strings.site_clients_telegram_sample_close.desc(),
            title = SiteRes.strings.site_app_name.desc(),
            subtitle = SiteRes.strings.site_clients_telegram_sample_mini_app.desc(),
            greeting = SiteRes.strings.site_clients_telegram_sample_greeting.desc(),
            screenTitle = SiteRes.strings.site_clients_telegram_sample_title.desc(),
            serviceName = SiteRes.strings.site_clients_demo_beauty_service_haircut.desc(),
            serviceDuration = SiteRes.strings.site_clients_telegram_sample_duration.desc(),
        ),
        signIn = SignInSample(
            signedIn = SiteRes.strings.site_clients_channels_sample_signed_in.desc(),
            terms = SiteRes.strings.site_clients_channels_sample_terms.desc(),
        ),
        request = RequestSample(
            title = SiteRes.strings.site_clients_channels_sample_sent.desc(),
            details = SiteRes.strings.site_clients_bookings_sample_first_details.desc(),
        ),
        email = EmailSample(
            inbox = SiteRes.strings.site_clients_channels_sample_inbox.desc(),
            sender = SiteRes.strings.site_app_name.desc(),
            subject = SiteRes.strings.site_clients_channels_sample_email_subject.desc(),
            body = SiteRes.strings.site_clients_telegram_sample_confirmed.desc(),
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
        Feature(
            SiteRes.strings.site_clients_product_title.desc(),
            SiteRes.strings.site_clients_product_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_clients_direct_title.desc(),
            SiteRes.strings.site_clients_direct_description.desc(),
        ),
    )

    val noBaggage = NoBaggageSample(
        business = SiteRes.strings.site_telegram_sample_business.desc(),
        details = SiteRes.strings.site_clients_bookings_sample_first_details.desc(),
        totalLabel = SiteRes.strings.site_clients_booking_sample_total.desc(),
        price = beautyHaircutPrice,
        sendLabel = SiteRes.strings.site_clients_booking_sample_send.desc(),
        missingAbove = MissingExtra(
            SiteRes.strings.site_clients_booking_no_ads.desc(),
            SiteRes.images.material_visibility_off,
        ),
        missingBelow = listOf(
            MissingExtra(
                SiteRes.strings.site_clients_booking_no_upsell.desc(),
                SiteRes.images.material_close,
            ),
            MissingExtra(
                SiteRes.strings.site_clients_booking_no_trackers.desc(),
                SiteRes.images.material_close,
            ),
        ),
    )
}
