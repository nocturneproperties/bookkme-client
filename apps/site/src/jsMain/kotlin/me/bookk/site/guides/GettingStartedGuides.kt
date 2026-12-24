package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object GettingStartedGuides {
    val tryDemo = Guide(
        slug = GuideSlugs.TRY_DEMO,
        title = SiteRes.strings.site_guide_try_demo_title.desc(),
        summary = SiteRes.strings.site_guide_try_demo_summary.desc(),
        steps = listOf(
            GuideStep(SiteRes.strings.site_guide_try_demo_step_1.desc()),
            GuideStep(
                SiteRes.strings.site_guide_try_demo_step_2.desc(),
                note = SiteRes.strings.site_guide_try_demo_tip_kind.desc(),
            ),
            GuideStep(SiteRes.strings.site_guide_try_demo_step_3.desc()),
            GuideStep(
                SiteRes.strings.site_guide_try_demo_step_4.desc(),
                note = SiteRes.strings.site_guide_try_demo_tip_wait.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_try_demo_step_5.desc(),
                note = SiteRes.strings.site_guide_try_demo_tip_setup.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_try_demo_tip_length.desc(),
            SiteRes.strings.site_guide_try_demo_tip_phone.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_try_demo_problem_unavailable.desc(),
                SiteRes.strings.site_guide_try_demo_problem_unavailable_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_try_demo_problem_documents.desc(),
                SiteRes.strings.site_guide_try_demo_problem_documents_fix.desc(),
            ),
        ),
    )

    val keepDemo = Guide(
        slug = GuideSlugs.KEEP_DEMO,
        title = SiteRes.strings.site_guide_keep_demo_title.desc(),
        summary = SiteRes.strings.site_guide_keep_demo_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_create_account_before.desc(),
        steps = listOf(
            SettingsTabScreens.tabStep,
            GuideStep(
                SiteRes.strings.site_guide_keep_demo_where_settings.desc(),
                screen = GuideScreen.Screenshot("settings-keep-demo"),
                note = SiteRes.strings.site_guide_keep_demo_tip_row.desc(),
            ),
            GuideStep(SiteRes.strings.site_guide_create_account_step_1.desc()),
            GuideStep(SiteRes.strings.site_guide_create_account_step_3.desc()),
            GuideStep(
                SiteRes.strings.site_guide_create_account_step_4.desc(),
                note = SiteRes.strings.site_guide_create_account_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_account_step_5.desc(),
                note = SiteRes.strings.site_guide_create_account_tip_1.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_keep_demo_tip_kept.desc(),
            SiteRes.strings.site_guide_keep_demo_tip_ended.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_keep_demo_problem_exists.desc(),
                SiteRes.strings.site_guide_keep_demo_problem_exists_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_keep_demo_problem_over.desc(),
                SiteRes.strings.site_guide_keep_demo_problem_over_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_create_account_problem_undeliverable.desc(),
                SiteRes.strings.site_guide_create_account_problem_undeliverable_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_create_account_problem_expired.desc(),
                SiteRes.strings.site_guide_create_account_problem_expired_fix.desc(),
            ),
        ),
    )

    val createAccount = Guide(
        slug = GuideSlugs.CREATE_ACCOUNT,
        title = SiteRes.strings.site_guide_create_account_title.desc(),
        summary = SiteRes.strings.site_guide_create_account_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_create_account_before.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_create_account_where_screen.desc(),
                GuideScreen.Screenshot("sign-in-create"),
            ),
            GuideStep(SiteRes.strings.site_guide_create_account_step_1.desc()),
            GuideStep(
                SiteRes.strings.site_guide_create_account_step_2.desc(),
                note = SiteRes.strings.site_guide_create_account_tip_3.desc(),
            ),
            GuideStep(SiteRes.strings.site_guide_create_account_step_3.desc()),
            GuideStep(
                SiteRes.strings.site_guide_create_account_step_4.desc(),
                note = SiteRes.strings.site_guide_create_account_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_create_account_step_5.desc(),
                note = SiteRes.strings.site_guide_create_account_tip_1.desc(),
            ),
        ),
        goodToKnow = emptyList(),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_create_account_problem_exists.desc(),
                SiteRes.strings.site_guide_create_account_problem_exists_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_create_account_problem_undeliverable.desc(),
                SiteRes.strings.site_guide_create_account_problem_undeliverable_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_create_account_problem_expired.desc(),
                SiteRes.strings.site_guide_create_account_problem_expired_fix.desc(),
            ),
        ),
    )

    val signIn = Guide(
        slug = GuideSlugs.SIGN_IN,
        title = SiteRes.strings.site_guide_sign_in_title.desc(),
        summary = SiteRes.strings.site_guide_sign_in_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_sign_in_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_ACCOUNT),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_sign_in_where_screen.desc(),
                GuideScreen.Screenshot("sign-in-passkey"),
            ),
            GuideStep(SiteRes.strings.site_guide_sign_in_step_1.desc()),
            GuideStep(SiteRes.strings.site_guide_sign_in_step_2.desc()),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_sign_in_tip_1.desc(),
            SiteRes.strings.site_guide_sign_in_tip_2.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_sign_in_problem_no_passkeys.desc(),
                SiteRes.strings.site_guide_sign_in_problem_no_passkeys_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_sign_in_problem_no_account.desc(),
                SiteRes.strings.site_guide_sign_in_problem_no_account_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_sign_in_problem_lost.desc(),
                SiteRes.strings.site_guide_sign_in_problem_lost_fix.desc(),
            ),
        ),
    )

    val yourFirstBusiness = Guide(
        slug = GuideSlugs.YOUR_FIRST_BUSINESS,
        title = SiteRes.strings.site_guide_first_business_title.desc(),
        summary = SiteRes.strings.site_guide_first_business_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_first_business_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_ACCOUNT),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_first_business_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_first_business_where_screen.desc(),
                GuideScreen.Screenshot("get-started"),
                note = SiteRes.strings.site_guide_first_business_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_first_business_step_1.desc(),
                note = SiteRes.strings.site_guide_first_business_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_first_business_step_2.desc(),
                note = SiteRes.strings.site_guide_first_business_tip_2.desc(),
            ),
        ),
        goodToKnow = emptyList(),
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
                SiteRes.strings.site_guide_join_business_problem_used.desc(),
                SiteRes.strings.site_guide_join_business_problem_used_fix.desc(),
            ),
        ),
    )

    val setUpOnlineBooking = Guide(
        slug = GuideSlugs.SET_UP_ONLINE_BOOKING,
        title = SiteRes.strings.site_guide_set_up_booking_title.desc(),
        summary = SiteRes.strings.site_guide_set_up_booking_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_set_up_booking_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.YOUR_FIRST_BUSINESS),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_set_up_booking_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.DASHBOARD),
            ),
            GuideStep(
                SiteRes.strings.site_guide_set_up_booking_where_screen.desc(),
                GuideScreen.Screenshot("set-up-booking"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_set_up_booking_step_1.desc(),
                note = SiteRes.strings.site_guide_set_up_booking_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_set_up_booking_step_2.desc(),
                note = SiteRes.strings.site_guide_set_up_booking_tip_service.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_set_up_booking_step_3.desc(),
                note = SiteRes.strings.site_guide_set_up_booking_tip_3.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_set_up_booking_step_4.desc(),
                note = SiteRes.strings.site_guide_set_up_booking_tip_4.desc(),
            ),
            GuideStep(SiteRes.strings.site_guide_set_up_booking_step_5.desc()),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_set_up_booking_tip_assign.desc(),
            SiteRes.strings.site_guide_set_up_booking_tip_times.desc(),
            SiteRes.strings.site_guide_set_up_booking_tip_taken.desc(),
            SiteRes.strings.site_guide_set_up_booking_tip_1.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_set_up_booking_problem_no_times.desc(),
                SiteRes.strings.site_guide_set_up_booking_problem_no_times_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_set_up_booking_problem_permission.desc(),
                SiteRes.strings.site_guide_set_up_booking_problem_permission_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_set_up_booking_problem_taken.desc(),
                SiteRes.strings.site_guide_set_up_booking_problem_taken_fix.desc(),
            ),
        ),
    )
}
