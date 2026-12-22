package me.bookk.feature.settings.presentation.dashboard

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import library.device.api.DeviceFacade
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.settings.resources.SettingsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.chevronRight
import me.bookk.designsystem.resources.icon.delete
import me.bookk.designsystem.resources.icon.document
import me.bookk.designsystem.resources.icon.download
import me.bookk.designsystem.resources.icon.email
import me.bookk.designsystem.resources.icon.key
import me.bookk.designsystem.resources.icon.logout
import me.bookk.designsystem.resources.icon.notifications
import me.bookk.designsystem.resources.icon.policy
import me.bookk.designsystem.resources.icon.schedule
import me.bookk.designsystem.resources.icon.shield
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.tap
import me.bookk.feature.settings.domain.api.GetLegalDocumentStatuses
import me.bookk.feature.settings.domain.api.GetSettings
import me.bookk.feature.settings.domain.api.LogOutAccount
import me.bookk.feature.settings.domain.api.UpdateColorScheme
import me.bookk.feature.settings.domain.api.entity.ColorScheme
import me.bookk.feature.settings.domain.api.entity.LegalDocumentStatus
import me.bookk.feature.settings.domain.api.entity.Settings
import me.bookk.feature.settings.domain.api.entity.SettingsProfile
import me.bookk.feature.settings.presentation.FakeClock
import me.bookk.feature.settings.presentation.FakeObserveDemoAccount
import me.bookk.feature.settings.presentation.FakeSettingsStateFactory
import me.bookk.feature.settings.presentation.dashboard.AppearanceSection.UIColorScheme
import me.bookk.feature.settings.presentation.demoAccount
import me.bookk.feature.settings.presentation.privacyPolicyStatus
import me.bookk.feature.settings.presentation.termsStatus
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.days

class SettingsDashboardViewModelTest {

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
        val settings = MutableStateFlow(
            Settings(
                ColorScheme.DARK,
                SettingsProfile(
                    "Anna",
                    "Smith",
                    "anna@example.com",
                    "",
                    isEmailDeliverable = true,
                    isTelegramAttached = false,
                ),
            ),
        )
        val getSettings = mock<GetSettings> {
            every { flow() } returns settings
            everySuspend { invoke() } returns settings.value
        }
        val updateColorScheme = mock<UpdateColorScheme>()
        val statuses = MutableStateFlow<List<LegalDocumentStatus>>(emptyList())
        val getLegalDocumentStatuses = mock<GetLegalDocumentStatuses> {
            every { flow() } returns statuses
            everySuspend { refresh() } returns emptyList()
        }
        val device = mock<DeviceFacade> {
            every { mail(any()) } returns Unit
        }
        val observeDemoAccount = FakeObserveDemoAccount()
        val logOutAccount = mock<LogOutAccount> { everySuspend { invoke() } returns Unit }
        val clock = FakeClock()
        val errorMapper = FakeErrorMapper()

        fun sut(): SettingsDashboardViewModel {
            return SettingsDashboardViewModel(
                getSettings = getSettings,
                getLegalDocumentStatuses = getLegalDocumentStatuses,
                observeDemoAccount = observeDemoAccount,
                logOutAccount = logOutAccount,
                updateColorScheme = updateColorScheme,
                device = device,
                clock = clock,
                settingsStateFactory = FakeSettingsStateFactory(),
                vmArgs = VmArgs(errorMapper),
            )
        }

