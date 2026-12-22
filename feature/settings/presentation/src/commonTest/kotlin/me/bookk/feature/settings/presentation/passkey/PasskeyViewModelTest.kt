package me.bookk.feature.settings.presentation.passkey

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.datetime.LocalDateTime
import me.bookk.android.feature.settings.resources.SettingsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.add
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.tap
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.feature.settings.domain.api.CreateNewPasskey
import me.bookk.feature.settings.domain.api.DeletePasskey
import me.bookk.feature.settings.domain.api.GetAvailablePasskeys
import me.bookk.feature.settings.domain.api.entity.Passkey
import me.bookk.feature.settings.presentation.FakeSettingsStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class PasskeyViewModelTest {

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
        val deletePasskey = mock<DeletePasskey>()
        val createNewPasskey = mock<CreateNewPasskey>()
        val getAvailablePasskeys = mock<GetAvailablePasskeys> {
            everySuspend { invoke() } returns emptyList()
        }
        val errorMapper = FakeErrorMapper()

        fun sut() = PasskeyViewModel(
            deletePasskey = deletePasskey,
            createNewPasskey = createNewPasskey,
            getAvailablePasskeys = getAvailablePasskeys,
            dateLocalizer = FakeDateLocalizer(),
            settingsStateFactory = FakeSettingsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    private fun passkey(name: String = "iPhone") = Passkey(
        id = Uuid.random(),
        name = name,
        isBackedUp = true,
        createdAt = LocalDateTime(2024, 1, 1, 0, 0),
        lastUsedAt = LocalDateTime(2024, 1, 2, 0, 0),
    )

    @Test
    fun `shows add passkey as a plus in the app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(ImageDesc.add, sut.addAction.icon)
    }

    @Test
    fun `goes back when back is tapped`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<PasskeyNavigationDestination>(PasskeyNavigationDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `loads passkeys on start and stops refreshing`() = runUnitTest {
        given()
        val fixture = Fixture()
        val key = passkey()
        everySuspend { fixture.getAvailablePasskeys() } returns listOf(key)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(listOf(key.id), sut.uiState.passkeys.map { it.id })
        assertFalse(sut.uiState.refresh.isRefreshing)
    }

    @Test
    fun `single passkey is not deletable`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAvailablePasskeys() } returns listOf(passkey())

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.passkeys.single().isDeletable)
    }

    @Test
    fun `passkeys are deletable when there are several`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAvailablePasskeys() } returns listOf(passkey("a"), passkey("b"))

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.passkeys.all { it.isDeletable })
    }

    @Test
    fun `adds passkey and reloads list`() = runUnitTest {
        given()
        val fixture = Fixture()
        val added = passkey("New")
        everySuspend { fixture.createNewPasskey() } returns listOf(added)
        val sut = fixture.sut()
        everySuspend { fixture.getAvailablePasskeys() } returns listOf(added)

        whenn()
        sut.addAction.onClick()

        then()
        verifySuspend { fixture.createNewPasskey() }
        assertEquals(listOf(added.id), sut.uiState.passkeys.map { it.id })
        assertTrue(sut.addAction.isEnabled)
        assertFalse(sut.addAction.isLoading)
    }

    @Test
    fun `plays success haptic when passkey is added`() = runUnitTest {
        given()
        val fixture = Fixture()
        val added = passkey("New")
        everySuspend { fixture.createNewPasskey() } returns listOf(added)
        val sut = fixture.sut()
        everySuspend { fixture.getAvailablePasskeys() } returns listOf(added)

        whenn()
        sut.addAction.onClick()

        then()
        sut.uiState.notification.assertSingle<PresentationNotification.SuccessHaptic>()
    }

    @Test
    fun `does not play success haptic when adding passkey fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createNewPasskey() } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.addAction.onClick()

        then()
        assertTrue(
            sut.uiState.notification.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows limit message when the account has the maximum number of passkeys`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createNewPasskey() } throws
            CreateNewPasskey.Error.PasskeysLimitReached()
        val sut = fixture.sut()

        whenn()
        sut.addAction.onClick()

        then()
        val message = sut.uiState.notification.assertSingle<PresentationNotification.Message>()
        assertEquals(
            SettingsRes.strings.settings_passkey_limit_reached_error.desc(),
            message.message,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
        assertTrue(sut.addAction.isEnabled)
    }

    @Test
    fun `shows mapped error when adding passkey fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createNewPasskey() } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.addAction.onClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertTrue(sut.addAction.isEnabled)
    }

    @Test
    fun `deletes passkey after confirmation`() = runUnitTest {
        given()
        val fixture = Fixture()
        val key = passkey()
        everySuspend { fixture.deletePasskey(any()) } returns Unit
        val sut = fixture.sut()
        sut.onDeletePasskeyClick(PasskeyState.PasskeyItem(key.id, key.name, true, true, "".desc()))

        whenn()
        sut.uiState.notification.assertSingle<PresentationNotification.Message>().tap(
            ActionType.NEGATIVE,
        )

        then()
        verifySuspend { fixture.deletePasskey(key.id) }
    }

    @Test
    fun `plays success haptic when passkey is deleted`() = runUnitTest {
        given()
        val fixture = Fixture()
        val key = passkey()
        everySuspend { fixture.deletePasskey(any()) } returns Unit
        val sut = fixture.sut()
        sut.onDeletePasskeyClick(PasskeyState.PasskeyItem(key.id, key.name, true, true, "".desc()))

        whenn()
        sut.uiState.notification.assertSingle<PresentationNotification.Message>().tap(
            ActionType.NEGATIVE,
        )

        then()
        assertEquals(
            1,
            sut.uiState.notification.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when passkey deletion fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val key = passkey()
        everySuspend { fixture.deletePasskey(any()) } throws TestException()
        val sut = fixture.sut()
        sut.onDeletePasskeyClick(PasskeyState.PasskeyItem(key.id, key.name, true, true, "".desc()))

        whenn()
        sut.uiState.notification.assertSingle<PresentationNotification.Message>().tap(
            ActionType.NEGATIVE,
        )

        then()
        assertTrue(
            sut.uiState.notification.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `deletes every passkey of a batch after confirmation`() = runUnitTest {
        given()
        val fixture = Fixture()
        val ids = listOf(Uuid.random(), Uuid.random())
        everySuspend { fixture.deletePasskey(any()) } returns Unit
        val sut = fixture.sut()
        sut.onDeletePasskeyList(
            ids.map {
                PasskeyState.PasskeyItem(it, "key", true, true, "".desc())
            },
        )

        whenn()
        sut.uiState.notification.assertSingle<PresentationNotification.Message>().tap(
            ActionType.NEGATIVE,
        )

        then()
        verifySuspend(VerifyMode.exactly(2)) { fixture.deletePasskey(any()) }
    }

    @Test
    fun `plays success haptic when passkey batch is deleted`() = runUnitTest {
        given()
        val fixture = Fixture()
        val ids = listOf(Uuid.random(), Uuid.random())
        everySuspend { fixture.deletePasskey(any()) } returns Unit
        val sut = fixture.sut()
        sut.onDeletePasskeyList(
            ids.map {
                PasskeyState.PasskeyItem(it, "key", true, true, "".desc())
            },
        )

        whenn()
        sut.uiState.notification.assertSingle<PresentationNotification.Message>().tap(
            ActionType.NEGATIVE,
        )

        then()
        assertEquals(
            1,
            sut.uiState.notification.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when passkey batch deletion fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        val ids = listOf(Uuid.random(), Uuid.random())
        everySuspend { fixture.deletePasskey(any()) } throws TestException()
        val sut = fixture.sut()
        sut.onDeletePasskeyList(
            ids.map {
                PasskeyState.PasskeyItem(it, "key", true, true, "".desc())
            },
        )

        whenn()
        sut.uiState.notification.assertSingle<PresentationNotification.Message>().tap(
            ActionType.NEGATIVE,
        )

        then()
        assertTrue(
            sut.uiState.notification.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows mapped error when passkeys cannot be loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getAvailablePasskeys() } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.uiState.refresh.isRefreshing)
    }

    @Test
    fun `explains last passkey protection for single deletion`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.deletePasskey(any()) } throws DeletePasskey.Error.LastPasskey()
        val sut = fixture.sut()
        val key = passkey()
        val item = PasskeyState.PasskeyItem(key.id, key.name, true, true, "".desc())
        sut.onDeletePasskeyClick(item)
        val confirmation = sut.uiState.notification.assertSingle<PresentationNotification.Message>()
        sut.uiState.notification.removeFirst()

        whenn()
        confirmation.tap(ActionType.NEGATIVE)

        then()
        val message = sut.uiState.notification.assertSingle<PresentationNotification.Message>()
        assertEquals(SettingsRes.strings.settings_passkey_last_error.desc(), message.message)
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `explains last passkey protection for batch deletion`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.deletePasskey(any()) } throws DeletePasskey.Error.LastPasskey()
        val sut = fixture.sut()
        val key = passkey()
        val item = PasskeyState.PasskeyItem(key.id, key.name, true, true, "".desc())
        sut.onDeletePasskeyList(listOf(item))
        val confirmation = sut.uiState.notification.assertSingle<PresentationNotification.Message>()
        sut.uiState.notification.removeFirst()

        whenn()
        confirmation.tap(ActionType.NEGATIVE)

        then()
        val message = sut.uiState.notification.assertSingle<PresentationNotification.Message>()
        assertEquals(SettingsRes.strings.settings_passkey_last_error.desc(), message.message)
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    private val PasskeyViewModel.addAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single {
                it.contentDescription ==
                    SettingsRes.strings.settings_passkey_add_button.desc()
            }
        }

    @Test
    fun `asks a demo to keep the account before adding a passkey`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createNewPasskey() } throws
            CreateNewPasskey.Error.DemoUpgradeRequired()
        val sut = fixture.sut()

        whenn()
        sut.addAction.onClick()

        then()
        val dialog = sut.uiState.notification.assertSingle<PresentationNotification.Message>()
        assertEquals(SettingsRes.strings.settings_demo_passkey_message.desc(), dialog.message)
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `opens the keep account form from the passkey dialog`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createNewPasskey() } throws
            CreateNewPasskey.Error.DemoUpgradeRequired()
        val sut = fixture.sut()
        sut.addAction.onClick()
        val dialog = sut.uiState.notification.assertSingle<PresentationNotification.Message>()

        whenn()
        dialog.tap(ActionType.POSITIVE)

        then()
        assertEquals(
            listOf<PasskeyNavigationDestination>(PasskeyNavigationDestination.KeepDemo),
            sut.uiState.navigation.navigationDestination,
        )
    }
}
