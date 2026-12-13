package me.bookk.feature.dashboard.presentation.navigation

import me.bookk.core.presentation.navigation.BackStack
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.dashboard.presentation.state.HomeContent
import me.bookk.feature.dashboard.presentation.state.TabItem
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class DashboardTabStacksTest {

    data object HomeRoot

    data object OnboardingRoot

    data object BusinessRoot

    data object SettingsRoot

    data object Opened

    private class Fixture {
        val sut = DashboardTabStacks(
            home = BackStack(HomeRoot),
            onboarding = BackStack(OnboardingRoot),
            business = BackStack(BusinessRoot),
            settings = BackStack(SettingsRoot),
        )

        fun openEverywhere() {
            listOf(sut.home, sut.onboarding, sut.business, sut.settings).forEach { it.push(Opened) }
        }
    }

    @Test
    fun `shows onboarding while setup is required`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val showsOnboarding = fixture.sut.showsOnboarding(HomeContent.SetupRequired)

        then()
        assertTrue(showsOnboarding)
    }

    @Test
    fun `keeps showing open onboarding screens after setup completes`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()

        whenn()
        val showsOnboarding = fixture.sut.showsOnboarding(HomeContent.ActivePlugin)

        then()
        assertTrue(showsOnboarding)
    }

    @Test
    fun `shows home content once onboarding screens are closed after setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()
        fixture.sut.onboarding.pop()

        whenn()
        val showsOnboarding = fixture.sut.showsOnboarding(HomeContent.AwaitingSetup)

        then()
        assertFalse(showsOnboarding)
    }

    @Test
    fun `closes home screens when appointments are no longer active`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()

        whenn()
        fixture.sut.onHomeContentChanged(HomeContent.ActivePlugin, HomeContent.BusinessNotSelected)

        then()
        assertEquals(listOf<Any>(HomeRoot), fixture.sut.home.keys)
    }

    @Test
    fun `keeps restored home screens when appointments first load`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()

        whenn()
        fixture.sut.onHomeContentChanged(null, HomeContent.ActivePlugin)

        then()
        assertEquals(listOf(HomeRoot, Opened), fixture.sut.home.keys)
    }

    @Test
    fun `closes business screens when the business tab gets disabled`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()

        whenn()
        fixture.sut.onBusinessTabEnabledChanged(wasEnabled = true, isEnabled = false)

        then()
        assertEquals(listOf<Any>(BusinessRoot), fixture.sut.business.keys)
    }

    @Test
    fun `keeps restored business screens while the business tab starts disabled`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()

        whenn()
        fixture.sut.onBusinessTabEnabledChanged(wasEnabled = null, isEnabled = false)

        then()
        assertEquals(listOf(BusinessRoot, Opened), fixture.sut.business.keys)
    }

    @Test
    fun `business access suspension closes business screens of every tab`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()

        whenn()
        fixture.sut.onBusinessAccessSuspended()

        then()
        assertEquals(
            listOf<List<Any>>(listOf(HomeRoot), listOf(OnboardingRoot), listOf(BusinessRoot)),
            listOf(fixture.sut.home.keys, fixture.sut.onboarding.keys, fixture.sut.business.keys),
        )
    }

    @Test
    fun `business access suspension keeps settings screens`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()

        whenn()
        fixture.sut.onBusinessAccessSuspended()

        then()
        assertEquals(listOf(SettingsRoot, Opened), fixture.sut.settings.keys)
    }

    @Test
    fun `selected home tab shows the appointments stack while appointments are active`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            val stack = fixture.sut.selectedStack(TabItem.Id.HOME, HomeContent.ActivePlugin)

            then()
            assertSame(fixture.sut.home, stack)
        }

    @Test
    fun `selected home tab shows the onboarding stack while setup is required`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val stack = fixture.sut.selectedStack(TabItem.Id.HOME, HomeContent.SetupRequired)

        then()
        assertSame(fixture.sut.onboarding, stack)
    }

    @Test
    fun `selected business tab shows the business stack`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val stack = fixture.sut.selectedStack(TabItem.Id.BUSINESS, HomeContent.SetupRequired)

        then()
        assertSame(fixture.sut.business, stack)
    }

    @Test
    fun `selected settings tab shows the settings stack`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val stack = fixture.sut.selectedStack(TabItem.Id.SETTINGS, HomeContent.ActivePlugin)

        then()
        assertSame(fixture.sut.settings, stack)
    }

    @Test
    fun `tapping the selected tab again returns its stack to the root`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()

        whenn()
        fixture.sut.onTabReselected(TabItem.Id.BUSINESS, HomeContent.ActivePlugin)

        then()
        assertEquals(listOf<Any>(BusinessRoot), fixture.sut.business.keys)
    }

    @Test
    fun `tapping the selected tab again keeps the other tabs' screens`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()

        whenn()
        fixture.sut.onTabReselected(TabItem.Id.BUSINESS, HomeContent.ActivePlugin)

        then()
        assertEquals(listOf<Any>(SettingsRoot, Opened), fixture.sut.settings.keys)
        assertEquals(listOf<Any>(HomeRoot, Opened), fixture.sut.home.keys)
    }

    @Test
    fun `tapping home again during setup returns onboarding to its root`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.openEverywhere()

        whenn()
        fixture.sut.onTabReselected(TabItem.Id.HOME, HomeContent.SetupRequired)

        then()
        assertEquals(listOf<Any>(OnboardingRoot), fixture.sut.onboarding.keys)
        assertEquals(listOf<Any>(HomeRoot, Opened), fixture.sut.home.keys)
    }
}