        fun demoSut(daysLeft: Int = 9): SettingsDashboardViewModel {
            observeDemoAccount.demo.value = demoAccount(daysLeft)
            return sut()
        }
    }

    @Test
    fun `sets the personal data export account label`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            SettingsRes.strings.settings_export_title.desc(),
            sut.uiState.account.dataExport.text,
        )
    }

    @Test
    fun `sets the change email account label`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            SettingsRes.strings.settings_account_change_email_label.desc(),
            sut.uiState.account.changeEmail.text,
        )
    }

    @Test
    fun `renders profile and color scheme when presented`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.onViewPresented()

        then()
        assertEquals(UIColorScheme.DARK, sut.uiState.appearance.colorScheme)
        assertEquals("anna@example.com".desc(), sut.uiState.profile.email)
    }

    @Test
    fun `renders full name when presented`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.onViewPresented()

        then()
        assertEquals("Anna Smith".desc(), sut.uiState.profile.fullName)
    }

    @Test
    fun `leaves a missing last name out of the full name`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.settings.value = Settings(
            ColorScheme.SYSTEM,
            SettingsProfile(
                "anna",
                "",
                "",
                "",
                isEmailDeliverable = true,
                isTelegramAttached = false,
            ),
        )
        val sut = fixture.sut()

        whenn()
        sut.onViewPresented()

        then()
        assertEquals("anna".desc(), sut.uiState.profile.fullName)
    }

    @Test
    fun `renders initials of first and last name when presented`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.onViewPresented()

        then()
        assertEquals("AS", sut.uiState.profile.initials)
    }

    @Test
    fun `renders an uppercase initial when the last name is missing`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.settings.value = Settings(
            ColorScheme.SYSTEM,
            SettingsProfile(
                " anna ",
                " ",
                "",
                "",
                isEmailDeliverable = true,
                isTelegramAttached = false,
            ),
        )
        val sut = fixture.sut()

        whenn()
        sut.onViewPresented()

        then()
        assertEquals("A", sut.uiState.profile.initials)
    }

    @Test
    fun `shows the provided profile photo`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.onProfilePhotoProvided("https://t.me/i/userpic/320/anna.jpg")

        then()
        assertEquals("https://t.me/i/userpic/320/anna.jpg", sut.uiState.profile.photoUrl)
    }

    @Test
    fun `shows no profile photo when the provided url is blank`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.onProfilePhotoProvided(" ")

        then()
        assertNull(sut.uiState.profile.photoUrl)
    }

    @Test
    fun `labels the profile edit button as the booking profile`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            SettingsRes.strings.settings_profile_edit_booking.desc(),
            sut.uiState.profile.edit.text,
        )
    }

    @Test
    fun `shows a chevron after the profile edit button text`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(ImageDesc.chevronRight, sut.uiState.profile.edit.endIcon)
    }

    @Test
    fun `shows an icon on every account row`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val account = sut.uiState.account
        assertEquals(
            listOf(
                ImageDesc.notifications,
                ImageDesc.email,
                ImageDesc.key,
                ImageDesc.shield,
                ImageDesc.download,
                ImageDesc.logout,
                ImageDesc.delete,
            ),
            listOf(
                account.notifications.icon,
                account.changeEmail.icon,
                account.passkey.icon,
                account.privacy.icon,
                account.dataExport.icon,
                account.logout.icon,
                account.deleteAccount.icon,
            ),
        )
    }

    @Test
    fun `shows an icon on every support row`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val support = sut.uiState.support
        assertEquals(
            listOf(ImageDesc.email, ImageDesc.email, ImageDesc.document, ImageDesc.policy),
            listOf(
                support.contact.icon,
                support.contactPage.icon,
                support.terms.icon,
                support.policy.icon,
            ),
        )
    }

    @Test
    fun `opens the booking profile from the profile edit button`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.profile.edit.onClick?.invoke()

        then()
        sut.assertNavigatedTo(SettingsDashboardDestination.EditProfile)
    }

    @Test
    fun `opens notifications from the notifications row`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.account.notifications.onClick?.invoke()

        then()
        sut.assertNavigatedTo(SettingsDashboardDestination.Notifications)
    }

    @Test
    fun `opens privacy from the privacy row`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.account.privacy.onClick?.invoke()

        then()
        sut.assertNavigatedTo(SettingsDashboardDestination.Privacy)
    }

    @Test
    fun `opens the personal data export from the export row`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.account.dataExport.onClick?.invoke()

        then()
        sut.assertNavigatedTo(SettingsDashboardDestination.PersonalDataExport)
    }

    @Test
    fun `opens account deletion from the delete account row`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.account.deleteAccount.onClick?.invoke()

        then()
        sut.assertNavigatedTo(SettingsDashboardDestination.DeleteAccount)
    }

    @Test
    fun `opens the contact page from the contact page row`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.support.contactPage.onClick?.invoke()

        then()
        sut.assertNavigatedTo(SettingsDashboardDestination.ContactPage)
    }

    @Test
    fun `opens the terms of use from the terms row`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.support.terms.onClick?.invoke()

        then()
        sut.assertNavigatedTo(SettingsDashboardDestination.TermsOfUse)
    }

    @Test
    fun `opens the privacy policy from the policy row`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.support.policy.onClick?.invoke()

        then()
        sut.assertNavigatedTo(SettingsDashboardDestination.PrivacyPolicy)
    }

    private fun SettingsDashboardViewModel.assertNavigatedTo(
        destination: SettingsDashboardDestination,
    ) {
        assertEquals(listOf(destination), uiState.navigation.navigationDestination)
    }

    @Test
    fun `shows mapped error when settings cannot be loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getSettings() } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.onViewPresented()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `saves selected color scheme`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateColorScheme.invoke(any()) } returns Unit
        val sut = fixture.sut()

        whenn()
        sut.onSchemeSelected(UIColorScheme.LIGHT)

        then()
        verifySuspend { fixture.updateColorScheme.invoke(ColorScheme.LIGHT) }
        assertEquals(UIColorScheme.LIGHT, sut.uiState.appearance.colorScheme)
    }

    @Test
    fun `plays success haptic when color scheme is saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateColorScheme.invoke(any()) } returns Unit
        val sut = fixture.sut()

        whenn()
        sut.onSchemeSelected(UIColorScheme.LIGHT)

        then()
        assertEquals(
            1,
            sut.uiState.notification.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when color scheme save fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateColorScheme.invoke(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.onSchemeSelected(UIColorScheme.LIGHT)

        then()
        assertTrue(
            sut.uiState.notification.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `keeps previous scheme when saving fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.updateColorScheme.invoke(any()) } throws TestException()
        val sut = fixture.sut()
        val previous = sut.uiState.appearance.colorScheme

        whenn()
        sut.onSchemeSelected(UIColorScheme.LIGHT)

        then()
        assertEquals(previous, sut.uiState.appearance.colorScheme)
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `asks for confirmation before logging out`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.onLogOutClick()

        then()
        sut.uiState.notification.assertSingle<PresentationNotification.Message>()
    }

    @Test
    fun `logs out after it is confirmed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.onLogOutClick()
        val dialog = sut.uiState.notification.assertSingle<PresentationNotification.Message>()

        whenn()
        dialog.tap(ActionType.NEGATIVE)

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.logOutAccount() }
    }

    @Test
    fun `navigates to edit profile from app bar action`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.actions.items.single().onClick()

        then()
        assertEquals(
            listOf<SettingsDashboardDestination>(SettingsDashboardDestination.EditProfile),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `opens mail app addressed to support when contact is clicked`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.support.onContactClick()

        then()
        verify { fixture.device.mail("support@bookkme.com") }
    }

    @Test
    fun `labels the privacy account row`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            SettingsRes.strings.settings_privacy_title.desc(),
            sut.uiState.account.privacy.text,
        )
    }

    @Test
    fun `marks the privacy row when a legal document awaits acceptance`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.statuses.value = listOf(privacyPolicyStatus(), termsStatus())

        then()
        assertEquals(
            SettingsRes.strings.settings_privacy_action_required.desc(),
            sut.uiState.account.privacyStatus,
        )
    }

    @Test
    fun `clears the privacy row status once every document is accepted`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.statuses.value = listOf(privacyPolicyStatus(), termsStatus())
        val sut = fixture.sut()

        whenn()
        fixture.statuses.value = listOf(privacyPolicyStatus(accepted = true), termsStatus())

        then()
        assertNull(sut.uiState.account.privacyStatus)
    }

    @Test
    fun `refreshes legal document statuses when presented`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.onViewPresented()

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.getLegalDocumentStatuses.refresh() }
    }

    @Test
    fun `keeps the cached privacy status without a notification when refreshing fails`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.statuses.value = listOf(privacyPolicyStatus(), termsStatus())
            everySuspend { fixture.getLegalDocumentStatuses.refresh() } throws TestException()
            val sut = fixture.sut()

            whenn()
            sut.onViewPresented()

            then()
            assertEquals(
                SettingsRes.strings.settings_privacy_action_required.desc(),
                sut.uiState.account.privacyStatus,
            )
            assertTrue(sut.uiState.notification.presentationNotification.isEmpty())
        }

    @Test
    fun `hides the keep row for a regular account`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.account.keepDemo.isVisible)
    }

    @Test
    fun `offers to keep the demo with the days left`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.demoSut(daysLeft = 9)

        then()
        val account = sut.uiState.account
        assertTrue(account.keepDemo.isVisible)
        assertEquals(SettingsRes.strings.settings_demo_keep.desc(), account.keepDemo.text)
        assertEquals(ImageDesc.schedule, account.keepDemo.icon)
        assertEquals(
            SettingsRes.plurals.settings_demo_days_left.format(9, 9),
            account.keepDemoStatus,
        )
    }

    @Test
    fun `says the demo ends today on its last day`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.demoSut(daysLeft = 0)

        then()
        assertEquals(
            SettingsRes.strings.settings_demo_ends_today.desc(),
            sut.uiState.account.keepDemoStatus,
        )
    }

    @Test
    fun `updates the days left when the screen is shown again`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.demoSut(daysLeft = 9)
        fixture.clock.now += 2.days

        whenn()
        sut.onViewPresented()

        then()
        assertEquals(
            SettingsRes.plurals.settings_demo_days_left.format(7, 7),
            sut.uiState.account.keepDemoStatus,
        )
    }

    @Test
    fun `hides the keep row once the demo is kept`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.demoSut()

        whenn()
        fixture.observeDemoAccount.demo.value = null

        then()
        assertFalse(sut.uiState.account.keepDemo.isVisible)
    }

    @Test
    fun `opens the keep account form from its row`() = runUnitTest {
        given()
        val sut = Fixture().demoSut()

        whenn()
        sut.uiState.account.keepDemo.onClick?.invoke()

        then()
        assertEquals(
            listOf<SettingsDashboardDestination>(SettingsDashboardDestination.KeepDemo),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows a demo label instead of the generated email`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.settings.value = Settings(
            ColorScheme.DARK,
            SettingsProfile(
                "Demo",
                "",
                "1a2b@demoundeliverable.org",
                "",
                isEmailDeliverable = false,
                isTelegramAttached = false,
                isDemo = true,
            ),
        )
        val sut = fixture.demoSut()

        whenn()
        sut.onViewPresented()

        then()
        assertEquals(SettingsRes.strings.settings_demo_account.desc(), sut.uiState.profile.email)
    }

    @Test
    fun `shows the new email once the demo account is kept`() = runUnitTest {
        given()
        val fixture = Fixture()
        val kept = fixture.settings.value
        fixture.settings.value = Settings(
            ColorScheme.DARK,
            SettingsProfile(
                "Demo",
                "",
                "1a2b@demoundeliverable.org",
                "",
                isEmailDeliverable = false,
                isTelegramAttached = false,
                isDemo = true,
            ),
        )
        everySuspend { fixture.getSettings() } returns fixture.settings.value
        val sut = fixture.demoSut()
        sut.onViewPresented()
        val whileDemo = sut.uiState.profile.email

        whenn()
        fixture.settings.value = kept

        then()
        assertEquals(SettingsRes.strings.settings_demo_account.desc(), whileDemo)
        assertEquals("anna@example.com".desc(), sut.uiState.profile.email)
    }

    @Test
    fun `offers to keep the account before leaving a demo`() = runUnitTest {
        given()
        val sut = Fixture().demoSut()

        whenn()
        sut.onLogOutClick()

        then()
        val dialog = sut.uiState.notification.assertSingle<PresentationNotification.Message>()
        assertEquals(DesignSystem.strings.demo_log_out_title.desc(), dialog.title)
        assertEquals(
            listOf(ActionType.POSITIVE, ActionType.NEGATIVE, ActionType.CANCEL),
            dialog.buttons.map { it.actionType },
        )
    }

    @Test
    fun `opens the keep account form from the log out warning`() = runUnitTest {
        given()
        val sut = Fixture().demoSut()
        sut.onLogOutClick()
        val dialog = sut.uiState.notification.assertSingle<PresentationNotification.Message>()

        whenn()
        dialog.tap(ActionType.POSITIVE)

        then()
        assertEquals(
            listOf<SettingsDashboardDestination>(SettingsDashboardDestination.KeepDemo),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `logs out of a demo when that is chosen`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.demoSut()
        sut.onLogOutClick()
        val dialog = sut.uiState.notification.assertSingle<PresentationNotification.Message>()

        whenn()
        dialog.tap(ActionType.NEGATIVE)

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.logOutAccount() }
    }
}
