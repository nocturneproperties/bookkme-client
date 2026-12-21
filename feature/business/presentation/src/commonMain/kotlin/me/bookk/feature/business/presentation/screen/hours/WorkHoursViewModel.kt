package me.bookk.feature.business.presentation.screen.hours

import dev.icerock.moko.resources.desc.desc
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.business.resources.BusinessRes
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.core.presentation.LaunchBehaviour
import me.bookk.core.presentation.ViewModel
import me.bookk.core.presentation.VmArgs
import me.bookk.core.presentation.date.DateLocalizer
import me.bookk.core.presentation.error.PresentationNotification
import me.bookk.core.presentation.memory.weakVMClosure
import me.bookk.designsystem.simple
import me.bookk.designsystem.uistate.AppBarActionState
import me.bookk.designsystem.uistate.addAction
import me.bookk.designsystem.uistate.schedule.ScheduleBinder
import me.bookk.designsystem.uistate.startLoading
import me.bookk.designsystem.uistate.stopLoading
import me.bookk.feature.business.domain.api.business.ObserveDashboardBusinessChanges
import me.bookk.feature.business.domain.api.business.SetWorkHours
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.presentation.BusinessStateFactory
import me.bookk.feature.business.presentation.screen.schedule.toWeekSchedule
import me.bookk.feature.business.presentation.screen.schedule.toWorkingSchedule
import kotlin.uuid.Uuid

class WorkHoursViewModel(
    private val observeDashboardBusinessChanges: ObserveDashboardBusinessChanges,
    private val setWorkHours: SetWorkHours,
    dateLocalizer: DateLocalizer,
    stateFactory: BusinessStateFactory,
    vmArgs: VmArgs,
) : ViewModel(vmArgs) {

    val uiState: WorkHoursState = stateFactory.createWorkHoursState().setup()
    private val save: AppBarActionState = uiState.appBar.addAction(
        contentDescription = DesignSystem.strings.action_save.desc(),
        isEnabled = false,
        onClick = weakVMClosure { it.save() },
    )

    private val scheduleBinder = ScheduleBinder(
        state = uiState.schedule,
        dateLocalizer = dateLocalizer,
        onChanged = weakVMClosure { it.isEdited = true },
    )
    private var businessId: Uuid? = null
    private var isEdited = false

    init {
        observeBusiness()
    }

    private fun WorkHoursState.setup() = apply {
        appBar.title = BusinessRes.strings.business_work_hours_title.desc()
        appBar.onBackClick =
            weakVMClosure { it.uiState.navigation.push(WorkHoursDestinations.Back) }
        note = BusinessRes.strings.business_work_hours_note.desc()
    }

    private fun observeBusiness() {
        observeDashboardBusinessChanges()
            .flowOn(DispatcherProvider.io)
            .filterNotNull()
            .safeOnEach { render(it) }
            .onError { uiState.notifications.add(it.notification()) }
            .observe()
    }

    private fun render(business: Business) {
        businessId = business.id
        if (!isEdited) scheduleBinder.render(business.schedule.toWeekSchedule())
        save.isEnabled = true
    }

    private fun save() {
        val id = businessId ?: return
        val days = scheduleBinder.snapshot().toWorkingSchedule().days
        launch(
            key = SAVE_KEY,
            launchBehaviour = LaunchBehaviour.DropLatest,
            launchIn = DispatcherProvider.io,
            onStart = { save.startLoading() },
            call = { setWorkHours(id, days) },
            onComplete = {
                uiState.notifications.add(PresentationNotification.SuccessHaptic)
                uiState.navigation.push(WorkHoursDestinations.Back)
            },
            onError = { showSaveError(it) },
            onTerminate = { save.stopLoading() },
        )
    }

    private fun showSaveError(error: Throwable) {
        val message = when (error) {
            is SetWorkHours.Error.ActiveDayWithoutWorkHours -> {
                BusinessRes.strings.business_settings_active_day_without_work_hours_error
            }

            is SetWorkHours.Error.EmptyWorkHourRange -> {
                BusinessRes.strings.business_settings_empty_work_hour_range_error
            }

            else -> {
                null
            }
        }
        val notification = message?.let { PresentationNotification.Message.simple(it.desc()) }
        uiState.notifications.add(notification ?: error.notification())
    }

    companion object {
        private const val SAVE_KEY = "work_hours_save"
    }
}
