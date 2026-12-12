package me.bookk.feature.analytics.presentation.screen.clients

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.date.DateStyle
import me.bookk.core.presentation.date.startOfWeek
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBucket
import me.bookk.feature.analytics.domain.api.entity.AnalyticsFigures
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsFormat
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsBar
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsHeatmap
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsHeatmapCell
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsHeatmapHour
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsHeatmapRow
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsLeadTime
import kotlin.math.ceil

internal class AnalyticsActivityRenderer(
    dateLocalizer: DateLocalizer,
) {
    private val weekdayFormat = dateLocalizer.strict(WEEKDAY_PATTERN, respectUserSettings = true)
    private val fullWeekdayFormat = dateLocalizer.forStyle(DateStyle.FULL_WEEKDAY)
    private val timeFormat = dateLocalizer.strict(TIME_PATTERN, respectUserSettings = true)

    fun heatmap(figures: AnalyticsFigures): UIAnalyticsHeatmap? {
        val counts = figures.completedByWeekdayHour
        val days = busyDays(figures.today, counts)
        if (days.isEmpty()) return null

        val hours = busyHours(counts)
        val busiest = counts.values.flatMap { it.values }.max()
        return UIAnalyticsHeatmap(
            title = AnalyticsRes.strings.analytics_heatmap_title.desc(),
            subtitle = busiestText(days, hours, counts),
            color = HEATMAP_COLOR,
            rows = days.map { heatmapRow(it, hours, counts.countsOf(it), busiest) },
            hours = hours.mapIndexed { index, hour -> hourLabel(index, hour) },
            fewer = AnalyticsRes.strings.analytics_heatmap_fewer.desc(),
            more = AnalyticsRes.strings.analytics_heatmap_more.desc(),
            legendAlphas = LEVEL_ALPHAS,
            summary = AnalyticsRes.strings.analytics_heatmap_description.desc(),
        )
    }

    fun leadTime(figures: AnalyticsFigures): UIAnalyticsLeadTime? {
        val buckets = figures.current.leadTimeDays
        val counts = leadGroups.map { group -> group to buckets.countIn(group.days) }
        val total = counts.sumOf { it.second }
        if (total == 0) return null

        val largest = counts.maxOf { it.second }
        return UIAnalyticsLeadTime(
            title = AnalyticsRes.strings.analytics_lead_time_title.desc(),
            subtitle = AnalyticsRes.strings.analytics_lead_time_subtitle.format(
                AnalyticsFormat.days(figures.current.medianLeadTimeDays),
            ),
            bars = counts.map { (group, count) -> leadBar(group, count, total, largest) },
        )
    }

    private fun busyDays(today: LocalDate, counts: Map<DayOfWeek, Map<Int, Int>>): List<LocalDate> {
        val firstDay = today.startOfWeek()
        return (0 until DAYS_IN_WEEK)
            .map { firstDay.plus(it, DateTimeUnit.DAY) }
            .dropWhile { counts.isEmptyOn(it) }
            .dropLastWhile { counts.isEmptyOn(it) }
    }

    private fun Map<DayOfWeek, Map<Int, Int>>.isEmptyOn(day: LocalDate): Boolean {
        return countsOf(day).values.none { it > 0 }
    }

    private fun Map<DayOfWeek, Map<Int, Int>>.countsOf(day: LocalDate): Map<Int, Int> {
        return this[day.dayOfWeek].orEmpty()
    }

    private fun busyHours(counts: Map<DayOfWeek, Map<Int, Int>>): List<Int> {
        val busy = counts.values.flatMap { hours -> hours.filterValues { it > 0 }.keys }
        return (busy.min()..busy.max()).toList()
    }

    private fun heatmapRow(
        day: LocalDate,
        hours: List<Int>,
        counts: Map<Int, Int>,
        busiest: Int,
    ): UIAnalyticsHeatmapRow {
        return UIAnalyticsHeatmapRow(
            id = day.dayOfWeek.name,
            label = weekdayFormat.format(day),
            cells = hours.map { hour ->
                UIAnalyticsHeatmapCell(
                    id = hour.toString(),
                    alpha = LEVEL_ALPHAS[level(counts[hour] ?: 0, busiest)],
                )
            },
        )
    }

    private fun level(count: Int, busiest: Int): Int {
        if (count <= 0) return 0

        return ceil(count.toDouble() * MAX_LEVEL / busiest).toInt().coerceIn(1, MAX_LEVEL)
    }

    private fun hourLabel(index: Int, hour: Int): UIAnalyticsHeatmapHour {
        return UIAnalyticsHeatmapHour(
            id = hour.toString(),
            label = hour.toString().takeIf { index % 2 == 0 },
        )
    }

    private fun busiestText(
        days: List<LocalDate>,
        hours: List<Int>,
        counts: Map<DayOfWeek, Map<Int, Int>>,
    ): StringDesc {
        val window = minOf(BUSIEST_HOURS, hours.size)
        val (day, start) = days
            .flatMap { day -> hours.dropLast(window - 1).map { day to it } }
            .maxBy { (day, start) ->
                (start until start + window).sumOf {
                    counts.countsOf(day)[it]
                        ?: 0
                }
            }
        return AnalyticsRes.strings.analytics_heatmap_busiest.format(
            fullWeekdayFormat.format(day),
            AnalyticsRes.strings.analytics_range.format(
                timeFormat.format(LocalTime(start, 0)),
                timeFormat.format(LocalTime((start + window) % HOURS_IN_DAY, 0)),
            ),
        )
    }

    private fun List<AnalyticsBucket>.countIn(days: IntRange): Int {
        return filter { it.start in days }.sumOf { it.count }
    }

    private fun leadBar(group: LeadGroup, count: Int, total: Int, largest: Int): UIAnalyticsBar {
        return UIAnalyticsBar(
            id = group.id,
            label = group.label.desc(),
            value = AnalyticsFormat.percent(count.toDouble() / total),
            fraction = count.toFloat() / largest,
        )
    }

    private class LeadGroup(
        val id: String,
        val label: StringResource,
        val days: IntRange,
    )

    private companion object {
        const val WEEKDAY_PATTERN = "EEE"
        const val TIME_PATTERN = "HH:mm"
        const val DAYS_IN_WEEK = 7
        const val HOURS_IN_DAY = 24
        const val BUSIEST_HOURS = 3
        const val MAX_LEVEL = 4
        val HEATMAP_COLOR = ColorToken.ChartBlue
        val LEVEL_ALPHAS = listOf(0.08f, 0.3f, 0.5f, 0.75f, 1f)
        val leadGroups = listOf(
            LeadGroup("same_day", AnalyticsRes.strings.analytics_lead_same_day, 0..0),
            LeadGroup("1_2_days", AnalyticsRes.strings.analytics_lead_1_2_days, 1..2),
            LeadGroup("3_7_days", AnalyticsRes.strings.analytics_lead_3_7_days, 3..7),
            LeadGroup("1_2_weeks", AnalyticsRes.strings.analytics_lead_1_2_weeks, 8..14),
            LeadGroup(
                "over_2_weeks",
                AnalyticsRes.strings.analytics_lead_over_2_weeks,
                15..Int.MAX_VALUE,
            ),
        )
    }
}
