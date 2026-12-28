package me.bookk.client.di

import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import io.ktor.client.HttpClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import library.cache.api.PreferenceProvider
import library.cache.api.Preferences
import me.bookk.core.data.HttpClientType
import me.bookk.core.domain.fetch.PublicDataFetchAction
import me.bookk.core.domain.fetch.SignInAction
import me.bookk.core.domain.launch.ConfirmableAction
import me.bookk.core.domain.logout.LogOutAction
import me.bookk.core.presentation.error.ErrorMapper
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.database.ClientDaos
import me.bookk.database.DatabaseStorage
import me.bookk.database.DatabaseUnlocker
import me.bookk.database.dao.AppointmentDao
import me.bookk.database.dao.AppointmentRequestDao
import me.bookk.database.dao.AppointmentSettingsDao
import me.bookk.database.dao.BookableEmployeeDao
import me.bookk.database.dao.BookingInfoDao
import me.bookk.database.dao.BusinessDao
import me.bookk.database.dao.BusinessDataExportDao
import me.bookk.database.dao.LegalDocumentStatusDao
import me.bookk.database.dao.NotificationSettingsDao
import me.bookk.database.dao.PersonalDataExportDao
import me.bookk.database.dao.SavedBusinessDao
import me.bookk.database.dao.ServiceDao
import me.bookk.database.dao.ServiceGroupDao
import me.bookk.database.dao.UserProfileDao
import me.bookk.feature.appointments.domain.api.GetAppointmentFeatureFlags
import me.bookk.feature.appointments.domain.api.SaveBusiness
import me.bookk.feature.authorization.domain.api.GetTokenInfo
import me.bookk.feature.authorization.domain.api.LogOut
import me.bookk.feature.authorization.domain.api.RefreshToken
import me.bookk.feature.authorization.domain.api.SignInWithTelegram
import me.bookk.feature.authorization.domain.api.StartEmailChange
import me.bookk.feature.authorization.domain.datasource.authorization.AuthorizationDataSource
import me.bookk.feature.authorization.domain.entity.EmailVerification
import me.bookk.feature.authorization.presentation.screen.changeemail.ChangeEmailViewModel
import me.bookk.feature.authorization.presentation.screen.clientbootstrap.ClientBootstrapViewModel
import me.bookk.feature.authorization.presentation.screen.telegram.TelegramSignInViewModel
import me.bookk.feature.authorization.presentation.screen.verifyemail.VerifyEmailRequest
import me.bookk.feature.authorization.presentation.screen.verifyemail.VerifyEmailViewModel
import me.bookk.feature.booking.domain.api.GetBookingAppointmentDetails
import me.bookk.feature.booking.domain.api.GetBookingBusiness
import me.bookk.feature.booking.domain.api.GetBookingCatalog
import me.bookk.feature.booking.domain.api.GetBookingPreparation
import me.bookk.feature.booking.domain.api.GetBookingRequestDetails
import me.bookk.feature.booking.domain.api.GetBookingSlots
import me.bookk.feature.booking.domain.api.GetBookingSpecialists
import me.bookk.feature.booking.domain.api.GetBookingTimetable
import me.bookk.feature.booking.domain.api.GetBookings
import me.bookk.feature.booking.domain.api.GetBusinessMessage
import me.bookk.feature.booking.domain.api.GetSentBooking
import me.bookk.feature.booking.domain.api.SendBookingRequest
import me.bookk.feature.booking.domain.api.SetBookingServices
import me.bookk.feature.booking.domain.api.SetBookingSlot
import me.bookk.feature.booking.domain.api.SetBookingSpecialist
import me.bookk.feature.booking.domain.api.WithdrawBookingRequest
import me.bookk.feature.booking.domain.api.entity.SentBookingRequest
import me.bookk.feature.booking.domain.datasource.BookingPreparationDataSource
import me.bookk.feature.booking.domain.datasource.BookingSelection
import me.bookk.feature.booking.presentation.screen.bookings.BookingsViewModel
import me.bookk.feature.booking.presentation.screen.datetime.BookingDateTimeViewModel
import me.bookk.feature.booking.presentation.screen.details.BookingAppointmentDetailsViewModel
import me.bookk.feature.booking.presentation.screen.details.BookingRequestDetailsViewModel
import me.bookk.feature.booking.presentation.screen.review.BookingReviewViewModel
import me.bookk.feature.booking.presentation.screen.sent.BookingSentViewModel
import me.bookk.feature.booking.presentation.screen.services.BookingServicesViewModel
import me.bookk.feature.booking.presentation.screen.specialist.BookingSpecialistViewModel
import me.bookk.feature.business.domain.api.business.GetBusinesses
import me.bookk.feature.business.domain.api.link.ResolveBusinessLink
import me.bookk.feature.dashboard.presentation.screen.bookinglink.BookingLinkViewModel
import me.bookk.feature.dashboard.presentation.screen.clientbusinesses.ClientBusinessesViewModel
import me.bookk.feature.dashboard.presentation.screen.clienthome.ClientHomeViewModel
import me.bookk.feature.employees.domain.api.GetBookableEmployees
import me.bookk.feature.services.domain.api.service.GetBusinessServices
import me.bookk.feature.settings.presentation.accdelete.DeleteAccountViewModel
import me.bookk.feature.settings.presentation.confirmaction.ConfirmActionViewModel
import me.bookk.feature.settings.presentation.dashboard.SettingsDashboardViewModel
import me.bookk.feature.settings.presentation.deletionbanner.AccountDeletionBannerViewModel
import me.bookk.feature.settings.presentation.editprofile.EditProfileViewModel
import me.bookk.feature.settings.presentation.export.PersonalDataExportViewModel
import me.bookk.feature.settings.presentation.notifications.NotificationSettingsViewModel
import me.bookk.feature.settings.presentation.privacy.PrivacySettingsViewModel
import org.koin.core.Koin
import org.koin.core.context.loadKoinModules
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.mp.KoinPlatform
import kotlin.reflect.KClass
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.time.Instant
import kotlin.uuid.Uuid

