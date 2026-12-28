package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object ClientBookingGuides {
    val bookVisit = Guide(
        slug = ClientGuideSlugs.BOOK_VISIT,
        title = SiteRes.strings.site_guide_client_book_visit_title.desc(),
        summary = SiteRes.strings.site_guide_client_book_visit_summary.desc(),
        steps = listOf(
            ClientAppScreens.bookingLink(
                SiteRes.strings.site_guide_client_book_visit_where_link.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_client_book_visit_where_services.desc(),
                GuideScreen.Screenshot("booking-services"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_client_book_visit_step_1.desc(),
                GuideScreen.Screenshot("booking-continue"),
                note = SiteRes.strings.site_guide_client_book_visit_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_client_book_visit_step_2.desc(),
                GuideScreen.Screenshot("booking-specialist"),
                note = SiteRes.strings.site_guide_client_book_visit_tip_3.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_client_book_visit_step_3.desc(),
                GuideScreen.Screenshot("booking-time"),
                note = SiteRes.strings.site_guide_client_book_visit_tip_limit.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_client_book_visit_step_4.desc(),
                GuideScreen.Screenshot("booking-review"),
                note = SiteRes.strings.site_guide_client_book_visit_tip_4.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_client_book_visit_step_5.desc(),
                GuideScreen.Screenshot("booking-send"),
                note = SiteRes.strings.site_guide_client_book_visit_tip_6.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_book_visit_tip_1.desc(),
            SiteRes.strings.site_guide_client_book_visit_tip_5.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_time.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_time_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_too_far.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_too_far_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_too_soon.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_too_soon_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_limit.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_limit_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_prices.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_prices_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_services.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_services_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_specialist.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_specialist_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_slow.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_slow_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_nobody.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_nobody_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_unavailable.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_unavailable_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_paused.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_paused_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_contact.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_contact_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_visit_problem_demo.desc(),
                SiteRes.strings.site_guide_client_book_visit_problem_demo_fix.desc(),
            ),
        ),
    )

    val bookAgain = Guide(
        slug = ClientGuideSlugs.BOOK_AGAIN,
        title = SiteRes.strings.site_guide_client_book_again_title.desc(),
        summary = SiteRes.strings.site_guide_client_book_again_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_client_book_again_before.desc(),
        beforeYouStartGuides = listOf(ClientGuideSlugs.OPEN_BOOKING_LINK),
        steps = listOf(
            ClientAppScreens.homeBookAgain(
                SiteRes.strings.site_guide_client_book_again_where_home.desc(),
                note = SiteRes.strings.site_guide_client_book_again_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_client_book_again_step_1.desc(),
                GuideScreen.Screenshot("booking-time"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_client_book_again_step_2.desc(),
                GuideScreen.Screenshot("booking-send"),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_book_again_tip_3.desc(),
            SiteRes.strings.site_guide_client_book_again_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_book_again_problem_unavailable.desc(),
                SiteRes.strings.site_guide_client_book_again_problem_unavailable_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_again_problem_paused.desc(),
                SiteRes.strings.site_guide_client_book_again_problem_paused_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_again_problem_contact.desc(),
                SiteRes.strings.site_guide_client_book_again_problem_contact_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_book_again_problem_no_services.desc(),
                SiteRes.strings.site_guide_client_book_again_problem_no_services_fix.desc(),
            ),
        ),
    )
}
