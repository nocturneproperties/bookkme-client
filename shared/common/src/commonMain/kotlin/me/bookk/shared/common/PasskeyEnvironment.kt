package me.bookk.shared.common

import me.bookk.core.config.PasskeySignals

internal fun relyingPartyOf(baseUrl: String): String {
    return apiHostOf(baseUrl)
        .split(".")
        .takeLast(2)
        .joinToString(".")
}

internal fun passkeySignalsFor(baseUrl: String): PasskeySignals {
    val apiHost = apiHostOf(baseUrl)
    return PasskeySignals(isEnabled = apiHost.isNotBlank() && apiHost == relyingPartyOf(baseUrl))
}

private fun apiHostOf(baseUrl: String): String {
    return baseUrl
        .removeSuffix("/api")
        .removePrefix("https://")
}
