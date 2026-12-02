package me.bookk.feature.settings.presentation.editprofile

import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.core.presentation.SendLifecycleEventsTo
import me.bookk.feature.settings.presentation.navigation.LocalNavigation
import me.bookk.feature.settings.presentation.navigation.SettingsDestination
import me.bookk.feature.settings.presentation.navigation.SettingsNavigation
import org.koin.androidx.compose.koinViewModel

internal fun EntryProviderScope<Any>.editProfileScreen(navigation: SettingsNavigation) {
    entry<SettingsDestination.EditProfile> {
        val viewModel: EditProfileViewModel = koinViewModel()

        CompositionLocalProvider(
            LocalNavigation provides navigation,
            LocalEditProfileEventListener provides EditProfileEventListener(
                onNameChanged = viewModel::onNameTextChanged,
                onPhoneChanged = viewModel::onPhoneTextChanged,
                onSaveClick = viewModel::onConfirmButtonClick,
            ),
        ) {
            SendLifecycleEventsTo(viewModel)
            EditProfileScreen(viewModel.uiState)
        }
    }
}
