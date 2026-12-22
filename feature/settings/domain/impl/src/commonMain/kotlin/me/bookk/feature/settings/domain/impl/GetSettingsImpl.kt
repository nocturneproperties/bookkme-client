package me.bookk.feature.settings.domain.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.authorization.domain.entity.UserProfile
import me.bookk.feature.settings.domain.api.GetColorScheme
import me.bookk.feature.settings.domain.api.GetSettings
import me.bookk.feature.settings.domain.api.entity.ColorScheme
import me.bookk.feature.settings.domain.api.entity.Settings
import me.bookk.feature.settings.domain.api.entity.SettingsProfile

private const val TELEGRAM_PLACEHOLDER_EMAIL_DOMAIN = "telegramundeliverable.org"
private const val DEMO_PLACEHOLDER_EMAIL_DOMAIN = "demoundeliverable.org"

internal class GetSettingsImpl(
    private val getColorScheme: GetColorScheme,
    private val userProfileCRUD: UserProfileCRUD,
) : GetSettings {
    override suspend fun invoke(): Settings {
        val profile = userProfileCRUD.get()
        return settings(getColorScheme(), profile)
    }

    override fun flow(): Flow<Settings> {
        return combine(
            getColorScheme.asFlow(),
            userProfileCRUD.observe().filterNotNull(),
            ::settings,
        )
    }

    private fun settings(colorScheme: ColorScheme, profile: UserProfile): Settings {
        val isDemo = profile.hasEmailAt(DEMO_PLACEHOLDER_EMAIL_DOMAIN)
        val isTelegram = profile.hasEmailAt(TELEGRAM_PLACEHOLDER_EMAIL_DOMAIN)
        return Settings(
            colorScheme = colorScheme,
            profile = SettingsProfile(
                firstName = profile.firstName,
                lastName = profile.lastName,
                email = profile.email,
                phone = profile.phone.orEmpty(),
                isEmailDeliverable = !isDemo && !isTelegram,
                isTelegramAttached = profile.isTelegramAttached,
                isDemo = isDemo,
            ),
        )
    }
}

private fun UserProfile.hasEmailAt(domain: String): Boolean {
    val emailDomain = email.trim().lowercase().substringAfterLast('@')
    return emailDomain == domain || emailDomain.endsWith(".$domain")
}
