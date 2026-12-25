package me.bookk.site.cachecontrol

object CacheControlPolicy {
    const val IMMUTABLE = "public, max-age=31536000, immutable"
    const val PAGE_FIVE_MINUTES = "public, max-age=300"
    const val NO_CACHE = "no-cache"

    private val SUCCESS = 200..299
    private val contentNamed = Regex("""\.[0-9a-f]{8,}\.[A-Za-z0-9]+$""")

    fun header(path: String, status: Int, hasVersion: Boolean, contentType: String?): String? {
        if (!isCacheable(status)) return null
        if (contentType?.startsWith(STYLESHEET) == true) return null

        return when {
            contentType?.startsWith(PAGE) == true -> PAGE_FIVE_MINUTES
            hasVersion -> IMMUTABLE
            contentNamed.containsMatchIn(path.substringAfterLast('/')) -> IMMUTABLE
            path.endsWith(SCRIPT) -> NO_CACHE
            else -> null
        }
    }

    private fun isCacheable(status: Int): Boolean {
        return status in SUCCESS || status == NOT_MODIFIED
    }

    private const val NOT_MODIFIED = 304
    private const val SCRIPT = ".js"
    private const val STYLESHEET = "text/css"
    private const val PAGE = "text/html"
}
