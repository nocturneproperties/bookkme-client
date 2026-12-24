package me.bookk.feature.services.presentation.service.list

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.toStringDesc
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.designsystem.test.tap
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.feature.services.domain.api.GetServicesPermissions
import me.bookk.feature.services.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.services.domain.api.entity.ServicesPermissions
import me.bookk.feature.services.domain.api.group.GetServiceGroups
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import me.bookk.feature.services.domain.api.service.DeleteService
import me.bookk.feature.services.domain.api.service.GetServices
import me.bookk.feature.services.domain.api.service.entity.Service
import me.bookk.feature.services.presentation.FakeServicesStateFactory
import me.bookk.feature.services.presentation.stubGroup
import me.bookk.feature.services.presentation.stubService
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.uuid.Uuid

class ServiceListViewModelTest {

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
        permissions: ServicesPermissions = ServicesPermissions(canEdit = true, canDelete = true),
        cachedPermissions: ServicesPermissions? = null,
    ) {
        val businessId = Uuid.random()
        val services = MutableStateFlow<List<Service>>(emptyList())
        val currentBusinessId = MutableStateFlow<Uuid?>(businessId)
        val getServices = mock<GetServices> {
            every { flow() } returns services
            everySuspend { refresh(any()) } returns emptyList()
        }
        val groups = MutableStateFlow<List<ServiceGroup>>(emptyList())
        val getServiceGroups = mock<GetServiceGroups> {
            every { flow() } returns groups
        }
        val deleteService = mock<DeleteService>()
        val observeCurrentBusinessId = mock<ObserveCurrentBusinessId> {
            every { invoke() } returns currentBusinessId
        }
        val getServicesPermissions = mock<GetServicesPermissions> {
            everySuspend { invoke(any()) } returns permissions
            every { snapshot() } returns cachedPermissions
        }
        val errorMapper = FakeErrorMapper()

        fun sut() = ServiceListViewModel(
            getServices = getServices,
            getServiceGroups = getServiceGroups,
            deleteService = deleteService,
            observeCurrentBusinessId = observeCurrentBusinessId,
            getServicesPermissions = getServicesPermissions,
            stateFactory = FakeServicesStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    @Test
    fun `shows the add action from cached permissions before they load`() = runUnitTest {
        given()
        val fixture =
            Fixture(cachedPermissions = ServicesPermissions(canEdit = true, canDelete = true))
        everySuspend { fixture.getServicesPermissions(any()) } calls { awaitCancellation() }

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(1, sut.uiState.appBar.actions.items.size)
    }

    @Test
    fun `drops the cached add action when the loaded permissions forbid editing`() = runUnitTest {
        given()
        val fixture =
            Fixture(
                permissions = ServicesPermissions(canEdit = false, canDelete = false),
                cachedPermissions = ServicesPermissions(canEdit = true, canDelete = true),
            )

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.appBar.actions.items.isEmpty())
    }

    @Test
    fun `refreshes services of current business on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getServices.refresh(fixture.businessId) }
    }

    @Test
    fun `shows a small app bar`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(TopBarSize.SMALL, sut.uiState.appBar.size)
    }

    @Test
    fun `groups services by their group`() = runUnitTest {
        given()
        val fixture = Fixture()
        val hair = stubGroup("Hair")
        val nails = stubGroup("Nails")
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.services.value = listOf(
            stubService("Cut", hair),
            stubService("Manicure", nails),
            stubService("Color", hair),
        )

        then()
        val sections = sut.uiState.services.items
        assertEquals(listOf("Hair", "Nails"), sections.map { it.name })
        assertEquals(listOf("Cut", "Color"), sections[0].items.map { it.title })
    }

    @Test
    fun `filters services by search query and drops empty groups`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(
            stubService("Cut", stubGroup("Hair")),
            stubService("Manicure", stubGroup("Nails")),
        )

        whenn()
        (sut.uiState.searchField as FakeTextFieldState).type("mani")

        then()
        assertEquals(listOf("Nails"), sut.uiState.services.items.map { it.name })
    }

    @Test
    fun `navigates to edit service on item click`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(service)
        val section = sut.uiState.services.items.single()

        whenn()
        assertNotNull(section.onItemClick).invoke(section.items.single())

        then()
        assertEquals(
            listOf<ServiceListDestination>(ServiceListDestination.EditService(service.id)),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `does not offer editing for a user who cannot edit services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = false, canDelete = true))
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.services.value = listOf(stubService())

        then()
        assertNull(sut.uiState.services.items.single().onItemClick)
    }

    @Test
    fun `does not offer editing before permissions are loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        val permissions = CompletableDeferred<ServicesPermissions>()
        everySuspend { fixture.getServicesPermissions(any()) } calls { permissions.await() }
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.services.value = listOf(stubService())

        then()
        assertNull(sut.uiState.services.items.single().onItemClick)
    }

    @Test
    fun `offers editing on already rendered services once the permission arrives`() = runUnitTest {
        given()
        val fixture = Fixture()
        val permissions = CompletableDeferred<ServicesPermissions>()
        everySuspend { fixture.getServicesPermissions(any()) } calls { permissions.await() }
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(stubService())

        whenn()
        permissions.complete(ServicesPermissions(canEdit = true, canDelete = false))

        then()
        assertNotNull(sut.uiState.services.items.single().onItemClick)
    }

    @Test
    fun `shows duration and price of each service`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService().copy(duration = 45.minutes)
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.services.value = listOf(service)

        then()
        assertEquals(
            ServicesRes.strings.services_list_details.format(
                45.minutes.toStringDesc(),
                service.price.toString(),
            ),
            sut.uiState.services.items.single().items.single().details,
        )
    }

    @Test
    fun `marks a service hidden from clients as staff only`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.services.value = listOf(stubService().copy(isAvailable = false))

        then()
        assertEquals(
            ServicesRes.strings.services_staff_only.desc(),
            sut.uiState.services.items.single().items.single().badge,
        )
    }

    @Test
    fun `does not mark a service visible to clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.services.value = listOf(stubService())

        then()
        assertNull(sut.uiState.services.items.single().items.single().badge)
    }

    @Test
    fun `counts the services of each group`() = runUnitTest {
        given()
        val fixture = Fixture()
        val hair = stubGroup("Hair")
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.services.value = listOf(stubService("Cut", hair), stubService("Color", hair))

        then()
        assertEquals("2", sut.uiState.services.items.single().serviceCount)
    }

    @Test
    fun `counts only the matching services of a group while searching`() = runUnitTest {
        given()
        val fixture = Fixture()
        val hair = stubGroup("Hair")
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(stubService("Cut", hair), stubService("Color", hair))

        whenn()
        (sut.uiState.searchField as FakeTextFieldState).type("col")

        then()
        assertEquals("1", sut.uiState.services.items.single().serviceCount)
    }

    @Test
    fun `summarises how many service groups the business has`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.groups.value = listOf(stubGroup("Hair"), stubGroup("Nails"))

        then()
        assertEquals(ServicesRes.strings.services_groups_count.format(2), sut.uiState.groupsSummary)
    }

    @Test
    fun `shows no group summary for a business without groups`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.uiState.groupsSummary)
    }

    @Test
    fun `deletes service after confirmation`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        everySuspend { fixture.deleteService(any()) } returns Unit
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(service)
        val section = sut.uiState.services.items.single()
        assertNotNull(section.onItemDeleteClick).invoke(section.items.single())

        whenn()
        sut.uiState.notifications
            .assertSingle<PresentationNotification.Message>()
            .tap(ActionType.NEGATIVE)

        then()
        verifySuspend { fixture.deleteService(service) }
        assertFalse(sut.uiState.refreshState.isRefreshing)
    }

    @Test
    fun `plays success haptic when service is deleted`() = runUnitTest {
        given()
        val fixture = Fixture()
        val service = stubService()
        everySuspend { fixture.deleteService(any()) } returns Unit
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(service)
        val section = sut.uiState.services.items.single()
        assertNotNull(section.onItemDeleteClick).invoke(section.items.single())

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
    fun `does not play success haptic when service deletion fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.deleteService(any()) } throws TestException()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(stubService())
        val section = sut.uiState.services.items.single()
        assertNotNull(section.onItemDeleteClick).invoke(section.items.single())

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
        everySuspend { fixture.deleteService(any()) } throws TestException()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(stubService())
        val section = sut.uiState.services.items.single()
        assertNotNull(section.onItemDeleteClick).invoke(section.items.single())

        whenn()
        sut.uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.Message>()
            .single()
            .tap(ActionType.NEGATIVE)

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows the add action for a user who can edit services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = true, canDelete = false))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(1, sut.uiState.appBar.actions.items.size)
    }

    @Test
    fun `hides the add action for a user who cannot edit services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = false, canDelete = true))

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.appBar.actions.items.isEmpty())
    }

    @Test
    fun `offers delete for a user who can delete services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = false, canDelete = true))
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.services.value = listOf(stubService())

        then()
        assertNotNull(sut.uiState.services.items.single().onItemDeleteClick)
    }

    @Test
    fun `does not offer delete for a user who cannot delete services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = true, canDelete = false))
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.services.value = listOf(stubService())

        then()
        assertNull(sut.uiState.services.items.single().onItemDeleteClick)
    }

    @Test
    fun `offers delete on already rendered services once the permission arrives`() = runUnitTest {
        given()
        val fixture = Fixture()
        val permissions = CompletableDeferred<ServicesPermissions>()
        everySuspend { fixture.getServicesPermissions(any()) } calls { permissions.await() }
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(stubService())

        whenn()
        permissions.complete(ServicesPermissions(canEdit = false, canDelete = true))

        then()
        assertNotNull(sut.uiState.services.items.single().onItemDeleteClick)
    }

    @Test
    fun `ignores a stale permission result after the business changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val firstBusinessPermissions = CompletableDeferred<ServicesPermissions>()
        val secondBusinessId = Uuid.random()
        everySuspend { fixture.getServicesPermissions(fixture.businessId) } calls
            {
                firstBusinessPermissions.await()
            }
        everySuspend { fixture.getServicesPermissions(secondBusinessId) } returns
            ServicesPermissions(canEdit = false, canDelete = false)
        val sut = fixture.sut()
        fixture.currentBusinessId.value = secondBusinessId

        whenn()
        firstBusinessPermissions.complete(ServicesPermissions(canEdit = true, canDelete = true))

        then()
        assertTrue(sut.uiState.appBar.actions.items.isEmpty())
    }

    @Test
    fun `navigates to add service for current business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.appBar.actions.items.single().onClick()

        then()
        assertEquals(
            listOf<ServiceListDestination>(ServiceListDestination.AddService(fixture.businessId)),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `navigates to groups from groups section`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.groupsSection.onClick()

        then()
        assertEquals(
            listOf<ServiceListDestination>(ServiceListDestination.ServiceGroups),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `reloads when business changes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val other = Uuid.random()
        fixture.sut()

        whenn()
        fixture.currentBusinessId.value = other

        then()
        verifySuspend { fixture.getServices.refresh(other) }
    }

    @Test
    fun `shows mapped error when service observation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getServices.flow() } returns failOnceThenSuspend()

        whenn()
        fixture.sut()

        then()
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
            listOf<ServiceListDestination>(ServiceListDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }
}
