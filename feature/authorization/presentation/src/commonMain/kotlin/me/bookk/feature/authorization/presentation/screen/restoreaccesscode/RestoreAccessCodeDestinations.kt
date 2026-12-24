package me.bookk.feature.authorization.presentation.screen.restoreaccesscode

import me.bookk.core.presentation.navigation.NavigationDestination

sealed class RestoreAccessCodeDestinations : NavigationDestination() {
    data object Back : RestoreAccessCodeDestinations()
    data object SignIn : RestoreAccessCodeDestinations()
}
