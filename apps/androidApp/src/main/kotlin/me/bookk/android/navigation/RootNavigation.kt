package me.bookk.android.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import me.bookk.core.presentation.KeepDemoHandler
import me.bookk.core.presentation.LocalKeepDemoHandler
import me.bookk.core.presentation.navigation.BackStack
import me.bookk.core.presentation.navigation.rememberBackStack
import me.bookk.feature.authorization.presentation.navigation.AuthDestination
import me.bookk.feature.authorization.presentation.navigation.KeepDemoDestination
import me.bookk.feature.authorization.presentation.navigation.authEntries
import me.bookk.feature.authorization.presentation.navigation.keepDemoEntries
import me.bookk.feature.dashboard.presentation.navigation.dashboardEntry

@Composable
internal fun RootNavigation(root: Any) {
    val keepDemo = rememberBackStack(KeepDemoDestination.Closed)

    Box(modifier = Modifier.hiddenFromAccessibility(isHidden = keepDemo.keys.size > 1)) {
        CompositionLocalProvider(
            LocalKeepDemoHandler provides rememberKeepDemoHandler(keepDemo),
        ) {
            RootStack(root)
        }
    }
    KeepDemoFlow(keepDemo)
    CloseOnSignIn(root, keepDemo)
}

private fun Modifier.hiddenFromAccessibility(isHidden: Boolean): Modifier {
    return if (isHidden) clearAndSetSemantics { } else this
}

@Composable
private fun rememberKeepDemoHandler(keepDemo: BackStack): KeepDemoHandler {
    val focusManager = LocalFocusManager.current
    return remember(keepDemo, focusManager) {
        KeepDemoHandler {
            focusManager.clearFocus()
            keepDemo.popToRoot()
            keepDemo.push(KeepDemoDestination.Form)
        }
    }
}

@Composable
private fun RootStack(root: Any) {
    key(root) {
        val backStack = rememberBackStack(root)
        val entryProvider = remember(backStack) { rootEntryProvider(backStack) }
        RootStackDisplay(backStack, rememberStackEntries(backStack, entryProvider))
    }
}

private fun rootEntryProvider(backStack: BackStack): (Any) -> NavEntry<Any> {
    return entryProvider {
        authEntries(authNavigation(backStack))
        dashboardEntry { DashboardTabs(it) }
    }
}

@Composable
private fun KeepDemoFlow(backStack: BackStack) {
    val entryProvider = remember(backStack) {
        entryProvider<Any> { keepDemoEntries(keepDemoNavigation(backStack)) }
    }
    RootStackDisplay(backStack, rememberStackEntries(backStack, entryProvider))
}

@Composable
private fun CloseOnSignIn(root: Any, keepDemo: BackStack) {
    LaunchedEffect(root) {
        if (root == AuthDestination.SignIn) {
            keepDemo.popToRoot()
        }
    }
}
