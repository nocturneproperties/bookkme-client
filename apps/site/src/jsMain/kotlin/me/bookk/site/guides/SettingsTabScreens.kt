package me.bookk.site.guides

import dev.icerock.moko.resources.desc.desc
import me.bookk.site.resources.SiteRes

object SettingsTabScreens {
    val tabStep = GuideStep(
        SiteRes.strings.site_guides_where_settings_tab.desc(),
        GuideScreen.Screenshot(AppTab.SETTINGS),
    )
}
