package me.bookk.feature.settings.domain.api.entity

class SettingsProfile(
    val firstName: String,
    val lastName: String,
    val email: String,
    val phone: String,
    val isEmailDeliverable: Boolean,
    val isTelegramAttached: Boolean,
    val isDemo: Boolean = false,
)
