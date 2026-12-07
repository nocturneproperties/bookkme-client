package me.bookk.feature.appointments.domain.impl.push

import kotlinx.datetime.LocalDate
import library.notifications.api.BUSINESS_ID_PUSH_KEY
import library.notifications.api.OpenedPushHandler
import library.notifications.api.PushTarget
import library.notifications.api.pushUuid

private const val DATE_KEY = "date"

internal class AppointmentDaySummaryPushHandler : OpenedPushHandler {

    override val types: Set<String> = setOf("appointment.employee_day_summary")

    override fun target(data: Map<String, String>): PushTarget? {
        val businessId = data.pushUuid(BUSINESS_ID_PUSH_KEY) ?: return null
        val date = data[DATE_KEY]?.let { LocalDate.Formats.ISO.parseOrNull(it) } ?: return null
        return PushTarget.AppointmentDay(businessId = businessId, date = date)
    }
}
