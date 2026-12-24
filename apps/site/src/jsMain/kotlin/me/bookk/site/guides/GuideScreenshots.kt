package me.bookk.site.guides

import com.varabyte.kobweb.silk.theme.colors.ColorMode
import me.bookk.designsystem.resources.AppLanguage
import me.bookk.site.screenshots.AppScreenshots

object GuideScreenshots {
    fun path(
        audience: GuideAudience,
        name: String,
        language: AppLanguage,
        colorMode: ColorMode,
    ): String {
        return AppScreenshots.path(audience.screenshotFolder, name, language, colorMode)
    }
}
