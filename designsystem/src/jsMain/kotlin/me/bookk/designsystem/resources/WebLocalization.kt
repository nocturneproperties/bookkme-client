package me.bookk.designsystem.resources

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.provider.JsStringProvider
import kotlinx.browser.document
import kotlinx.browser.localStorage
import kotlinx.browser.window

object WebLocalization {
    private const val LANGUAGE_KEY = "bookkme:language"

    var language: AppLanguage by mutableStateOf(AppLanguage.DEFAULT)
        private set

    private var provider: JsStringProvider? = null

    private var selected: AppLanguage? = null

    fun show(language: AppLanguage) {
        StringDesc.localeType = StringDesc.LocaleType.Custom(language.tag)
        document.documentElement?.setAttribute("lang", language.tag)
        this.language = language
    }

    fun select(language: AppLanguage) {
        selected = language
        runCatching { localStorage.setItem(LANGUAGE_KEY, language.tag) }
    }

    fun preferredLanguage(supported: List<AppLanguage>): AppLanguage {
        val saved = selected?.tag ?: runCatching { localStorage.getItem(LANGUAGE_KEY) }.getOrNull()
        return AppLanguage.resolve(saved, window.navigator.languages.toList(), supported)
    }

    fun localize(path: String): String {
        return language.localize(path)
    }

    fun use(strings: WebStrings) {
        provider = strings.provider()
    }

    internal fun resolve(desc: StringDesc): String {
        return provider?.let(desc::toLocalizedString).orEmpty()
    }
}