class ClientAppTest {

    @BeforeTest
    fun setUp() {
        installNodeLocalStorage()
    }

    @AfterTest
    fun tearDown() {
        stopKoin()
        removeNodeLocalStorage()
    }

    private fun installNodeLocalStorage() {
        js("globalThis.localStorage = { removeItem: function (key) {} }")
    }

    private fun removeNodeLocalStorage() {
        js("delete globalThis.localStorage")
    }

    private fun startClientApp() {
        initClientApp()
        loadKoinModules(
            module {
                single<ClientDaos> { FakeClientDaos() }
                single<DatabaseStorage> { FakeDatabaseStorage() }
                single<DatabaseUnlocker> { FakeDatabaseUnlocker() }
            },
        )
    }

    private fun startClientAppWithFakePreferences(): FakePreferenceProvider {
        startClientApp()
        val preferences = FakePreferenceProvider()
        loadKoinModules(module { single<PreferenceProvider> { preferences } })
        return preferences
    }

    private class FakeDatabaseUnlocker : DatabaseUnlocker {
        override suspend fun unlock(key: ByteArray) {
        }
    }

    private class FakeDatabaseStorage : DatabaseStorage {
        override suspend fun isPersistent(): Boolean {
            return true
        }
    }

    private class FakeClientDaos : ClientDaos {
        val profile = mock<UserProfileDao> {
            every { observeProfile() } returns emptyFlow()
            everySuspend { clear() } returns Unit
        }
        val notificationSettings = mock<NotificationSettingsDao> {
            everySuspend { clear() } returns Unit
        }
        val legalDocumentStatus = mock<LegalDocumentStatusDao> {
            every { observeAll() } returns emptyFlow()
            everySuspend { clear() } returns Unit
        }
        val personalDataExport = mock<PersonalDataExportDao> {
            every { observe() } returns emptyFlow()
            everySuspend { clear() } returns Unit
        }
        val business = mock<BusinessDao> {
            every { observeAllBusinesses() } returns emptyFlow()
            every { observeBusinesses(any()) } returns emptyFlow()
            everySuspend { clear() } returns Unit
            everySuspend { clearDashboardBusiness() } returns Unit
        }
        val businessDataExport = mock<BusinessDataExportDao>()
        val savedBusiness = mock<SavedBusinessDao> {
            every { observeAll() } returns emptyFlow()
            everySuspend { clear() } returns Unit
        }
        val service = mock<ServiceDao> {
            every { observe(any()) } returns emptyFlow()
            everySuspend { clear() } returns Unit
        }
        val serviceGroup = mock<ServiceGroupDao> {
            everySuspend { clear() } returns Unit
        }
        val appointment = mock<AppointmentDao> {
            every { observeByStatuses(any(), any()) } returns emptyFlow()
            every { observeById(any()) } returns emptyFlow()
            everySuspend { clear() } returns Unit
        }
        val appointmentRequest = mock<AppointmentRequestDao> {
            every { observeByStatuses(any(), any()) } returns emptyFlow()
            every { observeById(any()) } returns emptyFlow()
            everySuspend { clear() } returns Unit
        }
        val appointmentSettings = mock<AppointmentSettingsDao>()
        val bookableEmployee = mock<BookableEmployeeDao> {
            every { observeEmployees(any()) } returns emptyFlow()
            everySuspend { clear() } returns Unit
        }
        val bookingInfo = mock<BookingInfoDao> {
            every { observe(any()) } returns emptyFlow()
            everySuspend { clear() } returns Unit
        }

