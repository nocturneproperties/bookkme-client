package me.bookk.feature.services.presentation.group

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakSelfClosure
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.feature.services.domain.api.group.CreateServiceGroup
import me.bookk.feature.services.domain.api.group.entity.ServiceGroup
import kotlin.time.Clock
import kotlin.uuid.Uuid

internal class ServiceGroupCreation(
    private val viewModel: ViewModel,
    private val notifications: PresentationNotificationState,
    private val refreshState: RefreshState,
    private val createServiceGroup: CreateServiceGroup,
) {

    fun askName(businessId: Uuid) {
        notifications.add(
            PresentationNotification.InputMessage(
                title = ServicesRes.strings.services_group_add_title.desc(),
                message = ServicesRes.strings.services_group_add_message.desc(),
                placeholder = ServicesRes.strings.services_create_name.desc(),
                cancelText = DesignSystem.strings.action_cancel.desc(),
                confirmText = DesignSystem.strings.action_create.desc(),
                onConfirm = weakSelfClosure { creation, name -> creation.create(businessId, name) },
            ),
        )
    }

    private fun create(businessId: Uuid, name: String) {
        val group = ServiceGroup(
            id = Uuid.random(),
            businessId = businessId,
            name = name,
            createdAt = Clock.System.now(),
        )
        viewModel.launch(
            launchIn = DispatcherProvider.io,
            onStart = { refreshState.isRefreshing = true },
            call = { createServiceGroup(group) },
            onComplete = { notifications.add(PresentationNotification.SuccessHaptic) },
            onError = { showError(it) },
            onTerminate = { refreshState.isRefreshing = false },
        )
    }

    private fun showError(error: Throwable) {
        val notification = when (error) {
            is CreateServiceGroup.Error.InvalidName -> {
                message(ServicesRes.strings.services_group_add_name_invalid)
            }

            is CreateServiceGroup.Error.NameExists -> {
                message(ServicesRes.strings.services_group_add_name_exists)
            }

            is CreateServiceGroup.Error.GroupsLimitReached -> {
                message(ServicesRes.strings.services_group_add_limit_reached)
            }

            else -> {
                with(viewModel) { error.notification() }
            }
        }
        notifications.add(notification)
    }

    private fun message(text: StringResource): PresentationNotification {
        return PresentationNotification.Message.simple(text.desc())
    }
}
