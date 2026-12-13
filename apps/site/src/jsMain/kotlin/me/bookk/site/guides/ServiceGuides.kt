package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object ServiceGuides {
    val addService = Guide(
        slug = GuideSlugs.ADD_SERVICE,
        title = SiteRes.strings.site_guide_add_service_title.desc(),
        summary = SiteRes.strings.site_guide_add_service_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
            ),
            screens = listOf(
                BusinessTabScreens.businessSection(
                    tapped = BusinessRow.SERVICES,
                    instruction = SiteRes.strings.site_guide_add_service_where_business.desc(),
                ),
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_services.desc(),
                    endControls = listOf(
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_add.desc(),
                            isTapped = true,
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_add_service_where_services.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_add_service_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_add_service_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_add_service_step_1.desc(),
            SiteRes.strings.site_guide_add_service_step_2.desc(),
            SiteRes.strings.site_guide_add_service_step_3.desc(),
            SiteRes.strings.site_guide_add_service_step_4.desc(),
            SiteRes.strings.site_guide_add_service_step_5.desc(),
            SiteRes.strings.site_guide_add_service_step_6.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_add_service_tip_1.desc(),
            SiteRes.strings.site_guide_add_service_tip_2.desc(),
            SiteRes.strings.site_guide_add_service_tip_3.desc(),
            SiteRes.strings.site_guide_add_service_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_add_service_problem_exists.desc(),
                SiteRes.strings.site_guide_add_service_problem_exists_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_add_service_problem_price.desc(),
                SiteRes.strings.site_guide_add_service_problem_price_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_add_service_problem_limit.desc(),
                SiteRes.strings.site_guide_add_service_problem_limit_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_add_service_problem_employee.desc(),
                SiteRes.strings.site_guide_add_service_problem_employee_fix.desc(),
            ),
        ),
    )

    val editService = Guide(
        slug = GuideSlugs.EDIT_SERVICE,
        title = SiteRes.strings.site_guide_edit_service_title.desc(),
        summary = SiteRes.strings.site_guide_edit_service_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
            ),
            screens = listOf(
                BusinessTabScreens.businessSection(
                    tapped = BusinessRow.SERVICES,
                    instruction = SiteRes.strings.site_guide_add_service_where_business.desc(),
                ),
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_services.desc(),
                    section = ScreenSection(
                        title = null,
                        rows = listOf(
                            ScreenRow(
                                SiteRes.images.material_design_services,
                                SiteRes.strings.site_guides_row_service_example_1.desc(),
                                isTapped = true,
                            ),
                            ScreenRow(
                                SiteRes.images.material_design_services,
                                SiteRes.strings.site_guides_row_service_example_2.desc(),
                            ),
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_edit_service_where_list.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_edit_service_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_edit_service_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.ADD_SERVICE),
        steps = listOf(
            SiteRes.strings.site_guide_edit_service_step_1.desc(),
            SiteRes.strings.site_guide_edit_service_step_2.desc(),
            SiteRes.strings.site_guide_edit_service_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_edit_service_tip_1.desc(),
            SiteRes.strings.site_guide_edit_service_tip_2.desc(),
            SiteRes.strings.site_guide_edit_service_tip_3.desc(),
            SiteRes.strings.site_guide_edit_service_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_edit_service_problem_delete.desc(),
                SiteRes.strings.site_guide_edit_service_problem_delete_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_add_service_problem_employee.desc(),
                SiteRes.strings.site_guide_add_service_problem_employee_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_edit_service_problem_price.desc(),
                SiteRes.strings.site_guide_edit_service_problem_price_fix.desc(),
            ),
        ),
    )
}
