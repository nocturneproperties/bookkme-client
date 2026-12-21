package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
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
                GuideScreen.Screenshot(
                    name = "business-clients",
                    instruction = SiteRes.strings.site_guide_add_client_where_business.desc(),
                ),
                GuideScreen.Screenshot(
                    name = "clients-add",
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

    val importClients = Guide(
        slug = GuideSlugs.IMPORT_CLIENTS,
        title = SiteRes.strings.site_guide_import_clients_title.desc(),
        summary = SiteRes.strings.site_guide_import_clients_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
            ),
            screens = listOf(
                GuideScreen.Screenshot(
                    name = "business-clients",
                    instruction = SiteRes.strings.site_guide_add_client_where_business.desc(),
                ),
                GuideScreen.Screenshot(
                    name = "clients-import",
                    instruction = SiteRes.strings.site_guide_import_clients_where_clients.desc(),
                ),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_import_clients_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_import_clients_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_import_clients_step_1.desc(),
            SiteRes.strings.site_guide_import_clients_step_2.desc(),
            SiteRes.strings.site_guide_import_clients_step_3.desc(),
            SiteRes.strings.site_guide_import_clients_step_4.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_import_clients_tip_1.desc(),
            SiteRes.strings.site_guide_import_clients_tip_2.desc(),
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
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
            ),
            screens = clientCardScreens(),
            hiddenControlNote = SiteRes.strings.site_guide_edit_client_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_edit_client_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.ADD_CLIENT, GuideSlugs.IMPORT_CLIENTS),
        steps = listOf(
            SiteRes.strings.site_guide_edit_client_step_1.desc(),
            SiteRes.strings.site_guide_edit_client_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_edit_client_tip_1.desc(),
            SiteRes.strings.site_guide_edit_client_tip_2.desc(),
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

    val deleteClient = Guide(
        slug = GuideSlugs.DELETE_CLIENT,
        title = SiteRes.strings.site_guide_delete_client_title.desc(),
        summary = SiteRes.strings.site_guide_delete_client_summary.desc(),
        location = GuideLocation(
            tabStep = TabStep(
                AppTab.BUSINESS,
                SiteRes.strings.site_guide_add_client_where_tab.desc(),
            ),
            screens = clientCardScreens() + GuideScreen.Screenshot(
                name = "edit-client-delete",
                instruction = SiteRes.strings.site_guide_delete_client_where_edit.desc(),
            ),
            hiddenControlNote = SiteRes.strings.site_guide_delete_client_where_hidden.desc(),
        ),
        beforeYouStart = SiteRes.strings.site_guide_delete_client_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_delete_client_step_1.desc(),
            SiteRes.strings.site_guide_delete_client_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_delete_client_tip_1.desc(),
            SiteRes.strings.site_guide_delete_client_tip_2.desc(),
            SiteRes.strings.site_guide_delete_client_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_delete_client_problem_identity.desc(),
                SiteRes.strings.site_guide_delete_client_problem_identity_fix.desc(),
            ),
        ),
    )

    private fun clientCardScreens(): List<GuideScreen> {
        return listOf(
            GuideScreen.Screenshot(
                name = "business-clients",
                instruction = SiteRes.strings.site_guide_add_client_where_business.desc(),
            ),
            GuideScreen.Screenshot(
                name = "clients-row",
                instruction = SiteRes.strings.site_guide_edit_client_where_list.desc(),
            ),
            GuideScreen.Screenshot(
                name = "client-edit",
                instruction = SiteRes.strings.site_guide_edit_client_where_card.desc(),
            ),
        )
    }
}
