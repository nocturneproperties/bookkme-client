package me.bookk.core.date

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

fun ClosedRange<LocalDate>.days(): List<LocalDate> {
    return generateSequence(start) { it.plus(1, DateTimeUnit.DAY) }
        .takeWhile { it <= endInclusive }
        .toList()
}
