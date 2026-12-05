package me.bookk.site.guides

import dev.icerock.moko.resources.desc.StringDesc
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
                BusinessTabScreens.businessSection(
                    tapped = BusinessRow.CLIENTS,
                    instruction = SiteRes.strings.site_guide_add_client_where_business.desc(),
                ),
                clientsScreen(
                    tapped = ClientsAction.ADD,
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
                BusinessTabScreens.businessSection(
                    tapped = BusinessRow.CLIENTS,
                    instruction = SiteRes.strings.site_guide_add_client_where_business.desc(),
                ),
                clientsScreen(
                    tapped = ClientsAction.IMPORT,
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
            screens = clientCardScreens() + GuideScreen(
                title = SiteRes.strings.site_guides_screen_edit_client.desc(),
                bottomControls = listOf(
                    ScreenControl.Label(
                        SiteRes.strings.site_guides_control_delete_client.desc(),
                        isTapped = true,
                    ),
                ),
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

    private enum class ClientsAction {
        IMPORT,
        ADD,
    }

    private fun clientsScreen(tapped: ClientsAction, instruction: StringDesc): GuideScreen {
        return GuideScreen(
            title = SiteRes.strings.site_guides_screen_clients.desc(),
            endControls = listOf(
                ScreenControl.Icon(
                    DesignSystem.images.material_contacts,
                    isTapped =
                    tapped == ClientsAction.IMPORT,
                ),
                ScreenControl.Icon(
                    DesignSystem.images.material_add,
                    isTapped =
                    tapped == ClientsAction.ADD,
                ),
            ),
            instruction = instruction,
        )
    }

    private fun clientCardScreens(): List<GuideScreen> {
        return listOf(
            BusinessTabScreens.businessSection(
                tapped = BusinessRow.CLIENTS,
                instruction = SiteRes.strings.site_guide_add_client_where_business.desc(),
            ),
            GuideScreen(
                title = SiteRes.strings.site_guides_screen_clients.desc(),
                section = ScreenSection(
                    title = null,
                    rows = listOf(
                        ScreenRow(
                            SiteRes.images.material_person,
                            SiteRes.strings.site_guides_row_client_example_1.desc(),
                            isTapped = true,
                        ),
                        ScreenRow(
                            SiteRes.images.material_person,
                            SiteRes.strings.site_guides_row_client_example_2.desc(),
                        ),
                    ),
                ),
                instruction = SiteRes.strings.site_guide_edit_client_where_list.desc(),
            ),
            GuideScreen(
                title = SiteRes.strings.site_guides_row_client_example_1.desc(),
                endControls = listOf(
                    ScreenControl.Label(
                        SiteRes.strings.site_guides_control_edit.desc(),
                        isTapped = true,
                    ),
                ),
                instruction = SiteRes.strings.site_guide_edit_client_where_card.desc(),
            ),
        )
    }
}
