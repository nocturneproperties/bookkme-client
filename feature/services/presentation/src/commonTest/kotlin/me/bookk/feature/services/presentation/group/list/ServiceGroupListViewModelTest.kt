package me.bookk.feature.services.presentation.group.list

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.capture.Capture
import dev.mokkery.matcher.capture.capture
import dev.mokkery.matcher.capture.get
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.error.PresentationNotification.InputMessage
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.add
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.designsystem.test.tap
import me.bookk.feature.services.domain.api.GetServicesPermissions
import me.bookk.feature.services.domain.api.ObserveCurrentBusinessId
import me.bookk.feature.services.domain.api.entity.ServicesPermissions
import me.bookk.feature.services.domain.api.group.CreateServiceGroup
import me.bookk.feature.services.domain.api.group.DeleteServiceGroup
import me.bookk.feature.services.domain.api.group.GetServiceGroups
import me.bookk.feature.services.domain.api.group.RenameServiceGroup
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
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
import kotlin.uuid.Uuid

class ServiceGroupListViewModelTest {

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
        val groups = MutableStateFlow<List<ServiceGroup>>(emptyList())
        val getServiceGroups = mock<GetServiceGroups> {
            every { flow() } returns groups
            everySuspend { refresh(any()) } returns emptyList()
        }
        val services = MutableStateFlow<List<Service>>(emptyList())
        val getServices = mock<GetServices> {
            every { flow() } returns services
        }
        val deleteServiceGroup = mock<DeleteServiceGroup>()
        val renameServiceGroup = mock<RenameServiceGroup>()
        val createServiceGroup = mock<CreateServiceGroup>()
        val created = Capture.slot<ServiceGroup>()
        val observeCurrentBusinessId = mock<ObserveCurrentBusinessId> {
            every { invoke() } returns MutableStateFlow<Uuid?>(businessId)
        }
        val getServicesPermissions = mock<GetServicesPermissions> {
            everySuspend { invoke(any()) } returns permissions
            every { snapshot() } returns cachedPermissions
        }
        val errorMapper = FakeErrorMapper()

