package me.bookk.feature.business.domain.api.business

interface AwaitDemoBusiness {
    suspend operator fun invoke(hasSampleData: Boolean)
}
