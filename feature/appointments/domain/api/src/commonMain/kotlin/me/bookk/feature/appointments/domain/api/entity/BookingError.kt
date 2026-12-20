package me.bookk.feature.appointments.domain.api.entity

import me.bookk.core.domain.entity.Error
import me.bookk.feature.business.domain.api.entity.WorkHour

class BookingError(
    errorCode: Int,
    message: String,
    val workingHours: List<WorkHour>,
) : Error.BusinessError(errorCode, message)
