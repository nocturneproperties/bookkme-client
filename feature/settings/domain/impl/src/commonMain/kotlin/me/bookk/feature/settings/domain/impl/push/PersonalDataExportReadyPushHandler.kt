package me.bookk.feature.settings.domain.impl.push

import library.notifications.api.OpenedPushHandler
import library.notifications.api.PushTarget

internal class PersonalDataExportReadyPushHandler : OpenedPushHandler {

    override val types: Set<String> = setOf("account.data_export_ready")

    override fun target(data: Map<String, String>): PushTarget {
        return PushTarget.PersonalDataExport
    }
}
