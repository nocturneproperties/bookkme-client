package me.bookk.feature.services.presentation
import me.bookk.feature.services.presentation.group.list.AndroidServiceGroupListState
import me.bookk.feature.services.presentation.group.list.ServiceGroupListState
import me.bookk.feature.services.presentation.service.add.AddServiceState
import me.bookk.feature.services.presentation.service.add.AndroidAddServiceState
import me.bookk.feature.services.presentation.service.edit.AndroidEditServiceState
import me.bookk.feature.services.presentation.service.edit.EditServiceState
import me.bookk.feature.services.presentation.service.list.AndroidServiceListState
import me.bookk.feature.services.presentation.service.list.ServiceListState
import me.bookk.feature.services.presentation.service.select.AndroidSelectServicesState
import me.bookk.feature.services.presentation.service.select.SelectServicesState

class AndroidServicesStateFactory : ServicesStateFactory {
    override fun createServiceListState(): ServiceListState {
        return AndroidServiceListState()
    }

    override fun createServiceState(): AddServiceState {
        return AndroidAddServiceState()
    }

    override fun createServiceGroupListState(): ServiceGroupListState {
        return AndroidServiceGroupListState()
    }

    override fun createEditServiceState(): EditServiceState {
        return AndroidEditServiceState()
    }

    override fun createSelectServicesState(): SelectServicesState {
        return AndroidSelectServicesState()
    }
}
