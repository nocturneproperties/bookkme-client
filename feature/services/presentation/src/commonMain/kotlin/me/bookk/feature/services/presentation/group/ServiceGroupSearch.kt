package me.bookk.feature.services.presentation.group

internal fun List<ServiceGroupItem>.matching(query: String): List<ServiceGroupItem> {
    if (query.isBlank()) return this
    return filter { it.name.contains(query, ignoreCase = true) }
}
