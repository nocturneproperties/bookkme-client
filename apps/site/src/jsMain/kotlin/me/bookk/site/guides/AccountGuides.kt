package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object AccountGuides {
    val editProfile = Guide(
        slug = GuideSlugs.EDIT_PROFILE,
        title = SiteRes.strings.site_guide_edit_profile_title.desc(),
        summary = SiteRes.strings.site_guide_edit_profile_summary.desc(),
        location = GuideLocation(
            tabStep = SettingsTabScreens.tabStep,
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_settings.desc(),
                    endControls = listOf(
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_edit.desc(),
                            isTapped = true,
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_edit_profile_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        steps = listOf(
            SiteRes.strings.site_guide_edit_profile_step_1.desc(),
            SiteRes.strings.site_guide_edit_profile_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_edit_profile_tip_1.desc(),
            SiteRes.strings.site_guide_edit_profile_tip_2.desc(),
            SiteRes.strings.site_guide_edit_profile_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_edit_profile_problem_name.desc(),
                SiteRes.strings.site_guide_edit_profile_problem_name_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_edit_profile_problem_phone.desc(),
                SiteRes.strings.site_guide_edit_profile_problem_phone_fix.desc(),
            ),
        ),
    )

    val changeEmail = Guide(
        slug = GuideSlugs.CHANGE_EMAIL,
        title = SiteRes.strings.site_guide_change_email_title.desc(),
        summary = SiteRes.strings.site_guide_change_email_summary.desc(),
        location = GuideLocation(
            tabStep = SettingsTabScreens.tabStep,
            screens = listOf(
                SettingsTabScreens.accountSection(
                    tapped = AccountRow.CHANGE_EMAIL,
                    instruction = SiteRes.strings.site_guide_change_email_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_change_email_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_change_email_step_1.desc(),
            SiteRes.strings.site_guide_change_email_step_2.desc(),
            SiteRes.strings.site_guide_change_email_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_change_email_tip_1.desc(),
            SiteRes.strings.site_guide_change_email_tip_2.desc(),
            SiteRes.strings.site_guide_change_email_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_change_email_problem_taken.desc(),
                SiteRes.strings.site_guide_change_email_problem_taken_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_change_email_problem_undeliverable.desc(),
                SiteRes.strings.site_guide_change_email_problem_undeliverable_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_change_email_problem_expired.desc(),
                SiteRes.strings.site_guide_change_email_problem_expired_fix.desc(),
            ),
        ),
    )

    val managePasskeys = Guide(
        slug = GuideSlugs.MANAGE_PASSKEYS,
        title = SiteRes.strings.site_guide_passkeys_title.desc(),
        summary = SiteRes.strings.site_guide_passkeys_summary.desc(),
        location = GuideLocation(
            tabStep = SettingsTabScreens.tabStep,
            screens = listOf(
                SettingsTabScreens.accountSection(
                    tapped = AccountRow.PASSKEY,
                    instruction = SiteRes.strings.site_guide_passkeys_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_passkeys_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_passkeys_step_1.desc(),
            SiteRes.strings.site_guide_passkeys_step_2.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_passkeys_tip_1.desc(),
            SiteRes.strings.site_guide_passkeys_tip_2.desc(),
            SiteRes.strings.site_guide_passkeys_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_passkeys_problem_last.desc(),
                SiteRes.strings.site_guide_passkeys_problem_last_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_passkeys_problem_limit.desc(),
                SiteRes.strings.site_guide_passkeys_problem_limit_fix.desc(),
            ),
        ),
    )

    val notifications = Guide(
        slug = GuideSlugs.NOTIFICATIONS,
        title = SiteRes.strings.site_guide_notifications_title.desc(),
        summary = SiteRes.strings.site_guide_notifications_summary.desc(),
        location = GuideLocation(
            tabStep = SettingsTabScreens.tabStep,
            screens = listOf(
                SettingsTabScreens.accountSection(
                    tapped = AccountRow.NOTIFICATIONS,
                    instruction = SiteRes.strings.site_guide_notifications_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_notifications_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_notifications_step_1.desc(),
            SiteRes.strings.site_guide_notifications_step_at_work.desc(),
            SiteRes.strings.site_guide_notifications_step_2.desc(),
            SiteRes.strings.site_guide_notifications_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_notifications_tip_1.desc(),
            SiteRes.strings.site_guide_notifications_tip_2.desc(),
            SiteRes.strings.site_guide_notifications_tip_work_channels.desc(),
            SiteRes.strings.site_guide_notifications_tip_3.desc(),
            SiteRes.strings.site_guide_notifications_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_notifications_problem_push.desc(),
                SiteRes.strings.site_guide_notifications_problem_push_fix.desc(),
            ),
        ),
    )

    val privacy = Guide(
        slug = GuideSlugs.PRIVACY,
        title = SiteRes.strings.site_guide_privacy_title.desc(),
        summary = SiteRes.strings.site_guide_privacy_summary.desc(),
        location = GuideLocation(
            tabStep = SettingsTabScreens.tabStep,
            screens = listOf(
                SettingsTabScreens.accountSection(
                    tapped = AccountRow.PRIVACY,
                    instruction = SiteRes.strings.site_guide_privacy_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        steps = listOf(
            SiteRes.strings.site_guide_privacy_step_1.desc(),
            SiteRes.strings.site_guide_privacy_step_2.desc(),
            SiteRes.strings.site_guide_privacy_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_privacy_tip_1.desc(),
            SiteRes.strings.site_guide_privacy_tip_2.desc(),
            SiteRes.strings.site_guide_privacy_tip_3.desc(),
            SiteRes.strings.site_guide_privacy_tip_4.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_privacy_problem_load.desc(),
                SiteRes.strings.site_guide_privacy_problem_load_fix.desc(),
            ),
        ),
    )

    val exportPersonalData = Guide(
        slug = GuideSlugs.PERSONAL_EXPORT,
        title = SiteRes.strings.site_guide_personal_export_title.desc(),
        summary = SiteRes.strings.site_guide_personal_export_summary.desc(),
        location = GuideLocation(
            tabStep = SettingsTabScreens.tabStep,
            screens = listOf(
                SettingsTabScreens.accountSection(
                    tapped = AccountRow.EXPORT_MY_DATA,
                    instruction = SiteRes.strings.site_guide_personal_export_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_personal_export_before.desc(),
        steps = listOf(
            SiteRes.strings.site_guide_personal_export_step_1.desc(),
            SiteRes.strings.site_guide_personal_export_step_2.desc(),
            SiteRes.strings.site_guide_personal_export_step_3.desc(),
            SiteRes.strings.site_guide_personal_export_step_4.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_personal_export_tip_1.desc(),
            SiteRes.strings.site_guide_personal_export_tip_2.desc(),
            SiteRes.strings.site_guide_personal_export_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_personal_export_problem_cooldown.desc(),
                SiteRes.strings.site_guide_personal_export_problem_cooldown_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_personal_export_problem_expired.desc(),
                SiteRes.strings.site_guide_personal_export_problem_expired_fix.desc(),
            ),
        ),
    )

    val deleteAccount = Guide(
        slug = GuideSlugs.DELETE_ACCOUNT,
        title = SiteRes.strings.site_guide_delete_account_title.desc(),
        summary = SiteRes.strings.site_guide_delete_account_summary.desc(),
        location = GuideLocation(
            tabStep = SettingsTabScreens.tabStep,
            screens = listOf(
                SettingsTabScreens.accountSection(
                    tapped = AccountRow.DELETE_ACCOUNT,
                    instruction = SiteRes.strings.site_guide_delete_account_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        beforeYouStart = SiteRes.strings.site_guide_delete_account_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.PERSONAL_EXPORT, GuideSlugs.BUSINESS_EXPORT),
        steps = listOf(
            SiteRes.strings.site_guide_delete_account_step_1.desc(),
            SiteRes.strings.site_guide_delete_account_step_2.desc(),
            SiteRes.strings.site_guide_delete_account_step_3.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_delete_account_tip_1.desc(),
            SiteRes.strings.site_guide_delete_account_tip_2.desc(),
            SiteRes.strings.site_guide_delete_account_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_delete_account_problem_hold.desc(),
                SiteRes.strings.site_guide_delete_account_problem_hold_fix.desc(),
            ),
        ),
    )

    val appearance = Guide(
        slug = GuideSlugs.APPEARANCE,
        title = SiteRes.strings.site_guide_appearance_title.desc(),
        summary = SiteRes.strings.site_guide_appearance_summary.desc(),
        location = GuideLocation(
            tabStep = SettingsTabScreens.tabStep,
            screens = listOf(
                GuideScreen(
                    title = SiteRes.strings.site_guides_screen_settings.desc(),
                    contentControls = listOf(
                        ScreenControl.Label(SiteRes.strings.site_guides_control_theme_dark.desc()),
                        ScreenControl.Label(SiteRes.strings.site_guides_control_theme_light.desc()),
                        ScreenControl.Label(
                            SiteRes.strings.site_guides_control_theme_system.desc(),
                        ),
                    ),
                    instruction = SiteRes.strings.site_guide_appearance_where_settings.desc(),
                ),
            ),
            hiddenControlNote = null,
        ),
        steps = listOf(
            SiteRes.strings.site_guide_appearance_step_1.desc(),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_appearance_tip_1.desc(),
            SiteRes.strings.site_guide_appearance_tip_2.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_appearance_problem_system.desc(),
                SiteRes.strings.site_guide_appearance_problem_system_fix.desc(),
            ),
        ),
    )
}
