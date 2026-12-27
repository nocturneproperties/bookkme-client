package me.bookk.client.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.dashboard.presentation.navigation.ClientBusinessesNavigation

@Composable
internal fun rememberClientBusinessesNavigation(stack: BackStack<ClientScreen>) = remember(stack) {
    ClientBusinessesNavigation(
        onBack = { stack.pop() },
        toServices = { stack.push(ClientScreen.Services(it)) },
    )
}
