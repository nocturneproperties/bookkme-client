package me.bookk.site.guides

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object TeamGuides {
    val inviteEmployee = Guide(
        slug = GuideSlugs.INVITE_EMPLOYEE,
        title = SiteRes.strings.site_guide_invite_employee_title.desc(),
        summary = SiteRes.strings.site_guide_invite_employee_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_invite_employee_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.CREATE_ACCOUNT),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_invite_employee_where_business.desc(),
                GuideScreen.Screenshot("business-employees"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_invite_employee_where_employees.desc(),
                GuideScreen.Screenshot("employees-add"),
                note = SiteRes.strings.site_guide_invite_employee_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_invite_employee_step_1.desc(),
                GuideScreen.Screenshot("invite-generate"),
                note = SiteRes.strings.site_guide_invite_employee_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_invite_employee_step_2.desc(),
                note = SiteRes.strings.site_guide_invite_employee_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_invite_employee_step_3.desc(),
                GuideScreen.Screenshot("join-business-name"),
                note = SiteRes.strings.site_guide_invite_employee_tip_3.desc(),
            ),
        ),
        goodToKnow = emptyList(),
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
        beforeYouStart = SiteRes.strings.site_guide_setup_employee_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.ADD_SERVICE, GuideSlugs.INVITE_EMPLOYEE),
        steps =
        listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
        ) +
            employeeSteps(SiteRes.strings.site_guide_setup_employee_where_hidden.desc()) +
            listOf(
                GuideStep(
                    SiteRes.strings.site_guide_setup_employee_step_1.desc(),
                    GuideScreen.Screenshot("employee-label"),
                ),
                GuideStep(
                    SiteRes.strings.site_guide_setup_employee_step_2.desc(),
                    GuideScreen.Screenshot("employee-services"),
                ),
                GuideStep(
                    SiteRes.strings.site_guide_setup_employee_step_3.desc(),
                    GuideScreen.Screenshot("employee-schedule"),
                    note = SiteRes.strings.site_guide_setup_employee_tip_5.desc(),
                ),
                GuideStep(
                    SiteRes.strings.site_guide_setup_employee_step_4.desc(),
                    GuideScreen.Screenshot("employee-days-off"),
                    note = SiteRes.strings.site_guide_setup_employee_tip_6.desc(),
                ),
                GuideStep(
                    SiteRes.strings.site_guide_setup_employee_step_5.desc(),
                    GuideScreen.Screenshot("employee-permissions"),
                    note = SiteRes.strings.site_guide_setup_employee_tip_3.desc(),
                ),
                GuideStep(
                    SiteRes.strings.site_guide_setup_employee_step_6.desc(),
                    GuideScreen.Screenshot("employee-save"),
                    note = SiteRes.strings.site_guide_setup_employee_tip_7.desc(),
                ),
            ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_setup_employee_tip_1.desc(),
            SiteRes.strings.site_guide_setup_employee_tip_2.desc(),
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
        beforeYouStart = SiteRes.strings.site_guide_suspend_employee_before.desc(),
        steps =
        listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
        ) +
            employeeSteps() +
            listOf(
                GuideStep(
                    SiteRes.strings.site_guide_suspend_employee_where_edit.desc(),
                    GuideScreen.Screenshot("employee-suspend"),
                    note = SiteRes.strings.site_guide_suspend_employee_where_hidden.desc(),
                ),
                GuideStep(
                    SiteRes.strings.site_guide_suspend_employee_step_1.desc(),
                    GuideScreen.Screenshot("suspend-read"),
                ),
                GuideStep(
                    SiteRes.strings.site_guide_suspend_employee_step_2.desc(),
                    GuideScreen.Screenshot("suspend-confirm"),
                ),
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

    private fun employeeSteps(listNote: StringDesc? = null): List<GuideStep> {
        return listOf(
            GuideStep(
                SiteRes.strings.site_guide_invite_employee_where_business.desc(),
                GuideScreen.Screenshot("business-employees"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_setup_employee_where_list.desc(),
                GuideScreen.Screenshot("employees-row"),
                note = listNote,
            ),
        )
    }
}
