package me.bookk.feature.appointments.data.mapping

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import library.money.api.Money
import me.bookk.core.domain.entity.BookingReference
import me.bookk.database.entity.AppointmentAdjustmentServiceEntity
import me.bookk.database.entity.AppointmentEntity
import me.bookk.database.entity.AppointmentRequestEntity
import me.bookk.database.entity.AppointmentRequestServiceSnapshotEntity
import me.bookk.database.entity.AppointmentServiceSnapshotEntity
import me.bookk.database.entity.AppointmentSettingsClientReminderEntity
import me.bookk.database.entity.AppointmentSettingsDayOffEntity
import me.bookk.database.entity.AppointmentSettingsDayScheduleEntity
import me.bookk.database.entity.AppointmentSettingsEntity
import me.bookk.database.entity.AppointmentSettingsWorkHourEntity
import me.bookk.database.relation.AppointmentLocal
import me.bookk.database.relation.AppointmentRequestLocal
import me.bookk.database.relation.AppointmentSettingsLocal
import me.bookk.feature.appointments.data.remote.model.AppointmentCancellationRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentRequestDraftRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentRequestUpdateRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentSettingsUpdateRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentStatusRemote
import me.bookk.feature.appointments.data.remote.model.AppointmentUpdateRemote
import me.bookk.feature.appointments.data.remote.model.ClientRemindersRemote
import me.bookk.feature.appointments.data.remote.model.ClientSnapshotRemote
import me.bookk.feature.appointments.data.remote.model.CompleteAppointmentRequestRemote
import me.bookk.feature.appointments.data.remote.model.EmployeeSnapshotRemote
import me.bookk.feature.appointments.data.remote.model.InstantAppointmentDraftRemote
import me.bookk.feature.appointments.data.remote.model.PriceAdjustmentDraftRemote
import me.bookk.feature.appointments.data.remote.model.ReminderOffsetRemote
import me.bookk.feature.appointments.data.remote.model.RequestedServiceRemote
import me.bookk.feature.appointments.data.remote.model.ServiceSnapshotRemote
import me.bookk.feature.appointments.domain.api.entity.Appointment
import me.bookk.feature.appointments.domain.api.entity.AppointmentCancellation
import me.bookk.feature.appointments.domain.api.entity.AppointmentCompletedBy
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequest
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequestDraft
import me.bookk.feature.appointments.domain.api.entity.AppointmentRequestStatus
import me.bookk.feature.appointments.domain.api.entity.AppointmentSettings
import me.bookk.feature.appointments.domain.api.entity.AppointmentStatus
import me.bookk.feature.appointments.domain.api.entity.ClientSnapshot
import me.bookk.feature.appointments.domain.api.entity.EmployeeSnapshot
import me.bookk.feature.appointments.domain.api.entity.InstantAppointmentDraft
import me.bookk.feature.appointments.domain.api.entity.PriceAdjustment
import me.bookk.feature.appointments.domain.api.entity.PriceAdjustmentDraft
import me.bookk.feature.appointments.domain.api.entity.ReminderOffset
import me.bookk.feature.appointments.domain.api.entity.ServiceSnapshot
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.DayOffRange
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import kotlin.uuid.Uuid

internal fun AppointmentRequestDraft.toRemote(): AppointmentRequestDraftRemote {
    return AppointmentRequestDraftRemote(
        businessId = businessId,
        employeeId = employeeId,
        services = services.map {
            RequestedServiceRemote(serviceId = it.serviceId, count = it.count)
        },
        date = date,
        note = note,
        offerToken = offerToken,
    )
}

internal fun Appointment.toRemote(): AppointmentRemote {
    return AppointmentRemote(
        id = id,
        initiatorUserId = userId,
        businessId = businessId,
        employee = employee.toRemote(),
        client = client.toRemote(),
        services = services.map { it.toRemote() },
        status = status.toRemote(),
        date = date.toInstant(TimeZone.currentSystemDefault()),
        note = note,
        cancellationReason = cancellationReason,
        clientNote = clientNote,
        businessName = businessName,
    )
}

internal fun Appointment.toUpdateRemote(): AppointmentUpdateRemote {
    return AppointmentUpdateRemote(
        id = id,
        date = date.toInstant(TimeZone.currentSystemDefault()),
        note = note,
        employeeId = employee.id,
        services = services.map { it.id }.toRequestedServices(),
    )
}

