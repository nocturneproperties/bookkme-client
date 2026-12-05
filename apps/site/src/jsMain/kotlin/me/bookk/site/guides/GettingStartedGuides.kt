package me.bookk.site.guides

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.site.resources.SiteRes

object GettingStartedGuides {
    val createAccount = Guide(
        slug = GuideSlugs.CREATE_ACCOUNT,
        title = SiteRes.strings.site_guide_create_account_title.desc(),
        summary = SiteRes.strings.site_guide_create_account_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_sign_in.desc(),
                    bottomControls = listOf(
                        ScreenControl.Button(
                            SiteRes.strings.site_guides_control_sign_in_passkey.desc(),
                        ),
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_create_account.desc(),
                            isTapped = true,
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_create_account_where_screen.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_create_account_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_create_account_step_1.desc(),
            SiteRes.strings.site_guide_create_account_step_2.desc(),
            SiteRes.strings.site_guide_create_account_step_3.desc(),
            SiteRes.strings.site_guide_create_account_step_4.desc(),
            SiteRes.strings.site_guide_create_account_step_5.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_create_account_tip_1.desc(),
            SiteRes.strings.site_guide_create_account_tip_2.desc(),
            SiteRes.strings.site_guide_create_account_tip_3.desc(),
        ),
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
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_sign_in.desc(),
                    bottomControls = listOf(
                        ScreenControl.Button(
                            SiteRes.strings.site_guides_control_sign_in_passkey.desc(),
                            isTapped = true,
                        ),
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_create_account.desc(),
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_sign_in_where_screen.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_sign_in_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_ACCOUNT),
        steps = listOf(
            SiteRes.strings.site_guide_sign_in_step_1.desc(),
            SiteRes.strings.site_guide_sign_in_step_2.desc(),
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

    val createBusiness = Guide(
        slug = GuideSlugs.CREATE_BUSINESS,
        title = SiteRes.strings.site_guide_create_business_title.desc(),
        summary = SiteRes.strings.site_guide_create_business_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_create_business_where_tab.desc(),
            ),
            screens = listOf(
                getStartedScreen(
                    isCreateTapped = true,
                    instruction = SiteRes.strings.site_guide_create_business_where_screen.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_create_business_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_create_business_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_create_business_step_1.desc(),
            SiteRes.strings.site_guide_create_business_step_2.desc(),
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
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_create_business_where_tab.desc(),
            ),
            screens = listOf(
                getStartedScreen(
                    isCreateTapped = false,
                    instruction = SiteRes.strings.site_guide_join_business_where_screen.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_join_business_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_join_business_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.INVITE_EMPLOYEE),
        steps = listOf(
            SiteRes.strings.site_guide_join_business_step_1.desc(),
            SiteRes.strings.site_guide_join_business_step_2.desc(),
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

    val setUpOnlineBooking = Guide(
        slug = GuideSlugs.SET_UP_ONLINE_BOOKING,
        title = SiteRes.strings.site_guide_set_up_booking_title.desc(),
        summary = SiteRes.strings.site_guide_set_up_booking_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.DASHBOARD,
                SiteRes.strings.site_guide_set_up_booking_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_set_up_booking.desc(),
                    section = ScreenSection(
                        title = null,
                        rows = listOf(
                            ScreenRow(
                                SiteRes.images.material_event_available,
                                SiteRes.strings.site_guides_row_turn_on_booking.desc(),
                            ),
                            ScreenRow(
                                SiteRes.images.material_design_services,
                                SiteRes.strings.site_guides_row_add_first_service.desc(),
                            ),
                            ScreenRow(
                                DesignSystem.images.material_schedule,
                                SiteRes.strings.site_guides_row_set_work_hours.desc(),
                            ),
                            ScreenRow(
                                DesignSystem.images.material_link,
                                SiteRes.strings.site_guides_row_choose_link.desc(),
                            ),
                            ScreenRow(
                                DesignSystem.images.material_notifications,
                                SiteRes.strings.site_guides_row_turn_on_notifications.desc(),
                            ),
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_set_up_booking_where_screen.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_set_up_booking_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_BUSINESS),
        steps = listOf(
            SiteRes.strings.site_guide_set_up_booking_step_1.desc(),
            SiteRes.strings.site_guide_set_up_booking_step_2.desc(),
            SiteRes.strings.site_guide_set_up_booking_step_3.desc(),
            SiteRes.strings.site_guide_set_up_booking_step_4.desc(),
            SiteRes.strings.site_guide_set_up_booking_step_5.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_set_up_booking_tip_1.desc(),
            SiteRes.strings.site_guide_set_up_booking_tip_2.desc(),
            SiteRes.strings.site_guide_set_up_booking_tip_3.desc(),
            SiteRes.strings.site_guide_set_up_booking_tip_4.desc(),
        ),
        problems = listOf(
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

    private fun getStartedScreen(isCreateTapped: Boolean, instruction: StringDesc): GuideScreen {
        return GuideScreen(
            title = SiteRes.strings.site_guides_screen_get_started.desc(),
            section = ScreenSection(
                title = null,
                rows = listOf(
                    ScreenRow(
                        SiteRes.images.material_storefront,
                        SiteRes.strings.site_guides_row_create_business.desc(),
                        isTapped = isCreateTapped,
                    ),
                    ScreenRow(
                        SiteRes.images.material_group_add,
                        SiteRes.strings.site_guides_row_join_business.desc(),
                        isTapped = !isCreateTapped,
                    ),
                ),
            ),
            instruction = instruction,
        )
    }
}
