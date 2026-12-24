package me.bookk.feature.authorization.domain.impl

internal fun String.maskedEmail(): String {
    return "${take(1)}***${substring(indexOf('@').coerceAtLeast(0))}"
}
