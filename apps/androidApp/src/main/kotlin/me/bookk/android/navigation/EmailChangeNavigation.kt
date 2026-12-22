package me.bookk.android.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.authorization.presentation.navigation.EmailChangeDestination
import me.bookk.feature.authorization.presentation.navigation.EmailChangeNavigation
import me.bookk.feature.authorization.presentation.navigation.KeepDemoDestination

internal fun emailChangeNavigation(backStack: BackStack): EmailChangeNavigation {
    return EmailChangeNavigation(
        navigateBack = backStack::pop,
        navigateToVerifyEmail = backStack::push,
        navigateToKeepDemo = { backStack.push(KeepDemoDestination.Form) },
        finishEmailChange = {
            backStack.popUpTo(EmailChangeDestination.ChangeEmail, inclusive = true)
        },
    )
}
