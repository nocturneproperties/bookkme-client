package me.bookk.feature.settings.domain.impl.push

import library.notifications.api.OpenedPushHandler
import library.notifications.api.PushTarget

internal class AccountDeletionPushHandler : OpenedPushHandler {

    override val types: Set<String> = setOf(
        "account.deletion_scheduled",
        "account.deletion_reminder",
    )

    override fun target(data: Map<String, String>): PushTarget {
        return PushTarget.AccountDeletion
    }
}
