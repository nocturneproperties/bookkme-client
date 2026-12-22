package me.bookk.android.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.entryProvider
import me.bookk.core.presentation.navigation.BackStack
import me.bookk.core.presentation.navigation.rememberBackStack
import me.bookk.feature.authorization.presentation.navigation.authEntries
import me.bookk.feature.authorization.presentation.navigation.keepDemoEntries
import me.bookk.feature.dashboard.presentation.navigation.dashboardEntry

@Composable
internal fun RootNavigation(root: Any) {
    key(root) {
        val backStack = rememberBackStack(root)
        val entryProvider = remember(backStack) { rootEntryProvider(backStack) }
        RootStackDisplay(backStack, rememberStackEntries(backStack, entryProvider))
    }
}

private fun rootEntryProvider(backStack: BackStack): (Any) -> NavEntry<Any> {
    return entryProvider {
        authEntries(authNavigation(backStack))
        keepDemoEntries(keepDemoNavigation(backStack))
        dashboardEntry { DashboardTabs(it) }
    }
}
