package me.bookk.feature.analytics.presentation.screen.clients

import kotlin.uuid.Uuid

data class AnalyticsClientsArgs(
    val businessId: Uuid,
    val employeeId: Uuid?,
    val employeeName: String?,
)
