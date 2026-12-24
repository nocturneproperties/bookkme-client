package me.bookk.android

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import library.notifications.api.NotificationBridge
import me.bookk.android.navigation.RootNavigation
import me.bookk.core.android.AndroidActivityAware
import me.bookk.core.presentation.BusinessAccessSuspendedHandler
import me.bookk.core.presentation.LocalBusinessAccessSuspendedHandler
import me.bookk.core.presentation.LocalUnauthorizedHandler
import me.bookk.core.presentation.UnauthorizedHandler
import me.bookk.designsystem.components.DefaultSnackbarProvider
import me.bookk.designsystem.components.GlobalMessageHost
import me.bookk.designsystem.components.LocalSnackbarProvider
import me.bookk.designsystem.components.ObserveNotifications
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.feature.authorization.presentation.bootstrap.BootstrapNavigationDestination
import me.bookk.feature.authorization.presentation.bootstrap.BootstrapViewModel
import me.bookk.feature.authorization.presentation.bootstrap.state.BootstrapState
import me.bookk.feature.authorization.presentation.navigation.AuthDestination
import me.bookk.feature.dashboard.presentation.navigation.DashboardDestination
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.mp.KoinPlatform

class MainActivity : ComponentActivity() {

    private val viewModel: BootstrapViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setKeepOnScreenCondition {
            viewModel.state.startDestination == null
        }
        super.onCreate(savedInstanceState)
        KoinPlatform.getKoin().getAll<AndroidActivityAware>()
            .forEach { it.attachActivity(this) }
        if (savedInstanceState == null) {
            openTappedPush(intent)
        }
        setContent {
            AppTheme(
                themeMode = when (viewModel.state.colorScheme) {
                    BootstrapState.UIColorScheme.DARK -> ThemeMode.DARK

                    BootstrapState.UIColorScheme.LIGHT -> ThemeMode.LIGHT

                    BootstrapState.UIColorScheme.SYSTEM -> if (isSystemInDarkTheme()) {
                        ThemeMode.DARK
                    } else {
                        ThemeMode.LIGHT
                    }
                },
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    NavigationRoot(
                        state = viewModel.state,
                        onUnauthorized = viewModel::logOut,
                        onBusinessAccessSuspended = viewModel::onBusinessAccessSuspended,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openTappedPush(intent)
    }

    private fun openTappedPush(intent: Intent) {
        NotificationBridge.openPush(intent.pushData())
    }

    private fun Intent.pushData(): Map<String, String> {
        val extras = extras ?: return emptyMap()
        return extras.keySet()
            .mapNotNull { key -> extras.getString(key)?.let { key to it } }
            .toMap()
    }
}

@Composable
private fun NavigationRoot(
    state: BootstrapState,
    onUnauthorized: UnauthorizedHandler,
    onBusinessAccessSuspended: BusinessAccessSuspendedHandler,
) {
    val destination = state.startDestination
    if (destination != null) {
        val snackBarState = remember { SnackbarHostState() }
        val snackBarScope = rememberCoroutineScope()
        val snackbarProvider = remember { DefaultSnackbarProvider(snackBarScope, snackBarState) }

        CompositionLocalProvider(
            LocalUnauthorizedHandler provides onUnauthorized,
            LocalBusinessAccessSuspendedHandler provides onBusinessAccessSuspended,
            LocalSnackbarProvider provides snackbarProvider,
        ) {
            RootNavigation(root = destination.rootKey())
            ObserveNotifications(state.notifications)
        }
        GlobalMessageHost(hostState = snackBarState)
    }
}

private fun BootstrapNavigationDestination.rootKey(): Any {
    return when (this) {
        BootstrapNavigationDestination.Login -> AuthDestination.SignIn
        BootstrapNavigationDestination.Main -> DashboardDestination
        BootstrapNavigationDestination.DemoEnded -> AuthDestination.DemoEnded
    }
}