        fun sut(isPicker: Boolean = false) = ServiceGroupListViewModel(
            isPicker = isPicker,
            getServiceGroups = getServiceGroups,
            getServices = getServices,
            deleteServiceGroup = deleteServiceGroup,
            renameServiceGroup = renameServiceGroup,
            createServiceGroup = createServiceGroup,
            observeCurrentBusinessId = observeCurrentBusinessId,
            getServicesPermissions = getServicesPermissions,
            stateFactory = FakeServicesStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    private fun ServiceGroupListViewModel.submitGroupName(name: String) {
        uiState.appBar.actions.items.single().onClick()
        val dialog = uiState.notifications.assertSingle<PresentationNotification.InputMessage>()
        uiState.notifications.removeFirst()
        dialog.onConfirm(name)
    }

    private fun ServiceGroupListViewModel.openRenameDialog(): InputMessage {
        assertNotNull(uiState.groups.items.single().onRenameClick).invoke()
        val dialog = uiState.notifications.assertSingle<PresentationNotification.InputMessage>()
        uiState.notifications.removeFirst()
        return dialog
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
    fun `refreshes groups of current business on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.getServiceGroups.refresh(fixture.businessId) }
    }

    @Test
    fun `renders cached groups`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.groups.value = listOf(stubGroup("Hair"), stubGroup("Nails"))

        then()
        assertEquals(listOf("Hair", "Nails"), sut.uiState.groups.items.map { it.name })
    }

    @Test
    fun `counts the services in each group`() = runUnitTest {
        given()
        val fixture = Fixture()
        val hair = stubGroup("Hair")
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(hair)

        whenn()
        fixture.services.value = listOf(stubService("Cut", hair), stubService("Color", hair))

        then()
        assertEquals(
            ServicesRes.strings.services_group_services_count.format(2),
            sut.uiState.groups.items.single().serviceCount,
        )
    }

    @Test
    fun `says a group without services has none`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(stubService("Cut", stubGroup("Hair")))

        whenn()
        fixture.groups.value = listOf(stubGroup("Massage"))

        then()
        assertEquals(
            ServicesRes.strings.services_group_no_services.desc(),
            sut.uiState.groups.items.single().serviceCount,
        )
    }

    @Test
    fun `filters groups by search query`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup("Hair"), stubGroup("Nails"))

        whenn()
        (sut.uiState.search as FakeTextFieldState).type("nai")

        then()
        assertEquals(listOf("Nails"), sut.uiState.groups.items.map { it.name })
    }

    @Test
    fun `restores groups when search is cleared`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup("Hair"), stubGroup("Nails"))
        (sut.uiState.search as FakeTextFieldState).type("nai")

        whenn()
        (sut.uiState.search as FakeTextFieldState).type(" ")

        then()
        assertEquals(2, sut.uiState.groups.items.size)
    }

    @Test
    fun `keeps the search filter when groups change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup("Hair"), stubGroup("Nails"))
        (sut.uiState.search as FakeTextFieldState).type("nai")

        whenn()
        fixture.groups.value = listOf(stubGroup("Hair"), stubGroup("Nails"), stubGroup("Brows"))

        then()
        assertEquals(listOf("Nails"), sut.uiState.groups.items.map { it.name })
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
    fun `shows the add icon on the add action`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = true, canDelete = false))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(ImageDesc.add, sut.uiState.appBar.actions.items.single().icon)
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
        fixture.groups.value = listOf(stubGroup("Hair"))

        then()
        assertNotNull(sut.uiState.groups.items.single().onDeleteClick)
    }

    @Test
    fun `offers delete on cached groups once permissions arrive`() = runUnitTest {
        given()
        val fixture = Fixture()
        val permissions = CompletableDeferred<ServicesPermissions>()
        everySuspend { fixture.getServicesPermissions(any()) } calls { permissions.await() }
        fixture.groups.value = listOf(stubGroup("Hair"))
        val sut = fixture.sut()

        whenn()
        permissions.complete(ServicesPermissions(canEdit = false, canDelete = true))

        then()
        assertNotNull(sut.uiState.groups.items.single().onDeleteClick)
    }

    @Test
    fun `does not offer delete for a user who cannot delete services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = true, canDelete = false))
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.groups.value = listOf(stubGroup("Hair"))

        then()
        assertNull(sut.uiState.groups.items.single().onDeleteClick)
    }

    @Test
    fun `opens create group input dialog from app bar action`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.actions.items.single().onClick()

        then()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.InputMessage>()
        assertEquals(ServicesRes.strings.services_group_add_title.desc(), dialog.title)
    }

    @Test
    fun `creates group for current business when dialog is confirmed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createServiceGroup(capture(fixture.created)) } calls
            { (group: ServiceGroup) ->
                group
            }
        val sut = fixture.sut()

        whenn()
        sut.submitGroupName("Hair")

        then()
        assertEquals("Hair", fixture.created.get().name)
        assertEquals(fixture.businessId, fixture.created.get().businessId)
    }

    @Test
    fun `plays success haptic when group is created`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createServiceGroup(any()) } calls { (group: ServiceGroup) -> group }
        val sut = fixture.sut()

        whenn()
        sut.submitGroupName("Hair")

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.SuccessHaptic>()
    }

    @Test
    fun `shows name exists message when group name is taken`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createServiceGroup(any()) } throws
            CreateServiceGroup.Error.NameExists(TestException())
        val sut = fixture.sut()

        whenn()
        sut.submitGroupName("Hair")

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(ServicesRes.strings.services_group_add_name_exists.desc(), message.message)
    }

    @Test
    fun `shows groups limit message when the business has the maximum number of groups`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.createServiceGroup(any()) } throws
                CreateServiceGroup.Error.GroupsLimitReached(TestException())
            val sut = fixture.sut()

            whenn()
            sut.submitGroupName("Hair")

            then()
            val message =
                sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
            assertEquals(
                ServicesRes.strings.services_group_add_limit_reached.desc(),
                message.message,
            )
            assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
        }

    @Test
    fun `shows invalid name message when group name is rejected`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createServiceGroup(any()) } throws
            CreateServiceGroup.Error.InvalidName(TestException())
        val sut = fixture.sut()

        whenn()
        sut.submitGroupName("H")

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(ServicesRes.strings.services_group_add_name_invalid.desc(), message.message)
    }

    @Test
    fun `shows mapped error when group creation fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createServiceGroup(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.submitGroupName("Hair")

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `offers rename for a user who can edit services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = true, canDelete = false))
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.groups.value = listOf(stubGroup("Hair"))

        then()
        assertNotNull(sut.uiState.groups.items.single().onRenameClick)
    }

    @Test
    fun `does not offer rename for a user who cannot edit services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = false, canDelete = true))
        val sut = fixture.sut()
        advanceUntilIdle()

        whenn()
        fixture.groups.value = listOf(stubGroup("Hair"))

        then()
        assertNull(sut.uiState.groups.items.single().onRenameClick)
    }

    @Test
    fun `opens rename dialog filled with the group name`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup("Hair"))

        whenn()
        assertNotNull(sut.uiState.groups.items.single().onRenameClick).invoke()

        then()
        val dialog = sut.uiState.notifications.assertSingle<PresentationNotification.InputMessage>()
        assertEquals(ServicesRes.strings.services_group_rename_title.desc(), dialog.title)
        assertEquals("Hair", dialog.initialText)
        assertEquals(DesignSystem.strings.action_save.desc(), dialog.confirmText)
    }

    @Test
    fun `renames group when rename dialog is confirmed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val group = stubGroup("Hair")
        everySuspend { fixture.renameServiceGroup(any(), any()) } returns group.copy(name = "Nails")
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(group)
        val dialog = sut.openRenameDialog()

        whenn()
        dialog.onConfirm("Nails")

        then()
        verifySuspend { fixture.renameServiceGroup(group, "Nails") }
        assertFalse(sut.uiState.refreshState.isRefreshing)
    }

    @Test
    fun `plays success haptic when group is renamed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val group = stubGroup("Hair")
        everySuspend { fixture.renameServiceGroup(any(), any()) } returns group.copy(name = "Nails")
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(group)
        val dialog = sut.openRenameDialog()

        whenn()
        dialog.onConfirm("Nails")

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.SuccessHaptic>()
    }

    @Test
    fun `does not play success haptic when group rename fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.renameServiceGroup(any(), any()) } throws TestException()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup("Hair"))
        val dialog = sut.openRenameDialog()

        whenn()
        dialog.onConfirm("Nails")

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows name exists message when the new group name is taken`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.renameServiceGroup(any(), any()) } throws
            RenameServiceGroup.Error.NameExists(TestException())
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup("Hair"))
        val dialog = sut.openRenameDialog()

        whenn()
        dialog.onConfirm("Nails")

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(ServicesRes.strings.services_group_add_name_exists.desc(), message.message)
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows invalid name message when the new group name is rejected`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.renameServiceGroup(any(), any()) } throws
            RenameServiceGroup.Error.InvalidName(TestException())
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup("Hair"))
        val dialog = sut.openRenameDialog()

        whenn()
        dialog.onConfirm("N")

        then()
        val message = sut.uiState.notifications.assertSingle<PresentationNotification.Message>()
        assertEquals(ServicesRes.strings.services_group_add_name_invalid.desc(), message.message)
    }

    @Test
    fun `shows mapped error when group rename fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.renameServiceGroup(any(), any()) } throws TestException()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup("Hair"))
        val dialog = sut.openRenameDialog()

        whenn()
        dialog.onConfirm("Nails")

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `deletes group after confirmation`() = runUnitTest {
        given()
        val fixture = Fixture()
        val group = stubGroup("Hair")
        everySuspend { fixture.deleteServiceGroup(any()) } returns Unit
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(group)
        assertNotNull(sut.uiState.groups.items.single().onDeleteClick).invoke()

        whenn()
        sut.uiState.notifications
            .assertSingle<PresentationNotification.Message>()
            .tap(ActionType.NEGATIVE)

        then()
        verifySuspend { fixture.deleteServiceGroup(group) }
        assertFalse(sut.uiState.refreshState.isRefreshing)
    }

    @Test
    fun `warns that deleting a group also deletes its services`() = runUnitTest {
        given()
        val fixture = Fixture()
        val hair = stubGroup("Hair")
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(stubService("Cut", hair))
        fixture.groups.value = listOf(hair)

        whenn()
        assertNotNull(sut.uiState.groups.items.single().onDeleteClick).invoke()

        then()
        assertEquals(
            ServicesRes.strings.services_group_delete_with_services.format("Hair"),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
    }

    @Test
    fun `asks to delete a group without services by its name`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.services.value = listOf(stubService("Cut", stubGroup("Hair")))
        fixture.groups.value = listOf(stubGroup("Massage"))

        whenn()
        assertNotNull(sut.uiState.groups.items.single().onDeleteClick).invoke()

        then()
        assertEquals(
            ServicesRes.strings.services_group_delete.format("Massage"),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
    }

    @Test
    fun `plays success haptic when group is deleted`() = runUnitTest {
        given()
        val fixture = Fixture()
        val group = stubGroup("Hair")
        everySuspend { fixture.deleteServiceGroup(any()) } returns Unit
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(group)
        assertNotNull(sut.uiState.groups.items.single().onDeleteClick).invoke()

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
    fun `does not play success haptic when group deletion fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.deleteServiceGroup(any()) } throws TestException()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup())
        assertNotNull(sut.uiState.groups.items.single().onDeleteClick).invoke()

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
        everySuspend { fixture.deleteServiceGroup(any()) } throws TestException()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup())
        assertNotNull(sut.uiState.groups.items.single().onDeleteClick).invoke()

        whenn()
        sut.uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.Message>()
            .single()
            .tap(ActionType.NEGATIVE)

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows mapped error when group observation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getServiceGroups.flow() } returns failOnceThenSuspend()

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
            listOf<ServiceGroupListDestination>(ServiceGroupListDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `shows the groups title on the list`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(ServicesRes.strings.services_create_groups.desc(), sut.uiState.appBar.title)
    }

    @Test
    fun `shows the pick title in the picker`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut(isPicker = true)

        then()
        assertEquals(ServicesRes.strings.services_group_pick.desc(), sut.uiState.appBar.title)
    }

    @Test
    fun `does not navigate when a group is tapped on the list`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        advanceUntilIdle()
        fixture.groups.value = listOf(stubGroup("Hair"))

        whenn()
        sut.uiState.groups.items.single().onItemClick()

        then()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `returns the tapped group in the picker`() = runUnitTest {
        given()
        val fixture = Fixture()
        val group = stubGroup("Hair")
        val sut = fixture.sut(isPicker = true)
        advanceUntilIdle()
        fixture.groups.value = listOf(group)

        whenn()
        sut.uiState.groups.items.single().onItemClick()

        then()
        assertEquals(
            listOf<ServiceGroupListDestination>(ServiceGroupListDestination.Selected(group)),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `offers delete in the picker for a user who can delete services`() = runUnitTest {
        given()
        val fixture = Fixture(ServicesPermissions(canEdit = false, canDelete = true))
        val sut = fixture.sut(isPicker = true)
        advanceUntilIdle()

        whenn()
        fixture.groups.value = listOf(stubGroup("Hair"))

        then()
        assertNotNull(sut.uiState.groups.items.single().onDeleteClick)
    }

    @Test
    fun `stays open in the picker when a group is created`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createServiceGroup(capture(fixture.created)) } calls
            { (group: ServiceGroup) -> group }
        val sut = fixture.sut(isPicker = true)

        whenn()
        sut.submitGroupName("Hair")

        then()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }
}
