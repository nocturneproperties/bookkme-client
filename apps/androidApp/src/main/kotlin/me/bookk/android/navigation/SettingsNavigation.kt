package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.authorization.presentation.navigation.EmailChangeDestination
import me.bookk.feature.authorization.presentation.navigation.KeepDemoDestination
import me.bookk.feature.settings.presentation.navigation.SettingsDestination
import me.bookk.feature.settings.presentation.navigation.SettingsNavigation

internal fun settingsNavigation(backStack: BackStack): SettingsNavigation {
    return SettingsNavigation(
        navigateBack = backStack::pop,
        navigateToEditProfile = { backStack.push(SettingsDestination.EditProfile) },
        navigateToChangeEmail = { backStack.push(EmailChangeDestination.ChangeEmail) },
        navigateToPasskey = { backStack.push(SettingsDestination.Passkey) },
        navigateToNotifications = { backStack.push(SettingsDestination.Notifications) },
        navigateToPersonalDataExport = { backStack.push(SettingsDestination.PersonalDataExport) },
        navigateToPrivacy = { backStack.push(SettingsDestination.Privacy) },
        navigateToDeleteAccount = { backStack.push(SettingsDestination.DeleteAccount) },
        navigateToKeepDemo = { backStack.push(KeepDemoDestination.Form) },
    )
}
