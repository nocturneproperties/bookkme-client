package me.bookk.feature.business.domain.impl.business

import kotlinx.coroutines.flow.first
import library.notifications.api.PendingPushTarget
import library.notifications.api.PushTarget
import me.bookk.feature.business.domain.api.business.OpenPushTarget
import me.bookk.feature.business.domain.api.business.SwitchDashboardBusiness
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import kotlin.uuid.Uuid

internal class OpenPushTargetImpl(
    private val dataSource: BusinessDataSource,
    private val switchDashboardBusiness: SwitchDashboardBusiness,
    private val pendingTarget: PendingPushTarget,
) : OpenPushTarget {

    override suspend fun invoke(target: PushTarget) {
        pendingTarget.consume(target)
        target.businessId()?.let { showBusiness(it) }
    }

    private suspend fun showBusiness(businessId: Uuid) {
        val info = dataSource.observeUserBusinessInfoInDb().first()
        if (info.businesses.none { it.id == businessId }) {
            throw OpenPushTarget.Error.BusinessUnavailable()
        }
        if (info.dashboardId != businessId) {
            switchDashboardBusiness(businessId)
        }
    }

    private fun PushTarget.businessId(): Uuid? {
        return when (this) {
            is PushTarget.AppointmentRequests -> businessId
            is PushTarget.Appointment -> businessId
            is PushTarget.Employee -> businessId
            is PushTarget.BusinessDataExport -> businessId
            PushTarget.PersonalDataExport, PushTarget.AccountDeletion -> null
        }
    }
}
