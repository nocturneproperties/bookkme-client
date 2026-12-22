package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.authorization.presentation.navigation.AuthDestination
import me.bookk.feature.authorization.presentation.navigation.AuthNavigation
import me.bookk.feature.authorization.presentation.navigation.KeepDemoDestination
import me.bookk.feature.dashboard.presentation.navigation.DashboardDestination

internal fun authNavigation(backStack: BackStack): AuthNavigation {
    return AuthNavigation(
        navigateBack = backStack::pop,
        navigateToMainScreen = { backStack.reset(DashboardDestination) },
        navigateToSignUp = { backStack.push(AuthDestination.SignUp) },
        navigateToDemo = { backStack.push(AuthDestination.Demo) },
        navigateToKeepDemo = { backStack.push(KeepDemoDestination.Form) },
        navigateToTroubleshoot = { backStack.push(AuthDestination.Troubleshoot) },
        navigateToVerifyEmail = backStack::push,
    )
}
