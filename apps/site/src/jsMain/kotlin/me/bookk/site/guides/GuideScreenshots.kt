package me.bookk.site.guides

import com.varabyte.kobweb.silk.theme.colors.ColorMode
import me.bookk.designsystem.resources.AppLanguage

object GuideScreenshots {
    fun path(
        audience: GuideAudience,
        name: String,
        language: AppLanguage,
        colorMode: ColorMode,
    ): String {
        val mode = if (colorMode.isDark) "dark" else "light"
        return "/screenshots/${audience.screenshotFolder}/${language.tag}/$mode/$name.webp"
    }
}
