package me.bookk.feature.dashboard.presentation.state

import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HomeOnboardingTest {

    @Test
    fun `shows onboarding while setup is required`() = runUnitTest {
        given()
        val content = HomeContent.SetupRequired

        whenn()
        val showsOnboarding = showsOnboarding(content, openOnboardingScreens = 0)

        then()
        assertTrue(showsOnboarding)
    }

    @Test
    fun `keeps showing open onboarding screens after setup completes`() = runUnitTest {
        given()
        val content = HomeContent.ActivePlugin

        whenn()
        val showsOnboarding = showsOnboarding(content, openOnboardingScreens = 1)

        then()
        assertTrue(showsOnboarding)
    }

    @Test
    fun `shows home content once onboarding screens are closed after setup`() = runUnitTest {
        given()
        val content = HomeContent.AwaitingSetup

        whenn()
        val showsOnboarding = showsOnboarding(content, openOnboardingScreens = 0)

        then()
        assertFalse(showsOnboarding)
    }

    @Test
    fun `does not show onboarding before home content is known`() = runUnitTest {
        given()
        val content: HomeContent? = null

        whenn()
        val showsOnboarding = showsOnboarding(content, openOnboardingScreens = 0)

        then()
        assertFalse(showsOnboarding)
    }
}
