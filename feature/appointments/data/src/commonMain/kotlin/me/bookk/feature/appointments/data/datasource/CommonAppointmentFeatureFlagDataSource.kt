package me.bookk.feature.appointments.data.datasource

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.resources.get
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import library.cache.api.getFlow
import library.cache.api.withValue
import me.bookk.core.data.DataSource
import me.bookk.feature.appointments.data.mapping.flagName
import me.bookk.feature.appointments.data.remote.api.AppointmentRouting
import me.bookk.feature.appointments.data.remote.model.FeatureFlagStateRemote
import me.bookk.feature.appointments.domain.api.entity.AppointmentFeatureFlag
import me.bookk.feature.appointments.domain.datasource.AppointmentFeatureFlagDataSource

internal class CommonAppointmentFeatureFlagDataSource(
    private val httpClient: HttpClient,
    preferenceProvider: PreferenceProvider,
) : DataSource(),
    AppointmentFeatureFlagDataSource {
    private val preferences = preferenceProvider.get("appointment_feature_flags_prefs")

    override suspend fun getEnabledFlags(): Set<AppointmentFeatureFlag> = mapExceptions {
        val enabledNames = httpClient.get(AppointmentRouting.Api.Appointment.Flags())
            .body<List<FeatureFlagStateRemote>>()
            .filter { it.enabled }
            .map { it.name }
        AppointmentFeatureFlag.entries.filter { it.flagName() in enabledNames }.toSet()
    }

    override fun observeStoredEnabledFlags(): Flow<Set<AppointmentFeatureFlag>> {
        return combine(AppointmentFeatureFlag.entries.map { observeWhenEnabled(it) }) { flags ->
            flags.filterNotNull().toSet()
        }
            .distinctUntilChanged()
            .mapErrors()
    }

    override suspend fun saveEnabledFlags(flags: Set<AppointmentFeatureFlag>) = mapExceptions {
        preferences.setAll(AppointmentFeatureFlag.entries.map { it.key().withValue(it in flags) })
    }

    private fun observeWhenEnabled(flag: AppointmentFeatureFlag): Flow<AppointmentFeatureFlag?> {
        return preferences.getFlow(flag.key()).map { isEnabled ->
            flag.takeIf { isEnabled == true }
        }
    }

    private fun AppointmentFeatureFlag.key(): Preferences.Key<Boolean> {
        return Preferences.Key(flagName())
    }
}
