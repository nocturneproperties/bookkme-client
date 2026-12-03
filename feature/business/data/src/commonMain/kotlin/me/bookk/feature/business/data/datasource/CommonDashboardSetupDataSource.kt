package me.bookk.feature.business.data.datasource

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import library.cache.api.getFlow
import library.cache.api.set
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.feature.business.domain.datasource.DashboardSetupDataSource
import kotlin.uuid.Uuid

internal class CommonDashboardSetupDataSource(
    preferenceProvider: PreferenceProvider,
) : DashboardSetupDataSource,
    LogOutAction {

    private val preferences = preferenceProvider.get("dashboard_setup_prefs")

    override fun observeNotificationsStepSkipped(): Flow<Boolean> {
        return preferences.getFlow(Key.notificationsStepSkipped).map { it == true }
    }

    override suspend fun saveNotificationsStepSkipped() {
        preferences.set(Key.notificationsStepSkipped, true)
    }

    override fun observeSetupFinished(businessId: Uuid): Flow<Boolean> {
        return preferences.getFlow(Key.setupFinished(businessId)).map { it == true }
    }

    override suspend fun saveSetupFinished(businessId: Uuid) {
        preferences.set(Key.setupFinished(businessId), true)
    }

    override suspend fun doOnLogOut() {
        preferences.clear()
    }

    private object Key {
        val notificationsStepSkipped = Preferences.Key<Boolean>("notifications_step_skipped")

        fun setupFinished(businessId: Uuid) = Preferences.Key<Boolean>("setup_finished_$businessId")
    }
}
