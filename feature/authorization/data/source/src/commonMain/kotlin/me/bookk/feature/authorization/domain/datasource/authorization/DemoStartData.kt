package me.bookk.feature.authorization.domain.datasource.authorization

import kotlinx.datetime.TimeZone
import me.bookk.feature.authorization.domain.entity.AcceptedLegalDocuments
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind

class DemoStartData(
    val deviceInfo: SignInData.DeviceInfo,
    val acceptedDocuments: AcceptedLegalDocuments,
    val timeZone: TimeZone,
    val businessKind: DemoBusinessKind?,
)
