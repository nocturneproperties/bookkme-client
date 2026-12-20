package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.site.resources.SiteRes

object TeamGuides {
    val inviteEmployee = Guide(
        slug = GuideSlugs.INVITE_EMPLOYEE,
        title = SiteRes.strings.site_guide_invite_employee_title.desc(),
        summary = SiteRes.strings.site_guide_invite_employee_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
            ),
            screens = listOf(
                BusinessTabScreens.businessSection(
                    tapped = BusinessRow.EMPLOYEES,
                    instruction = SiteRes.strings.site_guide_invite_employee_where_business.desc(),
                ),
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_employees.desc(),
                    endControls = listOf(
                        ScreenControl.Icon(DesignSystem.images.material_add, isTapped = true),
                    ),
                    instruction = SiteRes.strings.site_guide_invite_employee_where_employees.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_invite_employee_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_invite_employee_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_ACCOUNT),
        steps = listOf(
            SiteRes.strings.site_guide_invite_employee_step_1.desc(),
            SiteRes.strings.site_guide_invite_employee_step_2.desc(),
            SiteRes.strings.site_guide_invite_employee_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_invite_employee_tip_1.desc(),
            SiteRes.strings.site_guide_invite_employee_tip_2.desc(),
            SiteRes.strings.site_guide_invite_employee_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_invite_employee_problem_pending.desc(),
                SiteRes.strings.site_guide_invite_employee_problem_pending_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_invite_employee_problem_daily.desc(),
                SiteRes.strings.site_guide_invite_employee_problem_daily_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_invite_employee_problem_limit.desc(),
                SiteRes.strings.site_guide_invite_employee_problem_limit_fix.desc(),
            ),
        ),
    )

    val setUpEmployee = Guide(
        slug = GuideSlugs.SET_UP_EMPLOYEE,
        title = SiteRes.strings.site_guide_setup_employee_title.desc(),
        summary = SiteRes.strings.site_guide_setup_employee_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
            ),
            screens = employeeScreens(),
            hiddenControlNote = SiteRes.strings.site_guide_setup_employee_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_setup_employee_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.ADD_SERVICE, GuideSlugs.INVITE_EMPLOYEE),
        steps = listOf(
            SiteRes.strings.site_guide_setup_employee_step_1.desc(),
            SiteRes.strings.site_guide_setup_employee_step_2.desc(),
            SiteRes.strings.site_guide_setup_employee_step_3.desc(),
            SiteRes.strings.site_guide_setup_employee_step_4.desc(),
            SiteRes.strings.site_guide_setup_employee_step_5.desc(),
            SiteRes.strings.site_guide_setup_employee_step_6.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_setup_employee_tip_1.desc(),
            SiteRes.strings.site_guide_setup_employee_tip_2.desc(),
            SiteRes.strings.site_guide_setup_employee_tip_3.desc(),
            SiteRes.strings.site_guide_setup_employee_tip_4.desc(),
            SiteRes.strings.site_guide_setup_employee_tip_5.desc(),
            SiteRes.strings.site_guide_setup_employee_tip_6.desc(),
            SiteRes.strings.site_guide_setup_employee_tip_7.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_setup_employee_problem_hours.desc(),
                SiteRes.strings.site_guide_setup_employee_problem_hours_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_setup_employee_problem_range.desc(),
                SiteRes.strings.site_guide_setup_employee_problem_range_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_setup_employee_problem_follows.desc(),
                SiteRes.strings.site_guide_setup_employee_problem_follows_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_setup_employee_problem_permissions.desc(),
                SiteRes.strings.site_guide_setup_employee_problem_permissions_fix.desc(),
            ),
        ),
    )

    val suspendEmployee = Guide(
        slug = GuideSlugs.SUSPEND_EMPLOYEE,
        title = SiteRes.strings.site_guide_suspend_employee_title.desc(),
        summary = SiteRes.strings.site_guide_suspend_employee_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
            ),
            screens = employeeScreens() + GuideScreen(
                title = SiteRes.strings.site_guides_row_employee_example_1.desc(),
                bottomControls = listOf(
                    ScreenControl.Label(
                        SiteRes.strings.site_guides_control_suspend_employee.desc(),
                        isTapped = true,
                    ),
                ),
                instruction = SiteRes.strings.site_guide_suspend_employee_where_edit.desc(),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_suspend_employee_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_suspend_employee_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_suspend_employee_step_1.desc(),
            SiteRes.strings.site_guide_suspend_employee_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_suspend_employee_tip_1.desc(),
            SiteRes.strings.site_guide_suspend_employee_tip_2.desc(),
            SiteRes.strings.site_guide_suspend_employee_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_suspend_employee_problem_limit.desc(),
                SiteRes.strings.site_guide_suspend_employee_problem_limit_fix.desc(),
            ),
        ),
    )

    private fun employeeScreens(): List<GuideScreen> {
        return listOf(
            BusinessTabScreens.businessSection(
                tapped = BusinessRow.EMPLOYEES,
                instruction = SiteRes.strings.site_guide_invite_employee_where_business.desc(),
            ),
            GuideScreen(
                title = SiteRes.strings.site_guides_screen_employees.desc(),
                section = ScreenSection(
                    title = null,
                    rows = listOf(
                        ScreenRow(
                            SiteRes.images.material_person,
                            SiteRes.strings.site_guides_row_employee_example_1.desc(),
                            isTapped = true,
                        ),
                        ScreenRow(
                            SiteRes.images.material_person,
                            SiteRes.strings.site_guides_row_employee_example_2.desc(),
                        ),
                    ),
                ),
                instruction = SiteRes.strings.site_guide_setup_employee_where_list.desc(),
            ),
        )
    }
}
