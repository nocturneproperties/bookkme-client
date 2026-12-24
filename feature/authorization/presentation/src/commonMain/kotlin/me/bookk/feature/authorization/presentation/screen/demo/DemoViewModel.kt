package me.bookk.feature.authorization.presentation.screen.demo

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
import library.device.api.DeviceFacade
import me.bookk.android.feature.authorization.resources.AuthRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.clearError
import me.bookk.designsystem.uistate.showError
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.authorization.domain.api.GetSignUpLegalDocuments
import me.bookk.feature.authorization.domain.api.StartDemo
import me.bookk.feature.authorization.domain.entity.DemoBusinessKind
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocument
import me.bookk.feature.authorization.domain.entity.SignUpLegalDocuments
import me.bookk.feature.authorization.presentation.AuthStateFactory
import me.bookk.feature.authorization.presentation.sign_up.state.SignUpLegalDocumentState
import me.bookk.feature.authorization.presentation.sign_up.state.SignUpLegalDocumentsState
import me.bookk.feature.authorization.presentation.sign_up.state.acceptanceText
import me.bookk.feature.authorization.presentation.sign_up.state.acceptedVersions
import me.bookk.feature.authorization.presentation.sign_up.state.linkText

class DemoViewModel(
    private val startDemo: StartDemo,
    private val getSignUpLegalDocuments: GetSignUpLegalDocuments,
    private val deviceFacade: DeviceFacade,
    private val stateFactory: AuthStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: DemoState = stateFactory.createDemoState().setup()

    init {
        loadLegalDocuments { cachedOrFetchedLegalDocuments() }
    }

    private suspend fun cachedOrFetchedLegalDocuments(): SignUpLegalDocuments {
        return try {
            getSignUpLegalDocuments()
        } catch (_: GetSignUpLegalDocuments.Error.NotCached) {
            getSignUpLegalDocuments.refresh()
        }
    }

    private fun DemoState.setup() = apply {
        setupAppBar()
        setupBusinessKind()
        setupLegalAcceptance()
        startButton.text = AuthRes.strings.demo_start_button.desc()
        startButton.isEnabled = false
        startButton.onClick = weakVMClosure { it.onStartClick() }
    }

    private fun DemoState.setupAppBar() {
        appBar.title = AuthRes.strings.demo_title.desc()
        appBar.size = TopBarSize.LARGE
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(DemoDestinations.Back) }
    }

    private fun DemoState.setupBusinessKind() {
        businessKind.apply {
            pickerTitle = AuthRes.strings.demo_business_kind.desc()
            textField.label = AuthRes.strings.demo_business_kind.desc()
            textField.placeholder = AuthRes.strings.demo_business_kind_optional.desc()
            textField.supportingTextRes = AuthRes.strings.demo_business_kind_optional.desc()
            replaceOptions(businessKindOptions())
            onItemPicked = weakVMClosure { vm, option: DemoBusinessKindOption? ->
                option?.let { vm.renderBusinessKind(it) }
            }
        }
    }

    private fun businessKindOptions(): List<DemoBusinessKindOption> {
        return BUSINESS_KIND_NAMES.map { (kind, name) ->
            DemoBusinessKindOption(kind.name, name.desc(), kind)
        }
    }

    private fun renderBusinessKind(option: DemoBusinessKindOption) {
        uiState.businessKind.selectedItem = option
        uiState.businessKind.textField.updateText(option.displayName)
    }

    private fun DemoState.setupLegalAcceptance() {
        legalAcceptance.text = AuthRes.strings.sign_up_accept_legal_documents.desc()
        legalAcceptance.clearError()
        legalAcceptance.onCheckedChange = weakVMClosure { vm, checked ->
            vm.onLegalAcceptanceChanged(checked)
        }
        reloadLegalDocuments.text = AuthRes.strings.sign_up_legal_retry.desc()
        reloadLegalDocuments.isVisible = false
        reloadLegalDocuments.onClick = weakVMClosure { it.fetchLegalDocuments() }
    }

    private fun onLegalAcceptanceChanged(checked: Boolean) {
        uiState.legalAcceptance.isChecked = checked
        renderStartAvailability()
    }

    private fun fetchLegalDocuments() {
        loadLegalDocuments { getSignUpLegalDocuments.refresh() }
    }

    private fun loadLegalDocuments(load: suspend () -> SignUpLegalDocuments) {
        launch(
            key = LOAD_LEGAL_DOCUMENTS_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = {
                uiState.reloadLegalDocuments.startLoading()
                renderStartAvailability()
            },
            call = { load() },
            onComplete = ::renderLegalDocuments,
            onError = {
                uiState.legalAcceptance.showError(AuthRes.strings.demo_legal_load_error.desc())
                uiState.reloadLegalDocuments.isVisible = true
            },
            onTerminate = {
                uiState.reloadLegalDocuments.stopLoading()
                renderStartAvailability()
            },
        )
    }

    private fun renderLegalDocuments(documents: SignUpLegalDocuments) {
        val documentsState = SignUpLegalDocumentsState(
            privacyPolicy = createLegalDocumentState(documents.privacyPolicy),
            termsOfService = createLegalDocumentState(documents.termsOfService),
            dataProcessingAgreement = documents.dataProcessingAgreement?.let {
                createLegalDocumentState(it)
            },
        )
        uiState.legalDocuments = documentsState
        uiState.legalAcceptance.text = documentsState.acceptanceText()
        uiState.legalAcceptance.isChecked = false
        uiState.legalAcceptance.clearError()
        uiState.reloadLegalDocuments.isVisible = false
    }

    private fun createLegalDocumentState(document: SignUpLegalDocument): SignUpLegalDocumentState {
        return stateFactory.createSignUpLegalDocumentState().apply {
            this.document = document
            linkText = document.linkText()
            linkUrl = document.url
            onLinkClick = weakVMClosure { it.deviceFacade.openUrlPreview(document.url) }
        }
    }

    private fun onStartClick() {
        val acceptedDocuments = uiState.legalDocuments?.acceptedVersions() ?: return
        val businessKind = uiState.businessKind.selectedItem?.domain
        launch(
            key = START_DEMO_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { uiState.startButton.startLoading() },
            call = { startDemo(acceptedDocuments, businessKind) },
            onComplete = { uiState.notifications.add(PresentationNotification.SuccessHaptic) },
            onError = ::onStartError,
            onTerminate = {
                uiState.startButton.isLoading = false
                renderStartAvailability()
            },
        )
    }

    private fun onStartError(error: Throwable) {
        when (error) {
            is StartDemo.Error.Unavailable -> {
                showMessage(AuthRes.strings.demo_unavailable)
            }

            is StartDemo.Error.LegalDocumentVersionUnknown,
            is StartDemo.Error.LegalDocumentsNotAccepted,
            -> {
                showMessage(AuthRes.strings.sign_up_legal_documents_changed)
                fetchLegalDocuments()
            }

            else -> {
                uiState.notifications.add(error.notification())
            }
        }
    }

    private fun showMessage(message: StringResource) {
        uiState.notifications.add(PresentationNotification.Message.simple(message.desc()))
    }

    private fun renderStartAvailability() {
        uiState.startButton.isEnabled = !uiState.startButton.isLoading &&
            !uiState.reloadLegalDocuments.isLoading &&
            !uiState.reloadLegalDocuments.isVisible &&
            uiState.legalAcceptance.isChecked
    }

    private companion object {
        const val LOAD_LEGAL_DOCUMENTS_KEY = "load_legal_documents"
        const val START_DEMO_KEY = "start_demo"
        val BUSINESS_KIND_NAMES = mapOf(
            DemoBusinessKind.BEAUTY to AuthRes.strings.demo_business_kind_beauty,
            DemoBusinessKind.FITNESS to AuthRes.strings.demo_business_kind_fitness,
            DemoBusinessKind.TUTORING to AuthRes.strings.demo_business_kind_tutoring,
            DemoBusinessKind.HEALTH to AuthRes.strings.demo_business_kind_health,
            DemoBusinessKind.GENERAL to AuthRes.strings.demo_business_kind_general,
            DemoBusinessKind.EMPTY to AuthRes.strings.demo_business_kind_empty,
        )
    }
}
