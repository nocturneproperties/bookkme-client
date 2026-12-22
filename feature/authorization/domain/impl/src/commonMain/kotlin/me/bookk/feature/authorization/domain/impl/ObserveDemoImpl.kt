package me.bookk.feature.authorization.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import me.bookk.feature.authorization.domain.api.ObserveDemo
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.entity.Demo
import me.bookk.feature.authorization.domain.entity.UserProfile
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.entity.Business
import kotlin.time.Duration.Companion.days

internal class ObserveDemoImpl(
    private val observeUserBusinessesChanges: ObserveUserBusinessesChanges,
    private val userProfileCRUD: UserProfileCRUD,
    private val authorizationDataSource: AuthorizationDataSource,
) : ObserveDemo {
    override fun invoke(): Flow<Demo?> {
        return combine(
            observeUserBusinessesChanges(),
            userProfileCRUD.observe(),
            authorizationDataSource.isDemoEndedFlow(),
        ) { businesses, profile, hasEnded ->
            businesses.demoDetailsOwnedBy(profile)?.toDemo(hasEnded)
        }.distinctUntilChanged()
    }

    private fun List<Business>.demoDetailsOwnedBy(profile: UserProfile?): Business.DemoDetails? {
        return profile?.let { owner ->
            filter { it.ownerId == owner.id }.firstNotNullOfOrNull { it.demoDetails }
        }
    }

    private fun Business.DemoDetails.toDemo(hasEnded: Boolean): Demo {
        return Demo(
            endsAt = expiresAt,
            erasedAt = expiresAt + UPGRADE_PERIOD,
            hasEnded = hasEnded,
        )
    }

    private companion object {
        val UPGRADE_PERIOD = 7.days
    }
}
