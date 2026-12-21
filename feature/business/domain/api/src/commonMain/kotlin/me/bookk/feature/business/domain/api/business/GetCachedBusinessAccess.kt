package me.bookk.feature.business.domain.api.business

import me.bookk.feature.business.domain.api.entity.BusinessAccess

interface GetCachedBusinessAccess {
    operator fun invoke(): BusinessAccess?
}
