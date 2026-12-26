package me.bookk.designsystem.resources

enum class AppLanguage(
    val tag: String,
    val autonym: String,
    val abbreviation: String,
    val locale: String,
) {
    EN("en", "English", "EN", "en_US"),
    UK("uk", "Українська", "UA", "uk_UA"),
    PL("pl", "Polski", "PL", "pl_PL"),
    RU("ru", "Русский", "RU", "ru_RU"),
    ;

    private val pathPrefix: String
        get() = if (this != DEFAULT && this in siteLanguages) "/$tag" else ""

    fun localize(path: String): String {
        if (!path.startsWith("/")) return path
        val routeEnd = path.indexOfAny(charArrayOf('?', '#')).takeIf { it >= 0 } ?: path.length
        return prefixed(unprefixed(path.substring(0, routeEnd))) + path.substring(routeEnd)
    }

    private fun prefixed(route: String): String {
        if (route == "/" && pathPrefix.isNotEmpty()) return pathPrefix
        return pathPrefix + route
    }

    companion object {
        val DEFAULT = EN
        val siteLanguages = listOf(EN, UK, PL)

        fun resolve(
            saved: String?,
            preferred: List<String>,
            supported: List<AppLanguage>,
        ): AppLanguage {
            return (listOfNotNull(saved) + preferred)
                .firstNotNullOfOrNull { supported.withTag(it) }
                ?: DEFAULT
        }

        fun fromPath(path: String): AppLanguage? {
            val segment = path
                .removePrefix("/")
                .substringBefore('/')
                .substringBefore('?')
                .substringBefore('#')
            return siteLanguages.firstOrNull { it != DEFAULT && it.tag == segment }
        }

        private fun unprefixed(route: String): String {
            val language = fromPath(route) ?: return route
            return route.removePrefix(language.pathPrefix).ifEmpty { "/" }
        }

        private fun List<AppLanguage>.withTag(tag: String): AppLanguage? {
            val primary = tag.substringBefore('-').lowercase()
            return firstOrNull { it.tag == primary }
        }
    }
}
