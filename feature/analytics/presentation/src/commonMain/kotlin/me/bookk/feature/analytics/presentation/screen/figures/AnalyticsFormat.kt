package me.bookk.feature.analytics.presentation.screen.figures

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import library.money.api.Money
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.designsystem.resources.color.ColorToken
import kotlin.math.abs
import kotlin.math.roundToInt

internal object AnalyticsFormat {
    private const val MAX_LEAD_DAYS = 60
    private const val MINUTES_IN_HOUR = 60
    private const val PERCENT = 100
    private const val DECIMAL_STEPS = 10

    val missing: StringDesc = AnalyticsRes.strings.analytics_value_missing.desc()

    fun percent(fraction: Double): StringDesc {
        return AnalyticsRes.strings.analytics_percent.format(fraction.toPercent())
    }

    fun wholePercent(percent: Int): StringDesc {
        return AnalyticsRes.strings.analytics_percent.format(percent)
    }

    fun percentOrMissing(fraction: Double?): StringDesc {
        return fraction?.let { percent(it) } ?: missing
    }

    fun money(money: Money): StringDesc {
        return money.toString().desc()
    }

    fun hours(minutes: Int): StringDesc {
        return AnalyticsRes.strings.analytics_hours.format(minutes / MINUTES_IN_HOUR)
    }

    fun days(days: Int?): StringDesc {
        return when {
            days == null -> missing
            days > MAX_LEAD_DAYS -> AnalyticsRes.strings.analytics_days_over.format(MAX_LEAD_DAYS)
            else -> AnalyticsRes.strings.analytics_days.format(days)
        }
    }

    fun countChange(current: Int, previous: Int, lowerIsBetter: Boolean): UIAnalyticsChange? {
        return ratioChange(current.toDouble(), previous.toDouble(), lowerIsBetter)
    }

    fun decimal(value: Double): StringDesc {
        val tenths = (value * DECIMAL_STEPS).roundToInt()
        return AnalyticsRes.strings.analytics_decimal.format(
            tenths / DECIMAL_STEPS,
            tenths % DECIMAL_STEPS,
        )
    }

    fun moneyRatioChange(current: Money, previous: Money): UIAnalyticsChange? {
        return ratioChange(
            current.value.toDouble(),
            previous.value.toDouble(),
            lowerIsBetter = false,
        )
    }

    fun moneyChange(current: Money?, previous: Money?): UIAnalyticsChange? {
        if (current == null || previous == null) return null
        val difference = current.value - previous.value
        val text = money(Money(abs(difference), current.currencyType))
        return change(difference.toDouble(), text, lowerIsBetter = false)
    }

    fun pointsChange(
        current: Double?,
        previous: Double?,
        lowerIsBetter: Boolean,
    ): UIAnalyticsChange? {
        if (current == null || previous == null) return null
        val points = ((current - previous) * PERCENT).roundToInt()
        val text = AnalyticsRes.strings.analytics_points.format(abs(points))
        return change(points.toDouble(), text, lowerIsBetter)
    }

    fun comparison(current: Money, previous: Money): StringDesc? {
        val ratio = ratio(current.value.toDouble(), previous.value.toDouble()) ?: return null
        return when {
            ratio == 0.0 -> AnalyticsRes.strings.analytics_same_as_before.desc()
            ratio > 0 -> AnalyticsRes.strings.analytics_more_than_before.format(percent(ratio))
            else -> AnalyticsRes.strings.analytics_less_than_before.format(percent(-ratio))
        }
    }

    private fun ratioChange(
        current: Double,
        previous: Double,
        lowerIsBetter: Boolean,
    ): UIAnalyticsChange? {
        val ratio = ratio(current, previous) ?: return null
        return change(ratio, percent(abs(ratio)), lowerIsBetter)
    }

    private fun ratio(current: Double, previous: Double): Double? {
        if (previous <= 0) return null
        val ratio = (current - previous) / previous
        return if (abs(ratio).toPercent() == 0) 0.0 else ratio
    }

    private fun change(
        difference: Double,
        amount: StringDesc,
        lowerIsBetter: Boolean,
    ): UIAnalyticsChange {
        if (difference == 0.0) {
            return UIAnalyticsChange(
                AnalyticsRes.strings.analytics_change_none.desc(),
                ColorToken.SecondaryText,
            )
        }
        val isUp = difference > 0
        val isBetter = isUp != lowerIsBetter
        val text = if (isUp) {
            AnalyticsRes.strings.analytics_change_up.format(amount)
        } else {
            AnalyticsRes.strings.analytics_change_down.format(amount)
        }
        return UIAnalyticsChange(text, if (isBetter) ColorToken.Success else ColorToken.Error)
    }

    private fun Double.toPercent(): Int {
        return (this * PERCENT).roundToInt()
    }
}
