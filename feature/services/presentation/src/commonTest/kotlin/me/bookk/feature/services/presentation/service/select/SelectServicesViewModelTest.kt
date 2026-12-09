package me.bookk.feature.services.presentation.service.select

import dev.icerock.moko.resources.desc.desc
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeTextFieldState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.feature.services.domain.api.ObserveCurrentBusinessId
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
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class SelectServicesViewModelTest {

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
        val hair = stubGroup("Hair")
        val nails = stubGroup("Nails")
        val cut = stubService("Cut", hair)
        val color = stubService("Color", hair)
        val manicure = stubService("Manicure", nails)
        val services = MutableStateFlow(listOf(cut, manicure, color))
        val getServices = mock<GetServices> {
            every { flow() } returns services
            everySuspend { refresh(any()) } returns emptyList()
        }
        val observeCurrentBusinessId = mock<ObserveCurrentBusinessId> {
            every { invoke() } returns MutableStateFlow(businessId)
        }
        val errorMapper = FakeErrorMapper()

        fun sut(selectedIds: List<Uuid> = emptyList()) = SelectServicesViewModel(
            selectedIds = selectedIds,
            getServices = getServices,
            observeCurrentBusinessId = observeCurrentBusinessId,
            stateFactory = FakeServicesStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    private fun SelectServicesViewModel.sectionTitles(): List<Pair<String, List<String>>> {
        return uiState.sections.items.map { section ->
            section.name to
                section.items.map { it.title }
        }
    }

    private fun SelectServicesViewModel.service(title: String): SelectableService {
        return uiState.sections.items.flatMap { it.items }.single { it.title == title }
    }

    private fun SelectServicesViewModel.selectedIds(): List<Uuid> {
        val destination = uiState.navigation.navigationDestination.single()
        return (destination as SelectServicesDestination.Selected).serviceIds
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
    fun `shows services under the group they belong to`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf("Hair" to listOf("Cut", "Color"), "Nails" to listOf("Manicure")),
            sut.sectionTitles(),
        )
    }

    @Test
    fun `marks services that were already picked as selected`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut(selectedIds = listOf(fixture.manicure.id))

        then()
        assertTrue(sut.service("Manicure").isSelected)
        assertFalse(sut.service("Cut").isSelected)
    }

    @Test
    fun `selects a service on tap`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.service("Cut").onClick()

        then()
        assertTrue(sut.service("Cut").isSelected)
    }

    @Test
    fun `unselects a selected service on tap`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut(selectedIds = listOf(fixture.cut.id))

        whenn()
        sut.service("Cut").onClick()

        then()
        assertFalse(sut.service("Cut").isSelected)
    }

    @Test
    fun `done returns picked services in the order they were selected`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut(selectedIds = listOf(fixture.manicure.id))
        sut.service("Color").onClick()
        sut.service("Cut").onClick()

        whenn()
        sut.uiState.appBar.actions.items.single().onClick()

        then()
        assertEquals(
            listOf(fixture.manicure.id, fixture.color.id, fixture.cut.id),
            sut.selectedIds(),
        )
    }

    @Test
    fun `done returns no services when every service was unselected`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut(selectedIds = listOf(fixture.cut.id))
        sut.service("Cut").onClick()

        whenn()
        sut.uiState.appBar.actions.items.single().onClick()

        then()
        assertEquals(emptyList(), sut.selectedIds())
    }

    @Test
    fun `done leaves out picked services that no longer exist`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut(selectedIds = listOf(Uuid.random(), fixture.cut.id))

        whenn()
        sut.uiState.appBar.actions.items.single().onClick()

        then()
        assertEquals(listOf(fixture.cut.id), sut.selectedIds())
    }

    @Test
    fun `done action reads Done`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            DesignSystem.strings.action_done.desc(),
            sut.uiState.appBar.actions.items.single().contentDescription,
        )
    }

    @Test
    fun `search shows matching services under their group`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        (sut.uiState.searchField as FakeTextFieldState).type("co")

        then()
        assertEquals(listOf("Hair" to listOf("Color")), sut.sectionTitles())
    }

    @Test
    fun `search matching a group name shows all services of the group`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        (sut.uiState.searchField as FakeTextFieldState).type("nail")

        then()
        assertEquals(listOf("Nails" to listOf("Manicure")), sut.sectionTitles())
    }

    @Test
    fun `keeps the search filter after selecting a service`() = runUnitTest {
        given()
        val sut = Fixture().sut()
        (sut.uiState.searchField as FakeTextFieldState).type("co")

        whenn()
        sut.service("Color").onClick()

        then()
        assertEquals(listOf("Hair" to listOf("Color")), sut.sectionTitles())
        assertTrue(sut.service("Color").isSelected)
    }

    @Test
    fun `keeps the selection when services change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.service("Cut").onClick()

        whenn()
        fixture.services.value = listOf(fixture.cut, stubService("Pedicure", fixture.nails))

        then()
        assertTrue(sut.service("Cut").isSelected)
        assertFalse(sut.service("Pedicure").isSelected)
    }

    @Test
    fun `shows mapped error when service observation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getServices.flow() } returns failOnceThenSuspend<List<Service>>()

        whenn()
        fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows mapped error when services fail to refresh`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getServices.refresh(any()) } throws TestException()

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
            listOf<SelectServicesDestination>(SelectServicesDestination.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }
}
