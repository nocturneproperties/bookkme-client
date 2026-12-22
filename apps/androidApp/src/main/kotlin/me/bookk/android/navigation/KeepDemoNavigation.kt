package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.authorization.presentation.navigation.KeepDemoDestination
import me.bookk.feature.authorization.presentation.navigation.KeepDemoNavigation

internal fun keepDemoNavigation(backStack: BackStack): KeepDemoNavigation {
    return KeepDemoNavigation(
        navigateBack = backStack::pop,
        navigateToVerifyEmail = backStack::push,
        finish = { backStack.popUpTo(KeepDemoDestination.Form, inclusive = true) },
    )
}
