package me.bookk.feature.business.domain.api.business

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.business.domain.api.entity.BusinessAccess

interface CacheBusinessAccess {
    operator fun invoke(): Flow<BusinessAccess?>
}
