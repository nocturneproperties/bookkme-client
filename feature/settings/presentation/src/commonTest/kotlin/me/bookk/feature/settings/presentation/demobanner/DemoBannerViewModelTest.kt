package me.bookk.feature.settings.presentation.demobanner

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import me.bookk.android.feature.settings.resources.SettingsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.schedule
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.feature.settings.presentation.FakeClock
import me.bookk.feature.settings.presentation.FakeObserveDemoAccount
import me.bookk.feature.settings.presentation.FakeSettingsStateFactory
import me.bookk.feature.settings.presentation.demoAccount
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days

class DemoBannerViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class Fixture(
        daysLeft: Int? = null,
    ) {
        val observeDemoAccount = FakeObserveDemoAccount(daysLeft?.let { demoAccount(it) })
        val clock = FakeClock()

        fun sut(): DemoBannerViewModel {
            return DemoBannerViewModel(
                observeDemoAccount = observeDemoAccount,
                clock = clock,
                settingsStateFactory = FakeSettingsStateFactory(),
                vmArgs = VmArgs(FakeErrorMapper()),
            )
        }
    }

    @Test
    fun `stays hidden for a regular account`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.isVisible)
    }

    @Test
    fun `stays hidden while the demo has more than three days`() = runUnitTest {
        given()
        val fixture = Fixture(daysLeft = 4)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.isVisible)
    }

    @Test
    fun `counts down the last three days`() = runUnitTest {
        given()
        val fixture = Fixture(daysLeft = 3)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.isVisible)
        assertEquals(SettingsRes.plurals.settings_demo_banner.format(3, 3), sut.uiState.message)
        assertEquals(ImageDesc.schedule, sut.uiState.icon)
        assertEquals(
            SettingsRes.strings.settings_demo_banner_keep.desc(),
            sut.uiState.keepButton.text,
        )
    }

    @Test
    fun `says the demo ends today on its last day`() = runUnitTest {
        given()
        val fixture = Fixture(daysLeft = 0)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.isVisible)
        assertEquals(SettingsRes.strings.settings_demo_banner_today.desc(), sut.uiState.message)
    }

    @Test
    fun `appears when the app is opened again in the last three days`() = runUnitTest {
        given()
        val fixture = Fixture(daysLeft = 5)
        val sut = fixture.sut()
        fixture.clock.now += 3.days

        whenn()
        sut.onAppResumed()

        then()
        assertTrue(sut.uiState.isVisible)
        assertEquals(SettingsRes.plurals.settings_demo_banner.format(2, 2), sut.uiState.message)
    }

    @Test
    fun `disappears once the demo is kept`() = runUnitTest {
        given()
        val fixture = Fixture(daysLeft = 2)
        val sut = fixture.sut()

        whenn()
        fixture.observeDemoAccount.demo.value = null

        then()
        assertFalse(sut.uiState.isVisible)
    }

    @Test
    fun `opens the keep account form`() = runUnitTest {
        given()
        val sut = Fixture(daysLeft = 2).sut()

        whenn()
        sut.uiState.keepButton.onClick?.invoke()

        then()
        assertEquals(
            listOf<DemoBannerDestinations>(DemoBannerDestinations.KeepDemo),
            sut.uiState.navigation.navigationDestination,
        )
    }
}
