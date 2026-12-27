package me.bookk.feature.booking.presentation.screen.details

private val HandlePattern = Regex("[A-Za-z0-9._]+")

internal fun phoneNumberOf(value: String): String? {
    val digits = digitsOf(value) ?: return null
    return if (value.trimStart().startsWith("+")) "+$digits" else digits
}

internal fun instagramLinkOf(value: String): String? {
    return handleOf(value)?.let { "https://instagram.com/$it" }
}

internal fun telegramLinkOf(value: String): String? {
    if (value.none { it.isLetter() }) {
        return internationalDigitsOf(value)?.let { "https://t.me/+$it" }
    }
    return handleOf(value)?.let { "https://t.me/$it" }
}

internal fun viberLinkOf(value: String): String? {
    return internationalDigitsOf(value)?.let { "viber://chat?number=%2B$it" }
}

internal fun whatsAppLinkOf(value: String): String? {
    return internationalDigitsOf(value)?.let { "https://wa.me/$it" }
}

private fun handleOf(value: String): String? {
    return value.trim()
        .substringBefore('?')
        .trimEnd('/')
        .substringAfterLast('/')
        .removePrefix("@")
        .takeIf { HandlePattern.matches(it) }
}

private fun internationalDigitsOf(value: String): String? {
    return digitsOf(value)
        ?.removePrefix("00")
        ?.takeIf { it.isNotEmpty() && !it.startsWith("0") }
}

private fun digitsOf(value: String): String? {
    return value.filter { it in '0'..'9' }.takeIf { it.isNotEmpty() }
}
