package me.bookk.feature.authorization.presentation.troubleshoot

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import library.device.api.DeviceFacade
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.key
import me.bookk.designsystem.resources.icon.smartphone
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.feature.authorization.presentation.FakeAuthStateFactory
import me.bookk.feature.authorization.presentation.troubleshoot.state.TroubleshootReason
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class TroubleshootViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class Fixture {
        val deviceFacade = mock<DeviceFacade> {
            every { openUrlPreview(any()) } returns Unit
        }

        fun sut() = TroubleshootViewModel(
            deviceFacade = deviceFacade,
            stateFactory = FakeAuthStateFactory(),
            vmArgs = VmArgs(FakeErrorMapper()),
        )
    }

    @Test
    fun `titles the screen with the trouble signing in question`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AuthRes.strings.troubleshoot_title.desc(), sut.uiState.appBar.title)
        assertEquals(AuthRes.strings.troubleshoot_passkey_troubleshoot.desc(), sut.uiState.subtitle)
    }

    @Test
    fun `explains a lost device and missing passkeys with their icons`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val expected = listOf(
            TroubleshootReason(
                id = 0,
                icon = ImageDesc.smartphone,
                title = AuthRes.strings.troubleshoot_passkey_lost.desc(),
                explanation = AuthRes.strings.troubleshoot_passkey_lost_description.desc(),
            ),
            TroubleshootReason(
                id = 1,
                icon = ImageDesc.key,
                title = AuthRes.strings.troubleshoot_passkey_missing.desc(),
                explanation = AuthRes.strings.troubleshoot_passkey_missing_description.desc(),
            ),
        )
        assertEquals(expected, sut.uiState.reasons)
    }

    @Test
    fun `offers contact support`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AuthRes.strings.troubleshoot_contact_support_button.desc(),
            sut.uiState.contactSupportButton.text,
        )
    }

    @Test
    fun `opens the bookkme contact page when contact support is clicked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.contactSupportButton.onClick?.invoke()

        then()
        verify { fixture.deviceFacade.openUrlPreview("https://bookkme.com/contact") }
    }

    @Test
    fun `opens restoring access`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.restoreAccessButton.onClick?.invoke()

        then()
        assertEquals(
            AuthRes.strings.restore_access_title.desc(),
            sut.uiState.restoreAccessButton.text,
        )
        assertEquals(
            TroubleshootNavigationDestination.RestoreAccess,
            sut.uiState.navigation.navigationDestination.single(),
        )
    }
}
