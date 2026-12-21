package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object ClientBookingsGuides {
    val checkBookings = Guide(
        slug = ClientGuideSlugs.CHECK_BOOKINGS,
        title = SiteRes.strings.site_guide_client_check_bookings_title.desc(),
        summary = SiteRes.strings.site_guide_client_check_bookings_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                ClientAppScreens.homeAllBookings(
                    SiteRes.strings.site_guide_client_check_bookings_where_home.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        steps = listOf(
            SiteRes.strings.site_guide_client_check_bookings_step_1.desc(),
            SiteRes.strings.site_guide_client_check_bookings_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_check_bookings_tip_1.desc(),
            SiteRes.strings.site_guide_client_check_bookings_tip_2.desc(),
            SiteRes.strings.site_guide_client_check_bookings_tip_3.desc(),
            SiteRes.strings.site_guide_client_check_bookings_tip_4.desc(),
            SiteRes.strings.site_guide_client_check_bookings_tip_5.desc(),
        ),
        problems = emptyList(),
    )

    val withdrawRequest = Guide(
        slug = ClientGuideSlugs.WITHDRAW_REQUEST,
        title = SiteRes.strings.site_guide_client_withdraw_title.desc(),
        summary = SiteRes.strings.site_guide_client_withdraw_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                ClientAppScreens.homeUpcomingBooking(
                    SiteRes.strings.site_guide_client_withdraw_where_home.desc(),
                ),
                ClientAppScreens.requestDetails(
                    SiteRes.strings.site_guide_client_withdraw_where_details.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_client_withdraw_where_hidden.desc(),
        ),
        steps = listOf(
            SiteRes.strings.site_guide_client_withdraw_step_1.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_withdraw_tip_1.desc(),
            SiteRes.strings.site_guide_client_withdraw_tip_2.desc(),
            SiteRes.strings.site_guide_client_withdraw_tip_3.desc(),
            SiteRes.strings.site_guide_client_withdraw_tip_4.desc(),
            SiteRes.strings.site_guide_client_withdraw_tip_5.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_withdraw_problem_confirmed.desc(),
                SiteRes.strings.site_guide_client_withdraw_problem_confirmed_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_withdraw_problem_closed.desc(),
                SiteRes.strings.site_guide_client_withdraw_problem_closed_fix.desc(),
            ),
        ),
    )
}
