package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object ServiceGuides {
    val addService = Guide(
        slug = GuideSlugs.ADD_SERVICE,
        title = SiteRes.strings.site_guide_add_service_title.desc(),
        summary = SiteRes.strings.site_guide_add_service_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_add_service_before.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_service_where_business.desc(),
                GuideScreen.Screenshot("business-services"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_service_where_services.desc(),
                GuideScreen.Screenshot("services-add"),
                note = SiteRes.strings.site_guide_add_service_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_service_step_1.desc(),
                GuideScreen.Screenshot("service-group"),
                note = SiteRes.strings.site_guide_add_service_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_service_step_2.desc(),
                GuideScreen.Screenshot("service-name"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_service_step_3.desc(),
                GuideScreen.Screenshot("service-duration-price"),
                note = SiteRes.strings.site_guide_add_service_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_service_step_4.desc(),
                GuideScreen.Screenshot("service-visible"),
                note = SiteRes.strings.site_guide_add_service_tip_3.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_service_step_5.desc(),
                GuideScreen.Screenshot("service-provided"),
                note = SiteRes.strings.site_guide_add_service_tip_4.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_service_step_6.desc(),
                GuideScreen.Screenshot("service-create"),
            ),
        ),
        goodToKnow = emptyList(),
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
        beforeYouStart = SiteRes.strings.site_guide_edit_service_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.ADD_SERVICE),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_service_where_business.desc(),
                GuideScreen.Screenshot("business-services"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_service_where_list.desc(),
                GuideScreen.Screenshot("services-row"),
                note = SiteRes.strings.site_guide_edit_service_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_service_step_1.desc(),
                GuideScreen.Screenshot("service-edit-fields"),
                note = SiteRes.strings.site_guide_edit_service_tip_4.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_service_step_2.desc(),
                GuideScreen.Screenshot("service-edit-save"),
                note = SiteRes.strings.site_guide_edit_service_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_service_step_3.desc(),
                GuideScreen.Screenshot("service-delete"),
                note = SiteRes.strings.site_guide_edit_service_tip_2.desc(),
            ),
        ),
        goodToKnow = emptyList(),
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
