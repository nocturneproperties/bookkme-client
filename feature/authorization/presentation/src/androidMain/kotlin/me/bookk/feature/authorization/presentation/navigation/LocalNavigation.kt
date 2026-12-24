package me.bookk.feature.authorization.presentation.navigation

import androidx.compose.runtime.compositionLocalOf

class AuthNavigation(
    val navigateBack: () -> Unit,
    val navigateToMainScreen: () -> Unit,
    val navigateToSignUp: () -> Unit,
    val navigateToDemo: () -> Unit,
    val navigateToTroubleshoot: () -> Unit,
    val navigateToRestoreAccess: () -> Unit,
    val navigateToRestoreAccessCode: (AuthDestination.RestoreAccessCode) -> Unit,
    val navigateToSignIn: () -> Unit,
    val navigateToVerifyEmail: (AuthDestination.VerifyEmail) -> Unit,
)

internal val LocalNavigation = compositionLocalOf {
    AuthNavigation(
        navigateBack = {},
        navigateToMainScreen = {},
        navigateToSignUp = {},
        navigateToDemo = {},
        navigateToTroubleshoot = {},
        navigateToRestoreAccess = {},
        navigateToRestoreAccessCode = {},
        navigateToSignIn = {},
        navigateToVerifyEmail = {},
    )
}
