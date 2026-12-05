package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.site.resources.SiteRes

object ClientGuides {
    val addClient = Guide(
        slug = GuideSlugs.ADD_CLIENT,
        title = SiteRes.strings.site_guide_add_client_title.desc(),
        summary = SiteRes.strings.site_guide_add_client_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_business.desc(),
                    section = ScreenSection(
                        title = SiteRes.strings.site_guides_section_business.desc(),
                        rows = listOf(
                            ScreenRow(
                                DesignSystem.images.material_badge,
                                SiteRes.strings.site_guides_row_employees.desc(),
                            ),
                            ScreenRow(
                                DesignSystem.images.material_people,
                                SiteRes.strings.site_guides_row_clients.desc(),
                                isTapped = true,
                            ),
                            ScreenRow(
                                DesignSystem.images.material_category,
                                SiteRes.strings.site_guides_row_services.desc(),
                            ),
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_add_client_where_business.desc(),
                ),
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_clients.desc(),
                    endControls = listOf(
                        ScreenControl.Icon(DesignSystem.images.material_contacts),
                        ScreenControl.Icon(DesignSystem.images.material_add, isTapped = true),
                    ),
                    instruction = SiteRes.strings.site_guide_add_client_where_clients.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_add_client_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_add_client_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_add_client_step_1.desc(),
            SiteRes.strings.site_guide_add_client_step_2.desc(),
            SiteRes.strings.site_guide_add_client_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_add_client_tip_1.desc(),
            SiteRes.strings.site_guide_add_client_tip_2.desc(),
            SiteRes.strings.site_guide_add_client_tip_3.desc(),
            SiteRes.strings.site_guide_add_client_tip_4.desc(),
            SiteRes.strings.site_guide_add_client_tip_5.desc(),
            SiteRes.strings.site_guide_add_client_tip_6.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_add_client_problem_email.desc(),
                SiteRes.strings.site_guide_add_client_problem_email_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_add_client_problem_limit.desc(),
                SiteRes.strings.site_guide_add_client_problem_limit_fix.desc(),
            ),
        ),
    )
}
