package me.bookk.feature.dashboard.presentation.state

fun showsOnboarding(content: HomeContent?, openOnboardingScreens: Int): Boolean {
    return content == HomeContent.SetupRequired || openOnboardingScreens > 0
}
