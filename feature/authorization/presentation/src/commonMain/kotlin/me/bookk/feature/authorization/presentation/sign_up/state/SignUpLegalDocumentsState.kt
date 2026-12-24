package me.bookk.feature.authorization.presentation.sign_up.state

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.feature.authorization.domain.entity.AcceptedLegalDocuments
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocument
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocument.Document

data class SignUpLegalDocumentsState(
    val privacyPolicy: SignUpLegalDocumentState,
    val termsOfService: SignUpLegalDocumentState,
    val dataProcessingAgreement: SignUpLegalDocumentState? = null,
) {
    val links: List<SignUpLegalDocumentState>
        get() = listOfNotNull(privacyPolicy, termsOfService, dataProcessingAgreement)
}

internal fun SignUpLegalDocumentsState.acceptanceText(): StringDesc {
    return if (dataProcessingAgreement != null) {
        AuthRes.strings.sign_up_accept_legal_documents_with_dpa.desc()
    } else {
        AuthRes.strings.sign_up_accept_legal_documents.desc()
    }
}

internal fun SignUpLegalDocumentsState.acceptedVersions(): AcceptedLegalDocuments {
    return AcceptedLegalDocuments(
        privacyPolicy = privacyPolicy.document?.version,
        termsOfService = termsOfService.document?.version,
        dataProcessingAgreement = dataProcessingAgreement?.document?.version,
    )
}

internal fun SignUpLegalDocument.linkText(): StringDesc {
    return when (document) {
        Document.PRIVACY_POLICY -> {
            AuthRes.strings.sign_up_privacy_policy_link.desc()
        }

        Document.TERMS_OF_SERVICE -> {
            AuthRes.strings.sign_up_terms_of_service_link.desc()
        }

        Document.DATA_PROCESSING_AGREEMENT -> {
            AuthRes.strings.sign_up_data_processing_agreement_link.desc()
        }
    }
}
