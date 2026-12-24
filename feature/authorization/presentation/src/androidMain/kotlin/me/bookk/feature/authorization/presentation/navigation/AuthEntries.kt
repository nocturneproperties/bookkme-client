package me.bookk.feature.authorization.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import me.bookk.feature.authorization.presentation.screen.demo.demoScreen
import me.bookk.feature.authorization.presentation.screen.demoended.demoEndedScreen
import me.bookk.feature.authorization.presentation.screen.restoreaccess.restoreAccessScreen
import me.bookk.feature.authorization.presentation.screen.restoreaccesscode.restoreAccessCodeScreen
import me.bookk.feature.authorization.presentation.screen.verifyemail.verifyEmailScreen
import me.bookk.feature.authorization.presentation.sign_in.navigation.signInScreen
import me.bookk.feature.authorization.presentation.sign_up.navigation.signUpScreen
import me.bookk.feature.authorization.presentation.troubleshoot.navigation.troubleshootScreen

fun EntryProviderScope<Any>.authEntries(navigation: AuthNavigation) {
    signUpScreen(navigation)
    signInScreen(navigation)
    demoScreen(navigation)
    demoEndedScreen(navigation)
    troubleshootScreen(navigation)
    restoreAccessScreen(navigation)
    restoreAccessCodeScreen(navigation)
    verifyEmailScreen(navigation)
}
