package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object BusinessGuides {
    val editProfile = Guide(
        slug = GuideSlugs.BUSINESS_PROFILE,
        title = SiteRes.strings.site_guide_business_profile_title.desc(),
        summary = SiteRes.strings.site_guide_business_profile_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_business_profile_before.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            settingsRow(),
            GuideStep(
                SiteRes.strings.site_guide_business_profile_step_1.desc(),
                GuideScreen.Screenshot("business-name"),
                note = SiteRes.strings.site_guide_business_profile_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_business_profile_step_2.desc(),
                GuideScreen.Screenshot("business-address"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_business_profile_step_3.desc(),
                GuideScreen.Screenshot("business-currency"),
                note = SiteRes.strings.site_guide_business_profile_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_business_profile_step_4.desc(),
                GuideScreen.Screenshot("business-contacts"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_business_profile_step_5.desc(),
                GuideScreen.Screenshot("business-settings-save"),
                note = SiteRes.strings.site_guide_business_profile_tip_3.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_business_profile_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_business_profile_problem_currency.desc(),
                SiteRes.strings.site_guide_business_profile_problem_currency_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_business_profile_problem_save.desc(),
                SiteRes.strings.site_guide_business_profile_problem_save_fix.desc(),
            ),
        ),
    )

    val workHours = Guide(
        slug = GuideSlugs.WORK_HOURS,
        title = SiteRes.strings.site_guide_work_hours_title.desc(),
        summary = SiteRes.strings.site_guide_work_hours_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_work_hours_before.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            settingsRow(),
            GuideStep(
                SiteRes.strings.site_guide_work_hours_step_1.desc(),
                GuideScreen.Screenshot("work-hours-day"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_work_hours_step_2.desc(),
                GuideScreen.Screenshot("work-hours-times"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_work_hours_step_3.desc(),
                GuideScreen.Screenshot("work-hours-week"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_work_hours_step_4.desc(),
                GuideScreen.Screenshot("work-hours-days-off"),
                note = SiteRes.strings.site_guide_work_hours_tip_3.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_work_hours_step_5.desc(),
                GuideScreen.Screenshot("work-hours-special"),
                note = SiteRes.strings.site_guide_work_hours_tip_7.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_work_hours_step_6.desc(),
                GuideScreen.Screenshot("business-settings-save"),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_work_hours_tip_1.desc(),
            SiteRes.strings.site_guide_work_hours_tip_2.desc(),
            SiteRes.strings.site_guide_work_hours_tip_4.desc(),
            SiteRes.strings.site_guide_work_hours_tip_5.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_work_hours_problem_hours.desc(),
                SiteRes.strings.site_guide_work_hours_problem_hours_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_work_hours_problem_range.desc(),
                SiteRes.strings.site_guide_work_hours_problem_range_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_work_hours_problem_day_off.desc(),
                SiteRes.strings.site_guide_work_hours_problem_day_off_fix.desc(),
            ),
        ),
    )

    val bookingLink = Guide(
        slug = GuideSlugs.BOOKING_LINK,
        title = SiteRes.strings.site_guide_booking_link_title.desc(),
        summary = SiteRes.strings.site_guide_booking_link_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_booking_link_before.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_link_where_business.desc(),
                GuideScreen.Screenshot("business-link"),
                note = SiteRes.strings.site_guide_booking_link_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_link_step_1.desc(),
                GuideScreen.Screenshot("link-name"),
                note = SiteRes.strings.site_guide_booking_link_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_link_step_2.desc(),
                GuideScreen.Screenshot("link-save"),
                note = SiteRes.strings.site_guide_booking_link_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_booking_link_step_3.desc(),
                GuideScreen.Screenshot("link-share"),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_booking_link_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_booking_link_problem_taken.desc(),
                SiteRes.strings.site_guide_booking_link_problem_taken_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_booking_link_problem_limit.desc(),
                SiteRes.strings.site_guide_booking_link_problem_limit_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_demo_problem_link.desc(),
                SiteRes.strings.site_guide_demo_problem_keep_fix.desc(),
            ),
        ),
    )

    val clientDataRetention = Guide(
        slug = GuideSlugs.CLIENT_DATA_RETENTION,
        title = SiteRes.strings.site_guide_retention_title.desc(),
        summary = SiteRes.strings.site_guide_retention_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_retention_before.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            settingsRow(),
            GuideStep(
                SiteRes.strings.site_guide_retention_step_1.desc(),
                GuideScreen.Screenshot("business-retention"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_retention_step_2.desc(),
                GuideScreen.Screenshot("business-retention"),
                note = SiteRes.strings.site_guide_retention_tip_3.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_retention_step_3.desc(),
                GuideScreen.Screenshot("business-settings-save"),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_retention_tip_2.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_retention_problem_range.desc(),
                SiteRes.strings.site_guide_retention_problem_range_fix.desc(),
            ),
        ),
    )

    val exportData = Guide(
        slug = GuideSlugs.BUSINESS_EXPORT,
        title = SiteRes.strings.site_guide_business_export_title.desc(),
        summary = SiteRes.strings.site_guide_business_export_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_business_export_before.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_business_export_where_business.desc(),
                GuideScreen.Screenshot("business-data-export"),
                note = SiteRes.strings.site_guide_business_export_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_business_export_step_1.desc(),
                GuideScreen.Screenshot("business-export-request"),
                note = SiteRes.strings.site_guide_business_export_tip_3.desc(),
            ),
            GuideStep(SiteRes.strings.site_guide_business_export_step_2.desc()),
            GuideStep(SiteRes.strings.site_guide_business_export_step_3.desc()),
            GuideStep(
                SiteRes.strings.site_guide_business_export_step_4.desc(),
                note = SiteRes.strings.site_guide_business_export_tip_2.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_business_export_tip_1.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_business_export_problem_cooldown.desc(),
                SiteRes.strings.site_guide_business_export_problem_cooldown_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_business_export_problem_passkey.desc(),
                SiteRes.strings.site_guide_business_export_problem_passkey_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_demo_problem_export.desc(),
                SiteRes.strings.site_guide_demo_problem_keep_fix.desc(),
            ),
        ),
    )

    val createBusiness = Guide(
        slug = GuideSlugs.CREATE_BUSINESS,
        title = SiteRes.strings.site_guide_create_business_title.desc(),
        summary = SiteRes.strings.site_guide_create_business_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_create_business_before.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_business_where_screen.desc(),
                GuideScreen.Screenshot("business-menu-create"),
                note = SiteRes.strings.site_guide_create_business_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_business_step_1.desc(),
                GuideScreen.Screenshot("create-business-name"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_business_step_2.desc(),
                GuideScreen.Screenshot("create-business-submit"),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_create_business_tip_1.desc(),
            SiteRes.strings.site_guide_create_business_tip_2.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_create_business_problem_dpa.desc(),
                SiteRes.strings.site_guide_create_business_problem_dpa_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_create_business_problem_name.desc(),
                SiteRes.strings.site_guide_create_business_problem_name_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_create_business_problem_limit.desc(),
                SiteRes.strings.site_guide_create_business_problem_limit_fix.desc(),
            ),
        ),
    )

    val joinBusiness = Guide(
        slug = GuideSlugs.JOIN_BUSINESS,
        title = SiteRes.strings.site_guide_join_business_title.desc(),
        summary = SiteRes.strings.site_guide_join_business_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_join_business_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.INVITE_EMPLOYEE),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_join_business_where_screen.desc(),
                GuideScreen.Screenshot("business-menu-join"),
                note = SiteRes.strings.site_guide_join_business_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_join_business_step_1.desc(),
                GuideScreen.Screenshot("join-business-name"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_join_business_step_2.desc(),
                GuideScreen.Screenshot("join-business-submit"),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_join_business_tip_1.desc(),
            SiteRes.strings.site_guide_join_business_tip_2.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_join_business_problem_used.desc(),
                SiteRes.strings.site_guide_join_business_problem_used_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_join_business_problem_member.desc(),
                SiteRes.strings.site_guide_join_business_problem_member_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_join_business_problem_limit.desc(),
                SiteRes.strings.site_guide_join_business_problem_limit_fix.desc(),
            ),
        ),
    )

    private fun settingsRow(): GuideStep {
        return GuideStep(
            SiteRes.strings.site_guide_business_profile_where_business.desc(),
            GuideScreen.Screenshot("business-settings"),
            note = SiteRes.strings.site_guide_business_profile_where_hidden.desc(),
        )
    }
}
