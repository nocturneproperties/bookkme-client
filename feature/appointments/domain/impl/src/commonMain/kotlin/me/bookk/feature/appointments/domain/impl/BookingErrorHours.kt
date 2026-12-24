package me.bookk.feature.appointments.domain.impl

import me.bookk.core.domain.entity.Error
import me.bookk.feature.appointments.domain.api.entity.BookingError
import me.bookk.feature.business.domain.api.entity.WorkHour

internal fun Error.BusinessError.workHours(): List<WorkHour> {
    return (this as? BookingError)?.workingHours.orEmpty()
}
