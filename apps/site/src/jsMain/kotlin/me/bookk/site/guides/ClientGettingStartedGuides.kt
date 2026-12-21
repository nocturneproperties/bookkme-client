package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.site.resources.SiteRes

object ClientGettingStartedGuides {
    val openBookingLink = Guide(
        slug = ClientGuideSlugs.OPEN_BOOKING_LINK,
        title = SiteRes.strings.site_guide_client_open_link_title.desc(),
        summary = SiteRes.strings.site_guide_client_open_link_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                ClientAppScreens.bookingLink(
                    SiteRes.strings.site_guide_client_open_link_where_chat.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        steps = listOf(
            SiteRes.strings.site_guide_client_open_link_step_1.desc(),
            SiteRes.strings.site_guide_client_open_link_step_2.desc(),
            SiteRes.strings.site_guide_client_open_link_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_open_link_tip_1.desc(),
            SiteRes.strings.site_guide_client_open_link_tip_2.desc(),
            SiteRes.strings.site_guide_client_open_link_tip_3.desc(),
            SiteRes.strings.site_guide_client_open_link_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_open_link_problem_not_found.desc(),
                SiteRes.strings.site_guide_client_open_link_problem_not_found_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_open_link_problem_not_enabled.desc(),
                SiteRes.strings.site_guide_client_open_link_problem_not_enabled_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_open_link_problem_limit.desc(),
                SiteRes.strings.site_guide_client_open_link_problem_limit_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_open_link_problem_browser.desc(),
                SiteRes.strings.site_guide_client_open_link_problem_browser_fix.desc(),
            ),
        ),
    )

    val createAccount = Guide(
        slug = ClientGuideSlugs.CREATE_ACCOUNT,
        title = SiteRes.strings.site_guide_client_create_account_title.desc(),
        summary = SiteRes.strings.site_guide_client_create_account_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                GuideScreen.Sketch(
                    title = SiteRes.strings.site_guides_client_screen_welcome.desc(),
                    titleAlignment = SketchAlignment.START,
                    section = ScreenSection(
                        title = SiteRes.strings.site_guides_client_section_before_you_start.desc(),
                        rows = listOf(
                            ScreenRow(
                                DesignSystem.images.material_policy,
                                SiteRes.strings.site_guides_row_privacy_policy.desc(),
                            ),
                            ScreenRow(
                                DesignSystem.images.material_description,
                                SiteRes.strings.site_guides_client_row_terms_of_service.desc(),
                            ),
                        ),
                    ),
                    bottomControls = listOf(
                        ScreenControl.Button(
                            SiteRes.strings.site_guides_client_control_create_account.desc(),
                        ),
                    ),
                    instruction =
                    SiteRes.strings.site_guide_client_create_account_where_welcome.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_client_create_account_before.desc(),
        beforeYouStartGuides = listOf(ClientGuideSlugs.OPEN_BOOKING_LINK),
        steps = listOf(
            SiteRes.strings.site_guide_client_create_account_step_1.desc(),
            SiteRes.strings.site_guide_client_create_account_step_2.desc(),
            SiteRes.strings.site_guide_client_create_account_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_create_account_tip_1.desc(),
            SiteRes.strings.site_guide_client_create_account_tip_2.desc(),
            SiteRes.strings.site_guide_client_create_account_tip_3.desc(),
            SiteRes.strings.site_guide_client_create_account_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_create_account_problem_acceptance.desc(),
                SiteRes.strings.site_guide_client_create_account_problem_acceptance_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_create_account_problem_expired.desc(),
                SiteRes.strings.site_guide_client_create_account_problem_expired_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_create_account_problem_invalid.desc(),
                SiteRes.strings.site_guide_client_create_account_problem_invalid_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_create_account_problem_unavailable.desc(),
                SiteRes.strings.site_guide_client_create_account_problem_unavailable_fix.desc(),
            ),
        ),
    )
}
