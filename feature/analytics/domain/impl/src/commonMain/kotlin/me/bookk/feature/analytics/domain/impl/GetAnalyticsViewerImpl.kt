package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.first
import me.bookk.feature.analytics.domain.api.GetAnalyticsViewer
import me.bookk.feature.analytics.domain.api.entity.AnalyticsScope
import me.bookk.feature.analytics.domain.api.entity.AnalyticsViewer
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import kotlin.uuid.Uuid

internal class GetAnalyticsViewerImpl(
    private val observeUserBusinessesChanges: ObserveUserBusinessesChanges,
    private val userProfileCRUD: UserProfileCRUD,
) : GetAnalyticsViewer {

    override suspend fun invoke(businessId: Uuid): AnalyticsViewer {
        val business = observeUserBusinessesChanges().first().firstOrNull { it.id == businessId }
        val isOwner = business?.ownerId == userProfileCRUD.get().id
        val employeeId = business?.employeeId
        val scope = if (isOwner || employeeId == null) {
            AnalyticsScope.Business
        } else {
            AnalyticsScope.Employee(employeeId)
        }
        return AnalyticsViewer(scope, isOwner)
    }
}
