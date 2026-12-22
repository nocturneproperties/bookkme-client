package me.bookk.site.cachecontrol

object CacheControlPolicy {
    const val IMMUTABLE = "public, max-age=31536000, immutable"
    const val PAGE_FIVE_MINUTES = "public, max-age=300"
    const val NO_CACHE = "no-cache"

    private val contentNamed = Regex("""\.[0-9a-f]{8,}\.[A-Za-z0-9]+$""")

    fun header(path: String, hasVersion: Boolean, contentType: String?): String? {
        if (contentType?.startsWith(STYLESHEET) == true) return null

        return when {
            hasVersion && path.endsWith(SCRIPT) -> IMMUTABLE
            contentNamed.containsMatchIn(path.substringAfterLast('/')) -> IMMUTABLE
            contentType?.startsWith(PAGE) == true -> PAGE_FIVE_MINUTES
            path.endsWith(SCRIPT) -> NO_CACHE
            else -> null
        }
    }

    private const val SCRIPT = ".js"
    private const val STYLESHEET = "text/css"
    private const val PAGE = "text/html"
}
