package me.bookk.feature.settings.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.settings.domain.api.entity.Settings

interface GetSettings {
    suspend operator fun invoke(): Settings
    fun flow(): Flow<Settings>
}
