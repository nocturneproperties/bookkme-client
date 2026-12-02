package me.bookk.feature.appointments.presentation.screen.history

import dev.icerock.moko.resources.StringResource
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import me.bookk.android.feature.appointments.resources.AppointmentsRes

enum class HistoryPeriod(
    val label: StringResource,
) {
    ALL_TIME(AppointmentsRes.strings.appointments_history_period_all_time),
    LAST_30_DAYS(AppointmentsRes.strings.appointments_history_period_last_30_days),
    THIS_MONTH(AppointmentsRes.strings.appointments_history_period_this_month),
    CUSTOM(AppointmentsRes.strings.appointments_history_period_custom),
    ;

    fun range(today: LocalDate): ClosedRange<LocalDate>? {
        return when (this) {
            ALL_TIME, CUSTOM -> null
            LAST_30_DAYS -> today.minus(LAST_DAYS - 1, DateTimeUnit.DAY)..today
            THIS_MONTH -> LocalDate(today.year, today.month, 1)..today
        }
    }

    private companion object {
        const val LAST_DAYS = 30
    }
}