        override fun profileDao(): UserProfileDao {
            return profile
        }

        override fun notificationSettingsDao(): NotificationSettingsDao {
            return notificationSettings
        }

        override fun legalDocumentStatusDao(): LegalDocumentStatusDao {
            return legalDocumentStatus
        }

        override fun personalDataExportDao(): PersonalDataExportDao {
            return personalDataExport
        }

        override fun businessDao(): BusinessDao {
            return business
        }

        override fun businessDataExportDao(): BusinessDataExportDao {
            return businessDataExport
        }

        override fun savedBusinessDao(): SavedBusinessDao {
            return savedBusiness
        }

        override fun serviceDao(): ServiceDao {
            return service
        }

        override fun serviceGroupDao(): ServiceGroupDao {
            return serviceGroup
        }

        override fun appointmentDao(): AppointmentDao {
            return appointment
        }

        override fun appointmentRequestDao(): AppointmentRequestDao {
            return appointmentRequest
        }

        override fun appointmentSettingsDao(): AppointmentSettingsDao {
            return appointmentSettings
        }

        override fun bookableEmployeeDao(): BookableEmployeeDao {
            return bookableEmployee
        }

        override fun bookingInfoDao(): BookingInfoDao {
            return bookingInfo
        }
    }

    private class FakePreferenceProvider : PreferenceProvider {
        val opened = mutableSetOf<String>()
        val cleared = mutableSetOf<String>()

        override fun get(fileName: String): Preferences {
            opened += fileName
            return FakePreferences { cleared += fileName }
        }

        override fun getEncrypted(fileName: String): Preferences {
            return get(fileName)
        }
    }

    private class FakePreferences(
        private val onClear: () -> Unit,
    ) : Preferences {
        override suspend fun <T : Any> get(key: Preferences.Key<T>, cls: KClass<T>): T? {
            return null
        }

        override fun <T : Any> getFlow(key: Preferences.Key<T>, cls: KClass<T>): Flow<T?> {
            return flowOf(null)
        }

        override suspend fun <T : Any> set(key: Preferences.Key<T>, value: T?, cls: KClass<T>) {
            return
        }

        override suspend fun setAll(entries: List<Preferences.Entry<*>>) {
            return
        }

        override suspend fun <T : Any> remove(key: Preferences.Key<T>, cls: KClass<T>) {
            return
        }

        override suspend fun clear() {
            onClear()
        }
    }

    @Test
    fun `opens the database with the server key on every sign-in`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val actions = KoinPlatform.getKoin().getAll<SignInAction>()

