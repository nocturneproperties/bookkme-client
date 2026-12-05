package me.bookk.feature.business.domain.impl.push

import library.notifications.api.BUSINESS_ID_PUSH_KEY
import library.notifications.api.OpenedPushHandler
import library.notifications.api.PushTarget
import library.notifications.api.pushUuid

internal class BusinessDataExportReadyPushHandler : OpenedPushHandler {

    override val types: Set<String> = setOf("account.business_data_export_ready")

    override fun target(data: Map<String, String>): PushTarget? {
        return data.pushUuid(BUSINESS_ID_PUSH_KEY)?.let { PushTarget.BusinessDataExport(it) }
    }
}
