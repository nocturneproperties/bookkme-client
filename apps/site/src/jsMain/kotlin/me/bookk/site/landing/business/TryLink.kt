package me.bookk.site.landing.business

import me.bookk.feature.business.domain.api.entity.BusinessLink
import me.bookk.site.navigation.SiteNavigation

object TryLink {
    private val SEPARATORS = Regex("[\\s_]")
    private val NOT_ALLOWED = Regex("[^a-z0-9-]")

    val prefix: String = SiteNavigation.CLIENT_APP_ORIGIN.substringAfter("://") + "/"

    fun typed(input: String): String {
        return input
            .substringAfterLast('/')
            .lowercase()
            .replace(SEPARATORS, "-")
            .replace(NOT_ALLOWED, "")
            .take(BusinessLink.MAX_NAME_LENGTH)
    }

    fun url(name: String): String? {
        return "${SiteNavigation.CLIENT_APP_ORIGIN}/$name".takeIf { BusinessLink.isValidName(name) }
    }
}
