package me.bookk.feature.settings.presentation.editprofile

import dev.icerock.moko.resources.StringResource
import me.bookk.android.feature.settings.resources.SettingsRes

enum class ProfileAudience(
    val phoneHint: StringResource,
) {
    BUSINESS(SettingsRes.strings.settings_edit_profile_phone_hint_business),
    CLIENT(SettingsRes.strings.settings_edit_profile_phone_hint),
}
