package me.bookk.feature.business.domain.api.business

import me.bookk.feature.business.domain.api.entity.Business

interface CreateBusiness {
    suspend operator fun invoke(name: String): Business

    sealed interface Error {
        class OwnedBusinessesLimitReached :
            Exception(),
            Error
        class InvalidName :
            Exception(),
            Error
        class InvalidCurrency :
            Exception(),
            Error
        class EmptyName :
            Throwable(),
            Error
        class LegalDocumentsNotAccepted :
            Exception(),
            Error
    }
}
