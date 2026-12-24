package me.bookk.feature.clients.presentation.edit

import dev.icerock.moko.resources.desc.desc
import library.validation.api.ValidateEmail
import library.validation.api.ValidateEmail.Result.Invalid.Format.isValid
import library.validation.api.ValidateName
import library.validation.api.ValidateName.Result.Invalid.Length.isValid
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.clients.resources.ClientsRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.deleteConfirmation
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.InputType
import me.bookk.designsystem.uistate.TopBarSize
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.clearError
import me.bookk.designsystem.uistate.showError
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.clients.domain.api.DeleteClient
import me.bookk.feature.clients.domain.api.EditClient
import me.bookk.feature.clients.domain.api.GetClient
import me.bookk.feature.clients.domain.api.GetClientsPermissions
import me.bookk.feature.clients.domain.api.entity.Client
import me.bookk.feature.clients.presentation.ClientsStateFactory
import me.bookk.feature.clients.presentation.edit.EditClientDestination.Back
import me.bookk.feature.clients.presentation.edit.EditClientDestination.Deleted
import org.koin.core.annotation.InjectedParam
import kotlin.properties.Delegates.notNull
import kotlin.uuid.Uuid

class EditClientViewModel(
    @InjectedParam private val id: Uuid,
    private val getClient: GetClient,
    private val editClient: EditClient,
    private val deleteClient: DeleteClient,
    private val getClientsPermissions: GetClientsPermissions,
    private val validateName: ValidateName,
    private val validateEmail: ValidateEmail,
    stateFactory: ClientsStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: EditClientState = stateFactory.createEditClientState().setup()
    private val save: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_save.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.onSubmit() },
    )
    private var client: Client by notNull()
    private var loadedForm: Client? = null

    init {
        loadClient()
    }

    private fun loadClient() {
        launch(
            launchIn = DispatcherProvider.io,
            call = {
                val client = getClient(id)
                client to getClientsPermissions(client.businessId)
            },
            onComplete = { (it, permissions) ->
                client = it
                uiState.deleteButton.isVisible = when (it) {
                    is Client.Detached -> permissions.canDeleteDetached
                    is Client.Integrated -> permissions.canDeleteIntegrated
                }
                uiState.isAttachedInfoVisible = it is Client.Integrated
                uiState.name.enabled = it is Client.Detached
                uiState.lastName.enabled = it is Client.Detached
                uiState.phone.enabled = it is Client.Detached
                uiState.email.enabled = it is Client.Detached
                uiState.contactFooter = when (it) {
                    is Client.Detached -> ClientsRes.strings.clients_contact_footer.desc()
                    is Client.Integrated -> null
                }
                uiState.name.text = it.name
                uiState.name.isValid = validateName(it.name).isValid
                uiState.lastName.text = it.lastName
                uiState.phone.text = it.phone.orEmpty()
                uiState.phone.isValid = isPhoneValid(it.phone.orEmpty())
                uiState.email.text = it.email.orEmpty()
                uiState.email.isValid =
                    it.email.orEmpty().isEmpty() || validateEmail(it.email.orEmpty()).isValid
                uiState.description.text = it.description.orEmpty()
                renderTelegram(it)
                loadedForm = editedClient()
                invalidateButton()
            },
            onError = { uiState.notifications.add(errorMapper.mapToNotification(it)) },
        )
    }

    private fun renderTelegram(client: Client) {
        val username = client.telegramUsername?.takeIf { it.isNotBlank() }
        uiState.isTelegramVisible = client is Client.Detached || username != null
        uiState.telegram.enabled = client is Client.Detached
        uiState.telegram.text = username?.let { "@$it" }.orEmpty()
    }

    private fun onTelegramChanged(text: String) {
        uiState.telegram.text = text
        invalidateButton()
    }

    private fun onNameChanged(text: String) {
        uiState.name.text = text
        uiState.name.isValid = validateName(text).isValid
        invalidateButton()
    }

    private fun onLastNameChanged(text: String) {
        uiState.lastName.text = text
        invalidateButton()
    }

    private fun onPhoneChanged(text: String) {
        uiState.phone.text = text.filter { it.isDigit() || it == '+' }
        uiState.phone.isValid = isPhoneValid(text)
        invalidateButton()
    }

    private fun onEmailChanged(text: String) {
        uiState.email.text = text
        uiState.email.clearError()
        uiState.email.isValid = text.isEmpty() || validateEmail(text).isValid
        invalidateButton()
    }

    private fun onDescriptionChanged(text: String) {
        uiState.description.text = text
        invalidateButton()
    }

    private fun editedClient(): Client {
        return when (val current = client) {
            is Client.Detached -> current.copy(
                name = uiState.name.text,
                lastName = uiState.lastName.text,
                phone = uiState.phone.text,
                email = uiState.email.text,
                description = uiState.description.text,
                telegramUsername = uiState.telegram.text,
            )

            is Client.Integrated -> current.copy(
                description = uiState.description.text,
            )
        }
    }

    private fun onSubmit() {
        val edited = editedClient()
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { save.startLoading() },
            call = { editClient(edited) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                uiState.navigation.push(Back)
            },
            onError = {
                when (it) {
                    is EditClient.Error.EmailTaken -> {
                        uiState.email.showError(ClientsRes.strings.clients_email_taken_error.desc())
                    }

                    else -> {
                        uiState.notifications.add(errorMapper.mapToNotification(it))
                    }
                }
            },
            onTerminate = { save.stopLoading(enable = isSaveEnabled()) },
        )
    }

    private fun onDeleteClicked() {
        uiState.notifications.add(
            PresentationNotification.Message.deleteConfirmation(
                message = ClientsRes.strings.clients_delete_data_warning.desc(),
                onConfirmed = weakVMClosure { it.onDeleteConfirmed() },
            ),
        )
    }

    private fun onDeleteConfirmed() {
        launch(
            launchIn = DispatcherProvider.io,
            onStart = { uiState.deleteButton.startLoading() },
            call = { deleteClient(client) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                uiState.navigation.push(Deleted)
            },
            onError = {
                when (it) {
                    is DeleteClient.Error.ConfirmationFailed -> {
                        uiState.notifications.add(
                            PresentationNotification.Message.simple(
                                ClientsRes.strings.clients_delete_confirmation_failed_error.desc(),
                            ),
                        )
                    }

                    else -> {
                        uiState.notifications.add(it.notification())
                    }
                }
            },
            onTerminate = { uiState.deleteButton.stopLoading() },
        )
    }

    private fun invalidateButton() {
        save.isEnabled = isSaveEnabled()
    }

    private fun isSaveEnabled(): Boolean {
        return isFormValid() && hasChanges()
    }

    private fun hasChanges(): Boolean {
        return loadedForm?.let { it != editedClient() } ?: false
    }

    private fun isFormValid(): Boolean {
        return listOf(uiState.name, uiState.phone, uiState.email)
            .all { !it.enabled || it.isValid } &&
            hasContact()
    }

    private fun hasContact(): Boolean {
        return !uiState.phone.enabled ||
            listOf(uiState.phone, uiState.email, uiState.telegram).any { it.text.isNotBlank() }
    }

    private fun isPhoneValid(phone: String): Boolean {
        return phone.isEmpty() || phone.length > 4
    }

    private fun EditClientState.setup(): EditClientState {
        appBar.size = TopBarSize.SMALL
        appBar.title = ClientsRes.strings.clients_edit_title.desc()
        appBar.onBackClick = weakVMClosure { it.uiState.navigation.push(Back) }

        attachedInfoText = ClientsRes.strings.clients_edit_attached_info.desc()
        isAttachedInfoVisible = false

        name.isValid = false
        name.label = ClientsRes.strings.clients_create_name.desc()
        name.placeholder = ClientsRes.strings.clients_create_name_placeholder.desc()
        name.inputType = InputType.TEXT
        name.onTextChanged = weakVMClosure { vm, text -> vm.onNameChanged(text) }
        lastName.isValid = true
        lastName.label = ClientsRes.strings.clients_create_last_name.desc()
        lastName.placeholder = ClientsRes.strings.clients_optional_placeholder.desc()
        lastName.inputType = InputType.TEXT
        lastName.onTextChanged = weakVMClosure { vm, text -> vm.onLastNameChanged(text) }
        phone.isValid = false
        phone.label = ClientsRes.strings.clients_create_phone.desc()
        phone.placeholder = ClientsRes.strings.clients_optional_placeholder.desc()
        phone.inputType = InputType.PHONE
        phone.onTextChanged = weakVMClosure { vm, text -> vm.onPhoneChanged(text) }
        email.isValid = true
        email.label = ClientsRes.strings.clients_create_email.desc()
        email.placeholder = ClientsRes.strings.clients_optional_placeholder.desc()
        email.inputType = InputType.EMAIL
        email.onTextChanged = weakVMClosure { vm, text -> vm.onEmailChanged(text) }
        telegram.isValid = true
        telegram.label = ClientsRes.strings.clients_details_telegram.desc()
        telegram.placeholder = ClientsRes.strings.clients_edit_telegram_placeholder.desc()
        telegram.inputType = InputType.ASCII
        telegram.onTextChanged = weakVMClosure { vm, text -> vm.onTelegramChanged(text) }

        description.isValid = true
        description.placeholder = ClientsRes.strings.clients_edit_description_placeholder.desc()
        description.inputType = InputType.TEXT
        description.onTextChanged = weakVMClosure { vm, text -> vm.onDescriptionChanged(text) }

        deleteButton.text = ClientsRes.strings.clients_delete_button.desc()
        deleteButton.isVisible = false
        deleteButton.onClick = weakVMClosure { it.onDeleteClicked() }
        return this
    }
}
