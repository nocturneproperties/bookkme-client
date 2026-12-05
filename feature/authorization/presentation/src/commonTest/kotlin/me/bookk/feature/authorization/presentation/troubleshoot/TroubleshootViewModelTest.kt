package me.bookk.feature.authorization.presentation.troubleshoot

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import library.device.api.DeviceFacade
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.feature.authorization.presentation.FakeAuthStateFactory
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
    fun `offers lost and missing passkey reasons with distinct ids`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val reasons = sut.uiState.troubleshootCardStaticData.reasons
        assertEquals(listOf(0, 1), reasons.map { it.id })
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
}
