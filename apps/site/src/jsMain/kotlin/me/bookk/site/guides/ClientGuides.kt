package me.bookk.site.guides

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object ClientGuides {
    val addClient = Guide(
        slug = GuideSlugs.ADD_CLIENT,
        title = SiteRes.strings.site_guide_add_client_title.desc(),
        summary = SiteRes.strings.site_guide_add_client_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_add_client_before.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_business.desc(),
                GuideScreen.Screenshot("business-clients"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_clients.desc(),
                GuideScreen.Screenshot("clients-add"),
                note = SiteRes.strings.site_guide_add_client_where_hidden.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_client_step_1.desc(),
                GuideScreen.Screenshot("client-name"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_client_step_2.desc(),
                GuideScreen.Screenshot("client-contacts"),
                note = SiteRes.strings.site_guide_add_client_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_client_step_3.desc(),
                GuideScreen.Screenshot("client-create"),
                note = SiteRes.strings.site_guide_add_client_tip_1.desc(),
            ),
        ),
        goodToKnow = listOf(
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

    val importClients = Guide(
        slug = GuideSlugs.IMPORT_CLIENTS,
        title = SiteRes.strings.site_guide_import_clients_title.desc(),
        summary = SiteRes.strings.site_guide_import_clients_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_import_clients_before.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_business.desc(),
                GuideScreen.Screenshot("business-clients"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_import_clients_where_clients.desc(),
                GuideScreen.Screenshot("clients-import"),
                note = SiteRes.strings.site_guide_import_clients_where_hidden.desc(),
            ),
            GuideStep(SiteRes.strings.site_guide_import_clients_step_1.desc()),
            GuideStep(
                SiteRes.strings.site_guide_import_clients_step_2.desc(),
                GuideScreen.Screenshot("import-pick"),
                note = SiteRes.strings.site_guide_import_clients_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_import_clients_step_3.desc(),
                GuideScreen.Screenshot("import-select"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_import_clients_step_4.desc(),
                note = SiteRes.strings.site_guide_import_clients_tip_2.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_import_clients_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_import_clients_problem_access.desc(),
                SiteRes.strings.site_guide_import_clients_problem_access_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_import_clients_problem_none.desc(),
                SiteRes.strings.site_guide_import_clients_problem_none_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_import_clients_problem_limit.desc(),
                SiteRes.strings.site_guide_import_clients_problem_limit_fix.desc(),
            ),
        ),
    )

    val editClient = Guide(
        slug = GuideSlugs.EDIT_CLIENT,
        title = SiteRes.strings.site_guide_edit_client_title.desc(),
        summary = SiteRes.strings.site_guide_edit_client_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_edit_client_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.ADD_CLIENT, GuideSlugs.IMPORT_CLIENTS),
        steps =
        listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
        ) +
            clientCardSteps(SiteRes.strings.site_guide_edit_client_where_hidden.desc()) +
            listOf(
                GuideStep(
                    SiteRes.strings.site_guide_edit_client_step_1.desc(),
                    GuideScreen.Screenshot("client-edit-fields"),
                    note = SiteRes.strings.site_guide_edit_client_tip_2.desc(),
                ),
                GuideStep(
                    SiteRes.strings.site_guide_edit_client_step_2.desc(),
                    GuideScreen.Screenshot("client-edit-save"),
                    note = SiteRes.strings.site_guide_edit_client_tip_1.desc(),
                ),
            ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_edit_client_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_edit_client_problem_email.desc(),
                SiteRes.strings.site_guide_edit_client_problem_email_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_edit_client_problem_contact.desc(),
                SiteRes.strings.site_guide_edit_client_problem_contact_fix.desc(),
            ),
        ),
    )

    val suspendClient = Guide(
        slug = GuideSlugs.SUSPEND_CLIENT,
        title = SiteRes.strings.site_guide_suspend_client_title.desc(),
        summary = SiteRes.strings.site_guide_suspend_client_summary.desc(),
        steps = listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_business.desc(),
                GuideScreen.Screenshot("business-clients"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_client_where_list.desc(),
                GuideScreen.Screenshot("clients-row"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_suspend_client_step_1.desc(),
                GuideScreen.Screenshot("client-suspend"),
                note = SiteRes.strings.site_guide_suspend_client_where_hidden.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_suspend_client_tip_1.desc(),
            SiteRes.strings.site_guide_suspend_client_tip_2.desc(),
            SiteRes.strings.site_guide_suspend_client_tip_3.desc(),
            SiteRes.strings.site_guide_suspend_client_tip_4.desc(),
        ),
        problems = emptyList(),
    )

    val deleteClient = Guide(
        slug = GuideSlugs.DELETE_CLIENT,
        title = SiteRes.strings.site_guide_delete_client_title.desc(),
        summary = SiteRes.strings.site_guide_delete_client_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_delete_client_before.desc(),
        steps =
        listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
                GuideScreen.Screenshot(AppTab.BUSINESS),
            ),
        ) +
            clientCardSteps() +
            listOf(
                GuideStep(
                    SiteRes.strings.site_guide_delete_client_where_edit.desc(),
                    GuideScreen.Screenshot("edit-client-delete"),
                    note = SiteRes.strings.site_guide_delete_client_where_hidden.desc(),
                ),
                GuideStep(
                    SiteRes.strings.site_guide_delete_client_step_1.desc(),
                    GuideScreen.Screenshot("client-delete-confirm"),
                ),
                GuideStep(
                    SiteRes.strings.site_guide_delete_client_step_2.desc(),
                    note = SiteRes.strings.site_guide_delete_client_tip_3.desc(),
                ),
            ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_delete_client_tip_1.desc(),
            SiteRes.strings.site_guide_delete_client_tip_2.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_delete_client_problem_identity.desc(),
                SiteRes.strings.site_guide_delete_client_problem_identity_fix.desc(),
            ),
        ),
    )

    private fun clientCardSteps(cardNote: StringDesc? = null): List<GuideStep> {
        return listOf(
            GuideStep(
                SiteRes.strings.site_guide_add_client_where_business.desc(),
                GuideScreen.Screenshot("business-clients"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_client_where_list.desc(),
                GuideScreen.Screenshot("clients-row"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_client_where_card.desc(),
                GuideScreen.Screenshot("client-edit"),
                note = cardNote,
            ),
        )
    }
}
