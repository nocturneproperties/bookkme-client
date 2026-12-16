package me.bookk.shared.common

internal fun relyingPartyOf(baseUrl: String): String {
    return baseUrl
        .removeSuffix("/api")
        .removePrefix("https://")
        .split(".")
        .takeLast(2)
        .joinToString(".")
}
