package me.bookk.feature.analytics.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import library.money.api.Money
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import kotlin.uuid.Uuid

internal fun ObserveUserBusinessesChanges.businessCurrency(
    businessId: Uuid,
): Flow<Money.SupportedCurrency?> {
    return invoke()
        .map { businesses ->
            val code = businesses.firstOrNull { it.id == businessId }?.currency?.code()
            Money.SupportedCurrency.entries.firstOrNull { it.code == code }
        }
        .distinctUntilChanged()
}
