package me.bookk.feature.settings.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.bookk.feature.settings.domain.api.GetLegalDocumentStatuses
import me.bookk.feature.settings.domain.api.entity.LegalDocumentStatus
import me.bookk.feature.settings.domain.datasource.LegalDocumentsDataSource

internal class GetLegalDocumentStatusesImpl(
    private val dataSource: LegalDocumentsDataSource,
    private val audience: LegalDocumentAudience,
) : GetLegalDocumentStatuses {
    override fun flow(): Flow<List<LegalDocumentStatus>> {
        return dataSource.observeStatuses().map { it.shownToAudience() }
    }

    override suspend fun refresh(): List<LegalDocumentStatus> {
        val statuses = dataSource.getStatuses()
        dataSource.saveStatuses(statuses)
        return statuses.shownToAudience()
    }

    private fun List<LegalDocumentStatus>.shownToAudience(): List<LegalDocumentStatus> {
        return filter { audience.shows(it.current.document) }
    }
}
