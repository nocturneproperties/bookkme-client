package me.bookk.site.guides

private const val NEIGHBOURHOOD_SIZE = 3

internal fun <T> List<T>.neighbourhoodOf(index: Int): List<T> {
    val first = if (index < NEIGHBOURHOOD_SIZE) 0 else index - 1
    val start = first.coerceAtMost(size - NEIGHBOURHOOD_SIZE)
    return subList(start, start + NEIGHBOURHOOD_SIZE)
}
