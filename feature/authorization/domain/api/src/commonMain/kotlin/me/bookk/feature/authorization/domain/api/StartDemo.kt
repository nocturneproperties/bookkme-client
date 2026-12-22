package me.bookk.feature.authorization.domain.api

import me.bookk.feature.authorization.domain.entity.AcceptedLegalDocuments
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind

interface StartDemo {
    suspend operator fun invoke(
        acceptedDocuments: AcceptedLegalDocuments,
        businessKind: DemoBusinessKind?,
    )

    sealed class Error : Throwable() {
        class Unavailable : Error()
        class AccountCreationFailed : Error()
        class LegalDocumentVersionUnknown : Error()
        class LegalDocumentsNotAccepted : Error()
    }
}
