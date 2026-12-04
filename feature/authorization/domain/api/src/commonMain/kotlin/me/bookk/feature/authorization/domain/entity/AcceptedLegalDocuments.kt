package me.bookk.feature.authorization.domain.entity

data class AcceptedLegalDocuments(
    val privacyPolicy: String? = null,
    val termsOfService: String? = null,
    val dataProcessingAgreement: String? = null,
)
