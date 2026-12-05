package me.bookk.site.guides

import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.site.resources.SiteRes

enum class BusinessRow(
    val icon: ImageResource,
    val text: StringResource,
) {
    EMPLOYEES(DesignSystem.images.material_badge, SiteRes.strings.site_guides_row_employees),
    CLIENTS(DesignSystem.images.material_people, SiteRes.strings.site_guides_row_clients),
    SERVICES(DesignSystem.images.material_category, SiteRes.strings.site_guides_row_services),
    ANALYTICS(DesignSystem.images.material_analytics, SiteRes.strings.site_guides_row_analytics),
    BUSINESS_LINK(DesignSystem.images.material_link, SiteRes.strings.site_guides_row_business_link),
    SETTINGS(DesignSystem.images.material_settings, SiteRes.strings.site_guides_row_settings),
    PLUGINS(DesignSystem.images.material_extension, SiteRes.strings.site_guides_row_plugins),
    DATA_EXPORT(DesignSystem.images.material_download, SiteRes.strings.site_guides_row_data_export),
    ;

    fun neighbourhood(): List<BusinessRow> {
        return entries.neighbourhoodOf(ordinal)
    }
}

enum class BusinessMenuRow(
    val icon: ImageResource,
    val text: StringResource,
) {
    CREATE(DesignSystem.images.material_add, SiteRes.strings.site_guides_row_create_business),
    JOIN(SiteRes.images.material_person_add, SiteRes.strings.site_guides_row_join_business),
}

object BusinessTabScreens {
    fun businessSection(tapped: BusinessRow, instruction: StringDesc): GuideScreen {
        return GuideScreen(
            title = SiteRes.strings.site_guides_screen_business.desc(),
            section = ScreenSection(
                title = SiteRes.strings.site_guides_section_business.desc(),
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

    fun businessMenu(tapped: BusinessMenuRow, instruction: StringDesc): GuideScreen {
        return GuideScreen(
            title = SiteRes.strings.site_guides_screen_business.desc(),
            endControls = listOf(
                ScreenControl.Icon(SiteRes.images.material_business, isTapped = true),
            ),
            section = ScreenSection(
                title = null,
                rows = BusinessMenuRow.entries.map {
                    ScreenRow(
                        it.icon,
                        it.text.desc(),
                        isTapped = it == tapped,
                    )
                },
            ),
            instruction = instruction,
        )
    }
}