        then()
        assertEquals(1, actions.size)
    }

    @Test
    fun `provides the authenticated http client`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val client = KoinPlatform.getKoin().getOrNull<HttpClient>()

        then()
        assertNotNull(client)
    }

    @Test
    fun `provides the unauthenticated http client`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val client = KoinPlatform.getKoin().getOrNull<HttpClient>(named(HttpClientType.NO_AUTH))

        then()
        assertNotNull(client)
    }

    @Test
    fun `provides the token reader the client authenticates with`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val getTokenInfo = KoinPlatform.getKoin().getOrNull<GetTokenInfo>()

        then()
        assertNotNull(getTokenInfo)
    }

    @Test
    fun `provides the token refresher the client recovers expired sessions with`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val refreshToken = KoinPlatform.getKoin().getOrNull<RefreshToken>()

        then()
        assertNotNull(refreshToken)
    }

    @Test
    fun `provides telegram sign-in with everything it fetches after signing in`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val signInWithTelegram = KoinPlatform.getKoin().getOrNull<SignInWithTelegram>()

        then()
        assertNotNull(signInWithTelegram)
    }

    @Test
    fun `provides log out with every logout action`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val logOut = KoinPlatform.getKoin().getOrNull<LogOut>()

        then()
        assertNotNull(logOut)
    }

    @Test
    fun `provides the telegram sign-in view model for the launch data`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<TelegramSignInViewModel> {
            parametersOf("query_id=AAE&hash=abc")
        }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the telegram bootstrap view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<ClientBootstrapViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `keeps the started graph when the page opens again`() = runUnitTest {
        given()
        startClientApp()
        val client = KoinPlatform.getKoin().get<HttpClient>()

        whenn()
        startClientApp()

        then()
        assertSame(client, KoinPlatform.getKoin().get<HttpClient>())
    }

    @Test
    fun `provides the error mapper for presenting failures`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val errorMapper = KoinPlatform.getKoin().getOrNull<ErrorMapper>()

        then()
        assertNotNull(errorMapper)
    }

    @Test
    fun `provides the client businesses view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<ClientBusinessesViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the client home view model for the launch parameter`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<ClientHomeViewModel> { parametersOf("") }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the booking link view model for a link opened in a browser`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<BookingLinkViewModel> { parametersOf("") }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides saving the business a client opened`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val saveBusiness = KoinPlatform.getKoin().getOrNull<SaveBusiness>()

        then()
        assertNotNull(saveBusiness)
    }

    @Test
    fun `provides the business reader the client home names businesses with`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val getBusinesses = KoinPlatform.getKoin().getOrNull<GetBusinesses>()

        then()
        assertNotNull(getBusinesses)
    }

    @Test
    fun `provides resolving the business link a client opened`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val resolveBusinessLink = KoinPlatform.getKoin().getOrNull<ResolveBusinessLink>()

        then()
        assertNotNull(resolveBusinessLink)
    }

    @Test
    fun `provides the business services the services step lists`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val getBusinessServices = KoinPlatform.getKoin().getOrNull<GetBusinessServices>()

        then()
        assertNotNull(getBusinessServices)
    }

    @Test
    fun `provides the booking catalog the services step lists`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val getBookingCatalog = KoinPlatform.getKoin().getOrNull<GetBookingCatalog>()

        then()
        assertNotNull(getBookingCatalog)
    }

    @Test
    fun `provides the booking preparation the services step saves into`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val koin = KoinPlatform.getKoin()
        val useCases = listOf(
            koin.getOrNull<GetBookingPreparation>(),
            koin.getOrNull<SetBookingServices>(),
        )

        then()
        useCases.forEach { assertNotNull(it) }
    }

    @Test
    fun `keeps one booking preparation for every screen of the app`() = runUnitTest {
        given()
        startClientApp()
        val first = KoinPlatform.getKoin().get<BookingPreparationDataSource>()

        whenn()
        val second = KoinPlatform.getKoin().get<BookingPreparationDataSource>()

        then()
        assertSame(first, second)
    }

    @Test
    fun `provides the services view model for the opened business`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<BookingServicesViewModel> {
            parametersOf(Uuid.random())
        }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the bookable employees the specialist step lists`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val getBookableEmployees = KoinPlatform.getKoin().getOrNull<GetBookableEmployees>()

        then()
        assertNotNull(getBookableEmployees)
    }

    @Test
    fun `provides the booking specialists the specialist step lists and saves`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val koin = KoinPlatform.getKoin()
        val useCases = listOf(
            koin.getOrNull<GetBookingSpecialists>(),
            koin.getOrNull<SetBookingSpecialist>(),
        )

        then()
        useCases.forEach { assertNotNull(it) }
    }

    @Test
    fun `provides the specialist view model for the opened business`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<BookingSpecialistViewModel> {
            parametersOf(Uuid.random())
        }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the timetable and free slots the date and time step shows and saves`() =
        runUnitTest {
            given()
            startClientApp()

            whenn()
            val koin = KoinPlatform.getKoin()
            val useCases = listOf(
                koin.getOrNull<GetBookingTimetable>(),
                koin.getOrNull<GetBookingSlots>(),
                koin.getOrNull<SetBookingSlot>(),
            )

            then()
            useCases.forEach { assertNotNull(it) }
        }

    @Test
    fun `provides the date and time view model for the opened business`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<BookingDateTimeViewModel> {
            parametersOf(Uuid.random())
        }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the business message and sending the request the review step uses`() =
        runUnitTest {
            given()
            startClientApp()

            whenn()
            val koin = KoinPlatform.getKoin()
            val useCases = listOf(
                koin.getOrNull<GetBusinessMessage>(),
                koin.getOrNull<SendBookingRequest>(),
            )

            then()
            useCases.forEach { assertNotNull(it) }
        }

    @Test
    fun `provides the review view model for the opened business`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<BookingReviewViewModel> {
            parametersOf(Uuid.random())
        }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the sent request the request sent step shows`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val useCase = KoinPlatform.getKoin().getOrNull<GetSentBooking>()

        then()
        assertNotNull(useCase)
    }

    @Test
    fun `provides the request sent view model for the sent request`() = runUnitTest {
        given()
        startClientApp()
        val request = SentBookingRequest(Uuid.random(), Uuid.random(), Instant.fromEpochSeconds(0))

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<BookingSentViewModel> {
            parametersOf(request)
        }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the request, appointment, business and withdrawal the details screens use`() =
        runUnitTest {
            given()
            startClientApp()

            whenn()
            val koin = KoinPlatform.getKoin()
            val useCases = listOf(
                koin.getOrNull<GetBookingRequestDetails>(),
                koin.getOrNull<GetBookingAppointmentDetails>(),
                koin.getOrNull<GetBookingBusiness>(),
                koin.getOrNull<WithdrawBookingRequest>(),
            )

            then()
            useCases.forEach { assertNotNull(it) }
        }

    @Test
    fun `provides the request details view model for the opened request`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<BookingRequestDetailsViewModel> {
            parametersOf(Uuid.random())
        }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the appointment details view model for the opened appointment`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<BookingAppointmentDetailsViewModel> {
            parametersOf(Uuid.random())
        }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the bookings the bookings screen pages through`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val getBookings = KoinPlatform.getKoin().getOrNull<GetBookings>()

        then()
        assertNotNull(getBookings)
    }

    @Test
    fun `provides the bookings view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<BookingsViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the settings view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<SettingsDashboardViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the booking profile view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<EditProfileViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the change email view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<ChangeEmailViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the verify email view model for the pending email change`() = runUnitTest {
        given()
        startClientApp()
        val pendingEmailChange = StartEmailChange.PendingEmailChange(
            email = "anna@example.com",
            verification = EmailVerification(
                id = Uuid.random(),
                expiresAt = Instant.fromEpochSeconds(0),
                resendAvailableAt = Instant.fromEpochSeconds(0),
            ),
        )

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<VerifyEmailViewModel> {
            parametersOf(VerifyEmailRequest.EmailChange(pendingEmailChange))
        }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the notification settings view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<NotificationSettingsViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the privacy settings view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<PrivacySettingsViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the personal data export view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<PersonalDataExportViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the delete account view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<DeleteAccountViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the account deletion banner view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<AccountDeletionBannerViewModel>()

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `provides the telegram action confirmation view model`() = runUnitTest {
        given()
        startClientApp()

        whenn()
        val viewModel = KoinPlatform.getKoin().getOrNull<ConfirmActionViewModel> {
            parametersOf(ConfirmableAction.EXPORT_PERSONAL_DATA, "auth_date=1&hash=00")
        }

        then()
        assertNotNull(viewModel)
        viewModel.onCleared()
    }

    @Test
    fun `clears every table the client app writes when the session ends`() = runUnitTest {
        given()
        startClientAppWithFakePreferences()
        val koin = KoinPlatform.getKoin()
        val daos = koin.get<ClientDaos>() as FakeClientDaos

        whenn()
        koin.localLogOutActions().forEach { it.doOnLogOut() }

        then()
        verifySuspend { daos.profile.clear() }
        verifySuspend { daos.notificationSettings.clear() }
        verifySuspend { daos.legalDocumentStatus.clear() }
        verifySuspend { daos.personalDataExport.clear() }
        verifySuspend { daos.business.clear() }
        verifySuspend { daos.business.clearDashboardBusiness() }
        verifySuspend { daos.savedBusiness.clear() }
        verifySuspend { daos.service.clear() }
        verifySuspend { daos.serviceGroup.clear() }
        verifySuspend { daos.appointment.clear() }
        verifySuspend { daos.appointmentRequest.clear() }
        verifySuspend { daos.bookableEmployee.clear() }
        verifySuspend { daos.bookingInfo.clear() }
    }

    @Test
    fun `clears every preferences bucket holding user data when the session ends`() = runUnitTest {
        given()
        val preferences = startClientAppWithFakePreferences()
        val koin = KoinPlatform.getKoin()
        val actions = koin.localLogOutActions()

        whenn()
        actions.forEach { it.doOnLogOut() }

        then()
        val userBuckets = preferences.opened - INSTALL_PREFERENCE_BUCKETS - SESSION_PREFERENCES
        assertEquals(userBuckets, preferences.cleared)
        assertTrue(preferences.cleared.containsAll(SYNC_PREFERENCE_BUCKETS))
    }

    @Test
    fun `fetches the feature flags with the public data`() = runUnitTest {
        given()
        startClientAppWithFakePreferences()

        whenn()
        val actions = KoinPlatform.getKoin().getAll<PublicDataFetchAction>()

        then()
        assertEquals(1, actions.filterIsInstance<GetAppointmentFeatureFlags>().size)
    }

    @Test
    fun `keeps the feature flags when the session ends`() = runUnitTest {
        given()
        val preferences = startClientAppWithFakePreferences()
        val koin = KoinPlatform.getKoin()
        koin.get<GetAppointmentFeatureFlags>()

        whenn()
        koin.localLogOutActions().forEach { it.doOnLogOut() }

        then()
        assertTrue(FEATURE_FLAGS_PREFERENCES in preferences.opened)
        assertTrue(FEATURE_FLAGS_PREFERENCES !in preferences.cleared)
    }

    @Test
    fun `forgets the booking being prepared when the session ends`() = runUnitTest {
        given()
        startClientAppWithFakePreferences()
        val koin = KoinPlatform.getKoin()
        val businessId = Uuid.random()
        val preparation = koin.get<BookingPreparationDataSource>()
        preparation.saveSelection(businessId, BookingSelection(specialistId = Uuid.random()))

        whenn()
        koin.localLogOutActions().forEach { it.doOnLogOut() }

        then()
        assertEquals(BookingSelection(), preparation.observeSelection(businessId).first())
    }

    private fun Koin.localLogOutActions(): List<LogOutAction> {
        return getAll<LogOutAction>().filterNot { it is AuthorizationDataSource }
    }

    private companion object {
        val INSTALL_PREFERENCE_BUCKETS = setOf("notification_prefs")
        val SYNC_PREFERENCE_BUCKETS = setOf(
            "appointment_requests_prefs",
            "services_prefs",
            "service_groups_prefs",
        )
        const val SESSION_PREFERENCES = "authorization_prefs"
        const val FEATURE_FLAGS_PREFERENCES = "appointment_feature_flags_prefs"
    }
}
