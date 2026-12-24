package me.bookk.feature.dashboard.presentation

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.LocalDate
import library.device.api.DeviceFacade
import library.notifications.api.PushTarget
import me.bookk.android.feature.dashboard.resources.DashboardRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.ActionType
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.FakeNavigationState
import me.bookk.designsystem.test.FakeNotificationState
import me.bookk.designsystem.test.FakeRefreshState
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.designsystem.test.assertMappedSingle
import me.bookk.designsystem.test.failOnceThenSuspend
import me.bookk.designsystem.test.tap
import me.bookk.feature.business.domain.api.business.CreateBusiness
import me.bookk.feature.business.domain.api.business.JoinBusiness
import me.bookk.feature.business.domain.api.business.ObserveDashboardSetupStatus
import me.bookk.feature.business.domain.api.business.ObservePushTarget
import me.bookk.feature.business.domain.api.business.OpenPushTarget
import me.bookk.feature.business.domain.api.business.RefreshBusinessInfo
import me.bookk.feature.business.domain.api.business.RefreshDashboardSetupStatus
import me.bookk.feature.business.domain.api.business.SwitchDashboardBusiness
import me.bookk.feature.business.domain.api.entity.BusinessResource
import me.bookk.feature.business.domain.api.entity.DashboardSetupStatus
import me.bookk.feature.business.domain.api.entity.NotificationsStep
import me.bookk.feature.business.domain.api.notifications.SkipNotificationsStep
import me.bookk.feature.business.domain.api.notifications.SyncPushTokenWithPermission
import me.bookk.feature.business.domain.api.notifications.TurnOnNotifications
import me.bookk.feature.dashboard.presentation.state.DashboardHomeState
import me.bookk.feature.dashboard.presentation.state.DashboardState
import me.bookk.feature.dashboard.presentation.state.HomeContent
import me.bookk.feature.dashboard.presentation.state.OnboardingBusinessItem
import me.bookk.feature.dashboard.presentation.state.OnboardingState
import me.bookk.feature.dashboard.presentation.state.TabItem
import me.bookk.feature.dashboard.presentation.state.TabItemsState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.uuid.Uuid

class DashboardViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private class FakeTabItem(
        override val id: TabItem.Id,
        override val text: StringDesc,
        override var badgeText: StringDesc?,
        override var isEnabled: Boolean,
    ) : TabItem

    private class FakeDashboardState(
        initData: TabItemsState.InitData,
    ) : DashboardState {
        override val tabItems = object : TabItemsState {
            override var selectedItemId: TabItem.Id = initData.selectedItemId
            override val items: List<TabItem> =
                initData.tabInitData.map {
                    FakeTabItem(it.id, it.text, it.badgeText, it.isEnabled)
                }
        }
        override val navigation = FakeNavigationState<DashboardHomeNavigationDestination>()
        override val home = object : DashboardHomeState {
            override var content: HomeContent? = null
            override val onboarding = object : OnboardingState {
                override var setupSubtitle: StringDesc = "".desc()
                override var setupNote: StringDesc? = null
                override var awaitingSetupMessage: StringDesc = "".desc()
                override var onCreateBusinessClick: (() -> Unit)? = null
                override var onJoinBusinessClick: (() -> Unit)? = null
                override val serviceStep = FakeOnboardingStepState()
                override val appointmentsStep = FakeOnboardingStepState()
                override val workHoursStep = FakeOnboardingStepState()
                override val bookingLinkStep = FakeOnboardingStepState()
                override val notificationsStep = FakeOnboardingStepState()
                override var businesses: List<OnboardingBusinessItem> = emptyList()
                override var onBusinessClick: ((OnboardingBusinessItem) -> Unit)? = null
                override val refresh = FakeRefreshState()
            }
        }
        override val notifications = FakeNotificationState()
    }

    private class Fixture {
        val setupStatus = MutableStateFlow<DashboardSetupStatus>(DashboardSetupStatus.NoBusiness)
        val observeDashboardSetupStatus = mock<ObserveDashboardSetupStatus> {
            every { invoke() } returns setupStatus
        }
        val refreshBusinessInfo = mock<RefreshBusinessInfo> {
            everySuspend { invoke(any()) } returns Unit
        }
        val refreshDashboardSetupStatus = mock<RefreshDashboardSetupStatus> {
            everySuspend { invoke(any()) } returns Unit
        }
        val switchDashboardBusiness = mock<SwitchDashboardBusiness> {
            everySuspend { invoke(any()) } returns Unit
        }
        val joinBusiness = mock<JoinBusiness>()
        val createBusiness = mock<CreateBusiness>()
        val pushTarget = MutableStateFlow<PushTarget?>(null)
        val observePushTarget = mock<ObservePushTarget> {
            every { invoke() } returns pushTarget.filterNotNull()
        }
        val openPushTarget = mock<OpenPushTarget> {
            everySuspend { invoke(any()) } returns Unit
        }
        val turnOnNotifications = mock<TurnOnNotifications> {
            everySuspend { invoke() } returns Unit
        }
        val skipNotificationsStep = mock<SkipNotificationsStep> {
            everySuspend { invoke() } returns Unit
        }
        var pushTokenSyncs = 0
        val syncPushTokenWithPermission = mock<SyncPushTokenWithPermission> {
            every { invoke() } returns flow {
                pushTokenSyncs++
                emit(Unit)
            }
        }
        val device = mock<DeviceFacade> {
            every { openAppSettings() } returns Unit
        }
        val errorMapper = FakeErrorMapper()

        fun sut() = DashboardViewModel(
            observeDashboardSetupStatus = observeDashboardSetupStatus,
            refreshBusinessInfo = refreshBusinessInfo,
            refreshDashboardSetupStatus = refreshDashboardSetupStatus,
            switchDashboardBusiness = switchDashboardBusiness,
            joinBusiness = joinBusiness,
            createBusiness = createBusiness,
            observePushTarget = observePushTarget,
            openPushTarget = openPushTarget,
            turnOnNotifications = turnOnNotifications,
            skipNotificationsStep = skipNotificationsStep,
            syncPushTokenWithPermission = syncPushTokenWithPermission,
            device = device,
            stateFactory = object : DashboardStateFactory {
                override fun createDashboardState(
                    initData: TabItemsState.InitData,
                ): DashboardState {
                    return FakeDashboardState(initData)
                }
            },
            vmArgs = VmArgs(errorMapper),
        )
    }

    private fun setupRequired(
        businessId: Uuid = Uuid.random(),
        isAppointmentsEnabled: Boolean = false,
        hasServices: Boolean = false,
        hasWorkHours: Boolean = false,
        hasBookingLink: Boolean = false,
        canEnableAppointments: Boolean = true,
        canManageServices: Boolean = true,
        canSetWorkHours: Boolean = true,
        canSetBookingLink: Boolean = true,
        missingViewPermissions: Set<BusinessResource> = emptySet(),
        notificationsStep: NotificationsStep = NotificationsStep.TO_DO,
        isDemo: Boolean = false,
        hasSampleData: Boolean = isDemo,
    ): DashboardSetupStatus.SetupRequired {
        return DashboardSetupStatus.SetupRequired(
            businessId = businessId,
            isAppointmentsEnabled = isAppointmentsEnabled,
            hasServices = hasServices,
            hasWorkHours = hasWorkHours,
            hasBookingLink = hasBookingLink,
            canEnableAppointments = canEnableAppointments,
            canManageServices = canManageServices,
            canSetWorkHours = canSetWorkHours,
            canSetBookingLink = canSetBookingLink,
            missingViewPermissions = missingViewPermissions,
            notificationsStep = notificationsStep,
            isDemo = isDemo,
            hasSampleData = hasSampleData,
        )
    }

    private val DashboardViewModel.businessTab: TabItem
        get() = uiState.tabItems.items.single { it.id == TabItem.Id.BUSINESS }

    private fun DashboardViewModel.inputDialogs(): List<PresentationNotification.InputMessage> {
        return uiState.notifications.presentationNotification.filterIsInstance<
            PresentationNotification.InputMessage,
            >()
    }

    private fun DashboardViewModel.submitJoinCode(code: String) {
        uiState.home.onboarding.onJoinBusinessClick?.invoke()
        inputDialogs().single().onConfirm(code)
    }

    private fun DashboardViewModel.submitBusinessName(name: String) {
        uiState.home.onboarding.onCreateBusinessClick?.invoke()
        inputDialogs().single().onConfirm(name)
    }

    private fun DashboardViewModel.messages(): List<PresentationNotification.Message> {
        return uiState.notifications.presentationNotification.filterIsInstance<
            PresentationNotification.Message,
            >()
    }

    @Test
    fun `refreshes business info silently on start`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        verifySuspend { fixture.refreshBusinessInfo(false) }
    }

    @Test
    fun `ignores business refresh failure`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.refreshBusinessInfo(any()) } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `shows create or join choice with business tab disabled without business`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(HomeContent.NoBusiness, sut.uiState.home.content)
        assertFalse(sut.businessTab.isEnabled)
    }

    @Test
    fun `shows setup with business tab enabled when business requires setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired()

        then()
        assertEquals(HomeContent.SetupRequired, sut.uiState.home.content)
        assertTrue(sut.businessTab.isEnabled)
    }

    @Test
    fun `shows awaiting setup with business name when user cannot set business up`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value =
            DashboardSetupStatus.AwaitingSetup(Uuid.random(), "Salon", emptySet())

        then()
        assertEquals(HomeContent.AwaitingSetup, sut.uiState.home.content)
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_awaiting_message.format("Salon"),
            sut.uiState.home.onboarding.awaitingSetupMessage,
        )
        assertTrue(sut.businessTab.isEnabled)
    }

    @Test
    fun `asks for services access when user cannot view services`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = DashboardSetupStatus.AwaitingSetup(
            Uuid.random(),
            "Salon",
            setOf(BusinessResource.SERVICES),
        )

        then()
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_awaiting_no_services_access.format("Salon"),
            sut.uiState.home.onboarding.awaitingSetupMessage,
        )
    }

    @Test
    fun `shows active plugin content when business is ready`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = DashboardSetupStatus.Ready

        then()
        assertEquals(HomeContent.ActivePlugin, sut.uiState.home.content)
        assertTrue(sut.businessTab.isEnabled)
    }

    @Test
    fun `shows mapped error when setup status fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.observeDashboardSetupStatus() } returns failOnceThenSuspend()

        whenn()
        fixture.sut()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `opens business name dialog on create business click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.home.onboarding.onCreateBusinessClick?.invoke()

        then()
        assertEquals(
            DashboardRes.strings.dashboard_create_dialog_title.desc(),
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
            listOf(DashboardRes.strings.dashboard_create_error_empty_name.desc()),
            sut.messages().map { it.message },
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
            listOf(DashboardRes.strings.dashboard_join_error_empty_code.desc()),
            sut.messages().map { it.message },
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
    fun `navigates to plugins from online booking step of business that requires setup`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val id = Uuid.random()
            fixture.setupStatus.value = setupRequired(id)
            val sut = fixture.sut()

            whenn()
            sut.uiState.home.onboarding.appointmentsStep.onClick?.invoke()

            then()
            assertEquals(
                listOf<DashboardHomeNavigationDestination>(
                    DashboardHomeNavigationDestination.EnablePlugins(id),
                ),
                sut.uiState.navigation.navigationDestination,
            )
        }

    @Test
    fun `does not navigate to plugins without business`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.home.onboarding.appointmentsStep.onClick?.invoke()

        then()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `does not navigate to plugins after business stops requiring setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.setupStatus.value = setupRequired()
        val sut = fixture.sut()
        fixture.setupStatus.value =
            DashboardSetupStatus.AwaitingSetup(Uuid.random(), "Salon", emptySet())

        whenn()
        sut.uiState.home.onboarding.appointmentsStep.onClick?.invoke()

        then()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `shows setup step progress of business that requires setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(
            isAppointmentsEnabled = true,
            hasServices = false,
        )

        then()
        val onboarding = sut.uiState.home.onboarding
        assertEquals(
            listOf(true, false),
            listOf(
                onboarding.appointmentsStep.isDone,
                onboarding.serviceStep.isDone,
            ),
        )
    }

    @Test
    fun `enables every step the user can complete`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired()

        then()
        val onboarding = sut.uiState.home.onboarding
        assertEquals(
            listOf(true, true),
            listOf(
                onboarding.serviceStep.isEnabled,
                onboarding.appointmentsStep.isEnabled,
            ),
        )
    }

    @Test
    fun `disables online booking step without permission to enable appointments`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(canEnableAppointments = false)

        then()
        assertFalse(sut.uiState.home.onboarding.appointmentsStep.isEnabled)
    }

    @Test
    fun `disables service step without permission to manage services`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(canManageServices = false)

        then()
        assertFalse(sut.uiState.home.onboarding.serviceStep.isEnabled)
    }

    @Test
    fun `shows regular hint on service step`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired()

        then()
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_service_subtitle.desc(),
            sut.uiState.home.onboarding.serviceStep.subtitle,
        )
    }

    @Test
    fun `explains missing services access on service step`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(
            canManageServices = false,
            missingViewPermissions = setOf(BusinessResource.SERVICES),
        )

        then()
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_service_no_permission.desc(),
            sut.uiState.home.onboarding.serviceStep.subtitle,
        )
    }

    @Test
    fun `explains missing permission to manage services on service step`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(canManageServices = false)

        then()
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_service_no_permission.desc(),
            sut.uiState.home.onboarding.serviceStep.subtitle,
        )
    }

    @Test
    fun `shows regular hint on done service step without permission to manage services`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val sut = fixture.sut()

            whenn()
            fixture.setupStatus.value = setupRequired(hasServices = true, canManageServices = false)

            then()
            assertEquals(
                DashboardRes.strings.dashboard_onboarding_service_subtitle.desc(),
                sut.uiState.home.onboarding.serviceStep.subtitle,
            )
        }

    @Test
    fun `navigates to add service of business that requires setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        fixture.setupStatus.value = setupRequired(id)
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.serviceStep.onClick?.invoke()

        then()
        assertEquals(
            listOf<DashboardHomeNavigationDestination>(
                DashboardHomeNavigationDestination.AddService(id),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `does not navigate to setup steps without a business that requires setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.setupStatus.value = DashboardSetupStatus.Ready
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.serviceStep.onClick?.invoke()

        then()
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
    }

    @Test
    fun `refreshes setup data of business that requires setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(id)

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.refreshDashboardSetupStatus(id) }
    }

    @Test
    fun `refreshes setup data only once while the same business progresses`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        fixture.setupStatus.value = setupRequired(id)
        fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(id, isAppointmentsEnabled = true)

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.refreshDashboardSetupStatus(any()) }
    }

    @Test
    fun `refreshes setup data again when another business requires setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        val first = Uuid.random()
        val second = Uuid.random()
        fixture.setupStatus.value = setupRequired(first)
        fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(second)

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.refreshDashboardSetupStatus(second) }
    }

    @Test
    fun `refreshes setup data of business awaiting setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        fixture.sut()

        whenn()
        fixture.setupStatus.value = DashboardSetupStatus.AwaitingSetup(id, "Salon", emptySet())

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.refreshDashboardSetupStatus(id) }
    }

    @Test
    fun `does not refresh setup data when business is ready`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut()

        whenn()
        fixture.setupStatus.value = DashboardSetupStatus.Ready

        then()
        verifySuspend(VerifyMode.not) { fixture.refreshDashboardSetupStatus(any()) }
    }

    @Test
    fun `ignores setup data refresh failure`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.refreshDashboardSetupStatus(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired()

        then()
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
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
        assertEquals(1, sut.messages().size)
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
            listOf(DashboardRes.strings.dashboard_join_error_employees_limit.desc()),
            sut.messages().map { it.message },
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
        assertEquals(1, sut.messages().size)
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
    fun `shows business selection with business tab disabled when no business is selected`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val sut = fixture.sut()

            whenn()
            fixture.setupStatus.value =
                DashboardSetupStatus.BusinessNotSelected(listOf(stubBusiness()))

            then()
            assertEquals(HomeContent.BusinessNotSelected, sut.uiState.home.content)
            assertFalse(sut.businessTab.isEnabled)
        }

    @Test
    fun `offers the user businesses for selection`() = runUnitTest {
        given()
        val fixture = Fixture()
        val salon = stubBusiness(name = "Salon")
        val barber = stubBusiness(name = "Barber")
        fixture.setupStatus.value = DashboardSetupStatus.BusinessNotSelected(listOf(salon, barber))

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(
                OnboardingBusinessItem(salon.id, "Salon"),
                OnboardingBusinessItem(barber.id, "Barber"),
            ),
            sut.uiState.home.onboarding.businesses,
        )
    }

    @Test
    fun `offers no businesses for selection when the user has none`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.home.onboarding.businesses.isEmpty())
    }

    @Test
    fun `updates the offered businesses when they change`() = runUnitTest {
        given()
        val fixture = Fixture()
        val salon = stubBusiness(name = "Salon")
        fixture.setupStatus.value =
            DashboardSetupStatus.BusinessNotSelected(listOf(salon, stubBusiness(name = "Removed")))
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = DashboardSetupStatus.BusinessNotSelected(listOf(salon))

        then()
        assertEquals(
            listOf(OnboardingBusinessItem(salon.id, "Salon")),
            sut.uiState.home.onboarding.businesses,
        )
    }

    @Test
    fun `switches the dashboard to the selected business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val salon = stubBusiness(name = "Salon")
        fixture.setupStatus.value = DashboardSetupStatus.BusinessNotSelected(listOf(salon))
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.onBusinessClick?.invoke(
            sut.uiState.home.onboarding.businesses.single(),
        )

        then()
        verifySuspend(VerifyMode.exactly(1)) { fixture.switchDashboardBusiness(salon.id) }
    }

    @Test
    fun `shows mapped error when switching the dashboard business fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.switchDashboardBusiness(any()) } throws TestException()
        fixture.setupStatus.value = DashboardSetupStatus.BusinessNotSelected(listOf(stubBusiness()))
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.onBusinessClick?.invoke(
            sut.uiState.home.onboarding.businesses.single(),
        )

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `opens home when the dashboard business is lost while on the business tab`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.setupStatus.value = DashboardSetupStatus.Ready
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.BUSINESS

        whenn()
        fixture.setupStatus.value = DashboardSetupStatus.NoBusiness

        then()
        assertEquals(TabItem.Id.HOME, sut.uiState.tabItems.selectedItemId)
    }

    @Test
    fun `opens home when the dashboard business is lost while on the settings tab`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.setupStatus.value =
            DashboardSetupStatus.AwaitingSetup(Uuid.random(), "Salon", emptySet())
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.SETTINGS

        whenn()
        fixture.setupStatus.value = DashboardSetupStatus.NoBusiness

        then()
        assertEquals(TabItem.Id.HOME, sut.uiState.tabItems.selectedItemId)
    }

    @Test
    fun `opens home when the dashboard business is lost but other businesses remain`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.setupStatus.value = DashboardSetupStatus.Ready
            val sut = fixture.sut()
            sut.uiState.tabItems.selectedItemId = TabItem.Id.SETTINGS

            whenn()
            fixture.setupStatus.value =
                DashboardSetupStatus.BusinessNotSelected(listOf(stubBusiness()))

            then()
            assertEquals(TabItem.Id.HOME, sut.uiState.tabItems.selectedItemId)
        }

    @Test
    fun `keeps the selected tab while the dashboard business stays available`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.setupStatus.value = setupRequired()
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.SETTINGS

        whenn()
        fixture.setupStatus.value = DashboardSetupStatus.Ready

        then()
        assertEquals(TabItem.Id.SETTINGS, sut.uiState.tabItems.selectedItemId)
    }

    @Test
    fun `keeps the selected tab when the user never had a dashboard business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.SETTINGS

        whenn()
        fixture.setupStatus.value = DashboardSetupStatus.NoBusiness

        then()
        assertEquals(TabItem.Id.SETTINGS, sut.uiState.tabItems.selectedItemId)
    }

    @Test
    fun `refreshes business info on pull to refresh`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.refresh.onRefresh()

        then()
        verifySuspend(VerifyMode.exactly(2)) { fixture.refreshBusinessInfo(false) }
    }

    @Test
    fun `refreshes setup data of business that requires setup on pull to refresh`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        fixture.setupStatus.value = setupRequired(id)
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.refresh.onRefresh()

        then()
        verifySuspend(VerifyMode.exactly(2)) { fixture.refreshDashboardSetupStatus(id) }
    }

    @Test
    fun `refreshes setup data of business awaiting setup on pull to refresh`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        fixture.setupStatus.value = DashboardSetupStatus.AwaitingSetup(id, "Salon", emptySet())
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.refresh.onRefresh()

        then()
        verifySuspend(VerifyMode.exactly(2)) { fixture.refreshDashboardSetupStatus(id) }
    }

    @Test
    fun `does not refresh setup data on pull to refresh without a dashboard business`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.setupStatus.value =
                DashboardSetupStatus.BusinessNotSelected(listOf(stubBusiness()))
            val sut = fixture.sut()

            whenn()
            sut.uiState.home.onboarding.refresh.onRefresh()

            then()
            verifySuspend(VerifyMode.not) { fixture.refreshDashboardSetupStatus(any()) }
        }

    @Test
    fun `shows refreshing until pull to refresh completes`() = runUnitTest {
        given()
        val fixture = Fixture()
        val gate = CompletableDeferred<Unit>()
        fixture.setupStatus.value = setupRequired()
        everySuspend { fixture.refreshDashboardSetupStatus(any()) } calls { gate.await() }
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.refresh.onRefresh()
        val isRefreshingWhileLoading = sut.uiState.home.onboarding.refresh.isRefreshing
        gate.complete(Unit)

        then()
        assertEquals(
            listOf(true, false),
            listOf(isRefreshingWhileLoading, sut.uiState.home.onboarding.refresh.isRefreshing),
        )
    }

    @Test
    fun `shows mapped error and stops refreshing when pull to refresh fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.setupStatus.value = setupRequired()
        everySuspend { fixture.refreshDashboardSetupStatus(any()) } throws TestException()
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.refresh.onRefresh()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
        assertFalse(sut.uiState.home.onboarding.refresh.isRefreshing)
    }

    @Test
    fun `explains business creation failures`() = runUnitTest {
        listOf(
            CreateBusiness.Error.OwnedBusinessesLimitReached() to
                DashboardRes.strings.create_business_limit_reached_error,
            CreateBusiness.Error.InvalidName() to
                DashboardRes.strings.create_business_invalid_name_error,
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
                DashboardRes.strings.dashboard_create_dpa_required_title.desc(),
                dialog.title,
            )
            assertEquals(
                DashboardRes.strings.dashboard_create_dpa_required_message.desc(),
                dialog.message,
            )
            assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
            assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
        }

    @Test
    fun `opens privacy in settings from the legal documents dialog`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createBusiness(any()) } throws
            CreateBusiness.Error.LegalDocumentsNotAccepted()
        val sut = fixture.sut()
        sut.submitBusinessName("My business")

        whenn()
        sut.messages().single().tap(ActionType.POSITIVE)

        then()
        sut.assertShows(TabItem.Id.SETTINGS, DashboardHomeNavigationDestination.Privacy)
    }

    @Test
    fun `stays on home when the legal documents dialog is cancelled`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.createBusiness(any()) } throws
            CreateBusiness.Error.LegalDocumentsNotAccepted()
        val sut = fixture.sut()
        sut.submitBusinessName("My business")

        whenn()
        sut.messages().single().tap(ActionType.CANCEL)

        then()
        assertEquals(TabItem.Id.HOME, sut.uiState.tabItems.selectedItemId)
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

    private fun DashboardViewModel.assertShows(
        tab: TabItem.Id,
        destination: DashboardHomeNavigationDestination,
    ) {
        assertEquals(tab, uiState.tabItems.selectedItemId)
        assertEquals(listOf(destination), uiState.navigation.navigationDestination)
    }

    @Test
    fun `opens requests of tapped push on the selected tab`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.SETTINGS

        whenn()
        fixture.pushTarget.value = PushTarget.AppointmentRequests(Uuid.random())

        then()
        sut.assertShows(TabItem.Id.SETTINGS, DashboardHomeNavigationDestination.AppointmentRequests)
    }

    @Test
    fun `opens the schedule of a tapped day summary on home tab`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.SETTINGS

        whenn()
        fixture.pushTarget.value = PushTarget.AppointmentDay(Uuid.random(), LocalDate(2026, 12, 8))

        then()
        sut.assertShows(TabItem.Id.HOME, DashboardHomeNavigationDestination.Schedule)
    }

    @Test
    fun `opens appointment of tapped push on home tab`() = runUnitTest {
        given()
        val fixture = Fixture()
        val appointmentId = Uuid.random()
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.SETTINGS

        whenn()
        fixture.pushTarget.value = PushTarget.Appointment(Uuid.random(), appointmentId)

        then()
        sut.assertShows(
            TabItem.Id.HOME,
            DashboardHomeNavigationDestination.AppointmentDetails(appointmentId),
        )
    }

    @Test
    fun `opens employee of tapped push on business tab`() = runUnitTest {
        given()
        val fixture = Fixture()
        val employeeId = Uuid.random()
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.HOME

        whenn()
        fixture.pushTarget.value = PushTarget.Employee(Uuid.random(), employeeId)

        then()
        sut.assertShows(
            TabItem.Id.BUSINESS,
            DashboardHomeNavigationDestination.EmployeeDetails(employeeId),
        )
    }

    @Test
    fun `opens business data export of tapped push on business tab`() = runUnitTest {
        given()
        val fixture = Fixture()
        val businessId = Uuid.random()
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.HOME

        whenn()
        fixture.pushTarget.value = PushTarget.BusinessDataExport(businessId)

        then()
        sut.assertShows(
            TabItem.Id.BUSINESS,
            DashboardHomeNavigationDestination.BusinessDataExport(businessId),
        )
    }

    @Test
    fun `opens personal data export of tapped push on settings tab`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.HOME

        whenn()
        fixture.pushTarget.value = PushTarget.PersonalDataExport

        then()
        sut.assertShows(TabItem.Id.SETTINGS, DashboardHomeNavigationDestination.PersonalDataExport)
    }

    @Test
    fun `opens account deletion of tapped push on settings tab`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.HOME

        whenn()
        fixture.pushTarget.value = PushTarget.AccountDeletion

        then()
        sut.assertShows(TabItem.Id.SETTINGS, DashboardHomeNavigationDestination.DeleteAccount)
    }

    @Test
    fun `switches to business of tapped push before opening it`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut()
        val target = PushTarget.AppointmentRequests(Uuid.random())

        whenn()
        fixture.pushTarget.value = target

        then()
        verifySuspend { fixture.openPushTarget(target) }
    }

    @Test
    fun `stays where it is when business of tapped push is unavailable`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.openPushTarget(any()) } throws
            OpenPushTarget.Error.BusinessUnavailable()
        val sut = fixture.sut()
        sut.uiState.tabItems.selectedItemId = TabItem.Id.SETTINGS

        whenn()
        fixture.pushTarget.value = PushTarget.AppointmentRequests(Uuid.random())

        then()
        assertEquals(TabItem.Id.SETTINGS, sut.uiState.tabItems.selectedItemId)
        assertTrue(sut.uiState.navigation.navigationDestination.isEmpty())
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    private fun DashboardViewModel.successHaptics(): Int {
        return uiState.notifications.presentationNotification.count {
            it is PresentationNotification.SuccessHaptic
        }
    }

    @Test
    fun `says the rest is set up beforehand for a demo business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(isDemo = true)

        then()
        val onboarding = sut.uiState.home.onboarding
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_demo_subtitle.desc(),
            onboarding.setupSubtitle,
        )
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_demo_note.desc(),
            onboarding.setupNote,
        )
    }

    @Test
    fun `shows no setup note for a demo business without sample data`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(isDemo = true, hasSampleData = false)

        then()
        val onboarding = sut.uiState.home.onboarding
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_demo_subtitle.desc(),
            onboarding.setupSubtitle,
        )
        assertNull(onboarding.setupNote)
    }

    @Test
    fun `asks for every step without a note once the business is not a demo`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()
        fixture.setupStatus.value = setupRequired(isDemo = true)

        whenn()
        fixture.setupStatus.value = setupRequired(isDemo = false)

        then()
        val onboarding = sut.uiState.home.onboarding
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_setup_subtitle.desc(),
            onboarding.setupSubtitle,
        )
        assertNull(onboarding.setupNote)
    }

    @Test
    fun `shows notifications step open with its hint while it is to do`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.TO_DO)

        then()
        val onboarding = sut.uiState.home.onboarding
        assertFalse(onboarding.notificationsStep.isDone)
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_notifications_subtitle.desc(),
            onboarding.notificationsStep.subtitle,
        )
    }

    @Test
    fun `explains turned off notifications on notifications step`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.TURNED_OFF)

        then()
        val onboarding = sut.uiState.home.onboarding
        assertFalse(onboarding.notificationsStep.isDone)
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_notifications_off.desc(),
            onboarding.notificationsStep.subtitle,
        )
    }

    @Test
    fun `shows notifications step done with skipped hint once skipped`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.SKIPPED)

        then()
        val onboarding = sut.uiState.home.onboarding
        assertTrue(onboarding.notificationsStep.isDone)
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_notifications_skipped.desc(),
            onboarding.notificationsStep.subtitle,
        )
    }

    @Test
    fun `shows notifications step done with its hint once notifications are on`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.DONE)

        then()
        val onboarding = sut.uiState.home.onboarding
        assertTrue(onboarding.notificationsStep.isDone)
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_notifications_subtitle.desc(),
            onboarding.notificationsStep.subtitle,
        )
    }

    @Test
    fun `turns on notifications on notifications step click`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.TO_DO)
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.notificationsStep.onClick?.invoke()

        then()
        verifySuspend { fixture.turnOnNotifications() }
    }

    @Test
    fun `plays success haptic when notifications are turned on`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.TO_DO)
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.notificationsStep.onClick?.invoke()

        then()
        assertEquals(1, sut.successHaptics())
    }

    @Test
    fun `does not play success haptic when notifications are not turned on`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.turnOnNotifications() } throws TestException()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.TO_DO)
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.notificationsStep.onClick?.invoke()

        then()
        assertEquals(0, sut.successHaptics())
    }

    @Test
    fun `shows nothing when the notifications prompt is declined`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.turnOnNotifications() } throws
            TurnOnNotifications.Error.PermissionDenied()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.TO_DO)
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.notificationsStep.onClick?.invoke()

        then()
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `shows mapped error when turning on notifications fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.turnOnNotifications() } throws TestException()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.TO_DO)
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.notificationsStep.onClick?.invoke()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `opens app settings on notifications step click while notifications are turned off`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.setupStatus.value =
                setupRequired(notificationsStep = NotificationsStep.TURNED_OFF)
            val sut = fixture.sut()

            whenn()
            sut.uiState.home.onboarding.notificationsStep.onClick?.invoke()

            then()
            verify { fixture.device.openAppSettings() }
            verifySuspend(VerifyMode.not) { fixture.turnOnNotifications() }
        }

    @Test
    fun `skips notifications step on skip click`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.TO_DO)
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.notificationsStep.skip.onClick?.invoke()

        then()
        verifySuspend { fixture.skipNotificationsStep() }
    }

    @Test
    fun `shows mapped error when skipping notifications step fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.skipNotificationsStep() } throws TestException()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.TO_DO)
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.notificationsStep.skip.onClick?.invoke()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `labels the skip action of notifications step`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_notifications_skip.desc(),
            sut.uiState.home.onboarding.notificationsStep.skip.text,
        )
    }

    @Test
    fun `stops skip loading once notifications step is skipped`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.notificationsStep.skip.onClick?.invoke()

        then()
        assertFalse(sut.uiState.home.onboarding.notificationsStep.skip.isLoading)
    }

    @Test
    fun `titles setup steps in their order`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        val onboarding = sut.uiState.home.onboarding
        assertEquals(
            listOf(
                DashboardRes.strings.dashboard_onboarding_booking_title.desc(),
                DashboardRes.strings.dashboard_onboarding_service_title.desc(),
                DashboardRes.strings.dashboard_onboarding_hours_title.desc(),
                DashboardRes.strings.dashboard_onboarding_link_title.desc(),
                DashboardRes.strings.dashboard_onboarding_notifications_title.desc(),
            ),
            listOf(
                onboarding.appointmentsStep.title,
                onboarding.serviceStep.title,
                onboarding.workHoursStep.title,
                onboarding.bookingLinkStep.title,
                onboarding.notificationsStep.title,
            ),
        )
    }

    @Test
    fun `shows its hint on online booking step`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired()

        then()
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_booking_subtitle.desc(),
            sut.uiState.home.onboarding.appointmentsStep.subtitle,
        )
    }

    @Test
    fun `enables notifications step for a user who cannot edit anything`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(
            canEnableAppointments = false,
            canManageServices = false,
        )

        then()
        assertTrue(sut.uiState.home.onboarding.notificationsStep.isEnabled)
    }

    @Test
    fun `shows skip on notifications step while it is open`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.TURNED_OFF)

        then()
        assertTrue(sut.uiState.home.onboarding.notificationsStep.skip.isVisible)
    }

    @Test
    fun `hides skip on notifications step once it is answered`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(notificationsStep = NotificationsStep.SKIPPED)

        then()
        assertFalse(sut.uiState.home.onboarding.notificationsStep.skip.isVisible)
    }

    @Test
    fun `keeps the push token in sync with the notification permission`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        fixture.sut()

        then()
        assertEquals(1, fixture.pushTokenSyncs)
    }

    @Test
    fun `shows work hours and booking link steps as done once they are completed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(hasWorkHours = true, hasBookingLink = true)

        then()
        val onboarding = sut.uiState.home.onboarding
        assertEquals(
            listOf(true, true),
            listOf(onboarding.workHoursStep.isDone, onboarding.bookingLinkStep.isDone),
        )
    }

    @Test
    fun `shows work hours and booking link steps as open until they are completed`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired()

        then()
        val onboarding = sut.uiState.home.onboarding
        assertEquals(
            listOf(false, false, true, true),
            listOf(
                onboarding.workHoursStep.isDone,
                onboarding.bookingLinkStep.isDone,
                onboarding.workHoursStep.isEnabled,
                onboarding.bookingLinkStep.isEnabled,
            ),
        )
    }

    @Test
    fun `shows their hints on work hours and booking link steps`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired()

        then()
        val onboarding = sut.uiState.home.onboarding
        assertEquals(
            listOf(
                DashboardRes.strings.dashboard_onboarding_hours_subtitle.desc(),
                DashboardRes.strings.dashboard_onboarding_link_subtitle.desc(),
            ),
            listOf(onboarding.workHoursStep.subtitle, onboarding.bookingLinkStep.subtitle),
        )
    }

    @Test
    fun `dims work hours step and explains why for a user who cannot edit the business`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val sut = fixture.sut()

            whenn()
            fixture.setupStatus.value = setupRequired(canSetWorkHours = false)

            then()
            val step = sut.uiState.home.onboarding.workHoursStep
            assertFalse(step.isEnabled)
            assertEquals(
                DashboardRes.strings.dashboard_onboarding_hours_no_permission.desc(),
                step.subtitle,
            )
        }

    @Test
    fun `dims booking link step and explains why for a user who is not the owner`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        fixture.setupStatus.value = setupRequired(canSetBookingLink = false)

        then()
        val step = sut.uiState.home.onboarding.bookingLinkStep
        assertFalse(step.isEnabled)
        assertEquals(
            DashboardRes.strings.dashboard_onboarding_link_not_owner.desc(),
            step.subtitle,
        )
    }

    @Test
    fun `shows regular hints on done work hours and booking link steps the user cannot change`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val sut = fixture.sut()

            whenn()
            fixture.setupStatus.value = setupRequired(
                hasWorkHours = true,
                hasBookingLink = true,
                canSetWorkHours = false,
                canSetBookingLink = false,
            )

            then()
            val onboarding = sut.uiState.home.onboarding
            assertEquals(
                listOf(
                    DashboardRes.strings.dashboard_onboarding_hours_subtitle.desc(),
                    DashboardRes.strings.dashboard_onboarding_link_subtitle.desc(),
                ),
                listOf(onboarding.workHoursStep.subtitle, onboarding.bookingLinkStep.subtitle),
            )
        }

    @Test
    fun `navigates to work hours of business that requires setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.setupStatus.value = setupRequired()
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.workHoursStep.onClick?.invoke()

        then()
        assertEquals(
            listOf<DashboardHomeNavigationDestination>(
                DashboardHomeNavigationDestination.SetWorkHours,
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `navigates to booking link of business that requires setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        val id = Uuid.random()
        fixture.setupStatus.value = setupRequired(id)
        val sut = fixture.sut()

        whenn()
        sut.uiState.home.onboarding.bookingLinkStep.onClick?.invoke()

        then()
        assertEquals(
            listOf<DashboardHomeNavigationDestination>(
                DashboardHomeNavigationDestination.ChooseBookingLink(id),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }
}
