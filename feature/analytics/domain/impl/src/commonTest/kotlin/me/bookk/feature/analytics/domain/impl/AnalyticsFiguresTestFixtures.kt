package me.bookk.feature.analytics.domain.impl

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import library.money.api.Currency
import library.money.api.Money
import me.bookk.core.date.days
import me.bookk.feature.analytics.domain.api.entity.AnalyticsDay
import me.bookk.feature.analytics.domain.api.entity.AnalyticsSyncedDay
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessPermissions
import me.bookk.feature.business.domain.api.entity.DayOfWeekSchedule
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing
import me.bookk.feature.business.domain.api.entity.WorkHour
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal val stubBusinessId: Uuid = Uuid.parse("00000000-0000-0000-0000-0000000000b1")
internal val stubSecondEmployeeId: Uuid = Uuid.parse("00000000-0000-0000-0000-0000000000e2")

internal fun uah(value: Long): Money {
    return Money(value, Money.SupportedCurrency.UAH)
}

internal fun emptyAnalyticsDay(day: LocalDate, employeeId: Uuid = stubEmployeeId): AnalyticsDay {
    return stubAnalyticsDay(day, employeeId).copy(
        completed = 0,
        earned = uah(0),
        lost = uah(0),
        scheduledValue = uah(0),
        upsellValue = uah(0),
        bookedMinutes = 0,
        onlineCount = 0,
        requests = null,
    )
}

internal fun syncedDays(
    range: ClosedRange<LocalDate>,
    fetchedAt: Instant,
): List<AnalyticsSyncedDay> {
    return range.days().map { stubSyncedDay(it, fetchedAt) }
}

internal fun workingSchedule(
    from: String,
    to: String,
    days: List<DayOfWeek> = DayOfWeek.entries,
): WorkingSchedule {
    val hour = WorkHour(LocalTime.parse(from), LocalTime.parse(to))
    return WorkingSchedule(
        days = DayOfWeek.entries.associateWith { DayOfWeekSchedule(it, listOf(hour), it in days) },
        dayOffs = emptyList(),
    )
}

internal fun stubEmployee(
    id: Uuid = stubEmployeeId,
    name: String = "Olena",
    schedule: WorkingSchedule = workingSchedule("09:00", "17:00"),
    createdAt: Instant = Instant.parse("2026-01-01T00:00:00Z"),
    suspendedAt: Instant? = null,
    services: List<Service> = emptyList(),
): Employee {
    return Employee(
        id = id,
        businessId = stubBusinessId,
        name = name,
        lastName = "Kovalenko",
        phone = null,
        email = null,
        userId = Uuid.random(),
        services = services,
        schedule = schedule,
        createdAt = createdAt,
        permissions = BusinessPermissions(
            business = ResourcePermission(),
            employees = ResourcePermission(),
            clients = ResourcePermission(),
            services = ResourcePermission(),
            appointments = ResourcePermission(),
        ),
        suspendedAt = suspendedAt,
        label = "Barber",
        scheduleFollowing = ScheduleFollowing.OWN,
    )
}

internal fun stubService(id: Uuid, name: String): Service {
    return Service(
        id = id,
        businessId = stubBusinessId,
        group = ServiceGroup(Uuid.random(), stubBusinessId, "Hair", Instant.DISTANT_PAST),
        name = name,
        duration = 60.minutes,
        price = uah(10000),
        isAvailable = true,
        createdAt = Instant.DISTANT_PAST,
    )
}

internal fun stubBusiness(
    ownerId: Uuid = Uuid.random(),
    employeeId: Uuid? = null,
    currency: String = "UAH",
): Business {
    val permission = ResourcePermission()
    return Business(
        id = stubBusinessId,
        name = "Salon",
        description = "",
        address = "",
        location = null,
        currency = Currency(currency),
        timeZone = TimeZone.UTC,
        socials = emptyMap(),
        schedule = WorkingSchedule(),
        permissions = BusinessPermissions(
            permission,
            permission,
            permission,
            permission,
            permission,
        ),
        ownerId = ownerId,
        employeeId = employeeId,
    )
}
