package me.bookk.feature.authorization.domain.impl

import me.bookk.feature.authorization.domain.api.GetSignUpLegalDocuments
import me.bookk.feature.authorization.domain.api.GetSignUpLegalDocuments.Error
import me.bookk.feature.authorization.domain.datasource.SignUpLegalDocumentsDataSource
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocument
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocument.Document
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocuments
import me.bookk.feature.settings.domain.api.GetLegalDocumentVersions
import me.bookk.feature.settings.domain.api.entity.LegalDocument

internal class GetSignUpLegalDocumentsImpl(
    private val getLegalDocumentVersions: GetLegalDocumentVersions,
    private val dataSource: SignUpLegalDocumentsDataSource,
) : GetSignUpLegalDocuments {
    override suspend fun invoke(): SignUpLegalDocuments {
        return dataSource.getDocuments() ?: throw Error.NotCached()
    }

    override suspend fun refresh(): SignUpLegalDocuments {
        val documents = getLegalDocumentVersions().map {
            SignUpLegalDocument(
                document = it.document.toSignUpDocument(),
                version = it.version,
                url = it.url,
            )
        }
        return SignUpLegalDocuments(
            privacyPolicy = documents.required(Document.PRIVACY_POLICY),
            termsOfService = documents.required(Document.TERMS_OF_SERVICE),
            dataProcessingAgreement = documents.find(Document.DATA_PROCESSING_AGREEMENT),
        ).also { dataSource.saveDocuments(it) }
    }

    private fun LegalDocument.toSignUpDocument(): Document {
        return when (this) {
            LegalDocument.PRIVACY_POLICY -> Document.PRIVACY_POLICY
            LegalDocument.TERMS_OF_SERVICE -> Document.TERMS_OF_SERVICE
            LegalDocument.DATA_PROCESSING_AGREEMENT -> Document.DATA_PROCESSING_AGREEMENT
        }
    }

    private fun List<SignUpLegalDocument>.find(document: Document): SignUpLegalDocument? {
        return firstOrNull { it.document == document }
    }

    private fun List<SignUpLegalDocument>.required(document: Document): SignUpLegalDocument {
        return find(document) ?: throw Error.MissingDocument(document)
    }
}
