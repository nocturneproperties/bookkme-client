package me.bookk.feature.dashboard.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import dev.icerock.moko.resources.compose.localized
import me.bookk.designsystem.action.HideFromIme
import me.bookk.designsystem.theme.AppTheme
import me.bookk.designsystem.theme.ThemeMode
import me.bookk.designsystem.theme.color.LocalColors
import me.bookk.feature.dashboard.presentation.state.AndroidDashboardState
import me.bookk.feature.dashboard.presentation.state.DashboardHomeState
import me.bookk.feature.dashboard.presentation.state.DashboardState
import me.bookk.feature.dashboard.presentation.state.HomeContent
import me.bookk.feature.dashboard.presentation.state.TabItem
import me.bookk.feature.dashboard.presentation.state.TabItemsState

@Composable
fun DashboardScreen(
    state: DashboardState,
    tabContent: @Composable (TabItem.Id) -> Unit,
    accountNotice: @Composable () -> Unit,
    onTabReselected: (TabItem.Id) -> Unit = {},
) {
    Scaffold(
        modifier = Modifier
            .systemBarsPadding()
            .imePadding(),
        content = {
            AnimatedContent(
                targetState = state.tabItems.selectedItemId,
                modifier = Modifier
                    .padding(it)
                    .fillMaxSize(),
                transitionSpec = {
                    scaleIn(
                        initialScale = 0.98f,
                        animationSpec = spring(stiffness = Spring.StiffnessHigh),
                    ) togetherWith ExitTransition.None
                },
                label = "dashboard_tab",
            ) { tab ->
                if (tab != TabItem.Id.HOME) {
                    BackToHome(state.tabItems)
                }
                tabContent(tab)
            }
        },
        bottomBar = {
            HideFromIme {
                Column {
                    accountNotice()
                    HorizontalDivider(color = LocalColors.current.divider)
                    NavigationBar(
                        modifier = Modifier,
                        containerColor = LocalColors.current.background,
                    ) {
                        state.tabItems.items.forEach { item ->
                            NavigationBarItem(
                                selected = item.id == state.tabItems.selectedItemId,
                                enabled = item.isEnabled,
                                label = { Text(item.text.localized()) },
                                icon = { Icon(item.id.asIcon(), contentDescription = null) },
                                onClick = { state.tabItems.select(item.id, onTabReselected) },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = Color.Transparent,
                                    selectedIconColor = LocalColors.current.actionText,
                                    unselectedIconColor = LocalColors.current.inactive,
                                    selectedTextColor = LocalColors.current.actionText,
                                    unselectedTextColor = LocalColors.current.inactive,
                                ),
                            )
                        }
                    }
                }
            }
        },
    )
}

@Composable
fun DashboardHomeContent(
    home: DashboardHomeState,
    showsOnboarding: Boolean,
    onboarding: @Composable () -> Unit,
    activePlugin: @Composable () -> Unit,
) {
    if (showsOnboarding) {
        onboarding()
    } else {
        when (home.content) {
            HomeContent.NoBusiness -> DashboardOnboardingScreen(home.onboarding)
            HomeContent.BusinessNotSelected -> DashboardBusinessSelectionScreen(home.onboarding)
            HomeContent.AwaitingSetup -> DashboardAwaitingSetupScreen(home.onboarding)
            HomeContent.ActivePlugin -> activePlugin()
            HomeContent.SetupRequired, null -> Unit
        }
    }
}

private fun TabItemsState.select(tab: TabItem.Id, onReselected: (TabItem.Id) -> Unit) {
    if (tab == selectedItemId) {
        onReselected(tab)
    } else {
        selectedItemId = tab
    }
}

@Composable
private fun BackToHome(tabItems: TabItemsState) {
    BackHandler { tabItems.selectedItemId = TabItem.Id.HOME }
}

private fun TabItem.Id.asIcon(): ImageVector {
    return when (this) {
        TabItem.Id.HOME -> Icons.Filled.Home
        TabItem.Id.BUSINESS -> Icons.Filled.Business
        TabItem.Id.SETTINGS -> Icons.Filled.Settings
    }
}

@Preview
@Composable
private fun PreviewDark() {
    AppTheme(themeMode = ThemeMode.DARK) {
        DashboardScreen(
            state = AndroidDashboardState(DashboardViewModel.createInitData()),
            tabContent = {},
            accountNotice = {},
        )
    }
}

@Preview
@Composable
private fun PreviewLight() {
    AppTheme(themeMode = ThemeMode.LIGHT) {
        DashboardScreen(
            state = AndroidDashboardState(DashboardViewModel.createInitData()),
            tabContent = {},
            accountNotice = {},
        )
    }
}
