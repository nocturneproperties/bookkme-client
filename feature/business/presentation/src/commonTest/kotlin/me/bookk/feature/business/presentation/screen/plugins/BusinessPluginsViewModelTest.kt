package me.bookk.feature.business.presentation.screen.plugins

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableSharedFlow
import me.bookk.android.feature.business.resources.BusinessRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.calendar
import me.bookk.designsystem.resources.icon.checkCircle
import me.bookk.designsystem.resources.icon.history
import me.bookk.designsystem.resources.icon.link
import me.bookk.designsystem.resources.icon.notifications
import me.bookk.designsystem.resources.icon.people
import me.bookk.designsystem.resources.icon.schedule
import me.bookk.designsystem.resources.icon.smartphone
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertEmpty
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.feature.business.domain.api.business.CanEditBusiness
import me.bookk.feature.business.domain.api.business.GetCachedBusinessAccess
import me.bookk.feature.business.domain.api.entity.BusinessAccess
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.plugin.EnableAppointmentsPlugin
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.business.presentation.FakeBusinessStateFactory
import me.bookk.feature.business.presentation.stubBusiness
import me.bookk.feature.business.presentation.stubPermissions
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
        val pluginFlow = MutableSharedFlow<Boolean?>(replay = 1)
        val isAppointmentsPluginEnabled = mock<IsAppointmentsPluginEnabled> {
            every { flow(any()) } returns pluginFlow
            everySuspend { refresh(any()) } returns false
        }
        val enableAppointmentsPlugin = mock<EnableAppointmentsPlugin>()
        val canEditBusiness = mock<CanEditBusiness> {
            everySuspend { invoke(any()) } returns true
        }
        var cachedAccess: BusinessAccess? = null
        val getCachedBusinessAccess = mock<GetCachedBusinessAccess> {
            every { invoke() } calls { cachedAccess }
        }
        val errorMapper = FakeErrorMapper()

        fun sut(closesWhenEnabled: Boolean = false) = BusinessPluginsViewModel(
            businessId = businessId,
            closesWhenEnabled = closesWhenEnabled,
            isAppointmentsPluginEnabled = isAppointmentsPluginEnabled,
            enableAppointmentsPlugin = enableAppointmentsPlugin,
            canEditBusiness = canEditBusiness,
            getCachedBusinessAccess = getCachedBusinessAccess,
            stateFactory = FakeBusinessStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    @Test
    fun `allows enabling from cached permissions before they load`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.cachedAccess = BusinessAccess(
            business = stubBusiness(
                id = fixture.businessId,
                permissions = stubPermissions(
                    business = ResourcePermission(view = true, update = true),
                ),
            ),
            userId = null,
            isAppointmentsPluginEnabled = false,
        )
        everySuspend { fixture.canEditBusiness(any()) } calls { awaitCancellation() }

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.appointmentPlugin.canEnable)
    }

    @Test
    fun `ignores cached permissions of another business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.cachedAccess = BusinessAccess(
            business = stubBusiness(
                permissions = stubPermissions(
                    business = ResourcePermission(view = true, update = true),
                ),
            ),
            userId = null,
            isAppointmentsPluginEnabled = false,
        )
        everySuspend { fixture.canEditBusiness(any()) } calls { awaitCancellation() }

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.appointmentPlugin.canEnable)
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
        fixture.pluginFlow.tryEmit(true)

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
    fun `lists the booking features in order of demand`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val strings = BusinessRes.strings
        assertEquals(
            listOf(
                PluginFeature(
                    ImageDesc.link,
                    strings.business_plugins_feature_link_title.desc(),
                    strings.business_plugins_feature_link_description.desc(),
                ),
                PluginFeature(
                    ImageDesc.notifications,
                    strings.business_plugins_feature_reminders_title.desc(),
                    strings.business_plugins_feature_reminders_description.desc(),
                ),
                PluginFeature(
                    ImageDesc.schedule,
                    strings.business_plugins_feature_free_times_title.desc(),
                    strings.business_plugins_feature_free_times_description.desc(),
                ),
                PluginFeature(
                    ImageDesc.people,
                    strings.business_plugins_feature_choice_title.desc(),
                    strings.business_plugins_feature_choice_description.desc(),
                ),
                PluginFeature(
                    ImageDesc.checkCircle,
                    strings.business_plugins_feature_approval_title.desc(),
                    strings.business_plugins_feature_approval_description.desc(),
                ),
                PluginFeature(
                    ImageDesc.smartphone,
                    strings.business_plugins_feature_alerts_title.desc(),
                    strings.business_plugins_feature_alerts_description.desc(),
                ),
                PluginFeature(
                    ImageDesc.calendar,
                    strings.business_plugins_feature_schedule_title.desc(),
                    strings.business_plugins_feature_schedule_description.desc(),
                ),
                PluginFeature(
                    ImageDesc.history,
                    strings.business_plugins_feature_history_title.desc(),
                    strings.business_plugins_feature_history_description.desc(),
                ),
            ),
            sut.uiState.appointmentPlugin.features.items,
        )
    }

    @Test
    fun `hides the enable section until the plugin state is known`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.appointmentPlugin.isEnableSectionVisible)
    }

    @Test
    fun `shows the enable section once the plugin is known to be off`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.pluginFlow.tryEmit(false)

        then()
        assertTrue(sut.uiState.appointmentPlugin.isEnableSectionVisible)
    }

    @Test
    fun `hides the enable section once the plugin is on`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.pluginFlow.tryEmit(false)

        whenn()
        fixture.pluginFlow.tryEmit(true)

        then()
        assertFalse(sut.uiState.appointmentPlugin.isEnableSectionVisible)
    }

    @Test
    fun `keeps the enable button idle while the plugin state refreshes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val refresh = CompletableDeferred<Boolean>()
        everySuspend { fixture.isAppointmentsPluginEnabled.refresh(any()) } calls {
            refresh.await()
        }

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.appointmentPlugin.enable.isLoading)
    }

    @Test
    fun `keeps the features folded until the plugin state is known`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.appointmentPlugin.isExpanded)
    }

    @Test
    fun `shows every feature and invites to turn booking on while the plugin is off`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val sut = fixture.sut()

            whenn()
            fixture.pluginFlow.tryEmit(false)

            then()
            assertTrue(sut.uiState.appointmentPlugin.isExpanded)
            assertEquals(
                BusinessRes.strings.business_plugins_booking_subtitle_off.desc(),
                sut.uiState.appointmentPlugin.subtitle,
            )
        }

    @Test
    fun `folds the features and says clients can book once the plugin is on`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.pluginFlow.tryEmit(true)

        then()
        assertFalse(sut.uiState.appointmentPlugin.isExpanded)
        assertEquals(
            BusinessRes.strings.business_plugins_booking_subtitle_on.desc(),
            sut.uiState.appointmentPlugin.subtitle,
        )
    }

    @Test
    fun `unfolds the features from a tap on the card`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.pluginFlow.tryEmit(true)

        whenn()
        sut.uiState.appointmentPlugin.onClick?.invoke()

        then()
        assertTrue(sut.uiState.appointmentPlugin.isExpanded)
        assertEquals(
            BusinessRes.strings.business_plugins_whats_included.desc(),
            sut.uiState.appointmentPlugin.whatsIncluded,
        )
    }

    @Test
    fun `folds the features again from a tap on the card`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.pluginFlow.tryEmit(true)
        sut.uiState.appointmentPlugin.onClick?.invoke()

        whenn()
        sut.uiState.appointmentPlugin.onClick?.invoke()

        then()
        assertFalse(sut.uiState.appointmentPlugin.isExpanded)
    }

    @Test
    fun `leaves the card without a tap action while the plugin is off`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.pluginFlow.tryEmit(false)

        then()
        assertNull(sut.uiState.appointmentPlugin.onClick)
    }

    @Test
    fun `keeps unfolded features when the same plugin state arrives again`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.pluginFlow.tryEmit(true)
        sut.uiState.appointmentPlugin.onClick?.invoke()

        whenn()
        fixture.pluginFlow.tryEmit(true)

        then()
        assertTrue(sut.uiState.appointmentPlugin.isExpanded)
    }

    @Test
    fun `folds the features once enabling succeeds`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.enableAppointmentsPlugin(any()) } returns Unit
        val sut = fixture.sut()

        whenn()
        sut.uiState.appointmentPlugin.enable.onClick?.invoke()

        then()
        assertFalse(sut.uiState.appointmentPlugin.isExpanded)
        assertEquals(
            BusinessRes.strings.business_plugins_booking_subtitle_on.desc(),
            sut.uiState.appointmentPlugin.subtitle,
        )
    }

    @Test
    fun `asks for someone who manages the business when the user cannot edit it`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.canEditBusiness(any()) } returns false

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            BusinessRes.strings.business_plugins_no_permission.desc(),
            sut.uiState.appointmentPlugin.permissionHint,
        )
    }

    @Test
    fun `shows no permission hint when the user can edit the business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.uiState.appointmentPlugin.permissionHint)
    }

    @Test
    fun `shows no permission hint when the permission check fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.canEditBusiness(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.uiState.appointmentPlugin.permissionHint)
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
