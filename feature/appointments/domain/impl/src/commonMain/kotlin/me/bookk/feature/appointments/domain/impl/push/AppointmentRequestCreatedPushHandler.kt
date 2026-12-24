package me.bookk.feature.appointments.domain.impl.push

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import library.notifications.api.BUSINESS_ID_PUSH_KEY
import library.notifications.api.DataPushHandler
import library.notifications.api.OpenedPushHandler
import library.notifications.api.PushTarget
import library.notifications.api.pushUuid
import me.bookk.feature.appointments.domain.api.GetAssignedAppointmentRequests
import kotlin.time.Duration.Companion.seconds
import kotlin.uuid.Uuid

private val RELOAD_DEBOUNCE = 1.seconds

internal class AppointmentRequestCreatedPushHandler(
    private val getAssignedAppointmentRequests: GetAssignedAppointmentRequests,
    private val applicationScope: CoroutineScope,
) : DataPushHandler,
    OpenedPushHandler {

    override val type: String = "appointment.request_created"

    override val types: Set<String> = setOf(type)

    private val reloads = mutableMapOf<Uuid, Job>()

    override fun handle(data: Map<String, String>) {
        data.pushUuid(BUSINESS_ID_PUSH_KEY)?.let { reloadRequests(it) }
    }

    override fun target(data: Map<String, String>): PushTarget? {
        return data.pushUuid(BUSINESS_ID_PUSH_KEY)?.let { PushTarget.AppointmentRequests(it) }
    }

    private fun reloadRequests(businessId: Uuid) {
        reloads[businessId]?.cancel()
        reloads[businessId] = applicationScope.launch {
            delay(RELOAD_DEBOUNCE)
            getAssignedAppointmentRequests.refresh(businessId)
        }
    }
}
