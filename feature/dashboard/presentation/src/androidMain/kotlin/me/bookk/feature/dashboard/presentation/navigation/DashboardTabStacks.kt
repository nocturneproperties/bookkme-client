package me.bookk.feature.dashboard.presentation.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.feature.dashboard.presentation.state.HomeContent
import me.bookk.feature.dashboard.presentation.state.TabItem
import me.bookk.feature.dashboard.presentation.state.showsOnboarding

class DashboardTabStacks(
    val home: BackStack,
    val onboarding: BackStack,
    val business: BackStack,
    val settings: BackStack,
) {
    fun showsOnboarding(content: HomeContent?): Boolean {
        return showsOnboarding(content, openOnboardingScreens = onboarding.keys.size - 1)
    }

    fun selectedStack(tab: TabItem.Id, content: HomeContent?): BackStack {
        return when (tab) {
            TabItem.Id.HOME -> if (showsOnboarding(content)) onboarding else home
            TabItem.Id.BUSINESS -> business
            TabItem.Id.SETTINGS -> settings
        }
    }

    fun onTabReselected(tab: TabItem.Id, content: HomeContent?) {
        selectedStack(tab, content).popToRoot()
    }

    fun onHomeContentChanged(previous: HomeContent?, current: HomeContent?) {
        if (previous == HomeContent.ActivePlugin && current != HomeContent.ActivePlugin) {
            home.popToRoot()
        }
    }

    fun onBusinessTabEnabledChanged(wasEnabled: Boolean?, isEnabled: Boolean?) {
        if (wasEnabled == true && isEnabled == false) {
            business.popToRoot()
        }
    }

    fun onBusinessAccessSuspended() {
        home.popToRoot()
        onboarding.popToRoot()
        business.popToRoot()
    }
}
