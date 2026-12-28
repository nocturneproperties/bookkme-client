package me.bookk.feature.appointments.data.remote.api

import io.ktor.resources.Resource
import kotlinx.datetime.LocalDate
import me.bookk.feature.appointments.data.remote.model.AppointmentRequestStatusRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentStatusRemote
import me.bookk.feature.appointments.data.remote.model.BookingPeriodRemote
import me.bookk.feature.appointments.data.remote.model.HistoryOrderRemote
import kotlin.uuid.Uuid

object AppointmentRouting {
    @Resource("api")
    class Api {
        @Resource("/appointments")
        class Appointment(
            val parent: Api = Api(),
        ) {

            @Resource("/flags")
            class Flags(
                val parent: Appointment = Appointment(),
            )

            @Resource("/upcoming")
            class Upcoming(
                val parent: Appointment = Appointment(),
            )

            @Resource("/mine")
            class Mine(
                val parent: Appointment = Appointment(),
                val limit: Int? = null,
                val cursor: String? = null,
                val period: BookingPeriodRemote? = null,
                val status: List<AppointmentStatusRemote> = emptyList(),
            )

            @Resource("/request/mine")
            class RequestMine(
                val parent: Appointment = Appointment(),
                val limit: Int? = null,
                val cursor: String? = null,
                val period: BookingPeriodRemote? = null,
                val status: List<AppointmentRequestStatusRemote> = emptyList(),
            )

            @Resource("/businesses")
            class SavedBusinesses(
                val parent: Appointment = Appointment(),
            ) {
                @Resource("/{businessId}")
                class Id(
                    val parent: SavedBusinesses = SavedBusinesses(),
                    val businessId: Uuid,
                )
            }

            @Resource("/slots")
            class Slots(
                val parent: Appointment = Appointment(),
            )

            @Resource("/booking-info/{businessId}")
            class BookingInfo(
                val parent: Appointment = Appointment(),
                val businessId: Uuid,
            )

            @Resource("/instant")
            class Instant(
                val parent: Appointment = Appointment(),
            )

            @Resource("/settings/{businessId}")
            class Settings(
                val parent: Appointment = Appointment(),
                val businessId: Uuid,
            )

            @Resource("/list/{businessId}")
            class ForDate(
                val parent: Appointment = Appointment(),
                val businessId: Uuid,
                val date: LocalDate,
                val employeeId: Uuid? = null,
            )

            @Resource("/history/{businessId}")
            class History(
                val parent: Appointment = Appointment(),
                val businessId: Uuid,
                val limit: Int? = null,
                val cursor: String? = null,
                val query: String? = null,
                val clientId: Uuid? = null,
                val employeeId: Uuid? = null,
                val status: List<AppointmentStatusRemote> = emptyList(),
                val from: LocalDate? = null,
                val to: LocalDate? = null,
                val reference: Int? = null,
            )

            @Resource("/request/history/{businessId}")
            class RequestHistory(
                val parent: Appointment = Appointment(),
                val businessId: Uuid,
                val limit: Int? = null,
                val cursor: String? = null,
                val employeeId: Uuid? = null,
                val status: List<AppointmentRequestStatusRemote> = emptyList(),
                val order: HistoryOrderRemote? = null,
            )

            @Resource("/request")
            class Request(
                val parent: Appointment = Appointment(),
            )

            @Resource("/request/{id}")
            class RequestId(
                val parent: Appointment = Appointment(),
                val id: Uuid,
            )

            @Resource("/request/{id}/decline")
            class RequestDecline(
                val parent: Appointment = Appointment(),
                val id: Uuid,
            )

            @Resource("/request/{id}/withdraw")
            class RequestWithdraw(
                val parent: Appointment = Appointment(),
                val id: Uuid,
            )

            @Resource("/{id}/complete")
            class Complete(
                val parent: Appointment = Appointment(),
                val id: Uuid,
            )

            @Resource("/{id}/no-show")
            class NoShow(
                val parent: Appointment = Appointment(),
                val id: Uuid,
            )

            @Resource("/{id}/cancel")
            class Cancel(
                val parent: Appointment = Appointment(),
                val id: Uuid,
            )

            @Resource("/{id}")
            class Id(
                val parent: Appointment = Appointment(),
                val id: Uuid,
            )
        }
    }
}
