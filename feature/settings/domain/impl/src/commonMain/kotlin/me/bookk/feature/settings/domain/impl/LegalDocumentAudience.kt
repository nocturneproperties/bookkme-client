package me.bookk.feature.settings.domain.impl

import me.bookk.feature.settings.domain.api.entity.LegalDocument

internal enum class LegalDocumentAudience(
    private val documents: Set<LegalDocument>,
) {
    BUSINESS(LegalDocument.entries.toSet()),
    CLIENT(setOf(LegalDocument.PRIVACY_POLICY, LegalDocument.TERMS_OF_SERVICE)),
    ;

    fun shows(document: LegalDocument): Boolean {
        return document in documents
    }
}
