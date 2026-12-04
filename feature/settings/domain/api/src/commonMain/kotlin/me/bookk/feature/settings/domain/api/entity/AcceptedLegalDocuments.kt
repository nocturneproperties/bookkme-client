package me.bookk.feature.settings.domain.api.entity

data class AcceptedLegalDocuments(
    val privacyPolicy: String? = null,
    val termsOfService: String? = null,
    val dataProcessingAgreement: String? = null,
)