internal fun AppointmentRequest.toUpdateRemote(): AppointmentRequestUpdateRemote {
    return AppointmentRequestUpdateRemote(
        id = id,
        date = date,
        employeeId = employee.id,
        services = services.map { it.id }.toRequestedServices(),
    )
}

internal fun PriceAdjustmentDraft?.toCompleteRequestRemote(): CompleteAppointmentRequestRemote {
    return CompleteAppointmentRequestRemote(
        priceAdjustment = this?.let {
            PriceAdjustmentDraftRemote(
                price = it.price,
                reason = it.reason,
                additionalServices = it.additionalServiceIds.toRequestedServices(),
            )
        },
    )
}

private fun List<Uuid>.toRequestedServices(): List<RequestedServiceRemote> {
    return groupingBy { it }.eachCount().map { (id, count) ->
        RequestedServiceRemote(serviceId = id, count = count)
    }
}

internal fun AppointmentCancellation.toRemote() = AppointmentCancellationRemote(
    id = id,
    reason = reason,
)

private fun EmployeeSnapshot.toRemote() = EmployeeSnapshotRemote(
    id = id,
    userId = userId,
    fullName = fullName,
)

private fun ClientSnapshot.toRemote(): ClientSnapshotRemote {
    return ClientSnapshotRemote(
        id = id,
        fullName = fullName,
        phone = phone,
        email = email,
        userId = userId,
    )
}

private fun ServiceSnapshot.toRemote() = ServiceSnapshotRemote(
    id = id,
    name = name,
    groupId = groupId,
    groupName = groupName,
    price = price,
    duration = duration,
)

internal fun AppointmentStatus.toRemote(): AppointmentStatusRemote {
    return when (this) {
        AppointmentStatus.SCHEDULED -> AppointmentStatusRemote.SCHEDULED
        AppointmentStatus.COMPLETED -> AppointmentStatusRemote.COMPLETED
        AppointmentStatus.CANCELLED -> AppointmentStatusRemote.CANCELLED
        AppointmentStatus.NO_SHOW -> AppointmentStatusRemote.NO_SHOW
        AppointmentStatus.UNRESOLVED -> AppointmentStatusRemote.UNRESOLVED
    }
}

internal fun Appointment.toEntity(): AppointmentEntity {
    return AppointmentEntity(
        id = id,
        userId = userId,
        businessId = businessId,
        employeeId = employee.id,
        employeeUserId = employee.userId,
        employeeFullName = employee.fullName,
        date = date.toInstant(TimeZone.currentSystemDefault()),
        status = status.name,
        note = note,
        cancellationReason = cancellationReason,
        clientId = client.id,
        clientFullName = client.fullName,
        clientPhone = client.phone,
        clientUserId = client.userId,
        clientEmail = client.email,
        completedBy = completedBy?.name,
        adjustedPriceCurrency = priceAdjustment?.price?.currencyType?.code,
        adjustedPriceValue = priceAdjustment?.price?.value,
        priceAdjustmentReason = priceAdjustment?.reason,
        clientNote = clientNote,
        businessName = businessName,
        reference = reference?.value,
    )
}

internal fun Appointment.toServiceEntities(): List<AppointmentServiceSnapshotEntity> {
    return services.groupBy { it.id }.values.map { bookings ->
        val service = bookings.first()
        AppointmentServiceSnapshotEntity(
            appointmentId = id,
            id = service.id,
            name = service.name,
            groupId = service.groupId,
            groupName = service.groupName,
            priceCurrency = service.price.currencyType.code,
            priceValue = service.price.value,
            duration = service.duration,
            count = bookings.size,
        )
    }
}

internal fun Appointment.toAdjustmentServiceEntities(): List<AppointmentAdjustmentServiceEntity> {
    return priceAdjustment?.additionalServices.orEmpty().mapIndexed { position, service ->
        AppointmentAdjustmentServiceEntity(
            appointmentId = id,
            position = position,
            id = service.id,
            name = service.name,
            groupId = service.groupId,
            groupName = service.groupName,
            priceCurrency = service.price.currencyType.code,
            priceValue = service.price.value,
            duration = service.duration,
        )
    }
}

private fun AppointmentLocal.priceAdjustment(): PriceAdjustment? {
    val currency = entity.adjustedPriceCurrency ?: return null
    val value = entity.adjustedPriceValue ?: return null
    return PriceAdjustment(
        additionalServices = adjustmentServices.sortedBy { it.position }.map { service ->
            ServiceSnapshot(
                id = service.id,
                name = service.name,
                groupId = service.groupId,
                groupName = service.groupName,
                price = Money(
                    service.priceValue,
                    Money.SupportedCurrency.fromCode(service.priceCurrency),
                ),
                duration = service.duration,
            )
        },
        price = Money(value, Money.SupportedCurrency.fromCode(currency)),
        reason = entity.priceAdjustmentReason,
    )
}

