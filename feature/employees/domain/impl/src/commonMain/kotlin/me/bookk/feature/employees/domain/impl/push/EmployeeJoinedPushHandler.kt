package me.bookk.feature.employees.domain.impl.push

import library.notifications.api.BUSINESS_ID_PUSH_KEY
import library.notifications.api.OpenedPushHandler
import library.notifications.api.PushTarget
import library.notifications.api.pushUuid

private const val EMPLOYEE_ID_KEY = "employeeId"

internal class EmployeeJoinedPushHandler : OpenedPushHandler {

    override val types: Set<String> = setOf("employee.invitation_redeemed")

    override fun target(data: Map<String, String>): PushTarget? {
        val businessId = data.pushUuid(BUSINESS_ID_PUSH_KEY) ?: return null
        val employeeId = data.pushUuid(EMPLOYEE_ID_KEY) ?: return null
        return PushTarget.Employee(businessId = businessId, employeeId = employeeId)
    }
}
