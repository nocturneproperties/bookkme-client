package me.bookk.feature.settings.domain.api

import kotlinx.coroutines.flow.Flow

interface ObserveWorksInBusiness {
    operator fun invoke(): Flow<Boolean>
}
