package me.bookk.feature.analytics.presentation.screen.employee

import kotlin.uuid.Uuid

data class AnalyticsEmployeeArgs(
    val businessId: Uuid,
    val employeeId: Uuid,
    val name: String,
    val label: String?,
)
