package me.bookk.site.screenshots

import com.varabyte.kobweb.silk.theme.colors.ColorMode
import me.bookk.designsystem.resources.AppLanguage

object AppScreenshots {
    fun path(folder: String, name: String, language: AppLanguage, colorMode: ColorMode): String {
        val mode = if (colorMode.isDark) "dark" else "light"
        return "/screenshots/$folder/${language.tag}/$mode/$name.webp"
    }
}
