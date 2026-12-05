package me.bookk.feature.appointments.presentation.screen.history

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import me.bookk.android.feature.appointments.resources.AppointmentsRes
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.feature.appointments.domain.api.entity.AppointmentHistoryFilter
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.presentation.screen.details.UIAppointmentStatus

internal class HistoryFilterLabels(
    dateLocalizer: DateLocalizer,
) {

    private val dateFormat = dateLocalizer.strict(CHIP_DATE_PATTERN, respectUserSettings = true)

    fun status(statuses: Set<AppointmentStatus>): StringDesc {
        val sorted = statuses.sorted()
        val first = sorted.firstOrNull()
            ?: return AppointmentsRes.strings.appointments_history_filter_status.desc()
        val label = UIAppointmentStatus(first).label
        if (sorted.size == 1) return label
        return AppointmentsRes.strings.appointments_history_filter_more.format(
            label,
            sorted.size - 1,
        )
    }

    fun period(period: HistoryPeriod, filter: AppointmentHistoryFilter): StringDesc {
        val from = filter.from
        val to = filter.to
        return when (period) {
            HistoryPeriod.ALL_TIME -> {
                AppointmentsRes.strings.appointments_history_filter_period.desc()
            }

            HistoryPeriod.CUSTOM if from != null && to != null -> {
                AppointmentsRes.strings.appointments_history_period_range
                    .format(dateFormat.format(from), dateFormat.format(to))
            }

            else -> {
                period.label.desc()
            }
        }
    }

    fun named(name: String?, placeholder: StringDesc): StringDesc {
        return name?.desc() ?: placeholder
    }

    private companion object {
        const val CHIP_DATE_PATTERN = "d MMM"
    }
}