internal fun AppointmentLocal.toDomain(): Appointment {
    return Appointment(
        id = entity.id,
        userId = entity.userId,
        businessId = entity.businessId,
        employee = EmployeeSnapshot(
            id = entity.employeeId,
            userId = entity.employeeUserId,
            fullName = entity.employeeFullName,
        ),
        date = entity.date.toLocalDateTime(TimeZone.currentSystemDefault()),
        client = ClientSnapshot(
            id = entity.clientId,
            fullName = entity.clientFullName,
            phone = entity.clientPhone,
            userId = entity.clientUserId,
            email = entity.clientEmail,
        ),
        services = services.flatMap { service ->
            val snapshot = ServiceSnapshot(
                id = service.id,
                name = service.name,
                groupId = service.groupId,
                groupName = service.groupName,
                price = Money(
                    service.priceValue,
                    Money.SupportedCurrency.fromCode(service.priceCurrency),
                ),
                duration = service.duration,
            )
            List(service.count) { snapshot }
        },
        status = AppointmentStatus.valueOf(entity.status),
        note = entity.note,
        cancellationReason = entity.cancellationReason,
        completedBy = entity.completedBy?.let { AppointmentCompletedBy.valueOf(it) },
        priceAdjustment = priceAdjustment(),
        clientNote = entity.clientNote,
        businessName = entity.businessName,
        reference = entity.reference?.let { BookingReference.fromWire(it) },
    )
}

internal fun AppointmentRequest.toRequestEntity(): AppointmentRequestEntity {
    return AppointmentRequestEntity(
        id = id,
        userId = userId,
        businessId = businessId,
        employeeId = employee.id,
        employeeUserId = employee.userId,
        employeeFullName = employee.fullName,
        status = status.name,
        date = date,
        note = note,
        declineReason = declineReason,
        clientId = client.id,
        clientFullName = client.fullName,
        clientPhone = client.phone,
        clientUserId = client.userId,
        clientEmail = client.email,
        businessName = businessName,
        reference = reference?.value,
    )
}

internal fun AppointmentRequest.toRequestServiceEntities():
    List<AppointmentRequestServiceSnapshotEntity> {
    return services.groupBy { it.id }.values.map { requested ->
        val service = requested.first()
        AppointmentRequestServiceSnapshotEntity(
            requestId = id,
            id = service.id,
            name = service.name,
            groupId = service.groupId,
            groupName = service.groupName,
            priceCurrency = service.price.currencyType.code,
            priceValue = service.price.value,
            duration = service.duration,
            count = requested.size,
        )
    }
}

internal fun AppointmentRequestLocal.toDomain(): AppointmentRequest {
    return AppointmentRequest(
        id = entity.id,
        userId = entity.userId,
        businessId = entity.businessId,
        employee = EmployeeSnapshot(
            id = entity.employeeId,
            userId = entity.employeeUserId,
            fullName = entity.employeeFullName,
        ),
        client = ClientSnapshot(
            id = entity.clientId,
            fullName = entity.clientFullName,
            phone = entity.clientPhone,
            userId = entity.clientUserId,
            email = entity.clientEmail,
        ),
        services = services.flatMap { service ->
            val snapshot = ServiceSnapshot(
                id = service.id,
                name = service.name,
                groupId = service.groupId,
                groupName = service.groupName,
                price = Money(
                    service.priceValue,
                    Money.SupportedCurrency.fromCode(service.priceCurrency),
                ),
                duration = service.duration,
            )
            List(service.count) { snapshot }
        },
        status = AppointmentRequestStatus.valueOf(entity.status),
        date = entity.date,
        note = entity.note,
        declineReason = entity.declineReason,
        businessName = entity.businessName,
        reference = entity.reference?.let { BookingReference.fromWire(it) },
    )
}

internal fun AppointmentSettings.toRemote() = AppointmentSettingsUpdateRemote(
    businessId = businessId,
    automaticApproval = automaticApproval,
    inBetweenBreakInMinutes = inBetweenBreakInMinutes,
    appointmentNote = appointmentNote,
    automaticCompletion = automaticCompletion,
    clientReminders = ClientRemindersRemote(clientReminders.map { it.toRemote() }),
    onlineBookingPaused = onlineBookingPaused,
    maxBookingDaysAhead = maxBookingDaysAhead,
    minBookingNoticeMinutes = minBookingNoticeMinutes,
)

