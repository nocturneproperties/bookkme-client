package me.bookk.feature.services.domain.impl

import kotlinx.datetime.TimeZone
import library.money.api.Currency
import library.money.api.Money
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessPermissions
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing
import me.bookk.feature.business.domain.api.entity.WorkingSchedule
import me.bookk.feature.employees.domain.api.entity.Employee
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.time.Duration
import kotlin.time.Instant
import kotlin.uuid.Uuid

internal fun stubServiceGroup(businessId: Uuid = Uuid.random()) = ServiceGroup(
    id = Uuid.random(),
    businessId = businessId,
    name = "Test Group",
    createdAt = Instant.fromEpochMilliseconds(0),
)

internal fun stubService(businessId: Uuid = Uuid.random()) = Service(
    id = Uuid.random(),
    businessId = businessId,
    group = stubServiceGroup(businessId),
    name = "Haircut",
    duration = Duration.parse("30m"),
    price = Money(1000L, Money.SupportedCurrency.USD),
    isAvailable = true,
    createdAt = Instant.fromEpochMilliseconds(0),
)

internal fun stubBusiness(
    id: Uuid = Uuid.random(),
    services: ResourcePermission = ResourcePermission(),
    employees: ResourcePermission = ResourcePermission(),
    employeeId: Uuid? = null,
) = Business(
    id = id,
    name = "Test Business",
    description = "",
    address = "",
    location = null,
    currency = Currency("USD"),
    timeZone = TimeZone.UTC,
    socials = emptyMap(),
    schedule = WorkingSchedule(),
    permissions = BusinessPermissions(
        business = ResourcePermission(),
        employees = employees,
        clients = ResourcePermission(),
        services = services,
        appointments = ResourcePermission(),
    ),
    employeeId = employeeId,
)

internal fun stubEmployee(
    businessId: Uuid = Uuid.random(),
    id: Uuid = Uuid.random(),
    services: List<Service> = emptyList(),
) = Employee(
    id = id,
    businessId = businessId,
    name = "Anna",
    lastName = "Kowalska",
    phone = null,
    email = null,
    userId = Uuid.random(),
    services = services,
    schedule = WorkingSchedule(),
    createdAt = Instant.fromEpochMilliseconds(0),
    permissions = BusinessPermissions(
        business = ResourcePermission(),
        employees = ResourcePermission(),
        clients = ResourcePermission(),
        services = ResourcePermission(),
        appointments = ResourcePermission(),
    ),
    suspendedAt = null,
    label = "Stylist",
    scheduleFollowing = ScheduleFollowing.OWN,
)
