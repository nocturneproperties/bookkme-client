package me.bookk.feature.analytics.domain.api

import me.bookk.feature.analytics.domain.api.entity.AnalyticsViewer
import kotlin.uuid.Uuid

interface GetAnalyticsViewer {
    suspend operator fun invoke(businessId: Uuid): AnalyticsViewer
}
