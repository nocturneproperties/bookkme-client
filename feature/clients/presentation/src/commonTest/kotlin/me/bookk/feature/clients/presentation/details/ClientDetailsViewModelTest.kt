package me.bookk.feature.clients.presentation.details

import dev.icerock.moko.resources.desc.desc
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import library.device.api.DeviceFacade
import me.bookk.android.feature.clients.resources.ClientsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.feature.clients.domain.api.GetClient
import me.bookk.feature.clients.domain.api.GetClientsPermissions
import me.bookk.feature.clients.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.clients.domain.api.SetClientSuspended
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.domain.api.entity.ClientsPermissions
import me.bookk.feature.clients.presentation.FakeClientsStateFactory
import me.bookk.feature.clients.presentation.stubDetachedClient
import me.bookk.feature.clients.presentation.stubIntegratedClient
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ClientDetailsViewModelTest {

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
        canEdit: Boolean = true,
        cachedPermissions: ClientsPermissions? = null,
        canViewAppointments: Boolean = false,
    ) {
        val businessId = Uuid.random()
        val id = Uuid.random()
        val client = MutableStateFlow<Client?>(null)
        val getClient = mock<GetClient> {
            every { flow(id) } returns client
            everySuspend { refresh(any(), any()) } returns Unit
        }
        val currentBusinessId = MutableStateFlow<Uuid?>(businessId)
        val observeCurrentBusinessId = mock<ObserveCurrentBusinessId> {
            every { invoke() } returns currentBusinessId
        }
        val getClientsPermissions = mock<GetClientsPermissions> {
            every { snapshot() } returns cachedPermissions
            everySuspend { invoke(any()) } returns
                ClientsPermissions(
                    canEdit = canEdit,
                    canDeleteDetached = false,
                    canDeleteIntegrated = false,
                    canViewAppointments = canViewAppointments,
                )
        }
        val setClientSuspended = mock<SetClientSuspended>()
        val device = mock<DeviceFacade> {
            every { dial(any()) } returns Unit
            every { mail(any()) } returns Unit
            every { openUrlPreview(any()) } returns Unit
        }
        val errorMapper = FakeErrorMapper()

        fun storedClient(
            name: String = "Anna",
            phone: String? = "+380501234567",
            email: String? = "anna@example.com",
            description: String? = null,
            telegramUsername: String? = null,
            suspendedAt: Instant? = null,
        ) = stubDetachedClient(
            id = id,
            businessId = businessId,
            name = name,
            phone = phone,
            email = email,
            description = description,
            telegramUsername = telegramUsername,
            suspendedAt = suspendedAt,
        )

        fun stubSavedSuspension() {
            everySuspend { setClientSuspended(businessId, id, any()) } calls {
                val suspended = it.arg<Boolean>(2)
                storedClient(suspendedAt = suspensionTime.takeIf { suspended })
                    .also { saved -> client.value = saved }
            }
        }

        fun sut(name: String = "Passed Name") = ClientDetailsViewModel(
            id = id,
            name = name,
            getClient = getClient,
            observeCurrentBusinessId = observeCurrentBusinessId,
            getClientsPermissions = getClientsPermissions,
            setClientSuspended = setClientSuspended,
            device = device,
            stateFactory = FakeClientsStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    @Test
    fun `shows the edit action from cached permissions before the client loads`() = runUnitTest {
        given()
        val fixture =
            Fixture(
                cachedPermissions = ClientsPermissions(
                    canEdit = true,
                    canDeleteDetached = false,
                    canDeleteIntegrated = false,
                    canViewAppointments = false,
                ),
            )
        everySuspend { fixture.getClientsPermissions(any()) } calls { awaitCancellation() }

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(1, sut.uiState.appBar.actions.items.size)
    }

    @Test
    fun `shows passed name as title before client loads`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut(name = "Anna Smith")

        then()
        assertEquals("Anna Smith".desc(), sut.uiState.appBar.title)
    }

    @Test
    fun `replaces passed name with loaded client name`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut(name = "Old Name")

        whenn()
        fixture.client.value = fixture.storedClient(name = "Anna")

        then()
        assertEquals("Anna Smith".desc(), sut.uiState.appBar.title)
    }

    @Test
    fun `renders client name and contact lines`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value =
            fixture.storedClient(name = "Anna", description = "VIP")

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("Anna Smith".desc(), sut.uiState.appBar.title)
        assertEquals(
            listOf(
                ClientsRes.strings.clients_create_phone.desc(),
                ClientsRes.strings.clients_create_email.desc(),
                ClientsRes.strings.clients_details_description.desc(),
            ),
            sut.uiState.infoSections.items.map { it.title },
        )
    }

    @Test
    fun `hides phone line of client without phone`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(phone = " ")

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(
            sut.uiState.infoSections.items.none {
                it.title == ClientsRes.strings.clients_create_phone.desc()
            },
        )
    }

    @Test
    fun `hides email line of client without email`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(email = null)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(
            sut.uiState.infoSections.items.none {
                it.title == ClientsRes.strings.clients_create_email.desc()
            },
        )
    }

    @Test
    fun `hides description line of client without description`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(description = "")

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(
            sut.uiState.infoSections.items.none {
                it.title == ClientsRes.strings.clients_details_description.desc()
            },
        )
    }

    @Test
    fun `shows appointment history in the activity section to a user who can view appointments`() =
        runUnitTest {
            given()
            val fixture = Fixture(canViewAppointments = true)
            fixture.client.value = fixture.storedClient()

            whenn()
            val sut = fixture.sut()

            then()
            assertEquals(
                listOf(ClientsRes.strings.clients_details_appointment_history.desc()),
                sut.uiState.activity.map { it.title },
            )
        }

    @Test
    fun `keeps appointment history out of the info lines`() = runUnitTest {
        given()
        val fixture = Fixture(canViewAppointments = true)
        fixture.client.value = fixture.storedClient(phone = null, email = null)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.infoSections.items.isEmpty())
    }

    @Test
    fun `hides the activity section from a user who cannot view appointments`() = runUnitTest {
        given()
        val fixture = Fixture(canViewAppointments = false)
        fixture.client.value = fixture.storedClient()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.activity.isEmpty())
    }

    @Test
    fun `hides the activity section while the client is loading`() = runUnitTest {
        given()
        val fixture = Fixture(canViewAppointments = true)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.activity.isEmpty())
    }

    @Test
    fun `opens the appointment history of the client from the activity section`() = runUnitTest {
        given()
        val fixture = Fixture(canViewAppointments = true)
        fixture.client.value = fixture.storedClient()
        val sut = fixture.sut()

        whenn()
        sut.uiState.activity.single().onClick()

        then()
        assertEquals(
            listOf<ClientDetailsDestination>(
                ClientDetailsDestination.AppointmentHistory(fixture.businessId, fixture.id),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows a banner instead of a full error when only the activity section is shown`() =
        runUnitTest {
            given()
            val fixture = Fixture(canViewAppointments = true)
            fixture.client.value = fixture.storedClient(phone = null, email = null)
            everySuspend { fixture.getClient.refresh(any(), any()) } throws TestException()

            whenn()
            val sut = fixture.sut()

            then()
            assertNotNull(sut.uiState.infoSections.bannerError)
            assertNull(sut.uiState.infoSections.errorState)
        }

    @Test
    fun `dials client phone on phone line click`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(phone = "+380501")
        val sut = fixture.sut()

        whenn()
        sut.uiState.infoSections.items[0].onClick?.invoke()

        then()
        verify { fixture.device.dial("+380501") }
    }

    @Test
    fun `mails client on email line click`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(email = "a@b.c")
        val sut = fixture.sut()

        whenn()
        sut.uiState.infoSections.items[1].onClick?.invoke()

        then()
        verify { fixture.device.mail("a@b.c") }
    }

    @Test
    fun `keeps email line on a single line`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(email = "a@b.c")

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.infoSections.items[1].isSingleLine)
    }

    @Test
    fun `lets description line wrap`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(description = "VIP")

        whenn()
        val sut = fixture.sut()

        then()
        val line = sut.uiState.infoSections.items.single {
            it.title == ClientsRes.strings.clients_details_description.desc()
        }
        assertFalse(line.isSingleLine)
    }

    @Test
    fun `shows telegram username of client who has one`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(telegramUsername = "anna_s")

        whenn()
        val sut = fixture.sut()

        then()
        val line = sut.uiState.infoSections.items.single {
            it.title == ClientsRes.strings.clients_details_telegram.desc()
        }
        assertEquals("@anna_s".desc(), line.value)
        assertTrue(line.isSingleLine)
    }

    @Test
    fun `hides telegram line of client without telegram username`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(telegramUsername = null)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(
            sut.uiState.infoSections.items.none {
                it.title == ClientsRes.strings.clients_details_telegram.desc()
            },
        )
    }

    @Test
    fun `opens telegram chat on telegram line click`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(telegramUsername = "anna_s")
        val sut = fixture.sut()

        whenn()
        sut.uiState.infoSections.items.single {
            it.title == ClientsRes.strings.clients_details_telegram.desc()
        }.onClick?.invoke()

        then()
        verify { fixture.device.openUrlPreview("https://t.me/anna_s") }
    }

    @Test
    fun `re-renders when the stored client changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(name = "Anna")
        val sut = fixture.sut()

        whenn()
        fixture.client.value = fixture.storedClient(name = "Maria")

        then()
        assertEquals("Maria Smith".desc(), sut.uiState.appBar.title)
    }

    @Test
    fun `shows mapped error when client cannot be loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getClient.flow(any()) } returns failOnceThenSuspend()

        whenn()
        fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows the edit action for a user who can edit clients`() = runUnitTest {
        given()
        val fixture = Fixture(canEdit = true)
        fixture.client.value = fixture.storedClient()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(1, sut.uiState.appBar.actions.items.size)
    }

    @Test
    fun `hides the edit action for a user who cannot edit clients`() = runUnitTest {
        given()
        val fixture = Fixture(canEdit = false)
        fixture.client.value = fixture.storedClient()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.appBar.actions.items.isEmpty())
    }

    @Test
    fun `hides the edit action while the client is loading`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.appBar.actions.items.isEmpty())
    }

    @Test
    fun `navigates to edit on edit action`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient()
        val sut = fixture.sut()

        whenn()
        sut.uiState.appBar.actions.items.single().onClick()

        then()
        assertEquals(
            listOf<ClientDetailsDestination>(ClientDetailsDestination.Edit(fixture.id)),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `refreshes the client in the current business on open`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getClient.refresh(fixture.businessId, fixture.id) }
    }

    @Test
    fun `does not show a stored client of another business`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = stubDetachedClient(id = fixture.id, businessId = Uuid.random())

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.infoSections.items.isEmpty())
        assertTrue(sut.uiState.appBar.actions.items.isEmpty())
    }

    @Test
    fun `leaves the client when the current business changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient()
        val sut = fixture.sut()

        whenn()
        fixture.currentBusinessId.value = Uuid.random()

        then()
        assertTrue(sut.uiState.infoSections.items.isEmpty())
        assertEquals("".desc(), sut.uiState.appBar.title)
        assertTrue(sut.uiState.appBar.actions.items.isEmpty())
        assertEquals(
            listOf<ClientDetailsDestination>(ClientDetailsDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `refreshes the client again on pull to refresh`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.refresh.onRefresh()

        then()
        verifySuspend(VerifyMode.exactly(2)) {
            fixture.getClient.refresh(fixture.businessId, fixture.id)
        }
    }

    @Test
    fun `shows the refresh indicator while pulling to refresh`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        val refreshed = CompletableDeferred<Unit>()
        everySuspend { fixture.getClient.refresh(any(), any()) } calls { refreshed.await() }

        whenn()
        sut.uiState.refresh.onRefresh()

        then()
        assertTrue(sut.uiState.refresh.isRefreshing)
        refreshed.complete(Unit)
        assertFalse(sut.uiState.refresh.isRefreshing)
    }

    @Test
    fun `shows that the client was deleted when it no longer exists`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient()
        everySuspend { fixture.getClient.refresh(any(), any()) } throws GetClient.Error.NotFound()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.infoSections.items.isEmpty())
        assertFalse(sut.uiState.infoSections.isInitialLoading)
        assertEquals(
            ClientsRes.strings.clients_details_deleted.desc(),
            sut.uiState.infoSections.emptyState?.label,
        )
        assertEquals("".desc(), sut.uiState.appBar.title)
        assertTrue(sut.uiState.appBar.actions.items.isEmpty())
    }

    @Test
    fun `hides the activity section of a deleted client`() = runUnitTest {
        given()
        val fixture = Fixture(canViewAppointments = true)
        fixture.client.value = fixture.storedClient()
        everySuspend { fixture.getClient.refresh(any(), any()) } throws GetClient.Error.NotFound()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.activity.isEmpty())
    }

    @Test
    fun `shows a retry error when the client is not stored and cannot be loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getClient.refresh(any(), any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertNotNull(sut.uiState.infoSections.errorState)
        assertNull(sut.uiState.infoSections.bannerError)
    }

    @Test
    fun `retries the refresh from the error`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getClient.refresh(any(), any()) } throws TestException()
        val sut = fixture.sut()
        everySuspend { fixture.getClient.refresh(any(), any()) } returns Unit

        whenn()
        sut.uiState.infoSections.errorState?.onRetryClick?.invoke()

        then()
        assertNull(sut.uiState.infoSections.errorState)
        verifySuspend(VerifyMode.exactly(2)) {
            fixture.getClient.refresh(fixture.businessId, fixture.id)
        }
    }

    @Test
    fun `keeps the stored client and shows a banner when the refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(name = "Anna", description = "VIP")
        everySuspend { fixture.getClient.refresh(any(), any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("Anna Smith".desc(), sut.uiState.appBar.title)
        assertEquals(3, sut.uiState.infoSections.items.size)
        assertNotNull(sut.uiState.infoSections.bannerError)
        assertNull(sut.uiState.infoSections.errorState)
    }

    @Test
    fun `shows a suspended client as suspended`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(suspendedAt = suspensionTime)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.suspension.isVisible)
        assertTrue(sut.uiState.suspension.isChecked)
        assertTrue(sut.uiState.suspension.isEnabled)
    }

    @Test
    fun `shows a client who can book online as not suspended`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(suspendedAt = null)

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.suspension.isVisible)
        assertFalse(sut.uiState.suspension.isChecked)
    }

    @Test
    fun `offers to suspend a client who has an account`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = stubIntegratedClient(
            id = fixture.id,
            businessId = fixture.businessId,
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.suspension.isVisible)
    }

    @Test
    fun `hides the suspension from a user who cannot edit clients`() = runUnitTest {
        given()
        val fixture = Fixture(canEdit = false)
        fixture.client.value = fixture.storedClient(suspendedAt = suspensionTime)

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.suspension.isVisible)
    }

    @Test
    fun `hides the suspension while the client is loading`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.suspension.isVisible)
    }

    @Test
    fun `hides the suspension of a deleted client`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient()
        everySuspend { fixture.getClient.refresh(any(), any()) } throws GetClient.Error.NotFound()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.suspension.isVisible)
    }

    @Test
    fun `shows a banner instead of a full error when only the suspension is shown`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(phone = null, email = null)
        everySuspend { fixture.getClient.refresh(any(), any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertNotNull(sut.uiState.infoSections.bannerError)
        assertNull(sut.uiState.infoSections.errorState)
    }

    @Test
    fun `suspends the client at once on tap`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient()
        fixture.stubSavedSuspension()
        val sut = fixture.sut()

        whenn()
        sut.uiState.suspension.onCheckedChange?.invoke(true)

        then()
        verifySuspend { fixture.setClientSuspended(fixture.businessId, fixture.id, true) }
        assertTrue(sut.uiState.suspension.isChecked)
        assertTrue(sut.uiState.suspension.isEnabled)
    }

    @Test
    fun `clears the suspension at once on tap`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(suspendedAt = suspensionTime)
        fixture.stubSavedSuspension()
        val sut = fixture.sut()

        whenn()
        sut.uiState.suspension.onCheckedChange?.invoke(false)

        then()
        verifySuspend { fixture.setClientSuspended(fixture.businessId, fixture.id, false) }
        assertFalse(sut.uiState.suspension.isChecked)
    }

    @Test
    fun `plays success haptic when the suspension is saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient()
        fixture.stubSavedSuspension()
        val sut = fixture.sut()

        whenn()
        sut.uiState.suspension.onCheckedChange?.invoke(true)

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.SuccessHaptic>()
    }

    @Test
    fun `shows the new value and takes no taps while the suspension is saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient()
        everySuspend { fixture.setClientSuspended(any(), any(), any()) } calls {
            awaitCancellation()
        }
        val sut = fixture.sut()

        whenn()
        sut.uiState.suspension.onCheckedChange?.invoke(true)

        then()
        assertTrue(sut.uiState.suspension.isChecked)
        assertFalse(sut.uiState.suspension.isEnabled)
    }

    @Test
    fun `keeps the new value when the client is refreshed while it is saved`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(name = "Anna")
        everySuspend { fixture.setClientSuspended(any(), any(), any()) } calls {
            awaitCancellation()
        }
        val sut = fixture.sut()
        sut.uiState.suspension.onCheckedChange?.invoke(true)

        whenn()
        fixture.client.value = fixture.storedClient(name = "Maria")

        then()
        assertEquals("Maria Smith".desc(), sut.uiState.appBar.title)
        assertTrue(sut.uiState.suspension.isChecked)
    }

    @Test
    fun `restores the saved value and shows the error when saving fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient(suspendedAt = suspensionTime)
        everySuspend { fixture.setClientSuspended(any(), any(), any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.uiState.suspension.onCheckedChange?.invoke(false)

        then()
        assertTrue(sut.uiState.suspension.isChecked)
        assertTrue(sut.uiState.suspension.isEnabled)
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertEquals(1, sut.uiState.notifications.presentationNotification.size)
    }

    @Test
    fun `does not play success haptic when saving the suspension fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient()
        everySuspend { fixture.setClientSuspended(any(), any(), any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.uiState.suspension.onCheckedChange?.invoke(true)

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification
                .none { it is PresentationNotification.SuccessHaptic },
        )
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.client.value = fixture.storedClient()
        val sut = fixture.sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<ClientDetailsDestination>(ClientDetailsDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    private companion object {
        val suspensionTime = Instant.fromEpochMilliseconds(1_800_000_000_000)
    }
}
