package me.bookk.feature.analytics.domain.api.entity

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.Month as CalendarMonth

sealed interface AnalyticsPeriod {
    val start: LocalDate
    val end: LocalDate

    fun previous(): AnalyticsPeriod
    fun next(): AnalyticsPeriod

    data class Week(
        override val start: LocalDate,
    ) : AnalyticsPeriod {
        override val end: LocalDate
            get() {
                return start.plus(DAYS_IN_WEEK - 1, DateTimeUnit.DAY)
            }

        override fun previous(): Week {
            return Week(start.minus(DAYS_IN_WEEK, DateTimeUnit.DAY))
        }

        override fun next(): Week {
            return Week(start.plus(DAYS_IN_WEEK, DateTimeUnit.DAY))
        }
    }

    data class Month(
        val year: Int,
        val month: CalendarMonth,
    ) : AnalyticsPeriod {
        override val start: LocalDate
            get() {
                return LocalDate(year, month, 1)
            }

        override val end: LocalDate
            get() {
                return start.plus(1, DateTimeUnit.MONTH).minus(1, DateTimeUnit.DAY)
            }

        override fun previous(): Month {
            return of(start.minus(1, DateTimeUnit.MONTH))
        }

        override fun next(): Month {
            return of(start.plus(1, DateTimeUnit.MONTH))
        }

        companion object {
            fun of(date: LocalDate): Month {
                return Month(date.year, date.month)
            }
        }
    }

    data class Custom(
        override val start: LocalDate,
        override val end: LocalDate,
    ) : AnalyticsPeriod {

        init {
            require(start <= end) { "Custom period ends on $end, before its start $start" }
        }

        val days: Int
            get() {
                return start.daysUntil(end) + 1
            }

        override fun previous(): Custom {
            val previousEnd = start.minus(1, DateTimeUnit.DAY)
            return Custom(previousEnd.minus(days - 1, DateTimeUnit.DAY), previousEnd)
        }

        override fun next(): Custom {
            val nextStart = end.plus(1, DateTimeUnit.DAY)
            return Custom(nextStart, nextStart.plus(days - 1, DateTimeUnit.DAY))
        }
    }

    private companion object {
        const val DAYS_IN_WEEK = 7
    }
}
