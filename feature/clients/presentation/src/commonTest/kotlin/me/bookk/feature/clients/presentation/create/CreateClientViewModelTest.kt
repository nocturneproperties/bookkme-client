package me.bookk.feature.clients.presentation.create

import dev.icerock.moko.resources.desc.desc
import dev.mokkery.answering.calls
import dev.mokkery.answering.throws
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.capture.Capture
import dev.mokkery.matcher.capture.capture
import dev.mokkery.matcher.capture.get
import dev.mokkery.mock
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.clients.resources.ClientsRes
import me.bookk.core.presentation.VmArgs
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
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.feature.clients.domain.api.CreateClient
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.presentation.FakeClientsStateFactory
import me.bookk.feature.clients.presentation.FakeValidateEmail
import me.bookk.feature.clients.presentation.FakeValidateName
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class CreateClientViewModelTest {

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
        val createClient = mock<CreateClient>()
        val errorMapper = FakeErrorMapper()
        val created = Capture.slot<Client>()

        fun sut(searchText: String = "") = CreateClientViewModel(
            businessId = businessId,
            searchText = searchText,
            createClient = createClient,
            validateName = FakeValidateName(),
            validateEmail = FakeValidateEmail(),
            stateFactory = FakeClientsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    private fun CreateClientViewModel.fillValidForm(
        phone: String = "+380 50",
        email: String = "",
    ) {
        (uiState.name as FakeTextFieldState).type("Anna")
        (uiState.lastName as FakeTextFieldState).type("Smith")
        (uiState.phone as FakeTextFieldState).type(phone)
        (uiState.email as FakeTextFieldState).type(email)
    }

    @Test
    fun `shows create in the app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(DesignSystem.strings.action_create.desc(), sut.createAction.contentDescription)
    }

    @Test
    fun `shows small app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(TopBarSize.SMALL, sut.uiState.appBar.size)
    }

    @Test
    fun `starts empty without a typed search`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf("", "", ""),
            listOf(sut.uiState.name.text, sut.uiState.lastName.text, sut.uiState.phone.text),
        )
    }

    @Test
    fun `starts with the name typed in the search`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut(searchText = " Anna ")

        then()
        assertEquals(listOf("Anna", ""), listOf(sut.uiState.name.text, sut.uiState.lastName.text))
        assertTrue(sut.uiState.name.isValid)
    }

    @Test
    fun `starts with the last name after the first word of the search`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut(searchText = "Anna Maria  Smith")

        then()
        assertEquals(
            listOf("Anna", "Maria  Smith"),
            listOf(sut.uiState.name.text, sut.uiState.lastName.text),
        )
        assertTrue(sut.uiState.lastName.isValid)
    }

    @Test
    fun `starts with the phone when the search is a phone number`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut(searchText = "+380 (50) 123-45")

        then()
        assertEquals(
            listOf("", "+3805012345"),
            listOf(sut.uiState.name.text, sut.uiState.phone.text),
        )
        assertTrue(sut.uiState.phone.isValid)
    }

    @Test
    fun `disables submit initially`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `enables submit when name last name and phone are valid and email is empty`() =
        runUnitTest {
            given()
            val sut = Fixture().sut()

            whenn()
            sut.fillValidForm()

            then()
            assertTrue(sut.createAction.isEnabled)
        }

    @Test
    fun `marks the phone as optional`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            ClientsRes.strings.clients_optional_placeholder.desc(),
            sut.uiState.phone.placeholder,
        )
    }

    @Test
    fun `explains under the contacts that a phone, email or telegram is required`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(ClientsRes.strings.clients_contact_footer.desc(), sut.uiState.contactFooter)
    }

    @Test
    fun `enables submit with an email and no phone`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.fillValidForm(phone = "", email = "anna@example.com")

        then()
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `keeps submit disabled without a phone, an email or a telegram username`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.fillValidForm(phone = "")

        then()
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `enables submit with only a telegram username`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.fillValidForm(phone = "")
        (sut.uiState.telegram as FakeTextFieldState).type("@anna_smith")

        then()
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `creates the client with the typed telegram username`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createClient(capture(fixture.created)) } calls
            { (client: Client) -> client }
        val sut = fixture.sut()
        sut.fillValidForm()
        (sut.uiState.telegram as FakeTextFieldState).type("@anna_smith")

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals("@anna_smith", fixture.created.get().telegramUsername)
    }

    @Test
    fun `keeps submit disabled with invalid email`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.fillValidForm(email = "not-an-email")

        then()
        assertFalse(sut.uiState.email.isValid)
        assertFalse(sut.createAction.isEnabled)
    }

    @Test
    fun `enables submit with a name and a phone but no last name`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.fillValidForm()

        whenn()
        (sut.uiState.lastName as FakeTextFieldState).type("")

        then()
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `enables submit with a one letter last name`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        sut.fillValidForm()

        whenn()
        (sut.uiState.lastName as FakeTextFieldState).type("S")

        then()
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `enables submit for a name typed in the search once a phone is added`() = runUnitTest {
        given()
        val sut = Fixture().sut(searchText = "Anna")

        whenn()
        (sut.uiState.phone as FakeTextFieldState).type("+380 50")

        then()
        assertTrue(sut.createAction.isEnabled)
    }

    @Test
    fun `marks the last name as optional`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            ClientsRes.strings.clients_optional_placeholder.desc(),
            sut.uiState.lastName.placeholder,
        )
    }

    @Test
    fun `strips non digit characters from phone`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        (sut.uiState.phone as FakeTextFieldState).type("+38 (050) 12")

        then()
        assertEquals("+3805012", sut.uiState.phone.text)
    }

    @Test
    fun `creates detached client and navigates to its details`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createClient(capture(fixture.created)) } calls
            { (client: Client) -> client }
        val sut = fixture.sut()
        sut.fillValidForm(email = "anna@example.com")

        whenn()
        sut.createAction.onClick()

        then()
        val client = assertIs<Client.Detached>(fixture.created.get())
        assertEquals("Anna", client.name)
        assertEquals("Smith", client.lastName)
        assertEquals("+38050", client.phone)
        assertEquals("anna@example.com", client.email)
        assertEquals(fixture.businessId, client.businessId)
        assertEquals(
            listOf<CreateClientDestination>(
                CreateClientDestination.Details(client.id, client.fullName),
            ),
            sut.uiState.navigation.navigationDestination,
        )
        assertFalse(sut.createAction.isLoading)
    }

    @Test
    fun `plays success haptic when client is created`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createClient(any()) } calls { (client: Client) -> client }
        val sut = fixture.sut()
        sut.fillValidForm()

        whenn()
        sut.createAction.onClick()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.SuccessHaptic>()
    }

    @Test
    fun `does not play success haptic when client creation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createClient(any()) } throws TestException()
        val sut = fixture.sut()
        sut.fillValidForm()

        whenn()
        sut.createAction.onClick()

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows mapped error when creation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createClient(any()) } throws TestException()
        val sut = fixture.sut()
        sut.fillValidForm()

        whenn()
        sut.createAction.onClick()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
        assertFalse(sut.createAction.isLoading)
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<CreateClientDestination>(CreateClientDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows email taken error on the email field`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createClient(any()) } throws CreateClient.Error.EmailTaken()
        val sut = fixture.sut()
        sut.fillValidForm(email = "anna@example.com")

        whenn()
        sut.createAction.onClick()

        then()
        assertEquals(
            ClientsRes.strings.clients_email_taken_error.desc(),
            sut.uiState.email.supportingTextRes,
        )
        assertEquals(ValidationState.ERROR, sut.uiState.email.validationState)
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `shows clients limit message when the business has the maximum number of clients`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.createClient(any()) } throws
                CreateClient.Error.ClientsLimitReached()
            val sut = fixture.sut()
            sut.fillValidForm(email = "anna@example.com")

            whenn()
            sut.createAction.onClick()

            then()
            val message =
                sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
            assertEquals(
                ClientsRes.strings.clients_create_limit_reached_error.desc(),
                message.message,
            )
            assertEquals(ValidationState.DEFAULT, sut.uiState.email.validationState)
            assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
        }

    @Test
    fun `keeps submit disabled after email taken error`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createClient(any()) } throws CreateClient.Error.EmailTaken()
        val sut = fixture.sut()
        sut.fillValidForm(email = "anna@example.com")

        whenn()
        sut.createAction.onClick()

        then()
        assertFalse(sut.createAction.isEnabled)
        assertFalse(sut.createAction.isLoading)
    }

    @Test
    fun `clears email taken error when email is edited`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createClient(any()) } throws CreateClient.Error.EmailTaken()
        val sut = fixture.sut()
        sut.fillValidForm(email = "anna@example.com")
        sut.createAction.onClick()

        whenn()
        (sut.uiState.email as FakeTextFieldState).type("anna.smith@example.com")

        then()
        assertNull(sut.uiState.email.supportingTextRes)
        assertEquals(ValidationState.DEFAULT, sut.uiState.email.validationState)
        assertTrue(sut.createAction.isEnabled)
    }

    private val CreateClientViewModel.createAction: AppBarActionState
        get() {
            return uiState.appBar.actions.items.single {
                it.contentDescription ==
                    DesignSystem.strings.action_create.desc()
            }
        }
}
