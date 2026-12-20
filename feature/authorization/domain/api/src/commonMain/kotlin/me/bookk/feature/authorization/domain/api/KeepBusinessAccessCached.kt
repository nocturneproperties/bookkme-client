package me.bookk.feature.authorization.domain.api

import kotlinx.coroutines.flow.Flow

interface KeepBusinessAccessCached {
    operator fun invoke(): Flow<*>
}