private fun ReminderOffset.toRemote() = when (this) {
    ReminderOffset.ONE_HOUR -> ReminderOffsetRemote.ONE_HOUR
    ReminderOffset.TWO_HOURS -> ReminderOffsetRemote.TWO_HOURS
    ReminderOffset.ONE_DAY -> ReminderOffsetRemote.ONE_DAY
    ReminderOffset.TWO_DAYS -> ReminderOffsetRemote.TWO_DAYS
}

internal fun AppointmentSettings.toClientReminderEntities() = clientReminders.map { offset ->
    AppointmentSettingsClientReminderEntity(settingsId = id, offset = offset.name)
}

internal fun AppointmentSettings.toEntity() = AppointmentSettingsEntity(
    id = id,
    businessId = businessId,
    timeZone = timeZone.id,
    automaticApproval = automaticApproval,
    inBetweenBreakInMinutes = inBetweenBreakInMinutes,
    appointmentNote = appointmentNote,
    permissionView = permissions.view,
    permissionUpdate = permissions.update,
    permissionDelete = permissions.delete,
    automaticCompletion = automaticCompletion,
    onlineBookingPaused = onlineBookingPaused,
    maxBookingDaysAhead = maxBookingDaysAhead,
    minBookingNoticeMinutes = minBookingNoticeMinutes,
)

internal fun AppointmentSettings.toDayScheduleEntities() =
    schedule.days.map { (dayOfWeek, daySchedule) ->
        AppointmentSettingsDayScheduleEntity(
            settingsId = id,
            dayOfWeek = dayOfWeek.name,
            isActive = daySchedule.isActive,
        )
    }

internal fun AppointmentSettings.toWorkHourEntities() =
    schedule.days.flatMap { (dayOfWeek, daySchedule) ->
        daySchedule.workingTime.map { workHour ->
            AppointmentSettingsWorkHourEntity(
                settingsId = id,
                dayOfWeek = dayOfWeek.name,
                from = workHour.from.toString(),
                to = workHour.to.toString(),
            )
        }
    }

internal fun AppointmentSettings.toDayOffEntities() = schedule.dayOffs.map { dayOff ->
    AppointmentSettingsDayOffEntity(
        settingsId = id,
        start = dayOff.start.toString(),
        end = dayOff.end.toString(),
    )
}

internal fun AppointmentSettingsLocal.toDomain() = AppointmentSettings(
    id = entity.id,
    businessId = entity.businessId,
    timeZone = TimeZone.of(entity.timeZone),
    schedule = WorkingSchedule(
        days = daySchedules.associate { daySchedule ->
            val dayOfWeek = DayOfWeek.valueOf(daySchedule.dayOfWeek)
            dayOfWeek to DayOfWeekSchedule(
                dayOfWeek = dayOfWeek,
                workingTime = workHours.filter { it.dayOfWeek == daySchedule.dayOfWeek }.map {
                    WorkHour(from = LocalTime.parse(it.from), to = LocalTime.parse(it.to))
                },
                isActive = daySchedule.isActive,
            )
        },
        dayOffs = dayOffs.map {
            DayOffRange(start = LocalDate.parse(it.start), end = LocalDate.parse(it.end))
        },
    ),
    automaticApproval = entity.automaticApproval,
    inBetweenBreakInMinutes = entity.inBetweenBreakInMinutes,
    appointmentNote = entity.appointmentNote,
    permissions = ResourcePermission(
        view = entity.permissionView,
        update = entity.permissionUpdate,
        delete = entity.permissionDelete,
    ),
    automaticCompletion = entity.automaticCompletion,
    clientReminders = clientReminders.map { ReminderOffset.valueOf(it.offset) }.sorted(),
    onlineBookingPaused = entity.onlineBookingPaused,
    maxBookingDaysAhead = entity.maxBookingDaysAhead,
    minBookingNoticeMinutes = entity.minBookingNoticeMinutes,
)

internal fun InstantAppointmentDraft.toRemote(): InstantAppointmentDraftRemote {
    return InstantAppointmentDraftRemote(
        businessId = businessId,
        employeeId = employeeId,
        services = services.map { RequestedServiceRemote(it.serviceId, it.count) },
        date = date,
        note = note,
        offerToken = offerToken,
        clientId = clientId,
    )
}
