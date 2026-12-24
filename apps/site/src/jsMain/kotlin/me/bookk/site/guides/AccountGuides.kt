package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object AccountGuides {
    val editProfile = Guide(
        slug = GuideSlugs.EDIT_PROFILE,
        title = SiteRes.strings.site_guide_edit_profile_title.desc(),
        summary = SiteRes.strings.site_guide_edit_profile_summary.desc(),
        steps = listOf(
            SettingsTabScreens.tabStep,
            GuideStep(
                SiteRes.strings.site_guide_edit_profile_where_settings.desc(),
                GuideScreen.Screenshot("settings-edit"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_profile_step_1.desc(),
                GuideScreen.Screenshot("profile-fields"),
                note = SiteRes.strings.site_guide_edit_profile_tip_2.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_edit_profile_step_2.desc(),
                GuideScreen.Screenshot("profile-save"),
            ),
        ),
        goodToKnow = listOf(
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
        beforeYouStart = SiteRes.strings.site_guide_change_email_before.desc(),
        steps = listOf(
            SettingsTabScreens.tabStep,
            GuideStep(
                SiteRes.strings.site_guide_change_email_where_settings.desc(),
                GuideScreen.Screenshot("settings-change-email"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_change_email_step_1.desc(),
                GuideScreen.Screenshot("change-email-field"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_change_email_step_2.desc(),
                GuideScreen.Screenshot("change-email-send"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_change_email_step_3.desc(),
                note = SiteRes.strings.site_guide_change_email_tip_2.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_change_email_tip_1.desc(),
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
            GuideProblem(
                SiteRes.strings.site_guide_demo_problem_email.desc(),
                SiteRes.strings.site_guide_demo_problem_keep_fix.desc(),
            ),
        ),
    )

    val managePasskeys = Guide(
        slug = GuideSlugs.MANAGE_PASSKEYS,
        title = SiteRes.strings.site_guide_passkeys_title.desc(),
        summary = SiteRes.strings.site_guide_passkeys_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_passkeys_before.desc(),
        steps = listOf(
            SettingsTabScreens.tabStep,
            GuideStep(
                SiteRes.strings.site_guide_passkeys_where_settings.desc(),
                GuideScreen.Screenshot("settings-passkey"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_passkeys_step_1.desc(),
                GuideScreen.Screenshot("passkey-add"),
                note = SiteRes.strings.site_guide_passkeys_tip_3.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_passkeys_step_2.desc(),
                note = SiteRes.strings.site_guide_passkeys_tip_1.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_passkeys_tip_2.desc(),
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
            GuideProblem(
                SiteRes.strings.site_guide_demo_problem_passkey.desc(),
                SiteRes.strings.site_guide_demo_problem_keep_fix.desc(),
            ),
        ),
    )

    val notifications = Guide(
        slug = GuideSlugs.NOTIFICATIONS,
        title = SiteRes.strings.site_guide_notifications_title.desc(),
        summary = SiteRes.strings.site_guide_notifications_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_notifications_before.desc(),
        steps = listOf(
            SettingsTabScreens.tabStep,
            GuideStep(
                SiteRes.strings.site_guide_notifications_where_settings.desc(),
                GuideScreen.Screenshot("settings-notifications"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_notifications_step_1.desc(),
                GuideScreen.Screenshot("notifications-mine"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_notifications_step_at_work.desc(),
                GuideScreen.Screenshot("notifications-work"),
                note = SiteRes.strings.site_guide_notifications_tip_work_channels.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_notifications_step_2.desc(),
                GuideScreen.Screenshot("notifications-channels"),
                note = SiteRes.strings.site_guide_notifications_tip_2.desc(),
            ),
            GuideStep(SiteRes.strings.site_guide_notifications_step_3.desc()),
        ),
        goodToKnow = listOf(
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
        steps = listOf(
            SettingsTabScreens.tabStep,
            GuideStep(
                SiteRes.strings.site_guide_privacy_where_settings.desc(),
                GuideScreen.Screenshot("settings-privacy"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_privacy_step_1.desc(),
                GuideScreen.Screenshot("privacy-crash-reports"),
                note = SiteRes.strings.site_guide_privacy_tip_1.desc(),
            ),
            GuideStep(
                SiteRes.strings.site_guide_privacy_step_2.desc(),
                GuideScreen.Screenshot("privacy-legal"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_privacy_step_3.desc(),
                note = SiteRes.strings.site_guide_privacy_tip_2.desc(),
            ),
        ),
        goodToKnow = listOf(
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
        beforeYouStart = SiteRes.strings.site_guide_personal_export_before.desc(),
        steps = listOf(
            SettingsTabScreens.tabStep,
            GuideStep(
                SiteRes.strings.site_guide_personal_export_where_settings.desc(),
                GuideScreen.Screenshot("settings-export"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_personal_export_step_1.desc(),
                GuideScreen.Screenshot("personal-export-request"),
            ),
            GuideStep(SiteRes.strings.site_guide_personal_export_step_2.desc()),
            GuideStep(SiteRes.strings.site_guide_personal_export_step_3.desc()),
            GuideStep(
                SiteRes.strings.site_guide_personal_export_step_4.desc(),
                note = SiteRes.strings.site_guide_personal_export_tip_3.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_personal_export_tip_1.desc(),
            SiteRes.strings.site_guide_personal_export_tip_2.desc(),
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
            GuideProblem(
                SiteRes.strings.site_guide_demo_problem_export.desc(),
                SiteRes.strings.site_guide_demo_problem_keep_fix.desc(),
            ),
        ),
    )

    val deleteAccount = Guide(
        slug = GuideSlugs.DELETE_ACCOUNT,
        title = SiteRes.strings.site_guide_delete_account_title.desc(),
        summary = SiteRes.strings.site_guide_delete_account_summary.desc(),
        beforeYouStart = SiteRes.strings.site_guide_delete_account_before.desc(),
        beforeYouStartGuides = listOf(GuideSlugs.PERSONAL_EXPORT, GuideSlugs.BUSINESS_EXPORT),
        steps = listOf(
            SettingsTabScreens.tabStep,
            GuideStep(
                SiteRes.strings.site_guide_delete_account_where_settings.desc(),
                GuideScreen.Screenshot("settings-delete"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_delete_account_step_1.desc(),
                GuideScreen.Screenshot("delete-account-agree"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_delete_account_step_2.desc(),
                GuideScreen.Screenshot("delete-account-submit"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_delete_account_step_3.desc(),
                note = SiteRes.strings.site_guide_delete_account_tip_1.desc(),
            ),
        ),
        goodToKnow = listOf(
            SiteRes.strings.site_guide_delete_account_tip_2.desc(),
            SiteRes.strings.site_guide_delete_account_tip_3.desc(),
        ),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_delete_account_problem_hold.desc(),
                SiteRes.strings.site_guide_delete_account_problem_hold_fix.desc(),
            ),
            GuideProblem(
                SiteRes.strings.site_guide_demo_problem_delete.desc(),
                SiteRes.strings.site_guide_demo_problem_delete_fix.desc(),
            ),
        ),
    )

    val appearance = Guide(
        slug = GuideSlugs.APPEARANCE,
        title = SiteRes.strings.site_guide_appearance_title.desc(),
        summary = SiteRes.strings.site_guide_appearance_summary.desc(),
        steps = listOf(
            SettingsTabScreens.tabStep,
            GuideStep(
                SiteRes.strings.site_guide_appearance_where_settings.desc(),
                GuideScreen.Screenshot("settings-appearance"),
            ),
            GuideStep(
                SiteRes.strings.site_guide_appearance_step_1.desc(),
                GuideScreen.Screenshot("appearance-options"),
                note = SiteRes.strings.site_guide_appearance_tip_1.desc(),
            ),
        ),
        goodToKnow = emptyList(),
        problems = listOf(
            GuideProblem(
                SiteRes.strings.site_guide_appearance_problem_system.desc(),
                SiteRes.strings.site_guide_appearance_problem_system_fix.desc(),
            ),
        ),
    )
}
