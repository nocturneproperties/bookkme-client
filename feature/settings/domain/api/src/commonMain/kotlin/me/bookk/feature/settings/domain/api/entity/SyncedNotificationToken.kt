package me.bookk.feature.settings.domain.api.entity

import kotlin.time.Instant

data class SyncedNotificationToken(
    val deviceUuid: String,
    val token: String?,
    val syncedAt: Instant,
)
