package me.bookk.feature.authorization.presentation.screen.demo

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
import library.device.api.DeviceFacade
import me.bookk.android.feature.authorization.resources.AuthRes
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
import me.bookk.designsystem.uistate.ValidationState
import me.bookk.feature.authorization.domain.api.GetSignUpLegalDocuments
import me.bookk.feature.authorization.domain.api.StartDemo
import me.bookk.feature.authorization.domain.entity.AcceptedLegalDocuments
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocument
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocument.Document
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocuments
import me.bookk.feature.authorization.presentation.FakeAuthStateFactory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DemoViewModelTest {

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
        val documents = SignUpLegalDocuments(
            privacyPolicy = SignUpLegalDocument(
                Document.PRIVACY_POLICY,
                "privacy-v3",
                "https://example.com/privacy",
            ),
            termsOfService = SignUpLegalDocument(
                Document.TERMS_OF_SERVICE,
                "terms-v2",
                "https://example.com/terms",
            ),
            dataProcessingAgreement = SignUpLegalDocument(
                Document.DATA_PROCESSING_AGREEMENT,
                "dpa-v1",
                "https://example.com/dpa",
            ),
        )
        val updatedDocuments = documents.copy(
            privacyPolicy = documents.privacyPolicy.copy(version = "privacy-v4"),
        )
        val startDemo = mock<StartDemo> {
            everySuspend { invoke(any(), any()) } returns Unit
        }
        val getSignUpLegalDocuments = mock<GetSignUpLegalDocuments> {
            everySuspend { invoke() } returns documents
            everySuspend { refresh() } returns updatedDocuments
        }
        val deviceFacade = mock<DeviceFacade> {
            every { openUrlPreview(any()) } returns Unit
        }
        val errorMapper = FakeErrorMapper()

        fun sut(acceptLegalDocuments: Boolean = false): DemoViewModel {
            return DemoViewModel(
                startDemo = startDemo,
                getSignUpLegalDocuments = getSignUpLegalDocuments,
                deviceFacade = deviceFacade,
                stateFactory = FakeAuthStateFactory(),
                vmArgs = VmArgs(errorMapper),
            ).apply {
                if (acceptLegalDocuments) accept()
            }
        }
    }

    private fun DemoViewModel.start() {
        uiState.startButton.onClick?.invoke()
    }

    @Test
    fun `cannot start before the documents are accepted`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertFalse(sut.uiState.startButton.isEnabled)
    }

    @Test
    fun `can start once the documents are accepted`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.accept()

        then()
        assertTrue(sut.uiState.startButton.isEnabled)
    }

    @Test
    fun `cannot start after the acceptance is withdrawn`() = runUnitTest {
        given()
        val sut = Fixture().sut(acceptLegalDocuments = true)

        whenn()
        sut.uiState.legalAcceptance.onCheckedChange?.invoke(false)

        then()
        assertFalse(sut.uiState.startButton.isEnabled)
    }

    @Test
    fun `cannot start while the documents are loading`() = runUnitTest {
        given()
        val fixture = Fixture()
        val loading = CompletableDeferred<SignUpLegalDocuments>()
        everySuspend { fixture.getSignUpLegalDocuments() } calls { loading.await() }
        val sut = fixture.sut()

        whenn()
        sut.accept()

        then()
        assertTrue(sut.uiState.reloadLegalDocuments.isLoading)
        assertFalse(sut.uiState.startButton.isEnabled)
        loading.complete(fixture.documents)
    }

    @Test
    fun `asks to accept every document in effect`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AuthRes.strings.sign_up_accept_legal_documents_with_dpa.desc(),
            sut.uiState.legalAcceptance.text,
        )
        assertEquals(
            listOf(
                "https://example.com/privacy",
                "https://example.com/terms",
                "https://example.com/dpa",
            ),
            sut.uiState.legalDocuments?.links?.map { it.linkUrl },
        )
    }

    @Test
    fun `opens a document in the in-app browser`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.legalDocuments?.termsOfService?.onLinkClick?.invoke()

        then()
        verify { fixture.deviceFacade.openUrlPreview("https://example.com/terms") }
    }

    @Test
    fun `fetches the documents when none are cached`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getSignUpLegalDocuments() } throws
            GetSignUpLegalDocuments.Error.NotCached()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            fixture.updatedDocuments.privacyPolicy,
            sut.uiState.legalDocuments?.privacyPolicy?.document,
        )
        assertFalse(sut.uiState.reloadLegalDocuments.isVisible)
    }

    @Test
    fun `offers to reload the documents when they cannot be loaded`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getSignUpLegalDocuments() } throws
            GetSignUpLegalDocuments.Error.NotCached()
        everySuspend { fixture.getSignUpLegalDocuments.refresh() } throws TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertTrue(sut.uiState.reloadLegalDocuments.isVisible)
        assertEquals(ValidationState.ERROR, sut.uiState.legalAcceptance.validationState)
        assertEquals(
            AuthRes.strings.demo_legal_load_error.desc(),
            sut.uiState.legalAcceptance.supportingTextRes,
        )
        assertFalse(sut.uiState.startButton.isEnabled)
        assertTrue(sut.uiState.notifications.presentationNotification.isEmpty())
    }

    @Test
    fun `fetches the documents again on reload`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.getSignUpLegalDocuments() } throws
            GetSignUpLegalDocuments.Error.NotCached()
        everySuspend { fixture.getSignUpLegalDocuments.refresh() } throws TestException()
        val sut = fixture.sut()
        everySuspend { fixture.getSignUpLegalDocuments.refresh() } returns fixture.updatedDocuments

        whenn()
        sut.uiState.reloadLegalDocuments.onClick?.invoke()

        then()
        assertEquals(
            fixture.updatedDocuments.privacyPolicy,
            sut.uiState.legalDocuments?.privacyPolicy?.document,
        )
        assertFalse(sut.uiState.reloadLegalDocuments.isVisible)
        assertNull(sut.uiState.legalAcceptance.supportingTextRes)
    }

    @Test
    fun `starts the demo with the accepted versions and no business kind`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut(acceptLegalDocuments = true)

        whenn()
        sut.start()

        then()
        verifySuspend {
            fixture.startDemo(AcceptedLegalDocuments("privacy-v3", "terms-v2", "dpa-v1"), null)
        }
    }

    @Test
    fun `starts the demo with the picked business kind`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut(acceptLegalDocuments = true)
        val fitness = sut.uiState.businessKind.options.single {
            it.domain == DemoBusinessKind.FITNESS
        }

        whenn()
        sut.uiState.businessKind.onItemPicked(fitness)
        sut.start()

        then()
        assertEquals(fitness, sut.uiState.businessKind.selectedItem)
        verifySuspend { fixture.startDemo(any(), DemoBusinessKind.FITNESS) }
    }

    @Test
    fun `offers every business kind once`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            DemoBusinessKind.entries.toSet(),
            sut.uiState.businessKind.options.map { it.domain }.toSet(),
        )
        assertEquals(DemoBusinessKind.entries.size, sut.uiState.businessKind.options.size)
    }

    @Test
    fun `keeps loading and ignores further taps while the demo starts`() = runUnitTest {
        given()
        val fixture = Fixture()
        val started = CompletableDeferred<Unit>()
        everySuspend { fixture.startDemo(any(), any()) } calls { started.await() }
        val sut = fixture.sut(acceptLegalDocuments = true)

        whenn()
        sut.start()
        sut.start()

        then()
        assertTrue(sut.uiState.startButton.isLoading)
        assertFalse(sut.uiState.startButton.isEnabled)
        verifySuspend(VerifyMode.exactly(1)) { fixture.startDemo(any(), any()) }
        started.complete(Unit)
    }

    @Test
    fun `plays success haptic when the demo starts`() = runUnitTest {
        given()
        val sut = Fixture().sut(acceptLegalDocuments = true)

        whenn()
        sut.start()

        then()
        sut.uiState.notifications.assertSingle<PresentationNotification.SuccessHaptic>()
    }

    @Test
    fun `does not play success haptic when starting the demo fails`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.startDemo(any(), any()) } throws TestException()
        val sut = fixture.sut(acceptLegalDocuments = true)

        whenn()
        sut.start()

        then()
        assertFalse(
            PresentationNotification.SuccessHaptic in
                sut.uiState.notifications.presentationNotification,
        )
    }

    @Test
    fun `says to try later when no demo can be started`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.startDemo(any(), any()) } throws StartDemo.Error.Unavailable()
        val sut = fixture.sut(acceptLegalDocuments = true)

        whenn()
        sut.start()

        then()
        assertEquals(
            AuthRes.strings.demo_unavailable.desc(),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
        assertTrue(sut.uiState.startButton.isEnabled)
        assertTrue(fixture.errorMapper.mappedErrors.isEmpty())
    }

    @Test
    fun `shows the general error when the account cannot be created`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.startDemo(any(), any()) } throws
            StartDemo.Error.AccountCreationFailed()
        val sut = fixture.sut(acceptLegalDocuments = true)

        whenn()
        sut.start()

        then()
        fixture.errorMapper.assertMappedSingle(StartDemo.Error.AccountCreationFailed::class)
        assertFalse(sut.uiState.startButton.isLoading)
        assertTrue(sut.uiState.startButton.isEnabled)
    }

    @Test
    fun `shows the general error when starting the demo fails unexpectedly`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.startDemo(any(), any()) } throws TestException()
        val sut = fixture.sut(acceptLegalDocuments = true)

        whenn()
        sut.start()

        then()
        fixture.errorMapper.assertMappedSingle(TestException::class)
    }

    @Test
    fun `fetches changed documents and asks again when an accepted version is unknown`() =
        runUnitTest {
            assertAsksAgainAfter(StartDemo.Error.LegalDocumentVersionUnknown())
        }

    @Test
    fun `fetches changed documents and asks again when a document was not accepted`() =
        runUnitTest {
            assertAsksAgainAfter(StartDemo.Error.LegalDocumentsNotAccepted())
        }

    private suspend fun assertAsksAgainAfter(error: StartDemo.Error) {
        given()
        val fixture = Fixture()
        everySuspend { fixture.startDemo(any(), any()) } throws error
        val sut = fixture.sut(acceptLegalDocuments = true)

        whenn()
        sut.start()

        then()
        assertEquals(
            AuthRes.strings.sign_up_legal_documents_changed.desc(),
            sut.uiState.notifications.assertSingle<PresentationNotification.Message>().message,
        )
        assertEquals(
            fixture.updatedDocuments.privacyPolicy,
            sut.uiState.legalDocuments?.privacyPolicy?.document,
        )
        assertFalse(sut.uiState.legalAcceptance.isChecked)
        assertFalse(sut.uiState.startButton.isEnabled)
    }

    @Test
    fun `sends the changed versions after they are accepted again`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend { fixture.startDemo(any(), any()) } throws
            StartDemo.Error.LegalDocumentsNotAccepted()
        val sut = fixture.sut(acceptLegalDocuments = true)
        sut.start()

        whenn()
        sut.accept()
        sut.start()

        then()
        verifySuspend {
            fixture.startDemo(AcceptedLegalDocuments("privacy-v4", "terms-v2", "dpa-v1"), null)
        }
    }

    @Test
    fun `goes back from the app bar`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<DemoDestinations>(DemoDestinations.Back),
            sut.uiState.navigation.navigationDestination,
        )
    }
}

private fun DemoViewModel.accept() {
    uiState.legalAcceptance.onCheckedChange?.invoke(true)
}
