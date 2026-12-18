package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object ClientPrivacyGuides {
    val legalDocuments = Guide(
        slug = ClientGuideSlugs.LEGAL_DOCUMENTS,
        title = SiteRes.strings.site_guide_client_legal_title.desc(),
        summary = SiteRes.strings.site_guide_client_legal_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                ClientAppScreens.homeSettings(),
                ClientAppScreens.settingsRow(
                    ClientSettingsRow.PRIVACY,
                    SiteRes.strings.site_guide_client_legal_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        steps = listOf(
            SiteRes.strings.site_guide_client_legal_step_1.desc(),
            SiteRes.strings.site_guide_client_legal_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_legal_tip_1.desc(),
            SiteRes.strings.site_guide_client_legal_tip_2.desc(),
            SiteRes.strings.site_guide_client_legal_tip_3.desc(),
            SiteRes.strings.site_guide_client_legal_tip_4.desc(),
            SiteRes.strings.site_guide_client_legal_tip_5.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_legal_problem_load.desc(),
                SiteRes.strings.site_guide_client_legal_problem_load_fix.desc(),
            ),
        ),
    )

    val exportPersonalData = Guide(
        slug = ClientGuideSlugs.PERSONAL_EXPORT,
        title = SiteRes.strings.site_guide_client_export_title.desc(),
        summary = SiteRes.strings.site_guide_client_export_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                ClientAppScreens.homeSettings(),
                ClientAppScreens.settingsRow(
                    ClientSettingsRow.EXPORT_MY_DATA,
                    SiteRes.strings.site_guide_client_export_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        steps = listOf(
            SiteRes.strings.site_guide_client_export_step_1.desc(),
            SiteRes.strings.site_guide_client_export_step_2.desc(),
            SiteRes.strings.site_guide_client_export_step_3.desc(),
            SiteRes.strings.site_guide_client_export_step_4.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_export_tip_1.desc(),
            SiteRes.strings.site_guide_client_export_tip_2.desc(),
            SiteRes.strings.site_guide_client_export_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_export_problem_cooldown.desc(),
                SiteRes.strings.site_guide_client_export_problem_cooldown_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_export_problem_expired.desc(),
                SiteRes.strings.site_guide_client_export_problem_expired_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_export_problem_confirmation.desc(),
                SiteRes.strings.site_guide_client_export_problem_confirmation_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_export_problem_bot.desc(),
                SiteRes.strings.site_guide_client_export_problem_bot_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_export_problem_download.desc(),
                SiteRes.strings.site_guide_client_export_problem_download_fix.desc(),
            ),
        ),
    )

    val deleteAccount = Guide(
        slug = ClientGuideSlugs.DELETE_ACCOUNT,
        title = SiteRes.strings.site_guide_client_delete_account_title.desc(),
        summary = SiteRes.strings.site_guide_client_delete_account_summary.desc(),
        location = GuideLocation(
            tabStep = null,
            screens = listOf(
                ClientAppScreens.homeSettings(),
                ClientAppScreens.settingsRow(
                    ClientSettingsRow.DELETE_ACCOUNT,
                    SiteRes.strings.site_guide_client_delete_account_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_client_delete_account_before.desc(),
        beforeYouStartGuides = listOf(ClientGuideSlugs.PERSONAL_EXPORT),
        steps = listOf(
            SiteRes.strings.site_guide_client_delete_account_step_1.desc(),
            SiteRes.strings.site_guide_client_delete_account_step_2.desc(),
            SiteRes.strings.site_guide_client_delete_account_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_client_delete_account_tip_1.desc(),
            SiteRes.strings.site_guide_client_delete_account_tip_2.desc(),
            SiteRes.strings.site_guide_client_delete_account_tip_3.desc(),
            SiteRes.strings.site_guide_client_delete_account_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_client_delete_account_problem_hold.desc(),
                SiteRes.strings.site_guide_client_delete_account_problem_hold_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_delete_account_problem_confirmation.desc(),
                SiteRes.strings.site_guide_client_delete_account_problem_confirmation_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_client_delete_account_problem_bot.desc(),
                SiteRes.strings.site_guide_client_delete_account_problem_bot_fix.desc(),
            ),
        ),
    )
}
