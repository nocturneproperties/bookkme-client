package me.bookk.feature.analytics.domain.api.entity

internal fun share(part: Int, whole: Int): Double? {
    return if (whole > 0) part.toDouble() / whole else null
}
