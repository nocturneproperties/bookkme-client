package me.bookk.feature.business.presentation.screen.plugins

import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertEmpty
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.feature.business.domain.api.business.CanEditBusiness
import me.bookk.feature.business.domain.api.plugin.EnableAppointmentsPlugin
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.business.presentation.FakeBusinessStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class BusinessPluginsViewModelTest {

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
        val businessId = Uuid.random()
        val pluginFlow = MutableStateFlow<Boolean?>(null)
        val isAppointmentsPluginEnabled = mock<IsAppointmentsPluginEnabled> {
            every { flow(any()) } returns pluginFlow
            everySuspend { refresh(any()) } returns false
        }
        val enableAppointmentsPlugin = mock<EnableAppointmentsPlugin>()
        val canEditBusiness = mock<CanEditBusiness> {
            everySuspend { invoke(any()) } returns true
        }
        val errorMapper = FakeErrorMapper()

        fun sut(closesWhenEnabled: Boolean = false) = BusinessPluginsViewModel(
            businessId = businessId,
            closesWhenEnabled = closesWhenEnabled,
            isAppointmentsPluginEnabled = isAppointmentsPluginEnabled,
            enableAppointmentsPlugin = enableAppointmentsPlugin,
            canEditBusiness = canEditBusiness,
            stateFactory = FakeBusinessStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    @Test
    fun `refreshes plugin availability on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.isAppointmentsPluginEnabled.refresh(fixture.businessId) }
    }

    @Test
    fun `shows a retry banner instead of a dialog when the refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.isAppointmentsPluginEnabled.refresh(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertNotNull(sut.uiState.bannerError)
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `refreshes again from the retry banner`() = runUnitTest {
        given()
        val fixture = Fixture()
        var fails = true
        everySuspend { fixture.isAppointmentsPluginEnabled.refresh(any()) } calls {
            if (fails) throw TestException()
            false
        }
        val sut = fixture.sut()
        fails = false

        whenn()
        assertNotNull(sut.uiState.bannerError).onRetryClick()

        then()
        assertNull(sut.uiState.bannerError)
        verifySuspend(VerifyMode.exactly(2)) {
            fixture.isAppointmentsPluginEnabled.refresh(fixture.businessId)
        }
    }

    @Test
    fun `renders cached plugin availability`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.pluginFlow.value = true

        then()
        assertTrue(sut.uiState.appointmentPlugin.isEnabled)
    }

    @Test
    fun `marks plugin enabled after enable succeeds`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.enableAppointmentsPlugin(any()) } returns Unit
        val sut = fixture.sut()

        whenn()
        sut.uiState.appointmentPlugin.enable.onClick?.invoke()

        then()
        assertTrue(sut.uiState.appointmentPlugin.isEnabled)
        assertFalse(sut.uiState.appointmentPlugin.enable.isLoading)
    }

    @Test
    fun `plays success haptic when plugin is enabled`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.enableAppointmentsPlugin(any()) } returns Unit
        val sut = fixture.sut()

        whenn()
        sut.uiState.appointmentPlugin.enable.onClick?.invoke()

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when enabling plugin fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.enableAppointmentsPlugin(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.uiState.appointmentPlugin.enable.onClick?.invoke()

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `treats already enabled error as enabled without notification`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.enableAppointmentsPlugin(any()) } throws
            EnableAppointmentsPlugin.Error.AlreadyEnabled()
        val sut = fixture.sut()

        whenn()
        sut.uiState.appointmentPlugin.enable.onClick?.invoke()

        then()
        assertTrue(sut.uiState.appointmentPlugin.isEnabled)
        sut.uiState.notifications.assertEmpty()
    }

    @Test
    fun `shows notification when enable fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.enableAppointmentsPlugin(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.uiState.appointmentPlugin.enable.onClick?.invoke()

        then()
        assertFalse(sut.uiState.appointmentPlugin.isEnabled)
        fixture.errorMapper.assertMappedSingle(TestException::class)
        sut.uiState.notifications.assertSingle<PresentationNotification.GlobalMessage>()
    }

    @Test
    fun `allows enabling the plugin when the user can edit the business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        verifySuspend { fixture.canEditBusiness(fixture.businessId) }
        assertTrue(sut.uiState.appointmentPlugin.canEnable)
    }

    @Test
    fun `hides enabling the plugin when the user cannot edit the business`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.canEditBusiness(any()) } returns false

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.appointmentPlugin.canEnable)
    }

    @Test
    fun `hides enabling the plugin when the permission check fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.canEditBusiness(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.appointmentPlugin.canEnable)
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<BusinessPluginsDestinations>(BusinessPluginsDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `goes back once plugin is enabled when opened to close after enabling`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.enableAppointmentsPlugin(any()) } returns Unit
        val sut = fixture.sut(closesWhenEnabled = true)

        whenn()
        sut.uiState.appointmentPlugin.enable.onClick?.invoke()

        then()
        assertEquals(
            listOf<BusinessPluginsDestinations>(BusinessPluginsDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `goes back when plugin was already enabled when opened to close after enabling`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.enableAppointmentsPlugin(any()) } throws
                EnableAppointmentsPlugin.Error.AlreadyEnabled()
            val sut = fixture.sut(closesWhenEnabled = true)

            whenn()
            sut.uiState.appointmentPlugin.enable.onClick?.invoke()

            then()
            assertEquals(
                listOf<BusinessPluginsDestinations>(BusinessPluginsDestinations.Back),
                sut.uiState.navigation.navigationDestination,
            )
        }

    @Test
    fun `stays on plugins once plugin is enabled when opened to stay`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.enableAppointmentsPlugin(any()) } returns Unit
        val sut = fixture.sut(closesWhenEnabled = false)

        whenn()
        sut.uiState.appointmentPlugin.enable.onClick?.invoke()

        then()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `stays on plugins when enabling fails although opened to close after enabling`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.enableAppointmentsPlugin(any()) } throws TestException()
            val sut = fixture.sut(closesWhenEnabled = true)

            whenn()
            sut.uiState.appointmentPlugin.enable.onClick?.invoke()

            then()
            assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
        }
}
