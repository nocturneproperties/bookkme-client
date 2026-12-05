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
}

object BusinessTabScreens {
    private val teamRows = listOf(BusinessRow.EMPLOYEES, BusinessRow.CLIENTS, BusinessRow.SERVICES)

    fun businessSection(tapped: BusinessRow, instruction: StringDesc): GuideScreen {
        return GuideScreen(
            title = SiteRes.strings.site_guides_screen_business.desc(),
            section = ScreenSection(
                title = SiteRes.strings.site_guides_section_business.desc(),
                rows = teamRows.map { ScreenRow(it.icon, it.text.desc(), isTapped = it == tapped) },
            ),
            instruction = instruction,
        )
    }
}
