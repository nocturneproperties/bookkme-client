package me.bookk.feature.settings.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import me.bookk.feature.authorization.domain.api.ObserveDemo
import me.bookk.feature.settings.domain.api.ObserveDemoAccount
import me.bookk.feature.settings.domain.api.entity.DemoAccount

internal class ObserveDemoAccountImpl(
    private val observeDemo: ObserveDemo,
) : ObserveDemoAccount {
    override fun invoke(): Flow<DemoAccount?> {
        return observeDemo().map { demo ->
            demo?.let { DemoAccount(endsAt = it.endsAt, erasedAt = it.erasedAt) }
        }
    }
}
