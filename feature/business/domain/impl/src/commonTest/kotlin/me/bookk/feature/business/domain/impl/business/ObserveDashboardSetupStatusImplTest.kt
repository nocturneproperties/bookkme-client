package me.bookk.feature.business.domain.impl.business

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.feature.authorization.domain.api.UserProfileCRUD
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import me.bookk.feature.authorization.domain.entity.UserProfile
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.api.entity.BusinessLink
import me.bookk.feature.business.domain.api.entity.BusinessResource
import me.bookk.feature.business.domain.api.entity.DashboardSetupStatus
import me.bookk.feature.business.domain.api.entity.NotificationsStep
import me.bookk.feature.business.domain.api.entity.ResourcePermission
import me.bookk.feature.business.domain.api.entity.UserBusinessInfo
import me.bookk.feature.business.domain.api.link.GetBusinessLink
import me.bookk.feature.business.domain.api.notifications.ObserveNotificationsStep
import me.bookk.feature.business.domain.api.plugin.IsAppointmentsPluginEnabled
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import me.bookk.feature.business.domain.datasource.DashboardSetupDataSource
import me.bookk.feature.business.domain.impl.stubBusiness
import me.bookk.feature.business.domain.impl.stubBusinessPermissions
import me.bookk.feature.business.domain.impl.stubService
import me.bookk.feature.services.domain.api.service.GetServices
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveDashboardSetupStatusImplTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class Fixture {
        val businessDataSource = mock<BusinessDataSource>()
        val isAppointmentsPluginEnabled = mock<IsAppointmentsPluginEnabled>()
        val getServices = mock<GetServices>()
        val observeNotificationsStep = mock<ObserveNotificationsStep>()
        val getBusinessLink = mock<GetBusinessLink>()
        val userProfileCRUD = mock<UserProfileCRUD> {
            every { observe() } returns
                flowOf(UserProfile(USER_ID, "Anna", "Nowak", "anna@example.com"))
        }
        val dashboardSetupDataSource = mock<DashboardSetupDataSource> {
            every { observeSetupFinished(any()) } returns flowOf(false)
            everySuspend { saveSetupFinished(any()) } returns Unit
        }
        val sut = ObserveDashboardSetupStatusImpl(
            businessDataSource,
            isAppointmentsPluginEnabled,
            getServices,
            observeNotificationsStep,
            getBusinessLink,
            userProfileCRUD,
            dashboardSetupDataSource,
        )
    }

    private fun businessWith(
        canEditBusiness: Boolean = false,
        canEditServices: Boolean = false,
        canEditClients: Boolean = false,
        canViewServices: Boolean = true,
        canViewClients: Boolean = true,
        isScheduleSet: Boolean = true,
        ownerId: Uuid = Uuid.random(),
    ): Business {
        return stubBusiness(
            isScheduleSet = isScheduleSet,
            ownerId = ownerId,
            permissions = stubBusinessPermissions()
                .copy(
                    business = ResourcePermission(view = true, update = canEditBusiness),
                    services =
                    ResourcePermission(view = canViewServices, update = canEditServices),
                    clients =
                    ResourcePermission(view = canViewClients, update = canEditClients),
                ),
        )
    }

    private fun ownedBusiness(isScheduleSet: Boolean = true): Business {
        return businessWith(
            canEditBusiness = true,
            canEditServices = true,
            canEditClients = true,
            isScheduleSet = isScheduleSet,
            ownerId = USER_ID,
        )
    }

    private fun Fixture.stub(
        business: Business,
        isAppointmentsEnabled: Boolean?,
        services: List<Service> = emptyList(),
        notificationsStep: NotificationsStep = NotificationsStep.DONE,
        hasBookingLink: Boolean = true,
    ) {
        every { observeNotificationsStep() } returns flowOf(notificationsStep)
        every { getBusinessLink.flow(business.id) } returns
            flowOf(BusinessLink(business.id, "salon").takeIf { hasBookingLink })
        every { businessDataSource.observeUserBusinessInfoInDb() } returns
            flowOf(UserBusinessInfo(business.id, listOf(business)))
        every { isAppointmentsPluginEnabled.flow(business.id) } returns
            flowOf(isAppointmentsEnabled)
        every { getServices.flow() } returns flowOf(services)
    }

    private fun setupRequired(
        business: Business,
        isAppointmentsEnabled: Boolean = false,
        hasServices: Boolean = false,
        canManageServices: Boolean = business.permissions.services.update,
        missingViewPermissions: Set<BusinessResource> = emptySet(),
        notificationsStep: NotificationsStep = NotificationsStep.DONE,
        hasBookingLink: Boolean = true,
        hasWorkHours: Boolean = business.isScheduleSet,
        hasSampleData: Boolean = false,
    ): DashboardSetupStatus.SetupRequired {
        return DashboardSetupStatus.SetupRequired(
            businessId = business.id,
            isAppointmentsEnabled = isAppointmentsEnabled,
            hasServices = hasServices,
            hasWorkHours = hasWorkHours,
            hasBookingLink = hasBookingLink,
            canEnableAppointments = business.permissions.business.update,
            canManageServices = canManageServices,
            canSetWorkHours = business.permissions.business.update,
            canSetBookingLink = business.ownerId == USER_ID,
            missingViewPermissions = missingViewPermissions,
            notificationsStep = notificationsStep,
            isDemo = business.isDemo,
            hasSampleData = hasSampleData,
        )
    }

    private fun awaitingSetup(
        business: Business,
        missingViewPermissions: Set<BusinessResource> = emptySet(),
    ): DashboardSetupStatus.AwaitingSetup {
        return DashboardSetupStatus.AwaitingSetup(
            business.id,
            business.name,
            missingViewPermissions,
        )
    }

    @Test
    fun `emits no business when user has no businesses`() = runUnitTest {
        given()
        val fixture = Fixture()
        every { fixture.businessDataSource.observeUserBusinessInfoInDb() } returns
            flowOf(UserBusinessInfo(null, emptyList()))

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(DashboardSetupStatus.NoBusiness, result)
    }

    @Test
    fun `emits business not selected with user businesses when there is no dashboard business`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val businesses = listOf(stubBusiness(), stubBusiness())
            every { fixture.businessDataSource.observeUserBusinessInfoInDb() } returns
                flowOf(UserBusinessInfo(null, businesses))

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(DashboardSetupStatus.BusinessNotSelected(businesses), result)
        }

    private fun Fixture.stubUnloadedDemo(
        notificationsStep: NotificationsStep,
        kind: DemoBusinessKind = DemoBusinessKind.GENERAL,
    ): Business {
        val demoDetails = Business.DemoDetails(
            startedAt = Instant.parse("2026-12-17T10:00:00Z"),
            expiresAt = Instant.parse("2026-12-31T10:00:00Z"),
            kind = kind,
        )
        val business = ownedBusiness(isScheduleSet = false)
            .copy(isDemo = true, demoDetails = demoDetails)
        return business.also {
            stub(
                it,
                isAppointmentsEnabled = null,
                notificationsStep = notificationsStep,
                hasBookingLink = false,
            )
        }
    }

    @Test
    fun `leaves only the notifications step open for a demo business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = fixture.stubUnloadedDemo(NotificationsStep.TO_DO)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(
            setupRequired(
                business,
                isAppointmentsEnabled = true,
                hasServices = true,
                hasWorkHours = true,
                hasBookingLink = true,
                notificationsStep = NotificationsStep.TO_DO,
                hasSampleData = true,
            ),
            result,
        )
    }

    @Test
    fun `tells that a demo business started without sample data`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUnloadedDemo(NotificationsStep.TO_DO, DemoBusinessKind.EMPTY)

        whenn()
        val result = fixture.sut().first()

        then()
        val setup = assertIs<DashboardSetupStatus.SetupRequired>(result)
        assertTrue(setup.isDemo)
        assertFalse(setup.hasSampleData)
    }

    @Test
    fun `is ready for a demo business once notifications are turned on`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stubUnloadedDemo(NotificationsStep.DONE)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(DashboardSetupStatus.Ready, result)
    }

    @Test
    fun `remembers the setup of a demo business once notifications are skipped`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = fixture.stubUnloadedDemo(NotificationsStep.SKIPPED)

        whenn()
        fixture.sut().first()

        then()
        verifySuspend { fixture.dashboardSetupDataSource.saveSetupFinished(business.id) }
    }

    @Test
    fun `emits setup required with no steps done for a new owned business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = ownedBusiness()
        fixture.stub(business, isAppointmentsEnabled = false)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(setupRequired(business), result)
    }

    @Test
    fun `treats unknown plugin state as not enabled`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = ownedBusiness()
        fixture.stub(
            business,
            isAppointmentsEnabled = null,
            services = listOf(stubService()),
        )

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(
            setupRequired(business, hasServices = true),
            result,
        )
    }

    @Test
    fun `marks plugin step done when appointments are enabled`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = ownedBusiness()
        fixture.stub(business, isAppointmentsEnabled = true)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(setupRequired(business, isAppointmentsEnabled = true), result)
    }

    @Test
    fun `marks service step done when business has a service`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = ownedBusiness()
        fixture.stub(
            business,
            isAppointmentsEnabled = false,
            services = listOf(stubService()),
        )

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(
            setupRequired(business, hasServices = true),
            result,
        )
    }

    @Test
    fun `emits ready when every step is done`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stub(
            ownedBusiness(),
            isAppointmentsEnabled = true,
            services = listOf(stubService()),
        )

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(DashboardSetupStatus.Ready, result)
    }

    @Test
    fun `emits ready for a user without edit permissions once every step is done`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stub(
            businessWith(),
            isAppointmentsEnabled = true,
            services = listOf(stubService()),
        )

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(DashboardSetupStatus.Ready, result)
    }

    @Test
    fun `emits awaiting setup when user cannot edit anything and setup is incomplete`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = businessWith()
            fixture.stub(business, isAppointmentsEnabled = true)

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(awaitingSetup(business), result)
        }

    @Test
    fun `emits setup required for a user who can only edit services while service step is missing`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = businessWith(canEditServices = true)
            fixture.stub(
                business,
                isAppointmentsEnabled = true,
            )

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(
                setupRequired(
                    business,
                    isAppointmentsEnabled = true,
                ),
                result,
            )
        }

    @Test
    fun `emits awaiting setup for a user who can only edit services once a service exists`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = businessWith(canEditServices = true)
            fixture.stub(
                business,
                isAppointmentsEnabled = false,
                services = listOf(stubService()),
            )

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(awaitingSetup(business), result)
        }

    @Test
    fun `emits setup required for a user who can only edit business while plugin is disabled`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = businessWith(canEditBusiness = true)
            fixture.stub(business, isAppointmentsEnabled = false)

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(setupRequired(business), result)
        }

    @Test
    fun `emits awaiting setup for a user who can only edit business once plugin is enabled`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = businessWith(canEditBusiness = true)
            fixture.stub(business, isAppointmentsEnabled = true)

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(awaitingSetup(business), result)
        }

    @Test
    fun `reports missing services view permission while awaiting setup`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith(canViewServices = false)
        fixture.stub(business, isAppointmentsEnabled = true)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(awaitingSetup(business, setOf(BusinessResource.SERVICES)), result)
    }

    @Test
    fun `reports missing services view permission on the checklist of a user who can edit the business`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = businessWith(canEditBusiness = true, canViewServices = false)
            fixture.stub(business, isAppointmentsEnabled = false)

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(
                setupRequired(business, missingViewPermissions = setOf(BusinessResource.SERVICES)),
                result,
            )
        }

    @Test
    fun `does not let a user manage services they cannot view`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith(canEditServices = true, canViewServices = false)
        fixture.stub(business, isAppointmentsEnabled = true)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(awaitingSetup(business, setOf(BusinessResource.SERVICES)), result)
    }

    @Test
    fun `recomputes when user joins a business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val businesses = MutableSharedFlow<UserBusinessInfo>(replay = 1).apply {
            tryEmit(UserBusinessInfo(null, emptyList()))
        }
        val business = businessWith()
        fixture.stub(business, isAppointmentsEnabled = false)
        every { fixture.businessDataSource.observeUserBusinessInfoInDb() } returns businesses
        val results = mutableListOf<DashboardSetupStatus>()
        val job = launch(Dispatchers.Unconfined) { fixture.sut().collect { results.add(it) } }

        whenn()
        businesses.emit(UserBusinessInfo(business.id, listOf(business)))

        then()
        job.cancel()
        assertEquals(listOf(DashboardSetupStatus.NoBusiness, awaitingSetup(business)), results)
    }

    @Test
    fun `goes straight from business selection to the created business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val existing = stubBusiness()
        val created = ownedBusiness()
        val businesses = MutableSharedFlow<UserBusinessInfo>(replay = 1).apply {
            tryEmit(UserBusinessInfo(null, listOf(existing)))
        }
        fixture.stub(created, isAppointmentsEnabled = false)
        every { fixture.businessDataSource.observeUserBusinessInfoInDb() } returns businesses
        val results = mutableListOf<DashboardSetupStatus>()
        val job = launch(Dispatchers.Unconfined) { fixture.sut().collect { results.add(it) } }

        whenn()
        businesses.emit(UserBusinessInfo(created.id, listOf(existing, created)))

        then()
        job.cancel()
        assertEquals(
            listOf(
                DashboardSetupStatus.BusinessNotSelected(listOf(existing)),
                setupRequired(created),
            ),
            results,
        )
    }

    @Test
    fun `recomputes when plugin gets enabled for the same business`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = ownedBusiness()
        val pluginState = MutableSharedFlow<Boolean?>(replay = 1).apply { tryEmit(false) }
        fixture.stub(
            business,
            isAppointmentsEnabled = false,
            services = listOf(stubService()),
        )
        every { fixture.isAppointmentsPluginEnabled.flow(business.id) } returns pluginState
        val results = mutableListOf<DashboardSetupStatus>()
        val job = launch(Dispatchers.Unconfined) { fixture.sut().collect { results.add(it) } }

        whenn()
        pluginState.emit(true)

        then()
        job.cancel()
        assertEquals(
            listOf(
                setupRequired(
                    business,
                    hasServices = true,
                ),
                DashboardSetupStatus.Ready,
            ),
            results,
        )
    }

    private fun Fixture.stubEveryOtherStepDone(
        business: Business,
        notificationsStep: NotificationsStep,
    ) {
        stub(
            business,
            isAppointmentsEnabled = true,
            services = listOf(stubService()),
            notificationsStep = notificationsStep,
        )
    }

    @Test
    fun `emits setup required while notifications step is open and every other step is done`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = ownedBusiness()
            fixture.stubEveryOtherStepDone(business, NotificationsStep.TO_DO)

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(
                setupRequired(
                    business,
                    isAppointmentsEnabled = true,
                    hasServices = true,
                    notificationsStep = NotificationsStep.TO_DO,
                ),
                result,
            )
        }

    @Test
    fun `emits setup required while notifications are turned off and every other step is done`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = ownedBusiness()
            fixture.stubEveryOtherStepDone(business, NotificationsStep.TURNED_OFF)

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(
                setupRequired(
                    business,
                    isAppointmentsEnabled = true,
                    hasServices = true,
                    notificationsStep = NotificationsStep.TURNED_OFF,
                ),
                result,
            )
        }

    @Test
    fun `emits ready when notifications step is skipped and every other step is done`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = ownedBusiness()
            fixture.stubEveryOtherStepDone(business, NotificationsStep.SKIPPED)

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(DashboardSetupStatus.Ready, result)
        }

    @Test
    fun `emits setup required for a user who cannot edit anything while notifications step is open`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = businessWith()
            fixture.stub(
                business,
                isAppointmentsEnabled = false,
                notificationsStep = NotificationsStep.TO_DO,
            )

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(
                setupRequired(business, notificationsStep = NotificationsStep.TO_DO),
                result,
            )
        }

    @Test
    fun `emits awaiting setup for a user who cannot edit anything once notifications step is skipped`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = businessWith()
            fixture.stub(
                business,
                isAppointmentsEnabled = false,
                notificationsStep = NotificationsStep.SKIPPED,
            )

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(awaitingSetup(business), result)
        }

    @Test
    fun `emits ready once notifications get turned on after every other step is done`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = ownedBusiness()
            val notificationsStep = MutableSharedFlow<NotificationsStep>(replay = 1).apply {
                tryEmit(NotificationsStep.TO_DO)
            }
            fixture.stubEveryOtherStepDone(business, NotificationsStep.TO_DO)
            every { fixture.observeNotificationsStep() } returns notificationsStep
            val results = mutableListOf<DashboardSetupStatus>()
            val job = launch(Dispatchers.Unconfined) { fixture.sut().collect { results.add(it) } }

            whenn()
            notificationsStep.emit(NotificationsStep.DONE)

            then()
            job.cancel()
            assertEquals(DashboardSetupStatus.Ready, results.last())
        }

    @Test
    fun `emits ready once setup of the business was finished although a step is open again`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = ownedBusiness()
            fixture.stubEveryOtherStepDone(business, NotificationsStep.TURNED_OFF)
            every { fixture.dashboardSetupDataSource.observeSetupFinished(business.id) } returns
                flowOf(true)

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(DashboardSetupStatus.Ready, result)
        }

    @Test
    fun `remembers setup of the business as finished once every step is done`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = ownedBusiness()
        fixture.stubEveryOtherStepDone(business, NotificationsStep.DONE)

        whenn()
        fixture.sut().first()

        then()
        verifySuspend { fixture.dashboardSetupDataSource.saveSetupFinished(business.id) }
    }

    @Test
    fun `does not remember setup as finished while a step is open`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = ownedBusiness()
        fixture.stubEveryOtherStepDone(business, NotificationsStep.TO_DO)

        whenn()
        fixture.sut().first()

        then()
        verifySuspend(VerifyMode.not) { fixture.dashboardSetupDataSource.saveSetupFinished(any()) }
    }

    @Test
    fun `does not remember setup as finished while awaiting someone else`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith()
        fixture.stub(business, isAppointmentsEnabled = false)

        whenn()
        fixture.sut().first()

        then()
        verifySuspend(VerifyMode.not) { fixture.dashboardSetupDataSource.saveSetupFinished(any()) }
    }

    @Test
    fun `emits ready without any client`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.stub(
            ownedBusiness(),
            isAppointmentsEnabled = true,
            services = listOf(stubService()),
        )

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(DashboardSetupStatus.Ready, result)
    }

    @Test
    fun `emits awaiting setup for a user who can only edit clients`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith(canEditClients = true)
        fixture.stub(business, isAppointmentsEnabled = false)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(awaitingSetup(business), result)
    }

    @Test
    fun `does not report missing clients view permission`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith(canViewClients = false)
        fixture.stub(business, isAppointmentsEnabled = false)

        whenn()
        val result = fixture.sut().first()

        then()
        assertEquals(awaitingSetup(business), result)
    }

    @Test
    fun `emits setup required while the work hours were never saved and every other step is done`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = ownedBusiness(isScheduleSet = false)
            fixture.stubEveryOtherStepDone(business, NotificationsStep.DONE)

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(
                setupRequired(business, isAppointmentsEnabled = true, hasServices = true),
                result,
            )
        }

    @Test
    fun `emits setup required while the business has no booking link and every other step is done`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = ownedBusiness()
            fixture.stub(
                business,
                isAppointmentsEnabled = true,
                services = listOf(stubService()),
                hasBookingLink = false,
            )

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(
                setupRequired(
                    business,
                    isAppointmentsEnabled = true,
                    hasServices = true,
                    hasBookingLink = false,
                ),
                result,
            )
        }

    @Test
    fun `lets only the owner set the booking link`() = runUnitTest {
        given()
        val fixture = Fixture()
        val business = businessWith(canEditBusiness = true)
        fixture.stub(business, isAppointmentsEnabled = false, hasBookingLink = false)

        whenn()
        val result = fixture.sut().first() as DashboardSetupStatus.SetupRequired

        then()
        assertEquals(false, result.canSetBookingLink)
    }

    @Test
    fun `emits setup required for a user who can only edit business while the work hours were never saved`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = businessWith(canEditBusiness = true, isScheduleSet = false)
            fixture.stub(business, isAppointmentsEnabled = true, services = listOf(stubService()))

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(
                setupRequired(business, isAppointmentsEnabled = true, hasServices = true),
                result,
            )
        }

    @Test
    fun `emits awaiting setup for a user who is not the owner while only the booking link is missing`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = businessWith(canEditBusiness = true, canEditServices = true)
            fixture.stub(
                business,
                isAppointmentsEnabled = true,
                services = listOf(stubService()),
                hasBookingLink = false,
            )

            whenn()
            val result = fixture.sut().first()

            then()
            assertEquals(awaitingSetup(business), result)
        }

    @Test
    fun `emits ready once the owner sets the booking link after every other step is done`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            val business = ownedBusiness()
            val link = MutableSharedFlow<BusinessLink?>(replay = 1).apply { tryEmit(null) }
            fixture.stubEveryOtherStepDone(business, NotificationsStep.DONE)
            every { fixture.getBusinessLink.flow(business.id) } returns link
            val results = mutableListOf<DashboardSetupStatus>()
            val job = launch(Dispatchers.Unconfined) { fixture.sut().collect { results.add(it) } }

            whenn()
            link.emit(BusinessLink(business.id, "salon"))

            then()
            job.cancel()
            assertEquals(DashboardSetupStatus.Ready, results.last())
        }

    private companion object {
        val USER_ID = Uuid.random()
    }
}
