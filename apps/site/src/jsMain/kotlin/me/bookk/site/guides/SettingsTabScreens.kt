package me.bookk.site.guides

import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.site.resources.SiteRes

enum class AccountRow(
    val icon: ImageResource,
    val text: StringResource,
) {
    NOTIFICATIONS(
        DesignSystem.images.material_notifications,
        SiteRes.strings.site_guides_row_notifications,
    ),
    CHANGE_EMAIL(DesignSystem.images.material_email, SiteRes.strings.site_guides_row_change_email),
    PASSKEY(DesignSystem.images.material_key, SiteRes.strings.site_guides_row_passkey),
    PRIVACY(DesignSystem.images.material_shield, SiteRes.strings.site_guides_row_privacy),
    EXPORT_MY_DATA(
        DesignSystem.images.material_download,
        SiteRes.strings.site_guides_row_export_my_data,
    ),
    LOG_OUT(DesignSystem.images.material_logout, SiteRes.strings.site_guides_row_log_out),
    DELETE_ACCOUNT(
        DesignSystem.images.material_delete,
        SiteRes.strings.site_guides_row_delete_account,
    ),
    ;

    fun neighbourhood(): List<AccountRow> {
        return entries.neighbourhoodOf(ordinal)
    }
}

object SettingsTabScreens {
    val tabStep = TabStep(AppTab.SETTINGS, SiteRes.strings.site_guides_where_settings_tab.desc())

    fun accountSection(tapped: AccountRow, instruction: StringDesc): GuideScreen {
        return GuideScreen(
            title = SiteRes.strings.site_guides_screen_settings.desc(),
            section = ScreenSection(
                title = SiteRes.strings.site_guides_section_account.desc(),
                rows = tapped.neighbourhood().map {
                    ScreenRow(
                        it.icon,
                        it.text.desc(),
                        isTapped =
                        it == tapped,
                    )
                },
            ),
            instruction = instruction,
        )
    }
}
