package me.bookk.feature.analytics.presentation.screen.period

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.datetime.LocalDate
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod

internal class AnalyticsPeriodLabels(
    private val dateLocalizer: DateLocalizer,
) {
    private val monthFormat = dateLocalizer.strict(MONTH_PATTERN, respectUserSettings = true)

    fun title(period: AnalyticsPeriod, today: LocalDate): StringDesc {
        return when (period) {
            is AnalyticsPeriod.Week -> range(period, withYear = !period.isWithin(today.year)).desc()
            is AnalyticsPeriod.Month -> monthFormat.format(period.start).desc()
            is AnalyticsPeriod.Custom -> range(period, withYear = true).desc()
        }
    }

    fun kind(period: AnalyticsPeriod): StringDesc {
        return when (period) {
            is AnalyticsPeriod.Week -> AnalyticsRes.strings.analytics_period_week.desc()
            is AnalyticsPeriod.Month -> AnalyticsRes.strings.analytics_period_month.desc()
            is AnalyticsPeriod.Custom -> AnalyticsRes.strings.analytics_period_custom.desc()
        }
    }

    fun comparedWith(period: AnalyticsPeriod): StringDesc {
        return when (period) {
            is AnalyticsPeriod.Week -> AnalyticsRes.strings.analytics_period_compared_week.desc()
            is AnalyticsPeriod.Month -> AnalyticsRes.strings.analytics_period_compared_month.desc()
            is AnalyticsPeriod.Custom -> comparedWithRange(period.previous())
        }
    }

    private fun comparedWithRange(previous: AnalyticsPeriod): StringDesc {
        val range = range(previous, withYear = true)
        return AnalyticsRes.strings.analytics_period_compared_custom.format(range)
    }

    private fun range(period: AnalyticsPeriod, withYear: Boolean): String {
        return dateLocalizer.formatRange(period.start, period.end, withYear)
    }

    private fun AnalyticsPeriod.isWithin(year: Int): Boolean {
        return start.year == year && end.year == year
    }

    private companion object {
        const val MONTH_PATTERN = "LLLL yyyy"
    }
}
