package me.bookk.feature.business.domain.api.entity

enum class ScheduleFollowing {
    OWN,
    WORKING_WEEK,
    FULL,
    ;

    fun scheduleFor(own: WorkingSchedule, business: WorkingSchedule): WorkingSchedule {
        return when (this) {
            OWN -> own
            WORKING_WEEK -> own.copy(days = business.days)
            FULL -> business
        }
    }
}
