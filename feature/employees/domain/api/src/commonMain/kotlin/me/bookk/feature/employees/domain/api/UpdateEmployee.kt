package me.bookk.feature.employees.domain.api

import me.bookk.feature.employees.domain.api.entity.Employee

interface UpdateEmployee {
    suspend operator fun invoke(employee: Employee): Employee

    sealed interface Error {
        class LabelTooLong :
            Throwable(),
            Error
        class ValidationError(
            cause: Throwable,
        ) : Throwable(cause),
            Error
        class ActiveDayWithoutWorkHours(
            cause: Throwable,
        ) : Throwable(cause),
            Error
        class EmptyWorkHourRange(
            cause: Throwable,
        ) : Throwable(cause),
            Error
        class InvalidDayOffRange(
            cause: Throwable,
        ) : Throwable(cause),
            Error
        class ScheduleFollowsBusiness(
            cause: Throwable,
        ) : Throwable(cause),
            Error
        class ExtraWorkDayWithoutWorkHours(
            cause: Throwable,
        ) : Throwable(cause),
            Error
        class ExtraWorkDayInPast(
            cause: Throwable,
        ) : Throwable(cause),
            Error
        class DuplicateExtraWorkDay(
            cause: Throwable,
        ) : Throwable(cause),
            Error
        class ExtraWorkDaysLimitReached(
            cause: Throwable,
        ) : Throwable(cause),
            Error
        class InsufficientGrant(
            cause: Throwable,
        ) : Throwable(cause),
            Error
    }
}
