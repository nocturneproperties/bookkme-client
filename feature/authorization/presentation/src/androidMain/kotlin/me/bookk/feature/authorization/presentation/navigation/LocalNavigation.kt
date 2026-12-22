package me.bookk.feature.authorization.presentation.navigation

import androidx.compose.runtime.compositionLocalOf

class AuthNavigation(
    val navigateBack: () -> Unit,
    val navigateToMainScreen: () -> Unit,
    val navigateToSignUp: () -> Unit,
    val navigateToDemo: () -> Unit,
    val navigateToKeepDemo: () -> Unit,
    val navigateToTroubleshoot: () -> Unit,
    val navigateToVerifyEmail: (AuthDestination.VerifyEmail) -> Unit,
)

internal val LocalNavigation = compositionLocalOf {
    AuthNavigation(
        navigateBack = {},
        navigateToMainScreen = {},
        navigateToSignUp = {},
        navigateToDemo = {},
        navigateToKeepDemo = {},
        navigateToTroubleshoot = {},
        navigateToVerifyEmail = {},
    )
}
