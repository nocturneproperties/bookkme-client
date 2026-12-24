package me.bookk.feature.clients.presentation.edit

import dev.icerock.moko.resources.desc.desc
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.capture.Capture
import dev.mokkery.matcher.capture.capture
import dev.mokkery.matcher.capture.get
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.clients.resources.ClientsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.tap
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.feature.clients.domain.api.DeleteClient
import me.bookk.feature.clients.domain.api.EditClient
import me.bookk.feature.clients.domain.api.GetClient
import me.bookk.feature.clients.domain.api.GetClientsPermissions
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.api.entity.ClientsPermissions
import me.bookk.feature.clients.presentation.FakeClientsStateFactory
import me.bookk.feature.clients.presentation.FakeValidateEmail
import me.bookk.feature.clients.presentation.FakeValidateName
import me.bookk.feature.clients.presentation.stubDetachedClient
import me.bookk.feature.clients.presentation.stubIntegratedClient
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class EditClientViewModelTest {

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
        canDeleteDetached: Boolean = true,
        canDeleteIntegrated: Boolean = false,
    ) {
        val id = Uuid.random()
        val getClient = mock<GetClient>()
        val getClientsPermissions = mock<GetClientsPermissions> {
            everySuspend { invoke(any()) } returns
                ClientsPermissions(
                    canEdit = true,
                    canDeleteDetached = canDeleteDetached,
                    canDeleteIntegrated = canDeleteIntegrated,
                )
        }
        val editClient = mock<EditClient>()
        val deleteClient = mock<DeleteClient>()
        val errorMapper = FakeErrorMapper()
        val edited = Capture.slot<Client>()

        fun sut() = EditClientViewModel(
            id = id,
            getClient = getClient,
            editClient = editClient,
            deleteClient = deleteClient,
            getClientsPermissions = getClientsPermissions,
            validateName = FakeValidateName(),
            validateEmail = FakeValidateEmail(),
            stateFactory = FakeClientsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )

        fun sutWith(client: Client): EditClientViewModel {
            everySuspend { getClient(any()) } returns client
            return sut()
        }
    }

    @Test
    fun `shows save in the app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(DesignSystem.strings.action_save.desc(), sut.saveAction.contentDescription)
    }

    @Test
    fun `renders detached client as editable`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubDetachedClient(name = "Anna", description = "VIP"))

        then()
        assertEquals("Anna", sut.uiState.name.text)
        assertEquals("VIP", sut.uiState.description.text)
        assertTrue(sut.uiState.name.enabled)
        assertFalse(sut.uiState.isAttachedInfoVisible)
    }

    @Test
    fun `disables save while nothing is changed`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubDetachedClient(telegramUsername = "anna_s"))

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save once a field is changed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(stubDetachedClient())

        whenn()
        (sut.uiState.lastName as FakeTextFieldState).type("Smith-Jones")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save once telegram username is changed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(stubDetachedClient(telegramUsername = "anna_s"))

        whenn()
        (sut.uiState.telegram as FakeTextFieldState).type("@anna_smith")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `disables save again when the change is undone`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(stubDetachedClient(description = "VIP"))
        (sut.uiState.description as FakeTextFieldState).type("VIP client")

        whenn()
        (sut.uiState.description as FakeTextFieldState).type("VIP")

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `disables save while integrated client is unchanged`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubIntegratedClient(description = "VIP"))

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `locks contact fields of integrated client`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubIntegratedClient())

        then()
        assertTrue(sut.uiState.isAttachedInfoVisible)
        assertFalse(sut.uiState.name.enabled)
        assertFalse(sut.uiState.lastName.enabled)
        assertFalse(sut.uiState.phone.enabled)
        assertFalse(sut.uiState.email.enabled)
    }

    @Test
    fun `enables save for integrated client without phone`() = runUnitTest {
        given()
        val fixture = Fixture()

        val sut = fixture.sutWith(stubIntegratedClient(phone = null))

        whenn()
        (sut.uiState.description as FakeTextFieldState).type("Note")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save for integrated client whose name fails validation`() = runUnitTest {
        given()
        val fixture = Fixture()

        val sut = fixture.sutWith(stubIntegratedClient(name = "O"))

        whenn()
        (sut.uiState.description as FakeTextFieldState).type("Note")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `marks last name as optional`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubDetachedClient())

        then()
        assertEquals(
            ClientsRes.strings.clients_optional_placeholder.desc(),
            sut.uiState.lastName.placeholder,
        )
    }

    @Test
    fun `marks phone as optional`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubDetachedClient())

        then()
        assertEquals(
            ClientsRes.strings.clients_optional_placeholder.desc(),
            sut.uiState.phone.placeholder,
        )
    }

    @Test
    fun `notes that detached client needs a phone, an email or a telegram username`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            val sut = fixture.sutWith(stubDetachedClient())

            then()
            assertEquals(
                ClientsRes.strings.clients_contact_footer.desc(),
                sut.uiState.contactFooter,
            )
        }

    @Test
    fun `hides contact note of integrated client`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubIntegratedClient())

        then()
        assertNull(sut.uiState.contactFooter)
    }

    @Test
    fun `enables save for detached client with only an email`() = runUnitTest {
        given()
        val fixture = Fixture()

        val sut = fixture.sutWith(stubDetachedClient(phone = null, email = "anna@example.com"))

        whenn()
        (sut.uiState.description as FakeTextFieldState).type("Note")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save when phone is cleared and email remains`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(stubDetachedClient(email = "anna@example.com"))

        whenn()
        (sut.uiState.phone as FakeTextFieldState).type("")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables save when phone is cleared and only telegram username remains`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(stubDetachedClient(email = null, telegramUsername = "anna_s"))

        whenn()
        (sut.uiState.phone as FakeTextFieldState).type("")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `disables save when detached client has neither phone, email nor telegram username`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val sut = fixture.sutWith(stubDetachedClient(email = null))

            whenn()
            (sut.uiState.phone as FakeTextFieldState).type("")

            then()
            assertFalse(sut.saveAction.isEnabled)
        }

    @Test
    fun `enables save for integrated client without phone and email`() = runUnitTest {
        given()
        val fixture = Fixture()

        val sut = fixture.sutWith(stubIntegratedClient(phone = null, email = null))

        whenn()
        (sut.uiState.description as FakeTextFieldState).type("Note")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `shows read-only telegram username of client who has one`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubIntegratedClient(telegramUsername = "olga_b"))

        then()
        assertTrue(sut.uiState.isTelegramVisible)
        assertEquals("@olga_b", sut.uiState.telegram.text)
        assertEquals(ClientsRes.strings.clients_details_telegram.desc(), sut.uiState.telegram.label)
        assertFalse(sut.uiState.telegram.enabled)
    }

    @Test
    fun `hides telegram of integrated client without telegram username`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sutWith(stubIntegratedClient(telegramUsername = null))

        then()
        assertFalse(sut.uiState.isTelegramVisible)
    }

    @Test
    fun `shows editable telegram field for detached client without telegram username`() =
        runUnitTest {
            given()
            val fixture = Fixture()

            whenn()
            val sut = fixture.sutWith(stubDetachedClient(telegramUsername = null))

            then()
            assertTrue(sut.uiState.isTelegramVisible)
            assertTrue(sut.uiState.telegram.enabled)
            assertEquals("", sut.uiState.telegram.text)
        }

    @Test
    fun `saves typed telegram username of detached client`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editClient(capture(fixture.edited)) } calls
            { (client: Client) ->
                client
            }
        val sut = fixture.sutWith(stubDetachedClient(telegramUsername = null))
        (sut.uiState.telegram as FakeTextFieldState).type("@anna_s")

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals("@anna_s", assertIs<Client.Detached>(fixture.edited.get()).telegramUsername)
    }

    @Test
    fun `disables submit for invalid email`() = runUnitTest {
        given()
        val sut = Fixture().sutWith(stubDetachedClient())

        whenn()
        (sut.uiState.email as FakeTextFieldState).type("broken")

        then()
        assertFalse(sut.saveAction.isEnabled)
    }

    @Test
    fun `enables submit for client without last name`() = runUnitTest {
        given()
        val fixture = Fixture()

        val sut = fixture.sutWith(stubDetachedClient(lastName = ""))

        whenn()
        (sut.uiState.description as FakeTextFieldState).type("Note")

        then()
        assertTrue(sut.saveAction.isEnabled)
    }

    @Test
    fun `saves detached client with cleared last name`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editClient(capture(fixture.edited)) } calls
            { (client: Client) ->
                client
            }
        val sut = fixture.sutWith(stubDetachedClient(lastName = "Smith"))
        (sut.uiState.lastName as FakeTextFieldState).type("")

        whenn()
        sut.saveAction.onClick()

        then()
        assertTrue(sut.saveAction.isEnabled)
        assertEquals("", assertIs<Client.Detached>(fixture.edited.get()).lastName)
    }

    @Test
    fun `saves edited detached client and goes back`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editClient(capture(fixture.edited)) } calls
            { (client: Client) ->
                client
            }
        val sut = fixture.sutWith(stubDetachedClient(name = "Anna"))
        (sut.uiState.name as FakeTextFieldState).type("Maria")
        (sut.uiState.description as FakeTextFieldState).type("Prefers mornings")

        whenn()
        sut.saveAction.onClick()

        then()
        val saved = assertIs<Client.Detached>(fixture.edited.get())
        assertEquals("Maria", saved.name)
        assertEquals("Prefers mornings", saved.description)
        assertEquals(
            listOf<EditClientDestination>(EditClientDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `plays success haptic when client is saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editClient(capture(fixture.edited)) } calls
            { (client: Client) ->
                client
            }
        val sut = fixture.sutWith(stubDetachedClient(name = "Anna"))
        (sut.uiState.name as FakeTextFieldState).type("Maria")
        (sut.uiState.description as FakeTextFieldState).type("Prefers mornings")

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when client save fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editClient(any()) } throws TestException()
        val sut = fixture.sutWith(stubDetachedClient())

        whenn()
        sut.saveAction.onClick()

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `saves only description of integrated client`() = runUnitTest {
        given()
        val fixture = Fixture()
        val original = stubIntegratedClient(name = "Olga")
        everySuspend { fixture.editClient(capture(fixture.edited)) } calls
            { (client: Client) ->
                client
            }
        val sut = fixture.sutWith(original)
        (sut.uiState.name as FakeTextFieldState).type("Changed")
        (sut.uiState.description as FakeTextFieldState).type("Note")

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(original.copy(description = "Note"), fixture.edited.get())
    }

    @Test
    fun `shows mapped error when save fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editClient(any()) } throws TestException()
        val sut = fixture.sutWith(stubDetachedClient())

        whenn()
        sut.saveAction.onClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.saveAction.isLoading)
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `shows delete for a user who can delete clients`() = runUnitTest {
        given()
        val fixture = Fixture(canDeleteDetached = true)

        whenn()
        val sut = fixture.sutWith(stubDetachedClient())

        then()
        assertTrue(sut.uiState.deleteButton.isVisible)
    }

    @Test
    fun `hides delete for a user who cannot delete clients`() = runUnitTest {
        given()
        val fixture = Fixture(canDeleteDetached = false)

        whenn()
        val sut = fixture.sutWith(stubDetachedClient())

        then()
        assertFalse(sut.uiState.deleteButton.isVisible)
    }

    @Test
    fun `hides integrated client deletion for an employee with delete permission`() = runUnitTest {
        given()
        val fixture = Fixture(canDeleteDetached = true, canDeleteIntegrated = false)

        whenn()
        val sut = fixture.sutWith(stubIntegratedClient())

        then()
        assertFalse(sut.uiState.deleteButton.isVisible)
    }

    @Test
    fun `shows integrated client deletion for the business owner`() = runUnitTest {
        given()
        val fixture = Fixture(canDeleteDetached = false, canDeleteIntegrated = true)

        whenn()
        val sut = fixture.sutWith(stubIntegratedClient())

        then()
        assertTrue(sut.uiState.deleteButton.isVisible)
    }

    @Test
    fun `keeps detached client deletion governed by its normal permission`() = runUnitTest {
        given()
        val fixture = Fixture(canDeleteDetached = false, canDeleteIntegrated = true)

        whenn()
        val sut = fixture.sutWith(stubDetachedClient())

        then()
        assertFalse(sut.uiState.deleteButton.isVisible)
    }

    @Test
    fun `checks delete permission in the business of the client`() = runUnitTest {
        given()
        val fixture = Fixture()
        val client = stubDetachedClient()

        whenn()
        fixture.sutWith(client)

        then()
        verifySuspend { fixture.getClientsPermissions(client.businessId) }
    }

    @Test
    fun `hides delete while the client is loading`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getClient(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.deleteButton.isVisible)
    }

    @Test
    fun `asks for confirmation before deleting`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(stubDetachedClient())

        whenn()
        sut.uiState.deleteButton.onClick?.invoke()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        verifySuspend(VerifyMode.not) { fixture.deleteClient(any()) }
    }

    @Test
    fun `warns about appointment data erasure and passkey verification`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(stubDetachedClient())

        whenn()
        sut.uiState.deleteButton.onClick?.invoke()

        then()
        assertEquals(
            ClientsRes.strings.clients_delete_data_warning.desc(),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
        verifySuspend(VerifyMode.not) { fixture.deleteClient(any()) }
    }

    @Test
    fun `cancelling the deletion dialog leaves the client unchanged`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sutWith(stubDetachedClient())
        sut.uiState.deleteButton.onClick?.invoke()
        val confirmation = sut.uiState.notifications
            .assertSingle<PresentationNotification.Message>()
        sut.uiState.notifications.removeFirst()

        whenn()
        confirmation.tap(ActionType.CANCEL)

        then()
        verifySuspend(VerifyMode.not) { fixture.deleteClient(any()) }
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
        assertFalse(sut.uiState.deleteButton.isLoading)
    }

    @Test
    fun `deletes the integrated client after the owner confirms`() = runUnitTest {
        given()
        val fixture = Fixture(canDeleteIntegrated = true)
        val client = stubIntegratedClient()
        everySuspend { fixture.deleteClient(any()) } returns Unit
        val sut = fixture.sutWith(client)
        sut.uiState.deleteButton.onClick?.invoke()
        val confirmation = sut.uiState.notifications
            .assertSingle<PresentationNotification.Message>()

        whenn()
        confirmation.tap(ActionType.NEGATIVE)

        then()
        verifySuspend { fixture.deleteClient(client) }
        assertEquals(
            listOf<EditClientDestination>(EditClientDestination.Deleted),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `deletes client after confirmation`() = runUnitTest {
        given()
        val fixture = Fixture()
        val client = stubDetachedClient()
        everySuspend { fixture.deleteClient(any()) } returns Unit
        val sut = fixture.sutWith(client)
        sut.uiState.deleteButton.onClick?.invoke()

        whenn()
        sut.uiState.notifications
            .assertSingle<PresentationNotification.Message>()
            .tap(ActionType.NEGATIVE)

        then()
        verifySuspend { fixture.deleteClient(client) }
        assertEquals(
            listOf<EditClientDestination>(EditClientDestination.Deleted),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `plays success haptic when client is deleted`() = runUnitTest {
        given()
        val fixture = Fixture()
        val client = stubDetachedClient()
        everySuspend { fixture.deleteClient(any()) } returns Unit
        val sut = fixture.sutWith(client)
        sut.uiState.deleteButton.onClick?.invoke()

        whenn()
        sut.uiState.notifications
            .assertSingle<PresentationNotification.Message>()
            .tap(ActionType.NEGATIVE)

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when client deletion fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.deleteClient(any()) } throws TestException()
        val sut = fixture.sutWith(stubDetachedClient())
        sut.uiState.deleteButton.onClick?.invoke()

        whenn()
        sut.uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.Message>()
            .single()
            .tap(ActionType.NEGATIVE)

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows mapped error when delete fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.deleteClient(any()) } throws TestException()
        val sut = fixture.sutWith(stubDetachedClient())
        sut.uiState.deleteButton.onClick?.invoke()

        whenn()
        sut.uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.Message>()
            .single()
            .tap(ActionType.NEGATIVE)

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.uiState.deleteButton.isLoading)
    }

    @Test
    fun `shows mapped error when client cannot be loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getClient(any()) } throws TestException()

        whenn()
        fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `explains failed client deletion verification`() = runUnitTest {
        listOf(
            DeleteClient.Error.ConfirmationFailed() to
                ClientsRes.strings.clients_delete_confirmation_failed_error,
        ).forEach { (error, expected) ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.deleteClient(any()) } throws error
            val sut = fixture.sutWith(stubDetachedClient())
            sut.uiState.deleteButton.onClick?.invoke()
            val confirmation = sut.uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.Message>().single()
            sut.uiState.notifications.removeFirst()

            whenn()
            confirmation.tap(ActionType.NEGATIVE)

            then()
            assertEquals(
                listOf(expected.desc()),
                sut.uiState.notifications.presentationNotification
                    .filterIsInstance<PresentationNotification.Message>()
                    .map { it.message },
            )
            assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
            assertTrue(
                sut.uiState.notifications.presentationNotification.none {
                    it is PresentationNotification.SuccessHaptic
                },
            )
        }
    }

    @Test
    fun `keeps missing deletion confirmation errors general`() = runUnitTest {
        listOf(
            DeleteClient.Error.ConfirmationRequired(),
        ).forEach { error ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.deleteClient(any()) } throws error
            val sut = fixture.sutWith(stubDetachedClient())
            sut.uiState.deleteButton.onClick?.invoke()
            val confirmation = sut.uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.Message>().single()
            sut.uiState.notifications.removeFirst()

            whenn()
            confirmation.tap(ActionType.NEGATIVE)

            then()
            fixture.errorMapper.assertMappedSingle(error::class)
        }
    }

    @Test
    fun `shows email taken error on the email field`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editClient(any()) } throws EditClient.Error.EmailTaken()
        val sut = fixture.sutWith(stubDetachedClient())

        whenn()
        sut.saveAction.onClick()

        then()
        assertEquals(
            ClientsRes.strings.clients_email_taken_error.desc(),
            sut.uiState.email.supportingTextRes,
        )
        assertEquals(ValidationState.ERROR, sut.uiState.email.validationState)
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `keeps submit disabled after email taken error`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editClient(any()) } throws EditClient.Error.EmailTaken()
        val sut = fixture.sutWith(stubDetachedClient())

        whenn()
        sut.saveAction.onClick()

        then()
        assertFalse(sut.saveAction.isEnabled)
        assertFalse(sut.saveAction.isLoading)
    }

    @Test
    fun `clears email taken error when email is edited`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.editClient(any()) } throws EditClient.Error.EmailTaken()
        val sut = fixture.sutWith(stubDetachedClient())
        sut.saveAction.onClick()

        whenn()
        (sut.uiState.email as FakeTextFieldState).type("anna.smith@example.com")

        then()
        assertNull(sut.uiState.email.supportingTextRes)
        assertEquals(ValidationState.DEFAULT, sut.uiState.email.validationState)
        assertTrue(sut.saveAction.isEnabled)
    }

    private val EditClientViewModel.saveAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single {
                it.contentDescription ==
                    DesignSystem.strings.action_save.desc()
            }
        }
}
