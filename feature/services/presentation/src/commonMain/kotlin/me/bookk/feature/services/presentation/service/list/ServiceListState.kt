package me.bookk.feature.services.presentation.service.list

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import me.bookk.android.feature.services.resources.ServicesRes
import me.bookk.designsystem.resources.toStringDesc
import me.bookk.designsystem.uistate.AppBarState
import me.bookk.designsystem.uistate.ListState
import me.bookk.designsystem.uistate.NavigationState
import me.bookk.designsystem.uistate.PresentationNotificationState
import me.bookk.designsystem.uistate.RefreshState
import me.bookk.designsystem.uistate.TextFieldState
import me.bookk.designsystem.uistate.simple.Action
import me.bookk.feature.services.domain.api.service.entity.Service

interface ServiceListState {
    val appBar: AppBarState
    val searchField: TextFieldState
    var groupsSection: Action
    var groupsSummary: StringDesc?

    val refreshState: RefreshState
    val services: ListState<ServiceGroupUI>

    val notifications: PresentationNotificationState
    val navigation: NavigationState<ServiceListDestination>

    data class ServiceGroupUI(
        val id: String,
        val name: String,
        val onItemClick: ((ServiceUI) -> Unit)?,
        val onItemDeleteClick: ((ServiceUI) -> Unit)?,
        val items: List<ServiceUI>,
    ) {
        val serviceCount: String
            get() {
                return items.size.toString()
            }
    }

    class ServiceUI internal constructor(
        service: Service,
    ) {
        val id: String = service.id.toString()
        val title: String = service.name
        val details: StringDesc = ServicesRes.strings.services_list_details.format(
            service.duration.toStringDesc(),
            service.price.toString(),
        )
        val badge: StringDesc? = if (service.isAvailable) {
            null
        } else {
            ServicesRes.strings.services_staff_only.desc()
        }
        internal val domain = service
    }
}
