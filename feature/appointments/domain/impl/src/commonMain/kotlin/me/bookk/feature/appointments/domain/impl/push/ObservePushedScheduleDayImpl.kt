package me.bookk.feature.appointments.domain.impl.push

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.datetime.LocalDate
import library.notifications.api.PendingPushTarget
import library.notifications.api.PushTarget
import library.notifications.api.PushTargetConsumer
import me.bookk.feature.appointments.domain.api.ObservePushedScheduleDay
import kotlin.uuid.Uuid

internal class ObservePushedScheduleDayImpl(
    private val pendingTarget: PendingPushTarget,
) : ObservePushedScheduleDay {

    override fun invoke(businessId: Uuid): Flow<LocalDate> {
        return pendingTarget.observe(PushTargetConsumer.SCHEDULE)
            .filterIsInstance<PushTarget.AppointmentDay>()
            .filter { it.businessId == businessId }
            .map { it.date }
    }

    override fun consume(businessId: Uuid, date: LocalDate) {
        pendingTarget.consume(
            PushTarget.AppointmentDay(businessId = businessId, date = date),
            PushTargetConsumer.SCHEDULE,
        )
    }
}
