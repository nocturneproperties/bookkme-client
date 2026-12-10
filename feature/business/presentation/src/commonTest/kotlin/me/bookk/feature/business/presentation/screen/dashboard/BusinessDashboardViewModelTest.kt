package me.bookk.feature.business.presentation.screen.dashboard

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.flow.MutableStateFlow
import me.bookk.android.feature.business.resources.BusinessRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.error.PresentationNotification.InputMessage
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.icon.analytics
import me.bookk.designsystem.resources.icon.badge
import me.bookk.designsystem.resources.icon.category
import me.bookk.designsystem.resources.icon.download
import me.bookk.designsystem.resources.icon.extension
import me.bookk.designsystem.resources.icon.history
import me.bookk.designsystem.resources.icon.inventory
import me.bookk.designsystem.resources.icon.link
import me.bookk.designsystem.resources.icon.people
import me.bookk.designsystem.resources.icon.receipt
import me.bookk.designsystem.resources.icon.settings
import me.bookk.designsystem.resources.icon.warehouse
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.assertSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.designsystem.test.tap
import me.bookk.designsystem.uistate.BusinessMenuItem
import me.bookk.feature.business.domain.api.business.CreateBusiness
import me.bookk.feature.business.domain.api.business.GetAvailableDashboardFeatures
import me.bookk.feature.business.domain.api.business.JoinBusiness
import me.bookk.feature.business.domain.api.business.ObserveUserBusinessesChanges
import me.bookk.feature.business.domain.api.business.SwitchDashboardBusiness
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.DashboardFeature
import me.bookk.feature.business.domain.api.entity.DashboardOverview
import me.bookk.feature.business.presentation.FakeBusinessStateFactory
import me.bookk.feature.business.presentation.screen.dashboard.state.BusinessDashboardSection
import me.bookk.feature.business.presentation.stubBusiness
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class BusinessDashboardViewModelTest {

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
        val overview = MutableStateFlow<DashboardOverview?>(null)
        val businesses = MutableStateFlow<List<Business>>(emptyList())
        val getAvailableDashboardFeatures = mock<GetAvailableDashboardFeatures> {
            every { invoke() } returns overview
        }
        val observeUserBusinessesChanges = mock<ObserveUserBusinessesChanges> {
            every { invoke() } returns businesses
        }
        val switchDashboardBusiness = mock<SwitchDashboardBusiness>()
        val joinBusiness = mock<JoinBusiness>()
        val createBusiness = mock<CreateBusiness>()
        val errorMapper = FakeErrorMapper()

        fun sut() = BusinessDashboardViewModel(
            getAvailableDashboardFeatures = getAvailableDashboardFeatures,
            observeUserBusinessesChanges = observeUserBusinessesChanges,
            switchDashboardBusiness = switchDashboardBusiness,
            joinBusiness = joinBusiness,
            createBusiness = createBusiness,
            stateFactory = FakeBusinessStateFactory(),
            vmArgs = VmArgs(errorMapper),
        )
    }

    private fun BusinessDashboardViewModel.submitJoinCode(code: String) {
        uiState.businessMenu.onJoinClick?.invoke()
        val dialog = uiState.notifications.presentationNotification.removeFirstInput()
        dialog.onConfirm(code)
    }

    private fun BusinessDashboardViewModel.submitBusinessName(name: String) {
        uiState.businessMenu.onCreateClick?.invoke()
        uiState.notifications.presentationNotification.removeFirstInput().onConfirm(name)
    }

    private fun BusinessDashboardViewModel.inputDialogs(): List<InputMessage> {
        return uiState.notifications.presentationNotification.filterIsInstance<InputMessage>()
    }

    private fun BusinessDashboardViewModel.messages(): List<PresentationNotification.Message> {
        return uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.Message>()
    }

    private fun List<PresentationNotification>.removeFirstInput(): InputMessage {
        return filterIsInstance<InputMessage>().single()
    }

    @Test
    fun `selects business from dashboard overview`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness(name = "Salon")
        val sut = fixture.sut()

        whenn()
        fixture.overview.value = DashboardOverview(business, emptySet())

        then()
        assertEquals(business.id, sut.uiState.businessMenu.selectedBusinessId)
    }

    @Test
    fun `builds business and appointments sections from features`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        val sut = fixture.sut()

        whenn()
        fixture.overview.value = DashboardOverview(
            business,
            setOf(
                DashboardFeature.BUSINESS,
                DashboardFeature.CLIENTS,
                DashboardFeature.APPOINTMENTS,
            ),
        )

        then()
        val sections = sut.uiState.sections
        assertEquals(2, sections.size)
        assertIs<BusinessDashboardSection.Business>(sections[0])
        assertIs<BusinessDashboardSection.Appointments>(sections[1])
    }

    @Test
    fun `shows an icon on every dashboard row`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        val sut = fixture.sut()

        whenn()
        fixture.overview.value = DashboardOverview(business, DashboardFeature.entries.toSet())

        then()
        assertEquals(
            listOf(
                DashboardNavigationDestination.Employees to ImageDesc.badge,
                DashboardNavigationDestination.Clients to ImageDesc.people,
                DashboardNavigationDestination.Services to ImageDesc.category,
                DashboardNavigationDestination.Analytics(business.id) to ImageDesc.analytics,
                DashboardNavigationDestination.BusinessLink(business.id) to ImageDesc.link,
                DashboardNavigationDestination.Settings to ImageDesc.settings,
                DashboardNavigationDestination.Plugins(business.id) to ImageDesc.extension,
                DashboardNavigationDestination.DataExport(business.id) to ImageDesc.download,
                DashboardNavigationDestination.History(business.id) to ImageDesc.history,
                DashboardNavigationDestination.AppointmentSettings(business.id) to
                    ImageDesc.settings,
                DashboardNavigationDestination.Assortment to ImageDesc.inventory,
                DashboardNavigationDestination.Warehouse to ImageDesc.warehouse,
                DashboardNavigationDestination.Orders to ImageDesc.receipt,
            ),
            sut.uiState.sections.flatMap { section ->
                section.items.map { it.navigation to it.icon }
            },
        )
    }

    @Test
    fun `offers the business data export to owners of the dashboard business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        val sut = fixture.sut()

        whenn()
        fixture.overview.value = DashboardOverview(
            business,
            setOf(DashboardFeature.BUSINESS, DashboardFeature.DATA_EXPORT),
        )

        then()
        val items = sut.uiState.sections.single().items
        assertEquals(
            DashboardNavigationDestination.DataExport(business.id),
            items.last().navigation,
        )
        assertEquals(BusinessRes.strings.business_dashboard_data_export.desc(), items.last().text)
    }

    @Test
    fun `hides the business data export from non owners`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.overview.value = DashboardOverview(
            stubBusiness(),
            setOf(DashboardFeature.BUSINESS),
        )

        then()
        assertFalse(
            sut.uiState.sections.single().items.any {
                it.navigation is DashboardNavigationDestination.DataExport
            },
        )
    }

    @Test
    fun `offers the business link right before the business settings to owners`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = stubBusiness()
        val sut = fixture.sut()

        whenn()
        fixture.overview.value = DashboardOverview(
            business,
            setOf(DashboardFeature.BUSINESS, DashboardFeature.BUSINESS_LINK),
        )

        then()
        val destinations = sut.uiState.sections.single().items.map { it.navigation }
        val linkIndex = destinations.indexOf(
            DashboardNavigationDestination.BusinessLink(business.id),
        )
        assertEquals(DashboardNavigationDestination.Settings, destinations[linkIndex + 1])
        assertEquals(
            BusinessRes.strings.business_dashboard_link.desc(),
            sut.uiState.sections.single().items[linkIndex].text,
        )
    }

    @Test
    fun `hides the business link from non owners`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.overview.value = DashboardOverview(
            stubBusiness(),
            setOf(DashboardFeature.BUSINESS),
        )

        then()
        assertFalse(
            sut.uiState.sections.single().items.any {
                it.navigation is DashboardNavigationDestination.BusinessLink
            },
        )
    }

    @Test
    fun `shows no sections when no section feature is available`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.overview.value = DashboardOverview(stubBusiness(), setOf(DashboardFeature.CLIENTS))

        then()
        assertTrue(sut.uiState.sections.isEmpty())
    }

    @Test
    fun `adds shop section when shop feature is available`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.overview.value = DashboardOverview(stubBusiness(), setOf(DashboardFeature.SHOP))

        then()
        assertIs<BusinessDashboardSection.Shop>(sut.uiState.sections.single())
    }

    @Test
    fun `lists user businesses in menu`() = runUnitTest {
        given()
        val fixture = Fixture()
        val first = stubBusiness(name = "First")
        val second = stubBusiness(name = "Second")
        val sut = fixture.sut()

        whenn()
        fixture.businesses.value = listOf(first, second)

        then()
        assertEquals(
            listOf(BusinessMenuItem(first.id, "First"), BusinessMenuItem(second.id, "Second")),
            sut.uiState.businessMenu.items,
        )
    }

    @Test
    fun `switches dashboard business on menu click`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        everySuspend { fixture.switchDashboardBusiness(any()) } returns Unit
        val sut = fixture.sut()

        whenn()
        sut.uiState.businessMenu.onBusinessClick?.invoke(id)

        then()
        verifySuspend { fixture.switchDashboardBusiness(id) }
    }

    @Test
    fun `opens business name dialog on create click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.businessMenu.onCreateClick?.invoke()

        then()
        assertEquals(
            BusinessRes.strings.create_business_title.desc(),
            sut.inputDialogs().single().title,
        )
    }

    @Test
    fun `creates business with entered name`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createBusiness(any()) } returns stubBusiness()
        val sut = fixture.sut()

        whenn()
        sut.submitBusinessName("Salon")

        then()
        verifySuspend { fixture.createBusiness("Salon") }
    }

    @Test
    fun `plays success haptic when business is created`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createBusiness(any()) } returns stubBusiness()
        val sut = fixture.sut()

        whenn()
        sut.submitBusinessName("Salon")

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when business creation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createBusiness(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.submitBusinessName("Salon")

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows local error when business name is empty`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createBusiness(any()) } throws CreateBusiness.Error.EmptyName()
        val sut = fixture.sut()

        whenn()
        sut.submitBusinessName("")

        then()
        assertEquals(
            listOf(BusinessRes.strings.create_business_error_empty_name.desc()),
            sut.uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.Message>()
                .map { it.message },
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows local error when invitation code is empty`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.joinBusiness(any()) } throws JoinBusiness.Error.EmptyCode()
        val sut = fixture.sut()

        whenn()
        sut.submitJoinCode("")

        then()
        assertEquals(
            listOf(BusinessRes.strings.business_dashboard_switch_join_error_empty_code.desc()),
            sut.uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.Message>()
                .map { it.message },
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows mapped error when business creation fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createBusiness(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.submitBusinessName("Salon")

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `joins business with entered code and shows success`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.joinBusiness(any()) } returns Unit
        val sut = fixture.sut()

        whenn()
        sut.submitJoinCode("ABC123")

        then()
        verifySuspend { fixture.joinBusiness("ABC123") }
        val message = sut.uiState.notifications.presentationNotification
            .filterIsInstance<PresentationNotification.GlobalMessage>()
            .single()
        assertEquals(PresentationNotification.GlobalMessage.State.SUCCESS, message.state)
    }

    @Test
    fun `plays success haptic when business is joined`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.joinBusiness(any()) } returns Unit
        val sut = fixture.sut()

        whenn()
        sut.submitJoinCode("ABC123")

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification.count {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `does not play success haptic when join fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.joinBusiness(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.submitJoinCode("ABC123")

        then()
        assertTrue(
            sut.uiState.notifications.presentationNotification.none {
                it is PresentationNotification.SuccessHaptic
            },
        )
    }

    @Test
    fun `shows already processed message when invitation was used`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.joinBusiness(any()) } throws
            JoinBusiness.Error.AlreadyProcessed(TestException())
        val sut = fixture.sut()

        whenn()
        sut.submitJoinCode("ABC123")

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.Message>()
                .size,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows employees limit message when the business is full`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.joinBusiness(any()) } throws
            JoinBusiness.Error.EmployeesLimitReached(TestException())
        val sut = fixture.sut()

        whenn()
        sut.submitJoinCode("ABC123")

        then()
        assertEquals(
            listOf(
                BusinessRes.strings.business_dashboard_switch_join_error_employees_limit.desc(),
            ),
            sut.uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.Message>()
                .map { it.message },
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows employee exists message when user already works there`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.joinBusiness(any()) } throws
            JoinBusiness.Error.EmployeeExists(TestException())
        val sut = fixture.sut()

        whenn()
        sut.submitJoinCode("ABC123")

        then()
        assertEquals(
            1,
            sut.uiState.notifications.presentationNotification
                .filterIsInstance<PresentationNotification.Message>()
                .size,
        )
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows mapped error when join fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.joinBusiness(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.submitJoinCode("ABC123")

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `shows mapped error when dashboard overview fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.getAvailableDashboardFeatures() } returns failOnceThenSuspend()

        whenn()
        val sut = fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        sut.uiState.notifications.assertSingle<PresentationNotification.GlobalMessage>()
    }

    @Test
    fun `explains business creation failures`() = runUnitTest {
        listOf(
            CreateBusiness.Error.OwnedBusinessesLimitReached() to
                BusinessRes.strings.create_business_limit_reached_error,
            CreateBusiness.Error.InvalidName() to
                BusinessRes.strings.create_business_invalid_name_error,
        ).forEach { (error, expected) ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.createBusiness(any()) } throws error
            val sut = fixture.sut()

            whenn()
            sut.submitBusinessName("My business")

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
    fun `explains that legal documents must be accepted before creating a business`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            everySuspend { fixture.createBusiness(any()) } throws
                CreateBusiness.Error.LegalDocumentsNotAccepted()
            val sut = fixture.sut()

            whenn()
            sut.submitBusinessName("My business")

            then()
            val dialog = sut.messages().single()
            assertEquals(
                BusinessRes.strings.create_business_dpa_required_title.desc(),
                dialog.title,
            )
            assertEquals(
                BusinessRes.strings.create_business_dpa_required_message.desc(),
                dialog.message,
            )
            assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
            assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
        }

    @Test
    fun `opens privacy from the legal documents dialog`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createBusiness(any()) } throws
            CreateBusiness.Error.LegalDocumentsNotAccepted()
        val sut = fixture.sut()
        sut.submitBusinessName("My business")
        val dialog = sut.messages().single()

        whenn()
        dialog.tap(ActionType.POSITIVE)

        then()
        assertEquals(
            listOf<DashboardNavigationDestination>(DashboardNavigationDestination.Privacy),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `stays on the dashboard when the legal documents dialog is cancelled`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createBusiness(any()) } throws
            CreateBusiness.Error.LegalDocumentsNotAccepted()
        val sut = fixture.sut()
        sut.submitBusinessName("My business")
        val dialog = sut.messages().single()

        whenn()
        dialog.tap(ActionType.CANCEL)

        then()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `keeps invalid business currency errors general`() = runUnitTest {
        listOf(
            CreateBusiness.Error.InvalidCurrency(),
        ).forEach { error ->
            given()
            val fixture = Fixture()
            everySuspend { fixture.createBusiness(any()) } throws error
            val sut = fixture.sut()

            whenn()
            sut.submitBusinessName("My business")

            then()
            fixture.errorMapper.assertMappedSingle(error::class)
        }
    }
}
