package me.bookk.feature.authorization.presentation.navigation

import androidx.navigation3.runtime.EntryProviderScope
import kotlinx.serialization.Serializable
import me.bookk.feature.authorization.presentation.screen.keepdemo.keepDemoScreen
import me.bookk.feature.authorization.presentation.screen.verifyemail.verifyKeepDemoScreen

class KeepDemoNavigation(
    val navigateBack: () -> Unit,
    val navigateToVerifyEmail: (KeepDemoDestination.VerifyEmail) -> Unit,
    val finish: () -> Unit,
)

sealed class KeepDemoDestination {
    @Serializable
    data object Closed : KeepDemoDestination()

    @Serializable
    data object Form : KeepDemoDestination()

    @Serializable
    data class VerifyEmail(
        val name: String,
        val email: String,
        val expiresAtMillis: Long,
        val resendAvailableAtMillis: Long,
    ) : KeepDemoDestination()
}

fun EntryProviderScope<Any>.keepDemoEntries(navigation: KeepDemoNavigation) {
    entry<KeepDemoDestination.Closed> { }
    keepDemoScreen(navigation)
    verifyKeepDemoScreen(navigation)
}
