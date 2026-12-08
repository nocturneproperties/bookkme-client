package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object ClientAccountGuides {
    val bookingProfile = Guide(
        slug = ClientGuideSlugs.BOOKING_PROFILE,
        title = SiteRes.strings.site_guide_client_booking_profile_title.desc(),
        summary = SiteRes.strings.site_guide_client_booking_profile_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                ClientAppScreens.homeSettings(),
                ClientAppScreens.settingsProfile(
                    SiteRes.strings.site_guide_client_booking_profile_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        steps = listOf(
            SiteRes.strings.site_guide_client_booking_profile_step_1.desc(),
            SiteRes.strings.site_guide_client_booking_profile_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_booking_profile_tip_1.desc(),
            SiteRes.strings.site_guide_client_booking_profile_tip_2.desc(),
            SiteRes.strings.site_guide_client_booking_profile_tip_3.desc(),
            SiteRes.strings.site_guide_client_booking_profile_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_booking_profile_problem_name.desc(),
                SiteRes.strings.site_guide_client_booking_profile_problem_name_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_booking_profile_problem_phone.desc(),
                SiteRes.strings.site_guide_client_booking_profile_problem_phone_fix.desc(),
            ),
        ),
    )

    val changeEmail = Guide(
        slug = ClientGuideSlugs.CHANGE_EMAIL,
        title = SiteRes.strings.site_guide_client_change_email_title.desc(),
        summary = SiteRes.strings.site_guide_client_change_email_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                ClientAppScreens.homeSettings(),
                ClientAppScreens.settingsProfile(
                    SiteRes.strings.site_guide_client_change_email_where_settings.desc(),
                ),
                ClientAppScreens.bookingProfileEmail(
                    SiteRes.strings.site_guide_client_change_email_where_profile.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_client_change_email_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_client_change_email_step_1.desc(),
            SiteRes.strings.site_guide_client_change_email_step_2.desc(),
            SiteRes.strings.site_guide_client_change_email_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_change_email_tip_1.desc(),
            SiteRes.strings.site_guide_client_change_email_tip_2.desc(),
            SiteRes.strings.site_guide_client_change_email_tip_3.desc(),
            SiteRes.strings.site_guide_client_change_email_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_change_email_problem_taken.desc(),
                SiteRes.strings.site_guide_client_change_email_problem_taken_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_change_email_problem_undeliverable.desc(),
                SiteRes.strings.site_guide_client_change_email_problem_undeliverable_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_change_email_problem_expired.desc(),
                SiteRes.strings.site_guide_client_change_email_problem_expired_fix.desc(),
            ),
        ),
    )

    val notifications = Guide(
        slug = ClientGuideSlugs.NOTIFICATIONS,
        title = SiteRes.strings.site_guide_client_notifications_title.desc(),
        summary = SiteRes.strings.site_guide_client_notifications_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                ClientAppScreens.homeSettings(),
                ClientAppScreens.settingsRow(
                    ClientSettingsRow.NOTIFICATIONS,
                    SiteRes.strings.site_guide_client_notifications_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        steps = listOf(
            SiteRes.strings.site_guide_client_notifications_step_1.desc(),
            SiteRes.strings.site_guide_client_notifications_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_notifications_tip_1.desc(),
            SiteRes.strings.site_guide_client_notifications_tip_2.desc(),
            SiteRes.strings.site_guide_client_notifications_tip_3.desc(),
            SiteRes.strings.site_guide_client_notifications_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_notifications_problem_bot.desc(),
                SiteRes.strings.site_guide_client_notifications_problem_bot_fix.desc(),
            ),
        ),
    )
}
