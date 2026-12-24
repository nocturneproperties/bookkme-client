package me.bookk.feature.settings.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.settings.domain.api.entity.DemoAccount

interface ObserveDemoAccount {
    operator fun invoke(): Flow<DemoAccount?>
}
