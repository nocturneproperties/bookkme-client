package me.bookk.feature.authorization.domain.entity

import kotlin.time.Instant

data class Demo(
    val endsAt: Instant,
    val erasedAt: Instant,
    val hasEnded: Boolean,
)
